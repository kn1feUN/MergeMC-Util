package net.mergemc.utilities.feature;

import net.mergemc.utilities.config.ConfigManager;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PriceNotificationManager {
    private static final Pattern TRANSACTION = Pattern.compile(
            "\\b(bought|purchased|purchase|buy|sold|selling|sale)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern MONEY = Pattern.compile(
            "(?:\\$\\s*([\\d][\\d,]*(?:\\.\\d{1,2})?)([kmb])?|"
                    + "\\b([\\d][\\d,]*(?:\\.\\d{1,2})?)([kmb])?\\s*(?:coins?|dollars?)\\b|"
                    + "\\b([\\d][\\d,]*(?:\\.\\d{1,2})?)([kmb])\\b)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LEADING_COUNT = Pattern.compile("^\\s*(\\d+)\\s*(?:x|×)?\\s+(.+)$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_COUNT = Pattern.compile("^(.+?)\\s*(?:x|×)\\s*(\\d+)\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern FILLER = Pattern.compile(
            "(?i)\\b(?:you|for|at|price|priced|was|is|a|an|the)\\b|[\\[\\]{}:;]");
    private static final long DUPLICATE_WINDOW_MS = 1_500L;
    private static final Map<String, BigDecimal> previousUnitPrices = new LinkedHashMap<>(128, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BigDecimal> eldest) {
            return size() > 100;
        }
    };
    private static String lastMessage;
    private static long lastMessageAt;

    private PriceNotificationManager() {
    }

    public static void resetSession() {
        previousUnitPrices.clear();
        lastMessage = null;
        lastMessageAt = 0L;
    }

    public static void handleMessage(String message) {
        if (!ConfigManager.config().priceNotifications) {
            return;
        }
        long now = System.currentTimeMillis();
        if (message.equals(lastMessage) && now - lastMessageAt < DUPLICATE_WINDOW_MS) {
            return;
        }
        lastMessage = message;
        lastMessageAt = now;

        ParsedTransaction transaction = parse(message);
        if (transaction == null) {
            return;
        }
        String key = transaction.item.toLowerCase(Locale.ROOT) + "|" + transaction.type;
        BigDecimal previous = previousUnitPrices.put(key, transaction.unitPrice);
        String delta = null;
        NotificationHud.Type displayType = transaction.type == TransactionType.PURCHASE
                ? NotificationHud.Type.PURCHASE : NotificationHud.Type.SALE;
        if (previous != null && previous.compareTo(transaction.unitPrice) != 0) {
            BigDecimal difference = transaction.unitPrice.subtract(previous);
            String arrow = difference.signum() > 0 ? "↑" : "↓";
            delta = arrow + " " + format(difference.abs());
            if (previous.signum() != 0) {
                BigDecimal percent = difference.abs().multiply(BigDecimal.valueOf(100))
                        .divide(previous.abs(), 1, java.math.RoundingMode.HALF_UP);
                delta += " (" + percent.stripTrailingZeros().toPlainString() + "%)";
            }
            displayType = NotificationHud.Type.PRICE_CHANGE;
        }

        NotificationHud.add(transaction.item, transaction.type.label, format(transaction.totalPrice), delta,
                displayType);
        NotificationSounds.play(displayType);
    }

    static ParsedTransaction parse(String message) {
        Matcher transactionMatcher = TRANSACTION.matcher(message);
        Matcher moneyMatcher = MONEY.matcher(message);
        if (!transactionMatcher.find() || !moneyMatcher.find()) {
            return null;
        }

        BigDecimal totalPrice;
        try {
            String rawPrice;
            String multiplier;
            if (moneyMatcher.group(1) != null) {
                rawPrice = moneyMatcher.group(1);
                multiplier = moneyMatcher.group(2);
            } else if (moneyMatcher.group(3) != null) {
                rawPrice = moneyMatcher.group(3);
                multiplier = moneyMatcher.group(4);
            } else {
                rawPrice = moneyMatcher.group(5);
                multiplier = moneyMatcher.group(6);
            }
            totalPrice = new BigDecimal(rawPrice.replace(",", ""));
            if (multiplier != null) {
                totalPrice = totalPrice.multiply(switch (multiplier.toLowerCase(Locale.ROOT)) {
                    case "k" -> BigDecimal.valueOf(1_000L);
                    case "m" -> BigDecimal.valueOf(1_000_000L);
                    case "b" -> BigDecimal.valueOf(1_000_000_000L);
                    default -> throw new IllegalStateException("Unexpected money multiplier: " + multiplier);
                });
            }
        } catch (NumberFormatException exception) {
            return null;
        }
        if (totalPrice.signum() < 0) {
            return null;
        }

        String itemText = message.substring(transactionMatcher.end(), moneyMatcher.start())
                .replaceAll("(?i)\\b(?:for|at|price(?:d)?\\s*(?:of|at)?|cost(?:ing)?)\\b", " ")
                .replaceAll("[$:;,]", " ").trim();
        if (itemText.isBlank()) {
            itemText = message.substring(0, moneyMatcher.start()) + " "
                    + message.substring(moneyMatcher.end());
            itemText = TRANSACTION.matcher(itemText).replaceAll(" ");
            itemText = MONEY.matcher(itemText).replaceAll(" ");
            itemText = FILLER.matcher(itemText).replaceAll(" ").trim();
        }
        if (itemText.length() > 80) {
            itemText = itemText.substring(Math.max(0, itemText.length() - 80)).trim();
        }
        if (itemText.isBlank()) {
            return null;
        }

        int quantity = 1;
        Matcher leadingCount = LEADING_COUNT.matcher(itemText);
        Matcher trailingCount = TRAILING_COUNT.matcher(itemText);
        if (leadingCount.matches()) {
            try {
                quantity = Integer.parseInt(leadingCount.group(1));
                itemText = leadingCount.group(2).trim();
            } catch (NumberFormatException ignored) {
                return null;
            }
        } else if (trailingCount.matches()) {
            try {
                quantity = Integer.parseInt(trailingCount.group(2));
                itemText = trailingCount.group(1).trim();
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (itemText.isBlank() || quantity < 1 || quantity > 1_000_000) {
            return null;
        }

        String verb = transactionMatcher.group(1).toLowerCase(Locale.ROOT);
        TransactionType type = verb.startsWith("s") || verb.equals("sale")
                ? TransactionType.SALE : TransactionType.PURCHASE;
        BigDecimal unitPrice = totalPrice.divide(BigDecimal.valueOf(quantity), 8, java.math.RoundingMode.HALF_UP);
        return new ParsedTransaction(itemText, quantity, totalPrice, unitPrice, type);
    }

    private static String format(BigDecimal price) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(price.scale() > 0 ? 2 : 0);
        return "$" + formatter.format(price);
    }

    enum TransactionType {
        PURCHASE("BUY"),
        SALE("SELL");

        private final String label;

        TransactionType(String label) {
            this.label = label;
        }
    }

    record ParsedTransaction(String item, int quantity, BigDecimal totalPrice, BigDecimal unitPrice,
                             TransactionType type) {
    }
}

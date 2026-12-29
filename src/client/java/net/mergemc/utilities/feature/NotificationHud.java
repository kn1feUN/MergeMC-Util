package net.mergemc.utilities.feature;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.mergemc.utilities.config.ConfigManager;
import net.mergemc.utilities.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Iterator;

public final class NotificationHud {
    private static final int WIDTH = 190;
    private static final int HEIGHT = 34;
    private static final int GAP = 5;
    private static final int MAX_NOTIFICATIONS = 5;
    private static final ArrayDeque<Notification> NOTIFICATIONS = new ArrayDeque<>();

    private NotificationHud() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> render(graphics));
    }

    public static void add(String item, String transaction, String price, String delta, Type type) {
        if (!ConfigManager.config().enabled || (!ConfigManager.config().priceNotifications && type != Type.SPECTATOR)) {
            return;
        }
        long now = System.currentTimeMillis();
        NOTIFICATIONS.addFirst(new Notification(item, transaction, price, delta, type, now,
                now + ConfigManager.config().notificationDurationSeconds * 1_000L));
        while (NOTIFICATIONS.size() > MAX_NOTIFICATIONS) {
            NOTIFICATIONS.removeLast();
        }
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        NOTIFICATIONS.removeIf(notification -> now >= notification.expiresAt);
    }

    public static void clear() {
        NOTIFICATIONS.clear();
    }

    private static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui || !ConfigManager.config().enabled) {
            return;
        }
        long now = System.currentTimeMillis();
        ModConfig.NotificationPosition position = ConfigManager.config().notificationPosition;
        boolean left = position == ModConfig.NotificationPosition.TOP_LEFT
                || position == ModConfig.NotificationPosition.BOTTOM_LEFT;
        boolean bottom = position == ModConfig.NotificationPosition.BOTTOM_LEFT
                || position == ModConfig.NotificationPosition.BOTTOM_RIGHT;
        int x = left ? 8 : graphics.guiWidth() - WIDTH - 8;
        int baseY = bottom ? graphics.guiHeight() - 8 : 8;

        int index = 0;
        Iterator<Notification> iterator = NOTIFICATIONS.iterator();
        while (iterator.hasNext()) {
            Notification notification = iterator.next();
            long remaining = notification.expiresAt - now;
            long age = now - notification.createdAt;
            if (remaining <= 0L) {
                continue;
            }

            float fadeIn = Math.min(1.0F, age / 180.0F);
            float fadeOut = Math.min(1.0F, remaining / 350.0F);
            float alpha = Math.min(fadeIn, fadeOut);
            float slide = (1.0F - fadeIn) * (left ? -WIDTH : WIDTH);
            int drawX = x + Math.round(slide);
            int drawY = bottom ? baseY - (index + 1) * (HEIGHT + GAP) : baseY + index * (HEIGHT + GAP);
            int accent = withAlpha(notification.type.color, alpha);
            int background = withAlpha(0xE6101722, alpha);
            int white = withAlpha(0xFFFFFFFF, alpha);
            int muted = withAlpha(0xFFB9C9D8, alpha);

            graphics.fill(drawX + 2, drawY + 2, drawX + WIDTH + 2, drawY + HEIGHT + 2,
                    withAlpha(0x70000000, alpha));
            graphics.fill(drawX, drawY, drawX + WIDTH, drawY + HEIGHT, background);
            graphics.fill(drawX, drawY, drawX + 3, drawY + HEIGHT, accent);
            graphics.drawString(client.font, Component.literal(notification.transaction + " · " + notification.item),
                    drawX + 9, drawY + 6, white, true);
            String detail = notification.price;
            if (notification.delta != null) {
                detail += "   " + notification.delta;
            }
            graphics.drawString(client.font, Component.literal(detail), drawX + 9, drawY + 20, muted, false);
            index++;
        }

        if (Freecam.isActive()) {
            int indicatorX = graphics.guiWidth() / 2 - 47;
            graphics.fill(indicatorX, 8, indicatorX + 94, 23, 0xC8101722);
            graphics.fill(indicatorX, 8, indicatorX + 2, 23, 0xFF59C5FF);
            graphics.drawString(client.font, "FREECAM ACTIVE", indicatorX + 8, 12, 0xFFFFFFFF, true);
        }
    }

    private static int withAlpha(int color, float alpha) {
        int a = Math.round(((color >>> 24) & 0xFF) * alpha);
        return (a << 24) | (color & 0x00FFFFFF);
    }

    public enum Type {
        PURCHASE(0xFF52C7A0),
        SALE(0xFF65A9F8),
        PRICE_CHANGE(0xFFFFC857),
        SPECTATOR(0xFFFF7B7B);

        private final int color;

        Type(int color) {
            this.color = color;
        }
    }

    private record Notification(String item, String transaction, String price, String delta, Type type,
                                long createdAt, long expiresAt) {
    }
}

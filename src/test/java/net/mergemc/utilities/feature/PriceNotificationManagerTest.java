package net.mergemc.utilities.feature;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceNotificationManagerTest {
    @Test
    void parsesPurchaseWithCountAndCommaSeparatedPrice() {
        var result = PriceNotificationManager.parse("You bought 3x Diamond for $1,250.00");

        assertNotNull(result);
        assertEquals("Diamond", result.item());
        assertEquals(3, result.quantity());
        assertEquals(new BigDecimal("1250.00"), result.totalPrice());
        assertEquals(PriceNotificationManager.TransactionType.PURCHASE, result.type());
    }

    @Test
    void parsesSaleWithSuffixCurrency() {
        var result = PriceNotificationManager.parse("You sold Emerald x2 for 240 coins");

        assertNotNull(result);
        assertEquals("Emerald", result.item());
        assertEquals(2, result.quantity());
        assertEquals(new BigDecimal("240"), result.totalPrice());
        assertEquals(PriceNotificationManager.TransactionType.SALE, result.type());
    }

    @Test
    void parsesCompactSaleAmountsWithoutTruncatingMultiplier() {
        var result = PriceNotificationManager.parse("You sold Diamond for $50k");

        assertNotNull(result);
        assertEquals(new BigDecimal("50000"), result.totalPrice());
    }

    @Test
    void parsesDecimalCompactAmountsWithCurrencySuffix() {
        var result = PriceNotificationManager.parse("You sold Emerald for 2.5k coins");

        assertNotNull(result);
        assertEquals(new BigDecimal("2500.0"), result.totalPrice());
    }

    @Test
    void ignoresMessagesWithoutAnItemOrRecognizedPrice() {
        assertNull(PriceNotificationManager.parse("You bought an item"));
        assertNull(PriceNotificationManager.parse("You bought for $10"));
    }
}

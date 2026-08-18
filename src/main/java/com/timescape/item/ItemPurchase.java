package com.timescape.item;

import com.timescape.account.CountdownTimer;
import java.util.Set;

/**
 * Applies item unlock rules and exchanges countdown time for permanent
 * purchases.
 */
public final class ItemPurchase {
    private ItemPurchase() {
    }

    public static boolean isLocked(int itemId, ItemCatalog itemCatalog, Set<Integer> purchasedItems) {
        TimeScapeItem item = itemCatalog.findById(itemId);
        return item != null && !purchasedItems.contains(item.getCanonicalId());
    }

    /**
     * Purchases an item when it is new, its cost fits in milliseconds, and enough
     * time remains.
     * Successful purchases charge the timer and store the item's canonical ID.
     */
    public static boolean tryPurchase(
            TimeScapeItem item,
            Set<Integer> purchasedItems,
            CountdownTimer countdownTimer,
            long nowMillis) {
        int canonicalId = item.getCanonicalId();
        if (purchasedItems.contains(canonicalId)) {
            return false;
        }

        long costMillis;
        try {
            costMillis = Math.multiplyExact(item.getCost(), 1_000L);
        } catch (ArithmeticException exception) {
            return false;
        }

        if (countdownTimer.getRemainingMillis(nowMillis) < costMillis) {
            return false;
        }

        countdownTimer.subtract(costMillis, nowMillis);
        purchasedItems.add(canonicalId);
        return true;
    }
}
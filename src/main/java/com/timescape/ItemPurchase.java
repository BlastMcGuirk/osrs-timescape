package com.timescape;

import java.util.Set;

final class ItemPurchase {
    private ItemPurchase() {
    }

    static boolean isLocked(int itemId, ItemCatalog itemCatalog, Set<Integer> purchasedItems) {
        TimeScapeItem item = itemCatalog.findById(itemId);
        return item != null && !purchasedItems.contains(item.getCanonicalId());
    }

    static boolean tryPurchase(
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
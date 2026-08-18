package com.timescape.item;

import com.google.gson.Gson;
import com.timescape.account.CountdownTimer;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ItemPurchaseTest {
    private final ItemCatalog itemCatalog = ItemCatalog.load(new Gson());
    private final TimeScapeItem bronzeAxe = itemCatalog.findById(1351);

    @Test
    public void purchasesAtExactCost() {
        CountdownTimer timer = new CountdownTimer(60_000L);
        Set<Integer> purchasedItems = new HashSet<>();

        assertTrue(ItemPurchase.tryPurchase(bronzeAxe, purchasedItems, timer, 0L));
        assertEquals(0L, timer.getRemainingMillis(0L));
        assertTrue(purchasedItems.contains(1351));
    }

    @Test
    public void rejectsPurchaseWithoutEnoughTime() {
        CountdownTimer timer = new CountdownTimer(59_999L);
        Set<Integer> purchasedItems = new HashSet<>();

        assertFalse(ItemPurchase.tryPurchase(bronzeAxe, purchasedItems, timer, 0L));
        assertEquals(59_999L, timer.getRemainingMillis(0L));
        assertTrue(purchasedItems.isEmpty());
    }

    @Test
    public void doesNotChargeForAnExistingPurchase() {
        CountdownTimer timer = new CountdownTimer(120_000L);
        Set<Integer> purchasedItems = new HashSet<>();
        purchasedItems.add(1351);

        assertFalse(ItemPurchase.tryPurchase(bronzeAxe, purchasedItems, timer, 0L));
        assertEquals(120_000L, timer.getRemainingMillis(0L));
    }

    @Test
    public void canonicalPurchaseUnlocksEveryVariation() {
        Set<Integer> purchasedItems = new HashSet<>();
        purchasedItems.add(6739);

        assertFalse(ItemPurchase.isLocked(6739, itemCatalog, purchasedItems));
        assertFalse(ItemPurchase.isLocked(25378, itemCatalog, purchasedItems));
        assertFalse(ItemPurchase.isLocked(30352, itemCatalog, purchasedItems));
        assertTrue(ItemPurchase.isLocked(1351, itemCatalog, purchasedItems));
        assertFalse(ItemPurchase.isLocked(-1, itemCatalog, purchasedItems));
    }
}
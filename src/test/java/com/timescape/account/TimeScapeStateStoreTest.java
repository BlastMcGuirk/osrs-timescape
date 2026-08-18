package com.timescape.account;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TimeScapeStateStoreTest {
    @Test
    public void purchasedItemsRoundTripDeterministically() {
        HashSet<Integer> purchasedItems = new HashSet<>(Arrays.asList(30352, 6739, 1351));

        String encoded = TimeScapeStateStore.encodePurchasedItems(purchasedItems);

        assertEquals("1351,6739,30352", encoded);
        assertEquals(purchasedItems, TimeScapeStateStore.decodePurchasedItems(encoded));
    }

    @Test
    public void missingPurchasedItemsMigratesToEmptySet() {
        assertEquals(Collections.emptySet(), TimeScapeStateStore.decodePurchasedItems(null));
        assertEquals(Collections.emptySet(), TimeScapeStateStore.decodePurchasedItems(""));
    }

    @Test
    public void malformedPurchasedItemDoesNotDiscardValidEntries() {
        assertEquals(
                new HashSet<>(Arrays.asList(1351, 6739)),
                TimeScapeStateStore.decodePurchasedItems("1351,bad,6739"));
    }
}
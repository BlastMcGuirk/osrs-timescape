package com.timescape.interaction;

import com.google.gson.Gson;
import com.timescape.item.ItemCatalog;
import com.timescape.item.TimeScapeItem;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WoodcuttingToolPolicyTest {
    private final ItemCatalog itemCatalog = ItemCatalog.load(new Gson());

    @Test
    public void ignoresMissingAndUncatalogedTools() {
        assertTrue(findLocked(Collections.singletonList(-1), 99, Collections.emptySet()).isEmpty());
    }

    @Test
    public void returnsLockedUsableAxe() {
        List<TimeScapeItem> locked = findLocked(Collections.singletonList(1351), 1, Collections.emptySet());

        assertEquals(1, locked.size());
        assertEquals("bronze axe", locked.get(0).getName());
    }

    @Test
    public void allowsPurchasedAxe() {
        assertTrue(findLocked(Collections.singletonList(1351), 1, Collections.singleton(1351)).isEmpty());
    }

    @Test
    public void lockedUsableAxeBlocksAlongsideUnlockedAxe() {
        List<TimeScapeItem> locked = findLocked(Arrays.asList(1351, 1359), 99, Collections.singleton(1351));

        assertEquals(1, locked.size());
        assertEquals("rune axe", locked.get(0).getName());
    }

    @Test
    public void ignoresLockedAxeAboveRealLevel() {
        assertTrue(findLocked(Collections.singletonList(1359), 40, Collections.emptySet()).isEmpty());
    }

    @Test
    public void collapsesAxeVariationsToOneUnlock() {
        List<TimeScapeItem> locked = findLocked(Arrays.asList(6739, 25378, 30352), 99, Collections.emptySet());

        assertEquals(1, locked.size());
        assertEquals(6739, locked.get(0).getCanonicalId());
    }

    private List<TimeScapeItem> findLocked(List<Integer> itemIds, int level, Set<Integer> purchasedItems) {
        return WoodcuttingToolPolicy.findLockedUsableAxes(itemIds, level, itemCatalog, purchasedItems);
    }
}
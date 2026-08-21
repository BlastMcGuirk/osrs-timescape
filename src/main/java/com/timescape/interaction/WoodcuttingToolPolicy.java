package com.timescape.interaction;

import com.timescape.item.ItemCatalog;
import com.timescape.item.ItemPurchase;
import com.timescape.item.TimeScapeItem;
import com.timescape.item.ToolType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Evaluates the locked axes that RuneScape could use for woodcutting. */
public final class WoodcuttingToolPolicy {
    private WoodcuttingToolPolicy() {
    }

    public static List<TimeScapeItem> findLockedUsableAxes(
            Iterable<Integer> carriedItemIds,
            int realWoodcuttingLevel,
            ItemCatalog itemCatalog,
            Set<Integer> purchasedItems) {
        Map<Integer, TimeScapeItem> lockedAxes = new LinkedHashMap<>();
        for (int itemId : carriedItemIds) {
            TimeScapeItem item = itemCatalog.findById(itemId);
            if (item == null
                    || !item.hasToolType(ToolType.WOODCUTTING_AXE)
                    || item.getMinimumLevel() > realWoodcuttingLevel
                    || !ItemPurchase.isLocked(itemId, itemCatalog, purchasedItems)) {
                continue;
            }

            lockedAxes.put(item.getCanonicalId(), item);
        }

        return Collections.unmodifiableList(new ArrayList<>(lockedAxes.values()));
    }
}
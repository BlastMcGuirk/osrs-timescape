package com.timescape.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JSON-backed definition of an unlockable item and all equivalent RuneScape
 * item IDs.
 */
public final class TimeScapeItem {
    private String name;
    private List<Integer> ids;
    private String examine;
    private long cost;
    private List<ToolType> toolTypes;
    private Integer minimumLevel;

    public String getName() {
        return name;
    }

    List<Integer> getIds() {
        return ids;
    }

    public String getExamine() {
        return examine;
    }

    public long getCost() {
        return cost;
    }

    public List<ToolType> getToolTypes() {
        return toolTypes == null ? Collections.emptyList() : toolTypes;
    }

    public boolean hasToolType(ToolType toolType) {
        return getToolTypes().contains(toolType);
    }

    public int getMinimumLevel() {
        return minimumLevel == null ? 1 : minimumLevel;
    }

    /** Returns the stable ID used to record a purchase for every item variation. */
    public int getCanonicalId() {
        return ids.get(0);
    }

    /**
     * Validates required catalog data and freezes the ID list after Gson hydration.
     */
    void validate() {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (ids == null || ids.isEmpty() || ids.contains(null)) {
            throw new IllegalArgumentException("Item " + name + " must have at least one valid id");
        }
        if (cost < 0L) {
            throw new IllegalArgumentException("Item " + name + " must not have a negative cost");
        }
        if ((toolTypes == null) != (minimumLevel == null)) {
            throw new IllegalArgumentException("Item " + name + " must define both toolTypes and minimumLevel");
        }
        if (toolTypes != null && (toolTypes.isEmpty() || toolTypes.contains(null))) {
            throw new IllegalArgumentException("Item " + name + " must have at least one valid tool type");
        }
        if (minimumLevel != null && minimumLevel < 1) {
            throw new IllegalArgumentException("Item " + name + " must have a positive minimum level");
        }

        ids = Collections.unmodifiableList(new ArrayList<>(ids));
        if (toolTypes != null) {
            toolTypes = Collections.unmodifiableList(new ArrayList<>(toolTypes));
        }
    }
}
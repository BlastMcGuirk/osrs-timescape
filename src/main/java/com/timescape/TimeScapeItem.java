package com.timescape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class TimeScapeItem {
    private String name;
    private List<Integer> ids;
    private String examine;
    private long cost;
    private String imageUrl;

    String getName() {
        return name;
    }

    List<Integer> getIds() {
        return ids;
    }

    String getExamine() {
        return examine;
    }

    long getCost() {
        return cost;
    }

    String getImageUrl() {
        return imageUrl;
    }

    int getCanonicalId() {
        return ids.get(0);
    }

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

        ids = Collections.unmodifiableList(new ArrayList<>(ids));
    }
}
package com.timescape.item;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Loads, validates, indexes, and searches the bundled TimeScape item
 * definitions.
 */
public final class ItemCatalog {
    private static final Type ITEM_LIST_TYPE = new TypeToken<List<TimeScapeItem>>() {
    }.getType();

    private final List<TimeScapeItem> items;
    private final Map<Integer, TimeScapeItem> itemsById;

    private ItemCatalog(List<TimeScapeItem> items) {
        List<TimeScapeItem> validatedItems = new ArrayList<>(items);
        Map<Integer, TimeScapeItem> indexedItems = new HashMap<>();
        for (TimeScapeItem item : validatedItems) {
            item.validate();
            for (int id : item.getIds()) {
                if (indexedItems.put(id, item) != null) {
                    throw new IllegalArgumentException("Duplicate item id " + id);
                }
            }
        }
        this.items = Collections.unmodifiableList(validatedItems);
        this.itemsById = Collections.unmodifiableMap(indexedItems);
    }

    /** Loads the catalog from the bundled {@code items.json} resource. */
    public static ItemCatalog load(Gson gson) {
        InputStream stream = ItemCatalog.class.getResourceAsStream("/items.json");
        if (stream == null) {
            throw new IllegalStateException("Missing items.json");
        }

        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return fromReader(gson, reader);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read items.json", exception);
        }
    }

    static ItemCatalog fromReader(Gson gson, Reader reader) {
        List<TimeScapeItem> parsedItems = gson.fromJson(reader, ITEM_LIST_TYPE);
        if (parsedItems == null) {
            throw new IllegalArgumentException("Item catalog must contain a JSON array");
        }
        return new ItemCatalog(parsedItems);
    }

    List<TimeScapeItem> getItems() {
        return items;
    }

    /** Finds an item by either its canonical ID or any listed variation ID. */
    public TimeScapeItem findById(int itemId) {
        return itemsById.get(itemId);
    }

    public List<TimeScapeItem> search(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ENGLISH);
        if (normalizedQuery.isEmpty()) {
            return items;
        }

        List<TimeScapeItem> matches = new ArrayList<>();
        for (TimeScapeItem item : items) {
            if (item.getName().toLowerCase(Locale.ENGLISH).contains(normalizedQuery)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}
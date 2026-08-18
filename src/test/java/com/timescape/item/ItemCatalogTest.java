package com.timescape.item;

import com.google.gson.Gson;
import java.io.StringReader;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class ItemCatalogTest {
    @Test
    public void loadsBundledCatalogAndIndexesEveryVariation() {
        ItemCatalog catalog = ItemCatalog.load(new Gson());

        TimeScapeItem dragonAxe = catalog.findById(6739);
        assertEquals("Dragon axe", dragonAxe.getName());
        assertEquals(6739, dragonAxe.getCanonicalId());
        assertSame(dragonAxe, catalog.findById(25378));
        assertSame(dragonAxe, catalog.findById(30352));
        assertNull(catalog.findById(-1));
    }

    @Test
    public void searchesNamesCaseInsensitively() {
        ItemCatalog catalog = ItemCatalog.load(new Gson());

        assertEquals(4, catalog.search("axe").size());
        assertEquals("Dragon axe", catalog.search(" DRAGON ").get(0).getName());
        assertEquals(0, catalog.search("pickaxe").size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateVariationIds() {
        String json = "[{\"name\":\"one\",\"ids\":[1],\"cost\":1},"
                + "{\"name\":\"two\",\"ids\":[1],\"cost\":1}]";

        ItemCatalog.fromReader(new Gson(), new StringReader(json));
    }
}
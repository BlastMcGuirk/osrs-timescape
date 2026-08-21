package com.timescape.item;

import com.google.gson.Gson;
import java.io.StringReader;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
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
    public void ranksPrefixMatchesFirstAndSortsEachGroupAlphabetically() {
        ItemCatalog catalog = ItemCatalog.load(new Gson());

        List<String> names = catalog.search("b").stream()
                .map(TimeScapeItem::getName)
                .collect(Collectors.toList());

        assertEquals(Arrays.asList(
                "black axe",
                "black felling axe",
                "bronze axe",
                "bronze felling axe"), names);
        assertEquals(Arrays.asList("bronze axe", "bronze felling axe"), catalog.search("bron").stream()
                .map(TimeScapeItem::getName)
                .collect(Collectors.toList()));
        assertEquals("Dragon axe", catalog.search(" DRAGON ").get(0).getName());
        assertEquals(0, catalog.search("pickaxe").size());
        assertSame(catalog.findById(6739), catalog.findByName(" dragon AXE "));
        assertNull(catalog.findByName("pickaxe"));
    }

    @Test
    public void loadsValidatedToolMetadata() {
        String json = "[{\"name\":\"Bronze axe\",\"ids\":[1351],\"cost\":60,"
                + "\"toolTypes\":[\"WOODCUTTING_AXE\"],\"minimumLevel\":1}]";

        TimeScapeItem axe = ItemCatalog.fromReader(new Gson(), new StringReader(json)).findById(1351);

        assertEquals(1, axe.getToolTypes().size());
        assertEquals(ToolType.WOODCUTTING_AXE, axe.getToolTypes().get(0));
        assertEquals(1, axe.getMinimumLevel());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void freezesToolTypesAfterLoading() {
        ItemCatalog.load(new Gson()).findById(1351).getToolTypes().clear();
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsIncompleteToolMetadata() {
        String json = "[{\"name\":\"Bronze axe\",\"ids\":[1351],\"cost\":60,"
                + "\"toolTypes\":[\"WOODCUTTING_AXE\"]}]";

        ItemCatalog.fromReader(new Gson(), new StringReader(json));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateVariationIds() {
        String json = "[{\"name\":\"one\",\"ids\":[1],\"cost\":1},"
                + "{\"name\":\"two\",\"ids\":[1],\"cost\":1}]";

        ItemCatalog.fromReader(new Gson(), new StringReader(json));
    }
}
package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Golden master: compares the evolution of a very large number of items over several days
 * with a reference output generated from the original code.
 *
 * To regenerate the reference (only when a behavior change is intended):
 * {@code ./mvnw test -Dgolden.update=true -Dtest=GoldenMasterTest}
 */
class GoldenMasterTest {

    private static final String[] NAMES = {
            "+5 Dexterity Vest",
            "Aged Brie",
            "Sulfuras, Hand of Ragnaros",
            "Backstage passes to a TAFKAL80ETC concert" };
    private static final int DAYS = 3;
    private static final Path REFERENCE = Paths.get("src/test/resources/golden-master.txt");

    @Test
    void behaviorMatchesTheGoldenMaster() throws IOException {
        String actual = simulate();

        if (Boolean.getBoolean("golden.update")) {
            Files.createDirectories(REFERENCE.getParent());
            Files.write(REFERENCE, actual.getBytes(StandardCharsets.UTF_8));
        }

        String expected = new String(Files.readAllBytes(REFERENCE), StandardCharsets.UTF_8);
        assertEquals(expected, actual);
    }

    private static String simulate() {
        StringBuilder out = new StringBuilder();
        for (String name : NAMES) {
            for (int sellIn = -2; sellIn <= 15; sellIn++) {
                for (int quality = 0; quality <= 50; quality++) {
                    simulateOne(out, name, sellIn, quality);
                }
            }
        }
        // Sulfuras is legendary: its quality is 80.
        for (int sellIn = -2; sellIn <= 15; sellIn++) {
            simulateOne(out, "Sulfuras, Hand of Ragnaros", sellIn, 80);
        }
        return out.toString();
    }

    private static void simulateOne(StringBuilder out, String name, int sellIn, int quality) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[] { item });
        out.append(item);
        for (int day = 1; day <= DAYS; day++) {
            app.updateQuality();
            out.append(" -> ").append(item.sellIn).append(',').append(item.quality);
        }
        out.append('\n');
    }
}

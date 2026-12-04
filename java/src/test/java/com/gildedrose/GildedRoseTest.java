package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Characterization tests: they freeze the current behavior of {@link GildedRose#updateQuality()}
 * so that it can be refactored without regressions.
 */
class GildedRoseTest {

    private static final String AGED_BRIE = "Aged Brie";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";
    private static final String CONJURED = "Conjured Mana Cake";
    private static final String NORMAL = "+5 Dexterity Vest";

    private static Item updateOnce(String name, int sellIn, int quality) {
        Item item = new Item(name, sellIn, quality);
        new GildedRose(new Item[] { item }).updateQuality();
        return item;
    }

    private static void assertState(Item item, int expectedSellIn, int expectedQuality) {
        assertEquals(expectedSellIn, item.sellIn, "sellIn");
        assertEquals(expectedQuality, item.quality, "quality");
    }

    // --- Normal item ---

    @Test
    void normalItemLosesOneQualityAndOneSellInPerDay() {
        assertState(updateOnce(NORMAL, 10, 20), 9, 19);
    }

    @Test
    void normalItemLosesTwoQualityOncePastSellByDate() {
        assertState(updateOnce(NORMAL, 0, 20), -1, 18);
    }

    @Test
    void normalItemKeepsDegradingTwiceAsFastWhenAlreadyExpired() {
        assertState(updateOnce(NORMAL, -5, 20), -6, 18);
    }

    @Test
    void normalItemQualityIsNeverNegative() {
        assertState(updateOnce(NORMAL, 5, 0), 4, 0);
    }

    @Test
    void expiredNormalItemQualityIsNeverNegative() {
        assertState(updateOnce(NORMAL, 0, 1), -1, 0);
        assertState(updateOnce(NORMAL, -1, 0), -2, 0);
    }

    // --- Aged Brie ---

    @Test
    void agedBrieGainsOneQualityPerDay() {
        assertState(updateOnce(AGED_BRIE, 5, 10), 4, 11);
    }

    @Test
    void agedBrieGainsTwoQualityOncePastSellByDate() {
        assertState(updateOnce(AGED_BRIE, 0, 10), -1, 12);
    }

    @Test
    void agedBrieQualityNeverExceedsFifty() {
        assertState(updateOnce(AGED_BRIE, 5, 50), 4, 50);
    }

    @Test
    void expiredAgedBrieQualityNeverExceedsFifty() {
        assertState(updateOnce(AGED_BRIE, 0, 49), -1, 50);
        assertState(updateOnce(AGED_BRIE, -1, 50), -2, 50);
    }

    // --- Sulfuras ---

    @Test
    void sulfurasNeverChanges() {
        assertState(updateOnce(SULFURAS, 0, 80), 0, 80);
    }

    @Test
    void sulfurasNeverChangesEvenWithNegativeSellIn() {
        assertState(updateOnce(SULFURAS, -1, 80), -1, 80);
    }

    // --- Backstage passes ---

    @Test
    void backstagePassGainsOneQualityWhenMoreThanTenDaysLeft() {
        assertState(updateOnce(BACKSTAGE, 15, 20), 14, 21);
        assertState(updateOnce(BACKSTAGE, 11, 20), 10, 21);
    }

    @Test
    void backstagePassGainsTwoQualityWhenTenDaysOrLess() {
        assertState(updateOnce(BACKSTAGE, 10, 20), 9, 22);
        assertState(updateOnce(BACKSTAGE, 6, 20), 5, 22);
    }

    @Test
    void backstagePassGainsThreeQualityWhenFiveDaysOrLess() {
        assertState(updateOnce(BACKSTAGE, 5, 20), 4, 23);
        assertState(updateOnce(BACKSTAGE, 1, 20), 0, 23);
    }

    @Test
    void backstagePassDropsToZeroAfterTheConcert() {
        assertState(updateOnce(BACKSTAGE, 0, 20), -1, 0);
        assertState(updateOnce(BACKSTAGE, -1, 20), -2, 0);
    }

    @Test
    void backstagePassQualityNeverExceedsFifty() {
        assertState(updateOnce(BACKSTAGE, 15, 50), 14, 50);
        assertState(updateOnce(BACKSTAGE, 10, 49), 9, 50);
        assertState(updateOnce(BACKSTAGE, 5, 48), 4, 50);
    }

    // --- Conjured items ---

    @Test
    void conjuredItemLosesTwoQualityPerDay() {
        assertState(updateOnce(CONJURED, 10, 20), 9, 18);
    }

    @Test
    void conjuredItemLosesFourQualityOncePastSellByDate() {
        assertState(updateOnce(CONJURED, 0, 20), -1, 16);
        assertState(updateOnce(CONJURED, -3, 20), -4, 16);
    }

    @Test
    void conjuredItemQualityIsNeverNegative() {
        assertState(updateOnce(CONJURED, 5, 1), 4, 0);
        assertState(updateOnce(CONJURED, 5, 0), 4, 0);
        assertState(updateOnce(CONJURED, 0, 3), -1, 0);
    }

    @Test
    void anyItemWhoseNameStartsWithConjuredIsConjured() {
        assertState(updateOnce("Conjured Elixir of the Mongoose", 5, 10), 4, 8);
    }

    // --- Several items / several days ---

    @Test
    void eachItemOfTheInventoryIsUpdatedIndependently() {
        Item[] items = {
                new Item(NORMAL, 10, 20),
                new Item(AGED_BRIE, 2, 0),
                new Item(SULFURAS, 0, 80) };
        new GildedRose(items).updateQuality();

        assertState(items[0], 9, 19);
        assertState(items[1], 1, 1);
        assertState(items[2], 0, 80);
    }

    @Test
    void normalItemDegradesOverSeveralDaysAcrossTheSellByDate() {
        Item item = new Item(NORMAL, 2, 10);
        GildedRose app = new GildedRose(new Item[] { item });

        app.updateQuality(); // 1, 9
        app.updateQuality(); // 0, 8
        assertState(item, 0, 8);

        app.updateQuality(); // -1, 6
        assertState(item, -1, 6);
    }

    @Test
    void emptyInventoryIsSupported() {
        new GildedRose(new Item[0]).updateQuality();
    }

    // --- Invalid input is reported, not hidden ---

    @Test
    void nullInventoryIsRejectedAtConstruction() {
        assertThrows(NullPointerException.class, () -> new GildedRose(null));
    }

    @Test
    void nullItemIsRejected() {
        GildedRose app = new GildedRose(new Item[] { null });
        assertThrows(NullPointerException.class, app::updateQuality);
    }

    @Test
    void itemWithoutNameIsRejected() {
        GildedRose app = new GildedRose(new Item[] { new Item(null, 5, 10) });
        assertThrows(NullPointerException.class, app::updateQuality);
    }
}

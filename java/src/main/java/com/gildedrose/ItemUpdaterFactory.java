package com.gildedrose;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Chooses the {@link ItemUpdater} matching an item.
 */
class ItemUpdaterFactory {
    private static final String AGED_BRIE = "Aged Brie";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String BACKSTAGE_PASSES = "Backstage passes to a TAFKAL80ETC concert";
    private static final String CONJURED_PREFIX = "Conjured";

    private static final ItemUpdater DEFAULT_UPDATER = new DegradingItemUpdater(1);
    private static final ItemUpdater CONJURED_UPDATER = new DegradingItemUpdater(2);
    private static final Map<String, ItemUpdater> UPDATERS_BY_NAME = new HashMap<>();

    static {
        UPDATERS_BY_NAME.put(AGED_BRIE, new AgedBrieUpdater());
        UPDATERS_BY_NAME.put(SULFURAS, new SulfurasUpdater());
        UPDATERS_BY_NAME.put(BACKSTAGE_PASSES, new BackstagePassUpdater());
    }

    ItemUpdater updaterFor(Item item) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(item.name, "item name");

        ItemUpdater updater = UPDATERS_BY_NAME.get(item.name);
        if (updater != null) {
            return updater;
        }

        return item.name.startsWith(CONJURED_PREFIX) ? CONJURED_UPDATER : DEFAULT_UPDATER;
    }
}

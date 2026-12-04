package com.gildedrose;

import java.util.Objects;

class GildedRose {
    private final ItemUpdaterFactory updaterFactory = new ItemUpdaterFactory();

    final Item[] items;

    public GildedRose(Item[] items) {
        this.items = Objects.requireNonNull(items, "items");
    }

    public void updateQuality() {
        for (Item item : items) {
            updaterFactory.updaterFor(item).update(item);
        }
    }
}

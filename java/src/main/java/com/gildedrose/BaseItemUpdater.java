package com.gildedrose;

/**
 * Template of a daily update: the quality changes, the sell-in date decreases,
 * then an expired item gets a second quality adjustment.
 * Subclasses only define how their quality evolves.
 */
abstract class BaseItemUpdater implements ItemUpdater {
    private static final int MIN_QUALITY = 0;
    private static final int MAX_QUALITY = 50;

    @Override
    public void update(Item item) {
        updateQualityForTheDay(item);
        item.sellIn = item.sellIn - 1;

        if (isExpired(item)) {
            updateQualityOnceExpired(item);
        }
    }

    protected abstract void updateQualityForTheDay(Item item);

    protected abstract void updateQualityOnceExpired(Item item);

    protected static void increaseQuality(Item item) {
        if (item.quality < MAX_QUALITY) {
            item.quality = item.quality + 1;
        }
    }

    protected static void decreaseQuality(Item item, int amount) {
        if (item.quality > MIN_QUALITY) {
            item.quality = Math.max(MIN_QUALITY, item.quality - amount);
        }
    }

    protected static void resetQuality(Item item) {
        item.quality = MIN_QUALITY;
    }

    private static boolean isExpired(Item item) {
        return item.sellIn < 0;
    }
}

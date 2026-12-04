package com.gildedrose;

class BackstagePassUpdater extends BaseItemUpdater {
    private static final int DOUBLE_INCREASE_THRESHOLD = 11;
    private static final int TRIPLE_INCREASE_THRESHOLD = 6;

    @Override
    protected void updateQualityForTheDay(Item item) {
        increaseQuality(item);

        if (item.sellIn < DOUBLE_INCREASE_THRESHOLD) {
            increaseQuality(item);
        }

        if (item.sellIn < TRIPLE_INCREASE_THRESHOLD) {
            increaseQuality(item);
        }
    }

    @Override
    protected void updateQualityOnceExpired(Item item) {
        resetQuality(item);
    }
}

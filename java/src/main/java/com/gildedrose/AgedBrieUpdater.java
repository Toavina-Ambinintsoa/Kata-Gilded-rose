package com.gildedrose;

class AgedBrieUpdater extends BaseItemUpdater {

    @Override
    protected void updateQualityForTheDay(Item item) {
        increaseQuality(item);
    }

    @Override
    protected void updateQualityOnceExpired(Item item) {
        increaseQuality(item);
    }
}

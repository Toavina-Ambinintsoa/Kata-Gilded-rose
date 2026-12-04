package com.gildedrose;

/**
 * An item that loses quality every day, and loses it twice as fast once expired
 * (the daily loss is applied a second time after the sell-by date).
 * The rate is the quality lost per day (1 for a normal item, 2 for a conjured one).
 */
class DegradingItemUpdater extends BaseItemUpdater {
    private final int dailyRate;

    DegradingItemUpdater(int dailyRate) {
        this.dailyRate = dailyRate;
    }

    @Override
    protected void updateQualityForTheDay(Item item) {
        decreaseQuality(item, dailyRate);
    }

    @Override
    protected void updateQualityOnceExpired(Item item) {
        decreaseQuality(item, dailyRate);
    }
}

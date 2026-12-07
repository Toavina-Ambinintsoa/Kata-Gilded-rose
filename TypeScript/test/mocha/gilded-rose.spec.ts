import { expect } from 'chai';
import { Item, GildedRose } from '@/gilded-rose';

/**
 * Characterization tests: they freeze the current behavior of GildedRose.updateQuality()
 * so that it can be refactored without regressions.
 * (Port of GildedRoseTest.java)
 */
const AGED_BRIE = 'Aged Brie';
const SULFURAS = 'Sulfuras, Hand of Ragnaros';
const BACKSTAGE = 'Backstage passes to a TAFKAL80ETC concert';
const CONJURED = 'Conjured Mana Cake';
const NORMAL = '+5 Dexterity Vest';

function updateOnce(name: string, sellIn: number, quality: number): Item {
  const item = new Item(name, sellIn, quality);
  new GildedRose([item]).updateQuality();
  return item;
}

function assertState(item: Item, expectedSellIn: number, expectedQuality: number): void {
  expect(item.sellIn).to.equal(expectedSellIn);
  expect(item.quality).to.equal(expectedQuality);
}

describe('Gilded Rose', () => {
  // --- Normal item ---

  it('normalItemLosesOneQualityAndOneSellInPerDay', () => {
    assertState(updateOnce(NORMAL, 10, 20), 9, 19);
  });

  it('normalItemLosesTwoQualityOncePastSellByDate', () => {
    assertState(updateOnce(NORMAL, 0, 20), -1, 18);
  });

  it('normalItemKeepsDegradingTwiceAsFastWhenAlreadyExpired', () => {
    assertState(updateOnce(NORMAL, -5, 20), -6, 18);
  });

  it('normalItemQualityIsNeverNegative', () => {
    assertState(updateOnce(NORMAL, 5, 0), 4, 0);
  });

  it('expiredNormalItemQualityIsNeverNegative', () => {
    assertState(updateOnce(NORMAL, 0, 1), -1, 0);
    assertState(updateOnce(NORMAL, -1, 0), -2, 0);
  });

  // --- Aged Brie ---

  it('agedBrieGainsOneQualityPerDay', () => {
    assertState(updateOnce(AGED_BRIE, 5, 10), 4, 11);
  });

  it('agedBrieGainsTwoQualityOncePastSellByDate', () => {
    assertState(updateOnce(AGED_BRIE, 0, 10), -1, 12);
  });

  it('agedBrieQualityNeverExceedsFifty', () => {
    assertState(updateOnce(AGED_BRIE, 5, 50), 4, 50);
  });

  it('expiredAgedBrieQualityNeverExceedsFifty', () => {
    assertState(updateOnce(AGED_BRIE, 0, 49), -1, 50);
    assertState(updateOnce(AGED_BRIE, -1, 50), -2, 50);
  });

  // --- Sulfuras ---

  it('sulfurasNeverChanges', () => {
    assertState(updateOnce(SULFURAS, 0, 80), 0, 80);
  });

  it('sulfurasNeverChangesEvenWithNegativeSellIn', () => {
    assertState(updateOnce(SULFURAS, -1, 80), -1, 80);
  });

  // --- Backstage passes ---

  it('backstagePassGainsOneQualityWhenMoreThanTenDaysLeft', () => {
    assertState(updateOnce(BACKSTAGE, 15, 20), 14, 21);
    assertState(updateOnce(BACKSTAGE, 11, 20), 10, 21);
  });

  it('backstagePassGainsTwoQualityWhenTenDaysOrLess', () => {
    assertState(updateOnce(BACKSTAGE, 10, 20), 9, 22);
    assertState(updateOnce(BACKSTAGE, 6, 20), 5, 22);
  });

  it('backstagePassGainsThreeQualityWhenFiveDaysOrLess', () => {
    assertState(updateOnce(BACKSTAGE, 5, 20), 4, 23);
    assertState(updateOnce(BACKSTAGE, 1, 20), 0, 23);
  });

  it('backstagePassDropsToZeroAfterTheConcert', () => {
    assertState(updateOnce(BACKSTAGE, 0, 20), -1, 0);
    assertState(updateOnce(BACKSTAGE, -1, 20), -2, 0);
  });

  it('backstagePassQualityNeverExceedsFifty', () => {
    assertState(updateOnce(BACKSTAGE, 15, 50), 14, 50);
    assertState(updateOnce(BACKSTAGE, 10, 49), 9, 50);
    assertState(updateOnce(BACKSTAGE, 5, 48), 4, 50);
  });

  // --- Conjured items ---

  it('conjuredItemLosesTwoQualityPerDay', () => {
    assertState(updateOnce(CONJURED, 10, 20), 9, 18);
  });

  it('conjuredItemLosesFourQualityOncePastSellByDate', () => {
    assertState(updateOnce(CONJURED, 0, 20), -1, 16);
    assertState(updateOnce(CONJURED, -3, 20), -4, 16);
  });

  it('conjuredItemQualityIsNeverNegative', () => {
    assertState(updateOnce(CONJURED, 5, 1), 4, 0);
    assertState(updateOnce(CONJURED, 5, 0), 4, 0);
    assertState(updateOnce(CONJURED, 0, 3), -1, 0);
  });

  it('anyItemWhoseNameStartsWithConjuredIsConjured', () => {
    assertState(updateOnce('Conjured Elixir of the Mongoose', 5, 10), 4, 8);
  });

  // --- Several items / several days ---

  it('eachItemOfTheInventoryIsUpdatedIndependently', () => {
    const items = [
      new Item(NORMAL, 10, 20),
      new Item(AGED_BRIE, 2, 0),
      new Item(SULFURAS, 0, 80),
    ];
    new GildedRose(items).updateQuality();

    assertState(items[0], 9, 19);
    assertState(items[1], 1, 1);
    assertState(items[2], 0, 80);
  });

  it('normalItemDegradesOverSeveralDaysAcrossTheSellByDate', () => {
    const item = new Item(NORMAL, 2, 10);
    const app = new GildedRose([item]);

    app.updateQuality(); // 1, 9
    app.updateQuality(); // 0, 8
    assertState(item, 0, 8);

    app.updateQuality(); // -1, 6
    assertState(item, -1, 6);
  });

  it('emptyInventoryIsSupported', () => {
    expect(new GildedRose([]).updateQuality()).to.deep.equal([]);
  });

  it('defaultsToAnEmptyInventory', () => {
    expect(new GildedRose().items).to.deep.equal([]);
  });

  // --- Invalid input is reported, not hidden ---
  // (In TypeScript the Java NullPointerException is a TypeError.)

  it('nullInventoryIsRejectedAtConstruction', () => {
    expect(() => new GildedRose(null as unknown as Item[])).to.throw(TypeError);
  });

  it('nullItemIsRejected', () => {
    const app = new GildedRose([null as unknown as Item]);
    expect(() => app.updateQuality()).to.throw(TypeError);
  });

  it('itemWithoutNameIsRejected', () => {
    const app = new GildedRose([new Item(null, 5, 10)]);
    expect(() => app.updateQuality()).to.throw(TypeError);
  });
});
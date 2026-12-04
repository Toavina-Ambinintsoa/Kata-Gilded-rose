import type { Item } from './gilded-rose';
import type { ItemUpdater } from './item-updater';
import { AgedBrieUpdater } from './aged-brie-updater';
import { BackstagePassUpdater } from './backstage-pass-updater';
import { ConjuredItemUpdater } from './conjured-item-updater';
import { NormalItemUpdater } from './normal-item-updater';
import { SulfurasUpdater } from './sulfuras-updater';

const AGED_BRIE = 'Aged Brie';
const SULFURAS = 'Sulfuras, Hand of Ragnaros';
const BACKSTAGE_PASSES = 'Backstage passes to a TAFKAL80ETC concert';
const CONJURED_PREFIX = 'Conjured';

/**
 * Chooses the ItemUpdater matching an item.
 */
export class ItemUpdaterFactory {
  private readonly defaultUpdater: ItemUpdater = new NormalItemUpdater();
  private readonly conjuredUpdater: ItemUpdater = new ConjuredItemUpdater();
  private readonly updatersByName: { [name: string]: ItemUpdater } = {
    [AGED_BRIE]: new AgedBrieUpdater(),
    [SULFURAS]: new SulfurasUpdater(),
    [BACKSTAGE_PASSES]: new BackstagePassUpdater(),
  };

  updaterFor(item: Item): ItemUpdater {
    if (Object.prototype.hasOwnProperty.call(this.updatersByName, item.name)) {
      return this.updatersByName[item.name];
    }

    return item.name.indexOf(CONJURED_PREFIX) === 0 ? this.conjuredUpdater : this.defaultUpdater;
  }
}

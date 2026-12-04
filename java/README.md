# Gilded Rose starting position in Java

## Run the TextTest Fixture from Command-Line

```
./gradlew -q text
```

### Specify Number of Days

For e.g. 10 days:

```
./gradlew -q text --args 10
```

You should make sure the gradle commands shown above work when you execute them in a terminal before trying to use TextTest (see below).


## Run the TextTest approval test that comes with this project

There are instructions in the [TextTest Readme](../texttests/README.md) for setting up TextTest. What's unusual for the Java version is there are two executables listed in [config.gr](../texttests/config.gr) for Java. The first uses Gradle wrapped in a python script. Uncomment these lines to use it:

    executable:${TEXTTEST_HOME}/Java/texttest_rig.py
    interpreter:python

The other relies on your CLASSPATH being set correctly in [environment.gr](../texttests/environment.gr). Uncomment these lines to use it instead:

    executable:com.gildedrose.TexttestFixture
    interpreter:java


## Refactoring notes

`GildedRose.updateQuality()` was refactored step by step, protected by characterization tests and a golden master
(`GoldenMasterTest`), and the "Conjured" feature was added. `Item` is left untouched, as the kata requires.

- `GildedRose` only delegates: for each item, `ItemUpdaterFactory` picks an `ItemUpdater` and applies it.
- `BaseItemUpdater` holds the shared daily template (update quality, decrease `sellIn`, adjust once expired) and the
  quality bounds (0 to 50). Subclasses only define how quality evolves.
- One updater per behavior: `DegradingItemUpdater` (normal and conjured items, with a rate of 1 or 2),
  `AgedBrieUpdater`, `BackstagePassUpdater` and `SulfurasUpdater`.
- Items whose name starts with `Conjured` degrade twice as fast.
- A new item type is added by writing an updater and registering it in `ItemUpdaterFactory`.
- A `null` inventory, a `null` item or an item without a name is rejected with a `NullPointerException`.

Run the tests with `./mvnw test`. To regenerate the golden master after an intended behavior change:
`./mvnw test -Dgolden.update=true -Dtest=GoldenMasterTest`.

# TreeMap for Swing (Kotlin)

The TreeMap API in a Swing application written in Kotlin: a treemap of the 2000 largest public companies, grouped by
sector and industry, sized by market value, colored by profits on a diverging palette, with the company names shrunk to
fit their cells, and a panel of settings (group by, size, color, layout algorithm, rendering) that the treemap follows.

The API calls are in `Demo.main`:

```kotlin
val treeMap: AbstractTreeMap<Int, String> = DefaultTreeMap(dataFrame)
val model = treeMap.model!!
val settings = model.settings
settings.groupByColumns = listOf("Sector", "Industry")
settings.sizeColumn = "Market Value"
settings.colorColumn = "Profits"
model.getColorMap("Profits")!!.palette = PaletteFactory.instance["negpos"]!!.getPalette()
settings.getColumnSettings("Company").setLabelingResizeTextToFitShape(true)
```

The view of the treemap is a Swing `JComponent`: `treeMap.component.nativeComponent`.

The data is the Forbes Global 2000 of 2021 (`Forbes Global 2000 - 2021.json`): one row per company, with its sector,
industry, continent, country, market value, revenue, profits and assets.

## Run

Requires a JDK 21 or later.

```
./gradlew run
```

## Within the Macrofocus repository

```
./gradlew :treemap-kotlin-swing:run
```

uses the sources of the libraries instead of their release (`localDependencies=true`).

The developer guide of the TreeMap libraries: https://www.treemap.com/documentation/libraries/

# Food Commodities

A Starsector 0.98a mod that adds faction-flavoured food commodities and the **Central Kitchen**, a structure industry that produces them, plus the **Consumer Market** that buys them.

Version 0.2.1 — experimental build.

## Requirements

- Starsector **0.98a-RC8**
- No other mods required. This mod does not use LazyLib, MagicLib, LunaLib, Nexerelin or any other library — only the game's own API and the log4j that ships with the game.

## Commodities

| Commodity | Id | Base price | Tags | Source |
|---|---|---|---|---|
| Unit Banquet Hotpot | `foodc_heghotpot` | 35 | military, food | Central Kitchen (Hegemony / Diktat) |
| Le Homard Bleu Impérial | `foodc_tritaclobster` | 32 | exotic, luxury | Central Kitchen (Tri-Tachyon) |
| Artisanal Organic Food | `foodc_ludcartisian` | 50 | military, food | Central Kitchen (Luddic / Independent / player) |
| Mix Spice Stew | `foodc_permixspicestrew` | 24 | food | Central Kitchen (Persean League) |
| "Blast" Mix-them-All | `foodc_pirfoodmix` | 15 | food | Central Kitchen (pirates) |
| Antique White Bottle Baijiu | `foodc_collectablebaijiu` | 5000 | exotic, luxury, nonecon | Salvage only |

All six have codex descriptions in `data/strings/descriptions.csv`.

## Central Kitchen

`foodc_central_kitchen` — tagged `structure`, so it **does not use up an industry slot** (the same way a Waystation doesn't). Buildable by the player on any colony with a population industry.

It produces the specialty of the faction that owns the market **at the moment the industry is created**, and keeps making it from then on — capturing a world does not change what its kitchen produces. A kitchen built later on a new colony follows whoever founds that colony.

| Faction | Produces |
|---|---|
| Hegemony, Sindrian Diktat | Unit Banquet Hotpot |
| Tri-Tachyon | Le Homard Bleu Impérial |
| Persean League | Mix Spice Stew |
| Pirates | "Blast" Mix-them-All |
| Luddic Church, Luddic Path, Knights of Ludd, Independent, player, unknown factions | Artisanal Organic Food |

### Full output

```
units = max(1, round(((market size - 1) + farmland bonus) / divisor)) * size mult
```

- `farmland bonus` is +1 on `farmland_rich` / `farmland_bountiful`
- `divisor` is 1.5, and 1.8 for the blue lobster dish
- `size mult` is `market size / 2`: **x2 on size 4-5, x3 on size 6-7, x4 on size 8-9**
- the same `size mult` applies to every ingredient below, so the recipe ratios stay the same

### Inputs

Each kitchen requests only its recipe ingredients. The ingredient with the lowest **fraction of demand supplied** sets the production limit.

```
output = floor(capacity × min(1, available_1 / required_1, available_2 / required_2, ...))
```

Capacity includes production bonuses. Ingredient demand includes standard reductions. A waived input (effective demand of zero) imposes no limit. A required input with no stock stops production. A missing commodity record counts as zero stock.

For example, a size-8 Tri-Tachyon kitchen without bonuses can produce 16 units. It needs 4 lobster, 4 artisanal food and 8 luxury goods. With 2 lobster, 4 artisanal food and 4 luxury goods it produces 8 units. Two half-supplied ingredients still allow half output. Restocking immediately restores capacity on the next calculation.

| Produces | Requires |
|---|---|
| Unit Banquet Hotpot | food, organics, domestic goods |
| Mix Spice Stew | food, organics, domestic goods |
| Artisanal Organic Food | domestic goods, organics |
| Le Homard Bleu Impérial | lobster (Volturnian), Artisanal Organic Food, luxury goods |
| "Blast" Mix-them-All | food, organics |

Ingredient quantities scale with market size:

| Ingredient | Amount |
|---|---|
| food, organics | `max(1, round((size - 2) / 2))` |
| domestic goods, luxury goods | `max(1, (size - 4) / 2)` |
| lobster, Artisanal Organic Food | `max(1, (size - 5) / 2)` |


## Consumer Market

`foodc_consumer_market` is a mandatory background structure on each populated colony of size 3 or larger. It uses no industry slot. Players cannot build or shut it down.

The mod checks for missing Consumer Markets on load, at player founding and on each economy tick. This covers new NPC colonies, settlements that grow to size 3 and saves in which the structure was previously removed. A colony still waiting for its population industry qualifies once that industry exists.

Base demand per food before AI core and administrator reductions follows this schedule.

| Colony size | Demand per food |
|---|---|
| 3 | 1 |
| 4 | 2 |
| 5 | 2 |
| 6 | 3 |
| 7 | 4 |
| 8 | 5 |

Above size 8, each additional size adds one unit. Stability requires at least one unit of each relevant food even if its modified demand falls to zero.

- **+2** when the four staples and lobster dish meet their adjusted thresholds.
- **+1** when the four staples meet their thresholds and lobster falls short.
- **0** when any staple falls short or the Consumer Market is disrupted.

## Existing campaigns

The first installation seeds Central Kitchens on non-player markets with a population industry, size 4 or larger, and farming, aquaculture or light industry. The `$foodc.centralKitchensInstalled` flag protects the player's decision to remove a kitchen. Only Consumer Markets are repaired automatically.

On upgrade from 0.1, kitchens stop requesting non-recipe foods. Existing 0.2 kitchens retain their specialty. Older kitchens without a recorded specialty adopt their owner's recipe on first application. The mod replaces old colonization listeners with one transient listener on each load.

## Baijiu: salvage only

The Antique White Bottle Baijiu is not produced by any industry and has no market demand. It is tagged `nonecon`, which puts it in the same category as AI cores and blueprints: it exists as cargo but never appears in market trade.

It is found through salvage. `data/campaign/procgen/drop_groups.csv` adds it to two vanilla drop groups:

- `extended` — derelict salvage, weight 2
- `goods` — habitat and cargo wreck salvage, weight 2

## Notes on pricing

Market prices in 0.98 are calculated from local supply and demand. `base price` in `commodities.csv` is a valuation figure used for cargo value, salvage value, raid value and the codex — changing it does not by itself change what a market pays for the good. If a commodity has no demand on a market, its sell price there is 0 no matter what the base price is.

## Building from source

Requires a **JDK 17** (Starsector 0.98 runs on Java 17).

```
build.bat
```

The script clears the generated `out/classes` directory before each build and replaces the installed JAR only after packaging succeeds. It compiles everything under `src/` against `starsector-core/starfarer.api.jar` and `starsector-core/log4j-1.2.9.jar`, then packs the classes into `jars/FoodCommodities.jar`. Both paths are relative to the mod folder, so the mod must stay inside `Starsector/mods/`.

The jar is loaded through `mod_info.json`:

```json
"jars": ["jars/FoodCommodities.jar"],
"modPlugin": "foodc.FoodcModPlugin"
```

## Project layout

```
Food Commodities/
├── mod_info.json
├── build.bat
├── jars/FoodCommodities.jar
├── src/foodc/
│   ├── FoodcModPlugin.java           entry point, startup self-check
│   ├── FoodcColonizationListener.java handles colony founding and economy ticks
│   └── econ/
│       ├── CentralKitchen.java       recipes and ingredient-limited output
│       ├── ConsumerMarket.java       background demand for the mod's foods
│       ├── FoodcFoods.java           commodity ids and faction -> specialty map
│       └── FoodcMarketInstaller.java seeds kitchens and repairs Consumer Markets
├── data/
│   ├── campaign/commodities.csv
│   ├── campaign/industries.csv
│   ├── campaign/procgen/drop_groups.csv
│   └── strings/descriptions.csv
└── graphics/
    ├── foodc_items/*.png             80x80 commodity icons
    └── industries/*.png             190x95 industry images
```

All data files use the standard Starsector merge: the mod only adds its own rows and never modifies a core file.

## Compatibility

- The mod is purely additive: new commodities, two structures, and extra rows in existing drop groups.
- It can be enabled on an existing campaign; the game will show the usual "mods changed" warning and the kitchens are added on first load.
- Changing any CSV requires a **game restart** — commodity and industry specs are read once at startup.
- No known conflicts. Nothing here replaces vanilla industries, so mods that alter population or trade should coexist with it; the Central Kitchen only reads the market and adds its own supply and demand entries.

## Debugging

On startup the log (`starsector.log`) shows a self-check:

```
foodc.FoodcModPlugin - commodity ok: foodc_heghotpot (Unit Banquet Hotpot, base price 35)
...
foodc.FoodcModPlugin - industry ok: foodc_central_kitchen (Central Kitchen, plugin foodc.econ.CentralKitchen)
foodc.FoodcModPlugin - industry ok: foodc_consumer_market (Consumer Market, plugin foodc.econ.ConsumerMarket)
foodc.econ.FoodcMarketInstaller - Central Kitchens installed on N markets.
foodc.econ.FoodcMarketInstaller - Consumer Markets installed on M markets.
```

If a commodity or the industry spec is missing, the log says so explicitly instead.

## License

- **Code** (`src/`, and the compiled `jars/FoodCommodities.jar`) is released under the MIT License — see `LICENSE`.
- **Artwork** (`graphics/`) and the written commodity descriptions are licensed CC BY-NC-SA 4.0: credit the author, don't sell them, and share derivatives under the same terms.

In practice: fork it, change the numbers, rip out the parts you don't like. A message saying you did would be appreciated, and please credit the original — but that is a courtesy request, not a condition of the MIT license.

## Credits

Author: DietrichT.

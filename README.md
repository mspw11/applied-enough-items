# Applied Enough Items

Brings JEI's ingredient order to Applied Energistics 2 storage terminals.

AE2 sorts its terminals its own way. JEI sorts the way you actually expect. This mod makes them agree: items and fluids in ME terminals, ME chests and other AE2 storage screens are grouped by mod and ordered like JEI's ingredient list.

Client-side only. No blocks, items, menus or packets are added, and a server is free to run without it.

## Features

- **JEI order in AE2** — grouped by mod (`minecraft` first), then by creative-inventory position, which is the order JEI itself builds its ingredient list from.
- **Four sort modes** — JEI, item name, stored amount, mod. The sort button in the terminal cycles through them (right-click cycles backwards).
- **Locale-aware name sort** — Chinese names are ordered by pinyin instead of Unicode code point, so "按名称" finally looks like it means something. English and other languages use their own collation rules.
- **Remembers your choice** — the mode is stored in `config/applied_enough_items-client.json`. There is deliberately no config-screen entry: the button in the terminal is the only place it changes, so the two can never disagree.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1+ |
| Applied Energistics 2 | 19.2+ |
| Just Enough Items | optional |

JEI is optional at runtime: the ordering is reimplemented here, not delegated to JEI's API. Install it anyway if you want to compare the two lists side by side — which is the whole point of the mod.

## Installation

Drop the jar into your `mods` folder. Nothing else to configure.

## How the JEI order is built

JEI sorts ingredients in stages, each one only breaking ties left by the previous:

1. ingredient type (items before fluids),
2. mod name (vanilla first, then display name),
3. position in the creative inventory.

The creative inventory position is taken from the same source JEI uses: every `CATEGORY` tab built with operator permissions, plus the items exposed only through a tab's search page. Tabs tagged `hidden_from_recipe_viewers` are deliberately **not** skipped — those items still sit in AE2 storage and need a position, otherwise they would all pile up at the end of the list.

## Compatibility notes

- Any item that never appears in a creative tab (loot-only or datapack items) has no JEI position; it is sorted after the mod's tabbed items, by name.
- Subtype variants that share one creative slot (potions, enchanted books) fall back to name order instead of hash order.
- Mods whose creative tab crashes while building are skipped individually and logged, instead of taking the whole list down.

## Building

```bash
./gradlew build
```

The jar lands in `build/libs`. A JDK 21 is required; the Gradle wrapper downloads the rest.

## License

Licensed under the GNU LGPL v3.0, same as the upstream project. See `LICENSE`.

Originally created by **AqumpusAXY** and **JasmineRain**. This is a port to Minecraft 1.21.1 / NeoForge. Contains code derived from Applied Energistics 2.

# Applied Enough Items

|             |                         |
| ----------- | ----------------------- |
| **English** | [简体中文](README.zh-CN.md) |

> **Upstream:** [Applied Enough Items](https://github.com/AquentisAXY/applied-enough-items) by AqumpusAXY and JasmineRain, for Minecraft 1.20.1 / Forge. This repository is the 1.21.1 / NeoForge port.

Brings JEI's ingredient order to Applied Energistics 2 storage terminals.

AE2 sorts its terminals its own way. JEI sorts the way you actually expect. This mod makes them agree: items and fluids in ME terminals, ME chests and other AE2 storage screens are grouped by mod and ordered like JEI's ingredient list.

Client-side only. 

## Features

- **JEI order in AE2** — grouped by mod (`minecraft` first), then by creative-inventory position, which is the order JEI builds its ingredient list from.
- **Four sort modes** — JEI, item name, stored amount, mod. The sort button in the terminal cycles through them; right-click cycles backwards.
- **JEI is optional** — the ordering is reimplemented here, not delegated to JEI's API.

## Requirements

|                       |                         |
| --------------------- | ----------------------- |
| Minecraft             | 1.21.1                  |
| Loader                | NeoForge 21.1+          |
| Applied Energistics 2 | 19.2+ (the 1.21.1 line) |
| Just Enough Items     | optional                |

JEI is optional at runtime: install it if you want to compare the two lists side by side, which is the whole point of the mod. It is not needed for the ordering to work.

## Installation

Drop the jar into your `mods` folder.

If you run a dedicated server, the mod only needs to be on the client. Installing it on the server is harmless — every mixin is registered for the client side only.

## How the JEI order is built

JEI sorts ingredients in stages, each one only breaking ties left by the previous:

1. mod name (vanilla first, then display name),
2. ingredient type (items before fluids),
3. position in the creative inventory.

The creative-inventory position comes from the same source JEI uses: every `CATEGORY` tab built with operator permissions, plus the items exposed only through a tab's search page. Tabs tagged `hidden_from_recipe_viewers` are deliberately **not** skipped — those items still sit in AE2 storage and need a position, otherwise they would all pile up at the end of the list.

A final name comparison breaks the remaining ties: subtype variants that share one creative slot (potions, enchanted books) and items that never appear in a creative tab at all. Without it, their order would follow hash-map iteration and jump around between refreshes.

## Configuration

The chosen mode lives in `config/applied_enough_items-client.json`:

```json
{
  "sortOrder": "jei"
}
```

Valid values are `jei`, `name`, `amount` and `mod`, lower case. Editing the file while the game is closed works; an unrecognised value silently falls back to `jei` instead of breaking the terminal.

There is no entry in the mod config screen on purpose: the terminal button is the only place the value changes, so there is no second place that could disagree with it.

## Compatibility notes

- Any item that never appears in a creative tab (loot-only or datapack items) is sorted after the mod's tabbed items, by name.
- Subtype variants that share one creative slot (potions, enchanted books) fall back to name order instead of hash order.
- Mods whose creative tab throws while being built are skipped individually and logged, instead of taking the whole list down.
- Third-party terminals that reuse AE2's `Repo` will follow these sort rules. Only screens extending `MEStorageScreen` get the replaced button; a screen with its own toolbar keeps AE2's original button.
- Do not run this alongside another mod that also replaces AE2's comparator — which one wins would depend on load order.

## Building

```bash
./gradlew build
```

The jar lands in `build/libs`. A JDK 21 is required; the Gradle wrapper downloads the rest.

Maintainer notes — module layout, mixin list, data flow, performance numbers and troubleshooting — are in [`docs/TECHNICAL.md`](docs/TECHNICAL.md) (Chinese).

## License

Licensed under the GNU LGPL v3.0, same as the upstream project. See [`LICENSE`](LICENSE).

Originally created by **AqumpusAXY** and **JasmineRain** in [`applied-enough-items`](https://github.com/AquentisAXY/applied-enough-items). Contains code derived from Applied Energistics 2.

---
title: Commands & Permissions
nav_order: 3
---

# Commands & Permissions

[← Home](index.md)

## Commands

The root command is `/unlimitedenchant` (alias: `/ue`). All commands require `unlimitedenchant.admin`.

Every command saves the config immediately. `/ue help` lists the commands in-game. Hover over one for details and
click it to fill it in.

### `/ue get`

```
/ue get <enchantment>
```

Shows an enchantment's current max level, weight, anvil cost, and enchanting table costs. Values that differ from
vanilla show the vanilla value next to them, and values changed in the config since startup show what they'll be after
a restart.

### `/ue set`

```
/ue set <enchantment> <level>
/ue set <enchantment> <option> <value>
```

Changes an enchantment's options in [`enchantments`](config.md#enchantments).

| Option      | Value               | Description                                 |
|-------------|---------------------|---------------------------------------------|
| `maxLevel`  | `0` - `255`         | Maximum level, `0` disables the enchantment |
| `weight`    | `1` - `1024`        | How common the enchantment is               |
| `anvilCost` | `0` - `1024`        | Base anvil cost                             |
| `minCost`   | `<base> <perLevel>` | Lowest enchanting power for each level      |
| `maxCost`   | `<base> <perLevel>` | Highest enchanting power for each level     |

```
/ue set minecraft:sharpness 10
/ue set minecraft:mending 0
/ue set minecraft:mending weight 5
/ue set minecraft:sharpness minCost 1 11
```

> The change is saved immediately but only takes effect after a server restart.

### `/ue blacklist`

```
/ue blacklist set <enchantment> <maxLevel>
/ue blacklist set <enchantment> all
/ue blacklist remove <enchantment>
/ue blacklist enable
/ue blacklist disable
```

Manages the global [blacklist](config.md#blacklistblacklist), which applies to every item.

| Subcommand | Description                                                                               |
|------------|-------------------------------------------------------------------------------------------|
| `set`      | Caps the enchantment at `<maxLevel>` (`0` - `255`), `all` (or `0`) blacklists every level |
| `remove`   | Removes the enchantment's cap                                                             |
| `enable`   | Turns the global blacklist on                                                             |
| `disable`  | Turns the global blacklist off                                                            |

```
/ue blacklist set minecraft:sharpness 3
/ue blacklist set minecraft:mending all
/ue blacklist enable
```

Changes take effect immediately. If the blacklist is disabled, you'll be reminded to enable it.

### `/ue blacklist item`

```
/ue blacklist item set <item> <enchantment> <maxLevel>
/ue blacklist item set <item> <enchantment> all
/ue blacklist item remove <item> <enchantment>
/ue blacklist item enable
/ue blacklist item disable
```

Manages the [per-item blacklist](config.md#blacklistper-item), which only applies to one item type. Works the same way
as `/ue blacklist`.

```
/ue blacklist item set minecraft:diamond_sword minecraft:mending all
/ue blacklist item set minecraft:wooden_shovel minecraft:efficiency 3
/ue blacklist item enable
```

If the enchantment has a global cap while the global blacklist is enabled, you'll be told that the global cap takes
priority.

### `/ue reload`

```
/ue reload
```

Reloads the config. Anvil and blacklist settings apply immediately. Changes to `enchantments` still need a server
restart.

### `/ue help`

Lists every command.

## Permissions

| Permission                                 | Description                                                                                    |
|--------------------------------------------|------------------------------------------------------------------------------------------------|
| `unlimitedenchant.admin`                   | Use all `/ue` commands.                                                                        |
| `unlimitedenchant.anvil.free`              | All anvil operations cost 0 levels. The anvil title shows `(Free)`.                            |
| `unlimitedenchant.anvil.ignore-cost-limit` | No "Too Expensive!" limit at all, ignores [`anvil.maximum-cost`](config.md#anvilmaximum-cost). |

Anvil permissions have no effect on players in Creative mode.

---
title: Configuration
nav_order: 2
---

# Configuration

[← Home](index.md)

The config is at `plugins/UnlimitedEnchant/config.yml`. It is created the first time the server starts.

- Changes to [`enchantments`](#enchantments) only apply after a server restart.
- Everything else (anvil and blacklist settings) applies after [`/ue reload`](commands.md#ue-reload) or a restart.

## Overview

```yaml
config-version: 3
anvil:
  allow-expensive-repairs: false
  maximum-cost: 39
  rename:
    fixed-cost: false
    cost: 1
blacklist:
  enabled: false
  blacklist: { }
  per-item-enabled: false
  per-item: { }
  remove-enchantment: false
  reroll-trades: true
  enforcement:
    inventory: true
    trades: true
    held-items: false
enchantments:
  minecraft:sharpness:
    max-level: 5
    weight: 10
  # ...every registered enchantment
```

| Option                                                                | Type    | Default        |
|-----------------------------------------------------------------------|---------|----------------|
| [`config-version`](#config-version)                                   | number  | `3`            |
| [`anvil.allow-expensive-repairs`](#anvilallow-expensive-repairs)      | boolean | `false`        |
| [`anvil.maximum-cost`](#anvilmaximum-cost)                            | number  | `39`           |
| [`anvil.rename.fixed-cost`](#anvilrenamefixed-cost)                   | boolean | `false`        |
| [`anvil.rename.cost`](#anvilrenamecost)                               | number  | `1`            |
| [`blacklist.enabled`](#blacklistenabled)                              | boolean | `false`        |
| [`blacklist.blacklist`](#blacklistblacklist)                          | map     | empty          |
| [`blacklist.per-item-enabled`](#blacklistper-item-enabled)            | boolean | `false`        |
| [`blacklist.per-item`](#blacklistper-item)                            | map     | empty          |
| [`blacklist.remove-enchantment`](#blacklistremove-enchantment)        | boolean | `false`        |
| [`blacklist.reroll-trades`](#blacklistreroll-trades)                  | boolean | `true`         |
| [`blacklist.enforcement.inventory`](#blacklistenforcementinventory)   | boolean | `true`         |
| [`blacklist.enforcement.trades`](#blacklistenforcementtrades)         | boolean | `true`         |
| [`blacklist.enforcement.held-items`](#blacklistenforcementheld-items) | boolean | `false`        |
| [`enchantments`](#enchantments)                                       | map     | vanilla values |

---

## `config-version`

Used to update older config files automatically. **Do not change this.** Older configs (including the
`enchantment-levels` format) are converted on startup, and a backup of the old file is saved next to it.

---

## Anvil

### `anvil.allow-expensive-repairs`

Normally, the anvil refuses any operation costing 40 levels or more and shows "Too Expensive!". When this is
`true`, operations are allowed up to [`maximum-cost`](#anvilmaximum-cost) instead.

Useful when you've increased enchantment levels since combining high-level items can get expensive.

### `anvil.maximum-cost`

The highest cost (in levels) a repair can have while `allow-expensive-repairs` is enabled.
The vanilla limit is `39`. This option has no effect if `allow-expensive-repairs` is `false`.

### `anvil.rename.fixed-cost`

When `true`, renaming an item (with nothing in the second slot) always costs [`rename.cost`](#anvilrenamecost)
no matter how many times the item has already been modified in an anvil.

### `anvil.rename.cost`

The cost in levels for renaming while `fixed-cost` is enabled. `0` makes renaming free.

> Players with the `unlimitedenchant.anvil.free` or `unlimitedenchant.anvil.ignore-cost-limit` permission bypass these
> settings. See [Commands & Permissions](commands.md). Players in creative mode are never affected.

---

## Blacklist

The blacklist caps how high an enchantment's level can be on items players have without changing the enchantment
itself. Unlike disabling an enchantment, it also fixes items that already exist.

A cap is the highest level that is still allowed:

| Cap | Effect                                                                           |
|-----|----------------------------------------------------------------------------------|
| `3` | Levels 1 to 3 are allowed. Anything higher is lowered to 3.                      |
| `0` | Every level is blacklisted. The enchantment is removed entirely from every item. |

Items are fixed when they're clicked in an inventory or picked up (see [`enforcement`](#blacklistenforcementinventory)),
anvils refuse to produce items over a cap, and villager trades are adjusted when their menu is opened.

### `blacklist.enabled`

Turns the global [`blacklist`](#blacklistblacklist) on or off, also available as
[`/ue blacklist enable|disable`](commands.md#ue-blacklist).

### `blacklist.blacklist`

Caps that apply to every item.

```yaml
blacklist:
  enabled: true
  blacklist:
    minecraft:mending: 0          # removed from every item
    minecraft:bane_of_arthropods: 3
```

### `blacklist.per-item-enabled`

Turns the [`per-item`](#blacklistper-item) caps on or off, also available as
[`/ue blacklist item enable|disable`](commands.md#ue-blacklist-item).

### `blacklist.per-item`

Caps that only apply to one item type.

```yaml
blacklist:
  per-item-enabled: true
  per-item:
    minecraft:diamond_sword:
      minecraft:mending: 0
    minecraft:wooden_shovel:
      minecraft:efficiency: 3
```

> If an enchantment has a cap in both the global blacklist and the per-item blacklist, and the global blacklist is
> enabled, the global cap will be used.

### `blacklist.remove-enchantment`

When `true`, an enchantment that is over its cap is removed from the item entirely rather than being lowered to the cap.

### `blacklist.reroll-trades`

Villager and wandering trader offers with an enchantment over its cap are always lowered to the cap. Enchanted books
are repriced for their new level.

If a book's enchantment can't stay at all (a cap of `0`, or [`remove-enchantment`](#blacklistremove-enchantment) is
on), then:

| Value   | Effect                                                                             |
|---------|------------------------------------------------------------------------------------|
| `true`  | The trade is rerolled to a different tradeable enchantment, like a villager would. |
| `false` | The trade is removed                                                               |

### `blacklist.enforcement.inventory`

Fix items when they're clicked in an inventory or picked up off the ground.

### `blacklist.enforcement.trades`

Fix villager and wandering trader offers when their trading menu is opened.

### `blacklist.enforcement.held-items`

Fix the items in a player's hands when they attack or break a block. The attack or block break is canceled
if anything was changed. This is usually not needed if `inventory` is on.

---

## `enchantments`

Options for each enchantment keyed by its full ID (`namespace:name`). Every enchantment on the server is added
automatically on startup, including enchantments from plugins and data packs, with its vanilla `max-level` and
`weight` filled in.

```yaml
enchantments:
  minecraft:sharpness:
    max-level: 10
    weight: 10
  minecraft:mending:
    max-level: 0        # disabled
    weight: 2
  someplugin:lifesteal:
    max-level: 3
    weight: 5
    anvil-cost: 4
    min-cost:
      base: 15
      per-level: 9
    max-cost:
      base: 65
      per-level: 9
```

Any option that is missing uses the vanilla value.

| Option       | Range                  | Effect                                                                                                                                                               |
|--------------|------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `max-level`  | `0` - `255`            | The maximum level. `0` disables the enchantment entirely.                                                                                                            |
| `weight`     | `1` - `1024`           | How likely the enchantment is to be picked in enchanting tables and loot. Higher is more common.                                                                     |
| `anvil-cost` | `0` - `1024`           | Base cost of applying it in an anvil, multiplied by the level. Halved when it comes from a book. `0` is free when combining items, but books still cost 1 per level. |
| `min-cost`   | `base` and `per-level` | The lowest enchanting power that can roll each level: `base + per-level × (level - 1)`.                                                                              |
| `max-cost`   | `base` and `per-level` | The highest enchanting power that can roll each level. It uses the same formula as `min-cost`.                                                                       |

Values outside the range are clamped and a warning is logged.

> **Disabling doesn't remove existing copies.** Enchantments already on items, in villager trades, or in unlooted loot
> chests will not change. Use the [blacklist](#blacklist) with a cap of `0` for that.

### Warnings on startup

The config is checked on every startup and [`/ue reload`](commands.md#ue-reload). The console will tell you about any
problems.

- Enchantment or item IDs that don't exist. They are ignored.
- Levels that can never be rolled because `max-cost` is below `min-cost`.
- Levels that need more enchanting power than an enchanting table can reach. They can still come from other sources.
- Enchantments that are blacklisted at `0` for every item but still enabled.

For the full list of vanilla enchantment names, see the
[Minecraft Wiki](https://minecraft.wiki/w/Java_Edition_data_values#Enchantments).

You can also change these values in-game with [`/ue set`](commands.md#ue-set). A restart is still required for any
enchantment changes.

[![Discord](https://discordapp.com/api/guilds/959153592869224579/widget.png?style=banner2)](https://discord.gg/qpc69BUeDe)

<!-- modrinth_exclude.start -->
![Open Issues](https://img.shields.io/github/issues/Elephant1214/UnlimitedEnchant?style=for-the-badge)
![Stars](https://img.shields.io/github/stars/Elephant1214/UnlimitedEnchant?style=for-the-badge)
[![Modrinth](https://img.shields.io/modrinth/dt/unlimitedenchant?style=for-the-badge&logo=modrinth)](https://modrinth.com/plugin/unlimitedenchant)
<!-- modrinth_exclude.end -->

# Unlimited Enchant

Change and disable the maximum level of any registered enchantment on your server, whether from vanilla, a plugin, or a
data pack.

## Features

- Increase or decrease the maximum level, or disable, any registered enchantment
- Change how common an enchantment is, its anvil cost, and its enchanting table costs
- New enchantments from plugins and data packs are added to the config automatically
- Blacklist enchantment levels globally or per item, fixing items players already have and automatically adjusting villager trades
- Change the maximum price for an operation in the anvil
- Make renames always cost the same regardless of how many times an item has been modified (including making it free)
- `/ue` commands for in-game configuration (enchantment changes require a restart to apply)

## Quick start

1. Put the jar in `plugins/` and start the server.
2. Edit `plugins/UnlimitedEnchant/config.yml`.
3. Restart the server.

> **⚠ Do not use `/reload` or PlugMan.** Enchantment changes are applied while the server boots. This is due to how
> the game works and a full restart is the only way to apply them. Anvil and blacklist settings can be reloaded at any time with
> [`/ue reload`](https://elephant1214.github.io/UnlimitedEnchant/commands.html#ue-reload).

## Documentation

Full config reference, commands, and permissions: https://elephant1214.github.io/UnlimitedEnchant/

## Compatibility

Paper and Purpur, 1.21.4 - 26.4. Requires Java 21, 25 for 26.1 and newer.

## Support

[Issues](https://github.com/Elephant1214/UnlimitedEnchant/issues) · [Discord](https://discord.gg/qpc69BUeDe)
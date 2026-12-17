@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryKey
import me.elephant1214.unlimitedenchant.PLUGIN_PREFIX
import me.elephant1214.unlimitedenchant.adventureKey
import me.elephant1214.unlimitedenchant.config.BlacklistConfig
import me.elephant1214.unlimitedenchant.config.ConfigHolder
import me.elephant1214.unlimitedenchant.placeholder
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemType

fun LiteralArgumentBuilder<Source>.blacklistItem(configHolder: ConfigHolder) {
    literal("enable") {
        exec { ctx ->
            val config = configHolder.config
            if (config.blacklist.perItemEnabled)
                fail("<prefix> <red>The per-item enchantment blacklist is already enabled", PLUGIN_PREFIX)

            config.blacklist.perItemEnabled = true
            configHolder.save()

            ctx.source.sender.sendRichMessage(
                "<prefix> <#CCCCCC>The per-item enchantment blacklist is now <bold><green>enabled",
                PLUGIN_PREFIX,
            )
        }
    }

    literal("disable") {
        exec { ctx ->
            val config = configHolder.config
            if (!config.blacklist.perItemEnabled)
                fail("<prefix> <red>The per-item enchantment blacklist is already disabled", PLUGIN_PREFIX)

            config.blacklist.perItemEnabled = false
            configHolder.save()

            ctx.source.sender.sendRichMessage(
                "<prefix> <#CCCCCC>The per-item enchantment blacklist is now <bold><red>disabled",
                PLUGIN_PREFIX
            )
        }
    }

    literal("set") {
        argument("itemType", ArgumentTypes.resource(RegistryKey.ITEM)) {
            argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
                argument("maxLevel", IntegerArgumentType.integer(0, 255)) {
                    suggests { ctx, builder ->
                        val enchantment = ctx.arg<Enchantment>("enchantment")
                        (0 until enchantment.maxLevel)
                            .map(Int::toString)
                            .filter { it.startsWith(builder.remaining) }
                            .forEach(builder::suggest)
                        builder.buildFuture()
                    }
                    exec { ctx ->
                        setItemBlacklist(
                            configHolder,
                            ctx.source.sender,
                            ctx.arg("itemType"),
                            ctx.arg("enchantment"),
                            ctx.arg("maxLevel"),
                        )
                    }
                }

                // Having a literal `all` option makes the command a bit simpler for users
                literal("all") {
                    exec { ctx ->
                        setItemBlacklist(
                            configHolder,
                            ctx.source.sender,
                            ctx.arg("itemType"),
                            ctx.arg("enchantment"),
                            0,
                        )
                    }
                }
            }
        }
    }

    literal("remove") {
        argument("itemType", ArgumentTypes.resource(RegistryKey.ITEM)) {
            argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
                suggests { ctx, builder ->
                    val itemType = ctx.arg<ItemType>("itemType")
                    val remaining = builder.remainingLowerCase
                    configHolder.config.blacklist.perItem[itemType.adventureKey]?.keys
                        ?.filter { it.asString().startsWith(remaining) || it.value().startsWith(remaining) }
                        ?.forEach { builder.suggest(it.asString()) }
                    builder.buildFuture()
                }
                exec { ctx ->
                    val itemType = ctx.arg<ItemType>("itemType")
                    val enchantment = ctx.arg<Enchantment>("enchantment")
                    val config = configHolder.config

                    if (config.blacklist.capForItem(itemType, enchantment) == null)
                        fail(
                            "<prefix> <red><enchantment> isn't blacklisted for <item-type>",
                            PLUGIN_PREFIX,
                            enchantment.placeholder(),
                            itemType.placeholder(),
                        )

                    config.blacklist.removePerItem(itemType, enchantment)
                    configHolder.save()

                    ctx.source.sender.sendRichMessage(
                        "<prefix> <#CCCCCC><enchantment> is no longer blacklisted for <item-type>",
                        PLUGIN_PREFIX, enchantment.placeholder(), itemType.placeholder(),
                    )
                    ctx.source.sender.warnGlobalCapPri(config.blacklist, enchantment)
                }
            }
        }
    }
}

private fun setItemBlacklist(
    configHolder: ConfigHolder,
    sender: CommandSender,
    itemType: ItemType,
    enchantment: Enchantment,
    maxLevel: Int
) {
    val config = configHolder.config

    if (config.blacklist.capForItem(itemType, enchantment) == maxLevel) {
        if (maxLevel == 0)
            fail(
                "<prefix> <red>All levels of <enchantment> are already blacklisted for <item-type>",
                PLUGIN_PREFIX,
                enchantment.placeholder(),
                itemType.placeholder(),
            )
        fail(
            "<prefix> <red><enchantment> is already capped at level <level> for <item-type>",
            PLUGIN_PREFIX,
            enchantment.placeholder(),
            maxLevel.placeholder("level"),
            itemType.placeholder(),
        )
    }

    config.blacklist.setPerItem(itemType, enchantment, maxLevel)
    configHolder.save()

    if (maxLevel == 0) {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC>All levels of <enchantment> are now blacklisted for <item-type>",
            PLUGIN_PREFIX, enchantment.placeholder(), itemType.placeholder(),
        )
    } else {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC><enchantment> is now capped at level <level> for <item-type>",
            PLUGIN_PREFIX, enchantment.placeholder(), maxLevel.placeholder("level"), itemType.placeholder(),
        )
    }

    if (!config.blacklist.perItemEnabled) {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC>The per-item enchantment blacklist is <red><bold>disabled</bold></red>. This won't " +
                "take effect until you run <click:suggest_command:/ue blacklist item enable>" +
                "<white>/ue blacklist item enable</white></click>.",
            PLUGIN_PREFIX,
        )
    }
    sender.warnGlobalCapPri(config.blacklist, enchantment)
}

private fun CommandSender.warnGlobalCapPri(
    blacklist: BlacklistConfig,
    enchantment: Enchantment,
) {
    val globalCap = blacklist.capFor(enchantment)
    if (blacklist.enabled && globalCap != null)
        this.sendRichMessage(
            "<prefix> <#CCCCCC><enchantment> also has a global cap of <yellow><global-cap></yellow>, which takes " +
                "priority over this.",
            PLUGIN_PREFIX, enchantment.placeholder(), globalCap.placeholder("global-cap"),
        )
}

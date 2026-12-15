@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.commands

import com.mojang.brigadier.Message
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import me.elephant1214.unlimitedenchant.PLUGIN_PREFIX
import me.elephant1214.unlimitedenchant.adventureKey
import me.elephant1214.unlimitedenchant.config.ConfigHolder
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment

fun LiteralArgumentBuilder<Source>.blacklist(configHolder: ConfigHolder) {
    literal("blacklist") {
        literal("enable") {
            exec { ctx ->
                val config = configHolder.config
                if (config.blacklist.enabled)
                    fail("<prefix> <red>The enchantment blacklist is already enabled", PLUGIN_PREFIX)

                config.blacklist.enabled = true
                configHolder.save()

                ctx.source.sender.sendRichMessage(
                    "<prefix> <#CCCCCC>The enchantment blacklist is now <bold><green>enabled",
                    PLUGIN_PREFIX
                )
            }
        }

        literal("disable") {
            exec { ctx ->
                val config = configHolder.config
                if (!config.blacklist.enabled)
                    fail("<prefix> <red>The enchantment blacklist is already disabled", PLUGIN_PREFIX)

                config.blacklist.enabled = false
                configHolder.save()

                ctx.source.sender.sendRichMessage(
                    "<prefix> <#CCCCCC>The enchantment blacklist is now <bold><red>disabled",
                    PLUGIN_PREFIX
                )
            }
        }

        literal("set") {
            argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
                suggests { _, builder ->
                    val remaining = builder.remainingLowerCase
                    val caps = configHolder.config.blacklist.blacklist
                    RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).forEach { enchantment ->
                        val key = enchantment.key()
                        if (!key.asString().startsWith(remaining) && !key.value().startsWith(remaining)) return@forEach

                        val cap = caps[key]
                        if (cap == null) builder.suggest(key.asString())
                        else builder.suggest(key.asString(), capTooltip(cap))
                    }
                    builder.buildFuture()
                }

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
                        setBlacklist(
                            configHolder,
                            ctx.source.sender,
                            ctx.arg("enchantment"),
                            ctx.arg("maxLevel"),
                        )
                    }
                }

                // Having a literal `all` option makes the command a bit simpler for users
                literal("all") {
                    exec { ctx ->
                        setBlacklist(
                            configHolder,
                            ctx.source.sender,
                            ctx.arg("enchantment"),
                            0,
                        )
                    }
                }
            }
        }

        literal("remove") {
            argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
                suggests { _, builder ->
                    val remaining = builder.remainingLowerCase
                    configHolder.config.blacklist.blacklist.keys
                        .filter { it.asString().startsWith(remaining) || it.value().startsWith(remaining) }
                        .forEach { builder.suggest(it.asString()) }
                    builder.buildFuture()
                }
                exec { ctx ->
                    val enchantment = ctx.arg<Enchantment>("enchantment")
                    val config = configHolder.config
                    val enchantmentPlaceholder = Placeholder.component("enchantment", enchantment.description())
                    if (enchantment.key() !in config.blacklist.blacklist)
                        fail("<prefix> <red><enchantment> isn't blacklisted", PLUGIN_PREFIX, enchantmentPlaceholder)

                    config.blacklist.remove(enchantment)
                    configHolder.save()

                    ctx.source.sender.sendRichMessage(
                        "<prefix> <#CCCCCC><enchantment> is no longer blacklisted",
                        PLUGIN_PREFIX, enchantmentPlaceholder,
                    )
                }
            }
        }
    }
}

private fun setBlacklist(configHolder: ConfigHolder, sender: CommandSender, enchantment: Enchantment, maxLevel: Int) {
    val config = configHolder.config
    val enchantmentPlaceholder = Placeholder.component("enchantment", enchantment.description())
    val levelPlaceholder = Placeholder.unparsed("level", maxLevel.toString())

    if (config.blacklist.blacklist[enchantment.adventureKey] == maxLevel) {
        if (maxLevel == 0)
            fail(
                "<prefix> <red>All levels of <enchantment> are already blacklisted",
                PLUGIN_PREFIX,
                enchantmentPlaceholder,
            )
        fail(
            "<prefix> <red><enchantment> is already capped at level <level>",
            PLUGIN_PREFIX,
            enchantmentPlaceholder,
            levelPlaceholder,
        )
    }

    config.blacklist.set(enchantment, maxLevel)
    configHolder.save()

    if (maxLevel == 0) {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC>All levels of <enchantment> are now blacklisted",
            PLUGIN_PREFIX, enchantmentPlaceholder,
        )
    } else {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC><enchantment> is now capped at level <level>",
            PLUGIN_PREFIX, enchantmentPlaceholder, levelPlaceholder,
        )
    }

    if (!config.blacklist.enabled) {
        sender.sendRichMessage(
            "<prefix> <#CCCCCC>The enchantment blacklist is <red><bold>disabled</bold></red>. This won't take effect " +
                "until you run <click:suggest_command:/ue blacklist enable><white>/ue blacklist enable</white></click>.",
            PLUGIN_PREFIX,
        )
    }
}

private fun capTooltip(cap: Int): Message = MessageComponentSerializer.message().serialize(
    Component.text(if (cap == 0) "All levels blacklisted" else "Capped at level $cap")
)

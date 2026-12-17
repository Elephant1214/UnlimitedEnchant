@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import me.elephant1214.unlimitedenchant.MINI_MESSAGE
import me.elephant1214.unlimitedenchant.PLUGIN_PREFIX
import me.elephant1214.unlimitedenchant.config.ConfigHolder
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextColor

fun LiteralArgumentBuilder<Source>.reload(configHolder: ConfigHolder) = literal("reload") {
    exec { ctx ->
        configHolder.reload()
        ctx.source.sender.sendRichMessage(
            "<prefix> <#CCCCCC>Reloaded! A restart is still required for any changes in the `enchantments` section " +
                "of the config.",
            PLUGIN_PREFIX,
        )
    }
}

private class HelpEntry(
    val command: String,
    val args: String,
    val description: String,
    val details: String? = null,
)

private val HELP_ENTRIES = listOf(
    HelpEntry("/ue get", "<enchantment>", "Show an enchantment's values"),
    HelpEntry(
        "/ue set",
        "<enchantment> <option> <value>",
        "Configure an enchantment",
        "<level> or maxLevel <0-255>\nweight <1-1024>\nanvilCost <0-1024>\nminCost|maxCost <base> <perLevel>",
    ),
    HelpEntry("/ue blacklist set", "<enchantment> (all|<maxLevel>)", "Cap or block an enchantment"),
    HelpEntry("/ue blacklist remove", "<enchantment>", "Remove an enchantment from the global blacklist"),
    HelpEntry("/ue blacklist enable", "", "Turn the global blacklist on"),
    HelpEntry("/ue blacklist disable", "", "Turn the global blacklist off"),
    HelpEntry(
        "/ue blacklist item set",
        "<itemType> <enchantment> (all|<maxLevel>)",
        "Cap or block an enchantment on an item type",
    ),
    HelpEntry(
        "/ue blacklist item remove",
        "<itemType> <enchantment>",
        "Remove an enchantment's cap from an item type",
    ),
    HelpEntry("/ue blacklist item enable", "", "Turn the per-item blacklist on"),
    HelpEntry("/ue blacklist item disable", "", "Turn the per-item blacklist off"),
    HelpEntry("/ue reload", "", "Reload the config"),
)

private fun HelpEntry.toComponent(): Component {
    val hover = Component.text()
        .append(Component.text(description, TextColor.color(0xCCCCCC)))
    if (details != null) hover.appendNewline().appendNewline().append(Component.text(details, NamedTextColor.DARK_GRAY))
    hover.appendNewline().appendNewline().append(Component.text("Click to fill in", NamedTextColor.DARK_GRAY))

    val line = Component.text().append(Component.text(command, NamedTextColor.WHITE))
    if (args.isNotEmpty()) line.append(Component.text(" $args", NamedTextColor.GRAY))
    return line.hoverEvent(hover.build())
        .clickEvent(ClickEvent.suggestCommand("$command "))
        .build()
}

private val HELP_MESSAGE: Component = Component.join(
    JoinConfiguration.newlines(),
    listOf(MINI_MESSAGE.deserialize("<prefix> <white>Commands <dark_gray>(hover for details)", PLUGIN_PREFIX))
        + HELP_ENTRIES.map { it.toComponent() }
)

fun LiteralArgumentBuilder<Source>.help() = literal("help") {
    exec { ctx -> ctx.source.sender.sendMessage(HELP_MESSAGE) }
}

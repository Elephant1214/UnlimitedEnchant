@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryKey
import me.elephant1214.unlimitedenchant.*
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment

private val NOT_CACHED_MESSAGE: String = """
    <prefix> <red><key> wasn't found in the vanilla value cache. If you are sure this is a real enchantment registered
    by Minecraft, another plugin, or a datapack, <u>and was present at server start</u>, please report this on
    <github><red> or my <discord>.
""".trimIndent().replace('\n', ' ')

private val INFO_MESSAGE = """
    <prefix> <white><enchantment></white> <dark_gray>(<key>)</dark_gray>
    <gray> Max level: <level>
    <gray> Weight: <weight>
    <gray> Anvil cost: <anvil>
    <gray> Table cost: <min-base>-<max-base>, +<min-per-level>/+<max-per-level> per level
""".trimIndent()

fun LiteralArgumentBuilder<Source>.get(
    plugin: UnlimitedEnchant,
) = literal("get") {
    argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
        exec { ctx -> plugin.sendInformation(ctx.source.sender, ctx.arg("enchantment")) }
    }
}

private fun UnlimitedEnchant.sendInformation(sender: CommandSender, enchantment: Enchantment) {
    val key = enchantment.adventureKey
    val asString = Placeholder.unparsed("key", key.asString())
    val vanilla = vanillaValues[key] ?: fail(
        NOT_CACHED_MESSAGE,
        PLUGIN_PREFIX,
        asString,
        GITHUB_URL,
        DISCORD_INVITE,
    )

    val configured = config.getOptions(enchantment)
    val activeLevel = if (key in disabled) 0 else enchantment.maxLevel
    val min = enchantment.activeMinCost()
    val max = enchantment.activeMaxCost()
    sender.sendRichMessage(
        INFO_MESSAGE,
        PLUGIN_PREFIX,
        enchantment.placeholder(),
        asString,
        valueText("weight", enchantment.weight, vanilla.weight, configured?.weight),
        valueText("level", activeLevel, vanilla.maxLevel, configured?.maxLevel, ::levelText),
        valueText("anvil", enchantment.anvilCost, vanilla.anvilCost, configured?.anvilCost),
        valueText("min-base", min.base, vanilla.minCost.base, configured?.minCost?.base),
        valueText("min-per-level", min.perLevel, vanilla.minCost.perLevel, configured?.minCost?.perLevel),
        valueText("max-base", max.base, vanilla.maxCost.base, configured?.maxCost?.base),
        valueText("max-per-level", max.perLevel, vanilla.maxCost.perLevel, configured?.maxCost?.perLevel),
    )
}

private fun valueText(
    name: String,
    active: Int,
    vanilla: Int,
    configured: Int?,
    format: (Int) -> String = Int::toString,
): TagResolver.Single = Placeholder.parsed(
    name,
    buildString {
        if (active == vanilla) {
            append("<white>${format(active)}</white>")
        } else {
            append("<yellow>${format(active)}</yellow> <dark_gray>(vanilla: ${format(vanilla)})</dark_gray>")
        }
        if (configured != null && configured != active) append(" <gold>→ ${format(configured)} after restart</gold>")
    },
)

private fun levelText(level: Int) = if (level == 0) "disabled" else "$level"

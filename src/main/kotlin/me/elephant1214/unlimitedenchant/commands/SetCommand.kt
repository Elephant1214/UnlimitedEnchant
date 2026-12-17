@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryKey
import me.elephant1214.unlimitedenchant.PLUGIN_PREFIX
import me.elephant1214.unlimitedenchant.adventureKey
import me.elephant1214.unlimitedenchant.config.ConfigHolder
import me.elephant1214.unlimitedenchant.config.EnchantmentOptions
import me.elephant1214.unlimitedenchant.config.LevelCost
import me.elephant1214.unlimitedenchant.placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.enchantments.Enchantment

fun LiteralArgumentBuilder<Source>.set(configHolder: ConfigHolder) {
    literal("set") {
        argument("enchantment", ArgumentTypes.resource(RegistryKey.ENCHANTMENT)) {
            argument("level", IntegerArgumentType.integer(0, 255)) {
                exec { ctx ->
                    val level = ctx.arg<Int>("level")
                    update(ctx, configHolder, "maxLevel", level.toString()) { copy(maxLevel = level) }
                }
            }

            intField(configHolder, "maxLevel", 0, 255) { copy(maxLevel = it) }
            intField(configHolder, "weight", 1, 1024) { copy(weight = it) }
            intField(configHolder, "anvilCost", 0, 1024) { copy(anvilCost = it) }
            costField(configHolder, "minCost") { copy(minCost = it) }
            costField(configHolder, "maxCost") { copy(maxCost = it) }
        }
    }
}

private fun ArgumentBuilder<Source, *>.intField(
    configHolder: ConfigHolder,
    name: String,
    min: Int,
    max: Int,
    change: EnchantmentOptions.(Int) -> EnchantmentOptions,
) {
    literal(name) {
        argument("value", IntegerArgumentType.integer(min, max)) {
            exec { ctx ->
                val value = ctx.arg<Int>("value")
                update(ctx, configHolder, name, value.toString()) { change(value) }
            }
        }
    }
}

private fun ArgumentBuilder<Source, *>.costField(
    configHolder: ConfigHolder,
    name: String,
    change: EnchantmentOptions.(LevelCost) -> EnchantmentOptions,
) {
    literal(name) {
        argument("base", IntegerArgumentType.integer(0)) {
            argument("perLevel", IntegerArgumentType.integer(0)) {
                exec { ctx ->
                    val cost = LevelCost(ctx.arg("base"), ctx.arg("perLevel"))
                    update(ctx, configHolder, name, "${cost.base} + ${cost.perLevel}/level") { change(cost) }
                }
            }
        }
    }
}

private fun update(
    ctx: Ctx,
    configHolder: ConfigHolder,
    field: String,
    shownValue: String,
    change: EnchantmentOptions.() -> EnchantmentOptions,
) {
    val enchantment = ctx.arg<Enchantment>("enchantment")

    configHolder.config.updateOptions(enchantment.adventureKey, change)
    configHolder.save()

    ctx.source.sender.sendRichMessage(
        "<prefix> <#CCCCCC>Set <field> for <enchantment> to <value>.\n" +
            "You must restart your server for this change to take effect.",
        PLUGIN_PREFIX,
        Placeholder.unparsed("field", field),
        enchantment.placeholder(),
        Placeholder.unparsed("value", shownValue),
    )
}

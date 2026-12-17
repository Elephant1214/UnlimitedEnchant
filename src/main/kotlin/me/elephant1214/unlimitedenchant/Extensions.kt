@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant

import io.papermc.paper.registry.data.EnchantmentRegistryEntry
import io.papermc.paper.registry.event.RegistryEntryAddEvent
import me.elephant1214.unlimitedenchant.config.LevelCost
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.Keyed
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

fun Int.placeholder(key: String) = Placeholder.unparsed(key, toString())

@OptIn(ExperimentalContracts::class)
fun ItemStack?.isNullOrEmpty(): Boolean {
    contract { returns(false) implies (this@isNullOrEmpty != null) }
    return this == null || isEmpty
}

fun ItemStack.isEmptyBook() = (itemMeta as? EnchantmentStorageMeta)?.hasStoredEnchants() == false

/**
 * Gets the enchantments on this item stack. If it is an enchanted book, it gets stored enchantments.
 */
val ItemStack.allEnchantments: Map<Enchantment, Int>
    get() = (itemMeta as? EnchantmentStorageMeta)?.storedEnchants ?: enchantments

/**
 * Gets the Adventure identifier for the enchantment in the current registry event.
 */
val RegistryEntryAddEvent<Enchantment, EnchantmentRegistryEntry.Builder>.adventureKey: Key
    get() = key().key()

val Keyed.adventureKey: Key
    get() = key().key()

fun Enchantment.activeMinCost() = LevelCost(
    base = getMinModifiedCost(1),
    perLevel = getMinModifiedCost(2) - getMinModifiedCost(1),
)

fun Enchantment.activeMaxCost() = LevelCost(
    base = getMaxModifiedCost(1),
    perLevel = getMaxModifiedCost(2) - getMaxModifiedCost(1),
)

fun Enchantment.placeholder(key: String = "enchantment") = Placeholder.component(key, description())

/**
 * @return A translatable component with this [ItemType]'s name.
 */
fun ItemType.getTranslatable() = Component.translatable(translationKey())

fun ItemType.placeholder(key: String = "item-type") = Placeholder.component(key, getTranslatable())

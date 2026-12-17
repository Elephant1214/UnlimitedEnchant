@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.config

import me.elephant1214.unlimitedenchant.adventureKey
import me.elephant1214.unlimitedenchant.config.ConfigLoader.Companion.LATEST_VERSION
import net.kyori.adventure.key.Key
import org.bukkit.enchantments.Enchantment
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@Suppress("unused")
@ConfigSerializable
class UeConfig {
    /**
     * The version reference for the current config so that plugin updates won't break them.
     */
    var configVersion: Int = LATEST_VERSION
    var anvil = AnvilConfig()
    var blacklist = BlacklistConfig()

    /**
     * namespace:enchantment -> options
     */
    @Setting("enchantments")
    private var _enchantments: MutableMap<Key, EnchantmentOptions> = mutableMapOf()
    val enchantments: Map<Key, EnchantmentOptions>
        get() = _enchantments

    fun getOptions(key: Key): EnchantmentOptions? = _enchantments[key]

    fun getOptions(enchantment: Enchantment) = getOptions(enchantment.adventureKey)

    /**
     * Applies [change] to an enchantment's options, creating them if needed.
     */
    fun updateOptions(key: Key, change: EnchantmentOptions.() -> EnchantmentOptions): EnchantmentOptions =
        (_enchantments[key] ?: EnchantmentOptions()).change().also { _enchantments[key] = it }
}

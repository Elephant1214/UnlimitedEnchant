package me.elephant1214.unlimitedenchant.config

import me.elephant1214.unlimitedenchant.config.annotations.Clamp
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class EnchantmentOptions(
    @field:Clamp(min = 1, max = 1024) val weight: Int? = null,
    /**
     * `0` means disabled
     */
    @field:Clamp(min = 0, max = 255) val maxLevel: Int? = null,
    /**
     * The base cost of applying an enchantment with an anvil. Halved when from a book, then multiplied by the
     * enchantment's level.
     *
     * `0` makes it free when combining items, however the cost will still be one per enchantment level when using
     * books.
     */
    @field:Clamp(min = 0, max = 1024) val anvilCost: Int? = null,
    val minCost: LevelCost? = null,
    val maxCost: LevelCost? = null,
)

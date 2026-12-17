@file:Suppress("UnstableApiUsage")

package me.elephant1214.unlimitedenchant.config

import me.elephant1214.unlimitedenchant.adventureKey
import net.kyori.adventure.key.Key
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemType
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
class BlacklistConfig {
    var enabled: Boolean = false

    /**
     * Highest allowed level for each enchantment. Levels above the cap are removed or lowered.
     * A cap of `0` blacklists the enchantment entirely.
     */
    @Setting("blacklist")
    private var _blacklist: MutableMap<Key, Int> = mutableMapOf(
        Key.key("aqua_affinity") to 0,
        Key.key("bane_of_arthropods") to 3,
    )
    val blacklist: Map<Key, Int>
        get() = _blacklist

    var perItemEnabled: Boolean = false

    /**
     * Per-item caps. Item type to (enchantment to cap). Uses the same cap rules as [blacklist].
     */
    @Setting("per-item")
    private var _perItem: MutableMap<Key, MutableMap<Key, Int>> = mutableMapOf(
        Key.key("diamond_sword") to mutableMapOf(Key.key("mending") to 0),
        Key.key("wooden_shovel") to mutableMapOf(Key.key("efficiency") to 3),
    )
    val perItem: Map<Key, Map<Key, Int>>
        get() = _perItem

    /**
     * If `true`, any items with a blacklisted enchantment level will have the enchantment removed entirely rather
     * than decreased. Otherwise, the level on the item is decreased to the cap.
     */
    var removeEnchantment: Boolean = false

    /**
     * Trades with a blacklisted enchantment level always have it lowered to the cap (incl. per item caps).
     * Enchanted books are also repriced for the new level.
     *
     * If `true`, enchanted book trades whose enchantment is blacklisted are rerolled to a different tradeable
     * enchantment with vanilla pricing. Otherwise, those trades are removed.
     */
    var rerollTrades: Boolean = true

    var enforcement: Enforcement = Enforcement()

    val active: Boolean
        get() = enabled || perItemEnabled

    /**
     * Caps [enchantment] at [level]. Higher levels are blacklisted, `0` blacklists every level.
     */
    fun set(enchantment: Enchantment, level: Int) {
        _blacklist[enchantment.adventureKey] = level
    }

    /**
     * Removes the [enchantment] from the blacklist entirely.
     */
    fun remove(enchantment: Enchantment) {
        _blacklist.remove(enchantment.adventureKey)
    }

    /**
     * @return The cap for [enchantment] or `null` if it has none.
     */
    fun capFor(enchantment: Enchantment): Int? =
        _blacklist[enchantment.adventureKey]

    /**
     * Caps [enchantment] at [level] for [itemType]. Higher levels are blacklisted, `0` blacklists every level.
     */
    fun setPerItem(itemType: ItemType, enchantment: Enchantment, level: Int) {
        _perItem.getOrPut(itemType.adventureKey) { mutableMapOf() }[enchantment.adventureKey] = level
    }

    /**
     * Removes the [enchantment] from the per-item blacklist for this [itemType].
     */
    fun removePerItem(itemType: ItemType, enchantment: Enchantment) {
        val key = itemType.adventureKey
        val map = _perItem[key] ?: return
        map.remove(enchantment.adventureKey)
        if (map.isEmpty()) _perItem.remove(key)
    }

    /**
     * @return The cap for [enchantment] on [itemType] or `null` if it has none.
     */
    fun capForItem(itemType: ItemType, enchantment: Enchantment): Int? =
        _perItem[itemType.adventureKey]?.get(enchantment.adventureKey)

    @ConfigSerializable
    class Enforcement {
        /**
         * Fix/remove items when they're clicked in an inventory or picked up off of the ground.
         */
        var inventory: Boolean = true

        /**
         * Fix/remove villager and wandering trader offers when their menus are opened.
         */
        var trades: Boolean = true

        /**
         * Fix/remove held items when used. This only handles attacking or breaking a block unless someone requests
         * to have more cases covered. I don't see these two even really being required, though.
         */
        var heldItems: Boolean = false
    }
}
package me.elephant1214.unlimitedenchant.config

import me.elephant1214.unlimitedenchant.config.annotations.Clamp
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
class AnvilConfig {
    /**
     * Increases the maximum cost of an anvil repair to the value of [maximumCost].
     */
    var allowExpensiveRepairs: Boolean = false

    /**
     * The maximum cost (inclusive) of an anvil repair when [allowExpensiveRepairs] is true.
     */
    @field:Clamp(min = 0)
    var maximumCost: Int = 39
    var rename: Rename = Rename()

    @ConfigSerializable
    class Rename {
        /**
         * When true, all renames will always cost the value set at [cost].
         */
        var fixedCost: Boolean = false

        /**
         * `0` = free
         */
        @field:Clamp(min = 0)
        var cost: Int = 1
    }
}

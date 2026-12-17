package me.elephant1214.unlimitedenchant.bootstrap

import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import io.papermc.paper.plugin.bootstrap.BootstrapContext
import io.papermc.paper.plugin.bootstrap.PluginBootstrap
import io.papermc.paper.plugin.bootstrap.PluginProviderContext
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import io.papermc.paper.registry.RegistryKey
import io.papermc.paper.registry.TypedKey
import io.papermc.paper.registry.data.EnchantmentRegistryEntry
import io.papermc.paper.registry.event.RegistryEvents
import me.elephant1214.unlimitedenchant.UnlimitedEnchant
import me.elephant1214.unlimitedenchant.adventureKey
import me.elephant1214.unlimitedenchant.config.ConfigLoader
import me.elephant1214.unlimitedenchant.config.EnchantmentOptions
import me.elephant1214.unlimitedenchant.config.LevelCost
import me.elephant1214.unlimitedenchant.config.UeConfig
import net.kyori.adventure.key.Key
import org.bukkit.enchantments.Enchantment
import org.bukkit.plugin.java.JavaPlugin

typealias DisabledEnchantments = Set<Key>

@Suppress("UnstableApiUsage", "unused")
class UeBootstrap : PluginBootstrap {
    private lateinit var loader: ConfigLoader
    private lateinit var config: UeConfig
    private val vanillaValues = mutableMapOf<Key, VanillaValues>()
    private val disabled = mutableSetOf<TypedKey<Enchantment>>()

    override fun bootstrap(ctx: BootstrapContext) {
        loader = ConfigLoader(ctx.dataDirectory)
        config = loader.load()

        registerEnchantmentHandlers(ctx)
    }

    override fun createPlugin(ctx: PluginProviderContext): JavaPlugin {
        loader.save(config)

        return UnlimitedEnchant(
            loader,
            config,
            ImmutableMap.copyOf(vanillaValues),
            ImmutableSet.copyOf(disabled.map { it.key() }),
        )
    }

    private fun registerEnchantmentHandlers(ctx: BootstrapContext) {
        ctx.lifecycleManager.registerEventHandler(RegistryEvents.ENCHANTMENT.entryAdd().newHandler { event ->
            val builder = event.builder()
            val key = event.adventureKey
            val vanilla = VanillaValues(
                weight = builder.weight(),
                maxLevel = builder.maxLevel(),
                anvilCost = builder.anvilCost(),
                minCost = LevelCost.of(builder.minimumCost()),
                maxCost = LevelCost.of(builder.maximumCost()),
            ).also { vanillaValues[key] = it }

            // Fill in missing values from vanilla
            val settings = config.updateOptions(key) {
                copy(maxLevel = maxLevel ?: vanilla.maxLevel)
            }

            val maxLevel = settings.maxLevel ?: vanilla.maxLevel
            if (maxLevel > 0) builder.maxLevel(maxLevel) else disabled.add(event.key())

            settings.weight?.let(builder::weight)
            settings.anvilCost?.let(builder::anvilCost)
            settings.minCost?.let { builder.minimumCost(it.toEnchantmentCost()) }
            settings.maxCost?.let { builder.maximumCost(it.toEnchantmentCost()) }
        })

        ctx.lifecycleManager.registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT)) { event ->
            if (disabled.isEmpty()) return@registerEventHandler // Skip entirely if there's nothing to disable

            val registrar = event.registrar()

            registrar.allTags.forEach { (key, enchantments) ->
                val filtered = enchantments.filterNot { it in disabled }
                if (filtered.size != enchantments.size) {
                    registrar.setTag(key, filtered)
                }
            }
        }
    }

    /**
     * Fills the [EnchantmentOptions.maxLevel] if it's currently missing.
     *
     * @param key The namespaced key for the enchantment
     * @param builder The registry entry builder for the enchantment
     */
    private fun computeSettings(key: Key, builder: EnchantmentRegistryEntry.Builder): EnchantmentOptions {
        config.updateOptions(key) { if (maxLevel == null) copy(maxLevel = builder.maxLevel()) else this }
        val configured = config.getOptions(key)!!
        return configured
    }
}

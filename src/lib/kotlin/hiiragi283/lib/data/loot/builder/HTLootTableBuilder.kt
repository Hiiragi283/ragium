@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.data.loot.builder

import hiiragi283.lib.data.ConditionalBuilder
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.functions.LootItemFunction
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.8
 * @see LootTable.Builder
 */
class HTLootTableBuilder : ConditionalBuilder() {
    companion object {
        @JvmStatic
        inline fun build(builderAction: HTLootTableBuilder.() -> Unit): LootTable.Builder {
            contract {
                callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
            }
            return HTLootTableBuilder().apply(builderAction).build()
        }
    }

    // Pools
    @PublishedApi internal val pools: MutableList<LootPool.Builder> = mutableListOf()

    operator fun LootPool.Builder.unaryPlus() {
        pools += this
    }

    inline fun pool(builderAction: HTLootPoolBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +HTLootPoolBuilder.build(builderAction)
    }

    // Functions
    @PublishedApi internal val functions: MutableList<LootItemFunction.Builder> = mutableListOf()

    operator fun LootItemFunction.Builder.unaryPlus() {
        functions += this
    }

    // build
    fun build(): LootTable.Builder {
        val builder: LootTable.Builder = LootTable.lootTable()
        pools.forEach(builder::withPool)
        functions.forEach(builder::apply)
        builder.withConditions(conditions)
        return builder
    }
}

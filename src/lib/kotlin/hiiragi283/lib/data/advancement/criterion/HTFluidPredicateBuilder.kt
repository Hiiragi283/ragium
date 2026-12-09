@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.data.advancement.criterion

import hiiragi283.lib.advancement.criterion.HTFluidPredicate
import hiiragi283.lib.data.HolderAcceptor
import hiiragi283.lib.util.HTBuilderMarker
import hiiragi283.lib.util.HTDelegates
import net.minecraft.advancements.criterion.DataComponentMatchers
import net.minecraft.advancements.criterion.MinMaxBounds
import net.minecraft.core.HolderSet
import net.minecraft.world.level.material.Fluid
import java.util.Optional
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
@HTBuilderMarker
class HTFluidPredicateBuilder {
    @PublishedApi internal var fluids: Optional<HolderSet<Fluid>> by HTDelegates.optionalInitialize()

    @PublishedApi internal var amount: MinMaxBounds.Ints by HTDelegates.onceInitialize { MinMaxBounds.Ints.ANY }

    @PublishedApi internal var components: DataComponentMatchers by HTDelegates.onceInitialize { DataComponentMatchers.ANY }

    // fluids
    operator fun HolderSet<Fluid>.unaryPlus() {
        fluids = Optional.of(this)
    }

    inline fun fluids(builderAction: HolderAcceptor.FluidSetBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +HolderAcceptor.buildFluidSet(builderAction)
    }

    // amount
    operator fun MinMaxBounds.Ints.unaryPlus() {
        amount = this
    }

    // components
    operator fun DataComponentMatchers.unaryPlus() {
        components = this
    }

    inline fun components(builderAction: DataComponentMatchers.Builder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +DataComponentMatchers.Builder.components().apply(builderAction).build()
    }

    fun build(): HTFluidPredicate = HTFluidPredicate(fluids, amount, components)
}

@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.data.advancement.criterion

import hiiragi283.lib.advancement.criterion.HTFluidChangedTrigger
import hiiragi283.lib.advancement.criterion.HTFluidPredicate
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.Optional
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
class HTFluidChangeBuilder @PublishedApi internal constructor() {
    companion object {
        @JvmStatic
        inline fun build(builderAction: HTFluidChangeBuilder.() -> Unit): HTFluidChangedTrigger.TriggerInstance {
            contract {
                callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
            }
            return HTFluidChangeBuilder().apply(builderAction).build()
        }
    }

    @PublishedApi
    internal val predicates: MutableList<HTFluidPredicate> = ObjectArrayList()

    operator fun HTFluidPredicate.unaryPlus() {
        predicates += this
    }

    inline fun predicate(builderAction: HTFluidPredicateBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +HTFluidPredicateBuilder().apply(builderAction).build()
    }

    fun build(): HTFluidChangedTrigger.TriggerInstance = HTFluidChangedTrigger.TriggerInstance(Optional.empty(), predicates)
}

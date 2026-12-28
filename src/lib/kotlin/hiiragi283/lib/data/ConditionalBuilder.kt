@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.data

import hiiragi283.lib.util.HTBuilderMarker
import net.neoforged.neoforge.common.conditions.ICondition
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
@HTBuilderMarker
abstract class ConditionalBuilder {
    /**
     * [ICondition]を保持するインスタンス
     */
    val conditions: MutableList<ICondition> = mutableListOf()

    inline fun condition(builderAction: ConditionBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        ConditionBuilder(conditions::add).apply(builderAction)
    }
}

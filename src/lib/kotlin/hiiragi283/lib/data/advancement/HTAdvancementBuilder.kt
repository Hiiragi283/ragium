@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.data.advancement

import hiiragi283.lib.advancement.AdvancementKey
import hiiragi283.lib.advancement.criterion.HTFluidChangedTrigger
import hiiragi283.lib.data.ConditionBuilder
import hiiragi283.lib.data.ConditionalExporter
import hiiragi283.lib.data.advancement.criterion.HTConsumeItemBuilder
import hiiragi283.lib.data.advancement.criterion.HTFluidChangeBuilder
import hiiragi283.lib.data.advancement.criterion.HTInventoryChangeBuilder
import hiiragi283.lib.util.HTBuilderMarker
import hiiragi283.lib.util.HTDelegates
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.CriterionTrigger
import net.minecraft.advancements.CriterionTriggerInstance
import net.minecraft.advancements.DisplayInfo
import net.neoforged.neoforge.common.conditions.ICondition
import java.util.Optional
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.3
 */
@HTBuilderMarker
class HTAdvancementBuilder(val key: AdvancementKey) {
    companion object {
        @JvmStatic
        inline fun create(key: AdvancementKey, builderAction: HTAdvancementBuilder.() -> Unit): HTAdvancementBuilder {
            contract {
                callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
            }
            return HTAdvancementBuilder(key).apply(builderAction)
        }
    }

    var parent: Optional<AdvancementKey> by HTDelegates.optionalInitialize()

    operator fun AdvancementKey.unaryPlus() {
        parent = Optional.of(this)
    }

    @PublishedApi internal var display: Optional<DisplayInfo> by HTDelegates.optionalInitialize()
    var rewards: AdvancementRewards = AdvancementRewards.EMPTY
    var requirements: AdvancementRequirements? = null
    var strategy: AdvancementRequirements.Strategy = AdvancementRequirements.Strategy.AND

    inline fun display(builderAction: HTDisplayInfoBuilder.() -> Unit) {
        display = Optional.of(HTDisplayInfoBuilder.create(key, builderAction))
    }

    //    Conditions    //

    /**
     * [ICondition]を保持するインスタンス
     */
    @PublishedApi internal val conditions: MutableList<ICondition> = ObjectArrayList()

    inline fun condition(builderAction: ConditionBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        ConditionBuilder(conditions).apply(builderAction)
    }

    //    Criterion    //

    @PublishedApi internal val criterions: MutableMap<String, Criterion<*>> = Object2ObjectLinkedOpenHashMap()

    infix fun String.criterion(criterion: Criterion<*>) {
        check(this !in criterions) { "Duplicated criterion: $this" }
        criterions[this] = criterion
    }

    fun <T : CriterionTriggerInstance> define(key: String, trigger: CriterionTrigger<T>, instance: T) {
        key criterion trigger.createCriterion(instance)
    }

    // Extension
    inline fun inventory(key: String, builderAction: HTInventoryChangeBuilder.() -> Unit) {
        define(key, CriteriaTriggers.INVENTORY_CHANGED, HTInventoryChangeBuilder.build(builderAction))
    }

    inline fun consumeItem(key: String, builderAction: HTConsumeItemBuilder.() -> Unit) {
        define(key, CriteriaTriggers.CONSUME_ITEM, HTConsumeItemBuilder.build(builderAction))
    }

    /**
     * @since 26.1.17
     */
    inline fun fluid(key: String, builderAction: HTFluidChangeBuilder.() -> Unit) {
        define(key, HTFluidChangedTrigger, HTFluidChangeBuilder.build(builderAction))
    }

    //    Save    //

    fun save(exporter: ConditionalExporter<Advancement>): AdvancementKey {
        val adv = Advancement(
            parent.map(AdvancementKey::identifier),
            display,
            rewards,
            criterions,
            this.requirements ?: strategy.create(criterions.keys),
            true,
        )
        return exporter.accept(key, adv, conditions)
    }
}

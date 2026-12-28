package hiiragi283.lib.advancement.criterion

import com.mojang.serialization.Codec
import hiiragi283.lib.HTConstants
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.serialization.codec.listOrElement
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import net.minecraft.advancements.criterion.ContextAwarePredicate
import net.minecraft.advancements.criterion.EntityPredicate
import net.minecraft.advancements.criterion.SimpleCriterionTrigger
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import java.util.Optional

/**
 * 参照 : [Minecraft - InventoryChangeTrigger][net.minecraft.advancements.criterion.InventoryChangeTrigger]
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
data object HTFluidChangedTrigger : SimpleCriterionTrigger<HTFluidChangedTrigger.TriggerInstance>() {
    override fun codec(): Codec<TriggerInstance> = TriggerInstance.CODEC

    fun trigger(player: ServerPlayer, inventory: Inventory, changedItem: ItemStack) {
        trigger(player) { it.matches(inventory, changedItem) }
    }

    //    TriggerInstance    //

    @JvmRecord
    data class TriggerInstance(val playerIn: Optional<ContextAwarePredicate>, val fluids: List<HTFluidPredicate>) : SimpleInstance {
        companion object {
            @JvmField
            val CODEC: Codec<TriggerInstance> = HTCodecs.record { instance ->
                instance.group(
                    EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::playerIn),
                    HTFluidPredicate.CODEC.listOrElement().optionalFieldOf(HTConstants.FLUIDS, emptyList()).forGetter(TriggerInstance::fluids),
                ).apply(instance, ::TriggerInstance)
            }
        }

        override fun player(): Optional<ContextAwarePredicate> = playerIn

        fun matches(inventory: Inventory, changedItem: ItemStack): Boolean {
            if (this.fluids.isEmpty()) {
                return true
            } else if (this.fluids.size != 1) {
                val predicates: MutableList<HTFluidPredicate> = this.fluids.toMutableList()
                for (i: Int in (0 until inventory.containerSize)) {
                    if (predicates.isEmpty()) {
                        return true
                    }
                    val handler: FluidResourceHandler = inventory.getItem(i).let(HTFluidCapabilities::getCapability) ?: continue
                    predicates.removeIf { it.test(handler) }
                }
                return false
            } else {
                return HTFluidCapabilities.getCapability(changedItem)?.let(this.fluids.first()::test) ?: false
            }
        }
    }
}

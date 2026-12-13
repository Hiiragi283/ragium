package hiiragi283.lib.advancement.criterion

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import hiiragi283.lib.HTConstants
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import hiiragi283.lib.transfer.indices
import net.minecraft.advancements.criterion.DataComponentMatchers
import net.minecraft.advancements.criterion.MinMaxBounds
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.material.Fluid
import net.neoforged.neoforge.fluids.FluidInstance
import net.neoforged.neoforge.fluids.FluidStack
import java.util.Optional
import java.util.function.Predicate

/**
 * 参照 : [Minecraft - ItemPredicate][net.minecraft.advancements.criterion.ItemPredicate]
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
@JvmRecord
data class HTFluidPredicate(val fluids: Optional<HolderSet<Fluid>>, val amount: MinMaxBounds.Ints, val components: DataComponentMatchers) :
    Predicate<FluidInstance> {
    companion object {
        @JvmField
        val MAP_CODEC: MapCodec<HTFluidPredicate> = HTCodecs.recordMap { instance ->
            instance.group(
                HTCodecs.holderSet(Registries.FLUID).optionalFieldOf(HTConstants.FLUIDS).forGetter(HTFluidPredicate::fluids),
                MinMaxBounds.Ints.CODEC.optionalFieldOf(HTConstants.AMOUNT, MinMaxBounds.Ints.ANY).forGetter(HTFluidPredicate::amount),
                DataComponentMatchers.CODEC.forGetter(HTFluidPredicate::components),
            ).apply(instance, ::HTFluidPredicate)
        }

        @JvmField
        val CODEC: Codec<HTFluidPredicate> = Codec.lazyInitialized(MAP_CODEC::codec)
    }

    fun test(handler: FluidResourceHandler): Boolean {
        for (i: Int in handler.indices) {
            val stackIn: FluidStack = handler.getResource(i).toStack(handler.getAmountAsInt(i))
            if (test(stackIn)) return true
        }
        return false
    }

    override fun test(instance: FluidInstance): Boolean = when {
        fluids.isPresent && !instance.`is`(fluids.get()) -> false
        else -> amount.matches(instance.amount()) && components.test(instance)
    }
}

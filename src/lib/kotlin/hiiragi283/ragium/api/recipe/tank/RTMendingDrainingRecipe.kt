package hiiragi283.ragium.api.recipe.tank

import com.mojang.serialization.MapCodec
import hiiragi283.lib.player.HTExperienceFluidAccess
import hiiragi283.lib.player.HTExperienceHelper
import hiiragi283.lib.recipe.ingredient.HTIngredientHelper
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.serialization.network.HTStreamCodecs
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.enchantment.Enchantment
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource

@JvmRecord
data class RTMendingDrainingRecipe(val mending: Holder<Enchantment>) : HTTankDrainingRecipe {
    companion object {
        @JvmField
        val CODEC: MapCodec<RTMendingDrainingRecipe> = HTCodecs.holder(Registries.ENCHANTMENT)
            .fieldOf("mending")
            .xmap(::RTMendingDrainingRecipe, RTMendingDrainingRecipe::mending)

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, RTMendingDrainingRecipe> =
            HTStreamCodecs.holder(Registries.ENCHANTMENT).map(::RTMendingDrainingRecipe, RTMendingDrainingRecipe::mending)

        @JvmField
        val SERIALIZER: RecipeSerializer<RTMendingDrainingRecipe> = RecipeSerializer(CODEC, STREAM_CODEC)
    }

    override fun drainContainerToSlot(container: ItemResource, fluid: FluidResource, amount: Int): HTTankDrainingRecipe.DrainedResult {
        val expFluid: HTFluidContent = HTExperienceFluidAccess.INSTANCE.experience
        if (isValidContainer(container) && expFluid.isOfTag(fluid)) {
            val item: ItemStack = HTIngredientHelper.unwrap(container)
            val result: FluidStack = maxOf(1, item.damageValue / 2)
                .let(HTExperienceHelper::fluidAmountFromExp)
                .let(expFluid::asStackOrEmpty)
            item.damageValue = 0
            return HTTankDrainingRecipe.DrainedResult(ItemResource.of(item), result)
        }
        return HTTankDrainingRecipe.DrainedResult.EMPTY
    }

    override fun isValidContainer(container: ItemResource): Boolean {
        val item: ItemStack = HTIngredientHelper.unwrap(container)
        return item.getEnchantmentLevel(mending) > 0 && item.isDamaged
    }

    override fun getSerializer(): RecipeSerializer<RTMendingDrainingRecipe> = RagiumRecipeSerializers.MENDING_DRAINING
}

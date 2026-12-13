package hiiragi283.ragium.api.recipe.tank

import com.mojang.serialization.MapCodec
import hiiragi283.lib.player.HTExperienceFluidAccess
import hiiragi283.lib.player.HTExperienceHelper
import hiiragi283.lib.recipe.ingredient.HTIngredientHelper
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeSerializer
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource

data object RTEldritchDrainingRecipe : HTTankDrainingRecipe {
    @JvmField
    val SERIALIZER: RecipeSerializer<RTEldritchDrainingRecipe> = RecipeSerializer(
        MapCodec.unit { RTEldritchDrainingRecipe },
        StreamCodec.unit(RTEldritchDrainingRecipe),
    )

    override fun drainContainerToSlot(container: ItemResource, fluid: FluidResource, amount: Int): HTTankDrainingRecipe.DrainedResult {
        val eldritch: HTFluidContent = HTExperienceFluidAccess.INSTANCE.eldritch
        if (isValidContainer(container) && eldritch.isOfTag(fluid)) {
            val item: ItemStack = HTIngredientHelper.unwrap(container)
            val result: FluidStack = maxOf(1, item.damageValue / 2)
                .let(HTExperienceHelper::fluidAmountFromExp)
                .let(eldritch::asStackOrEmpty)
            item.damageValue = 0
            return HTTankDrainingRecipe.DrainedResult(ItemResource.of(item), result)
        }
        return HTTankDrainingRecipe.DrainedResult.EMPTY
    }

    override fun isValidContainer(container: ItemResource): Boolean = HTIngredientHelper.unwrap(container).isDamaged

    override fun getSerializer(): RecipeSerializer<RTEldritchDrainingRecipe> = RagiumRecipeSerializers.ELDRITCH_DRAINING
}

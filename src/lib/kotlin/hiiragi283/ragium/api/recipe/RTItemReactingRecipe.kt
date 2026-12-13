package hiiragi283.ragium.api.recipe

import com.mojang.serialization.MapCodec
import hiiragi283.lib.recipe.HTSerializableRecipe
import hiiragi283.lib.recipe.base.HTItemAndFluidToRecipe
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.ingredient.HTFluidIngredient
import hiiragi283.lib.recipe.ingredient.HTItemIngredient
import hiiragi283.lib.recipe.input.HTItemAndFluidRecipeInput
import hiiragi283.lib.recipe.result.HTItemOrFluidResult
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType

class RTItemReactingRecipe(
    itemIngredient: HTItemIngredient,
    fluidIngredient: HTFluidIngredient,
    result: HTItemOrFluidResult,
    progressData: HTProgressData,
) : HTItemAndFluidToRecipe.BasicItemAndFluid(itemIngredient, fluidIngredient, result, progressData),
    HTSerializableRecipe<HTItemAndFluidRecipeInput> {
    companion object {
        @JvmField
        val CODEC: MapCodec<RTItemReactingRecipe> = codec(::RTItemReactingRecipe)

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, RTItemReactingRecipe> = streamCodec(::RTItemReactingRecipe)

        @JvmField
        val SERIALIZER: RecipeSerializer<RTItemReactingRecipe> = RecipeSerializer(CODEC, STREAM_CODEC)
    }

    override fun getSerializer(): RecipeSerializer<RTItemReactingRecipe> = RagiumRecipeSerializers.ITEM_REACTING

    override fun getType(): RecipeType<RTItemReactingRecipe> = RagiumRecipeTypes.ITEM_REACTING
}

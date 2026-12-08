package hiiragi283.ragium.api.recipe.tank

import com.mojang.serialization.MapCodec
import hiiragi283.lib.HTConstants
import hiiragi283.lib.recipe.result.HTFluidResult
import hiiragi283.lib.recipe.result.HTItemResult
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.serialization.network.optionalOf
import hiiragi283.lib.util.fold
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import hiiragi283.ragium.api.recipe.RagiumRecipeTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.item.ItemResource
import java.util.Optional

interface HTTankFillingRecipe : HTTankInteractingRecipe {
    fun fillContainerFromSlot(container: ItemResource): FilledResult

    override fun getType(): RecipeType<HTTankFillingRecipe> = RagiumRecipeTypes.TANK_FILLING

    //    FilledResult    //

    @JvmRecord
    data class FilledResult(val fluid: FluidStack, val remainder: ItemResource) {
        companion object {
            @JvmField
            val EMPTY = FilledResult(FluidStack.EMPTY, ItemResource.EMPTY)
        }

        val isEmpty: Boolean get() = fluid.isEmpty
    }

    //    Simple    //

    @JvmRecord
    data class Simple(val ingredient: Ingredient, val result: HTFluidResult, val remainder: Optional<HTItemResult>) : HTTankFillingRecipe {
        companion object {
            @JvmField
            val CODEC: MapCodec<Simple> = HTCodecs.recordMap { instance ->
                instance.group(
                    Ingredient.CODEC.fieldOf(HTConstants.INGREDIENT).forGetter(Simple::ingredient),
                    HTFluidResult.CODEC.fieldOf(HTConstants.RESULT).forGetter(Simple::result),
                    HTItemResult.UNSIZED_CODEC.optionalFieldOf("remainder").forGetter(Simple::remainder),
                ).apply(instance, ::Simple)
            }

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Simple> = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                Simple::ingredient,
                HTFluidResult.STREAM_CODEC,
                Simple::result,
                HTItemResult.STREAM_CODEC.optionalOf(),
                Simple::remainder,
                ::Simple,
            )

            @JvmField
            val SERIALIZER: RecipeSerializer<Simple> = RecipeSerializer(CODEC, STREAM_CODEC)
        }

        override fun isValidContainer(container: ItemResource): Boolean = this.ingredient.test(container.toStack())

        override fun fillContainerFromSlot(container: ItemResource): FilledResult = when {
            isValidContainer(container) -> FilledResult(
                result.create(),
                remainder.fold(ItemResource::EMPTY) { ItemResource.of(it.create()) },
            )

            else -> FilledResult.EMPTY
        }

        override fun getSerializer(): RecipeSerializer<Simple> = RagiumRecipeSerializers.TANK_FILLING
    }
}

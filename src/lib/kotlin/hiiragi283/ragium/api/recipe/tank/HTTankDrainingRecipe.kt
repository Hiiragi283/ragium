package hiiragi283.ragium.api.recipe.tank

import com.mojang.serialization.MapCodec
import hiiragi283.lib.HTConstants
import hiiragi283.lib.recipe.ingredient.HTFluidIngredient
import hiiragi283.lib.recipe.ingredient.HTIngredientHelper
import hiiragi283.lib.recipe.result.HTItemResult
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import hiiragi283.ragium.api.recipe.RagiumRecipeTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource

/**
 * Ragiumのタンクから液体を搬出するレシピを表すインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
interface HTTankDrainingRecipe : HTTankInteractingRecipe {
    /**
     * 指定した引数から、搬出する液体と容器を取得します。
     * @param container 空の容器
     * @param fluid タンクの液体
     * @param amount タンクの液体の量
     */
    fun drainContainerToSlot(container: ItemResource, fluid: FluidResource, amount: Int): DrainedResult

    override fun getType(): RecipeType<HTTankDrainingRecipe> = RagiumRecipeTypes.TANK_DRAINING

    //    DrainedResult    //

    /**
     * [HTTankDrainingRecipe.drainContainerToSlot]の結果をまとめたクラスです。
     * @param container タンクのスロットに残る液体入りの容器
     * @param drained タンクから搬出する液体のスタック
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    @JvmRecord
    data class DrainedResult(val container: ItemResource, val drained: FluidStack) {
        companion object {
            @JvmField
            val EMPTY = DrainedResult(ItemResource.EMPTY, FluidStack.EMPTY)
        }

        val isEmpty: Boolean get() = container.isEmpty || drained.isEmpty
    }

    //    Simple    //

    /**
     * [HTTankDrainingRecipe]を実装したクラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    @JvmRecord
    data class Simple(val itemIngredient: Ingredient, val fluidIngredient: HTFluidIngredient, val result: HTItemResult) :
        HTTankDrainingRecipe {
        companion object {
            @JvmField
            val CODEC: MapCodec<Simple> = HTCodecs.recordMap { instance ->
                instance.group(
                    HTCodecs.mapPair(
                        Ingredient.CODEC.fieldOf(HTConstants.ITEM),
                        HTFluidIngredient.CODEC.fieldOf(HTConstants.FLUID),
                    ).fieldOf(HTConstants.INGREDIENTS).forGetter { it.itemIngredient to it.fluidIngredient },
                    HTItemResult.UNSIZED_CODEC.fieldOf(HTConstants.RESULT).forGetter(Simple::result),
                ).apply(instance, ::Simple)
            }

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Simple> = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                Simple::itemIngredient,
                HTFluidIngredient.STREAM_CODEC,
                Simple::fluidIngredient,
                HTItemResult.STREAM_CODEC,
                Simple::result,
                ::Simple,
            )

            @JvmField
            val SERIALIZER: RecipeSerializer<Simple> = RecipeSerializer(CODEC, STREAM_CODEC)
        }

        private constructor(pair: Pair<Ingredient, HTFluidIngredient>, result: HTItemResult) : this(pair.first, pair.second, result)

        override fun isValidContainer(container: ItemResource): Boolean = itemIngredient.test(container.toStack())

        override fun drainContainerToSlot(container: ItemResource, fluid: FluidResource, amount: Int): DrainedResult {
            val fluidStack: FluidStack = fluid.toStack(amount)
            return when {
                isValidContainer(container) && fluidIngredient.test(fluidStack) -> DrainedResult(
                    ItemResource.of(result.create()),
                    fluidIngredient.getMatchingStack(fluidStack).let(HTIngredientHelper::unwrap),
                )

                else -> DrainedResult.EMPTY
            }
        }

        override fun getSerializer(): RecipeSerializer<Simple> = RagiumRecipeSerializers.TANK_DRAINING
    }
}

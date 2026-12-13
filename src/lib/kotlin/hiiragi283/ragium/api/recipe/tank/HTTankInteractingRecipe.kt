package hiiragi283.ragium.api.recipe.tank

import hiiragi283.lib.recipe.HTSerializableRecipe
import hiiragi283.lib.recipe.input.getItemOrEmpty
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.neoforged.neoforge.transfer.item.ItemResource

/**
 * RagiumのTankとやりとりするレシピで継承されるインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
interface HTTankInteractingRecipe : HTSerializableRecipe<SingleRecipeInput> {
    /**
     * 指定した[container]がタンクのスロットに入れられるかどうか判定します。
     */
    fun isValidContainer(container: ItemResource): Boolean

    override fun matches(input: SingleRecipeInput): Boolean = input.getItemOrEmpty(0).let(ItemResource::of).let(::isValidContainer)
}

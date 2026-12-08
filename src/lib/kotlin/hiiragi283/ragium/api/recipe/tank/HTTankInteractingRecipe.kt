package hiiragi283.ragium.api.recipe.tank

import hiiragi283.lib.recipe.HTSerializableRecipe
import hiiragi283.lib.recipe.input.getItemOrEmpty
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.neoforged.neoforge.transfer.item.ItemResource

interface HTTankInteractingRecipe : HTSerializableRecipe<SingleRecipeInput> {
    fun isValidContainer(container: ItemResource): Boolean

    override fun matches(input: SingleRecipeInput): Boolean = input.getItemOrEmpty(0).let(ItemResource::of).let(::isValidContainer)
}

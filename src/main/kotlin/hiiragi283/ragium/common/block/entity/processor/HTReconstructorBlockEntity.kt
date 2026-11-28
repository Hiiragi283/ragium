package hiiragi283.ragium.common.block.entity.processor

import hiiragi283.lib.recipe.base.HTCatalysedItemToItemRecipe
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.ragium.api.data.HTMemoryDiscDataHelper
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.block.entity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.block.entity.processor.base.HTCatalysedItemToItemBlockEntity
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.item.ItemResource

class HTReconstructorBlockEntity(pos: BlockPos, state: BlockState) :
    HTCatalysedItemToItemBlockEntity(RagiumBlockEntityTypes.RECONSTRUCTOR.get(), pos, state) {
    override fun getLookup(): HTRecipeLookup<HTCatalysedItemToItemRecipe> = RagiumRecipeLookups.RECONSTRUCTING

    override fun filterInputSlot(resource: ItemResource): Boolean = HTMemoryDiscDataHelper.isNotDisc(resource)

    override fun filterCatalystSlot(resource: ItemResource): Boolean = HTMemoryDiscDataHelper.isWrittenDisc(resource)

    override fun getSecondInput(): ItemInstance = HTMemoryDiscDataHelper.getData(super.getSecondInput())?.toStack() ?: ItemStack.EMPTY

    override fun onComplete() {
        playSound(SoundEvents.ALLAY_HURT)
    }

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.reconstructor
}

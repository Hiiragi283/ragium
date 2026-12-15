package hiiragi283.ragium.common.blockentity.processor

import hiiragi283.lib.recipe.base.HTItemToMultiItemRecipe
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.blockentity.processor.base.HTItemToMultiItemBlockEntity
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.level.block.state.BlockState

class HTResourceMinerBlockEntity(pos: BlockPos, state: BlockState) :
    HTItemToMultiItemBlockEntity(RagiumBlockEntityTypes.RESOURCE_MINER.get(), pos, state) {
    override fun getLookup(): HTRecipeLookup<HTItemToMultiItemRecipe> = RagiumRecipeLookups.ITEM_MINING

    override fun onComplete() {
        playSound(SoundEvents.NETHERITE_BLOCK_BREAK)
    }

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.resourceMiner
}

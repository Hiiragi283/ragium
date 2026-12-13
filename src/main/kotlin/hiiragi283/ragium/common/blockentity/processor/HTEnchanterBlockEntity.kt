package hiiragi283.ragium.common.blockentity.processor

import hiiragi283.lib.recipe.base.HTItemCombineRecipe
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.blockentity.processor.base.HTItemCombineBlockEntity
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.level.block.state.BlockState

class HTEnchanterBlockEntity(pos: BlockPos, state: BlockState) : HTItemCombineBlockEntity(RagiumBlockEntityTypes.ENCHANTER.get(), pos, state) {
    override fun getLookup(): HTRecipeLookup<HTItemCombineRecipe> = RagiumRecipeLookups.ENCHANTING

    override fun onComplete() {
        playSound(SoundEvents.ENCHANTMENT_TABLE_USE)
    }

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.enchanter
}

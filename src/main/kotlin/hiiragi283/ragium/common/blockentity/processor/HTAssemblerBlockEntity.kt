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

class HTAssemblerBlockEntity(pos: BlockPos, state: BlockState) : HTItemCombineBlockEntity(RagiumBlockEntityTypes.ASSEMBLER.get(), pos, state) {
    override fun getLookup(): HTRecipeLookup<HTItemCombineRecipe> = RagiumRecipeLookups.ASSEMBLING

    override fun onComplete() {
        playSound(SoundEvents.CRAFTER_CRAFT)
    }

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.assembler
}

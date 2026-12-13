package hiiragi283.ragium.common.blockentity.processor

import hiiragi283.lib.recipe.base.HTItemAndFluidRecipe
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.blockentity.processor.base.HTItemAndFluidBlockEntity
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

class HTItemChemicalReactorBlockEntity(pos: BlockPos, state: BlockState) :
    HTItemAndFluidBlockEntity(RagiumBlockEntityTypes.CHEMICAL_REACTOR.get(), pos, state) {
    override fun getLookup(): HTRecipeLookup<HTItemAndFluidRecipe> = RagiumRecipeLookups.ITEM_REACTING

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.chemicalReactor
}

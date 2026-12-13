package hiiragi283.ragium.common.item.block

import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.transfer.ResourceHandlerUtil

open class HTTankBlockItem(block: Block, properties: Properties) : HTStorageBlockItem(block, properties) {
    final override fun hasContent(stack: ItemStack): Boolean {
        val handler: FluidResourceHandler = HTFluidCapabilities.getCapability(stack) ?: return false
        return !ResourceHandlerUtil.isEmpty(handler)
    }
}

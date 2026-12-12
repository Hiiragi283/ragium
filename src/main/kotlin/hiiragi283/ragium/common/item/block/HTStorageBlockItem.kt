package hiiragi283.ragium.common.item.block

import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block

abstract class HTStorageBlockItem(block: Block, properties: Properties) : BlockItem(block, properties) {
    override fun getMaxStackSize(stack: ItemStack): Int = when {
        hasContent(stack) -> 1
        else -> super.getMaxStackSize(stack)
    }

    protected abstract fun hasContent(stack: ItemStack): Boolean
}

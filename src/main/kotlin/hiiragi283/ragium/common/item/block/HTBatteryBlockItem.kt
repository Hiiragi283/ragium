package hiiragi283.ragium.common.item.block

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.transfer.energy.EnergyHandler

class HTBatteryBlockItem(block: Block, properties: Properties) : HTStorageBlockItem(block, properties) {
    override fun isBarVisible(stack: ItemStack): Boolean = HTEnergyCapabilities.getStorage(stack) != null

    override fun getBarWidth(stack: ItemStack): Int = HTEnergyStorageUtil.getEnergyBarWidth(stack)

    override fun hasContent(stack: ItemStack): Boolean {
        val handler: EnergyHandler = HTEnergyCapabilities.getCapability(stack) ?: return false
        return handler.amountAsInt > 0
    }
}

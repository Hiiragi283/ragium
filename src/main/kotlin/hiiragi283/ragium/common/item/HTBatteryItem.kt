package hiiragi283.ragium.common.item

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class HTBatteryItem(properties: Properties) : Item(properties) {
    override fun isBarVisible(stack: ItemStack): Boolean = HTEnergyCapabilities.getStorage(stack) != null

    override fun getBarWidth(stack: ItemStack): Int = HTEnergyStorageUtil.getEnergyBarWidth(stack)
}

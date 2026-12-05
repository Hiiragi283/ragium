package hiiragi283.lib.transfer.energy

import net.minecraft.core.component.DataComponentType
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler
import net.neoforged.neoforge.transfer.item.ItemResource

open class HTItemAccessEnergyHandler(
    itemAccess: ItemAccess,
    energyComponent: DataComponentType<Int>,
    capacity: Int,
    maxInsert: Int = capacity,
    maxExtract: Int = capacity,
) : ItemAccessEnergyHandler(itemAccess, energyComponent, capacity, maxInsert, maxExtract) {
    override fun update(accessResource: ItemResource, newAmount: Int): ItemResource = when {
        newAmount <= 0 -> accessResource.without(this.energyComponent)
        else -> accessResource.with(this.energyComponent, newAmount)
    }
}

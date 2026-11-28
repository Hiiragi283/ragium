package hiiragi283.ragium.common.item

import hiiragi283.lib.util.toOptional
import hiiragi283.ragium.api.data.HTMemoryDiscDataHelper
import hiiragi283.ragium.common.item.tooltip.HTMemoryDiscTooltipComponent
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import java.util.Optional

class HTMemoryDiscItem(properties: Properties) : Item(properties) {
    override fun getTooltipImage(stack: ItemStack): Optional<TooltipComponent> = HTMemoryDiscDataHelper.getData(stack)
        ?.let(::HTMemoryDiscTooltipComponent)
        .toOptional()

    override fun isFoil(stack: ItemStack): Boolean = HTMemoryDiscDataHelper.hasData(stack) || super.isFoil(stack)
}

package hiiragi283.lib.transfer.item

import hiiragi283.lib.transfer.HTDelegatingResourceSlot
import net.neoforged.neoforge.transfer.item.ItemResource

/**
 * [ItemResource]向けの[HTDelegatingResourceSlot]の実装クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
class HTDelegatingItemSlot(delegate: () -> HTItemSlot?) : HTDelegatingResourceSlot<ItemResource>(delegate) {
    override fun emptyResource(): ItemResource = ItemResource.EMPTY
}

package hiiragi283.lib.transfer.item

import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.16
 * @see HTEnergyItemSlot
 * @see HTFluidItemSlot
 */
interface HTContainerInItemSlot : HTItemSlot {
    /**
     * スロット内のアイテムから内容物を移動します
     */
    fun fillContainerFromSlot(parent: TransactionContext?): Boolean

    /**
     * スロット内のアイテムに内容物を移動します
     */
    fun drainContainerToSlot(parent: TransactionContext?): Boolean
}

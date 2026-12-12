package hiiragi283.lib.transfer.access

import hiiragi283.lib.transfer.useTransaction
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun ItemAccess.extractSelf(newAmount: Int, transaction: TransactionContext): Int = this.extract(this.resource, newAmount, transaction)

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun ItemAccess.exchangeWithEmpty(newResource: ItemResource, newAmount: Int, transaction: TransactionContext?): Int {
    TransferPreconditions.checkNonNegative(newAmount)
    return if (newResource.isEmpty) {
        useTransaction(transaction) {
            val extracted: Int = this.extractSelf(newAmount, it)
            if (extracted > 0) it.commit()
            extracted
        }
    } else {
        this.exchange(newResource, amount, transaction)
    }
}

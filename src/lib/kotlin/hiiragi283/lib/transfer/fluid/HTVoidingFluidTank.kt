package hiiragi283.lib.transfer.fluid

import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTTransferAccess
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * 内容物をすべて破棄する[HTFluidTank]の実装クラスです。
 *
 * @author Hiiragi Tsubasa
 * @since 26.1.16
 * @see net.neoforged.neoforge.transfer.VoidingResourceHandler
 */
data object HTVoidingFluidTank : HTFluidTank, EmptyValueIOSerializable {
    override fun isValid(resource: FluidResource): Boolean = true

    override fun insert(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
        return amount
    }

    override fun extract(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
        return 0
    }

    override val resource: FluidResource get() = FluidResource.EMPTY
    override val amount: Int = 0

    override fun getCapacity(resource: FluidResource): Int = Int.MAX_VALUE
}

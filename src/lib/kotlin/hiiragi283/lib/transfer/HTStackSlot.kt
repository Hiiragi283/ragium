package hiiragi283.lib.transfer

import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.resource.Resource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * スタックに基づいた[HTResourceSlot]の拡張インターフェースです。
 * @param S リソースと量を束ねたクラス
 * @param T 保持するリソースのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.12
 */
interface HTStackSlot<S : Any, T : Resource> : HTResourceSlot<T> {
    fun getHelper(): HTStackResourceHelper<S, T>

    /**
     * 保持しているスタックのコピーを取得します。
     */
    fun getStackCopy(): S

    /**
     * 保持しているスタックを置き換えます。
     */
    fun setStack(stack: S, transaction: TransactionContext? = null)

    /**
     * 一度に搬入される量の上限を返します。
     * @param access このスロットへのアクセスの種類
     */
    fun inputRate(access: HTTransferAccess): Int = Int.MAX_VALUE

    /**
     * 一度に搬出される量の上限を返します。
     * @param access このスロットへのアクセスの種類
     */
    fun outputRate(access: HTTransferAccess): Int = Int.MAX_VALUE

    //    HTResourceSlot    //

    override val resource: T get() = getStackCopy().let(getHelper()::getResourceFrom)

    override val amount: Int get() = getStackCopy().let(getHelper()::getAmountFrom)

    override fun insert(resource: T, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
        val amountIn: Int = this.amount
        if (amountIn == 0 || getHelper().isSame(getStackCopy(), resource)) {
            if (isValidForInsert(resource, access)) {
                val needed: Int = minOf(inputRate(access), getNeeded(resource))
                val inserted: Int = minOf(amount, needed)
                if (inserted > 0) {
                    setStack(getHelper().createStack(resource, amountIn + inserted), transaction)
                    return inserted
                }
            }
        }
        return 0
    }

    override fun extract(resource: T, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
        if (getHelper().isSame(getStackCopy(), resource) && canResourceExtract(resource, access)) {
            val amountIn: Int = this.amount
            val stored: Int = minOf(outputRate(access), amountIn)
            val extracted: Int = minOf(amount, stored)
            if (extracted > 0) {
                setStack(getHelper().createStack(resource, amountIn - extracted), transaction)
                return extracted
            }
        }
        return 0
    }
}

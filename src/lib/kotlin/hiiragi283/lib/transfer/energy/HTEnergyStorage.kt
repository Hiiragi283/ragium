package hiiragi283.lib.transfer.energy

import hiiragi283.lib.transfer.HTTransferAccess
import net.neoforged.neoforge.common.util.ValueIOSerializable
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * 外部との搬入/搬出が可能な[HTEnergyView]の拡張インターフェースです。
 *
 * 参照 : [Mekanism - IEnergyContainer](https://github.com/mekanism/Mekanism/blob/26.3/src/api/java/mekanism/api/energy/IEnergyContainer.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.12
 */
interface HTEnergyStorage :
    HTEnergyView,
    ValueIOSerializable {
    /**
     * 現在の[access]からエネルギーを搬入できるか判定します。
     * @since 26.1.17
     */
    fun canInsert(access: HTTransferAccess): Boolean = true

    /**
     * 現在の[access]からエネルギーを搬出できるか判定します。
     * @since 26.1.17
     */
    fun canExtract(access: HTTransferAccess): Boolean = true

    fun insert(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int

    fun extract(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int

    /**
     * [setAmount]に基づいて[insert]と[extract]を実装した[HTEnergyStorage]の拡張インターフェースです。
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    interface Mutable : HTEnergyStorage {
        fun setAmount(newAmount: Int, transaction: TransactionContext? = null)

        override fun insert(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonNegative(amount)
            if (!this.canInsert(access)) return 0
            val inserted: Int = minOf(needed, amount)
            if (inserted > 0) {
                setAmount(this.amount + inserted, transaction)
                return inserted
            }
            return 0
        }

        override fun extract(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonNegative(amount)
            if (!this.canExtract(access)) return 0
            val extracted: Int = minOf(this.amount, amount)
            if (extracted > 0) {
                setAmount(this.amount - extracted, transaction)
                return extracted
            }
            return 0
        }
    }
}

package hiiragi283.lib.transfer

import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
interface HTStackHolder<S : Any> {
    /**
     * 保持しているスタックのコピーを取得します。
     */
    fun getStackCopy(): S

    /**
     * 保持しているスタックを置き換えます。
     */
    fun setStack(stack: S, transaction: TransactionContext? = null)
}

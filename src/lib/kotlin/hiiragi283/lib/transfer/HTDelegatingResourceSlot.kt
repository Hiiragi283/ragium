package hiiragi283.lib.transfer

import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import net.neoforged.neoforge.transfer.resource.Resource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

/**
 * [delegate]に実装を委譲する[HTResourceSlot]の実装クラスです。
 * @param T 保持するリソースのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
abstract class HTDelegatingResourceSlot<T : Resource>(protected val delegate: () -> HTResourceSlot<T>?) :
    HTResourceSlot<T>,
    EmptyValueIOSerializable {
    /**
     * 空のリソースを返します。
     */
    protected abstract fun emptyResource(): T

    override fun isValid(resource: T): Boolean = delegate()?.isValid(resource) ?: false

    override fun isValidForInsert(resource: T, access: HTTransferAccess): Boolean = delegate()?.isValidForInsert(resource, access) ?: false

    override fun canResourceExtract(resource: T, access: HTTransferAccess): Boolean = delegate()?.canResourceExtract(resource, access) ?: false

    override fun insert(resource: T, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int =
        delegate()?.insert(resource, amount, transaction, access) ?: 0

    override fun extract(resource: T, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int =
        delegate()?.extract(resource, amount, transaction, access) ?: 0

    override val resource: T get() = delegate()?.resource ?: emptyResource()
    override val amount: Int get() = delegate()?.amount ?: 0

    override fun getCapacity(resource: T): Int = delegate()?.getCapacity(resource) ?: 0

    override val isEnabled: Boolean get() = delegate() != null
}

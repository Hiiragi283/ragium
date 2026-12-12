package hiiragi283.lib.transfer

import net.neoforged.neoforge.transfer.resource.Resource
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal
import java.util.function.BiPredicate
import java.util.function.Predicate

/**
 * スタックをスナップショットとして保存する[HTStackSlot]の抽象クラスです。
 * @param S リソースと量を束ねたクラス
 * @param T 保持するリソースのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
abstract class HTSnapshotStackResourceSlot<S : Any, T : Resource> :
    SnapshotJournal<S>(),
    HTStackSlot<S, T> {

    //    SnapshotJournal    //

    final override fun createSnapshot(): S = getStackCopy()

    abstract override fun onRootCommit(originalState: S)

    //    Basic    //

    abstract class Basic<S : Any, T : Resource>(
        protected val capacity: Int,
        private val canExtract: BiPredicate<T, HTTransferAccess>,
        private val canInsert: BiPredicate<T, HTTransferAccess>,
        private val filter: Predicate<T>,
        private val listener: Runnable?,
    ) : HTSnapshotStackResourceSlot<S, T>() {
        override fun isValidForInsert(resource: T, access: HTTransferAccess): Boolean =
            super.isValidForInsert(resource, access) && canInsert.test(resource, access)

        override fun canResourceExtract(resource: T, access: HTTransferAccess): Boolean =
            super.canResourceExtract(resource, access) && canExtract.test(resource, access)

        override fun onRootCommit(originalState: S) {
            if (!getHelper().isSame(originalState, getStackCopy())) {
                listener?.run()
            }
        }

        override fun isValid(resource: T): Boolean = filter.test(resource)

        override fun getCapacity(resource: T): Int = capacity
    }
}

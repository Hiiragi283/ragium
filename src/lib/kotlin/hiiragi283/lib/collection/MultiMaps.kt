@file:OptIn(ExperimentalContracts::class)

package hiiragi283.lib.collection

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

// empty
/**
 * 空の[MultiMap]のインスタンスを返します。
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
@Suppress("UNCHECKED_CAST")
fun <K, V> emptyMultiMap(): MultiMap<K, V> = EmptyMultiMap as MultiMap<K, V>

private data object EmptyMultiMap : MultiMap<Any?, Nothing> {
    override val isEmpty: Boolean = true

    override fun contains(key: Any?): Boolean = false

    override fun get(key: Any?): Collection<Nothing> = emptySet()

    override val keys: Set<Any?> = emptySet()
    override val entries: List<MultiMap.Entry<Any?, Nothing>> = emptyList()

    override fun asMap(): Map<Any?, Collection<Nothing>> = emptyMap()
}

/**
 * 空の[ListMultiMap]のインスタンスを返します。
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
@Suppress("UNCHECKED_CAST")
fun <K, V> emptyListMultiMap(): ListMultiMap<K, V> = EmptyListMultiMap as ListMultiMap<K, V>

private data object EmptyListMultiMap : AbstractListMultiMap<Any?, Nothing>() {
    override val backingMap: Map<Any?, List<Nothing>> = emptyMap()
}

/**
 * 空の[SetMultiMap]のインスタンスを返します。
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
@Suppress("UNCHECKED_CAST")
fun <K, V> emptySetMultiMap(): SetMultiMap<K, V> = EmptySetMultiMap as SetMultiMap<K, V>

private data object EmptySetMultiMap : AbstractSetMultiMap<Any?, Nothing>() {
    override val backingMap: Map<Any?, Set<Nothing>> = emptyMap()
}

// mutable

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
fun <K, V> mutableListMultiMapOf(map: MutableMap<K, MutableList<V>>, collectionFactory: () -> MutableList<V>): MutableListMultiMap<K, V> =
    object : AbstractMutableListMultiMap<K, V>() {
        override val backingMap: MutableMap<K, MutableList<V>> = map

        override fun emptyCollection(): MutableList<V> = collectionFactory()
    }

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
fun <K, V> mutableSetMultiMapOf(map: MutableMap<K, MutableSet<V>>, collectionFactory: () -> MutableSet<V>): MutableSetMultiMap<K, V> =
    object : AbstractMutableSetMultiMap<K, V>() {
        override val backingMap: MutableMap<K, MutableSet<V>> = map

        override fun emptyCollection(): MutableSet<V> = collectionFactory()
    }

// builder

/**
 * 新しい[ListMultiMap]のインスタンスを作成します。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun <K, V> buildListMultiMap(
    map: MutableMap<K, MutableList<V>>,
    noinline collectionFactory: () -> MutableList<V>,
    builderAction: MutableListMultiMap<K, V>.() -> Unit,
): ListMultiMap<K, V> {
    contract {
        callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
    }
    return mutableListMultiMapOf(map, collectionFactory).apply(builderAction)
}

/**
 * 新しい[SetMultiMap]のインスタンスを作成します。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun <K, V> buildSetMultiMap(
    map: MutableMap<K, MutableSet<V>>,
    noinline collectionFactory: () -> MutableSet<V>,
    builderAction: MutableSetMultiMap<K, V>.() -> Unit,
): SetMultiMap<K, V> {
    contract {
        callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
    }
    return mutableSetMultiMapOf(map, collectionFactory).apply(builderAction)
}

// MultiMap -> Table

/**
 * [Table]に変換します。
 * @param K [Map]のキーのクラス
 * @param V [Map]の値のクラス
 * @param R [Table]の行のクラス
 * @param C [Table]の列のクラス
 * @param W [Table]の値のクラス
 * @param transform [Map]の要素の組を[Triple]の一覧に変換するブロック
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun <K, V, R : Any, C : Any, W : Any> MultiMap<K, V>.flatMapTable(
    transform: (MultiMap.Entry<K, V>) -> Iterable<Triple<R, C, W>>,
): Table<R, C, W> = this.flatMapTableTo(DelegatingTable.Builder(), transform)

/**
 * [Table]に変換します。
 * @param K [Map]のキーのクラス
 * @param V [Map]の値のクラス
 * @param R [Table]の行のクラス
 * @param C [Table]の列のクラス
 * @param W [Table]の値のクラス
 * @param builder テーブルの値の受取先
 * @param transform [Map]の要素の組を[Triple]の一覧に変換するブロック
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun <K, V, R : Any, C : Any, W : Any, D : Table.Builder<R, C, W>> MultiMap<K, V>.flatMapTableTo(
    builder: D,
    transform: (MultiMap.Entry<K, V>) -> Iterable<Triple<R, C, W>>,
): Table<R, C, W> {
    this.entries.flatMap(transform).forEach(builder::put)
    return builder.build()
}

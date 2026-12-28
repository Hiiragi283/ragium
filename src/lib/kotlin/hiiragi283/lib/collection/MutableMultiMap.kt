package hiiragi283.lib.collection

/**
 * 可変な[MultiMap]を表す拡張インターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface MutableMultiMap<K, V> : MultiMap<K, V> {
    fun put(key: K, value: V): Boolean

    fun putAll(key: K, values: Iterable<V>)

    fun putAll(key: K, vararg values: V)

    fun putAll(key: K, values: Sequence<V>)

    fun remove(key: K, value: V): Boolean

    fun removeAll(key: K, values: Iterable<V>): Boolean

    fun removeAll(key: K, vararg values: V): Boolean

    fun removeAll(key: K, values: Sequence<V>): Boolean

    fun removeAll(key: K): Collection<V>

    fun clear()
}

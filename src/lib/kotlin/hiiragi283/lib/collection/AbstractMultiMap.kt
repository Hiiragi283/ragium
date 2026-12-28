package hiiragi283.lib.collection

/**
 * [Map]に基づいた[MultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @param C 値を保持するコレクションのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractMultiMap<K, out V, out C : Collection<V>> : MultiMap<K, V> {
    /**
     * キーと値を保持する[Map]
     */
    protected abstract val backingMap: Map<K, C>

    override val isEmpty: Boolean get() = backingMap.isEmpty() || backingMap.values.all { it.isEmpty() }

    override fun contains(key: K): Boolean = backingMap.containsKey(key)

    /**
     * 空のコレクションを返します。
     */
    protected abstract fun emptyCollection(): C

    override val keys: Set<K>
        get() = backingMap.keys
    override val entries: List<MultiMap.Entry<K, V>>
        get() = backingMap.entries.map { (key: K, values: C) -> EntryImpl(key, values) }

    override fun asMap(): Map<K, C> = backingMap

    @JvmRecord
    data class EntryImpl<out K, out V, out C : Collection<V>>(override val key: K, override val values: C) : MultiMap.Entry<K, V>
}

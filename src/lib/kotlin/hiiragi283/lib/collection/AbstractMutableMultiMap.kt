package hiiragi283.lib.collection

/**
 * [Map]に基づいた[MutableMultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @param C 値を保持するコレクションのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractMutableMultiMap<K, V, C : MutableCollection<V>> :
    AbstractMultiMap<K, V, C>(),
    MutableMultiMap<K, V> {
    abstract override val backingMap: MutableMap<K, C>

    override fun put(key: K, value: V): Boolean = backingMap.getOrPut(key, ::emptyCollection).add(value)

    override fun putAll(key: K, values: Iterable<V>) {
        if (values.none()) return
        backingMap.getOrPut(key, ::emptyCollection).addAll(values)
    }

    override fun putAll(key: K, vararg values: V) {
        if (values.none()) return
        backingMap.getOrPut(key, ::emptyCollection).addAll(values)
    }

    override fun putAll(key: K, values: Sequence<V>) {
        if (values.none()) return
        backingMap.getOrPut(key, ::emptyCollection).addAll(values)
    }

    override fun remove(key: K, value: V): Boolean {
        val values: C = backingMap[key] ?: return false
        val removed: Boolean = values.remove(value)
        if (values.isEmpty()) backingMap.remove(key)
        return removed
    }

    override fun removeAll(key: K, values: Iterable<V>): Boolean {
        val valuesIn: C = backingMap[key] ?: return false
        val removed: Boolean = valuesIn.removeAll(values.toSet())
        if (valuesIn.isEmpty()) backingMap.remove(key)
        return removed
    }

    override fun removeAll(key: K, vararg values: V): Boolean {
        val valuesIn: C = backingMap[key] ?: return false
        val removed: Boolean = valuesIn.removeAll(values.toSet())
        if (values.isEmpty()) backingMap.remove(key)
        return removed
    }

    override fun removeAll(key: K, values: Sequence<V>): Boolean {
        val valuesIn: C = backingMap[key] ?: return false
        val removed: Boolean = valuesIn.removeAll(values.toSet())
        if (valuesIn.isEmpty()) backingMap.remove(key)
        return removed
    }

    override fun removeAll(key: K): Collection<V> = backingMap.remove(key) ?: emptyCollection()

    override fun clear() {
        backingMap.clear()
    }
}

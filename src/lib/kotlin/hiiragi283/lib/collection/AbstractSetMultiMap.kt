package hiiragi283.lib.collection

/**
 * [Map]に基づいた[SetMultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractSetMultiMap<K, out V> :
    AbstractMultiMap<K, V, Set<V>>(),
    SetMultiMap<K, V> {
    override fun get(key: K): Set<V> = backingMap[key] ?: emptyCollection()

    override fun emptyCollection(): Set<V> = emptySet()
}

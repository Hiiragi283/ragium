package hiiragi283.lib.collection

/**
 * [Map]に基づいた[ListMultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractListMultiMap<K, out V> :
    AbstractMultiMap<K, V, List<V>>(),
    ListMultiMap<K, V> {
    override fun get(key: K): List<V> = backingMap[key] ?: emptyCollection()

    override fun emptyCollection(): List<V> = emptyList()
}

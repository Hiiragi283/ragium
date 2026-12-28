package hiiragi283.lib.collection

/**
 * [Map]に基づいた[MutableSetMultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractMutableSetMultiMap<K, V> :
    AbstractMutableMultiMap<K, V, MutableSet<V>>(),
    MutableSetMultiMap<K, V> {
    override fun get(key: K): Set<V> = backingMap[key] ?: emptyCollection()
}

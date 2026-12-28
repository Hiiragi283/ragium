package hiiragi283.lib.collection

/**
 * [Map]に基づいた[MutableListMultiMap]の実装クラスです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
abstract class AbstractMutableListMultiMap<K, V> :
    AbstractMutableMultiMap<K, V, MutableList<V>>(),
    MutableListMultiMap<K, V> {
    override fun get(key: K): List<V> = backingMap[key] ?: emptyCollection()
}

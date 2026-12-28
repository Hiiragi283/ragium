package hiiragi283.lib.collection

/**
 * 値を[Set]で管理する[MultiMap]の拡張インターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface SetMultiMap<K, out V> : MultiMap<K, V> {
    override fun get(key: K): Set<V>

    override fun asMap(): Map<K, Set<V>>
}

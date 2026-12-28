package hiiragi283.lib.collection

/**
 * 値を[List]で管理する[MultiMap]の拡張インターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface ListMultiMap<K, out V> : MultiMap<K, V> {
    override fun get(key: K): List<V>

    override fun asMap(): Map<K, List<V>>
}

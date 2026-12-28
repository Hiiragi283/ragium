package hiiragi283.lib.collection

/**
 * 値を[List]で管理する[MutableMultiMap]の拡張インターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface MutableListMultiMap<K, V> :
    MutableMultiMap<K, V>,
    ListMultiMap<K, V>

package hiiragi283.lib.collection

/**
 * 値を[Set]で管理する[MutableMultiMap]の拡張インターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface MutableSetMultiMap<K, V> :
    MutableMultiMap<K, V>,
    SetMultiMap<K, V>

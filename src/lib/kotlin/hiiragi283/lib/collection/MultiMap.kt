package hiiragi283.lib.collection

/**
 * 一つのキーに対して複数の値が対応するコレクションを表すインターフェースです。
 * @param K キーのクラス
 * @param V 値のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface MultiMap<K, out V> {
    val isEmpty: Boolean

    operator fun contains(key: K): Boolean

    operator fun get(key: K): Collection<V>

    val keys: Set<K>
    val entries: List<Entry<K, V>>

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.19
     */
    interface Entry<out K, out V> {
        val key: K
        val values: Collection<V>

        fun flatten(): List<Pair<K, V>> = values.map { key to it }

        operator fun component1(): K = key

        operator fun component2(): Collection<V> = values
    }

    /**
     * [Map]に変換します。
     */
    fun asMap(): Map<K, Collection<V>>
}

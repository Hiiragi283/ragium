package hiiragi283.lib.item.armor

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
data class HTArmorCollection<out T>(val helmet: T, val chestplate: T, val leggings: T, val boots: T) : AbstractCollection<T>() {
    companion object {
        @JvmField
        val VALUES: HTArmorCollection<HTArmorType> =
            HTArmorCollection(HTArmorType.HELMET, HTArmorType.CHESTPLATE, HTArmorType.LEGGINGS, HTArmorType.BOOTS)
    }

    operator fun get(armorType: HTArmorType): T = when (armorType) {
        HTArmorType.HELMET -> helmet
        HTArmorType.CHESTPLATE -> chestplate
        HTArmorType.LEGGINGS -> leggings
        HTArmorType.BOOTS -> boots
    }

    override val size: Int = 4

    override fun iterator(): Iterator<T> = iterator {
        yield(helmet)
        yield(chestplate)
        yield(leggings)
        yield(boots)
    }

    inline fun <R> map(transform: (T) -> R): HTArmorCollection<R> = HTArmorCollection(
        transform(helmet),
        transform(chestplate),
        transform(leggings),
        transform(boots),
    )

    inline fun <U, R> zip(other: HTArmorCollection<U>, transform: (T, U) -> R): HTArmorCollection<R> = HTArmorCollection(
        transform(helmet, other.helmet),
        transform(chestplate, other.chestplate),
        transform(leggings, other.leggings),
        transform(boots, other.boots),
    )
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
inline fun <T> HTArmorCollection(init: (toolType: HTArmorType) -> T): HTArmorCollection<T> = HTArmorCollection.VALUES.map(init)

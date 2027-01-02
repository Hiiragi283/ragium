package hiiragi283.lib.item.armor

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
data object VanillaArmorCollections {
    @JvmField
    val COPPER: HTArmorCollection<HTSimpleDeferredItem> = create("copper")

    @JvmField
    val CHAINMAIL: HTArmorCollection<HTSimpleDeferredItem> = create("chainmail")

    @JvmField
    val IRON: HTArmorCollection<HTSimpleDeferredItem> = create("iron")

    @JvmField
    val GOLD: HTArmorCollection<HTSimpleDeferredItem> = create("golden")

    @JvmField
    val DIAMOND: HTArmorCollection<HTSimpleDeferredItem> = create("diamond")

    @JvmStatic
    private fun create(name: String): HTArmorCollection<HTSimpleDeferredItem> = create { armorType: HTArmorType -> armorType.createPath(name) }

    @JvmStatic
    private inline fun create(init: (armorType: HTArmorType) -> String): HTArmorCollection<HTSimpleDeferredItem> =
        HTArmorCollection { armorType: HTArmorType -> init(armorType).let(::vanillaId).let(::HTSimpleDeferredItem) }
}

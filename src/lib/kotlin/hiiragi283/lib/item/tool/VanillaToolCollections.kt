package hiiragi283.lib.item.tool

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
data object VanillaToolCollections {
    @JvmField
    val WOOD: HTToolCollection<HTSimpleDeferredItem> = create("wooden")

    @JvmField
    val STONE: HTToolCollection<HTSimpleDeferredItem> = create("stone")

    @JvmField
    val COPPER: HTToolCollection<HTSimpleDeferredItem> = create("copper")

    @JvmField
    val IRON: HTToolCollection<HTSimpleDeferredItem> = create("iron")

    @JvmField
    val GOLD: HTToolCollection<HTSimpleDeferredItem> = create("golden")

    @JvmField
    val DIAMOND: HTToolCollection<HTSimpleDeferredItem> = create("diamond")

    @JvmStatic
    private fun create(name: String): HTToolCollection<HTSimpleDeferredItem> = create { toolType: HTToolType -> toolType.createPath(name) }

    @JvmStatic
    private inline fun create(init: (toolType: HTToolType) -> String): HTToolCollection<HTSimpleDeferredItem> =
        HTToolCollection { toolType: HTToolType -> init(toolType).let(::vanillaId).let(::HTSimpleDeferredItem) }
}

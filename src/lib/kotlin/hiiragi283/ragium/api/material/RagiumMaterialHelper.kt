package hiiragi283.ragium.api.material

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
interface RagiumMaterialHelper {
    companion object {
        @JvmField
        val INSTANCE: RagiumMaterialHelper = RagiumAPI.getService()
    }

    fun getFuel(fuel: RagiumMaterial.Fuel): HTSimpleDeferredItem

    fun getDust(material: HTMaterialLike): HTSimpleDeferredItem?

    fun getDust(dustLike: RagiumMaterial.DustLike): HTSimpleDeferredItem

    fun getGem(material: HTMaterialLike): HTSimpleDeferredItem?

    fun getIngot(material: HTMaterialLike): HTSimpleDeferredItem?

    fun getNugget(material: HTMaterialLike): HTSimpleDeferredItem?
}

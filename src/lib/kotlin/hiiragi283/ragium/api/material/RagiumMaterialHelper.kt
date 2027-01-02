package hiiragi283.ragium.api.material

import com.mojang.serialization.DataResult
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.util.getOrNull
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

    fun getResult(part: HTItemPart, material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun getOrThrow(part: HTItemPart, material: HTMaterialLike): HTSimpleDeferredItem = getResult(part, material).orThrow

    fun getOrNull(part: HTItemPart, material: HTMaterialLike): HTSimpleDeferredItem? = getResult(part, material).getOrNull()

    // Raw
    fun rawResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun rawOrThrow(material: HTMaterialLike): HTSimpleDeferredItem = rawResult(material).orThrow

    fun rawOrNull(material: HTMaterialLike): HTSimpleDeferredItem? = rawResult(material).getOrNull()

    // Fuel
    fun fuelResult(fuel: RagiumMaterial.Fuel): DataResult<HTSimpleDeferredItem>

    fun fuelOrThrow(fuel: RagiumMaterial.Fuel): HTSimpleDeferredItem = fuelResult(fuel).orThrow

    fun fuelOrNull(fuel: RagiumMaterial.Fuel): HTSimpleDeferredItem? = fuelResult(fuel).getOrNull()

    // Dust
    fun dustResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun dustOrThrow(material: HTMaterialLike): HTSimpleDeferredItem = dustResult(material).orThrow

    fun dustOrNull(material: HTMaterialLike): HTSimpleDeferredItem? = dustResult(material).getOrNull()

    // Gem
    fun gemResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun gemOrThrow(material: HTMaterialLike): HTSimpleDeferredItem = gemResult(material).orThrow

    fun gemOrNull(material: HTMaterialLike): HTSimpleDeferredItem? = gemResult(material).getOrNull()

    // Ingot
    fun ingotResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun ingotOrThrow(material: HTMaterialLike): HTSimpleDeferredItem = ingotResult(material).orThrow

    fun ingotOrNull(material: HTMaterialLike): HTSimpleDeferredItem? = ingotResult(material).getOrNull()

    // Nugget
    fun nuggetResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem>

    fun nuggetOrThrow(material: HTMaterialLike): HTSimpleDeferredItem = nuggetResult(material).orThrow

    fun nuggetOrNull(material: HTMaterialLike): HTSimpleDeferredItem? = nuggetResult(material).getOrNull()
}

package hiiragi283.ragium.common.material

import com.mojang.serialization.DataResult
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.util.dataResult
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.common.item.RagiumItems

class RagiumMaterialHelperImpl : RagiumMaterialHelper {
    override fun getResult(part: HTItemPart, material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (part) {
        HTItemPart.RAW -> rawResult(material)

        HTItemPart.DUST -> dustResult(material)

        HTItemPart.GEM -> gemResult(material)

        HTItemPart.INGOT -> ingotResult(material)

        HTItemPart.NUGGET -> nuggetResult(material)

        else -> {
            when (material) {
                is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[part, material]
                else -> null
            }.dataResult { "Unregistered ${part.name.lowercase()} item for ${material.materialName}" }
        }
    }

    override fun rawResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (material) {
        RagiumMaterial.Metal.COPPER -> HTSimpleDeferredItem(vanillaId("raw_copper"))
        RagiumMaterial.Metal.IRON -> HTSimpleDeferredItem(vanillaId("raw_iron"))
        RagiumMaterial.Metal.GOLD -> HTSimpleDeferredItem(vanillaId("raw_gold"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.RAW, material]
        else -> null
    }.dataResult { "Unregistered raw item for ${material.materialName}" }

    override fun fuelResult(fuel: RagiumMaterial.Fuel): DataResult<HTSimpleDeferredItem> = when (fuel) {
        RagiumMaterial.Fuel.COAL -> HTSimpleDeferredItem(vanillaId("coal"))
        RagiumMaterial.Fuel.CHARCOAL -> HTSimpleDeferredItem(vanillaId("charcoal"))
        RagiumMaterial.Fuel.COAL_COKE -> RagiumItems.COAL_COKE
        RagiumMaterial.Fuel.PITCH_COKE -> RagiumItems.PITCH_COKE
    }.dataResult()

    override fun dustResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (material) {
        RagiumMaterial.Other.REDSTONE -> HTSimpleDeferredItem(vanillaId("redstone"))
        RagiumMaterial.Other.GLOWSTONE -> HTSimpleDeferredItem(vanillaId("glowstone_dust"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, material]
        else -> null
    }.dataResult { "Unregistered dust item for ${material.materialName}" }

    override fun gemResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (material) {
        RagiumMaterial.Gem.LAPIS -> HTSimpleDeferredItem(vanillaId("lapis_lazuli"))
        RagiumMaterial.Gem.QUARTZ -> HTSimpleDeferredItem(vanillaId("quartz"))
        RagiumMaterial.Gem.AMETHYST -> HTSimpleDeferredItem(vanillaId("amethyst_shard"))
        RagiumMaterial.Gem.DIAMOND -> HTSimpleDeferredItem(vanillaId("diamond"))
        RagiumMaterial.Gem.EMERALD -> HTSimpleDeferredItem(vanillaId("emerald"))
        RagiumMaterial.Gem.ECHO -> HTSimpleDeferredItem(vanillaId("echo_shard"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.GEM, material]
        else -> null
    }.dataResult { "Unregistered gem item for ${material.materialName}" }

    override fun ingotResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (material) {
        RagiumMaterial.Metal.COPPER -> HTSimpleDeferredItem(vanillaId("copper_ingot"))
        RagiumMaterial.Metal.IRON -> HTSimpleDeferredItem(vanillaId("iron_ingot"))
        RagiumMaterial.Metal.GOLD -> HTSimpleDeferredItem(vanillaId("gold_ingot"))
        RagiumMaterial.Alloy.NETHERITE -> HTSimpleDeferredItem(vanillaId("netherite_ingot"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.INGOT, material]
        else -> null
    }.dataResult { "Unregistered ingot item for ${material.materialName}" }

    override fun nuggetResult(material: HTMaterialLike): DataResult<HTSimpleDeferredItem> = when (material) {
        RagiumMaterial.Metal.COPPER -> HTSimpleDeferredItem(vanillaId("copper_nugget"))
        RagiumMaterial.Metal.IRON -> HTSimpleDeferredItem(vanillaId("iron_nugget"))
        RagiumMaterial.Metal.GOLD -> HTSimpleDeferredItem(vanillaId("gold_nugget"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.NUGGET, material]
        else -> null
    }.dataResult { "Unregistered nugget item for ${material.materialName}" }
}

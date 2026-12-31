package hiiragi283.ragium.common.material

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.common.item.RagiumItems

class RagiumMaterialHelperImpl : RagiumMaterialHelper {
    override fun getFuel(fuel: RagiumMaterial.Fuel): HTSimpleDeferredItem = when (fuel) {
        RagiumMaterial.Fuel.COAL -> HTSimpleDeferredItem(vanillaId("coal"))
        RagiumMaterial.Fuel.CHARCOAL -> HTSimpleDeferredItem(vanillaId("charcoal"))
        RagiumMaterial.Fuel.COAL_COKE -> RagiumItems.COAL_COKE
        RagiumMaterial.Fuel.PITCH_COKE -> RagiumItems.PITCH_COKE
    }

    override fun getDust(material: HTMaterialLike): HTSimpleDeferredItem? = when (material) {
        is RagiumMaterial.DustLike -> getDust(material)
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, material]
        else -> null
    }

    override fun getDust(dustLike: RagiumMaterial.DustLike): HTSimpleDeferredItem = when (dustLike) {
        RagiumMaterial.Other.REDSTONE -> HTSimpleDeferredItem(vanillaId("redstone"))
        RagiumMaterial.Other.GLOWSTONE -> HTSimpleDeferredItem(vanillaId("glowstone_dust"))
        else -> RagiumItems.getOrThrow(HTItemPart.DUST, dustLike)
    }

    override fun getGem(material: HTMaterialLike): HTSimpleDeferredItem? = when (material) {
        RagiumMaterial.Gem.LAPIS -> HTSimpleDeferredItem(vanillaId("lapis_lazuli"))
        RagiumMaterial.Gem.QUARTZ -> HTSimpleDeferredItem(vanillaId("quartz"))
        RagiumMaterial.Gem.AMETHYST -> HTSimpleDeferredItem(vanillaId("amethyst_shard"))
        RagiumMaterial.Gem.DIAMOND -> HTSimpleDeferredItem(vanillaId("diamond"))
        RagiumMaterial.Gem.EMERALD -> HTSimpleDeferredItem(vanillaId("emerald"))
        RagiumMaterial.Gem.ECHO -> HTSimpleDeferredItem(vanillaId("echo_shard"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.GEM, material]
        else -> null
    }

    override fun getIngot(material: HTMaterialLike): HTSimpleDeferredItem? = when (material) {
        RagiumMaterial.Metal.COPPER -> HTSimpleDeferredItem(vanillaId("copper_ingot"))
        RagiumMaterial.Metal.IRON -> HTSimpleDeferredItem(vanillaId("iron_ingot"))
        RagiumMaterial.Metal.GOLD -> HTSimpleDeferredItem(vanillaId("gold_ingot"))
        RagiumMaterial.Alloy.NETHERITE -> HTSimpleDeferredItem(vanillaId("netherite_ingot"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.INGOT, material]
        else -> null
    }

    override fun getNugget(material: HTMaterialLike): HTSimpleDeferredItem? = when (material) {
        RagiumMaterial.Metal.COPPER -> HTSimpleDeferredItem(vanillaId("copper_nugget"))
        RagiumMaterial.Metal.IRON -> HTSimpleDeferredItem(vanillaId("iron_nugget"))
        RagiumMaterial.Metal.GOLD -> HTSimpleDeferredItem(vanillaId("gold_nugget"))
        is RagiumMaterial -> RagiumItems.MATERIAL_ITEMS[HTItemPart.NUGGET, material]
        else -> null
    }
}

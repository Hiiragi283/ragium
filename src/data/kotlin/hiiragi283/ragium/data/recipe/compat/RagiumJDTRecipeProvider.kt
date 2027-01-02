package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.item.armor.HTArmorCollection
import hiiragi283.lib.item.armor.HTArmorType
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.material.HTItemPart
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import java.util.concurrent.CompletableFuture

class RagiumJDTRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "justdirethings") {
    override fun exportValues() {
        // Recycling
        for (material: JDTMaterial in JDTMaterial.entries) {
            recycleEquipment(
                material,
                HTToolCollection { toolType: HTToolType -> toolType.createPath(material).let(::item) },
                HTArmorCollection { armorType: HTArmorType -> armorType.createPath(material).let(::item) },
                gem = if (material == JDTMaterial.CELESTIGEM) item(material.materialName) else null,
                ingot = if (material == JDTMaterial.CELESTIGEM) null else item(HTItemPart.INGOT.createOldName(material)),
            )
        }
    }

    private fun item(path: String): HTSimpleDeferredItem = HTSimpleDeferredItem(integrationId(path))

    enum class JDTMaterial : HTMaterialLike {
        FERRICORE,
        BLAZEGOLD,
        CELESTIGEM,
        ECLIPSEALLOY,
        ;

        override val materialName: String = name.lowercase()

        val basePart: HTItemPart get() = when (this) {
            FERRICORE -> HTItemPart.INGOT
            BLAZEGOLD -> HTItemPart.INGOT
            CELESTIGEM -> HTItemPart.GEM
            ECLIPSEALLOY -> HTItemPart.INGOT
        }
        val basePrefix: HTTagPrefix get() = basePart.tagPrefix
    }
}

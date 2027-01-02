package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.item.armor.HTArmorCollection
import hiiragi283.lib.item.armor.HTArmorType
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialKey
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.common.item.RagiumItems
import me.desht.pneumaticcraft.common.registry.ModItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import java.util.concurrent.CompletableFuture

class RagiumPnCRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "pneumaticcraft") {
    companion object {
        @JvmField
        val COMPRESSED_IRON = HTMaterialKey("compressed_iron")
    }

    override fun exportValues() {
        // Compressed Iron
        RagiumRecipeBuilders.pressing {
            ingredient {
                +holderSet(CommonTagPrefixes.INGOT, COMPRESSED_IRON)
                count = 4
            }
            catalyst { items { +RagiumItems.GEAR_DIE } }
            result { +ModItems.COMPRESSED_IRON_GEAR }
        }.save(exporter)

        recycleEquipment(
            COMPRESSED_IRON,
            HTToolCollection { toolType: HTToolType ->
                when (toolType) {
                    HTToolType.SWORD -> ModItems.COMPRESSED_IRON_SWORD
                    HTToolType.SHOVEL -> ModItems.COMPRESSED_IRON_SHOVEL
                    HTToolType.PICKAXE -> ModItems.COMPRESSED_IRON_PICKAXE
                    HTToolType.AXE -> ModItems.COMPRESSED_IRON_AXE
                    HTToolType.HOE -> ModItems.COMPRESSED_IRON_HOE
                }
            },
            HTArmorCollection { armorType: HTArmorType ->
                when (armorType) {
                    HTArmorType.HELMET -> ModItems.COMPRESSED_IRON_HELMET
                    HTArmorType.CHESTPLATE -> ModItems.COMPRESSED_IRON_CHESTPLATE
                    HTArmorType.LEGGINGS -> ModItems.COMPRESSED_IRON_LEGGINGS
                    HTArmorType.BOOTS -> ModItems.COMPRESSED_IRON_BOOTS
                }
            },
            ingot = ModItems.COMPRESSED_IRON_INGOT,
        )
    }
}

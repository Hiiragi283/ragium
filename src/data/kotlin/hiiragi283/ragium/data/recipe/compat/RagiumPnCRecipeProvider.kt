package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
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
    override fun exportValues() {
        // Compressed Iron
        RagiumRecipeBuilders.pressing {
            ingredient {
                +holderSet(CommonTagPrefixes.INGOT, HTMaterialKey("compressed_iron"))
                count = 4
            }
            catalyst { items { +RagiumItems.GEAR_DIE } }
            result { +ModItems.COMPRESSED_IRON_GEAR }
            condition { modLoaded() }
        }.save(exporter)
    }
}

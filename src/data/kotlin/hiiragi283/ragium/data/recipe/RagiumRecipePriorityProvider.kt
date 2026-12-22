package hiiragi283.ragium.data.recipe

import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.RecipePrioritiesProvider
import java.util.concurrent.CompletableFuture

class RagiumRecipePriorityProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) :
    RecipePrioritiesProvider(output, registries, RagiumAPI.MOD_ID) {
    override fun start() {
        // Mechanical
        add("${RagiumConstants.CRUSHING}/dust/wood_from_full_fences_wooden", 100)
        add("${RagiumConstants.CRUSHING}/dust/wood_from_full_rods_wooden", 100)
        add("${RagiumConstants.CRUSHING}/dust/wood_from_full_wooden_slabs", 100)
        add("${RagiumConstants.CRUSHING}/dust/wood_from_full_wooden_stairs", 100)
        add("${RagiumConstants.CRUSHING}/string_from_full_carpet", 100)
        // Heat
        add("${RagiumConstants.ALLOYING}/aluminum_ingot_with_cryolite", 100)
        add("${RagiumConstants.MELTING}/molten_glass_from_panes", 100)
    }
}

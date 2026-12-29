package hiiragi283.ragium.data.tag

import hiiragi283.lib.HTConstants
import hiiragi283.lib.data.tag.HTFluidTagsProvider
import hiiragi283.lib.data.tag.HTTagDependType
import hiiragi283.lib.resource.toId
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.fluid.RagiumFluids
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import rearth.oritech.init.FluidContent
import java.util.concurrent.CompletableFuture

class RagiumFluidTagsProvider(output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    HTFluidTagsProvider(output, lookupProvider, RagiumAPI.MOD_ID) {
    override fun appendTags(registries: HolderLookup.Provider) {
        addContents(RagiumFluids.REGISTER.asSequence())

        useBuilder(RagiumTags.Fluids.ALCOHOLS) {
            addContentTag(RagiumFluids.ALCOHOL)
            addTag(HTConstants.COMMON.toId("methanol"), type = HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("ethanol"), type = HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("bioethanol"), type = HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("bio_ethanol"), type = HTTagDependType.OPTIONAL)
        }
        useBuilder(RagiumTags.Fluids.ALDEHYDES) {
            addContentTag(RagiumFluids.ALDEHYDE)
            addTag(HTConstants.COMMON.toId("formaldehyde"), type = HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("acetaldehyde"), type = HTTagDependType.OPTIONAL)
        }
        useBuilder(RagiumTags.Fluids.ELDRITCH) {
            addContentTag(RagiumFluids.ELDRITCH_FLUX)
            add(FluidContent.STILL_STRANGE_MATTER.key, type = HTTagDependType.OPTIONAL)
        }
        useBuilder(RagiumTags.Fluids.OIL_PETROLEUM) {
            addContentTag(RagiumFluids.CRUDE_OIL)
            addTag(HTCommonTags.Fluids.OIL, type = HTTagDependType.OPTIONAL)
        }
        useBuilder(RagiumTags.Fluids.OIL_PLANT) {
            addContentTag(RagiumFluids.PLANT_OIL)
            addTag(HTConstants.COMMON.toId("plantoil"), type = HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("seed_oil"), type = HTTagDependType.OPTIONAL)
        }
    }
}

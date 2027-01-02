package hiiragi283.ragium.common.item

import hiiragi283.lib.fluid.HTFlowingFluidHelper
import hiiragi283.lib.item.HTCreativeModeTabHelper
import hiiragi283.lib.item.alchemy.HTPotionHelper
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.registry.createKey
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.transfer.fluid.HTFluidTankUtil
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.level.material.Fluid
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.registries.RegisterEvent

data object RagiumCreativeModeTabs {
    @JvmStatic
    private fun create(name: String): ResourceKey<CreativeModeTab> = Registries.CREATIVE_MODE_TAB.createKey(RagiumAPI.id(name))

    @JvmField
    val COMMON: ResourceKey<CreativeModeTab> = create("common")

    @JvmField
    val FLUID: ResourceKey<CreativeModeTab> = create("fluid")

    @JvmField
    val POTION: ResourceKey<CreativeModeTab> = create("potion")

    @JvmStatic
    internal fun register(helper: RegisterEvent.RegisterHelper<CreativeModeTab>) {
        // Common
        helper.register(
            COMMON,
            HTCreativeModeTabHelper.createSimpleTab(
                COMMON,
                RagiumMaterialHelper.INSTANCE.ingotOrThrow(RagiumMaterial.Metal.RAGIUM),
            ) { parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output ->
                // Blocks
                HTCreativeModeTabHelper.addToDisplay(parameters, output, items = RagiumBlocks.REGISTER.asItemSequence())
                // Items
                HTCreativeModeTabHelper.addToDisplay(parameters, output, items = RagiumItems.REGISTER.asSequence())
            },
        )
        // Fluid
        helper.register(
            FLUID,
            HTCreativeModeTabHelper.createSimpleTab(
                FLUID,
                RagiumBlocks.CREATIVE_TANK,
            ) { parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output ->
                // Buckets
                HTCreativeModeTabHelper.addToDisplay(
                    parameters,
                    output,
                    items = RagiumFluids.REGISTER.asItemSequence().filterNot { RagiumFluids.POTION.bucketHolder == it },
                )
                // Creative Tanks
                for (fluid: Holder<Fluid> in parameters.holders.lookupOrThrow(Registries.FLUID).listElements()) {
                    if (!HTFlowingFluidHelper.isSource(fluid)) continue
                    val fluidStack = FluidStack(fluid, FluidType.BUCKET_VOLUME)
                    if (fluidStack.isEmpty) continue
                    RagiumBlocks.CREATIVE_TANK.asStack(patch = HTFluidTankUtil.createUpdatedPatch(fluidStack)).ifSuccess(output::accept)
                }
            },
        )
        // Potion
        helper.register(
            POTION,
            HTCreativeModeTabHelper.createSimpleTab(
                POTION,
                HTSimpleDeferredItem(vanillaId("potion")),
            ) { parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output ->
                parameters.holders()
                    .lookup(Registries.POTION)
                    .map { it.filterFeatures(parameters.enabledFeatures()) }
                    .stream()
                    .flatMap { it.listElements() }
                    .map { RagiumFluids.POTION.bucketHolder.asStackOrEmpty(patch = HTPotionHelper.createPotionPatch(it)) }
                    .forEach(output::accept)
            },
        )
    }
}

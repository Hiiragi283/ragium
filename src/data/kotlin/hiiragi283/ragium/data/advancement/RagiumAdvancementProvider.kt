package hiiragi283.ragium.data.advancement

import hiiragi283.lib.HTConstants
import hiiragi283.lib.advancement.AdvancementKey
import hiiragi283.lib.data.advancement.HTAdvancementBuilder
import hiiragi283.lib.data.advancement.HTAdvancementProvider
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.common.advancment.RagiumAdvancementKeys
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.advancements.AdvancementType
import net.minecraft.core.ClientAsset
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumAdvancementProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTAdvancementProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        // Root
        HTAdvancementBuilder.create(RagiumAdvancementKeys.ROOT) {
            display {
                +RagiumMaterialHelper.INSTANCE.dustOrThrow(RagiumMaterial.Metal.RAGIUM)
                +ClientAsset.ResourceTexture(vanillaId(HTConstants.BLOCK, "smooth_stone"))
                showToast = false
                showChat = false
            }
            inventory(getHasName(Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES)) {
                predicate { +holderSet(Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES) }
            }
        }.save(exporter)

        createSimple(
            RagiumAdvancementKeys.SOOTY_IRON,
            RagiumAdvancementKeys.ROOT,
            HTItemPart.INGOT,
            RagiumMaterial.Alloy.SOOTY_IRON,
        )
        createSimple(
            RagiumAdvancementKeys.INVAR,
            RagiumAdvancementKeys.SOOTY_IRON,
            HTItemPart.INGOT,
            RagiumMaterial.Alloy.STEEL,
        )
        createSimple(
            RagiumAdvancementKeys.BLACK_STEEL,
            RagiumAdvancementKeys.INVAR,
            HTItemPart.INGOT,
            RagiumMaterial.Alloy.BLACK_STEEL,
            AdvancementType.GOAL,
        )

        createSimple(
            RagiumAdvancementKeys.UPGRADE_STATION,
            RagiumAdvancementKeys.SOOTY_IRON,
            RagiumBlocks.UPGRADE_STATION,
        )

        mechanical()
        heat()
        chemical()
        resource()
        electronics()
        arcane()

        endGame()
    }

    override fun getName(): String = "Ragium Advancements"

    private fun mechanical() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.MECHANICAL)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.SOOTY_IRON,
            RagiumItems.getParts(HTMachineType.MECHANICAL),
        )
        createSimple(
            RagiumAdvancementKeys.ASSEMBLER,
            machineParts,
            RagiumBlocks.ASSEMBLER,
        )
        createSimple(
            RagiumAdvancementKeys.PULVERIZER,
            machineParts,
            RagiumBlocks.PULVERIZER,
        )
        createSimple(
            RagiumAdvancementKeys.CRUSHER,
            RagiumAdvancementKeys.PULVERIZER,
            RagiumBlocks.CRUSHER,
        )
    }

    private fun heat() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.HEAT)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.INVAR,
            RagiumItems.getParts(HTMachineType.HEAT),
        )
        createSimple(
            RagiumAdvancementKeys.SMELTER,
            machineParts,
            RagiumBlocks.SMELTER,
        )
        createSimple(
            RagiumAdvancementKeys.ALLOY_SMELTER,
            RagiumAdvancementKeys.SMELTER,
            RagiumBlocks.ALLOY_SMELTER,
        )
    }

    private fun chemical() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.CHEMICAL)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.BLACK_STEEL,
            RagiumItems.getParts(HTMachineType.CHEMICAL),
        )
        createSimple(
            RagiumAdvancementKeys.CHEMICAL_REACTOR,
            machineParts,
            RagiumBlocks.CHEMICAL_REACTOR,
        )
        createSimple(
            RagiumAdvancementKeys.PLASTIC,
            RagiumAdvancementKeys.CHEMICAL_REACTOR,
            RagiumFluids.MOLTEN_PLASTIC,
        )
    }

    private fun resource() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.RESOURCE)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.PLASTIC,
            RagiumItems.getParts(HTMachineType.RESOURCE),
        )
        createSimple(
            RagiumAdvancementKeys.BREWERY,
            machineParts,
            RagiumBlocks.BREWERY,
        )
    }

    private fun electronics() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.ELECTRONICS)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.ASSEMBLER,
            RagiumItems.getParts(HTMachineType.ELECTRONICS),
        )
        createSimple(
            RagiumAdvancementKeys.SCANNER,
            machineParts,
            RagiumBlocks.SCANNER,
        )
        createSimple(
            RagiumAdvancementKeys.RECONSTRUCTOR,
            RagiumAdvancementKeys.SCANNER,
            RagiumBlocks.RECONSTRUCTOR,
        )
        createSimple(
            RagiumAdvancementKeys.ELDRITCH,
            RagiumAdvancementKeys.RECONSTRUCTOR,
            RagiumItems.ELDRITCH_PEARL,
        )
    }

    private fun arcane() {
        val machineParts: AdvancementKey = RagiumAdvancementKeys.MACHINE_PARTS.getValue(HTMachineType.ARCANE)
        createSimple(
            machineParts,
            RagiumAdvancementKeys.ELDRITCH,
            RagiumItems.getParts(HTMachineType.ARCANE),
        )
        createSimple(
            RagiumAdvancementKeys.ENCHANTER,
            machineParts,
            RagiumBlocks.ENCHANTER,
        )
    }

    private fun endGame() {
        createSimple(
            RagiumAdvancementKeys.RAGINITE,
            RagiumAdvancementKeys.ROOT,
            HTItemPart.DUST,
            RagiumMaterial.Other.RAGINITE,
        )
        createSimple(
            RagiumAdvancementKeys.RAGIUM,
            RagiumAdvancementKeys.RAGINITE,
            HTItemPart.INGOT,
            RagiumMaterial.Metal.RAGIUM,
            AdvancementType.GOAL,
        )
        createSimple(
            RagiumAdvancementKeys.RAGIUM_SABER,
            RagiumAdvancementKeys.RAGIUM,
            RagiumItems.RAGIUM_SABER,
            AdvancementType.CHALLENGE,
        )
    }

    // Extensions
    private fun createSimple(
        key: AdvancementKey,
        parentKey: AdvancementKey,
        item: HTSimpleDeferredItem,
        type: AdvancementType = AdvancementType.TASK,
    ) {
        HTAdvancementBuilder.create(key) {
            +parentKey
            display {
                +item
                this.type = type
            }
            inventory(getHasName(item)) { predicate { items { +item } } }
        }.save(exporter)
    }

    private fun createSimple(
        key: AdvancementKey,
        parentKey: AdvancementKey,
        item: HTSimpleDeferredBlockAndItem,
        type: AdvancementType = AdvancementType.TASK,
    ) {
        HTAdvancementBuilder.create(key) {
            +parentKey
            display {
                +item
                this.type = type
            }
            inventory(getHasName(item)) { predicate { items { +item } } }
        }.save(exporter)
    }

    private fun createSimple(key: AdvancementKey, parentKey: AdvancementKey, fluid: HTFluidContent, type: AdvancementType = AdvancementType.TASK) {
        HTAdvancementBuilder.create(key) {
            +parentKey
            display {
                +fluid.bucketHolder
                this.type = type
            }
            fluid(getHasName(fluid)) { predicate { +holderSet(fluid) } }
        }.save(exporter)
    }

    private fun createSimple(
        key: AdvancementKey,
        parentKey: AdvancementKey,
        part: HTItemPart,
        material: RagiumMaterial,
        type: AdvancementType = AdvancementType.TASK,
    ) {
        val item: HTSimpleDeferredItem = RagiumMaterialHelper.INSTANCE.getOrThrow(part, material)
        HTAdvancementBuilder.create(key) {
            +parentKey
            display {
                +item
                this.type = type
            }
            inventory(getHasName(item)) { predicate { +holderSet(part.tagPrefix, material) } }
        }.save(exporter)
    }
}

package hiiragi283.ragium.data.lang

import hiiragi283.lib.advancement.AdvancementKey
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.data.lang.HTLangName
import hiiragi283.lib.data.lang.HTLangPatternProvider
import hiiragi283.lib.data.lang.HTLangProvider
import hiiragi283.lib.data.lang.HTLangType
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.text.HTCommonTranslation
import hiiragi283.lib.text.HTHasTranslationKey
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.material.HTBlockPart
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.HTStorageBlockPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.common.advancment.RagiumAdvancementKeys
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.world.item.DyeColor

interface RagiumLangProvider {
    fun addPatternTranslations(provider: HTLangProvider) {
        val langType: HTLangType = provider.langType
        val partsPattern = HTLangPatternProvider("Machine Parts (%s)", "機械部品 (%s)")
        // Advancement
        val partsDescPattern = HTLangPatternProvider("Craft Machine Parts (%s)", "機械部品 (%s)を作る")
        for ((machineType: HTMachineType, key: AdvancementKey) in RagiumAdvancementKeys.MACHINE_PARTS) {
            val name: HTLangName = HTMachineType.TRANSLATED_NAMES[machineType] ?: continue
            provider.add(
                key,
                partsPattern.translate(langType, name),
                partsDescPattern.translate(langType, name),
            )
        }
        // Block
        val waxedCopper = HTLangPatternProvider("Waxed %s", "錆止めされた%s")
        RagiumBlocks.MATERIAL_BLOCKS
            .forEach { (part: HTBlockPart, material: RagiumMaterial, block: HTHasTranslationKey) ->
                provider.add(block, part, material)
            }
        provider.add(RagiumBlocks.ECHO_BLOCK, HTStorageBlockPart.DEFAULT, RagiumMaterial.Gem.ECHO)
        provider.add(RagiumBlocks.FLUORITE_BLOCK, HTStorageBlockPart.DEFAULT, RagiumMaterial.Gem.FLUORITE)
        provider.addDecoration(RagiumBlocks.FLUORITE_DECORATION, RagiumMaterial.Gem.FLUORITE)

        val sandyBlock = HTLangName("Sandy Block", "砂びたブロック")
        provider.add(RagiumBlocks.SANDY_BLOCK, sandyBlock)
        provider.addDecoration(RagiumBlocks.SANDY_BLOCK_DECORATION, sandyBlock)
        val sandyBricks = HTLangName("Sandy Bricks", "砂レンガ")
        provider.add(RagiumBlocks.SANDY_BRICKS, sandyBricks)
        provider.addDecoration(RagiumBlocks.SANDY_BRICK_DECORATION, sandyBricks)

        translateTiered(provider, RagiumBlocks.MACHINE_CASINGS, HTLangName("Machine Casing", "機械筐体"))
        translateTiered(provider, RagiumBlocks.DECORATION_CASINGS, HTLangName("Decoration Casing", "装飾用筐体"))
        val casingPattern = HTLangPatternProvider("Decoration Hull (%s)", "装飾用外装 (%s)")
        for ((machineType: HTMachineType, hull: HTHasTranslationKey) in RagiumBlocks.DECORATION_HULLS) {
            val name: HTLangName = HTMachineType.TRANSLATED_NAMES[machineType] ?: continue
            provider.add(hull, casingPattern, name)
        }
        // Fluid
        val dyePattern = HTLangPatternProvider("%s Dye", "%sの染料")
        for (color: DyeColor in DyeColor.entries) {
            provider.addFluid(
                RagiumFluids.DYES[color],
                dyePattern.translate(langType, HTColoredCollection.TRANSLATED_NAMES[color]),
            )
        }
        // Item
        RagiumItems.MATERIAL_ITEMS
            .forEach { (part: HTItemPart, material: RagiumMaterial, item: HTHasTranslationKey) ->
                var patternProvider: HTLangPatternProvider = part
                if (part == HTItemPart.DUST) {
                    if (material is RagiumMaterial.Other && material.isPulp) {
                        patternProvider = HTLangPatternProvider("%s Pulp", "%sパルプ")
                    }
                }
                provider.add(item, patternProvider, material)
            }
        provider.add(RagiumItems.COAL_COKE, RagiumMaterial.Fuel.COAL_COKE)
        provider.add(RagiumItems.PITCH_COKE, RagiumMaterial.Fuel.PITCH_COKE)

        translateTiered(provider, RagiumItems.CIRCUIT_BOARDS, HTLangName("Circuit Board", "回路基板"))
        translateTiered(provider, RagiumItems.CIRCUITS, HTLangName("Circuit", "回路"))

        for ((machineType: HTMachineType, parts: HTHasTranslationKey) in RagiumItems.MACHINE_PARTS) {
            val name: HTLangName = HTMachineType.TRANSLATED_NAMES[machineType] ?: continue
            provider.add(parts, partsPattern, name)
        }
        for ((material: RagiumMaterial, tools: HTToolCollection<HTSimpleDeferredItem>) in RagiumItems.TOOLS) {
            for (toolType: HTToolType in HTToolType.entries) {
                provider.add(tools[toolType], toolType, material)
            }
        }

        // Text
        // API - Constants
        provider.add(HTCommonTranslation.TRUE, "True")
        provider.add(HTCommonTranslation.FALSE, "False")
        // API - GUI
        provider.add(HTCommonTranslation.CAPACITY, $$"Capacity: %1$s")
        provider.add(HTCommonTranslation.CAPACITY_MB, $$"Capacity: %1$s mB")
        provider.add(HTCommonTranslation.CAPACITY_FE, $$"Capacity: %1$s FE")

        provider.add(HTCommonTranslation.STORED, $$"%1$s: %2$s")
        provider.add(HTCommonTranslation.STORED_MB, $$"%1$s: %2$s mB")
        provider.add(HTCommonTranslation.STORED_FE, $$"%1$s FE")
        provider.add(HTCommonTranslation.STORED_EXP, $$"%1$s Exp")

        provider.add(HTCommonTranslation.FRACTION, $$"%1$s / %2$s")
        provider.add(HTCommonTranslation.PERCENTAGE, $$"%1$s %%")

        provider.add(HTCommonTranslation.TICK, $$"%1$s ticks")
    }

    private fun translateTiered(provider: HTLangProvider, content: HTTieredContents<HTHasTranslationKey>, name: HTLangName) {
        content.zip(HTTieredContents.TRANSLATE_PATTERNS) { board: HTHasTranslationKey, pattern: HTLangPatternProvider ->
            provider.add(board, pattern, name)
        }
    }
}

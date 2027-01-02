package hiiragi283.ragium.data.texture

import hiiragi283.lib.HTConstants
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.data.texture.HTTextureProvider
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.modifyPath
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.HTPart
import hiiragi283.ragium.api.material.HTStorageBlockPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import java.awt.image.BufferedImage

class RagiumTextureProvider(output: PackOutput, existingResources: ResourceManager) : HTTextureProvider(output, RagiumAPI.MOD_ID, existingResources) {
    override fun generate(output: (Identifier, BufferedImage) -> Unit) {
        // Material Blocks
        for ((material: RagiumMaterial, block: HTSimpleDeferredBlockAndItem) in RagiumBlocks.STORAGE_BLOCKS) {
            getPartTexture(HTStorageBlockPart.DEFAULT, material)
                .onSuccess {
                    output(
                        block.blockId(),
                        it.replacePalette(getOrCreateColors(id(material.palette))),
                    )
                }
        }
        // Blocks
        output(
            RagiumBlocks.SANDY_BLOCK.blockId(),
            readTexture(vanillaId(HTConstants.BLOCK, "polished_tuff")).getOrThrow().gradientMap(0xaa6644, 0xffcc99, min = 32, max = 224),
        )
        output(
            RagiumBlocks.SANDY_BRICKS.blockId(),
            readTexture(vanillaId(HTConstants.BLOCK, "tuff_bricks")).getOrThrow().gradientMap(0xaa6644, 0xffcc99, min = 32, max = 224),
        )

        // Material Items
        RagiumItems.MATERIAL_ITEMS.forEach { (part: HTItemPart, material: RagiumMaterial, item: HTSimpleDeferredItem) ->
            if (existingResources.getResource(id(material.palette).modifyPath { "palettes/$it.gpl" }).isEmpty) {
                DataProvider.LOGGER.warn("Missing material palette for $material")
                return@forEach
            }
            getPartTexture(part, material)
                .onFailure { DataProvider.LOGGER.warn("Missing part texture for $part") }
                .onSuccess {
                    output(
                        item.itemId(),
                        it.replacePalette(getOrCreateColors(id(material.palette))),
                    )
                }
        }
        // Items
        val fuelBase: BufferedImage = readTexture(id("material_set", "default", "fuel")).getOrThrow()
        output(
            RagiumItems.COAL_COKE.itemId(),
            fuelBase.replacePalette(getOrCreateColors(id(RagiumMaterial.Fuel.COAL_COKE.palette))),
        )
        output(
            RagiumItems.PITCH_COKE.itemId(),
            fuelBase.replacePalette(getOrCreateColors(id(RagiumMaterial.Fuel.PITCH_COKE.palette))),
        )
        output(
            RagiumItems.RAGI_CRYSTAL.itemId(),
            readTexture(id("material_set", "diamond", "gem"))
                .getOrThrow()
                .replacePalette(getOrCreateColors(id(RagiumMaterial.Metal.RAGIUM.palette))),
        )
        // Tool Items
        generateTools(output, RagiumMaterial.Alloy.SOOTY_IRON, RagiumItems.SOOTY_IRON_TOOLS)
        generateTools(output, RagiumMaterial.Alloy.INVAR, RagiumItems.INVAR_TOOLS)
    }

    private fun getPartTexture(part: HTPart, material: RagiumMaterial): Result<BufferedImage> =
        material.textureSet.getPartTexture(part, ::readTexture)

    private fun generateTools(output: (Identifier, BufferedImage) -> Unit, material: RagiumMaterial, tools: HTToolCollection<HTSimpleDeferredItem>) {
        tools.zip(HTToolCollection.VALUES) { tool: HTSimpleDeferredItem, toolType: HTToolType ->
            output(
                tool.itemId(),
                readTexture(id("material_set", "default", toolType.serializedName))
                    .getOrThrow()
                    .replacePalette(getOrCreateColors(id(material.palette))),
            )
        }
    }

    private fun BufferedImage.replacePalette(colors: IntArray): BufferedImage = this.replacePalette(
        mapOf(
            0x1a1a1a to colors[0],
            0x333333 to colors[1],
            0x555555 to colors[2],
            0x777777 to colors[3],
            0x999999 to colors[4],
            0xbbbbbb to colors[5],
            0xdddddd to colors[6],
        ),
    )

    private fun BufferedImage.replacePalette(colors: List<Int>): BufferedImage = this.replacePalette(
        mapOf(
            0x1a1a1a to colors[0],
            0x333333 to colors[1],
            0x555555 to colors[2],
            0x777777 to colors[3],
            0x999999 to colors[4],
            0xbbbbbb to colors[5],
            0xdddddd to colors[6],
        ),
    )
}

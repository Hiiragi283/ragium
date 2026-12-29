package hiiragi283.ragium.client.renderer.multiblock

import hiiragi283.lib.multiblock.HTMultiblockAcceptor
import hiiragi283.lib.multiblock.HTMultiblockPart
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.BlockModelResolver
import net.minecraft.client.renderer.block.model.BlockDisplayContext
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level

/**
 * 参照 : [TechReborn - HologramRenderer](https://github.com/TechReborn/TechReborn/blob/26.4.1/RebornCore/src/client/java/reborncore/client/multiblock/HologramRenderer.java)
 */
class HTMultiblockViewer(
    private val level: Level,
    private val resolver: BlockModelResolver,
    private val state: HTMultiblockPreviewRenderer.RenderState,
) : HTMultiblockAcceptor {
    companion object {
        @JvmField
        val BLOCK_DISPLAY_CONTEXT: BlockDisplayContext = BlockDisplayContext.create()
    }

    override fun add(x: Int, y: Int, z: Int, part: HTMultiblockPart): HTMultiblockAcceptor = apply {
        val renderState = BlockModelRenderState()
        val pos = BlockPos(x, y, z)
        resolver.update(renderState, part.getPreviewState(level, pos), BLOCK_DISPLAY_CONTEXT)
        state.states[pos] = renderState
    }
}

package hiiragi283.ragium.client.renderer.multiblock

import com.mojang.blaze3d.vertex.PoseStack
import hiiragi283.lib.renderer.HTBlockEntityRenderer
import hiiragi283.ragium.common.blockentity.HTBlockEntity
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.block.BlockModelResolver
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.LightCoordsUtil
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

/**
 * 参照 : [TechReborn - MultiblockRenderer](https://github.com/TechReborn/TechReborn/blob/26.4.1/RebornCore/src/client/java/reborncore/client/multiblock/MultiblockRenderer.java)
 */
class HTMultiblockPreviewRenderer<BE : HTBlockEntity>(context: BlockEntityRendererProvider.Context) :
    HTBlockEntityRenderer<BE, HTMultiblockPreviewRenderer.RenderState>(context) {
    private val resolver: BlockModelResolver = context.blockModelResolver

    override fun createRenderState(): RenderState = RenderState()

    override fun extractRenderState(
        blockEntity: BE,
        state: RenderState,
        partialTicks: Float,
        cameraPosition: Vec3,
        breakProgress: ModelFeatureRenderer.CrumblingOverlay?,
    ) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress)
        state.states.clear()
        val level: Level = blockEntity.level ?: return
        if (blockEntity.hasMultiblock() && blockEntity.validStructure.isFalse) {
            val front: Direction = blockEntity.getFront() ?: Direction.NORTH
            blockEntity.writeMultiblock(HTMultiblockViewer(level, resolver, state).rotate(front))
        }
    }

    override fun submit(state: RenderState, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, camera: CameraRenderState) {
        for ((pos: BlockPos, renderState: BlockModelRenderState) in state.states) {
            poseStack.pushPose()
            poseStack.translate(pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)
            poseStack.scale(0.6f, 0.6f, 0.6f)
            poseStack.translate(-0.5, -0.5, -0.5)
            renderState.submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0)
            poseStack.popPose()
        }
    }

    class RenderState : BlockEntityRenderState() {
        val states: MutableMap<BlockPos, BlockModelRenderState> = hashMapOf()
    }
}

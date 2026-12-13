package hiiragi283.ragium.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import hiiragi283.lib.HTConstants
import hiiragi283.lib.renderer.HTBlockEntityRenderer
import hiiragi283.lib.renderer.HTRenderHelper
import hiiragi283.lib.renderer.state.HTEnergyContentRenderState
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.common.blockentity.storage.battery.HTBaseBatteryBlockEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.Sheets
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.data.AtlasIds
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f

class HTBatteryBlockEntityRenderer(context: BlockEntityRendererProvider.Context) :
    HTBlockEntityRenderer<HTBaseBatteryBlockEntity, HTEnergyContentRenderState.ForBlockEntity>(context) {
    companion object {
        @JvmStatic
        private val FROM: Vector3f = Vector3f(4 / 16f, 4 / 16f, 4 / 16f)

        @JvmStatic
        fun renderCube(renderState: HTEnergyContentRenderState.ForBlockEntity, submitNodeCollector: SubmitNodeCollector, poseStack: PoseStack) {
            renderCube(renderState, submitNodeCollector, poseStack, renderState.lightCoords)
        }

        @JvmStatic
        fun renderCube(renderState: HTEnergyContentRenderState, submitNodeCollector: SubmitNodeCollector, poseStack: PoseStack, lightCoords: Int) {
            val fillingLevel: Float = renderState.fillingLevel
            if (fillingLevel <= 0f) return
            HTRenderHelper.submitCube(
                submitNodeCollector,
                poseStack,
                Sheets.translucentBlockItemSheet(),
                FROM,
                Vector3f(12 / 16f, (4 + 8 * fillingLevel) / 16f, 12 / 16f),
                Minecraft.getInstance().atlasManager.getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(vanillaId(HTConstants.BLOCK, "water_still")),
                0xffff003f.toInt(),
                lightCoords,
            )
        }
    }

    override fun createRenderState(): HTEnergyContentRenderState.ForBlockEntity = HTEnergyContentRenderState.ForBlockEntity()

    override fun extractRenderState(
        blockEntity: HTBaseBatteryBlockEntity,
        state: HTEnergyContentRenderState.ForBlockEntity,
        partialTicks: Float,
        cameraPosition: Vec3,
        breakProgress: ModelFeatureRenderer.CrumblingOverlay?,
    ) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress)
        state.extractRenderState(blockEntity.storage)
    }

    override fun submit(
        state: HTEnergyContentRenderState.ForBlockEntity,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        camera: CameraRenderState,
    ) {
        renderCube(state, submitNodeCollector, poseStack)
    }
}

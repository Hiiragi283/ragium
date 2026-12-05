package hiiragi283.ragium.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.serialization.MapCodec
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.renderer.state.HTFluidContentRenderState
import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.transfer.fluid.HTFluidTank
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Vector3fc
import java.util.function.Consumer

/**
 * 参照 : [Oritech - PortableTankItemRenderer](https://github.com/Rearth/Oritech/blob/26.1/src/main/java/rearth/oritech/client/renderers/PortableTankItemRenderer.java)
 */
class HTTankItemRenderer(val tankModelId: Identifier) : SpecialModelRenderer<HTFluidContentRenderState.ForItemStack> {
    override fun submit(
        argument: HTFluidContentRenderState.ForItemStack?,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        lightCoords: Int,
        overlayCoords: Int,
        hasFoil: Boolean,
        outlineColor: Int,
    ) {
        if (argument == null) return
        poseStack.pushPose()

        poseStack.pushPose()
        poseStack.translate(0.5, 0.5, 0.5)
        argument.baseModelState.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor)
        poseStack.popPose()

        HTTankBlockEntityRenderer.renderTank(argument, submitNodeCollector, poseStack, lightCoords)
        poseStack.popPose()
    }

    override fun getExtents(output: Consumer<Vector3fc>) {}

    override fun extractArgument(stack: ItemStack): HTFluidContentRenderState.ForItemStack? {
        val view: HTFluidTank = HTFluidCapabilities.getSlot(stack, 0) ?: return null

        val client: Minecraft = Minecraft.getInstance()
        val baseModelState = ItemStackRenderState()
        client.modelManager
            .getItemModel(tankModelId)
            .update(baseModelState, stack, client.itemModelResolver, ItemDisplayContext.NONE, client.level, null, 0)

        val renderState = HTFluidContentRenderState.ForItemStack(baseModelState)
        renderState.extractRenderState(view)
        return renderState
    }

    //    Unbaked    //

    @JvmRecord
    data class Unbaked(val tankModelId: Identifier) : SpecialModelRenderer.Unbaked<HTFluidContentRenderState.ForItemStack> {
        companion object {
            @JvmField
            val CODEC: MapCodec<Unbaked> = HTCodecs.recordMap { instance ->
                instance.group(Identifier.CODEC.fieldOf("model_id").forGetter(Unbaked::tankModelId)).apply(instance, ::Unbaked)
            }
        }

        override fun bake(context: SpecialModelRenderer.BakingContext): HTTankItemRenderer = HTTankItemRenderer(this.tankModelId)

        override fun type(): MapCodec<Unbaked> = CODEC
    }
}

package hiiragi283.ragium.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.serialization.MapCodec
import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.renderer.state.HTEnergyContentRenderState
import hiiragi283.lib.serialization.codec.HTCodecs
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Vector3fc
import java.util.function.Consumer

class HTBatteryItemRenderer(val tankModelId: Identifier) : SpecialModelRenderer<HTEnergyContentRenderState.ForItemStack> {
    override fun submit(
        argument: HTEnergyContentRenderState.ForItemStack?,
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

        HTBatteryBlockEntityRenderer.renderCube(argument, submitNodeCollector, poseStack, lightCoords)
        poseStack.popPose()
    }

    override fun getExtents(output: Consumer<Vector3fc>) {}

    override fun extractArgument(stack: ItemStack): HTEnergyContentRenderState.ForItemStack {
        val client: Minecraft = Minecraft.getInstance()
        val baseModelState = ItemStackRenderState()
        client.modelManager
            .getItemModel(tankModelId)
            .update(baseModelState, stack, client.itemModelResolver, ItemDisplayContext.NONE, client.level, null, 0)

        val renderState = HTEnergyContentRenderState.ForItemStack(baseModelState)
        HTEnergyCapabilities.getStorage(stack)?.let(renderState::extractRenderState)
        return renderState
    }

    //    Unbaked    //

    @JvmRecord
    data class Unbaked(val batteryModelId: Identifier) : SpecialModelRenderer.Unbaked<HTEnergyContentRenderState.ForItemStack> {
        companion object {
            @JvmField
            val CODEC: MapCodec<Unbaked> = HTCodecs.recordMap { instance ->
                instance.group(Identifier.CODEC.fieldOf("model_id").forGetter(Unbaked::batteryModelId)).apply(instance, ::Unbaked)
            }
        }

        override fun bake(context: SpecialModelRenderer.BakingContext): HTBatteryItemRenderer = HTBatteryItemRenderer(this.batteryModelId)

        override fun type(): MapCodec<Unbaked> = CODEC
    }
}

package hiiragi283.ragium.common.block.storage.tank

import hiiragi283.lib.registry.HTDeferredBlockEntityType
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.world.getTypedBlockEntity
import hiiragi283.ragium.common.block.entity.storage.tank.HTBaseTankBlockEntity
import hiiragi283.ragium.common.block.storage.HTStorageBlock
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.transfer.fluid.FluidUtil

open class HTTankBlock(type: HTDeferredBlockEntityType<*>, properties: Properties) : HTStorageBlock(type, properties) {
    companion object {
        @JvmField
        val SHAPE: VoxelShape = box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0)
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape = SHAPE

    override fun useItemOn(
        itemStack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
    ): InteractionResult {
        if (itemStack.isEmpty) return InteractionResult.TRY_WITH_EMPTY_HAND
        if (level is ServerLevel) {
            if (!player.isShiftKeyDown) {
                val tank: HTFluidTank =
                    level.getTypedBlockEntity<HTBaseTankBlockEntity>(pos)?.tank ?: return InteractionResult.FAIL
                if (interactTank(itemStack, state, level, pos, player, hand, hitResult, tank)) {
                    return InteractionResult.SUCCESS_SERVER
                }
            }
            return InteractionResult.PASS
        } else {
            return InteractionResult.CONSUME
        }
    }

    protected open fun interactTank(
        itemStack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
        tank: HTFluidTank,
    ): Boolean = FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.direction, null)
}

package hiiragi283.ragium.mixin;

import hiiragi283.lib.advancement.criterion.HTFluidChangedTrigger;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "initMenu", at = @At("TAIL"))
    private void ragium$initMenu(AbstractContainerMenu container, CallbackInfo ci) {
        container.addSlotListener(
                new ContainerListener() {
                    @Override
                    public void slotChanged(
                            @NonNull AbstractContainerMenu container,
                            int slotIndex,
                            @NonNull ItemStack itemStack) {
                        Slot slot = container.getSlot(slotIndex);
                        if (!(slot instanceof ResultSlot)) {
                            ServerPlayer player = ragium$self();
                            Inventory inventory = player.getInventory();
                            if (slot.container == inventory) {
                                HTFluidChangedTrigger.INSTANCE.trigger(
                                        player, inventory, itemStack);
                            }
                        }
                    }

                    @Override
                    public void dataChanged(
                            @NonNull AbstractContainerMenu container, int id, int value) {}
                });
    }

    @Unique
    private @NonNull ServerPlayer ragium$self() {
        return (ServerPlayer) (Object) this;
    }
}

package dev.antighost.mixin;

import dev.antighost.AntiGhostTotem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onScreenHandlerSlotUpdate", at = @At("TAIL"))
    private void antighost$slot(ScreenHandlerSlotUpdateS2CPacket packet, CallbackInfo ci) {
        if (packet.getSyncId() == 0 && packet.getSlot() == AntiGhostTotem.OFFHAND_SLOT) {
            AntiGhostTotem.serverOffhandTotem = packet.getStack().isOf(Items.TOTEM_OF_UNDYING);
            AntiGhostTotem.serverStateKnown = true;
        }
    }

    @Inject(method = "onInventory", at = @At("TAIL"))
    private void antighost$inventory(InventoryS2CPacket packet, CallbackInfo ci) {
        if (packet.syncId() == 0 && packet.contents().size() > AntiGhostTotem.OFFHAND_SLOT) {
            AntiGhostTotem.serverOffhandTotem =
                    packet.contents().get(AntiGhostTotem.OFFHAND_SLOT).isOf(Items.TOTEM_OF_UNDYING);
            AntiGhostTotem.serverStateKnown = true;
        }
    }

    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void antighost$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (packet.getStatus() == 35 && mc.player != null
                && packet.getEntity(mc.world) == mc.player) {
            AntiGhostTotem.onSelfPop();
        }
    }
}

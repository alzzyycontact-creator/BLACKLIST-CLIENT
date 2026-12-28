/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket
 *  net.minecraft.network.packet.s2c.play.InventoryS2CPacket
 *  net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.WorldEventS2CPacket
 *  net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket
 *  net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket
 *  net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method={"onWorldEvent"}, at={@At(value="TAIL")})
    private void blacklistRig$blackjackFoDispensed(WorldEventS2CPacket worldEventS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.levelEvent(worldEventS2CPacket);
    }

    @Inject(method={"onBlockUpdate"}, at={@At(value="TAIL")})
    private void blacklistRig$higherLowerBlockTrigger(BlockUpdateS2CPacket blockUpdateS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.blockUpdate(blockUpdateS2CPacket.getPos(), blockUpdateS2CPacket.getState());
    }

    @Inject(method={"onChunkDeltaUpdate"}, at={@At(value="TAIL")})
    private void blacklistRig$higherLowerChunkTriggers(ChunkDeltaUpdateS2CPacket chunkDeltaUpdateS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.sectionUpdate(chunkDeltaUpdateS2CPacket);
    }

    @Inject(method={"onCloseScreen"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V", shift=At.Shift.AFTER)})
    private void blacklistRig$traceServerClose(CloseScreenS2CPacket closeScreenS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.serverClose(closeScreenS2CPacket.getSyncId());
    }

    @Inject(method={"onInventory"}, at={@At(value="TAIL")})
    private void blacklistRig$paperInventorySynchronized(InventoryS2CPacket inventoryS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.containerContent(inventoryS2CPacket);
    }

    @Inject(method={"onSetCursorItem"}, at={@At(value="TAIL")})
    private void blacklistRig$higherLowerCursor(SetCursorItemS2CPacket setCursorItemS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.serverCursor(setCursorItemS2CPacket.contents());
    }

    @Inject(method={"onSetPlayerInventory"}, at={@At(value="TAIL")})
    private void blacklistRig$higherLowerInventorySlot(SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.playerInventorySlot(setPlayerInventoryS2CPacket);
    }

    @Inject(method={"onScreenHandlerSlotUpdate"}, at={@At(value="TAIL")})
    private void blacklistRig$previewBlackjackDealtCard(ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.containerSlot(screenHandlerSlotUpdateS2CPacket);
    }

    @WrapOperation(method={"onScreenHandlerSlotUpdate"}, at={@At(value="INVOKE", target="Lnet/minecraft/item/ItemStack;setBobbingAnimationTime(I)V")}, require=0)
    private void T(ItemStack itemStack, int n, Operation<Void> operation) {
        if (RigHooks.dealBobAllowed(itemStack)) {
            operation.call(new Object[]{itemStack, n});
        }
    }

    @Inject(method={"onItemPickupAnimation"}, at={@At(value="TAIL")})
    private void blacklistRig$paperPickupConfirmed(ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.takeItemEntity(itemPickupAnimationS2CPacket);
    }

    @Inject(method={"onPlaySound"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$muteServerFramePopNearArrowGame(PlaySoundS2CPacket playSoundS2CPacket, CallbackInfo callbackInfo) {
        com.blacklist.module.modules.finding.SoundDetector.observe(playSoundS2CPacket);
        if (RigHooks.muteSound(playSoundS2CPacket)) {
            callbackInfo.cancel();
        }
    }
}


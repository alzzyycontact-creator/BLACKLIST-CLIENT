/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket
 *  net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class OpenScreenSuppressionMixin {
    @Inject(method={"onOpenScreen"}, at={@At(value="TAIL")})
    private void blacklistRig$trackVisibleFoScreen(OpenScreenS2CPacket openScreenS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.screenOpened();
    }

    @Inject(method={"onPlayerActionResponse"}, at={@At(value="TAIL")})
    private void blacklistRig$higherLowerOpenAcknowledged(PlayerActionResponseS2CPacket playerActionResponseS2CPacket, CallbackInfo callbackInfo) {
        RigHooks.blockChangedAck(playerActionResponseS2CPacket.comp_633());
    }

    @Inject(method={"onOpenScreen"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V", shift=At.Shift.AFTER)}, cancellable=true)
    private void blacklistRig$suppressBlackjackSwapScreen(OpenScreenS2CPacket openScreenS2CPacket, CallbackInfo callbackInfo) {
        if (RigHooks.suppressOpenScreen(openScreenS2CPacket)) {
            callbackInfo.cancel();
        }
    }
}


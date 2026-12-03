/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.channel.ChannelFutureListener
 *  net.minecraft.network.ClientConnection
 *  net.minecraft.network.listener.PacketListener
 *  net.minecraft.network.packet.Packet
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.modules.player.FakeLag;
import com.blacklist.module.modules.player.FakePay;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientConnection.class})
public class FakePayConnectionMixin {
    @Inject(method={"send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blockPayment(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl, CallbackInfo callbackInfo) {
        if (Backtrack.bypassesOutgoing()) {
            return;
        }
        if (FakePay.blockPacket(packet)) {
            callbackInfo.cancel();
            return;
        }
        if (Backtrack.holdingIncoming() && Backtrack.holdOutgoing((ClientConnection)(Object)this, packet, channelFutureListener, bl)) {
            callbackInfo.cancel();
            return;
        }
        if (FakeLag.active() && FakeLag.intercept((ClientConnection)(Object)this, packet, channelFutureListener, bl)) {
            callbackInfo.cancel();
            return;
        }
        CriticalHitEligibility.reported(packet);
    }

    @Inject(method={"handlePacket"}, at={@At(value="HEAD")})
    private static void queueOffThreadPacket(Packet<?> packet, PacketListener packetListener, CallbackInfo callbackInfo) {
        Backtrack.routeOffThread(packet, packetListener);
    }
}


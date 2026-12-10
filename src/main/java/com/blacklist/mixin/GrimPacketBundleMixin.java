/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.crash.CrashException
 *  net.minecraft.network.listener.PacketListener
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.NetworkThreadUtils
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.Backtrack;
import net.minecraft.util.crash.CrashException;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class GrimPacketBundleMixin {
    @Redirect(method={"onBundle"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/Packet;apply(Lnet/minecraft/network/listener/PacketListener;)V")})
    private <T extends PacketListener> void dispatchMember(Packet<T> packet, T t) {
        Runnable runnable = () -> {
            if (!t.accepts(packet)) {
                return;
            }
            try {
                packet.apply(t);
            }
            catch (Exception exception) {
                CrashException crashException;
                if (exception instanceof CrashException && (crashException = (CrashException)exception).getCause() instanceof OutOfMemoryError) {
                    throw NetworkThreadUtils.createCrashException((Exception)exception, (Packet)packet, (PacketListener)t);
                }
                t.onPacketException(packet, exception);
            }
        };
        if (Backtrack.replaying() || !Backtrack.intercept(packet, t, runnable)) {
            packet.apply(t);
        }
    }
}


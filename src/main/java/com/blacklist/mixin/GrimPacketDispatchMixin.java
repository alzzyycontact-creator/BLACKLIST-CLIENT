/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.listener.PacketListener
 *  net.minecraft.network.packet.Packet
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.Backtrack;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/minecraft/network/PacketApplyBatcher$Entry"})
public abstract class GrimPacketDispatchMixin {
    @Shadow
    @Final
    private PacketListener comp_4821;
    @Shadow
    @Final
    private Packet<?> comp_4822;

    @Shadow
    public abstract void apply();

    @Inject(method={"apply"}, at={@At(value="HEAD")}, cancellable=true)
    private void holdIncoming(CallbackInfo callbackInfo) {
        if (Backtrack.replaying()) {
            return;
        }
        if (Backtrack.intercept(this.comp_4822, this.comp_4821, this::apply)) {
            callbackInfo.cancel();
        }
    }
}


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
    private PacketListener listener;
    @Shadow
    @Final
    private Packet<?> packet;

    @Shadow
    public abstract void apply();

    @Inject(method={"apply"}, at={@At(value="HEAD")}, cancellable=true)
    private void holdIncoming(CallbackInfo callbackInfo) {
        if (Backtrack.replaying()) {
            return;
        }
        if (Backtrack.intercept(this.packet, this.listener, this::apply)) {
            callbackInfo.cancel();
        }
    }
}


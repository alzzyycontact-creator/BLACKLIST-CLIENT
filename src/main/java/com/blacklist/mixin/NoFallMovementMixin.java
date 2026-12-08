/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.movement.NoFall;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.packet.Packet;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public class NoFallMovementMixin {
    @ModifyArg(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$Full;<init>(Lnet/minecraft/util/math/Vec3d;FFZZ)V")}, index=3, require=1)
    private boolean groundPosRot(boolean bl) {
        return NoFall.groundReport(bl);
    }

    @ModifyArg(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$PositionAndOnGround;<init>(Lnet/minecraft/util/math/Vec3d;ZZ)V")}, index=1, require=1)
    private boolean groundPos(boolean bl) {
        return NoFall.groundReport(bl);
    }

    @ModifyArg(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$LookAndOnGround;<init>(FFZZ)V")}, index=2, require=1)
    private boolean groundRot(boolean bl) {
        return NoFall.groundReport(bl);
    }

    @ModifyArg(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$OnGroundOnly;<init>(ZZ)V")}, index=0, require=1)
    private boolean groundStatusOnly(boolean bl) {
        return NoFall.groundReport(bl);
    }

    @WrapOperation(method={"tickMovement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendPacket(Lnet/minecraft/network/packet/Packet;)V")})
    private void W(ClientPlayNetworkHandler clientPlayNetworkHandler, Packet<?> packet, Operation<Void> operation) {
        if (!NoFall.holdGlideStart(packet)) {
            operation.call(new Object[]{clientPlayNetworkHandler, packet});
        }
    }

    @Inject(method={"sendMovementPackets"}, at={@At(value="TAIL")})
    private void sendHeldGlideStart(CallbackInfo callbackInfo) {
        NoFall.afterPositionSent((ClientPlayerEntity)(Object)this);
    }
}


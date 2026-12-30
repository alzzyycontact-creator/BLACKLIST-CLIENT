package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public class ContainerOpenAimMixin {
    @WrapOperation(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F")})
    private float S(ClientPlayerEntity clientPlayerEntity, Operation<Float> operation) {
        return RigHooks.openingYaw(clientPlayerEntity);
    }

    @WrapOperation(method={"sendMovementPackets"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F")})
    private float Z(ClientPlayerEntity clientPlayerEntity, Operation<Float> operation) {
        return RigHooks.openingPitch(clientPlayerEntity);
    }

    @Inject(method={"sendMovementPackets"}, at={@At(value="RETURN")})
    private void blacklistRig$openAfterMovement(CallbackInfo callbackInfo) {
        RigHooks.afterMovement((ClientPlayerEntity)(Object)this);
    }
}


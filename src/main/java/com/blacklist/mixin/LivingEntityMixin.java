/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.control.KnockbackControl;
import com.blacklist.module.modules.combat.AntiTrap;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.AutoWeb;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.GrimSpeed;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.modules.render.JumpFX;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={LivingEntity.class})
public class LivingEntityMixin {
    @ModifyArg(method={"applyMovementInput(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V")}, index=1)
    private Vec3d targetStrafeMovement(Vec3d vec3d) {
        Object livingEntityMixin = this;
        if (livingEntityMixin instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)livingEntityMixin;
            return TargetStrafe.movement(clientPlayerEntity, vec3d);
        }
        return vec3d;
    }

    @Inject(method={"tickMovement()V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;tickCramming()V")})
    private void collisionSpeed(CallbackInfo callbackInfo) {
        Object livingEntityMixin = this;
        if (livingEntityMixin instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)livingEntityMixin;
            GrimSpeed.afterMovement(clientPlayerEntity);
        }
    }

    @ModifyVariable(method={"turnHead(F)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private float combatBodyDirection(float f) {
        AutoCrystal autoCrystal;
        AntiTrap antiTrap;
        AutoAnchor autoAnchor;
        AutoWeb autoWeb;
        AutoTrap autoTrap;
        if ((Object)this != MinecraftClient.getInstance().player) {
            return f;
        }
        Scaffold scaffold = Scaffold.getInstance();
        if (scaffold != null) {
            f = scaffold.modelBodyYaw(f);
        }
        if ((autoTrap = AutoTrap.getInstance()) != null) {
            f = autoTrap.modelBodyYaw(f);
        }
        if ((autoWeb = AutoWeb.getInstance()) != null) {
            f = autoWeb.modelBodyYaw(f);
        }
        if ((autoAnchor = AutoAnchor.getInstance()) != null) {
            f = autoAnchor.modelBodyYaw(f);
        }
        if ((antiTrap = AntiTrap.getInstance()) != null) {
            f = antiTrap.modelBodyYaw(f);
        }
        return (autoCrystal = AutoCrystal.getInstance()) == null ? f : autoCrystal.modelBodyYaw(f);
    }

    @Inject(method={"jump()V"}, at={@At(value="HEAD")})
    private void observeGroundJump(CallbackInfo callbackInfo) {
        if ((Object)this != MinecraftClient.getInstance().player) {
            return;
        }
        Aura.traceMovement((ClientPlayerEntity)(Object)this, "jump-before");
        JumpFX jumpFX = JumpFX.getInstance();
        if (jumpFX != null) {
            jumpFX.groundJump();
        }
    }

    @Inject(method={"jump()V"}, at={@At(value="RETURN")})
    private void observeJumpImpulse(CallbackInfo callbackInfo) {
        if ((Object)this == MinecraftClient.getInstance().player) {
            Aura.traceMovement((ClientPlayerEntity)(Object)this, "jump-after");
        }
    }

    @Redirect(method={"jump()V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getYaw()F")})
    private float scaffoldJumpDirection(LivingEntity livingEntity) {
        if (livingEntity != MinecraftClient.getInstance().player) {
            return livingEntity.getYaw();
        }
        float f = Scaffold.walkHeading();
        if (!Float.isNaN(f)) {
            return f;
        }
        if (CameraState.owner() == CameraState.Owner.SCAFFOLD) {
            return CameraState.movementYaw();
        }
        return livingEntity.getYaw();
    }

    @ModifyArgs(method={"takeKnockback(DDD)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;setVelocity(DDD)V")})
    private void c(Args args, double d, double d2, double d3) {
        if ((Object)this != MinecraftClient.getInstance().player) {
            return;
        }
        Vec3d vec3d = ((LivingEntity)(Object)this).getVelocity();
        Vec3d vec3d2 = new Vec3d(((Double)args.get(0)).doubleValue(), ((Double)args.get(1)).doubleValue(), ((Double)args.get(2)).doubleValue());
        Vec3d vec3d3 = vec3d.add(KnockbackControl.apply(vec3d2.subtract(vec3d), false));
        args.set(0, (Object)vec3d3.x);
        args.set(1, (Object)vec3d3.y);
        args.set(2, (Object)vec3d3.z);
    }
}


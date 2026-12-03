/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.model.EndCrystalEntityModel
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package com.blacklist.mixin.cosmetic;

import com.blacklist.cosmetic.CrystalChams;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={EndCrystalEntityModel.class})
public class CrystalModelMixin {
    @ModifyArg(method={"method_62083(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/util/math/RotationAxis;rotationDegrees(F)Lorg/joml/Quaternionf;")})
    private float blacklistOuterSpin(float f) {
        CrystalChams crystalChams = CrystalChams.getInstance();
        return f * (crystalChams == null ? 1.0f : crystalChams.spin());
    }

    @ModifyArg(method={"method_62083(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"}, at={@At(value="INVOKE", target="Lorg/joml/Quaternionf;rotateY(F)Lorg/joml/Quaternionf;")})
    private float blacklistInnerSpin(float f) {
        CrystalChams crystalChams = CrystalChams.getInstance();
        return f * (crystalChams == null ? 1.0f : crystalChams.spin());
    }
}


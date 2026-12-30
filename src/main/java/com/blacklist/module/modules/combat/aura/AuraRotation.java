package com.blacklist.module.modules.combat.aura;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class AuraRotation {
    public float yaw;
    public float pitch;

    public AuraRotation(float f, float f2) {
        this.yaw = f;
        this.pitch = f2;
    }

    public AuraRotation copy() {
        return new AuraRotation(this.yaw, this.pitch);
    }

    public float distance(AuraRotation auraRotation) {
        return Math.abs(MathHelper.wrapDegrees((float)(this.yaw - auraRotation.yaw))) + Math.abs(MathHelper.wrapDegrees((float)(this.pitch - auraRotation.pitch)));
    }

    public Vec3d vector() {
        return RotationMath.direction(this.yaw, this.pitch);
    }

    public String toString() {
        return "Rotation(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
    }
}


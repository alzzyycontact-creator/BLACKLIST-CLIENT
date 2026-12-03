/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ModelSpin
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.ModelSpin;
import net.minecraft.util.math.MathHelper;

public final class se
implements ModelSpin {
    private float Z;
    private float J;

    public void start(float f2) {
        this.Z = this.J = f2;
    }

    public void tick(float f2, boolean bl) {
        this.J = this.Z;
        this.Z = MathHelper.wrapDegrees(this.Z + f2 / 20.0f * (float)(bl ? 1 : -1));
    }

    public float bodyYaw(float f2) {
        return MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(f2, this.J, this.Z));
    }
}


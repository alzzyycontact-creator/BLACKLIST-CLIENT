/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SwingPose
 *  com.blacklist.loader.SwingPose$Parameters
 *  com.blacklist.render.EffectPhase
 *  com.blacklist.render.Poses
 *  com.blacklist.render.VisualClock
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.SwingPose;
import com.blacklist.loader.features.render.rf;
import com.blacklist.render.EffectPhase;
import com.blacklist.render.Poses;
import com.blacklist.render.VisualClock;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class g_
implements SwingPose {
    private final rf.z Y = new rf.z();
    private final EffectPhase t = new EffectPhase();
    private Object m;
    private Object V;

    public void context(Object object, Object object2) {
        if (this.m != object || this.V != object2) {
            this.Y.reset();
            this.t.reset();
            this.m = object;
            this.V = object2;
        }
    }

    public void swing(MatrixStack matrixStack, String string, boolean bl, float f2, SwingPose.Parameters parameters) {
        rf.g(matrixStack, string, bl, f2, parameters, this.Y);
    }

    public void spin(MatrixStack matrixStack, String string, double d2) {
        float f2 = (float)Math.toDegrees(this.t.advance(VisualClock.time(), d2 / 4.0) % (Math.PI * 2));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)(switch (string) {
            case "Y" -> RotationAxis.POSITIVE_Y.rotationDegrees(f2);
            case "Z" -> RotationAxis.POSITIVE_Z.rotationDegrees(f2);
            default -> RotationAxis.POSITIVE_X.rotationDegrees(f2);
        }));
    }

    public void resetCycle() {
        this.Y.reset();
    }

    public void reset() {
        this.Y.reset();
        this.V = null;
        this.m = null;
        this.t.reset();
    }
}


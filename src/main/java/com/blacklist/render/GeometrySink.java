/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.render;

import com.blacklist.render.ParticleEmitter;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public interface GeometrySink {
    public void blend(ParticleEmitter.Blend var1);

    default public void solid(boolean bl) {
    }

    default public Vector3f viewer(Matrix4f matrix4f, Vector3f vector3f) {
        return vector3f.set(0.0f, -2.5f, -3.0f);
    }

    public void modelVertex(Matrix4f var1, float var2, float var3, float var4, int var5);

    public void vertex(double var1, double var3, double var5, int var7);

    public void ribbon(Vec3d var1, Vec3d var2, double var3, int var5, int var6);
}


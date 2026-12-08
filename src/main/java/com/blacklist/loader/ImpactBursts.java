/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEngine;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public interface ImpactBursts
extends AutoCloseable {
    public void emit(ParticleEngine var1, Vec3d var2, double var3, double var5, Box var7, Vec3d var8, Vec3d var9, ParticleContact.Trace var10, Recipe var11);

    public void emitImpact(ParticleEngine var1, Vec3d var2, double var3, double var5, Vec3d var7, Recipe var8);

    @Override
    default public void close() {
    }

    public record Recipe(String preset, String particleType, double amount, double size, double life, int maximum, double distance, int from, int to, boolean bloom, boolean particles, boolean rings, double ringSize, double ringSpeed, double thickness, boolean hitTrails, double ringFade, int bloomCount, double bloomSize, double bloomLife, double bloomSpread, double bloomGravity, double bloomFade, boolean animatedColor) {
    }
}


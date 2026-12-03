/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.JumpEffects
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.JumpEffects;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public final class wa {
    public static final List<String> p = JumpEffects.CLARITY_MODES;

    public static int r(String string) {
        return JumpEffects.circleStyle((String)string);
    }

    public static boolean x(String string) {
        return JumpEffects.isParticle((String)string);
    }

    public static boolean N(String string) {
        return JumpEffects.reference((String)string);
    }

    public static ParticleEffect E(String string) {
        return switch (string) {
            case "Cloud" -> ParticleTypes.field_11204;
            case "End Rod" -> ParticleTypes.field_11207;
            case "Crit" -> ParticleTypes.field_11205;
            case "Flame" -> ParticleTypes.field_11240;
            case "Soul Flame" -> ParticleTypes.field_22246;
            case "Happy Villager" -> ParticleTypes.field_11211;
            default -> null;
        };
    }

    public static List<Vec3d> F(Vec3d vec3d, double d2, int n2) {
        int n3 = Math.clamp((long)n2, 4, 64);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(n3);
        for (int i2 = 0; i2 < n3; ++i2) {
            double d3 = Math.PI * 2 * (double)i2 / (double)n3;
            arrayList.add(vec3d.add(Math.cos(d3) * d2, 0.05, Math.sin(d3) * d2));
        }
        return List.copyOf(arrayList);
    }

    private wa() {
    }

    public static final class v {
        private final ArrayList<e> U = new ArrayList();

        public void C(e e2) {
            if (this.U.size() == 6) {
                this.U.removeFirst();
            }
            this.U.add(e2);
        }

        public void Z(double d2, double d3) {
            this.U.removeIf(e2 -> d2 - e2.k() >= d3);
        }

        public List<e> g() {
            return Collections.unmodifiableList(this.U);
        }

        public void clear() {
            this.U.clear();
        }
    }

    public static final class e {
        private final Vec3d X;
        private final double N;
        private final float B;

        public e(Vec3d vec3d, double d2, float f2) {
            this.X = vec3d;
            this.N = d2;
            this.B = f2;
        }




        public Vec3d Y() {
            return this.X;
        }

        public double k() {
            return this.N;
        }

        public float W() {
            return this.B;
        }
    }
}


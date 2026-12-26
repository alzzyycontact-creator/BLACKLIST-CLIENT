/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.Render3D
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gb;
import com.blacklist.loader.features.render.h;
import com.blacklist.loader.features.render.l;
import com.blacklist.loader.features.render.r8;
import com.blacklist.loader.features.render.rx;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.wi;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import net.minecraft.util.math.Vec3d;

public final class wj {
    public static void J(Render3D render3D, w3 w32, w3.n[] nArray, double d2, int n2, int n3, boolean bl, h.f f2, gb.l l5, r8.e e2) {
        wj.O(render3D, w32, nArray, d2, n2, n3, bl, 1.0, f2, l5, e2);
    }

    public static void O(Render3D render3D, w3 w32, w3.n[] nArray, double d2, int n2, int n3, boolean bl, double d3, h.f f2, gb.l l5, r8.e e2) {
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        double d4 = (bl ? 0.55 : 1.0) * Math.clamp(d3, 0.0, 1.0);
        switch (w32.Z) {
            case SOUL_BURST: {
                NewFinishers.burst(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case SOUL_ARC: {
                NewFinishers.soul(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case b: {
                wj.v(render3D, w32, nArray, d2, n2, n3, d4);
                break;
            }
            case T: {
                FinisherFx.singularity(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case BARRAGE: {
                FinisherFx.barrage(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case NOVA_BEAM: {
                FinisherFx.novaBeam(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case ONE_PUNCH: {
                FinisherFx.onePunch(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case BLADE_RAIN: {
                FinisherFx.bladeRain(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case ABSOLUTE_ZERO: {
                FinisherFx.absoluteZero(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case TIME_STOP: {
                FinisherFx.timeStop(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case THUNDER: {
                FinisherFx.thunder(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case BLOOD_MOON: {
                FinisherFx.bloodMoon(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case SPIRIT_DRAGON: {
                FinisherFx.spiritDragon(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case THOUSAND_CUTS: {
                FinisherFx.thousandCuts(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case SKYFALL: {
                FinisherFx.skyfall(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case X: {
                wj.W(render3D, w32, d2, n2, n3, d4);
                break;
            }
            case l: {
                wj.l(render3D, w32, d2, n2, n3, d4, f2);
                break;
            }
            case n: {
                wj.i(render3D, w32, l5, d2, n2, n3, d4);
                break;
            }
            case I: {
                wj.o(render3D, w32, e2, d2, n2, n3, d4);
                break;
            }
            case Q: {
                wi.K(render3D, w32, d2, n2, n3, d4, bl);
                break;
            }
            case z: {
                l.m(render3D, w32, d2, n2, n3, d4, bl);
                break;
            }
            case Y: {
                rx.O(render3D, w32, d2, n2, n3, d4, bl, f2);
            }
        }
    }

    private static void o(Render3D render3D, w3 w32, r8.e e2, double d2, int n2, int n3, double d3) {
        int n4;
        if (e2 == null) {
            return;
        }
        double d4 = w3.c(d2, 0.0, 0.78) * d3;
        wj.D(render3D, e2.j().add(0.0, 0.025, 0.0), 0.52, 0.025, n2, d4 * 0.7);
        double d5 = d2 - 1.62;
        Vec3d vec3d = w32.P.add(-Math.sin(w32.u) * 0.84, 0.42, Math.cos(w32.u) * 0.84);
        double d6 = w3.c(d5, 0.0, 0.55) * d3;
        wj.D(render3D, vec3d, 0.18 + Math.max(0.0, d5) * 2.4, 0.04, n2, d6);
        wj.D(render3D, vec3d.add(0.0, 0.015, 0.0), 0.15 + Math.max(0.0, d5) * 1.8, 0.016, n3, d6 * 0.7);
        wj.D(render3D, w32, d5, vec3d, n2, n3, 28, 1.1, d3 * 0.7);
        double d7 = w3.c(d2, 2.16, 6.94) * d3;
        double d8 = 0.5 + 0.5 * Math.cos((d2 - 2.16) * Math.PI * 4.0 / 1.12);
        wj.D(render3D, vec3d.add(0.0, 0.025, 0.0), 0.38 + d8 * 0.06, 0.012, n2, d7 * 0.22);
        Vec3d[] Vec3dArray = new Vec3d[]{e2.n(), e2.E()};
        int n5 = Vec3dArray.length;
        for (n4 = 0; n4 < n5; ++n4) {
            Vec3d vec3d2 = Vec3dArray[n4];
            render3D.sprite(vec3d2.x, vec3d2.y, vec3d2.z, 0.035, 0.0, ColorUtil.fade((int)n3, (double)(d7 * 0.65)));
        }
        double d9 = w3.c(d2, 6.640000000000001, 7.5) * d3;
        for (n4 = 0; n4 < 12; ++n4) {
            double d10 = w32.o(n4 + 970) * Math.PI * 2.0;
            double d11 = w32.o(n4 + 990) * 3.6;
            Vec3d vec3d3 = e2.j().add(Math.cos(d10) * 0.45, d11 + (d2 - 6.640000000000001) * 0.3, Math.sin(d10) * 0.45);
            render3D.sprite(vec3d3.x, vec3d3.y, vec3d3.z, 0.022, d10, ColorUtil.fade((int)n2, (double)(d9 * 0.5)));
        }
    }

    private static void i(Render3D render3D, w3 w32, gb.l l5, double d2, int n2, int n3, double d3) {
        double d4;
        if (l5 == null) {
            return;
        }
        double d5 = w3.c(d2, 0.0, 1.8) * d3;
        wj.D(render3D, l5.M().add(0.0, 0.035, 0.0), 0.72, 0.024, n2, d5 * 0.65);
        wj.D(render3D, l5.M().add(0.0, 0.04, 0.0), 0.92, 0.01, n3, d5 * 0.35);
        double d6 = w3.c(d2, 0.0, 0.85) * d3;
        for (int i2 = 0; i2 < 24; ++i2) {
            double d7 = (double)i2 / 24.0;
            d4 = d7 * Math.PI * 5.0 + d2 * 5.0;
            Vec3d vec3d = l5.M().add(Math.cos(d4) * 0.52, d7 * 3.6, Math.sin(d4) * 0.52);
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, 0.025, d4, ColorUtil.fade((int)n3, (double)(d6 * Math.sin(d7 * Math.PI))));
        }
        double d8 = w3.c(d2, 1.28, 1.86) * d3;
        for (int i3 = 1; i3 < l5.Q().length; ++i3) {
            d4 = (double)i3 / (double)l5.Q().length;
            wj.F(render3D, l5.Q()[i3 - 1], l5.Q()[i3], 0.085 * d4, n2, n3, d8 * d4);
        }
        Vec3d vec3d2 = l5.e();
        render3D.sprite(vec3d2.x, vec3d2.y, vec3d2.z, 0.09, 0.0, ColorUtil.fade((int)n3, (double)(d8 * 0.8)));
        d4 = d2 - 1.56;
        double d9 = w3.c(d4, 0.0, 0.65) * d3;
        Vec3d vec3d3 = w32.P.add(0.0, 1.65, 0.0);
        render3D.sprite(vec3d3.x, vec3d3.y, vec3d3.z, 0.18 + d9 * 0.22, d2, ColorUtil.fade((int)n3, (double)d9));
        wj.D(render3D, w32.P.add(0.0, 0.04, 0.0), 0.15 + Math.max(0.0, d4) * 3.1, 0.06, n2, d9);
        wj.D(render3D, w32.P.add(0.0, 0.045, 0.0), 0.12 + Math.max(0.0, d4) * 2.35, 0.018, n3, d9 * 0.7);
        wj.D(render3D, w32, d4, vec3d3, n2, n3, 40, 1.7, d3);
        double d10 = w3.c(d2, 3.25, 4.6) * d3;
        for (int i4 = 0; i4 < 16; ++i4) {
            double d11 = w32.o(i4 + 930);
            double d12 = w32.o(i4 + 950) * Math.PI * 2.0;
            Vec3d vec3d4 = l5.M().add(Math.cos(d12) * (0.35 + d11 * 0.4), d11 * 3.6 + Math.max(0.0, d2 - 3.25) * 0.45, Math.sin(d12) * (0.35 + d11 * 0.4));
            render3D.sprite(vec3d4.x, vec3d4.y, vec3d4.z, 0.025, d12, ColorUtil.fade((int)n2, (double)(d10 * 0.65)));
        }
    }

    private static void l(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3, h.f f2) {
        double d4;
        Vec3d vec3d;
        double d5;
        double d6 = h.C(d2);
        double d7 = w3.N((4.6 - d2) / 0.75);
        double d8 = w3.c(d2, 0.0, 1.55) * d3;
        double d9 = 1.7 * w3.N(d2 / 0.85);
        wj.D(render3D, w32.P.add(0.0, 0.04, 0.0), 0.65 + 0.2 * Math.sin(d2 * 3.0), 0.025, n2, d8);
        for (int i2 = 0; i2 < 2; ++i2) {
            Vec3d vec3d2 = null;
            for (int i3 = 0; i3 <= 30; ++i3) {
                d5 = (double)i3 / 30.0;
                double d10 = d5 * Math.PI * 3.0 + d2 * 4.0 + (double)i2 * Math.PI;
                vec3d = w32.P.add(Math.cos(d10) * 0.52, d9 + d5 * 1.8, Math.sin(d10) * 0.52);
                if (vec3d2 != null) {
                    wj.F(render3D, vec3d2, vec3d, 0.025, n2, n3, d8 * Math.sin(d5 * Math.PI));
                }
                vec3d2 = vec3d;
            }
        }
        Vec3d vec3d3 = h.E(w32, d2);
        double d11 = w3.c(d2, 1.75, 2.5);
        d5 = d6 * d7 * d3 * (0.6 + 0.12 * Math.sin(d2 * 4.0) + d11 * 0.35);
        for (gz.r line : we.i) {
            Vec3d a = vec3d3.add(f2.I().multiply(line.U().x * 1.02)).add(f2.e().multiply(-line.U().z * 1.02)).add(f2.J().multiply(0.08));
            Vec3d b = vec3d3.add(f2.I().multiply(line.e().x * 1.02)).add(f2.e().multiply(-line.e().z * 1.02)).add(f2.J().multiply(0.08));
            wj.F(render3D, a, b, 0.032, n2, n3, d5);
        }
        double d13 = (d6 * 0.6 + d11 * 0.4) * d7 * d3;
        if (d13 > 0.001) {
            render3D.softRing(vec3d3.x, vec3d3.y, vec3d3.z, 1.1729999999999998 + d11 * 0.18, 0.018, ColorUtil.fade((int)n2, (double)(d13 * 0.55)), f2.J().x, f2.J().y, f2.J().z);
        }
        if ((d4 = d2 - 3.8) >= 0.0) {
            double d14 = w3.c(d4, 0.0, 0.8) * d3;
            for (int i6 = 0; i6 < 24; ++i6) {
                double d15 = w32.o(i6 + 700) * Math.PI * 2.0;
                double d16 = 1.02 + d4 * (0.4 + w32.o(i6 + 730));
                Vec3d vec3d7 = vec3d3.add(f2.I().multiply(Math.cos(d15) * d16)).add(f2.e().multiply(Math.sin(d15) * d16));
                render3D.sprite(vec3d7.x, vec3d7.y, vec3d7.z, 0.025, d15, ColorUtil.fade((int)n3, (double)d14));
            }
        }
    }

    private static void v(Render3D render3D, w3 w32, w3.n[] nArray, double d2, int n2, int n3, double d3) {
        double d4;
        int n4;
        int n5;
        double d5 = 1.7 * w3.N(d2 / 0.85);
        double d6 = w3.c(d2, 0.0, 1.4) * d3;
        wj.D(render3D, w32.P.add(0.0, 0.035, 0.0), 0.65 + 0.35 * w3.N(d2 / 0.8), 0.035, n2, d6);
        wj.D(render3D, w32.P.add(0.0, 0.04, 0.0), 1.08, 0.012, n3, d6 * 0.6);
        for (n5 = 0; n5 < 2; ++n5) {
            Vec3d vec3d = null;
            for (n4 = 0; n4 <= 40; ++n4) {
                d4 = (double)n4 / 40.0;
                double d7 = d4 * Math.PI * 3.0 + d2 * 4.0 + (double)n5 * Math.PI;
                Vec3d vec3d2 = w32.P.add(Math.cos(d7) * 0.64, d5 + d4 * 1.95, Math.sin(d7) * 0.64);
                if (vec3d != null) {
                    wj.F(render3D, vec3d, vec3d2, 0.022, n2, n3, d6 * Math.sin(d4 * Math.PI));
                }
                vec3d = vec3d2;
            }
        }
        for (n5 = 0; n5 < 3; ++n5) {
            double d8 = d2 - (0.82 + (double)n5 * 0.14);
            d4 = w3.c(d8, 0.0, 0.55) * d3;
            if (d4 <= 0.0) continue;
            Vec3d vec3d3 = w32.P.add(0.0, 2.25 + (double)n5 * 0.55, 0.0);
            Vec3d vec3d4 = null;
            for (int i2 = 0; i2 <= 28; ++i2) {
                double d9 = (double)i2 / 28.0;
                double d10 = -2.7 + d9 * 4.6 + Math.min(d8 / 0.12, 1.0) * 0.5;
                Vec3d vec3d5 = vec3d3.add(Math.cos(d10) * 1.1, Math.sin(d10) * 0.3 * (double)(n5 == 1 ? -1 : 1), Math.sin(d10) * 1.1);
                if (vec3d4 != null) {
                    wj.F(render3D, vec3d4, vec3d5, 0.085 * Math.sin(d9 * Math.PI), n2, n3, d4);
                }
                vec3d4 = vec3d5;
            }
            wj.D(render3D, vec3d3, 0.45 + d8 * 2.0, 0.028, n3, d4 * 0.55);
        }
        wj.D(render3D, w32, d2 - 1.25, w32.P.add(0.0, 2.65, 0.0), n2, n3, 48, 1.7, d3);
        double d11 = d2 - 1.25;
        wj.D(render3D, w32.P.add(0.0, 0.035, 0.0), 0.2 + Math.max(0.0, d11) * 2.6, 0.07, n3, w3.c(d11, 0.0, 0.75) * d3);
        for (n4 = 0; n4 < nArray.length; ++n4) {
            if (!nArray[n4].O()) continue;
            w3.n n6 = nArray[n4];
            render3D.sprite(n6.W().x, n6.W().y + 0.01, n6.W().z, 0.11, 0.0, ColorUtil.fade((int)n2, (double)(n6.f() * 0.6 * d3)));
        }
    }

    private static void J(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3) {
        Vec3d vec3d;
        double d4;
        double d5;
        double d6;
        int n4;
        double d7 = w3.c(d2, 0.0, 2.05) * d3;
        Vec3d vec3d2 = w32.P.add(0.0, 1.15, 0.0);
        double d8 = w3.N((d2 - 1.45) / 0.45);
        for (int i2 = 0; i2 < 3; ++i2) {
            Vec3d vec3d3 = null;
            for (n4 = 0; n4 <= 56; ++n4) {
                d6 = (double)n4 / 56.0;
                d5 = d6 * Math.PI * 5.0 - d2 * 5.0 + (double)i2 * Math.PI * 2.0 / 3.0;
                d4 = (1.45 * (1.0 - d6) + 0.08) * (1.0 - d8);
                vec3d = vec3d2.add(Math.cos(d5) * d4, (d6 - 0.5) * 1.4 * (1.0 - d8), Math.sin(d5) * d4);
                if (vec3d3 != null) {
                    wj.F(render3D, vec3d3, vec3d, 0.032, n2, n3, d7 * Math.sin(d6 * Math.PI));
                }
                vec3d3 = vec3d;
            }
        }
        wj.D(render3D, w32.P.add(0.0, 0.04, 0.0), 1.3 * (1.0 - d8), 0.05, n2, d7);
        double d9 = w3.c(d2, 1.83, 2.3) * d3;
        render3D.sprite(vec3d2.x, vec3d2.y, vec3d2.z, 0.2 + d9 * 0.5, d2, ColorUtil.fade((int)n3, (double)d9));
        wj.D(render3D, vec3d2, Math.max(0.0, d2 - 1.85) * 4.0, 0.065, n3, d9);
        wj.D(render3D, w32, d2 - 1.9, vec3d2, n2, n3, 56, 2.4, d3);
        for (n4 = 0; n4 < 48; ++n4) {
            d6 = (d2 * 0.75 + w32.o(n4)) % 1.0;
            d5 = w32.o(n4 + 70) * Math.PI * 2.0 + d2 * 3.0;
            d4 = (1.0 - d6) * 2.2;
            vec3d = vec3d2.add(Math.cos(d5) * d4, (w32.o(n4 + 140) - 0.5) * d4, Math.sin(d5) * d4);
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, 0.025 + 0.035 * d6, d5, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)d6), (double)(d7 * Math.sin(d6 * Math.PI))));
        }
    }

    private static void W(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3) {
        Vec3d vec3d;
        double d4;
        double d5;
        double d6;
        int n4;
        double d7 = w3.c(d2, 0.0, 2.9) * d3;
        wj.D(render3D, w32.P.add(0.0, 0.04, 0.0), 0.65 + Math.sin(d2 * 3.0) * 0.06, 0.045, n2, d7);
        for (n4 = 0; n4 < 3; ++n4) {
            Vec3d vec3d2 = null;
            for (int i2 = 0; i2 <= 36; ++i2) {
                d6 = (double)i2 / 36.0;
                d5 = d6 * 5.0 + d2 * 2.0 + (double)n4 * Math.PI * 2.0 / 3.0;
                d4 = 0.45 * (1.0 - d6) + 0.05;
                vec3d = w32.P.add(Math.cos(d5) * d4, 0.2 + d6 * 3.4, Math.sin(d5) * d4);
                if (vec3d2 != null) {
                    wj.F(render3D, vec3d2, vec3d, 0.04 * (1.0 - d6), n2, n3, d7 * Math.sin(d6 * Math.PI));
                }
                vec3d2 = vec3d;
            }
        }
        for (n4 = 0; n4 < 88; ++n4) {
            double d8 = w32.o(n4) * 1.5 + 0.3;
            d6 = d2 - d8;
            if (d6 < 0.0 || d6 > 2.0) continue;
            d5 = w32.o(n4 + 100) * Math.PI * 2.0 + d6 * 1.4;
            d4 = (0.12 + w32.o(n4 + 200) * 0.5) * (1.0 - d6 / 2.0);
            vec3d = w32.P.add(Math.cos(d5) * d4, w32.o(n4 + 300) * 1.8 + d6 * 1.65, Math.sin(d5) * d4);
            Vec3d vec3d3 = vec3d.add(-Math.cos(d5) * 0.02, -0.1 - d6 * 0.03, -Math.sin(d5) * 0.02);
            double d9 = w3.c(d6, 0.0, 2.0) * d3;
            wj.F(render3D, vec3d3, vec3d, 0.025, n2, n3, d9);
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, 0.035, d5, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)(d6 / 2.0)), (double)d9));
        }
        wj.D(render3D, w32.P.add(0.0, 0.05, 0.0), Math.max(0.0, d2 - 1.55) * 1.9, 0.045, n3, w3.c(d2, 1.55, 2.5) * d3);
    }

    static void D(Render3D render3D, w3 w32, double d2, Vec3d vec3d, int n2, int n3, int n4, double d3, double d4) {
        if (d2 < 0.0 || d2 > 1.2) {
            return;
        }
        for (int i2 = 0; i2 < n4; ++i2) {
            double d5 = w32.o(i2 + 400) * Math.PI * 2.0;
            Vec3d vec3d2 = new Vec3d(Math.cos(d5) * d3, (w32.o(i2 + 500) - 0.3) * d3, Math.sin(d5) * d3);
            Vec3d vec3d3 = vec3d.add(vec3d2.multiply(d2)).add(0.0, -d2 * d2 * 0.9, 0.0);
            Vec3d vec3d4 = vec3d3.subtract(vec3d2.multiply(0.06));
            double d6 = w3.c(d2, 0.0, 1.2) * d4;
            wj.F(render3D, vec3d4, vec3d3, 0.022, n2, n3, d6);
            render3D.sprite(vec3d3.x, vec3d3.y, vec3d3.z, 0.027, d5, ColorUtil.fade((int)n3, (double)d6));
        }
    }

    static void D(Render3D render3D, Vec3d vec3d, double d2, double d3, int n2, double d4) {
        if (d4 > 0.001 && d2 > 0.001) {
            render3D.softRing(vec3d, d2, d3, ColorUtil.fade((int)n2, (double)d4));
        }
    }

    static void F(Render3D render3D, Vec3d vec3d, Vec3d vec3d2, double d2, int n2, int n3, double d3) {
        if (d3 <= 0.001 || d2 <= 0.001) {
            return;
        }
        render3D.ribbon(vec3d, vec3d2, d2, ColorUtil.fade((int)n2, (double)(d3 * 0.5)), ColorUtil.fade((int)n3, (double)(d3 * 0.5)));
        render3D.ribbon(vec3d, vec3d2, d2 * 0.3, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)-1, (double)0.75), (double)d3), ColorUtil.fade((int)-1, (double)d3));
    }

    private wj() {
    }
}


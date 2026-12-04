/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.cosmetic.CosmeticGeometry
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.SahurRenderer
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.cosmetic.CosmeticGeometry;
import com.blacklist.loader.features.render.rb;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import com.blacklist.render.SahurRenderer;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

final class r1 {
    static void g(Render3D render3D, rb.u u2, boolean bl) {
        if (u2.B().equals("Tung Tung Tung Sahur")) {
            if (!bl) {
                SahurRenderer.render((Render3D)render3D, (Vec3d)u2.W(), (Quaternionfc)u2.j(), (float)((float)u2.c()));
            }
            return;
        }
        int n2 = bl ? ColorUtil.fade((int)u2.L(), (double)(u2.X() * 0.6)) : u2.s();
        int n3 = ColorUtil.fade((int)u2.L(), (double)(bl ? u2.X() : 1.0));
        CosmeticGeometry cosmeticGeometry = new CosmeticGeometry(render3D, u2.W(), u2.j(), u2.c(), bl).surface(u2.h() ? "Matte" : u2.T(), u2.K());
        switch (u2.B()) {
            case "Jellyfish": {
                r1.Q(cosmeticGeometry, u2, n2, n3, bl);
                break;
            }
            case "Rune Orb": {
                r1.s(cosmeticGeometry, u2, n2, n3, bl);
                break;
            }
            case "Ghost": {
                r1.o(cosmeticGeometry, u2, n2, n3, bl);
                break;
            }
            case "Bee": {
                r1.f(cosmeticGeometry, u2, n2, bl);
                break;
            }
            default: {
                r1.r(render3D, cosmeticGeometry, u2, n2, n3, bl);
            }
        }
    }

    private static void b(CosmeticGeometry cosmeticGeometry, double d2, double d3, double d4, double d5, int n2, boolean bl) {
        for (int i2 = -1; i2 <= 1; i2 += 2) {
            cosmeticGeometry.ellipsoid((double)i2 * d2, d3, d4, d5, bl ? 0.003 : d5 * 0.8, d5 * 0.5, -658456);
            cosmeticGeometry.ellipsoid((double)i2 * d2, d3 - 0.001, d4 + d5 * 0.43, d5 * 0.42, bl ? 0.002 : d5 * 0.55, d5 * 0.18, -15263967);
            if (bl) continue;
            cosmeticGeometry.ellipsoid((double)i2 * d2 - d5 * 0.12, d3 + d5 * 0.2, d4 + d5 * 0.62, d5 * 0.12, d5 * 0.12, d5 * 0.08, n2);
        }
    }

    private static void Q(CosmeticGeometry cosmeticGeometry, rb.u u2, int n2, int n3, boolean bl) {
        double d2;
        int n4;
        double d3 = Math.pow(Math.max(0.0, Math.sin(u2.d() * 2.4)), 3.0);
        double d4 = 0.2 + d3 * 0.03;
        double d5 = 0.15 - d3 * 0.03;
        cosmeticGeometry.ellipsoid(0.0, -0.02, 0.0, d4 * 0.45, d5 * 0.5, d4 * 0.45, n3);
        if (!bl) {
            if (u2.T().equals("Crystal") && !u2.h()) {
                cosmeticGeometry.gem(d4, d5, d5 * 0.5, u2.d() * 0.3, ColorUtil.fade((int)n2, (double)0.65));
            } else {
                cosmeticGeometry.ellipsoid(0.0, 0.0, 0.0, d4, d5, d4, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)-1, (double)0.35), (double)0.47));
            }
            cosmeticGeometry.ring(d4 * 0.9, 0.018, new Quaternionf(), ColorUtil.mix((int)n2, (int)-1, (double)0.5));
            r1.b(cosmeticGeometry, 0.07, 0.01, d4 * 0.92, 0.02, n3, Math.sin(u2.d() * 0.8) > 0.995);
        }
        for (n4 = 0; n4 < 8; ++n4) {
            d2 = u2.d() * 0.3 + (double)n4 * Math.PI / 4.0;
            Vec3d vec3d = null;
            for (int i2 = 0; i2 < 9; ++i2) {
                double d6 = (double)i2 / 8.0;
                double d7 = d4 * 0.75 * (1.0 - d6 * 0.35);
                Vec3d vec3d2 = new Vec3d(Math.cos(d2) * d7 + Math.sin(u2.d() * 2.2 - d6 * 4.0 + (double)n4) * 0.06 * d6, -d5 * 0.5 - d6 * (0.38 + 0.08 * Math.sin(n4)), Math.sin(d2) * d7 + Math.cos(u2.d() * 1.9 - d6 * 3.5 + (double)n4) * 0.05 * d6);
                if (vec3d != null) {
                    cosmeticGeometry.tube(vec3d, vec3d2, 0.012 * (1.0 - (d6 - 0.125) * 0.7), 0.012 * (1.0 - d6 * 0.7), ColorUtil.fade((int)n3, (double)(0.9 * (1.0 - d6 * 0.6))));
                }
                vec3d = vec3d2;
            }
        }
        if (u2.h() && !bl) {
            for (n4 = 0; n4 < 4; ++n4) {
                d2 = u2.d() * 0.3 + (double)n4 * Math.PI / 2.0;
                cosmeticGeometry.ellipsoid(Math.cos(d2) * d4 * 0.32, d5 * 0.05, Math.sin(d2) * d4 * 0.32, d4 * 0.16, d5 * 0.18, d4 * 0.09, ColorUtil.mix((int)n2, (int)-1, (double)0.5));
            }
        }
    }

    private static void s(CosmeticGeometry cosmeticGeometry, rb.u u2, int n2, int n3, boolean bl) {
        double d2 = Math.pow(Math.max(0.0, Math.sin(u2.d() * 2.6)), 6.0);
        double d3 = 1.0 + d2 * 0.12;
        cosmeticGeometry.gem(0.13 * d3, 0.042 * d3, 0.042 * d3, u2.d() * 0.9, ColorUtil.mix((int)n3, (int)-1, (double)(0.3 + 0.3 * d2)));
        if (!bl) {
            if (u2.T().equals("Crystal") && !u2.h()) {
                cosmeticGeometry.gem(0.125, 0.13, 0.13, u2.d() * 0.9, ColorUtil.fade((int)n2, (double)0.65));
            } else if (u2.T().equals("Obsidian") && !u2.h()) {
                cosmeticGeometry.box(0.0, 0.0, 0.0, 0.11, 0.11, 0.11, ColorUtil.fade((int)n2, (double)0.9));
            } else {
                cosmeticGeometry.ellipsoid(0.0, 0.0, 0.0, 0.125, 0.125, 0.125, ColorUtil.fade((int)n2, (double)0.5));
            }
            r1.b(cosmeticGeometry, 0.042, 0.03, 0.112, 0.017, n3, Math.sin(u2.d() * 0.8) > 0.995);
        }
        for (int i2 = 0; i2 < 2; ++i2) {
            Quaternionf quaternionf = new Quaternionf().rotationY((float)(u2.d() * (0.5 + (double)i2 * 0.3) + (double)i2 * 1.7)).rotateX((float)(0.5 + (double)i2 * 1.1 + Math.sin(u2.d() * 0.4 + (double)i2) * 0.25));
            cosmeticGeometry.ring(0.165 + (double)i2 * 0.03, 0.006, quaternionf, n3);
        }
    }

    private static void o(CosmeticGeometry cosmeticGeometry, rb.u u2, int n2, int n3, boolean bl) {
        double d2;
        int n4;
        int n5;
        double d3 = 0.135;
        double d4 = Math.min(0.12, u2.v() * 0.03);
        int n6 = bl ? ColorUtil.fade((int)n3, (double)0.32) : ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)-1, (double)0.35), (double)0.88);
        for (n5 = 0; n5 < 18; ++n5) {
            for (n4 = 0; n4 < 32; ++n4) {
                d2 = (double)n4 / 32.0;
                double d5 = (double)n5 / 18.0;
                cosmeticGeometry.quad(r1.z(d2, d5, u2.d(), d3, d4), r1.z(d2, (double)(n5 + 1) / 18.0, u2.d(), d3, d4), r1.z((double)(n4 + 1) / 32.0, (double)(n5 + 1) / 18.0, u2.d(), d3, d4), r1.z((double)(n4 + 1) / 32.0, d5, u2.d(), d3, d4), n6);
            }
        }
        if (!bl) {
            n5 = Math.sin(u2.d() * 0.8) > 0.995 ? 1 : 0;
            r1.b(cosmeticGeometry, 0.045, 0.07, d3 * 0.96, 0.018, -1, n5 != 0);
            cosmeticGeometry.ellipsoid(0.0, 0.015, d3 * 0.98, 0.014, u2.O() > 0.0 ? 0.022 : 0.01, 0.008, -14408136);
            for (n4 = -1; n4 <= 1; n4 += 2) {
                d2 = Math.sin(u2.d() * 3.2 + (double)n4) * 0.25 + (u2.O() > 0.0 ? Math.sin(u2.d() * 14.0) * 0.4 : 0.0);
                Vec3d vec3d = new Vec3d((double)n4 * d3 * 1.05, -0.02, 0.01);
                Vec3d vec3d2 = vec3d.add((double)n4 * Math.cos(0.9 + d2) * 0.065, -Math.sin(0.9 + d2) * 0.065, 0.0);
                cosmeticGeometry.tube(vec3d, vec3d2, 0.028, 0.025, n6);
            }
        }
    }

    static Vec3d z(double d2, double d3, double d4, double d5, double d6) {
        double d7 = d2 * Math.PI * 2.0;
        double d8 = d3 < 0.42 ? d5 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(1.0 - d3 / 0.42, 2.0))) : d5 * (1.0 + (d3 - 0.42) * 0.45);
        double d9 = Math.max(0.0, (d3 - 0.55) / 0.45);
        double d10 = Math.sin(d4 * 2.0 + d3 * 2.5) * 0.02 * d9;
        return new Vec3d(Math.cos(d7) * d8 + d10, 0.171 - d3 * 0.38 + Math.sin(d7 * 6.0 + d4 * 5.0) * 0.022 * d9 * d9 * 2.5, Math.sin(d7) * d8 - d6 * d9 * d9);
    }

    private static void r(Render3D render3D, CosmeticGeometry cosmeticGeometry, rb.u u2, int n2, int n3, boolean bl) {
        double d2;
        double d3;
        int n4;
        Vec3d vec3d;
        int n5;
        int n6 = ColorUtil.mix((int)n2, (int)-9830, (double)0.5);
        int n7 = ColorUtil.mix((int)n2, (int)-728387, (double)0.65);
        cosmeticGeometry.ellipsoid(0.0, -u2.f() * 0.015, 0.0, 0.085, 0.085, 0.13, n2);
        cosmeticGeometry.ellipsoid(0.0, -0.01, -0.1, 0.07, 0.065, 0.08, n2);
        if (!bl) {
            for (int i2 = 0; i2 < 5; ++i2) {
                cosmeticGeometry.ellipsoid(0.0, -0.06 + (double)i2 * 0.004, 0.08 - (double)i2 * 0.042, 0.05, 0.022, 0.028, n6);
            }
        }
        cosmeticGeometry.tube(new Vec3d(0.0, 0.04, 0.1), new Vec3d(0.0, 0.15, 0.17), 0.05, 0.043, n2);
        Vec3d vec3d2 = cosmeticGeometry.point(0.0, 0.15, 0.17);
        CosmeticGeometry cosmeticGeometry2 = new CosmeticGeometry(render3D, vec3d2, new Quaternionf((Quaternionfc)u2.j()).rotateY((float)(-u2.b())).rotateX((float)u2.Z()), u2.c(), bl).surface(u2.h() ? "Matte" : u2.T(), u2.K());
        cosmeticGeometry2.ellipsoid(0.0, 0.0, 0.0, 0.075, 0.068, 0.08, n2);
        cosmeticGeometry2.ellipsoid(0.0, -0.026, 0.06, 0.055, 0.032, 0.085, ColorUtil.mix((int)n2, (int)n6, (double)0.25));
        if (!bl) {
            r1.b(cosmeticGeometry2, 0.042, 0.018, 0.078, 0.018, n3, Math.sin(u2.d() * 0.8) > 0.995);
            for (n5 = -1; n5 <= 1; n5 += 2) {
                cosmeticGeometry2.tube(new Vec3d((double)n5 * 0.035, 0.045, -0.01), new Vec3d((double)n5 * 0.065, 0.065, -0.11), 0.017, 0.002, n7);
                cosmeticGeometry2.ellipsoid((double)n5 * 0.018, -0.003, 0.135, 0.006, 0.004, 0.005, -14540244);
                cosmeticGeometry2.triangle(new Vec3d((double)n5 * 0.035, 0.0, -0.005), new Vec3d((double)n5 * 0.11, 0.022, -0.07), new Vec3d((double)n5 * 0.065, -0.04, -0.04), ColorUtil.fade((int)n3, (double)0.8));
            }
            for (n5 = -1; n5 <= 1; n5 += 2) {
                cosmeticGeometry.ellipsoid((double)n5 * 0.06, -0.06, 0.07, 0.02, 0.032, 0.022, n6);
                cosmeticGeometry.ellipsoid((double)n5 * 0.055, -0.07, -0.08, 0.028, 0.036, 0.035, n6);
                for (int i3 = -1; i3 <= 1; ++i3) {
                    cosmeticGeometry.tube(new Vec3d((double)n5 * 0.055 + (double)i3 * 0.011, -0.1, -0.058), new Vec3d((double)n5 * 0.055 + (double)i3 * 0.011, -0.106, -0.025), 0.006, 0.001, n7);
                }
            }
        }
        for (n5 = -1; n5 <= 1; n5 += 2) {
            int n8;
            double d4 = 0.35 + u2.f() * 0.7;
            Vec3d vec3d3 = new Vec3d((double)n5 * 0.06, 0.06, 0.05);
            vec3d = vec3d3.add((double)n5 * 0.13 * Math.cos(d4), 0.13 * Math.sin(d4), -0.03);
            Vec3d vec3d4 = vec3d3.add((double)n5 * 0.24 * Math.cos(d4 * 0.8), 0.24 * Math.sin(d4 * 0.8) + 0.02, -0.02);
            Vec3d vec3d5 = new Vec3d((double)n5 * 0.07, 0.0, -0.08);
            cosmeticGeometry.tube(vec3d3, vec3d, 0.016, 0.012, n6);
            cosmeticGeometry.tube(vec3d, vec3d4, 0.012, 0.01, n6);
            Vec3d[] Vec3dArray = new Vec3d[3];
            double[] dArray = new double[]{0.35, -0.15, -0.75};
            double[] dArray2 = new double[]{0.2, 0.24, 0.2};
            for (n8 = 0; n8 < 3; ++n8) {
                double d5 = dArray[n8] + u2.f() * 0.25;
                double d6 = dArray2[n8];
                Vec3dArray[n8] = vec3d4.add((double)n5 * d6 * Math.cos(d5) * Math.cos(d4 * 0.5), d6 * Math.sin(d4 * 0.5) * 0.6 - 0.08 * (double)n8, d6 * Math.sin(d5) * 0.9);
                cosmeticGeometry.tube(vec3d4, Vec3dArray[n8], 0.008, 0.003, n6);
            }
            n8 = ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)0.3), (double)(bl ? 0.25 : 0.78));
            cosmeticGeometry.triangle(vec3d3, vec3d4, Vec3dArray[0], n8);
            cosmeticGeometry.triangle(vec3d4, Vec3dArray[0], Vec3dArray[1], n8);
            cosmeticGeometry.triangle(vec3d4, Vec3dArray[1], Vec3dArray[2], n8);
            cosmeticGeometry.triangle(vec3d4, Vec3dArray[2], vec3d5, n8);
            cosmeticGeometry.triangle(vec3d3, vec3d4, vec3d5, n8);
        }
        Vec3d vec3d6 = new Vec3d(0.0, -0.01, -0.1);
        for (n4 = 1; n4 <= 12; ++n4) {
            d3 = (double)n4 / 12.0;
            vec3d = new Vec3d(Math.sin(u2.d() * 2.4 - d3 * 3.0) * 0.08 * d3, -0.01 - d3 * 0.07 + d3 * d3 * 0.1, -0.15 - d3 * 0.32);
            cosmeticGeometry.tube(vec3d6, vec3d, 0.045 * (1.0 - (d3 - 0.08333333333333333) * 0.82), 0.045 * (1.0 - d3 * 0.82), n2);
            vec3d6 = vec3d;
        }
        if (!bl) {
            cosmeticGeometry.ellipsoid(vec3d6.x, vec3d6.y, vec3d6.z, 0.04, 0.02, 0.07, n3);
            for (n4 = 0; n4 < 6; ++n4) {
                d3 = (double)n4 / 5.0;
                cosmeticGeometry.triangle(new Vec3d(-0.012, 0.08 - d3 * 0.03, 0.08 - d3 * 0.2), new Vec3d(0.0, 0.13 - d3 * 0.04, 0.04 - d3 * 0.2), new Vec3d(0.012, 0.08 - d3 * 0.03, 0.08 - d3 * 0.2), n7);
            }
            if (u2.h() || u2.T().equals("Scales")) {
                for (n4 = 0; n4 < 5; ++n4) {
                    for (int i4 = -1; i4 <= 1; i4 += 2) {
                        double d7 = 0.075 - (double)n4 * 0.04;
                        cosmeticGeometry.ellipsoid((double)i4 * 0.07, 0.035, d7, 0.013, 0.008, 0.014, ColorUtil.mix((int)n2, (int)-1, (double)0.15));
                    }
                }
            }
        }
        if ((d2 = u2.d() % 4.0 / 4.0) < 0.2 && !bl) {
            cosmeticGeometry2.ellipsoid(0.0, -0.02, 0.15 + d2 * 0.6, 0.025 + d2 * 0.1, 0.025 + d2 * 0.1, 0.05 + d2 * 0.2, ColorUtil.alpha((int)n3, (double)(1.0 - d2 * 5.0)));
        }
    }

    private static void f(CosmeticGeometry cosmeticGeometry, rb.u u2, int n2, boolean bl) {
        cosmeticGeometry.ellipsoid(0.0, 0.0, 0.0, 0.1, 0.08, 0.15, n2);
        if (!bl) {
            for (int i2 = 0; i2 < 3; ++i2) {
                cosmeticGeometry.ellipsoid(0.0, 0.0, -0.075 + (double)i2 * 0.065, 0.101, 0.081, 0.022, -13358815);
            }
            cosmeticGeometry.ellipsoid(0.0, 0.015, 0.12, 0.07, 0.065, 0.065, -1721248);
            r1.b(cosmeticGeometry, 0.032, 0.03, 0.17, 0.015, -1, false);
            double d2 = Math.sin(u2.d() * 35.0) * 0.05;
            for (int i3 = -1; i3 <= 1; i3 += 2) {
                cosmeticGeometry.triangle(new Vec3d((double)i3 * 0.025, 0.065, 0.0), new Vec3d((double)i3 * 0.19, 0.09 + d2, -0.045), new Vec3d((double)i3 * 0.1, 0.095 + d2, 0.065), -1428296209);
                cosmeticGeometry.tube(new Vec3d((double)i3 * 0.035, 0.07, 0.12), new Vec3d((double)i3 * 0.055, 0.12, 0.13), 0.004, 0.003, -13424351);
            }
        }
    }

    private r1() {
    }
}


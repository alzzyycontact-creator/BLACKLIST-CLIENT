/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.blacklist.cosmetic;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CosmeticGeometry {
    private final Render3D D;
    private final Vec3d A;
    private final Quaternionf E;
    private final double Q;
    private final boolean e;
    private String j = "Matte";
    private Vec3d v = new Vec3d(0.0, 0.3, 1.0).normalize();

    public CosmeticGeometry surface(String string, Vec3d vec3d) {
        this.j = string;
        this.v = vec3d;
        return this;
    }

    public CosmeticGeometry(Render3D render3D, Vec3d vec3d, Quaternionf quaternionf, double d, boolean bl) {
        this.D = render3D;
        this.A = vec3d;
        this.E = quaternionf;
        this.Q = d;
        this.e = bl;
    }

    public Vec3d point(double d, double d2, double d3) {
        Vector3f vector3f = this.E.transform(new Vector3f((float)(d * this.Q), (float)(d2 * this.Q), (float)(d3 * this.Q)));
        return this.A.add((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    private void d(double d, double d2, double d3, int n) {
        Vec3d vec3d = this.point(d, d2, d3);
        this.D.vertex(vec3d.x, vec3d.y, vec3d.z, n);
    }

    public void quad(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, int n) {
        Vec3d vec3d5 = vec3d2.subtract(vec3d).crossProduct(vec3d3.subtract(vec3d)).normalize();
        double d = this.e ? 1.0 : 0.68 + 0.32 * Math.max(0.0, vec3d5.dotProduct(new Vec3d(-0.35, 0.8, 0.45).normalize()));
        int n2 = ColorUtil.mix(n, n & 0xFF000000, 1.0 - d);
        Vector3f vector3f = this.E.transform(new Vector3f((float)vec3d5.x, (float)vec3d5.y, (float)vec3d5.z));
        Vec3d vec3d6 = new Vec3d((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
        double d2 = Math.abs(vec3d6.dotProduct(this.v));
        if (!this.e) {
            switch (this.j) {
                case "Glass": {
                    n2 = ColorUtil.fade(ColorUtil.mix(n2, -1, 0.18 * Math.pow(1.0 - d2, 3.0)), 0.32 + 0.68 * Math.pow(1.0 - d2, 2.0));
                    break;
                }
                case "Crystal": {
                    n2 = ColorUtil.mix(n2, ColorUtil.alpha(-1, (double)(n2 >>> 24) / 255.0), 0.35 * Math.pow(1.0 - d2, 4.0));
                    break;
                }
                case "Gold": {
                    n2 = ColorUtil.mix(n2, ColorUtil.alpha(-4683, (double)(n2 >>> 24) / 255.0), 0.65 * Math.pow(Math.max(0.0, vec3d6.dotProduct(new Vec3d(-0.35, 0.8, 0.45).normalize())), 16.0));
                    break;
                }
                case "Obsidian": {
                    n2 = ColorUtil.mix(n2, ColorUtil.alpha(-7301451, (double)(n2 >>> 24) / 255.0), 0.3 * Math.pow(d2, 28.0));
                    break;
                }
                case "Silk": {
                    n2 = ColorUtil.mix(n2, ColorUtil.alpha(-5893, (double)(n2 >>> 24) / 255.0), 0.3 * Math.pow(1.0 - d2, 2.0));
                    break;
                }
                case "Energy": {
                    n2 = ColorUtil.mix(n, ColorUtil.alpha(-1, (double)(n >>> 24) / 255.0), 0.16 + 0.2 * Math.pow(1.0 - d2, 2.0));
                    break;
                }
            }
        }
        this.d(vec3d.x, vec3d.y, vec3d.z, n2);
        this.d(vec3d2.x, vec3d2.y, vec3d2.z, n2);
        this.d(vec3d3.x, vec3d3.y, vec3d3.z, n2);
        this.d(vec3d4.x, vec3d4.y, vec3d4.z, n2);
    }

    public void triangle(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, int n) {
        this.quad(vec3d, vec3d2, vec3d3, vec3d3, n);
    }

    public void ellipsoid(double d, double d2, double d3, double d4, double d5, double d6, int n) {
        int n2 = 10;
        int n3 = 20;
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n3; ++j) {
                double d7 = Math.PI * (double)i / (double)n2;
                double d8 = Math.PI * (double)(i + 1) / (double)n2;
                double d9 = Math.PI * 2 * (double)j / (double)n3;
                double d10 = Math.PI * 2 * (double)(j + 1) / (double)n3;
                this.quad(CosmeticGeometry.D(d, d2, d3, d4, d5, d6, d7, d9), CosmeticGeometry.D(d, d2, d3, d4, d5, d6, d8, d9), CosmeticGeometry.D(d, d2, d3, d4, d5, d6, d8, d10), CosmeticGeometry.D(d, d2, d3, d4, d5, d6, d7, d10), n);
            }
        }
    }

    private static Vec3d D(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        return new Vec3d(d + d4 * Math.sin(d7) * Math.cos(d8), d2 + d5 * Math.cos(d7), d3 + d6 * Math.sin(d7) * Math.sin(d8));
    }

    public void box(double d, double d2, double d3, double d4, double d5, double d6, int n) {
        int[][] nArrayArray;
        Vec3d[] Vec3dArray = new Vec3d[8];
        for (int i = 0; i < 8; ++i) {
            Vec3dArray[i] = new Vec3d(d + ((i & 1) == 0 ? -d4 : d4), d2 + ((i & 2) == 0 ? -d5 : d5), d3 + ((i & 4) == 0 ? -d6 : d6));
        }
        for (int[] nArray : nArrayArray = new int[][]{{0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}}) {
            this.quad(Vec3dArray[nArray[0]], Vec3dArray[nArray[1]], Vec3dArray[nArray[2]], Vec3dArray[nArray[3]], n);
        }
    }

    public void gem(double d, double d2, double d3, double d4, int n) {
        for (int i = 0; i < 8; ++i) {
            double d5 = d4 + (double)i * Math.PI / 4.0;
            double d6 = d4 + (double)(i + 1) * Math.PI / 4.0;
            Vec3d vec3d = new Vec3d(Math.cos(d5) * d, 0.0, Math.sin(d5) * d);
            Vec3d vec3d2 = new Vec3d(Math.cos(d6) * d, 0.0, Math.sin(d6) * d);
            this.triangle(new Vec3d(0.0, d2, 0.0), vec3d2, vec3d, n);
            this.triangle(new Vec3d(0.0, -d3, 0.0), vec3d, vec3d2, n);
        }
    }

    public void ring(double d, double d2, Quaternionf quaternionf, int n) {
        for (int i = 0; i < 48; ++i) {
            double d3 = Math.PI * 2 * (double)i / 48.0;
            double d4 = Math.PI * 2 * (double)(i + 1) / 48.0;
            this.quad(CosmeticGeometry.D(d - d2, d3, quaternionf), CosmeticGeometry.D(d + d2, d3, quaternionf), CosmeticGeometry.D(d + d2, d4, quaternionf), CosmeticGeometry.D(d - d2, d4, quaternionf), n);
        }
    }

    private static Vec3d D(double d, double d2, Quaternionf quaternionf) {
        Vector3f vector3f = quaternionf.transform(new Vector3f((float)(Math.cos(d2) * d), 0.0f, (float)(Math.sin(d2) * d)));
        return new Vec3d((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    public void tube(Vec3d vec3d, Vec3d vec3d2, double d, double d2, int n) {
        Vec3d vec3d3 = vec3d2.subtract(vec3d).normalize();
        Vec3d vec3d4 = vec3d3.crossProduct(Math.abs(vec3d3.y) > 0.9 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).normalize();
        Vec3d vec3d5 = vec3d3.crossProduct(vec3d4).normalize();
        for (int i = 0; i < 8; ++i) {
            double d3 = (double)i * Math.PI / 4.0;
            double d4 = (double)(i + 1) * Math.PI / 4.0;
            Vec3d vec3d6 = vec3d4.multiply(Math.cos(d3)).add(vec3d5.multiply(Math.sin(d3)));
            Vec3d vec3d7 = vec3d4.multiply(Math.cos(d4)).add(vec3d5.multiply(Math.sin(d4)));
            this.quad(vec3d.add(vec3d6.multiply(d)), vec3d2.add(vec3d6.multiply(d2)), vec3d2.add(vec3d7.multiply(d2)), vec3d.add(vec3d7.multiply(d)), n);
        }
    }
}


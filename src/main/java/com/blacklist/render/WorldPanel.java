/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4d
 *  org.joml.Matrix4fc
 *  org.joml.Vector3d
 */
package com.blacklist.render;

import com.blacklist.render.GuiWarp;
import org.joml.Matrix4d;
import org.joml.Matrix4fc;
import org.joml.Vector3d;

public final class WorldPanel {
    public static final double MAX_PITCH = 70.0;

    private WorldPanel() {
    }

    public static Pose ahead(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7 = Math.clamp(d5, -70.0, 70.0);
        double[] dArray = new Pose(0.0, 0.0, 0.0, d4, d7).forward();
        return new Pose(d + dArray[0] * d6, d2 + dArray[1] * d6, d3 + dArray[2] * d6, d4, d7);
    }

    public static Pose facing(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7 = d - d4;
        double d8 = d2 - d5;
        double d9 = d3 - d6;
        double d10 = Math.toDegrees(Math.atan2(-d7, d9));
        double d11 = Math.toDegrees(Math.atan2(-d8, Math.hypot(d7, d9)));
        return new Pose(d, d2, d3, d10, Math.clamp(d11, -70.0, 70.0));
    }

    public static Pose dragged(double d, double d2, double d3, double[] dArray, double d4, double d5, double d6) {
        double d7 = d + dArray[0] * d4;
        double d8 = d2 + dArray[1] * d4;
        double d9 = d3 + dArray[2] * d4;
        Pose pose = WorldPanel.facing(d7, d8, d9, d, d2, d3);
        for (int i = 0; i < 5; ++i) {
            double[] dArray2 = pose.point(d5, d6);
            pose = WorldPanel.facing(d7 - (dArray2[0] - pose.x), d8 - (dArray2[1] - pose.y), d9 - (dArray2[2] - pose.z), d, d2, d3);
        }
        double[] dArray3 = pose.point(d5, d6);
        return new Pose(d7 - (dArray3[0] - pose.x), d8 - (dArray3[1] - pose.y), d9 - (dArray3[2] - pose.z), pose.yaw, pose.pitch);
    }

    public static GuiWarp.Plane plane(Pose pose, double d, double d2, double d3, double d4, double d5, double d6, Matrix4fc matrix4fc, double d7, double d8) {
        double[] dArray = pose.right();
        double[] dArray2 = pose.up();
        double d9 = dArray[0] * d;
        double d10 = dArray[1] * d;
        double d11 = dArray[2] * d;
        double d12 = -dArray2[0] * d;
        double d13 = -dArray2[1] * d;
        double d14 = -dArray2[2] * d;
        double d15 = pose.x - d4 - d9 * d2 - d12 * d3;
        double d16 = pose.y - d5 - d10 * d2 - d13 * d3;
        double d17 = pose.z - d6 - d11 * d2 - d14 * d3;
        double[] dArray3 = WorldPanel.C(matrix4fc, d9, d10, d11, 0.0);
        double[] dArray4 = WorldPanel.C(matrix4fc, d12, d13, d14, 0.0);
        double[] dArray5 = WorldPanel.C(matrix4fc, d15, d16, d17, 1.0);
        double d18 = d7 / 2.0;
        double d19 = d8 / 2.0;
        return new GuiWarp.Plane(d18 * (dArray3[0] + dArray3[2]), d18 * (dArray4[0] + dArray4[2]), d18 * (dArray5[0] + dArray5[2]), d19 * (dArray3[2] - dArray3[1]), d19 * (dArray4[2] - dArray4[1]), d19 * (dArray5[2] - dArray5[1]), dArray3[2], dArray4[2], dArray5[2]);
    }

    private static double[] C(Matrix4fc matrix4fc, double d, double d2, double d3, double d4) {
        return new double[]{(double)matrix4fc.m00() * d + (double)matrix4fc.m10() * d2 + (double)matrix4fc.m20() * d3 + (double)matrix4fc.m30() * d4, (double)matrix4fc.m01() * d + (double)matrix4fc.m11() * d2 + (double)matrix4fc.m21() * d3 + (double)matrix4fc.m31() * d4, (double)matrix4fc.m03() * d + (double)matrix4fc.m13() * d2 + (double)matrix4fc.m23() * d3 + (double)matrix4fc.m33() * d4};
    }

    public static double[] ray(Matrix4fc matrix4fc, double d, double d2, double d3, double d4) {
        double[] dArray;
        Matrix4d matrix4d = new Matrix4d(matrix4fc);
        if (Math.abs(matrix4d.determinant()) < 1.0E-18) {
            return null;
        }
        matrix4d.invert();
        Vector3d vector3d = matrix4d.transformProject(d / d3 * 2.0 - 1.0, 1.0 - d2 / d4 * 2.0, 0.5, new Vector3d());
        double d5 = vector3d.length();
        if (d5 > 1.0E-9 && Double.isFinite(d5)) {
            double[] dArray2 = new double[3];
            dArray2[0] = vector3d.x / d5;
            dArray2[1] = vector3d.y / d5;
            dArray = dArray2;
            dArray2[2] = vector3d.z / d5;
        } else {
            dArray = null;
        }
        return dArray;
    }

    public record Pose(double x, double y, double z, double yaw, double pitch) {
        public double[] forward() {
            double d = Math.toRadians(this.yaw);
            double d2 = Math.toRadians(this.pitch);
            return new double[]{-Math.sin(d) * Math.cos(d2), -Math.sin(d2), Math.cos(d) * Math.cos(d2)};
        }

        public double[] right() {
            double d = Math.toRadians(this.yaw);
            return new double[]{-Math.cos(d), 0.0, -Math.sin(d)};
        }

        public double[] up() {
            double[] dArray = this.right();
            double[] dArray2 = this.forward();
            return new double[]{dArray[1] * dArray2[2] - dArray[2] * dArray2[1], dArray[2] * dArray2[0] - dArray[0] * dArray2[2], dArray[0] * dArray2[1] - dArray[1] * dArray2[0]};
        }

        public double[] point(double d, double d2) {
            double[] dArray = this.right();
            double[] dArray2 = this.up();
            return new double[]{this.x + dArray[0] * d + dArray2[0] * d2, this.y + dArray[1] * d + dArray2[1] * d2, this.z + dArray[2] * d + dArray2[2] * d2};
        }

        public boolean faces(double d, double d2, double d3) {
            double[] dArray = this.forward();
            return dArray[0] * (this.x - d) + dArray[1] * (this.y - d2) + dArray[2] * (this.z - d3) > 0.0;
        }

        public double distance(double d, double d2, double d3) {
            return Math.sqrt((this.x - d) * (this.x - d) + (this.y - d2) * (this.y - d2) + (this.z - d3) * (this.z - d3));
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.blacklist.render;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class ProjectedBox {
    public static final int DOWN = 1;
    public static final int UP = 2;
    public static final int NORTH = 4;
    public static final int SOUTH = 8;
    public static final int WEST = 16;
    public static final int EAST = 32;
    public static final int ALL = 63;

    public static int cameraFaces(Box box) {
        int n = (box.minY > 0.0 ? 1 : 0) | (box.maxY < 0.0 ? 2 : 0) | (box.minZ > 0.0 ? 4 : 0) | (box.maxZ < 0.0 ? 8 : 0) | (box.minX > 0.0 ? 16 : 0) | (box.maxX < 0.0 ? 32 : 0);
        return n == 0 ? 63 : n;
    }

    public static Label label(Vec3d vec3d, Vec3d vec3d2, Matrix4f matrix4f, Vector3f vector3f, int n, int n2, boolean bl) {
        Vector4f vector4f;
        block5: {
            block4: {
                vector4f = matrix4f.transform(new Vector4f((float)(vec3d.x - vec3d2.x), (float)(vec3d.y - vec3d2.y), (float)(vec3d.z - vec3d2.z), 1.0f));
                if (vector4f.w <= 1.0E-4f || vector4f.z > vector4f.w) break block4;
                float f = vector4f.z;
                float f2 = bl ? 0.0f : -vector4f.w;
                if (!(f < f2) && !(Math.abs(vector4f.x) > vector4f.w) && !(Math.abs(vector4f.y) > vector4f.w)) break block5;
            }
            return null;
        }
        Vector4f vector4f2 = matrix4f.transform(new Vector4f(vector3f.x, vector3f.y, vector3f.z, 0.0f));
        float f = (vector4f.x / vector4f.w + 1.0f) * (float)n * 0.5f;
        float f3 = (1.0f - vector4f.y / vector4f.w) * (float)n2 * 0.5f;
        float f4 = vector4f.w + vector4f2.w;
        if (f4 <= 1.0E-4f) {
            return null;
        }
        float f5 = ((vector4f.x + vector4f2.x) / f4 - vector4f.x / vector4f.w) * (float)n * 0.5f;
        float f6 = ((vector4f.y + vector4f2.y) / f4 - vector4f.y / vector4f.w) * (float)n2 * 0.5f;
        float f7 = (float)Math.hypot(f5, f6);
        return Float.isFinite(f) && Float.isFinite(f3) && Float.isFinite(f7) && f7 > 0.0f ? new Label(f, f3, f7) : null;
    }

    public static Bounds project(Box box, Vec3d vec3d, Matrix4f matrix4f, int n, int n2, boolean bl) {
        Area area = ProjectedBox.area(box, vec3d, matrix4f, n, n2, bl);
        if (area == null) {
            return null;
        }
        int n3 = (int)Math.floor(area.left());
        int n4 = (int)Math.ceil(area.right());
        int n5 = (int)Math.floor(area.top());
        int n6 = (int)Math.ceil(area.bottom());
        return n4 - n3 < 2 || n6 - n5 < 3 ? null : new Bounds(n3, n5, n4, n6);
    }

    public static Area area(Box box, Vec3d vec3d, Matrix4f matrix4f, int n, int n2, boolean bl) {
        float f;
        float f2;
        if (box.contains(vec3d)) {
            return null;
        }
        Vector4f[] vector4fArray = new Vector4f[8];
        for (int i = 0; i < 8; ++i) {
            vector4fArray[i] = matrix4f.transform(new Vector4f((float)(((i & 1) == 0 ? box.minX : box.maxX) - vec3d.x), (float)(((i & 2) == 0 ? box.minY : box.maxY) - vec3d.y), (float)(((i & 4) == 0 ? box.minZ : box.maxZ) - vec3d.z), 1.0f));
        }
        float f3 = f2 = Float.POSITIVE_INFINITY;
        float f4 = f = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 8; ++i) {
            for (int j = 1; j <= 4; j <<= 1) {
                Vector4f vector4f;
                Vector4f vector4f2;
                if ((i & j) != 0 || !ProjectedBox.c(vector4f2 = new Vector4f((Vector4fc)vector4fArray[i]), vector4f = new Vector4f((Vector4fc)vector4fArray[i | j]), bl)) continue;
                for (Vector4f vector4f3 : new Vector4f[]{vector4f2, vector4f}) {
                    float f5 = (vector4f3.x / vector4f3.w + 1.0f) * (float)n * 0.5f;
                    float f6 = (1.0f - vector4f3.y / vector4f3.w) * (float)n2 * 0.5f;
                    f2 = Math.min(f2, f5);
                    f = Math.max(f, f5);
                    f3 = Math.min(f3, f6);
                    f4 = Math.max(f4, f6);
                }
            }
        }
        if (!Float.isFinite(f2) || !Float.isFinite(f) || !Float.isFinite(f3) || !Float.isFinite(f4) || f < 0.0f || f4 < 0.0f || f2 > (float)n || f3 > (float)n2) {
            return null;
        }
        float f7 = Math.clamp(f2, 0.0f, (float)n);
        float f8 = Math.clamp(f, 0.0f, (float)n);
        float f9 = Math.clamp(f3, 0.0f, (float)n2);
        float f10 = Math.clamp(f4, 0.0f, (float)n2);
        return new Area(f7, f9, f8, f10);
    }

    public static Segment segment(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Matrix4f matrix4f, int n, int n2, boolean bl) {
        Vector4f vector4f;
        Vector4f vector4f2 = matrix4f.transform(new Vector4f((float)(vec3d.x - vec3d3.x), (float)(vec3d.y - vec3d3.y), (float)(vec3d.z - vec3d3.z), 1.0f));
        if (!ProjectedBox.c(vector4f2, vector4f = matrix4f.transform(new Vector4f((float)(vec3d2.x - vec3d3.x), (float)(vec3d2.y - vec3d3.y), (float)(vec3d2.z - vec3d3.z), 1.0f)), bl)) {
            return null;
        }
        float f = (vector4f2.x / vector4f2.w + 1.0f) * (float)n * 0.5f;
        float f2 = (1.0f - vector4f2.y / vector4f2.w) * (float)n2 * 0.5f;
        float f3 = (vector4f.x / vector4f.w + 1.0f) * (float)n * 0.5f;
        float f4 = (1.0f - vector4f.y / vector4f.w) * (float)n2 * 0.5f;
        if (!Float.isFinite(f) || !Float.isFinite(f2) || !Float.isFinite(f3) || !Float.isFinite(f4) || Math.max(f, f3) < 0.0f || Math.max(f2, f4) < 0.0f || Math.min(f, f3) > (float)n || Math.min(f2, f4) > (float)n2) {
            return null;
        }
        return new Segment(f, f2, f3, f4);
    }

    private static boolean c(Vector4f vector4f, Vector4f vector4f2, boolean bl) {
        for (int i = 0; i < 3; ++i) {
            float f = 0.0f;
            float f2 = 0.0f;
            float f3 = i == 0 ? vector4f.w - 1.0E-4f : (i == 1 ? (bl ? vector4f.z : vector4f.w + vector4f.z) : (f2 = vector4f.w - vector4f.z));
            float f4 = i == 0 ? vector4f2.w - 1.0E-4f : (i == 1 ? (bl ? vector4f2.z : vector4f2.w + vector4f2.z) : (f = vector4f2.w - vector4f2.z));
            if (f2 < 0.0f && f < 0.0f) {
                return false;
            }
            if (f2 < 0.0f) {
                vector4f.lerp((Vector4fc)vector4f2, f2 / (f2 - f));
                continue;
            }
            if (!(f < 0.0f)) continue;
            vector4f2.lerp((Vector4fc)vector4f, f / (f - f2));
        }
        return true;
    }

    private ProjectedBox() {
    }

    public record Label(float x, float y, float scale) {
    }

    public record Area(float left, float top, float right, float bottom) {
    }

    public record Bounds(int left, int top, int right, int bottom) {
    }

    public record Segment(float x1, float y1, float x2, float y2) {
    }
}


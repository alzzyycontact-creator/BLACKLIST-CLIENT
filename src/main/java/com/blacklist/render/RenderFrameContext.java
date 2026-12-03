/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.render.Frustum
 *  net.minecraft.block.enums.CameraSubmersionType
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.blacklist.render;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class RenderFrameContext {
    private static final Matrix4f b = new Matrix4f();
    private static final Matrix4f s = new Matrix4f();
    private static final Vector4f r = new Vector4f();
    private static CameraSubmersionType M = CameraSubmersionType.field_27888;
    private static boolean K;
    private static float N;
    private static float G;
    private static Frustum U;

    public static void fov(float f) {
        N = f;
    }

    public static void hudFov(float f) {
        G = f;
    }

    public static float hudFov() {
        return G;
    }

    public static void frustum(Frustum frustum2) {
        U = frustum2;
    }

    public static Frustum frustum() {
        return U;
    }

    public static void capture(Camera camera, Matrix4fc matrix4fc, Matrix4fc matrix4fc2, Vector4fc vector4fc) {
        b.set(matrix4fc);
        s.set(matrix4fc2);
        r.set(vector4fc);
        M = camera.getSubmersionType();
        K = true;
    }

    public static boolean captured() {
        return K;
    }

    public static Matrix4fc view() {
        return b;
    }

    public static Matrix4fc projection() {
        return s;
    }

    public static Matrix4f viewProjection(Matrix4f matrix4f) {
        return matrix4f.set((Matrix4fc)s).mul((Matrix4fc)b);
    }

    public static Vector4fc fogColor() {
        return r;
    }

    public static CameraSubmersionType fogType() {
        return M;
    }

    public static float fov() {
        return N;
    }

    private RenderFrameContext() {
    }
}


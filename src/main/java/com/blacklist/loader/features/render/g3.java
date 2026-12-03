/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4fc;

final class g3
implements VertexConsumer {
    VertexConsumer M;
    int V;

    g3() {
    }

    @Override
    public VertexConsumer vertex(float f2, float f3, float f4) {
        this.M.vertex(f2, f3, f4);
        return this;
    }

    @Override
    public VertexConsumer vertex(Matrix4fc matrix4fc, float f2, float f3, float f4) {
        return this.vertex(matrix4fc.m00() * f2 + matrix4fc.m10() * f3 + matrix4fc.m20() * f4 + matrix4fc.m30(), matrix4fc.m01() * f2 + matrix4fc.m11() * f3 + matrix4fc.m21() * f4 + matrix4fc.m31(), matrix4fc.m02() * f2 + matrix4fc.m12() * f3 + matrix4fc.m22() * f4 + matrix4fc.m32());
    }

    @Override
    public VertexConsumer color(int n2, int n3, int n4, int n5) {
        this.M.color(n2 * (this.V >>> 16 & 0xFF) / 255, n3 * (this.V >>> 8 & 0xFF) / 255, n4 * (this.V & 0xFF) / 255, n5 * (this.V >>> 24) / 255);
        return this;
    }

    @Override
    public VertexConsumer color(int n2) {
        return this.color(n2 >>> 16 & 0xFF, n2 >>> 8 & 0xFF, n2 & 0xFF, n2 >>> 24);
    }

    @Override
    public VertexConsumer texture(float f2, float f3) {
        this.M.texture(f2, f3);
        return this;
    }

    @Override
    public VertexConsumer overlay(int n2, int n3) {
        this.M.overlay(n2, n3);
        return this;
    }

    @Override
    public VertexConsumer light(int n2, int n3) {
        this.M.light(n2, n3);
        return this;
    }

    @Override
    public VertexConsumer normal(float f2, float f3, float f4) {
        this.M.normal(f2, f3, f4);
        return this;
    }

    @Override
    public VertexConsumer lineWidth(float f2) {
        this.M.lineWidth(f2);
        return this;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.util.math.Vector2f
 *  net.minecraft.client.render.model.BakedQuad
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.material;

import com.blacklist.material.TerrainVertexTags;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.client.render.model.BakedQuad;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class SnowMesh {
    public static final float MAX_RELIEF = 0.55f;
    public static final int MAX_QUADS_PER_FACE = 9;

    public static VertexConsumer wrap(VertexConsumer vertexConsumer) {
        return TerrainVertexTags.snowMeshing() ? new SubdividingConsumer(vertexConsumer) : vertexConsumer;
    }

    public static void subdivide(VertexConsumer vertexConsumer, MatrixStack$Entry entry, BakedQuad bakedQuad, float[] fArray, float f, float f2, float f3, float f4, int[] nArray, int n, int n2) {
        if (n2 < 1 || n2 > 3) {
            throw new IllegalArgumentException("Unbounded snow subdivision");
        }
        Vector3fc vector3fc = bakedQuad.comp_5238();
        Vector3fc vector3fc2 = bakedQuad.comp_5239();
        Vector3fc vector3fc3 = bakedQuad.comp_5241();
        int n3 = SnowMesh.O(vector3fc, vector3fc2) ? n2 : 1;
        int n4 = SnowMesh.O(vector3fc, vector3fc3) ? n2 : 1;
        for (int i = 0; i < n4; ++i) {
            for (int j = 0; j < n3; ++j) {
                float f5 = (float)j / (float)n3;
                float f6 = (float)(j + 1) / (float)n3;
                float f7 = (float)i / (float)n4;
                float f8 = (float)(i + 1) / (float)n4;
                float[] fArray2 = new float[]{f5, f6, f6, f5};
                float[] fArray3 = new float[]{f7, f7, f8, f8};
                Vector3f[] vector3fArray = new Vector3f[4];
                long[] lArray = new long[4];
                float[] fArray4 = new float[4];
                int[] nArray2 = new int[4];
                for (int k = 0; k < 4; ++k) {
                    float f9 = fArray2[k];
                    float f10 = fArray3[k];
                    vector3fArray[k] = new Vector3f(SnowMesh.z(vector3fc.x(), vector3fc2.x(), bakedQuad.comp_5240().x(), vector3fc3.x(), f9, f10), SnowMesh.z(vector3fc.y(), vector3fc2.y(), bakedQuad.comp_5240().y(), vector3fc3.y(), f9, f10), SnowMesh.z(vector3fc.z(), vector3fc2.z(), bakedQuad.comp_5240().z(), vector3fc3.z(), f9, f10));
                    lArray[k] = Vector2f.toLong((float)SnowMesh.L(bakedQuad, f9, f10, true), (float)SnowMesh.L(bakedQuad, f9, f10, false));
                    fArray4[k] = SnowMesh.z(fArray[0], fArray[1], fArray[2], fArray[3], f9, f10);
                    nArray2[k] = SnowMesh.o(nArray, f9, f10);
                }
                BakedQuad bakedQuad2 = new BakedQuad((Vector3fc)vector3fArray[0], (Vector3fc)vector3fArray[1], (Vector3fc)vector3fArray[2], (Vector3fc)vector3fArray[3], lArray[0], lArray[1], lArray[2], lArray[3], bakedQuad.comp_3722(), bakedQuad.face(), bakedQuad.comp_3724(), bakedQuad.comp_3725(), bakedQuad.comp_3726());
                vertexConsumer.quad(entry, bakedQuad2, fArray4, f, f2, f3, f4, nArray2, n);
            }
        }
    }

    private static boolean O(Vector3fc vector3fc, Vector3fc vector3fc2) {
        return Math.abs(vector3fc.x() - vector3fc2.x()) + Math.abs(vector3fc.z() - vector3fc2.z()) > 1.0E-5f;
    }

    private static float z(float f, float f2, float f3, float f4, float f5, float f6) {
        return f5 >= f6 ? f + (f2 - f) * (f5 - f6) + (f3 - f) * f6 : f + (f3 - f) * f5 + (f4 - f) * (f6 - f5);
    }

    private static float L(BakedQuad bakedQuad, float f, float f2, boolean bl) {
        return bl ? SnowMesh.z(Vector2f.getX((long)bakedQuad.comp_5242()), Vector2f.getX((long)bakedQuad.comp_5243()), Vector2f.getX((long)bakedQuad.comp_5244()), Vector2f.getX((long)bakedQuad.comp_5245()), f, f2) : SnowMesh.z(Vector2f.getY((long)bakedQuad.comp_5242()), Vector2f.getY((long)bakedQuad.comp_5243()), Vector2f.getY((long)bakedQuad.comp_5244()), Vector2f.getY((long)bakedQuad.comp_5245()), f, f2);
    }

    private static int o(int[] nArray, float f, float f2) {
        int n = 0;
        for (int n2 : new int[]{0, 16}) {
            n |= Math.clamp((long)Math.round(SnowMesh.z(nArray[0] >>> n2 & 0xFFFF, nArray[1] >>> n2 & 0xFFFF, nArray[2] >>> n2 & 0xFFFF, nArray[3] >>> n2 & 0xFFFF, f, f2)), 0, 240) << n2;
        }
        return n;
    }

    private SnowMesh() {
    }

    private record SubdividingConsumer(VertexConsumer output) implements VertexConsumer
    {
        public void quad(MatrixStack$Entry entry, BakedQuad bakedQuad, float[] fArray, float f, float f2, float f3, float f4, int[] nArray, int n) {
            int n2 = TerrainVertexTags.snowSubdivisions(bakedQuad, nArray);
            if (n2 == 0) {
                this.output.quad(entry, bakedQuad, fArray, f, f2, f3, f4, nArray, n);
            } else {
                SnowMesh.subdivide(this.output, entry, bakedQuad, fArray, f, f2, f3, f4, nArray, n, n2);
            }
        }

        public VertexConsumer vertex(float f, float f2, float f3) {
            this.output.vertex(f, f2, f3);
            return this;
        }

        public VertexConsumer color(int n, int n2, int n3, int n4) {
            this.output.color(n, n2, n3, n4);
            return this;
        }

        public VertexConsumer color(int n) {
            this.output.color(n);
            return this;
        }

        public VertexConsumer texture(float f, float f2) {
            this.output.texture(f, f2);
            return this;
        }

        public VertexConsumer overlay(int n, int n2) {
            this.output.overlay(n, n2);
            return this;
        }

        public VertexConsumer light(int n, int n2) {
            this.output.light(n, n2);
            return this;
        }

        public VertexConsumer normal(float f, float f2, float f3) {
            this.output.normal(f, f2, f3);
            return this;
        }

        public VertexConsumer lineWidth(float f) {
            this.output.lineWidth(f);
            return this;
        }
    }
}


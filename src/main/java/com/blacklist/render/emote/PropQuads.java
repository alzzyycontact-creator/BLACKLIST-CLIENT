/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector3f
 */
package com.blacklist.render.emote;

import java.util.ArrayList;
import java.util.List;
import org.joml.Vector3f;

final class PropQuads {
    private final int a;
    private final List<float[]> j = new ArrayList<float[]>();

    PropQuads(int n) {
        this.a = n;
    }

    private float U(int n) {
        return ((float)n + 0.5f) / (float)this.a;
    }

    PropQuads frustum(float f, float f2, float f3, float f4, int n, boolean bl, boolean bl2) {
        float[][] fArrayArray;
        float f5 = 0.0625f;
        f *= f5;
        f2 *= f5;
        f3 *= f5;
        f4 *= f5;
        float f6 = this.U(n);
        for (float[] fArray : fArrayArray = new float[][]{{1.0f, 0.0f}, {0.0f, 1.0f}, {-1.0f, 0.0f}, {0.0f, -1.0f}}) {
            float f7 = -fArray[1];
            float f8 = fArray[0];
            float[][] fArrayArray2 = new float[][]{{(fArray[0] + f7) * f2, (fArray[1] + f8) * f2, f}, {(fArray[0] - f7) * f2, (fArray[1] - f8) * f2, f}, {(fArray[0] - f7) * f4, (fArray[1] - f8) * f4, f3}, {(fArray[0] + f7) * f4, (fArray[1] + f8) * f4, f3}};
            this.a(fArrayArray2, new float[]{fArray[0], fArray[1], 0.0f}, f6);
        }
        float f9 = Math.signum(f - f3);
        if (bl) {
            this.a(new float[][]{{-f2, -f2, f}, {f2, -f2, f}, {f2, f2, f}, {-f2, f2, f}}, new float[]{0.0f, 0.0f, f9}, f6);
        }
        if (bl2) {
            this.a(new float[][]{{-f4, -f4, f3}, {f4, -f4, f3}, {f4, f4, f3}, {-f4, f4, f3}}, new float[]{0.0f, 0.0f, -f9}, f6);
        }
        return this;
    }

    PropQuads box(float f, float f2, float f3, float f4, float f5, float f6, int n) {
        return this.box(f, f2, f3, f4, f5, f6, n, n);
    }

    PropQuads box(float f, float f2, float f3, float f4, float f5, float f6, int n, int n2) {
        float f7 = 0.0625f;
        float f8 = this.U(n);
        this.a(new float[][]{{f4 *= f7, f2 *= f7, f3 *= f7}, {f4, f5 *= f7, f3}, {f4, f5, f6 *= f7}, {f4, f2, f6}}, new float[]{1.0f, 0.0f, 0.0f}, f8);
        this.a(new float[][]{{f *= f7, f2, f3}, {f, f5, f3}, {f, f5, f6}, {f, f2, f6}}, new float[]{-1.0f, 0.0f, 0.0f}, f8);
        this.a(new float[][]{{f, f5, f3}, {f4, f5, f3}, {f4, f5, f6}, {f, f5, f6}}, new float[]{0.0f, 1.0f, 0.0f}, this.U(n2));
        this.a(new float[][]{{f, f2, f3}, {f4, f2, f3}, {f4, f2, f6}, {f, f2, f6}}, new float[]{0.0f, -1.0f, 0.0f}, f8);
        this.a(new float[][]{{f, f2, f6}, {f4, f2, f6}, {f4, f5, f6}, {f, f5, f6}}, new float[]{0.0f, 0.0f, 1.0f}, f8);
        this.a(new float[][]{{f, f2, f3}, {f4, f2, f3}, {f4, f5, f3}, {f, f5, f3}}, new float[]{0.0f, 0.0f, -1.0f}, f8);
        return this;
    }

    PropQuads front(float f, float f2, float f3, float f4, float f5, int n) {
        float f6 = 0.0625f;
        this.a(new float[][]{{f * f6, f3 * f6, f4 * f6}, {f2 * f6, f3 * f6, f4 * f6}, {f2 * f6, f3 * f6, f5 * f6}, {f * f6, f3 * f6, f5 * f6}}, new float[]{0.0f, 1.0f, 0.0f}, this.U(n));
        return this;
    }

    private void a(float[][] object, float[] fArray, float f) {
        Vector3f vector3f = new Vector3f(object[1][0] - object[0][0], object[1][1] - object[0][1], object[1][2] - object[0][2]).cross(object[2][0] - object[0][0], object[2][1] - object[0][1], object[2][2] - object[0][2]);
        if (vector3f.dot(fArray[0], fArray[1], fArray[2]) < 0.0f) {
            object = new float[][]{object[3], object[2], object[1], object[0]};
            vector3f.negate();
        }
        vector3f.normalize();
        for (float[] fArray2 : object) {
            this.j.add(new float[]{fArray2[0], fArray2[1], fArray2[2], f, 0.5f, vector3f.x, vector3f.y, vector3f.z});
        }
    }

    float[] build() {
        float[] fArray = new float[this.j.size() * 8];
        for (int i = 0; i < this.j.size(); ++i) {
            System.arraycopy(this.j.get(i), 0, fArray, i * 8, 8);
        }
        return fArray;
    }
}


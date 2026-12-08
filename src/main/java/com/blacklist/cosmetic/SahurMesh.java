/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.cosmetic;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class SahurMesh {
    public static final int MAX_TRIANGLES = 3000;

    public static Data load(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IOException("Sahur mesh missing");
        }
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        if (dataInputStream.readInt() != 1396787249) {
            throw new IOException("Invalid Sahur mesh header");
        }
        int n = dataInputStream.readInt();
        if (n < 3 || n > 9000 || n % 3 != 0) {
            throw new IOException("Invalid Sahur triangle budget");
        }
        float[] fArray = new float[n * 5];
        int[] nArray = new int[n];
        float f = Float.POSITIVE_INFINITY;
        float f2 = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < n; ++i) {
            int n2;
            for (n2 = 0; n2 < 5; ++n2) {
                float f3 = dataInputStream.readFloat();
                if (!Float.isFinite(f3) || (n2 < 3 ? Math.abs(f3) > 0.5f : f3 < 0.0f || f3 > 1.0f)) {
                    throw new IOException("Invalid Sahur " + (n2 < 3 ? "coordinate" : "texture coordinate"));
                }
                fArray[i * 5 + n2] = f3;
                if (n2 != 1) continue;
                f = Math.min(f, f3);
                f2 = Math.max(f2, f3);
            }
            n2 = dataInputStream.readInt();
            if (n2 >>> 24 != 255) {
                throw new IOException("Sahur mesh must be opaque");
            }
            nArray[i] = n2;
        }
        if (dataInputStream.read() != -1) {
            throw new IOException("Unexpected Sahur mesh trailer");
        }
        if (f2 - f < 0.001f) {
            throw new IOException("Invalid Sahur height");
        }
        return new Data(fArray, nArray, f, f2 - f);
    }

    private SahurMesh() {
    }

    public record Data(float[] vertices, int[] colors, float minimumY, float height) {
        public int triangles() {
            return this.colors.length / 3;
        }
    }
}


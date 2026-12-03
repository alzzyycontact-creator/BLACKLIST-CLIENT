/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.cosmetic;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class BitcoinMesh {
    public static final int MAX_TRIANGLES = 1024;

    public static Data load(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IOException("Bitcoin mesh missing");
        }
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        if (dataInputStream.readInt() != 1112818481) {
            throw new IOException("Invalid Bitcoin mesh header");
        }
        int n = dataInputStream.readInt();
        if (n < 3 || n > 3072 || n % 3 != 0) {
            throw new IOException("Invalid Bitcoin triangle budget");
        }
        float[] fArray = new float[n * 5];
        int[] nArray = new int[n];
        for (int i = 0; i < n; ++i) {
            int n2;
            for (n2 = 0; n2 < 5; ++n2) {
                float f = dataInputStream.readFloat();
                if (!Float.isFinite(f) || (n2 < 3 ? Math.abs(f) > 0.5f : f < 0.0f || f > 1.0f)) {
                    throw new IOException("Invalid Bitcoin " + (n2 < 3 ? "coordinate" : "texture coordinate"));
                }
                fArray[i * 5 + n2] = f;
            }
            n2 = dataInputStream.readInt();
            if (n2 >>> 24 != 255) {
                throw new IOException("Bitcoin mesh must be opaque");
            }
            nArray[i] = n2;
        }
        if (dataInputStream.read() != -1) {
            throw new IOException("Unexpected Bitcoin mesh trailer");
        }
        return new Data(fArray, nArray);
    }

    private BitcoinMesh() {
    }

    public record Data(float[] vertices, int[] colors) {
        public int triangles() {
            return this.colors.length / 3;
        }
    }
}


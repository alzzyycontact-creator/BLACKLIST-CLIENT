/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import java.io.IOException;
import java.io.InputStream;

public interface PrismArtwork {
    public static final int SIZE = 32;

    public static int[] composeBundled(PrismArtwork prismArtwork) throws IOException {
        String string = "/assets/blacklist-client/models/prism/";
        try (InputStream inputStream = PrismArtwork.class.getResourceAsStream(string + "mesh.bin");){
            int[] nArray;
            block13: {
                InputStream inputStream2 = PrismArtwork.class.getResourceAsStream(string + "palette.png");
                try {
                    if (inputStream == null || inputStream2 == null) {
                        throw new IOException("Bundled Prism artwork is missing");
                    }
                    nArray = prismArtwork.compose(inputStream, inputStream2);
                    if (inputStream2 == null) break block13;
                }
                catch (Throwable throwable) {
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                inputStream2.close();
            }
            return nArray;
        }
    }

    public int[] compose(InputStream var1, InputStream var2) throws IOException;
}


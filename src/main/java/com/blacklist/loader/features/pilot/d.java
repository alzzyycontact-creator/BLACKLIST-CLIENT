/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PrismArtwork
 */
package com.blacklist.loader.features.pilot;

import com.blacklist.loader.PrismArtwork;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class d
implements PrismArtwork {
    private static final int n = 4;
    private static final int e = 8192;

    public int[] compose(InputStream inputStream, InputStream inputStream2) throws IOException {
        Path2D path2D = d.T(inputStream);
        BufferedImage bufferedImage = d.F(inputStream2);
        int[] nArray = new int[1024];
        for (int i2 = 0; i2 < 32; ++i2) {
            for (int i3 = 0; i3 < 32; ++i3) {
                int n2;
                int n3;
                int n4 = 0;
                for (n3 = 0; n3 < 4; ++n3) {
                    for (n2 = 0; n2 < 4; ++n2) {
                        if (!path2D.contains((double)i3 + ((double)n2 + 0.5) / 4.0, (double)i2 + ((double)n3 + 0.5) / 4.0)) continue;
                        ++n4;
                    }
                }
                n3 = bufferedImage.getRGB(i3, i2);
                n2 = ((n3 >>> 24) * n4 + 8) / 16;
                nArray[i2 * 32 + i3] = n2 << 24 | n3 & 0xFFFFFF;
            }
        }
        return nArray;
    }

    private static Path2D T(InputStream inputStream) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        if (dataInputStream.readInt() != 1347572557) {
            throw new IOException("Invalid Prism mesh");
        }
        int n2 = dataInputStream.readUnsignedByte();
        if (n2 < 1 || n2 > 16) {
            throw new IOException("Unexpected Prism triangle count");
        }
        Path2D.Double double_ = new Path2D.Double();
        for (int i2 = 0; i2 < n2; ++i2) {
            double_.moveTo(d.J(dataInputStream), d.J(dataInputStream));
            double_.lineTo(d.J(dataInputStream), d.J(dataInputStream));
            double_.lineTo(d.J(dataInputStream), d.J(dataInputStream));
            double_.closePath();
        }
        if (dataInputStream.read() != -1) {
            throw new IOException("Trailing Prism mesh data");
        }
        return double_;
    }

    private static int J(DataInputStream dataInputStream) throws IOException {
        int n2 = dataInputStream.readUnsignedByte();
        if (n2 > 32) {
            throw new IOException("Prism mesh coordinate is out of bounds");
        }
        return n2;
    }

    private static BufferedImage F(InputStream input) throws IOException {
        byte[] bytes = input.readNBytes(e + 1);
        if (bytes.length > e) throw new IOException("Prism artwork exceeds its size limit");
        try (javax.imageio.stream.ImageInputStream stream =
                     new javax.imageio.stream.MemoryCacheImageInputStream(new java.io.ByteArrayInputStream(bytes))) {
            java.util.Iterator<javax.imageio.ImageReader> readers = javax.imageio.ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Invalid Prism artwork");
            javax.imageio.ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                if (reader.getWidth(0) != 32 || reader.getHeight(0) != 32) {
                    throw new IOException("Unexpected Prism artwork size");
                }
                BufferedImage image = reader.read(0);
                if (image == null) throw new IOException("Invalid Prism artwork");
                return image;
            } finally {
                reader.dispose();
            }
        }
    }
}

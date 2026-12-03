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

    /*
     * Exception decompiling
     */
    private static BufferedImage F(InputStream var0) throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Started 2 blocks at once
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.getStartingBlocks(Op04StructuredStatement.java:412)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:487)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }
}


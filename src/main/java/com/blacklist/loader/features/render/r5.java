/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.BlacklistLog;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Iterator;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;

public final class r5 {
    public static final Identifier u = Identifier.of("blacklist-client", "crosshair/crosshair.png");
    static final int D = 4096;
    static final int t = 512;
    static final int b = 0x1000000;
    private static final r F = new r("live");
    private static final r g = new r("preview");
    private static w i;
    private static boolean I;
    private static TextureManager x;

    private r5() {
    }

    public static y W(int n2, boolean bl) {
        if (!I) {
            I = true;
            i = r5.g();
        }
        if (i == null) {
            return null;
        }
        TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
        if (textureManager != x) {
            r5.g.B = null;
            r5.F.B = null;
            r5.g.z = -1;
            r5.F.z = -1;
            x = textureManager;
        }
        r r10 = bl ? g : F;
        int n3 = Math.clamp((long)n2, 1, 512);
        int n4 = r5.t(i, n3);
        if (r10.B == null || n4 != r10.z) {
            f f2 = new f(r10.n, r5.Q(i, n3));
            try {
                x.registerTexture(r10.n, f2);
            }
            catch (RuntimeException runtimeException) {
                f2.close();
                i = null;
                F.U(x);
                g.U(x);
                BlacklistLog.error((String)"Crosshair", (String)"Image upload failed; using Star of David until the module is re-enabled", (Throwable)runtimeException);
                return null;
            }
            r10.B = f2;
            r10.z = n4;
            BlacklistLog.debug((String)"Crosshair", (String)"Prepared image at {}x{} for {} pixels", (Object[])new Object[]{f2.j.E(), f2.j.n(), n3});
        }
        return new y(r10.n, r10.B.j.E(), r10.B.j.n());
    }

    public static void release() {
        I = false;
        i = null;
        if (r5.F.B == null && r5.g.B == null) {
            return;
        }
        TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
        F.U(textureManager);
        g.U(textureManager);
    }

    private static w g() {
        w w10;
        block9: {
            Optional<Resource> optional = MinecraftClient.getInstance().getResourceManager().getResource(u);
            if (optional.isEmpty()) {
                BlacklistLog.warn((String)"Crosshair", (String)"{} is not in the mod; using Star of David", (Object[])new Object[]{u});
                return null;
            }
            InputStream inputStream = optional.get().getInputStream();
            try {
                s s10 = r5.e(inputStream);
                BlacklistLog.info((String)"Crosshair", (String)"Loaded {} ({}), kept at {}x{}", (Object[])new Object[]{u, s10.z(), s10.R().E(), s10.R().n()});
                w10 = s10.R();
                if (inputStream == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException | RuntimeException exception) {
                    BlacklistLog.warn((String)"Crosshair", (String)"Could not read {}; using Star of David: {}", (Object[])new Object[]{u, exception.toString()});
                    return null;
                }
            }
            inputStream.close();
        }
        return w10;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static s e(InputStream inputStream) throws IOException {
        BufferedImage bufferedImage;
        Object object;
        byte[] byArray = inputStream.readNBytes(0x1000001);
        if (byArray.length > 0x1000000) {
            throw new IOException("file is larger than 16 MB");
        }
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(byArray));){
            Iterator<ImageReader> iterator = ImageIO.getImageReaders(imageInputStream);
            if (!iterator.hasNext()) {
                throw new IOException("not a PNG image");
            }
            object = iterator.next();
            try {
                ((ImageReader)object).setInput(imageInputStream);
                if (!((ImageReader)object).getFormatName().equalsIgnoreCase("png")) {
                    throw new IOException("expected PNG, found " + ((ImageReader)object).getFormatName());
                }
                int n2 = ((ImageReader)object).getWidth(0);
                int n3 = ((ImageReader)object).getHeight(0);
                if (n2 > 4096 || n3 > 4096) {
                    throw new IOException(n2 + "x" + n3 + " is too large; use at most 4096 pixels per side");
                }
                bufferedImage = ((ImageReader)object).read(0);
            }
            finally {
                ((ImageReader)object).dispose();
            }
        }
        int n4 = bufferedImage.getWidth();
        int n5 = bufferedImage.getHeight();
        object = new w(n4, n5, bufferedImage.getRGB(0, 0, n4, n5, null, 0, n4));
        while (Math.max(((w)object).E(), ((w)object).n()) > 512) {
            object = r5.g((w)object);
        }
        return new s(r5.X((w)object), n4 + "x" + n5);
    }

    public static int t(w w10, int n2) {
        int n3 = 0;
        int n4 = Math.max(w10.E(), w10.n());
        int n5 = Math.min(w10.E(), w10.n());
        while (n4 >= n2 * 2 && n5 > 1) {
            ++n3;
            n4 = Math.max(1, n4 / 2);
            n5 = Math.max(1, n5 / 2);
        }
        return n3;
    }

    public static w Q(w w10, int n2) {
        w w11 = w10;
        for (int i2 = r5.t(w10, n2); i2 > 0; --i2) {
            w11 = r5.g(w11);
        }
        return w11 == w10 ? w10 : r5.X(w11);
    }

    private static w g(w w10) {
        int n2 = Math.max(1, w10.E() / 2);
        int n3 = Math.max(1, w10.n() / 2);
        int[] nArray = new int[n2 * n3];
        for (int i2 = 0; i2 < n3; ++i2) {
            for (int i3 = 0; i3 < n2; ++i3) {
                long l5 = 0L;
                long l9 = 0L;
                long l10 = 0L;
                long l11 = 0L;
                for (int i4 = 0; i4 < 2; ++i4) {
                    for (int i5 = 0; i5 < 2; ++i5) {
                        int n4 = w10.Z()[Math.min(i2 * 2 + i4, w10.n() - 1) * w10.E() + Math.min(i3 * 2 + i5, w10.E() - 1)];
                        int n5 = n4 >>> 24;
                        l5 += (long)n5;
                        l9 += (long)((n4 >> 16 & 0xFF) * n5);
                        l10 += (long)((n4 >> 8 & 0xFF) * n5);
                        l11 += (long)((n4 & 0xFF) * n5);
                    }
                }
                nArray[i2 * n2 + i3] = l5 == 0L ? 0 : (int)Math.round((double)l5 / 4.0) << 24 | (int)(l9 / l5) << 16 | (int)(l10 / l5) << 8 | (int)(l11 / l5);
            }
        }
        return new w(n2, n3, nArray);
    }

    private static w X(w w10) {
        int n2 = w10.E();
        int n3 = w10.n();
        int[] nArray = (int[])w10.Z().clone();
        for (int i2 = 0; i2 < n3; ++i2) {
            block1: for (int i3 = 0; i3 < n2; ++i3) {
                if (w10.Z()[i2 * n2 + i3] >>> 24 != 0) continue;
                for (int i4 = 0; i4 < 4; ++i4) {
                    int n4;
                    int n5 = i3 + (i4 == 0 ? -1 : (i4 == 1 ? 1 : 0));
                    int n6 = i2 + (i4 == 2 ? -1 : (i4 == 3 ? 1 : 0));
                    if (n5 < 0 || n6 < 0 || n5 >= n2 || n6 >= n3 || (n4 = w10.Z()[n6 * n2 + n5]) >>> 24 == 0) continue;
                    nArray[i2 * n2 + i3] = n4 & 0xFFFFFF;
                    continue block1;
                }
            }
        }
        return new w(n2, n3, nArray);
    }

    public static final class w {
        private final int s;
        private final int B;
        private final int[] p;

        public w(int n2, int n3, int[] nArray) {
            this.s = n2;
            this.B = n3;
            this.p = nArray;
        }




        public int E() {
            return this.s;
        }

        public int n() {
            return this.B;
        }

        public int[] Z() {
            return this.p;
        }
    }

    private static final class r {
        final Identifier n;
        f B;
        int z = -1;

        r(String string) {
            this.n = Identifier.of("blacklist-client", "crosshair/image-" + string);
        }

        void U(TextureManager textureManager) {
            if (this.B != null) {
                textureManager.destroyTexture(this.n);
                this.B = null;
            }
            this.z = -1;
        }
    }

    private static final class f
    extends ReloadableTexture {
        final w j;

        f(Identifier identifier, w w10) {
            super(identifier);
            this.j = w10;
        }

        @Override
        public TextureContents loadContents(ResourceManager resourceManager) {
            NativeImage nativeImage = new NativeImage(this.j.E(), this.j.n(), false);
            try {
                for (int i2 = 0; i2 < this.j.n(); ++i2) {
                    for (int i3 = 0; i3 < this.j.E(); ++i3) {
                        nativeImage.setColorArgb(i3, i2, this.j.Z()[i2 * this.j.E() + i3]);
                    }
                }
                return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.field_64077, 0.0f));
            }
            catch (RuntimeException runtimeException) {
                nativeImage.close();
                throw runtimeException;
            }
        }
    }

    public static final class y {
        private final Identifier b;
        private final int x;
        private final int z;

        public y(Identifier identifier, int n2, int n3) {
            this.b = identifier;
            this.x = n2;
            this.z = n3;
        }




        public Identifier p() {
            return this.b;
        }

        public int e() {
            return this.x;
        }

        public int Z() {
            return this.z;
        }
    }

    public static final class s {
        private final w o;
        private final String R;

        public s(w w10, String string) {
            this.o = w10;
            this.R = string;
        }




        public w R() {
            return this.o;
        }

        public String z() {
            return this.R;
        }
    }
}


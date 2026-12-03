/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Util
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.module.modules.render;

import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.MainMenu;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.WallpaperCrop;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuWallpaperTexture;
import com.blacklist.render.Render2D;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;

public final class MenuWallpaper
extends Module {
    public static final String FOLDER = "config/blacklist-client/backgrounds";
    public static final String NONE = "None";
    private static final long P = 0x4000000L;
    private static final long d = 40000000L;
    private static final long J = 30000000000L;
    private static final int W = 8192;
    private static final int l = 256;
    private static MenuWallpaper B;
    private static final ExecutorService p;
    private final ModeSetting L = this.addSetting(new ModeSetting(this, "Image", "Choose a PNG or JPG from the backgrounds folder", "None", new String[]{"None"}){

        @Override
        public boolean isSearchable() {
            return true;
        }

        @Override
        public boolean acceptsValue(String string) {
            return super.acceptsValue(string) || MenuWallpaper.validImageFile(string);
        }

        @Override
        public void setValue(String string) {
            if (!this.getModes().contains(string) && MenuWallpaper.validImageFile(string)) {
                ArrayList<String> arrayList = new ArrayList<String>(this.getModes());
                arrayList.add(string);
                this.replaceModes(arrayList);
            }
            super.setValue(string);
        }
    });
    private final ModeSetting s = this.addSetting(new ModeSetting("Fit", "Fill covers the screen and crops the edges, Fit shows the whole image, Stretch ignores its shape", "Fill", "Fill", "Fit", "Stretch"));
    private final NumberSetting o = this.addSetting(new NumberSetting("Dim", "Darkens the image so buttons and text stay readable, in percent", 25.0, 0.0, 80.0, 1.0));
    private final ModeSetting G = this.addSetting(new ModeSetting("Show On", "Main menu only, or every out-of-world client menu such as world and server lists", "Main menu", "Main menu", "All menus"));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Side Waves", "Keep the menu's monochrome side waves over the image", false));
    private final AtomicLong D = new AtomicLong();
    private final Animation A = new Animation(0.0);
    private Identifier u;
    private int n;
    private int Q;
    private String Y = "";
    private String S = "";
    private long O;
    private long x;
    private boolean c;
    private boolean K;
    private volatile String v = "Add a PNG or JPG to the backgrounds folder";

    public MenuWallpaper() {
        super("Menu Background", "Use your own PNG or JPG as the main menu background", Category.VISUALS, -1);
        B = this;
        this.L.onChange(string -> {
            this.O = 0L;
            this.K = false;
            this.Y = "";
        });
    }

    public static MenuWallpaper getInstance() {
        return B;
    }

    @Override
    public String getStatus() {
        return this.v;
    }

    private static Path i() {
        return MenuWallpaper.getMc().runDirectory.toPath().resolve(FOLDER);
    }

    public static boolean draw(DrawContext drawContext, int n, int n2, double d) {
        return B != null && B.S(drawContext, n, n2, d);
    }

    public static boolean keepsWaves() {
        return B != null && (Boolean)MenuWallpaper.B.F.getValue() != false;
    }

    private boolean S(DrawContext drawContext, int n, int n2, double d) {
        String string;
        if (!this.isOperational()) {
            if (this.u != null || !this.Y.isEmpty()) {
                this.J("Module off or not authorized");
            }
            return false;
        }
        if (!this.c) {
            this.c = true;
            this.refreshLibrary();
        }
        if ((string = (String)this.L.getValue()).equals(NONE)) {
            if (this.u != null || !this.Y.isEmpty()) {
                this.J("No image selected");
            }
            this.v = "Choose an image";
            return false;
        }
        if ((this.K || !string.equals(this.Y)) && System.nanoTime() >= this.O) {
            this.j(string);
        }
        if (this.G.is("Main menu") && !(MenuWallpaper.getMc().currentScreen instanceof MainMenu)) {
            return false;
        }
        if (this.u == null || n <= 0 || n2 <= 0) {
            return false;
        }
        MenuPreferences menuPreferences = MenuServices.preferences();
        double d2 = (menuPreferences.motion ? this.A.to(1.0, 260) : 1.0) * Math.clamp(d, 0.0, 1.0);
        if (d2 <= 0.001) {
            return true;
        }
        int n3 = ColorUtil.alpha(-1, d2);
        try {
            switch ((String)this.s.getValue()) {
                case "Stretch": {
                    drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, this.u, 0, 0, 0.0f, 0.0f, n, n2, this.n, this.Q, this.n, this.Q, n3);
                    break;
                }
                case "Fit": {
                    double d3 = Math.min((double)n / (double)this.n, (double)n2 / (double)this.Q);
                    int n4 = Math.max(1, (int)Math.round((double)this.n * d3));
                    int n5 = Math.max(1, (int)Math.round((double)this.Q * d3));
                    drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, this.u, (n - n4) / 2, (n2 - n5) / 2, 0.0f, 0.0f, n4, n5, this.n, this.Q, this.n, this.Q, n3);
                    break;
                }
                default: {
                    WallpaperCrop wallpaperCrop = WallpaperCrop.cover(n, n2, this.n, this.Q, 1.0, 0.0, 0.0);
                    drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, this.u, 0, 0, wallpaperCrop.u(), wallpaperCrop.v(), n, n2, wallpaperCrop.width(), wallpaperCrop.height(), this.n, this.Q, n3);
                    break;
                }
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("MenuWallpaper", "Draw failed; standard backdrop restored until a new selection", runtimeException);
            this.J("Draw failed");
            this.Y = string;
            this.K = true;
            this.O = Long.MAX_VALUE;
            this.v = "Could not draw " + string;
            return false;
        }
        double d4 = (Double)this.o.getValue() / 100.0 * d2;
        if (d4 > 0.001) {
            Render2D.rect(drawContext, 0, 0, n, n2, ColorUtil.alpha(-16777216, d4));
        }
        return true;
    }

    public void openFolder() {
        Path path = MenuWallpaper.i();
        p.execute(() -> {
            try {
                Files.createDirectories(path, new FileAttribute[0]);
                MenuWallpaper.getMc().execute(() -> Util.getOperatingSystem().open(path));
            }
            catch (Exception exception) {
                this.v = "Could not open the backgrounds folder";
                BlacklistLog.error("MenuWallpaper", "Folder stage failed", exception);
            }
        });
    }

    public void refreshLibraryIfStale() {
        if (this.x == 0L || System.nanoTime() - this.x >= 1000000000L) {
            this.refreshLibrary();
        }
    }

    public void refreshLibrary() {
        this.x = System.nanoTime();
        Path path = MenuWallpaper.i();
        p.execute(() -> {
            try {
                List<String> list;
                Files.createDirectories(path, new FileAttribute[0]);
                try (java.util.stream.Stream<Path> object = Files.list(path)){
                    list = object.filter(path2d -> Files.isRegularFile(path2d, new LinkOption[0])).map(path2d -> path2d.getFileName().toString()).filter(MenuWallpaper::validImageFile).sorted(String.CASE_INSENSITIVE_ORDER).limit(256L).toList();
                }
                ArrayList object = new ArrayList();
                ((ArrayList)object).add(NONE);
                ((ArrayList)object).addAll(list);
                MenuWallpaper.getMc().execute(() -> this.H((ArrayList)object));
                BlacklistLog.info("MenuWallpaper", "Backgrounds folder lists {} image(s)", list.size());
            }
            catch (Exception exception) {
                this.v = "Could not read the backgrounds folder";
                BlacklistLog.error("MenuWallpaper", "Library stage failed", exception);
            }
        });
    }

    private void j(String string) {
        this.Y = string;
        this.K = false;
        long l = this.D.incrementAndGet();
        this.v = "Loading " + string;
        Path path = MenuWallpaper.i();
        p.execute(() -> {
            List<NativeImage> list = List.of();
            try {
                byte[] byArray;
                Path path2 = path.resolve(string).normalize();
                if (!MenuWallpaper.validImageFile(string) || !path.normalize().equals(path2.getParent())) {
                    throw new IOException("Choose a PNG or JPG from the backgrounds folder");
                }
                try (InputStream inputStream = Files.newInputStream(path2, new OpenOption[0]);){
                    byArray = inputStream.readNBytes(0x4000001);
                }
                long l2 = System.nanoTime();
                List<NativeImage> list2 = list = MenuWallpaperTexture.levels(MenuWallpaper.L(byArray));
                long l3 = (System.nanoTime() - l2) / 1000000L;
                MenuWallpaper.getMc().execute(() -> this.y(l, string, list2, l3));
            }
            catch (Exception | OutOfMemoryError throwable) {
                MenuWallpaperTexture.close(new ArrayList<NativeImage>(list));
                MenuWallpaper.getMc().execute(() -> {
                    if (l != this.D.get()) {
                        return;
                    }
                    this.K = true;
                    this.O = System.nanoTime() + 30000000000L;
                    this.v = "Could not load " + string + ": " + throwable.getMessage();
                    BlacklistLog.warn("MenuWallpaper", "Load failed for {}; standard backdrop kept, retry in 30 s or on refresh: {}", string, throwable.toString());
                });
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void y(long l, String string, List<NativeImage> list, long l2) {
        try {
            if (l != this.D.get() || !this.isOperational() || !string.equals(this.L.getValue())) {
                return;
            }
            NativeImage nativeImage = list.getFirst();
            Identifier identifier = Identifier.of((String)"blacklist-client", (String)("menu-wallpaper/" + l));
            MenuWallpaperTexture menuWallpaperTexture = new MenuWallpaperTexture("Blacklist menu background " + string, list);
            MenuWallpaper.getMc().getTextureManager().registerTexture(identifier, (AbstractTexture)menuWallpaperTexture);
            this.h();
            this.u = identifier;
            this.n = nativeImage.getWidth();
            this.Q = nativeImage.getHeight();
            if (!string.equals(this.S)) {
                this.A.reset(0.0);
            }
            this.S = string;
            this.v = string + " (" + this.n + "x" + this.Q + ")";
            BlacklistLog.info("MenuWallpaper", "Showing {} at {}x{} with {} mip levels; prepared in {} ms", string, this.n, this.Q, list.size(), l2);
        }
        catch (RuntimeException runtimeException) {
            this.K = true;
            this.O = System.nanoTime() + 30000000000L;
            this.v = "Could not upload " + string;
            BlacklistLog.error("MenuWallpaper", "GPU upload failed; previous background kept", runtimeException);
        }
        finally {
            MenuWallpaperTexture.close(new ArrayList<NativeImage>(list));
        }
    }

    private void J(String string) {
        this.D.incrementAndGet();
        boolean bl = this.u != null;
        this.h();
        this.S = "";
        this.Y = "";
        this.K = false;
        this.O = 0L;
        if (bl) {
            BlacklistLog.info("MenuWallpaper", "Background released: {}", string);
        }
    }

    private void h() {
        if (this.u != null) {
            MenuWallpaper.getMc().getTextureManager().destroyTexture(this.u);
        }
        this.u = null;
        this.Q = 0;
        this.n = 0;
    }

    @Override
    public void onDisable() {
        this.J("Module disabled");
        this.v = "Standard menu background";
    }

    public static boolean validImageFile(String string) {
        if (string == null || string.length() <= 4 || string.length() > 128 || string.contains("/") || string.contains("\\") || string.startsWith(".") || string.codePoints().anyMatch(Character::isISOControl)) {
            return false;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        return string2.endsWith(".png") || string2.endsWith(".jpg") || string2.endsWith(".jpeg");
    }

    public static ImageFormat format(byte[] byArray) throws IOException {
        if (byArray.length >= 8 && ByteBuffer.wrap(byArray).getLong() == -8552249625308161526L) {
            return ImageFormat.PNG;
        }
        if (byArray.length >= 3 && (byArray[0] & 0xFF) == 255 && (byArray[1] & 0xFF) == 216 && (byArray[2] & 0xFF) == 255) {
            return ImageFormat.JPEG;
        }
        throw new IOException("Not a PNG or JPEG image");
    }

    public static void validateSize(long l, long l2, long l3) throws IOException {
        if (l > 0x4000000L) {
            throw new IOException("Image must be at most 64 MiB");
        }
        if (l2 < 1L || l3 < 1L || l2 > 8192L || l3 > 8192L || l2 * l3 > 40000000L) {
            throw new IOException("Image must be at most 8192 pixels on a side and 40 megapixels");
        }
    }

    /*
     * Exception decompiling
     */
    private static NativeImage L(byte[] var0) throws IOException {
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

    private /* synthetic */ void H(ArrayList arrayList) {
        this.L.replaceModes(arrayList);
        if (this.Y.equals(this.L.getValue()) && !this.Y.equals(NONE)) {
            this.Y = "";
            this.K = false;
            this.O = 0L;
        }
    }

    static {
        p = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "Blacklist-MenuWallpaper");
            thread.setDaemon(true);
            return thread;
        });
    }

    public static enum ImageFormat {

        PNG,
        JPEG;

    }
}


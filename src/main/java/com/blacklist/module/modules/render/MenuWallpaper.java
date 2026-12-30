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
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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
    public static final int THUMBNAIL_SIZE = 192;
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
    private final ModeSetting s = this.addSetting(new ModeSetting("Fit", "Fill covers the GUI and crops the edges, Fit shows the whole image, Stretch ignores its shape", "Fill", "Fill", "Fit", "Stretch"));
    private final NumberSetting o = this.addSetting(new NumberSetting("Dim", "Darkens the image so buttons and text stay readable, in percent", 68.0, 0.0, 80.0, 1.0));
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
    private volatile List<String> imageNames = List.of(NONE);
    private final Map<String, Identifier> thumbnails = new ConcurrentHashMap<>();
    private final Set<String> thumbnailLoading = ConcurrentHashMap.newKeySet();
    private final AtomicLong thumbnailIds = new AtomicLong();
    private final AtomicLong libraryGeneration = new AtomicLong();
    private String pendingSelection;

    public MenuWallpaper() {
        super("Menu Background", "Use one PNG or JPG inside the ClickGUI window only", Category.VISUALS, -1);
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
    public String getDisplayName() {
        return "GUI Background";
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("Custom Background", "Wallpaper", "Menu Background", "GUI Photo");
    }

    public List<String> imageNames() {
        return this.imageNames;
    }

    /** The successfully uploaded image; useful for diagnostics without exposing GPU state. */
    public String loadedImage() { return this.u == null ? NONE : this.S; }

    public String selectedImage() {
        return (String)this.L.getValue();
    }

    public void selectImage(String name) {
        if (NONE.equals(name) || this.imageNames.contains(name)) this.L.setValue(name);
    }

    public void refreshAndSelect(String name) {
        this.pendingSelection = name;
        this.refreshLibrary();
    }

    @Override
    public String getStatus() {
        return this.v;
    }

    private static Path i() {
        return MenuWallpaper.getMc().runDirectory.toPath().resolve(FOLDER);
    }

    /** Kept as a compatibility hook: photos never render behind any menu. */
    public static boolean draw(DrawContext ctx, int width, int height, double opacity) { return false; }

    public static boolean drawInGui(DrawContext ctx, int x, int y, int width, int height) {
        if (B == null) return false;
        ctx.getMatrices().pushMatrix();
        try {
            ctx.getMatrices().translate((float)x, (float)y);
            return B.S(ctx, width, height, 1.0);
        } finally { ctx.getMatrices().popMatrix(); }
    }

    public double dimPercent() { return this.o.getValue(); }
    public void dimPercent(double dim) { this.o.setValue(dim); MenuServices.saveCurrentProfileLater(); }
    public String fitMode() { return this.s.getValue(); }
    public void fitMode(String fit) { this.s.setValue(fit); MenuServices.saveCurrentProfileLater(); }
    public static boolean keepsWaves() {
        return false;
    }

    private boolean S(DrawContext drawContext, int n, int n2, double d) {
        String string;
        if (!this.isOperational()) {
            if (this.u != null || !this.Y.isEmpty()) {
                this.J("Module off or not authorized");
                this.v = "Standard GUI background";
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
        if (!(MenuWallpaper.getMc().currentScreen instanceof com.blacklist.gui.ClickGui)) return false;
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
                    BlacklistLog.warn("MenuWallpaper", "Load failed for {}; last valid image kept if available, retry in 30 s or on refresh: {}", string, throwable.toString());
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
        this.v = "Standard GUI background";
    }

    public Identifier thumbnail(String name) {
        if (!validImageFile(name)) return null;
        Identifier ready = this.thumbnails.get(name);
        if (ready != null) return ready;
        if (this.thumbnailLoading.add(name)) {
            long generation = this.libraryGeneration.get();
            p.execute(() -> this.loadThumbnail(name, generation));
        }
        return null;
    }

    private void loadThumbnail(String name, long generation) {
        List<NativeImage> levels = new ArrayList<>();
        boolean handedOff = false;
        try {
            Path folder = MenuWallpaper.i().normalize();
            Path source = folder.resolve(name).normalize();
            if (!folder.equals(source.getParent()) || !MenuWallpaper.validImageFile(name)) {
                throw new IOException("Invalid background path");
            }
            byte[] bytes;
            try (InputStream input = Files.newInputStream(source)) { bytes = input.readNBytes((int)P + 1); }
            if (bytes.length > P) throw new IOException("Background is too large for a thumbnail");
            NativeImage full = MenuWallpaper.L(bytes);
            try {
                int side = Math.min(full.getWidth(), full.getHeight());
                int left = (full.getWidth() - side) / 2;
                int top = (full.getHeight() - side) / 2;
                NativeImage square = new NativeImage(THUMBNAIL_SIZE, THUMBNAIL_SIZE, false);
                full.resizeSubRectTo(left, top, side, side, square);
                levels.addAll(MenuWallpaperTexture.levels(square));
            } finally {
                full.close();
            }
            List<NativeImage> readyLevels = List.copyOf(levels);
            levels.clear();
            handedOff = true;
            MenuWallpaper.getMc().execute(() -> {
                try {
                    if (generation == this.libraryGeneration.get()) {
                        Identifier id = Identifier.of("blacklist-client", "background-thumb/" + this.thumbnailIds.incrementAndGet());
                        MenuWallpaper.getMc().getTextureManager().registerTexture(id,
                                new MenuWallpaperTexture("Blacklist background thumbnail " + name, readyLevels));
                        this.thumbnails.put(name, id);
                    }
                } catch (RuntimeException error) {
                    BlacklistLog.debug("MenuWallpaper", "Thumbnail upload failed for {}: {}", name, error.toString());
                } finally {
                    MenuWallpaperTexture.close(new ArrayList<>(readyLevels));
                }
            });
        } catch (Exception | OutOfMemoryError error) {
            if (!handedOff) MenuWallpaperTexture.close(levels);
            BlacklistLog.debug("MenuWallpaper", "Thumbnail failed for {}: {}", name, error.toString());
        } finally {
            this.thumbnailLoading.remove(name);
        }
    }

    private void clearThumbnails() {
        this.libraryGeneration.incrementAndGet();
        Map<String, Identifier> old = Map.copyOf(this.thumbnails);
        this.thumbnails.clear();
        old.values().forEach(id -> MenuWallpaper.getMc().getTextureManager().destroyTexture(id));
    }

    public void pickImage() {
        p.execute(() -> {
            String selected;
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                var filters = stack.mallocPointer(3);
                filters.put(stack.UTF8("*.png")).put(stack.UTF8("*.jpg")).put(stack.UTF8("*.jpeg")).flip();
                selected = org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_openFileDialog(
                        "Choose a GUI photo", MenuWallpaper.i().toString(), filters, "PNG or JPEG images", false);
            } catch (LinkageError | RuntimeException unavailable) {
                this.v = "File picker unavailable; use the backgrounds folder instead";
                BlacklistLog.warn("MenuWallpaper", "File picker unavailable: {}", unavailable.toString());
                return;
            }
            if (selected == null || selected.isBlank()) return;
            try {
                Path source = Path.of(selected);
                String fileName = source.getFileName().toString();
                if (!MenuWallpaper.validImageFile(fileName)) throw new IOException("Choose a PNG or JPG image");
                if (Files.size(source) > P) throw new IOException("Image must be at most 64 MiB");
                Path folder = MenuWallpaper.i();
                Files.createDirectories(folder);
                Path destination = folder.resolve(fileName);
                int suffix = 2;
                while (Files.exists(destination)) {
                    String base = fileName.substring(0, fileName.lastIndexOf('.'));
                    String extension = fileName.substring(fileName.lastIndexOf('.'));
                    destination = folder.resolve(base + "-" + suffix++ + extension);
                }
                Files.copy(source, destination);
                String imported = destination.getFileName().toString();
                this.v = "Added " + imported;
                MenuWallpaper.getMc().execute(() -> this.refreshAndSelect(imported));
            } catch (Exception error) {
                this.v = "Could not add the selected image";
                BlacklistLog.error("MenuWallpaper", "Image import failed", error);
            }
        });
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

    private static NativeImage L(byte[] bytes) throws IOException {
        format(bytes);
        if (bytes.length > P) {
            throw new IOException("Image must be at most 64 MiB");
        }
        try (javax.imageio.stream.ImageInputStream input =
                     new javax.imageio.stream.MemoryCacheImageInputStream(new java.io.ByteArrayInputStream(bytes))) {
            java.util.Iterator<javax.imageio.ImageReader> readers = javax.imageio.ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Unsupported image format");
            javax.imageio.ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                validateSize(bytes.length, width, height);
                java.awt.image.BufferedImage image = reader.read(0);
                if (image == null) throw new IOException("Could not decode image");
                NativeImage result = new NativeImage(width, height, false);
                try {
                    for (int y = 0; y < height; y++) {
                        for (int x = 0; x < width; x++) result.setColorArgb(x, y, image.getRGB(x, y));
                    }
                    return result;
                } catch (RuntimeException | Error ex) {
                    result.close();
                    throw ex;
                }
            } finally {
                reader.dispose();
            }
        }
    }

    private /* synthetic */ void H(ArrayList arrayList) {
        this.imageNames = List.copyOf(arrayList);
        this.L.replaceModes(arrayList);
        this.clearThumbnails();
        if (this.pendingSelection != null) {
            String pending = this.pendingSelection;
            this.pendingSelection = null;
            if (NONE.equals(pending) || arrayList.contains(pending)) this.L.setValue(pending);
        }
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


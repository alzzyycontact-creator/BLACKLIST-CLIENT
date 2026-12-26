package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.MenuWallpaperTexture;
import com.blacklist.render.Render2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

/**
 * Your own image behind the ClickGUI (Eclipse): pick a bundled preset
 * (cat, musician, portrait, neon city) or any PNG/JPG you dropped into
 * config/blacklist-client/backgrounds — the same folder Menu Background
 * uses, so one library feeds both. Drawn cover-fill in ClickGui's backdrop.
 */
public final class CustomBackground extends Module {
    public static final String FOLDER = "config/blacklist-client/backgrounds";
    public static final String NONE = "None";
    private static final Map<String, String> PRESETS = Map.of(
            "Cat", "/assets/blacklist/backgrounds/cat.jpg",
            "Musician", "/assets/blacklist/backgrounds/musician.jpg",
            "Portrait", "/assets/blacklist/backgrounds/portrait.jpg",
            "Neon City", "/assets/blacklist/backgrounds/neon-city.jpg");
    private static CustomBackground instance;
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "CustomBackground");
        thread.setDaemon(true);
        return thread;
    });

    private final ModeSetting image = this.addSetting(new ModeSetting(this, "Image",
            "Preset wallpaper or a PNG/JPG from the backgrounds folder (shared with Menu Background)",
            NONE, new String[]{NONE, "Cat", "Musician", "Portrait", "Neon City"}));
    private final NumberSetting dim = this.addSetting(new NumberSetting("Dim",
            "Darkens the image so GUI text stays readable, in percent", 38.0, 0.0, 85.0, 1.0));

    private final AtomicLong generation = new AtomicLong();
    private volatile Identifier textureId;
    private volatile int texWidth;
    private volatile int texHeight;
    private volatile String textureFor = NONE;
    private volatile long lastScanNanos;

    public CustomBackground() {
        super("Custom Background", "Your own PNG/JPG behind the ClickGUI — presets included, add your own in the backgrounds folder", Category.VISUALS, -1);
        instance = this;
        this.image.onChange(name -> this.loadSelection(name));
        this.refreshLibrary();
    }

    public static CustomBackground getInstance() {
        return instance;
    }

    /** True when the ClickGUI should paint the custom image. Also throttles folder rescans. */
    public boolean active() {
        if (System.nanoTime() - this.lastScanNanos > 30_000_000_000L) {
            this.refreshLibrary();
        }
        return this.isEnabled() && this.textureId != null;
    }

    public double dimAmount() {
        return (Double) this.dim.getValue() / 100.0;
    }

    /** Cover-fill draw behind the ClickGUI panels, dimmed, with soft top/bottom shading. */
    public void drawCover(DrawContext ctx, int width, int height, double fade) {
        Identifier id = this.textureId;
        int tw = this.texWidth;
        int th = this.texHeight;
        if (id == null || tw <= 0 || th <= 0) {
            return;
        }
        double scale = Math.max((double) width / tw, (double) height / th);
        int dw = (int) Math.ceil(tw * scale);
        int dh = (int) Math.ceil(th * scale);
        int dx = (width - dw) / 2;
        int dy = (height - dh) / 2;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, dx, dy, 0.0f, 0.0f, dw, dh, tw, th);
        double dimAlpha = Math.min(1.0, this.dimAmount() + (1.0 - fade) * 0.6);
        Render2D.rect(ctx, 0, 0, width, height, ColorUtil.fade(-16777216, dimAlpha));
        int shade = ColorUtil.fade(-16777216, 0.30 * fade);
        int clear = ColorUtil.fade(-16777216, 0.0);
        Render2D.gradient(ctx, 0, 0, width, 64, shade, clear);
        Render2D.gradient(ctx, 0, height - 72, width, 72, clear, shade);
    }

    private void loadSelection(String name) {
        long gen = this.generation.incrementAndGet();
        if (name == null || name.equals(NONE)) {
            this.releaseTexture();
            this.textureFor = NONE;
            return;
        }
        EXEC.execute(() -> {
            List<NativeImage> levels = null;
            try {
                byte[] bytes = PRESETS.containsKey(name) ? readResource(PRESETS.get(name)) : readUserFile(name);
                NativeImage image = decode(bytes);
                levels = MenuWallpaperTexture.levels(image);
                image.close();
                List<NativeImage> toPublish = levels;
                MinecraftClient.getInstance().execute(() -> {
                    if (gen != this.generation.get()) {
                        MenuWallpaperTexture.close(toPublish);
                        return;
                    }
                    try {
                        Identifier id = Identifier.of("blacklist-client", "gui-background/" + gen);
                        MenuWallpaperTexture texture = new MenuWallpaperTexture("Blacklist GUI background " + name, toPublish);
                        MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
                        Identifier old = this.textureId;
                        this.textureId = id;
                        this.texWidth = texture.width();
                        this.texHeight = texture.height();
                        this.textureFor = name;
                        if (old != null && !old.equals(id)) {
                            try {
                                AbstractTexture oldTexture = MinecraftClient.getInstance().getTextureManager().getTexture(old);
                                if (oldTexture != null) oldTexture.close();
                            } catch (Throwable ignored) {
                            }
                        }
                        BlacklistLog.info("CustomBackground", "GUI background set: {} ({}x{})", name, this.texWidth, this.texHeight);
                    } catch (Throwable throwable) {
                        BlacklistLog.warn("CustomBackground", "Publish failed for {}: {}", name, throwable.getMessage());
                    } finally {
                        MenuWallpaperTexture.close(toPublish);
                    }
                });
            } catch (Throwable throwable) {
                BlacklistLog.warn("CustomBackground", "Load failed for {}: {}", name, throwable.getMessage());
                if (levels != null) {
                    MenuWallpaperTexture.close(levels);
                }
            }
        });
    }

    private void releaseTexture() {
        Identifier old = this.textureId;
        this.textureId = null;
        this.texWidth = 0;
        this.texHeight = 0;
        if (old != null) {
            MinecraftClient.getInstance().execute(() -> {
                try {
                    AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(old);
                    if (texture != null) texture.close();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    private void refreshLibrary() {
        this.lastScanNanos = System.nanoTime();
        EXEC.execute(() -> {
            List<String> files = new ArrayList<>();
            try {
                Path folder = backgroundsFolder();
                Files.createDirectories(folder);
                try (var stream = Files.list(folder)) {
                    stream.filter(Files::isRegularFile)
                            .map(path -> path.getFileName().toString())
                            .filter(CustomBackground::validImageFile)
                            .sorted(String.CASE_INSENSITIVE_ORDER)
                            .limit(256)
                            .forEach(files::add);
                }
            } catch (Throwable throwable) {
                BlacklistLog.warn("CustomBackground", "Backgrounds folder scan failed: {}", throwable.getMessage());
            }
            ArrayList<String> modes = new ArrayList<>();
            modes.add(NONE);
            modes.addAll(PRESETS.keySet());
            modes.addAll(files);
            MinecraftClient.getInstance().execute(() -> {
                this.image.replaceModes(modes);
                String selected = (String) this.image.getValue();
                if (!selected.equals(this.textureFor) && !selected.equals(NONE)) {
                    this.loadSelection(selected);
                }
            });
        });
    }

    private static Path backgroundsFolder() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve(FOLDER);
    }

    private static boolean validImageFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
    }

    private static byte[] readResource(String path) throws Exception {
        try (InputStream stream = CustomBackground.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Preset missing from jar: " + path);
            }
            return stream.readAllBytes();
        }
    }

    private static byte[] readUserFile(String name) throws Exception {
        if (!validImageFile(name)) {
            throw new IllegalStateException("Choose a PNG or JPG from the backgrounds folder");
        }
        Path folder = backgroundsFolder().normalize();
        Path file = folder.resolve(name).normalize();
        if (!folder.equals(file.getParent()) || !Files.isRegularFile(file)) {
            throw new IllegalStateException("Background file not found: " + name);
        }
        if (Files.size(file) > 0x4000000L) {
            throw new IllegalStateException("Image must be at most 64 MiB");
        }
        return Files.readAllBytes(file);
    }

    private static NativeImage decode(byte[] bytes) throws Exception {
        BufferedImage buffered = ImageIO.read(new ByteArrayInputStream(bytes));
        if (buffered == null) {
            throw new IllegalStateException("Unsupported image format");
        }
        int width = buffered.getWidth();
        int height = buffered.getHeight();
        if (width < 1 || height < 1 || width > 8192 || height > 8192 || (long) width * height > 40_000_000L) {
            throw new IllegalStateException("Image must be at most 8192px per side and 40 megapixels");
        }
        NativeImage result = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result.setColorArgb(x, y, buffered.getRGB(x, y));
            }
        }
        return result;
    }
}

package com.blacklist.gui;

import com.blacklist.module.modules.render.MenuWallpaper;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/**
 * Home "Wallpaper" destination. Offers the bundled BlackList landscape,
 * every image found in config/blacklist-client/backgrounds (the Custom
 * Background module library), and the vanilla panorama.
 */
public final class MenuWallpaperScreen extends Screen {
    private static final String BUNDLED_NAME = "blacklist-landscape.png";
    private static final String RESOURCE = "/menu-wallpaper-landscape.png";

    private final Screen parent;

    public MenuWallpaperScreen(Screen parent) {
        super(Text.literal("Wallpaper"));
        this.parent = parent;
    }

    /** Installs the bundled landscape into the backgrounds folder on first run and selects it. */
    public static void ensureBundledWallpaper(MinecraftClient client) {
        try {
            Path dir = client.runDirectory.toPath().resolve(MenuWallpaper.FOLDER);
            Path target = dir.resolve(BUNDLED_NAME);
            if (Files.exists(target)) return;
            Files.createDirectories(dir);
            try (InputStream in = MenuWallpaperScreen.class.getResourceAsStream(RESOURCE)) {
                if (in == null) return;
                Files.copy(in, target);
            }
            MenuWallpaper module = MenuWallpaper.getInstance();
            if (module != null) {
                module.refreshAndSelect(BUNDLED_NAME);
                if (!module.isEnabled()) module.setEnabled(true);
            }
        } catch (RuntimeException | java.io.IOException ignored) {
        }
    }

    private void apply(String name) {
        MenuWallpaper module = MenuWallpaper.getInstance();
        if (module == null) return;
        if (MenuWallpaper.NONE.equals(name)) {
            module.selectImage(MenuWallpaper.NONE);
        } else {
            module.refreshAndSelect(name);
            if (!module.isEnabled()) module.setEnabled(true);
        }
        this.clearChildren();
        this.init();
    }

    @Override protected void init() {
        ensureBundledWallpaper(client);
        MenuWallpaper module = MenuWallpaper.getInstance();
        String selected = module == null ? MenuWallpaper.NONE : module.selectedImage();
        int x = width / 2 - 110, y = height / 2 - 96;
        int row = 0;
        addDrawableChild(ButtonWidget.builder(Text.literal(marker(BUNDLED_NAME.equals(selected)) + "BlackList Landscape (built-in)"), button -> this.apply(BUNDLED_NAME))
                .dimensions(x, y + row * 24, 220, 20).build());
        row++;
        if (module != null) {
            for (String name : module.imageNames()) {
                if (BUNDLED_NAME.equals(name)) continue;
                final String target = name;
                String label = marker(name.equals(selected)) + name;
                if (label.length() > 30) label = label.substring(0, 30);
                addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> this.apply(target))
                        .dimensions(x, y + row * 24, 220, 20).build());
                row++;
                if (row >= 6) break;
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal(marker(MenuWallpaper.NONE.equals(selected)) + "None (Panorama)"), button -> this.apply(MenuWallpaper.NONE))
                .dimensions(x, y + row * 24, 220, 20).build());
        row++;
        Path dir = client.runDirectory.toPath().resolve(MenuWallpaper.FOLDER);
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Backgrounds Folder"), button -> {
            try {
                Files.createDirectories(dir);
            } catch (java.io.IOException ignored) {
            }
            Util.getOperatingSystem().open(dir.toFile());
        }).dimensions(x, y + row * 24, 220, 20).build());
        row++;
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> client.setScreen(parent))
                .dimensions(x, y + row * 24, 220, 20).build());
    }

    private static String marker(boolean active) {
        return active ? "> " : "  ";
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 124, 0xffffffff);
        context.drawCenteredTextWithShadow(textRenderer, "Drop PNG/JPG files into the backgrounds folder to add your own.", width / 2, height / 2 - 109, 0xffcccccc);
    }

    @Override public void close() { client.setScreen(parent); }
}

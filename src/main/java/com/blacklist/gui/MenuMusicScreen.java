package com.blacklist.gui;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Home "Music" destination: local music folder; Spotify lyrics are auto-detected in game. */
public final class MenuMusicScreen extends Screen {
    private final Screen parent;

    public MenuMusicScreen(Screen parent) {
        super(Text.literal("Music"));
        this.parent = parent;
    }

    private File folder() {
        return new File(client.runDirectory, "blacklist/music");
    }

    @Override protected void init() {
        int x = width / 2 - 110, y = height / 2 - 80;
        File dir = folder();
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Music Folder"), button -> {
            dir.mkdirs();
            Util.getOperatingSystem().open(dir);
        }).dimensions(x, y, 220, 20).build());
        File[] files = dir.listFiles((d, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".ogg") || lower.endsWith(".mp3") || lower.endsWith(".wav");
        });
        int row = 1;
        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong((File f) -> -f.lastModified()));
            for (File file : files) {
                if (row >= 7) break;
                String label = file.getName().length() > 28 ? file.getName().substring(0, 28) + "..." : file.getName();
                addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> Util.getOperatingSystem().open(file))
                        .dimensions(x, y + row * 24, 220, 20).build());
                row++;
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> client.setScreen(parent))
                .dimensions(x, y + Math.max(row, 1) * 24 + 6, 220, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 108, 0xffffffff);
        context.drawCenteredTextWithShadow(textRenderer, "Drop .ogg/.mp3/.wav files here. Spotify lyrics show in game automatically.", width / 2, height / 2 - 93, 0xffcccccc);
    }

    @Override public void close() { client.setScreen(parent); }
}

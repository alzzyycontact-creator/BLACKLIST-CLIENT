package com.blacklist.gui;

import com.blacklist.loader.WorldSmoke;
import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Visual, thumbnail-first custom background library. */
final class BackgroundCatalogScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.w && mouseY >= this.y && mouseY < this.y + this.h;
        }
    }

    private final Screen parent;
    private final MenuWallpaper wallpaper;
    private final java.util.List<Hit> hits = new java.util.ArrayList<>();
    private String selected;
    private int scroll;
    private int contentHeight;
    private int gridX;
    private int gridY;
    private int gridW;
    private int gridH;

    BackgroundCatalogScreen(Screen parent, MenuWallpaper wallpaper) {
        super(Text.literal("Custom Backgrounds"));
        this.parent = parent;
        this.wallpaper = wallpaper;
        this.selected = this.wallpaper.selectedImage();
        this.wallpaper.refreshLibraryIfStale();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (this.client.world == null) super.renderBackground(context, mouseX, mouseY, delta);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.hits.clear();
        int accent = Theme.controlAccent(0);
        Render2D.rect(context, 0, 0, this.width, this.height, 0xC0070A0D);
        FontManager.uiDraw(context, "CUSTOM BACKGROUNDS", 24, 20, Theme.TEXT, FontManager.Role.TITLE);
        FontManager.uiDraw(context, "Click a picture to use it. Add your own PNG or JPG from this screen.",
                24, 42, Theme.MUTED, FontManager.Role.BODY);

        int buttonY = 18;
        int doneX = this.width - 24 - 74;
        this.button(context, "Done", doneX, buttonY, 74, 26, true, mouseX, mouseY, accent, this::close);
        int refreshX = doneX - 84;
        this.button(context, "Refresh", refreshX, buttonY, 74, 26, false, mouseX, mouseY, accent, () -> {
            this.wallpaper.refreshLibrary();
            this.scroll = 0;
        });
        int folderX = refreshX - 104;
        this.button(context, "Open folder", folderX, buttonY, 94, 26, false, mouseX, mouseY, accent, this.wallpaper::openFolder);
        int addX = folderX - 104;
        this.button(context, "Add image...", addX, buttonY, 94, 26, false, mouseX, mouseY, accent, this.wallpaper::pickImage);

        boolean sidePreview = this.width >= 720;
        if (sidePreview) {
            this.gridX = 24;
            this.gridY = 76;
            this.gridW = Math.max(220, (int) (this.width * 0.60));
            this.gridH = Math.max(120, this.height - this.gridY - 24);
            this.renderPreview(context, this.gridX + this.gridW + 18, this.gridY,
                    this.width - (this.gridX + this.gridW + 18) - 24, this.gridH, accent);
        } else {
            this.gridX = 24;
            this.gridY = 76;
            this.gridW = Math.max(180, this.width - 48);
            int previewH = Math.clamp((int) (this.height * 0.30), 120, 220);
            this.renderPreview(context, this.gridX, this.gridY, this.gridW, previewH, accent);
            this.gridY += previewH + 16;
            this.gridH = Math.max(80, this.height - this.gridY - 24);
        }

        this.renderGrid(context, mouseX, mouseY, accent);
        WorldSmoke.backgroundGalleryRendered();
    }

    private void renderPreview(DrawContext context, int x, int y, int w, int h, int accent) {
        GlassUi.round(context, x, y, w, h, Theme.RADIUS_CARD, 0xFF11151A);
        RoundedUi.rim(context, x, y, w, h, Theme.RADIUS_CARD, ColorUtil.alpha(accent, 100), ColorUtil.alpha(0xFF84919A, 90));
        FontManager.uiDraw(context, "PREVIEW", x + 12, y + 10, Theme.MUTED, FontManager.Role.HELP);
        Identifier texture = MenuWallpaper.NONE.equals(this.selected) ? null : this.wallpaper.thumbnail(this.selected);
        int imageX = x + 12;
        int imageY = y + 30;
        int imageW = Math.max(20, w - 24);
        int imageH = Math.max(20, h - 62);
        if (texture != null) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, imageX, imageY, 0.0f, 0.0f,
                    imageW, imageH, MenuWallpaper.THUMBNAIL_SIZE, MenuWallpaper.THUMBNAIL_SIZE,
                    MenuWallpaper.THUMBNAIL_SIZE, MenuWallpaper.THUMBNAIL_SIZE, 0xFFFFFFFF);
        } else {
            GlassUi.round(context, imageX, imageY, imageW, imageH, Theme.RADIUS_CONTROL, 0xFF090C10);
            String label = MenuWallpaper.NONE.equals(this.selected) ? "No background selected" : "Loading preview...";
            FontManager.uiDraw(context, FontManager.uiEllipsis(label, imageW - 16, FontManager.Role.BODY),
                    imageX + 8, imageY + imageH / 2 - FontManager.Role.BODY.height() / 2, Theme.QUIET, FontManager.Role.BODY);
        }
        FontManager.uiDraw(context, FontManager.uiEllipsis(this.selected, Math.max(20, w - 24), FontManager.Role.HELP),
                x + 12, y + h - 20, Theme.TEXT, FontManager.Role.HELP);
    }

    private void renderGrid(DrawContext context, int mouseX, int mouseY, int accent) {
        java.util.List<String> names = this.wallpaper.imageNames();
        int columns = Math.clamp(this.gridW / 150, 2, 6);
        int gap = 10;
        int cardW = Math.max(90, (this.gridW - gap * (columns - 1)) / columns);
        int thumbH = Math.max(70, (int) (cardW * 0.62));
        int cardH = thumbH + 28;
        int rows = (names.size() + columns - 1) / columns;
        this.contentHeight = Math.max(0, rows * (cardH + gap) - gap);
        int viewH = Math.max(1, this.gridH - 8);
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, this.contentHeight - viewH));

        context.enableScissor(this.gridX, this.gridY, this.gridX + this.gridW, this.gridY + this.gridH);
        try {
            for (int i = 0; i < names.size(); i++) {
                int column = i % columns;
                int row = i / columns;
                int x = this.gridX + column * (cardW + gap);
                int y = this.gridY + 4 + row * (cardH + gap) - this.scroll;
                if (y + cardH < this.gridY || y > this.gridY + this.gridH) continue;
                String name = names.get(i);
                boolean active = name.equals(this.selected);
                boolean hover = mouseX >= x && mouseX < x + cardW && mouseY >= Math.max(y, this.gridY)
                        && mouseY < Math.min(y + cardH, this.gridY + this.gridH);
                GlassUi.round(context, x, y, cardW, cardH, Theme.RADIUS_CARD,
                        active ? ColorUtil.alpha(accent, 42) : (hover ? 0xFF1B2127 : 0xFF14191E));
                RoundedUi.rim(context, x, y, cardW, cardH, Theme.RADIUS_CARD,
                        active ? accent : ColorUtil.alpha(0xFF84919A, hover ? 150 : 90),
                        active ? ColorUtil.alpha(accent, 150) : ColorUtil.alpha(0xFF84919A, 70));
                Identifier texture = MenuWallpaper.NONE.equals(name) ? null : this.wallpaper.thumbnail(name);
                if (texture != null) {
                    context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x + 4, y + 4, 0.0f, 0.0f,
                            cardW - 8, thumbH - 4, MenuWallpaper.THUMBNAIL_SIZE, MenuWallpaper.THUMBNAIL_SIZE,
                            MenuWallpaper.THUMBNAIL_SIZE, MenuWallpaper.THUMBNAIL_SIZE, 0xFFFFFFFF);
                } else {
                    GlassUi.round(context, x + 4, y + 4, cardW - 8, thumbH - 4, Theme.RADIUS_CONTROL, 0xFF0B0F13);
                    FontManager.uiDraw(context, MenuWallpaper.NONE.equals(name) ? "No image" : "Loading...",
                            x + 12, y + thumbH / 2, Theme.QUIET, FontManager.Role.HELP);
                }
                FontManager.uiDraw(context, FontManager.uiEllipsis(MenuWallpaper.NONE.equals(name) ? "None" : name,
                                cardW - 16, FontManager.Role.HELP),
                        x + 8, y + thumbH + 7, active ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
                int hitTop = Math.max(y, this.gridY);
                int hitBottom = Math.min(y + cardH, this.gridY + this.gridH);
                if (hitBottom > hitTop) {
                    String chosen = name;
                    this.hits.add(new Hit(x, hitTop, cardW, hitBottom - hitTop, () -> {
                        this.selected = chosen;
                        this.wallpaper.selectImage(chosen);
                    }));
                }
            }
        } finally {
            context.disableScissor();
        }
        if (this.contentHeight > viewH) {
            int barH = Math.max(20, viewH * viewH / this.contentHeight);
            int barY = this.gridY + (viewH - barH) * this.scroll / Math.max(1, this.contentHeight - viewH);
            GlassUi.round(context, this.gridX + this.gridW - 4, barY, 3, barH, 2, ColorUtil.alpha(accent, 170));
        }
    }

    private void button(DrawContext context, String label, int x, int y, int w, int h, boolean primary,
                        int mouseX, int mouseY, int accent, Runnable action) {
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int fill = primary ? accent : (hover ? 0xFF242B32 : 0xFF171C22);
        GlassUi.round(context, x, y, w, h, 6, fill);
        RoundedUi.rim(context, x, y, w, h, 6, primary ? accent : ColorUtil.alpha(0xFF84919A, hover ? 170 : 100),
                primary ? accent : ColorUtil.alpha(0xFF84919A, 80));
        FontManager.uiDraw(context, FontManager.uiEllipsis(label, w - 12, FontManager.Role.HELP),
                x + 6, y + (h - FontManager.Role.HELP.height()) / 2,
                primary ? 0xFF08110C : Theme.TEXT, FontManager.Role.HELP);
        this.hits.add(new Hit(x, y, w, h, action));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            Hit hit = this.hits.get(i);
            if (hit.contains(click.x(), click.y())) {
                hit.action.run();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (mouseX >= this.gridX && mouseX < this.gridX + this.gridW && mouseY >= this.gridY && mouseY < this.gridY + this.gridH) {
            this.scroll = Math.clamp(this.scroll - (int) Math.round(vertical * 36.0), 0,
                    Math.max(0, this.contentHeight - Math.max(1, this.gridH - 8)));
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.isEscape()) {
            this.close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        return true;
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}

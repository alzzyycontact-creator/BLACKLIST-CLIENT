package com.blacklist.gui;

import com.blacklist.render.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Native confirmation semantics and keyboard focus, with the client's own visuals. */
public final class QuitConfirmationScreen extends ConfirmScreen {
    private final Screen parent;
    public QuitConfirmationScreen(Screen parent) {
        super(answer -> {}, Text.literal("Are you sure?"), Text.literal("Quit BlackList Client?"));
        this.parent = parent;
    }
    @Override protected void init() {
        int w = Math.min(320, width - 32), x = (width - w) / 2, y = height / 2 - 74;
        addDrawableChild(new Action(x + 18, y + 103, (w - 44) / 2, "Cancel", "arrow-left", true, () -> client.setScreen(parent)));
        addDrawableChild(new Action(x + 26 + (w - 44) / 2, y + 103, (w - 44) / 2, "Quit Game", "power", false, () -> client.scheduleStop()));
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        // Screen.renderWithTooltip already extracts the shared background.
        // Start foreground after that layer instead of extracting a second backdrop.
        ctx.createNewRootLayer();
        ctx.fill(0, 0, width, height, 0x6505070C);
        int w = Math.min(320, width - 32), x = (width - w) / 2, y = height / 2 - 74;
        GlassUi.shadow(ctx, x, y, w, 148, 14);
        GlassUi.round(ctx, x, y, w, 148, 14, 0xF524252A);
        RoundedUi.rim(ctx, x, y, w, 148, 14, 0x78656670, 0x3033343C);
        GlassUi.round(ctx, x + 18, y + 18, 30, 30, 10, 0xFF34353C);
        UiIcons.draw(ctx, UiIcons.named("power"), x + 25, y + 25, 16, 0xFFDBDAE5);
        FontManager.uiDraw(ctx, "Are you sure?", x + 60, y + 20, 0xFFF4F3F7, FontManager.Role.TITLE);
        FontManager.uiDraw(ctx, "Quit BlackList Client?", x + 60, y + 37, 0xFFADABB8, FontManager.Role.HELP);
        Render2D.rect(ctx, x + 18, y + 64, w - 36, 1, 0xFF383940);
        FontManager.uiDraw(ctx, "You can come back whenever you're ready.", x + 18, y + 79, 0xFFAAA8B5, FontManager.Role.HELP);
        for (var child : children()) if (child instanceof Drawable drawable) drawable.render(ctx, mx, my, delta);
    }
    @Override public void close() { client.setScreen(parent); }
    public static void drawAction(DrawContext ctx, int x, int y, int w, int h, String label, String icon, boolean hover, boolean primary, double opacity) {
        int background = primary ? (hover ? 0xFFE4E1F0 : 0xFFCAC5DD) : (hover ? 0xFF47424C : 0xFF2C2D34);
        GlassUi.round(ctx, x, y, w, h, 7, ColorUtil.alpha(background, opacity));
        RoundedUi.rim(ctx, x, y, w, h, 7, ColorUtil.alpha(hover ? 0xFF87818F : 0xFF50505B, opacity), ColorUtil.alpha(0xFF3D3D47, opacity));
        int ink = ColorUtil.alpha(primary ? 0xFF25232D : 0xFFE7E4EC, opacity);
        int textW = FontManager.uiWidth(label, FontManager.Role.BODY), left = x + (w - textW - 20) / 2;
        UiIcons.draw(ctx, UiIcons.named(icon), left, y + (h - 12) / 2, 12, ink);
        FontManager.uiDraw(ctx, label, left + 20, y + (h - 10) / 2, ink, FontManager.Role.BODY);
    }
    private static final class Action extends ButtonWidget {
        private final String icon; private final boolean primary;
        Action(int x, int y, int w, String text, String icon, boolean primary, Runnable action) {
            super(x, y, w, 28, net.minecraft.text.Text.literal(text), b -> action.run(), DEFAULT_NARRATION_SUPPLIER);
            this.icon = icon; this.primary = primary;
        }
        @Override protected void drawIcon(DrawContext ctx, int mx, int my, float delta) {
            drawAction(ctx, getX(), getY(), getWidth(), getHeight(), getMessage().getString(), icon, isHovered() || isFocused(), primary, 1);
        }
    }
}

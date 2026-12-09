package com.blacklist.gui.menu;

import com.blacklist.control.KeyCodes;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Theme;
import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

/**
 * Radial hold-to-select emote wheel.
 *
 * <p>The Emotes module has always advertised "Hold to open the emote wheel" on its
 * Wheel Key setting, but the wheel screen itself was never part of the recovery
 * source drop: {@code wheelKeyCode()} existed and had no callers, so holding the key
 * did nothing at all. This is that screen. Hold the key with the module enabled and
 * eight slices appear around the crosshair; release over one to play it.</p>
 */
public final class EmoteWheelScreen extends Screen {
    private static final int SLICES = 8;
    private static final double DEAD_ZONE = 24.0;
    private static final double OUTER = 148.0;
    private static final double SLICE_RADIUS = 88.0;
    private static final int ICON = 34;
    private static final double ICON_HALF = ICON / 2.0;

    private final Emotes module;
    private int hovered = -1;

    public EmoteWheelScreen(Emotes module) {
        super(Text.literal("Emotes"));
        this.module = module;
    }

    /** Which slice the point is over: 0 at the top, running clockwise, -1 for none. */
    private int sliceAt(double mouseX, double mouseY) {
        double dx = mouseX - this.width / 2.0;
        double dy = mouseY - this.height / 2.0;
        double radius = Math.sqrt(dx * dx + dy * dy);
        if (radius < DEAD_ZONE || radius > OUTER) {
            return -1;
        }
        double angle = Math.toDegrees(Math.atan2(dx, -dy));
        if (angle < 0.0) {
            angle += 360.0;
        }
        return (int) ((angle + 22.5) / 45.0) % SLICES;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!this.module.isRuntimeActive()) {
            this.dismiss(-1);
            return;
        }
        this.hovered = this.sliceAt(mouseX, mouseY);
        List<String> labels = this.module.slotLabels();
        int cx = this.width / 2;
        int cy = this.height / 2;

        GlassUi.backdrop(context, 0, 0, this.width, this.height);

        for (int i = 0; i < SLICES; ++i) {
            double radians = Math.toRadians(i * 45.0);
            int sx = (int) Math.round(cx + Math.sin(radians) * SLICE_RADIUS);
            int sy = (int) Math.round(cy - Math.cos(radians) * SLICE_RADIUS);
            boolean lit = i == this.hovered;
            int plate = lit ? Theme.HOVER : Theme.PANEL;
            GlassUi.round(context, sx - ICON / 2 - 3, sy - ICON / 2 - 3, ICON + 6, ICON + 6, 7, plate);

            String label = i < labels.size() ? labels.get(i) : EmoteCatalog.EMPTY;
            EmoteCatalog.Entry entry = EmoteCatalog.find(label);
            if (entry != null) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, entry.icon(),
                        sx - ICON / 2, sy - ICON / 2, 0.0f, 0.0f, ICON, ICON,
                        EmoteCatalog.ICON_SIZE, EmoteCatalog.ICON_SIZE,
                        EmoteCatalog.ICON_SIZE, EmoteCatalog.ICON_SIZE);
            }
            if (lit) {
                String shown = entry != null ? label : EmoteCatalog.EMPTY;
                FontManager.uiDraw(context, shown,
                        cx - FontManager.uiWidth(shown, FontManager.Role.HELP) / 2,
                        cy + 14, Theme.TEXT, FontManager.Role.HELP);
            }
        }

        String hint = this.hovered >= 0 ? "Release to play" : "Move onto an emote";
        FontManager.uiDraw(context, hint,
                cx - FontManager.uiWidth(hint, FontManager.Role.HELP) / 2,
                cy + (int) OUTER - 24, Theme.MUTED, FontManager.Role.HELP);
        super.render(context, mouseX, mouseY, delta);
    }

    private void dismiss(int slice) {
        if (this.client != null) {
            this.client.setScreen(null);
        }
        if (slice >= 0 && this.client != null && this.client.player != null) {
            this.module.play(slice);
        }
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.dismiss(this.sliceAt(click.x(), click.y()));
        return true;
    }

    @Override
    public boolean keyReleased(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == this.module.wheelKeyCode()) {
            this.dismiss(this.hovered);
            return true;
        }
        return super.keyReleased(keyInput);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return true;
    }
}

package com.blacklist.gui.menu;

import com.blacklist.control.KeyCodes;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Theme;
import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

/**
 * Hold-to-select radial emote picker.
 *
 * <p>The Emotes module has always described its Wheel Key as "Hold to open the emote
 * wheel", and {@code wheelKeyCode()} exists, but the screen itself was never part of
 * the recovery source drop -- nothing called that method, so holding the key did
 * nothing at all. This is that screen: eight slices appear around the crosshair and
 * releasing the key (or clicking) over one plays it.</p>
 *
 * <p>Slice i is top, then clockwise, matching the slot order the module exposes
 * through {@link Emotes#slotLabels()}.</p>
 */
public final class EmoteWheelScreen extends Screen {
    private static final int SLICES = 8;
    private static final double DEAD_ZONE = 26.0;
    private static final double OUTER = 150.0;
    private static final double RING = 88.0;
    private static final int ICON = 36;
    private static final int HALF = ICON / 2;
    private static final int LIT_SIZE = ICON + 8;

    private final Emotes module;
    private int hovered = -1;

    public EmoteWheelScreen(Emotes module) {
        super(Text.literal("Emotes"));
        this.module = module;
    }

    /** Slice under the pointer: 0 at the top, clockwise, -1 outside the ring. */
    private int sliceAt(double mouseX, double mouseY) {
        double dx = mouseX - this.width / 2.0;
        double dy = mouseY - this.height / 2.0;
        double radius = Math.sqrt(dx * dx + dy * dy);
        if (radius < DEAD_ZONE || radius > OUTER) {
            return -1;
        }
        double degrees = Math.toDegrees(Math.atan2(dx, -dy));
        if (degrees < 0.0) {
            degrees += 360.0;
        }
        return (int) ((degrees + 22.5) / 45.0) % SLICES;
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

        for (int slice = 0; slice < SLICES; ++slice) {
            double radians = Math.toRadians(slice * 45.0);
            int sx = (int) Math.round(cx + Math.sin(radians) * RING);
            int sy = (int) Math.round(cy - Math.cos(radians) * RING);
            boolean lit = slice == this.hovered;
            String label = slice < labels.size() ? labels.get(slice) : EmoteCatalog.EMPTY;
            EmoteCatalog.Entry entry = EmoteCatalog.find(label);

            int plate = lit ? Theme.HOVER : Theme.PANEL;
            int size = lit ? LIT_SIZE : ICON;
            GlassUi.round(context, sx - size / 2, sy - size / 2, size, size, 8, plate);
            if (entry != null) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, entry.icon(),
                        sx - HALF, sy - HALF, 0.0f, 0.0f, ICON, ICON,
                        EmoteCatalog.ICON_SIZE, EmoteCatalog.ICON_SIZE,
                        EmoteCatalog.ICON_SIZE, EmoteCatalog.ICON_SIZE);
            }
            if (lit) {
                String shown = entry != null ? label : EmoteCatalog.EMPTY;
                FontManager.uiDraw(context, shown,
                        cx - FontManager.uiWidth(shown, FontManager.Role.HELP) / 2,
                        cy + 12, Theme.TEXT, FontManager.Role.HELP);
            }
        }

        String hint = this.hovered >= 0 ? "Release to play" : "Point at an emote";
        FontManager.uiDraw(context, hint,
                cx - FontManager.uiWidth(hint, FontManager.Role.HELP) / 2,
                cy + (int) OUTER - 22, Theme.MUTED, FontManager.Role.HELP);
        super.render(context, mouseX, mouseY, delta);
    }

    /** Close the wheel and play the slice under the pointer, if any. */
    private void dismiss(int slice) {
        if (this.client == null) {
            return;
        }
        this.client.setScreen(null);
        if (slice >= 0) {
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

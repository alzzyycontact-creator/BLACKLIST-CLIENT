package com.blacklist.gui;

import com.blacklist.gui.component.Component;
import com.blacklist.gui.menu.KnifePreviewAngles;
import com.blacklist.gui.menu.KnifePreviewPicture;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import net.minecraft.client.gui.DrawContext;

/** Drag or use left/right arrows to examine the selected model from every side. */
final class KnifePreview extends Component {
    private final SwordModels module;
    private final KnifePreviewPicture picture = new KnifePreviewPicture();
    private float yaw = KnifePreviewAngles.initial();
    private double lastX;
    private double pressX;
    private boolean dragging;
    private boolean dragMoved;

    KnifePreview(SwordModels module) { this.module = module; this.height = 115; }

    @Override public void render(DrawContext context, int mouseX, int mouseY) {
        if (!visible) return;
        GlassUi.round(context, x, y, width, height, Theme.RADIUS_MODULE, 0xcc171923);
        RoundedUi.rim(context, x, y, width, height, Theme.RADIUS_MODULE,
                ColorUtil.alpha(Theme.BORDER, .55), ColorUtil.alpha(Theme.BORDER, .55));
        picture.draw(context, x + 4, y + 4, width - 8, height - 25, module.kind(), module.finishIndex(), yaw);
        String hint = FontManager.uiEllipsis("Drag • Click to angle • Arrow keys", Math.max(1, width - 12), FontManager.Role.HELP);
        FontManager.uiDraw(context, hint, x + 6, y + height - 6 - FontManager.Role.HELP.height(), Theme.QUIET, FontManager.Role.HELP);
    }
    @Override public boolean click(double x, double y, int button) {
        if (button != 0 || !contains(x, y)) return false;
        lastX = pressX = x;
        dragging = true;
        dragMoved = false;
        return true;
    }
    @Override public void drag(double x, double y) {
        if (!dragging) return;
        if (Math.abs(x - pressX) > 2.0) dragMoved = true;
        yaw = (float)((yaw + (x - lastX) * .9) % 360);
        lastX = x;
    }
    void smokeInteraction() {
        float before = yaw;
        if (!click(x + 3, y + 3, 0)) throw new IllegalStateException("Knife preview did not accept a drag");
        drag(x + 103, y + 3);
        release();
        if (Math.abs(yaw - before) < 1) throw new IllegalStateException("Knife preview drag did not rotate");
        focused = true;
        float afterDrag = yaw;
        if (!key(262) || yaw == afterDrag) throw new IllegalStateException("Knife preview arrow key did not rotate");
        focused = false;
        yaw = before;
    }
    @Override public void release() {
        if (dragging && !dragMoved) yaw = KnifePreviewAngles.next(yaw);
        dragging = false;
        dragMoved = false;
    }
    @Override public boolean key(int key) {
        if (focused && (key == 262 || key == 263)) { yaw = (yaw + (key == 262 ? 15 : -15)) % 360; return true; }
        return false;
    }
}

package com.blacklist.gui;

import com.blacklist.gui.component.Component;
import com.blacklist.gui.menu.GuiPlayerPreviewPicture;
import com.blacklist.loader.WorldSmoke;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;

/** Live, rotatable 3D character card used by Settings and the Noble bot inspectors. */
final class CharacterPreviewCard extends Component {
    private final GuiPlayerPreviewPicture picture = new GuiPlayerPreviewPicture();
    private final Supplier<String> status;
    private final String title;
    private final String smokeKind;
    private boolean dragging;
    private double lastMouseX;

    CharacterPreviewCard(String title, Supplier<String> status) {
        this(title, status, null);
    }

    CharacterPreviewCard(String title, Supplier<String> status, String smokeKind) {
        this.height = 148;
        this.title = title;
        this.status = status;
        this.smokeKind = smokeKind;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        if (!this.visible || this.width < 40 || this.height < 60) return;
        int accent = Theme.controlAccent(this.x);
        GlassUi.round(context, this.x, this.y, this.width, this.height, Theme.RADIUS_CARD, 0xFF11151A);
        RoundedUi.rim(context, this.x, this.y, this.width, this.height, Theme.RADIUS_CARD,
                ColorUtil.alpha(accent, 90), ColorUtil.alpha(0xFF8A959D, 90));
        FontManager.uiDraw(context, FontManager.uiEllipsis(this.title.toUpperCase(java.util.Locale.ROOT), Math.max(12, this.width - 16), FontManager.Role.HELP),
                this.x + 8, this.y + 7, Theme.MUTED, FontManager.Role.HELP);

        int stageX = this.x + 6;
        int stageY = this.y + 22;
        int stageW = Math.max(20, this.width - 12);
        int stageH = Math.max(30, this.height - 48);
        GlassUi.round(context, stageX, stageY, stageW, stageH, Theme.RADIUS_CONTROL, 0xFF0A0E12);
        this.picture.draw(context, stageX, stageY, stageW, stageH, mouseX, mouseY, accent);

        String detail = this.status == null ? "Drag to rotate" : this.status.get();
        FontManager.uiDraw(context, FontManager.uiEllipsis(detail.isBlank() ? "Drag to rotate" : detail,
                        Math.max(12, this.width - 16), FontManager.Role.HELP),
                this.x + 8, this.y + this.height - 15, Theme.MUTED, FontManager.Role.HELP);
        if (this.smokeKind != null) WorldSmoke.characterPreviewRendered(this.smokeKind);
    }

    @Override
    public boolean click(double mouseX, double mouseY, int button) {
        if (button != 0 || !this.contains(mouseX, mouseY)) return false;
        this.dragging = true;
        this.lastMouseX = mouseX;
        return true;
    }

    @Override
    public void drag(double mouseX, double mouseY) {
        if (!this.dragging) return;
        this.picture.addBodyYaw((float) ((mouseX - this.lastMouseX) * 1.1));
        this.lastMouseX = mouseX;
    }

    @Override
    public void release() {
        this.dragging = false;
    }

    @Override
    public boolean key(int keyCode) {
        if (!this.focused || (keyCode != 262 && keyCode != 263)) return false;
        this.picture.addBodyYaw(keyCode == 262 ? 15.0f : -15.0f);
        return true;
    }
}

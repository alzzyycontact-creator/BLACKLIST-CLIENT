/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.component.Component;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Theme;
import net.minecraft.client.gui.DrawContext;

public final class AppearancePanel
extends Component {
    private final String J;
    private final String i;

    public AppearancePanel(String string, String string2) {
        this.J = string;
        this.i = string2;
        this.enabled = false;
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        if (Theme.workspaceStyle()) {
            GlassUi.card(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, GlassUi.wash(Theme.PANEL, 0.045), 0.6);
            // A hairline border and a short accent rule under the title, the way the
            // reference panel separates its cards without floating them off the page.
            GlassUi.border(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, Theme.BORDER);
            GlassUi.round(drawContext, this.x + 10, this.y + 32, Math.min(24, this.width - 20), 1, 0,
                    Theme.controlAccent(this.x));
        } else {
            GlassUi.material(drawContext, this.x, this.y, this.width, this.height, 6, Theme.PANEL, 0.3);
        }
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.J, this.width - 20, FontManager.Role.MODULE), this.x + 10, this.y + 8, Theme.TEXT, FontManager.Role.MODULE);
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.i, this.width - 20, FontManager.Role.HELP), this.x + 10, this.y + 21, Theme.MUTED, FontManager.Role.HELP);
    }
}


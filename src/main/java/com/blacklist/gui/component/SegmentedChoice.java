/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.component.Component;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.Theme;
import net.minecraft.client.gui.DrawContext;

public final class SegmentedChoice
extends Component {
    private final ModeSetting K;

    public SegmentedChoice(ModeSetting modeSetting) {
        this.K = modeSetting;
        this.height = 20;
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3 = Math.max(1, this.width / this.K.getModes().size());
        for (int i = 0; i < this.K.getModes().size(); ++i) {
            int n4;
            String string = this.K.getModes().get(i);
            boolean bl = this.K.is(string);
            int n5 = this.x + i * n3;
            int n6 = Math.max(1, n3 - 3);
            int n7 = bl ? ModuleRowStyle.readableAccent(Theme.controlAccent(n5), Theme.PANEL | 0xFF000000) : Theme.INPUT | 0xFF000000;
            int n8 = n4 = Theme.workspaceStyle() ? 7 : 5;
            if (bl) {
                GlassUi.glow(drawContext, n5, this.y, n6, this.height, n4, 5.0f, ColorUtil.alpha(n7, 0.22));
            }
            GlassUi.round(drawContext, n5, this.y, n6, this.height, n4, bl ? n7 : GlassUi.wash(n7, 0.055));
            GlassUi.border(drawContext, n5, this.y, n6, this.height, n4, bl ? n7 : Theme.BORDER);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string, n3 - 9, FontManager.Role.HELP), n5 + 4, this.y + 6, ModuleRowStyle.controlInk(n7), FontManager.Role.HELP);
        }
        if (this.focused && this.keyboardFocus) {
            GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, Theme.workspaceStyle() ? 7 : 5);
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (n != 0 || !this.contains(d, d2)) {
            return false;
        }
        int n2 = Math.max(1, this.width / this.K.getModes().size());
        this.K.setValue(this.K.getModes().get(Math.clamp((long)((int)(d - (double)this.x) / n2), 0, this.K.getModes().size() - 1)));
        return true;
    }

    @Override
    public boolean key(int n) {
        if (n != 263 && n != 262 && n != 32 && n != 257) {
            return false;
        }
        int n2 = this.K.getModes().indexOf(this.K.getValue());
        this.K.setValue(this.K.getModes().get(Math.floorMod(n2 + (n == 263 ? -1 : 1), this.K.getModes().size())));
        return true;
    }
}


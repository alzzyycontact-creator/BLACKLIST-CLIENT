/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.component.Component;
import com.blacklist.module.Module;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.Theme;
import net.minecraft.client.gui.DrawContext;

final class ModuleToggle
extends Component {
    private final String e;
    private final Module S;
    private final Animation A;

    ModuleToggle(String string, Module module) {
        this.e = string;
        this.S = module;
        this.height = 26;
        this.A = new Animation(module.isEnabled() ? 1.0 : 0.0);
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        String string = this.e.isEmpty() ? (this.S.isEnabled() ? "Enabled" : "Disabled") : this.e;
        double d = this.A.to(this.S.isEnabled() ? 1.0 : 0.0, 180);
        int n3 = ColorUtil.mix(Theme.QUIET, ModuleRowStyle.readableAccent(Theme.controlAccent(this.x), Theme.SOLID), d);
        FontManager.Role role = FontManager.Role.HELP;
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string, this.width - 38, role), this.x + 4, this.y + (this.height - role.height()) / 2, n3, role);
        GlassUi.toggle(drawContext, this.x + this.width - 28, this.y + (this.height - 13) / 2, d);
        if (this.focused && this.keyboardFocus) {
            GlassUi.focus(drawContext, this.x + this.width - 28, this.y + (this.height - 13) / 2, 24, 13, 6);
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (n != 0 || !this.contains(d, d2)) {
            return false;
        }
        this.c();
        return true;
    }

    @Override
    public boolean key(int n) {
        if (!this.visible || !this.enabled || !this.focused || n != 257 && n != 32) {
            return false;
        }
        this.c();
        return true;
    }

    private void c() {
        this.S.toggle();
        GuiSounds.play(this.S.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
    }
}


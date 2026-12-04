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
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;

public final class ThemeChoice
extends Component {
    private final BooleanSupplier l;
    private final Consumer<Boolean> A;

    public ThemeChoice(BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
        this.l = booleanSupplier;
        this.A = consumer;
        this.height = 52;
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3 = Math.max(1, (this.width - 6) / 2);
        for (int i = 0; i < 2; ++i) {
            boolean bl = i == 0;
            int n4 = this.x + i * (n3 + 6);
            int n5 = bl ? -131587 : -15724526;
            int n6 = bl ? -1776409 : -14408664;
            GlassUi.round(drawContext, n4, this.y, n3, 36, 6, n5);
            GlassUi.border(drawContext, n4, this.y, n3, 36, 6, Theme.BORDER);
            GlassUi.round(drawContext, n4 + 5, this.y + 4, 8, 28, 2, bl ? -723723 : -15132387);
            for (int j = 0; j < 3; ++j) {
                GlassUi.round(drawContext, n4 + 16, this.y + 7 + j * 7, Math.max(1, n3 - 22), 4, 2, n6);
            }
            FontManager.uiDraw(drawContext, bl ? "Light" : "Dark", n4 + 4, this.y + 40, bl == this.l.getAsBoolean() ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
        }
        if (this.focused && this.keyboardFocus) {
            GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, 6);
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (n != 0 || !this.contains(d, d2)) {
            return false;
        }
        this.A.accept(d < (double)this.x + (double)this.width / 2.0);
        return true;
    }

    @Override
    public boolean key(int n) {
        if (n == 263 || n == 262 || n == 32 || n == 257) {
            this.A.accept(n == 263 || n != 262 && !this.l.getAsBoolean());
            return true;
        }
        return false;
    }
}


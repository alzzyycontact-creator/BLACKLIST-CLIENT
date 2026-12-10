/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;

public final class FavoriteControl
extends Component {
    private final BooleanSupplier P;
    private final Runnable J;
    private final Animation R;
    private final Animation S = new Animation(0.0);
    private final Animation Q = new Animation(0.0);
    private long n;
    private Button b;
    private boolean W;

    public FavoriteControl(BooleanSupplier booleanSupplier, Runnable runnable) {
        this.P = booleanSupplier;
        this.J = runnable;
        this.R = new Animation(booleanSupplier.getAsBoolean() ? 1.0 : 0.0);
    }

    public void place(Button button) {
        this.b = button;
        this.bounds(button.x + button.width - 62, button.y + (button.height - 22) / 2, 22);
        this.height = 22;
        this.visible = button.visible;
        this.enabled = button.enabled;
    }

    public void placeLeading(Button button) {
        this.b = button;
        this.W = true;
        this.bounds(button.x + 5, button.y + (button.height - 18) / 2, 18);
        this.height = 18;
        this.visible = button.visible;
        this.enabled = button.enabled;
    }

    public String label() {
        return this.P.getAsBoolean() ? "Remove from favorites" : "Add to favorites";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        if (!this.visible) {
            return;
        }
        double d = this.R.to(this.P.getAsBoolean() ? 1.0 : 0.0, 160);
        double d2 = this.S.to(this.contains(n, n2) || this.focused && this.keyboardFocus ? 1.0 : 0.0, 160);
        double d3 = this.Q.to(System.nanoTime() < this.n ? 1.0 : 0.0, 100);
        ModuleRowStyle moduleRowStyle = this.b == null ? ModuleRowStyle.at(0.0, 0.0, Theme.accent) : this.b.rowStyle();
        float f = this.b == null ? 0.0f : this.b.lift();
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(0.0f, -f);
            if (this.W) {
                int n3 = 10;
                int n4 = this.x + (this.width - n3) / 2;
                int n5 = this.y + (this.height - n3) / 2;
                if (d2 > 0.001 || d3 > 0.001) {
                    RoundedUi.round(drawContext, this.x, this.y, this.width, this.height, (float)this.width / 2.0f, ColorUtil.alpha(Theme.TEXT, d2 * 0.06 + d3 * 0.06));
                }
                UiIcons.draw(drawContext, UiIcons.named("star"), n4, n5, n3, ColorUtil.mix(Theme.QUIET, Theme.TEXT, d2 * 0.7));
                if (d > 0.001) {
                    UiIcons.draw(drawContext, UiIcons.named("star-filled"), n4, n5, n3, ColorUtil.fade(Theme.onColor(this.x, Theme.PANEL), d));
                }
                if (this.focused && this.keyboardFocus) {
                    GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, this.width / 2);
                }
                return;
            }
            if (d2 > 0.001 || d3 > 0.001) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL, ColorUtil.alpha(moduleRowStyle.title(), d2 * 0.07 + d3 * 0.07));
            }
            int n6 = this.x + (this.width - 11) / 2;
            int n7 = this.y + (this.height - 11) / 2;
            int n8 = ColorUtil.mix(moduleRowStyle.subtitle(), moduleRowStyle.title(), d2 * 0.5);
            UiIcons.draw(drawContext, UiIcons.named("star"), n6, n7, 11, n8);
            if (d > 0.001 && ModuleRowStyle.contrast(Theme.accent, moduleRowStyle.background()) < 3.0) {
                UiIcons.draw(drawContext, UiIcons.named("star"), n6 - 1, n7 - 1, 13, n8);
            }
            if (d > 0.001) {
                UiIcons.draw(drawContext, UiIcons.named("star-filled"), n6, n7, 11, ColorUtil.fade(Theme.accent | 0xFF000000, d));
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, 4);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public void tooltip(DrawContext drawContext, int n, int n2) {
        String string = FontManager.uiEllipsis(this.label(), n - 22);
        int n3 = FontManager.uiWidth(string) + 14;
        int n4 = Math.clamp((long)(this.x + this.width / 2 - n3 / 2), 4, Math.max(4, n - n3 - 4));
        int n5 = Math.clamp((long)(this.y - 23), 4, Math.max(4, n2 - 23));
        GlassUi.round(drawContext, n4, n5, n3, 19, 4, Theme.SOLID);
        FontManager.uiDraw(drawContext, string, n4 + 7, n5 + 5, Theme.TEXT);
    }

    private void p() {
        this.n = System.nanoTime() + 110000000L;
        this.J.run();
        GuiSounds.play(GuiSounds.Cue.CLICK);
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (!this.contains(d, d2) || n != 0) {
            return false;
        }
        this.p();
        return true;
    }

    @Override
    public boolean key(int n) {
        if (!this.visible || !this.enabled || !this.focused || n != 257 && n != 32) {
            return false;
        }
        this.p();
        return true;
    }
}


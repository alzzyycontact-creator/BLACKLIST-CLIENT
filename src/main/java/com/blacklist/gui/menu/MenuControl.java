/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;

public final class MenuControl
extends Component {
    public final String label;
    public final String icon;
    private final Runnable Z;
    private final Animation c = new Animation(0.0);
    private final Animation i = new Animation(0.0);
    private final Animation O = new Animation(0.0);
    private final Animation A = new Animation(0.0);
    private MenuMotion.Pose T = new MenuMotion.Pose(1.0, 0.0);
    public boolean liftOnHover;
    public double entranceOffset;
    public Consumer<DrawContext> content;
    public boolean selected;
    public boolean destructive;
    public double opacity = 1.0;
    private long f;

    public MenuControl(String string, String string2, Runnable runnable) {
        this.label = string;
        this.icon = string2;
        this.Z = runnable;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        double d = 0.0d;
        double d2 = 0.0d;
        if (!this.visible) {
            return;
        }
        boolean bl = MenuServices.preferences().motion;
        double d3 = bl ? this.c.to(this.contains(n, n2) || this.focused && this.keyboardFocus ? 1.0 : 0.0, 140) : (d2 = this.contains(n, n2) || this.focused && this.keyboardFocus ? 1.0 : 0.0);
        double d4 = bl ? this.i.to(System.nanoTime() < this.f ? 1.0 : 0.0, 90) : (d = 0.0);
        double d5 = bl ? this.O.to(this.selected ? 1.0 : 0.0, 220) : (this.selected ? 1.0 : 0.0);
        this.T = MenuMotion.control(d2, d, this.entranceOffset, bl, this.liftOnHover);
        int n3 = this.destructive ? -24915 : Theme.TEXT;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)this.x + (float)this.width / 2.0f, (float)((double)this.y + (double)this.height / 2.0 + this.T.offsetY()));
            drawContext.getMatrices().scale((float)this.T.scale(), (float)this.T.scale());
            drawContext.getMatrices().translate((float)(-this.x) - (float)this.width / 2.0f, (float)(-this.y) - (float)this.height / 2.0f);
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, 5, ColorUtil.fade(ColorUtil.mix(-987684056, ColorUtil.alpha(this.destructive ? -24915 : Theme.accent, 0.45), Math.max(d5 * 0.55, d2 * 0.6 + d * 0.2)), this.opacity));
            if (this.focused && this.keyboardFocus) {
                GlassUi.border(drawContext, this.x, this.y, this.width, this.height, ColorUtil.fade(Theme.accent, this.opacity));
            }
            if (this.content != null) {
                this.content.accept(drawContext);
            } else if (!this.icon.isEmpty()) {
                UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + (this.width - 14) / 2, this.y + (this.height - 14) / 2, 14, ColorUtil.fade(this.enabled ? n3 : Theme.QUIET, this.opacity));
            } else {
                FontManager.centered(drawContext, FontManager.ellipsis(this.label, this.width - 12), this.x + this.width / 2, this.y + (this.height - 9) / 2, ColorUtil.fade(this.enabled ? n3 : Theme.QUIET, this.opacity));
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    @Override
    public boolean contains(double d, double d2) {
        return super.contains(this.T.localX(d, (double)this.x + (double)this.width / 2.0), this.T.localY(d2, (double)this.y + (double)this.height / 2.0));
    }

    public void tooltip(DrawContext drawContext, int n, int n2, int n3, int n4) {
        double d;
        boolean bl;
        if (!this.visible) {
            return;
        }
        boolean bl2 = MenuServices.preferences().motion;
        boolean bl3 = bl = this.contains(n, n2) || this.focused && this.keyboardFocus;
        double d2 = bl2 ? this.A.to(bl ? 1.0 : 0.0, bl ? 160 : 100) : (d = bl ? 1.0 : 0.0);
        if (d < 0.01) {
            return;
        }
        String string = FontManager.ellipsis(this.label, n3 - 20);
        int n5 = FontManager.width(string) + 14;
        int n6 = Math.clamp((long)(this.x + this.width / 2 - n5 / 2), 4, Math.max(4, n3 - n5 - 4));
        int n7 = Math.clamp((long)(this.y - 23 + (int)Math.round(this.T.offsetY() + (1.0 - d) * 4.0)), 4, Math.max(4, n4 - 24));
        GlassUi.round(drawContext, n6, n7, n5, 19, 4, ColorUtil.fade(-283567328, d));
        FontManager.draw(drawContext, string, n6 + 7, n7 + 5, ColorUtil.fade(Theme.TEXT, d));
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (!this.contains(d, d2) || n != 0) {
            return false;
        }
        this.f = System.nanoTime() + 90000000L;
        this.Z.run();
        return true;
    }

    @Override
    public boolean key(int n) {
        if (!this.visible || !this.enabled || !this.focused || n != 257 && n != 32) {
            return false;
        }
        this.f = System.nanoTime() + 90000000L;
        this.Z.run();
        return true;
    }
}


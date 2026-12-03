/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.ComponentScreen;
import com.blacklist.gui.menu.DashboardScreen;
import com.blacklist.gui.menu.MenuControl;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public abstract class MenuPanelScreen
extends ComponentScreen
implements DashboardScreen {
    protected final Screen parent;
    protected int left;
    protected int top;
    protected int panelWidth;
    protected int panelHeight;
    private final Animation r = new Animation(0.0);
    private boolean N;
    private boolean d;
    private long G;
    private double f = 1.0;
    private double b;
    private double Y = 1.0;

    protected MenuPanelScreen(String string, Screen screen) {
        super(string);
        this.parent = screen;
    }

    @Override
    public boolean dimAtmosphere() {
        return true;
    }

    protected MenuControl button(String string, Runnable runnable, int n, int n2, int n3) {
        MenuControl menuControl = new MenuControl(string, "", runnable);
        menuControl.bounds(n, n2, n3);
        menuControl.height = 24;
        this.controls.add(menuControl);
        return menuControl;
    }

    protected void frame(int n, int n2) {
        this.panelWidth = Math.min(n, this.width - 24);
        this.panelHeight = Math.min(n2, this.height - 24);
        this.left = (this.width - this.panelWidth) / 2;
        this.top = (this.height - this.panelHeight) / 2;
    }

    protected void drawFrame(DrawContext drawContext) {
        double d;
        if (!this.N) {
            this.N = true;
            this.r.reset(0.0);
        }
        double d2 = d = MenuServices.preferences().motion ? this.r.to(1.0, 260) : 1.0;
        if (this.d) {
            d = this.Y * (1.0 - Animation.Ease.CUBIC_IN.apply((double)(System.nanoTime() - this.G) / 1.6E8));
        }
        this.f = d;
        this.b = MenuServices.preferences().motion ? (1.0 - d) * 12.0 : 0.0;
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().translate(0.0f, (float)this.b);
        GlassUi.shadow(drawContext, this.left, this.top, this.panelWidth, this.panelHeight);
        GlassUi.round(drawContext, this.left, this.top, this.panelWidth, this.panelHeight, 7, ColorUtil.fade(-451076058, d));
    }

    protected void drawControls(DrawContext drawContext, int n, int n2) {
        for (Component component : this.controls) {
            if (!component.visible) continue;
            if (component instanceof MenuControl) {
                MenuControl menuControl = (MenuControl)component;
                menuControl.opacity = this.f;
            }
            if (this.d) {
                component.enabled = false;
            }
            component.render(drawContext, n, n2);
        }
    }

    public void close() {
        if (this.d) {
            return;
        }
        if (!MenuServices.preferences().motion) {
            this.client.setScreen(this.parent);
            return;
        }
        this.d = true;
        this.Y = this.f;
        this.G = System.nanoTime();
        for (Component component : this.controls) {
            component.enabled = false;
        }
    }

    public void tick() {
        if (this.d && System.nanoTime() - this.G >= 160000000L) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        return !this.N || this.f <= 0.15 || this.d || super.keyPressed(keyInput);
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        return !this.N || this.f <= 0.15 || this.d || super.charTyped(charInput);
    }

    private Click c(Click click) {
        return new Click(click.comp_4798(), click.comp_4799() - this.b, click.comp_4800());
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        return !this.N || this.f <= 0.15 || this.d || super.mouseClicked(this.c(click), bl);
    }

    @Override
    public boolean mouseDragged(Click click, double d, double d2) {
        return this.d || super.mouseDragged(this.c(click), d, d2);
    }

    @Override
    public boolean mouseReleased(Click click) {
        return super.mouseReleased(this.c(click));
    }

    protected int panelMouseY(int n) {
        return (int)Math.round((double)n - this.b);
    }

    protected double panelMouseY(double d) {
        return d - this.b;
    }

    protected void endFrame(DrawContext drawContext) {
        drawContext.getMatrices().popMatrix();
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        return this.d;
    }

    protected boolean closing() {
        return this.d;
    }

    protected double panelOpacity() {
        return this.f;
    }
}


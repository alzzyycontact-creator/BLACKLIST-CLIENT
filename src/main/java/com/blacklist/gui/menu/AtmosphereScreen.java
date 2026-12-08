/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui.menu;

import com.blacklist.config.MenuPreferences;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.menu.AtmosphereLayout;
import com.blacklist.gui.menu.AtmosphereSelection;
import com.blacklist.gui.menu.MenuAtmosphere;
import com.blacklist.gui.menu.MenuControl;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPanelScreen;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuBackground;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class AtmosphereScreen
extends MenuPanelScreen {
    private final AtmosphereSelection K;
    private final Animation M;
    private final Animation[] V = new Animation[]{new Animation(0.0), new Animation(0.0), new Animation(0.0)};
    private final double[] W = new double[3];
    private String O = "";
    private long l;
    private long n;
    private MenuControl x;
    private MenuControl E;
    private MenuControl u;
    private AtmosphereLayout R;
    private final MenuControl[] H = new MenuControl[3];

    public AtmosphereScreen(Screen screen) {
        super("Menu atmosphere", screen);
        this.K = new AtmosphereSelection(MenuServices.preferences().background);
        this.M = new Animation(this.K.focused().ordinal());
    }

    @Override
    public MenuAtmosphere atmosphere() {
        return this.K.focused();
    }

    protected void init() {
        this.resetControls();
        this.R = AtmosphereLayout.calculate(this.width, this.height);
        this.frame(this.R.width(), this.R.height());
        this.n = System.nanoTime();
        for (int i = 0; i < this.H.length; ++i) {
            int n = i;
            MenuAtmosphere menuAtmosphere = MenuAtmosphere.values()[i];
            MainMenuLayout.Box box = this.R.card(i);
            MenuControl menuControl = this.H[i] = this.button(menuAtmosphere.title, () -> this.K.select(n), box.x(), box.y(), box.width());
            menuControl.height = box.height();
            menuControl.liftOnHover = true;
            menuControl.content = drawContext -> this.W((DrawContext)drawContext, n, menuAtmosphere);
        }
        this.x = this.button("\u2039", () -> this.K.move(-1), this.left + 16, this.R.statusY() - 3, 24);
        this.E = this.button("\u203a", () -> this.K.move(1), this.left + this.panelWidth - 40, this.R.statusY() - 3, 24);
        this.E.height = 20;
        this.x.height = 20;
        this.u = this.e("", this::E, this.R.motion());
        this.e("Back", this::close, this.R.back());
        this.e("Apply", this::Y, this.R.apply());
        this.u.content = drawContext -> FontManager.centered(drawContext, FontManager.ellipsis("Motion: " + (this.g() ? "On" : "Reduced"), this.u.width - 12), this.u.x + this.u.width / 2, this.u.y + 8, ColorUtil.fade(Theme.TEXT, this.u.opacity));
    }

    private MenuControl e(String string, Runnable runnable, MainMenuLayout.Box box) {
        MenuControl menuControl = this.button(string, runnable, box.x(), box.y(), box.width());
        menuControl.liftOnHover = true;
        return menuControl;
    }

    private boolean g() {
        return MenuServices.preferences().motion;
    }

    private void E() {
        MenuPreferences menuPreferences = MenuServices.preferences();
        boolean bl = menuPreferences.motion = !menuPreferences.motion;
        if (!MenuServices.savePreferences()) {
            menuPreferences.motion = !menuPreferences.motion;
            this.O = "Could not save motion preference.";
        }
    }

    private void W(DrawContext drawContext, int n, MenuAtmosphere menuAtmosphere) {
        MenuControl menuControl = this.H[n];
        double d = this.g() ? this.V[n].to(menuControl.selected ? 1.0 : 0.0, 280) : (menuControl.selected ? 1.0 : 0.0);
        int n2 = menuControl.height - 28;
        MenuBackground.drawTheme(drawContext, menuAtmosphere, menuControl.x + 3, menuControl.y + 3, menuControl.width - 6, n2, menuControl.opacity, false);
        FontManager.centered(drawContext, FontManager.ellipsis(menuAtmosphere.title, menuControl.width - 12), menuControl.x + menuControl.width / 2, menuControl.y + menuControl.height - 17, ColorUtil.fade(Theme.TEXT, menuControl.opacity));
        if (menuAtmosphere == this.K.applied() && n2 >= 24) {
            GlassUi.round(drawContext, menuControl.x + 7, menuControl.y + 7, 38, 16, 3, ColorUtil.fade(-535485155, menuControl.opacity));
            FontManager.draw(drawContext, "Saved", menuControl.x + 12, menuControl.y + 11, ColorUtil.fade(-7873104, menuControl.opacity));
        }
        if (d > 0.01) {
            int n3 = Math.max(1, (int)((double)(menuControl.width - 16) * d));
            GlassUi.round(drawContext, menuControl.x + (menuControl.width - n3) / 2, menuControl.y + menuControl.height - 3, n3, 2, 1, ColorUtil.fade(Theme.accent, d * menuControl.opacity));
        }
    }

    private void Y() {
        MenuPreferences menuPreferences = MenuServices.preferences();
        MenuAtmosphere menuAtmosphere = menuPreferences.background;
        boolean bl = menuPreferences.cinematicMenu;
        menuPreferences.background = this.K.apply();
        menuPreferences.cinematicMenu = false;
        if (!MenuServices.savePreferences()) {
            menuPreferences.background = menuAtmosphere;
            menuPreferences.cinematicMenu = bl;
            this.O = "Could not save background.";
            return;
        }
        BlacklistLog.info("Menu", "Applied atmosphere {}", menuPreferences.background.title);
        this.close();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        this.drawFrame(drawContext);
        n2 = this.panelMouseY(n2);
        try {
            boolean bl = this.g();
            double d = (double)(System.nanoTime() - this.n) / 1000000.0;
            double d2 = this.panelOpacity();
            FontManager.centered(drawContext, "Menu atmosphere", this.width / 2, this.top + 16, ColorUtil.fade(Theme.TEXT, d2));
            if (this.panelHeight >= 220) {
                FontManager.centered(drawContext, "Preview a scene, then apply it.", this.width / 2, this.top + 35, ColorUtil.fade(Theme.MUTED, d2));
            }
            for (int i = 0; i < this.H.length; ++i) {
                MenuControl menuControl = this.H[i];
                this.W[i] = MenuMotion.reveal(d, 60 + i * 65, 380.0, bl);
                menuControl.selected = i == this.K.focused().ordinal();
                menuControl.entranceOffset = (1.0 - this.W[i]) * 7.0;
                menuControl.enabled = !this.closing() && this.W[i] > 0.85;
            }
            this.x.enabled = !this.closing() && this.K.focused().ordinal() > 0;
            this.E.enabled = !this.closing() && this.K.focused().ordinal() < 2;
            String string = this.O.isEmpty() ? "Saved: " + this.K.applied().title : this.O;
            FontManager.centered(drawContext, FontManager.ellipsis(string, this.panelWidth - 104), this.width / 2, this.R.statusY(), ColorUtil.fade(this.O.isEmpty() ? Theme.MUTED : -24915, d2));
            double d3 = bl ? this.M.to(this.K.focused().ordinal(), 320) : (double)this.K.focused().ordinal();
            for (int i = 0; i < 3; ++i) {
                Render2D.circle(drawContext, this.width / 2 + (i - 1) * 10, this.R.statusY() + 16, 1, ColorUtil.fade(Theme.QUIET, d2));
            }
            Render2D.circle(drawContext, this.width / 2 + (int)Math.round((d3 - 1.0) * 10.0), this.R.statusY() + 16, 2, ColorUtil.fade(Theme.accent, d2));
            this.drawControls(drawContext, n, n2);
        }
        finally {
            this.endFrame(drawContext);
        }
    }

    @Override
    protected void drawControls(DrawContext drawContext, int n, int n2) {
        for (Component component : this.controls) {
            MenuControl menuControl = (MenuControl)component;
            double d = 1.0;
            for (int i = 0; i < this.H.length; ++i) {
                if (menuControl != this.H[i]) continue;
                d = this.W[i];
            }
            menuControl.opacity = this.panelOpacity() * d;
            if (this.closing()) {
                menuControl.enabled = false;
            }
            menuControl.render(drawContext, n, n2);
        }
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (this.closing() || this.panelOpacity() <= 0.15) {
            return true;
        }
        long l = System.nanoTime();
        if (d4 != 0.0 && l - this.l >= 150000000L) {
            this.l = l;
            this.K.move(d4 > 0.0 ? -1 : 1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (this.closing() || this.panelOpacity() <= 0.15) {
            return true;
        }
        if (KeyCodes.key(keyInput) == 263 || KeyCodes.key(keyInput) == 262) {
            this.K.move(KeyCodes.key(keyInput) == 263 ? -1 : 1);
            return true;
        }
        return super.keyPressed(keyInput);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public final class HudChatPanel {
    public static final float SCALE = 0.86f;
    private final List<Component> T = new ArrayList<Component>();
    private final Runnable B;
    private final Runnable w;
    private HudPlacement.Bounds E;
    private HudOverlay.Element D;
    private Component I;
    private boolean x;
    private double H;
    private double Q;
    private int S;
    private final Animation h = new Animation(0.0);

    public HudChatPanel(Runnable runnable, Runnable runnable2) {
        this.B = runnable;
        this.w = runnable2;
    }

    public boolean open() {
        return this.E != null;
    }

    public HudPlacement.Bounds bounds() {
        return this.E == null ? null : new HudPlacement.Bounds(this.E.x(), this.E.y(), (int)Math.ceil((float)this.E.width() * 0.86f), (int)Math.ceil((float)this.E.height() * 0.86f));
    }

    private double b(double d) {
        return (double)this.E.x() + (d - (double)this.E.x()) / (double)0.86f;
    }

    private double c(double d) {
        return (double)this.E.y() + (d - (double)this.E.y()) / (double)0.86f;
    }

    public void discard() {
        this.T.clear();
        this.E = null;
        this.I = null;
        this.x = false;
        this.S = 0;
    }

    public void close() {
        if (!this.open()) {
            return;
        }
        for (Component component : this.T) {
            component.blur();
        }
        this.T.clear();
        this.E = null;
        this.I = null;
        this.x = false;
        this.S = 0;
        this.w.run();
    }

    public void elements(int n, int n2, int n3, int n4) {
        this.close();
        this.D = null;
        for (HudOverlay.Element element : HudOverlay.toggleable()) {
            Button button = new Button(HudOverlay.label(element.id), () -> {
                boolean bl = !HudOverlay.gameplayVisible(element);
                HudOverlay.setVisible(element, bl);
                this.B.run();
                this.w.run();
                GuiSounds.play(bl ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
            });
            button.sound = null;
            button.height = 22;
            this.T.add(button);
        }
        this.L(n, n2, 220, n3, n4);
    }

    public void settings(HudOverlay.Element element, int n, int n2, int n3, int n4) {
        this.close();
        this.D = element;
        NumberSetting numberSetting = new NumberSetting("Widget Size", "Scale this HUD widget", element.requestedScale(), 0.2, 4.0, 0.02);
        numberSetting.onChange(d -> {
            element.resize((double)d);
            this.B.run();
        });
        this.T.add(new SettingControl(numberSetting, true));
        for (Setting<?> object2 : HudOverlay.appearance(element)) {
            this.T.add(new SettingControl(object2, true));
        }
        Button button = new Button("Hide widget", () -> {
            element.hide(true);
            this.B.run();
            this.close();
        });
        Button button2 = new Button("Reset placement", () -> {
            element.resetPlacement();
            this.B.run();
            this.w.run();
        });
        this.T.add(button);
        this.T.add(button2);
        this.L(n, n2, 252, n3, n4);
        GuiSounds.play(GuiSounds.Cue.SETTINGS_OPEN);
    }

    private void L(int n, int n2, int n3, int n4, int n5) {
        n3 = Math.max(1, Math.min(n3, (int)((float)(n4 - 10) / 0.86f)));
        int n6 = Math.max(1, Math.min((int)((float)(n5 - 10) / 0.86f), 46 + this.T.stream().mapToInt(component -> component.height + 2).sum()));
        this.E = new HudPlacement.Bounds(HudPlacement.clamp(n, (int)Math.ceil((float)n3 * 0.86f), n4), HudPlacement.clamp(n2, (int)Math.ceil((float)n6 * 0.86f), n5), n3, n6);
        this.S = 0;
        this.h.reset(0.0);
        this.h.to(1.0, 300);
        this.S();
    }

    private void S() {
        int n = this.E.y() + 39 - this.S;
        for (Component component : this.T) {
            component.bounds(this.E.x() + 10, n, Math.max(1, this.E.width() - 20));
            if (component instanceof Button && this.D == null) {
                component.height = 22;
            }
            if (component instanceof SettingControl) {
                SettingControl settingControl = (SettingControl)component;
                settingControl.popupBounds(this.E.y() + 39, this.E.y() + this.E.height() - 7);
            }
            n += component.height + 2;
        }
    }

    private boolean t(double d, double d2) {
        return this.E.contains(d, d2, 0) && d2 >= (double)(this.E.y() + 39) && d2 < (double)(this.E.y() + this.E.height() - 7);
    }

    public boolean click(double d, double d2, int n, int n2, int n3) {
        if (!this.open()) {
            return false;
        }
        this.S();
        double d3 = this.b(d);
        double d4 = this.c(d2);
        if (!this.E.contains(d3, d4, 0)) {
            this.close();
            return false;
        }
        if (d4 < (double)(this.E.y() + 34)) {
            if (d3 >= (double)(this.E.x() + this.E.width() - 24)) {
                GuiSounds.play(GuiSounds.Cue.SETTINGS_CLOSE);
                this.close();
            } else if (n == 0) {
                this.x = true;
                this.H = d - (double)this.E.x();
                this.Q = d2 - (double)this.E.y();
            }
            return true;
        }
        for (Component component : this.T) {
            Object object;
            if (!(component instanceof SettingControl) || !((SettingControl)(object = (SettingControl)component)).popupOpen()) continue;
            if (((SettingControl)object).popupContains(d3, d4)) {
                ((SettingControl)object).popupClick(d3, d4, n);
                this.I = component;
                this.B.run();
                return true;
            }
            ((SettingControl)object).closePopup();
        }
        if (!this.t(d3, d4)) {
            return true;
        }
        for (int i = 0; i < this.T.size(); ++i) {
            Component component;
            component = this.T.get(i);
            if (component.y < this.E.y() + 39 || component.y + component.height > this.E.y() + this.E.height() - 7 || !component.contains(d3, d4)) continue;
            if (this.D == null && n == 1) {
                this.settings(HudOverlay.toggleable().get(i), (int)d, (int)d2, n2, n3);
                return true;
            }
            for (Component component2 : this.T) {
                if (component2 == component) continue;
                component2.blur();
            }
            if (component.click(d3, d4, n)) {
                this.I = component;
                this.B.run();
            }
            return true;
        }
        return true;
    }

    public boolean drag(double d, double d2, int n, int n2) {
        if (!this.open()) {
            return false;
        }
        if (this.x) {
            HudPlacement.Bounds bounds = this.bounds();
            this.E = new HudPlacement.Bounds(HudPlacement.clamp((int)Math.round(d - this.H), bounds.width(), n), HudPlacement.clamp((int)Math.round(d2 - this.Q), bounds.height(), n2), this.E.width(), this.E.height());
            this.S();
            return true;
        }
        if (this.I != null) {
            this.I.drag(this.b(d), this.c(d2));
            this.B.run();
            return true;
        }
        return false;
    }

    public boolean release() {
        boolean bl = this.x || this.I != null;
        this.x = false;
        if (this.I != null) {
            this.I.release();
            this.I = null;
            this.w.run();
        }
        return bl;
    }

    public boolean key(int n) {
        for (Component component : this.T) {
            SettingControl settingControl;
            if (!(component instanceof SettingControl) || !(settingControl = (SettingControl)component).textFocus()) continue;
            boolean bl = settingControl.key(n);
            this.B.run();
            return bl;
        }
        return false;
    }

    public boolean character(int n) {
        for (Component component : this.T) {
            SettingControl settingControl;
            if (!(component instanceof SettingControl) || !(settingControl = (SettingControl)component).textFocus()) continue;
            settingControl.character(n);
            return true;
        }
        return false;
    }

    public boolean scroll(double d, double d2, double d3) {
        double d4;
        if (!this.open()) {
            return false;
        }
        double d5 = this.b(d);
        if (!this.E.contains(d5, d4 = this.c(d2), 0)) {
            return false;
        }
        for (Component component2 : this.T) {
            SettingControl settingControl;
            if (!(component2 instanceof SettingControl) || !(settingControl = (SettingControl)component2).popupContains(d5, d4)) continue;
            settingControl.popupScroll(d3);
            return true;
        }
        int n = this.T.stream().mapToInt(component -> component.height + 2).sum();
        this.S = Math.clamp((long)(this.S - (int)Math.round(d3 * 22.0)), 0, Math.max(0, n - this.E.height() + 46));
        this.S();
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2) {
        if (!this.open()) {
            return;
        }
        this.S();
        int n3 = (int)Math.floor(this.b(n));
        int n4 = (int)Math.floor(this.c(n2));
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().translate((float)this.E.x(), (float)this.E.y()).scale(0.86f).translate((float)(-this.E.x()), (float)(-this.E.y()));
        try (UiOpacity uiOpacity = UiOpacity.push(this.h.value());){
            Component component;
            Render2D.rounded(drawContext, this.E.x() - 3, this.E.y() - 3, this.E.width() + 6, this.E.height() + 6, 13.0f, 0x5F000000);
            Render2D.rounded(drawContext, this.E.x(), this.E.y(), this.E.width(), this.E.height(), 10.0f, -183957239);
            BlacklistHud.text(drawContext, this.D == null ? "HUD Elements" : HudOverlay.label(this.D.id), this.E.x() + 12, HudText.centered(this.E.y(), 32.0, 13.0), 13.0, -1250068);
            UiIcons.draw(drawContext, UiIcons.named("x"), this.E.x() + this.E.width() - 20, this.E.y() + 12, 12, -5592406);
            Render2D.rect(drawContext, this.E.x() + 2, this.E.y() + 32, this.E.width() - 4, 1, 675036230);
            drawContext.enableScissor(this.E.x(), this.E.y() + 39, this.E.x() + this.E.width(), this.E.y() + this.E.height() - 7);
            try {
                for (int i = 0; i < this.T.size(); ++i) {
                    Component component2 = this.T.get(i);
                    if (component2.y + component2.height < this.E.y() + 39 || component2.y >= this.E.y() + this.E.height() - 7) continue;
                    if (this.D == null && component2 instanceof Button) {
                        component = (Button)component2;
                        ((Button)component).quiet = true;
                        ((Button)component).selected = HudOverlay.gameplayVisible(HudOverlay.toggleable().get(i));
                        ((Button)component).moduleActive = ((Button)component).selected;
                    }
                    component2.render(drawContext, this.t(n3, n4) ? n3 : -1, n4);
                }
            }
            finally {
                drawContext.disableScissor();
            }
            for (Component component2 : this.T) {
                if (!(component2 instanceof SettingControl) || !(component = (SettingControl)component2).popupOpen()) continue;
                component.renderPopup(drawContext, n3, n4);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }
}


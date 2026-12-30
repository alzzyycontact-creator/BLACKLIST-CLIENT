/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.control.InputBinding;
import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.UiServices;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import java.awt.Color;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class SettingControl
extends Component {
    private final Setting<?> i;
    private final boolean m;
    private boolean n;
    private boolean b;
    private boolean o;
    private boolean D;
    private boolean O;
    private boolean w;
    private boolean t;
    private boolean T;
    private static final long I = 300000000L;
    private long p;
    private Module F;
    private boolean g;
    private String U = "";
    private long j;
    private long s;
    private String e;
    private final Animation S = new Animation(0.0);
    private final Animation a = new Animation(0.0);
    private final Animation Q = new Animation(0.0);
    private final Animation u;
    private final Animation h;
    private final Animation c;
    private static final int r = 20;
    private static final int k = 4;
    private static final int M = 72;
    private int z = 1;
    private int E = -1;
    private int V;
    // HSV must survive achromatic RGB values (black/white have no recoverable hue).
    private float colorHue, colorSaturation;
    private int colorObserved;
    private boolean colorInitialized;
    public boolean appearanceNumberNamed(String name) { return this.i instanceof NumberSetting && this.i.getName().equals(name); }
    public boolean appearanceModeNamed(String name) { return this.i instanceof ModeSetting && this.i.getName().equals(name); }
    public double appearanceNumberValue() { return ((NumberSetting)this.i).getValue(); }
    public int appearanceSliderX(double fraction) { return this.B() + (int)Math.round(this.k() * fraction); }
    public int appearanceSliderY() { return this.v(); }
    public boolean appearanceThemeSelector() { return i instanceof ModeSetting && i.getName().equals("BlackList theme"); }
    public boolean smokeMenuSelector() { return i instanceof ModeSetting && i.getName().equals("Menu"); }
    public int smokeOptionX() { return Z + P / 2; }
    public int smokeOptionY(int index) { return C + n() + (index - Y) * U() + U() / 2; }
    public boolean smokeColorPrimary() { return i instanceof ColorSetting && i.getName().equals("Primary"); }
    public int smokePopupX(double fraction) { return Z + 20 + (int)((P - 28) * fraction); }
    public int smokePopupY(int row) { return C + 11 + row * 18; }
    public int smokeColor() { return (Integer)i.getValue(); }
    public void smokeRestoreColor(int value) { ((ColorSetting)i).setValue(value); colorInitialized = false; }
    private int Z;
    private int C;
    private int P;
    private int q;
    private int Y;
    private int R;
    private int J;
    private final TextField G;
    private final TextField v;
    private boolean X;
    private List<String> f = List.of();
    private int d;

    public SettingControl(Setting<?> setting) {
        this(setting, false);
    }

    public SettingControl(Setting<?> setting, boolean bl) {
        double d;
        Setting setting2;
        this.m = bl;
        this.i = setting;
        TextField textField = this.G = setting instanceof ModeSetting && ((ModeSetting)(setting2 = (ModeSetting)setting)).isSearchable() ? new TextField("Search options...", string -> this.C(), 96) : null;
        if (setting instanceof StringSetting stringSetting) {
            this.v = new TextField(stringSetting.getPlaceholder(), string -> {}, 128).onSubmit(this::r);
        } else {
            this.v = null;
        }
        if (setting instanceof ModeSetting) {
            setting2 = (ModeSetting)setting;
            this.f = ((ModeSetting)setting2).getVisibleModes();
        }
        this.u = new Animation(setting instanceof BooleanSetting && (Boolean)(setting2 = (BooleanSetting)setting).getValue() != false ? 1 : 0);
        if (setting instanceof NumberSetting) {
            setting2 = (NumberSetting)setting;
            d = ((NumberSetting)setting2).getPercent();
        } else {
            d = 0.0;
        }
        this.h = new Animation(d);
        this.c = new Animation(this.w() != null ? this.w().getPercent() : 0.0);
        this.height = this.g() > 0 ? this.g() + 6 : (this.d() ? 38 : 26);
    }

    public SettingControl stacked() {
        if (this.i instanceof NumberSetting && this.g() == 0) {
            this.b = true;
            this.E = -1;
            this.height = 38;
        }
        return this;
    }

    public boolean settingVisible() {
        return this.m || this.i.isVisible();
    }

    public static SettingControl chip(Setting<?> setting) {
        if (!(setting instanceof BooleanSetting)) {
            throw new IllegalArgumentException("Toggle chips require boolean settings");
        }
        SettingControl settingControl = new SettingControl(setting);
        settingControl.n = true;
        settingControl.height = 24;
        return settingControl;
    }

    public boolean isChip() {
        return this.n;
    }

    public int chipWidth() {
        String string = this.l();
        return FontManager.uiWidth(this.i.getDisplayName()) + 20 + (string == null ? 0 : SettingControl.e(string) + 4);
    }

    public String description() {
        if (this.y() == null) {
            return this.i.getDescription();
        }
        int n = this.t();
        String string = this.i instanceof BooleanSetting ? "toggle" : "cycle";
        String string2 = n == -1 ? "Middle click to bind a key or mouse button that " + string + "s this." : "Shortcut: " + InputBinding.name(n) + ". Middle click to change, then Escape/Delete to clear.";
        return this.i.getDescription() + " " + string2;
    }

    private Module y() {
        if (!this.g) {
            this.g = true;
            this.F = UiServices.settingOwner(this.i);
        }
        return this.F;
    }

    private int t() {
        Module module = this.y();
        return UiServices.shortcut(module, this.i);
    }

    private void c(int n) {
        Module module = this.y();
        if (UiServices.setShortcut(module, this.i, n)) {
            GuiSounds.play(GuiSounds.Cue.CLICK);
        }
    }

    private String l() {
        if (this.w) {
            return "Press key\u2026";
        }
        int n = this.t();
        return n == -1 ? null : InputBinding.name(n);
    }

    private static int e(String string) {
        return FontManager.uiWidth(string, FontManager.Role.HELP) + 8;
    }

    private void Y(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        String string = this.l();
        if (string == null) {
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.i.getDisplayName(), n), n2, n3, n4);
            return;
        }
        int n6 = Math.min(SettingControl.e(string), Math.max(1, n / 2));
        String string2 = FontManager.uiEllipsis(this.i.getDisplayName(), Math.max(1, n - n6 - 4));
        FontManager.uiDraw(drawContext, string2, n2, n3, n4);
        int n7 = n2 + FontManager.uiWidth(string2) + 4;
        GlassUi.round(drawContext, n7, n3 - 2, n6, 13, 3, ColorUtil.alpha(n4, 0.08));
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string, n6 - 8, FontManager.Role.HELP), n7 + 4, n3, this.w ? n5 : ColorUtil.alpha(n4, 0.7), FontManager.Role.HELP);
    }

    public boolean popupOpen() {
        return this.o && this.visible;
    }

    public void closePopup() {
        this.o = false;
        this.D = false;
        this.a.reset(0.0);
        if (this.G != null) {
            this.G.blur();
        }
    }

    private int n() {
        return this.G == null ? 0 : Math.min(24, this.q);
    }

    private int N() {
        return Math.max(0, (this.q - this.n()) / this.U());
    }

    private int g() {
        int n;
        Setting<?> setting = this.i;
        if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            n = modeSetting.previewSize();
        } else {
            n = 0;
        }
        return n;
    }

    private int U() {
        return this.g() > 0 ? 30 : 20;
    }

    private void C() {
        this.f = ((ModeSetting)this.i).searchModes(this.G.value);
        this.d = 0;
        this.Y = 0;
        this.popupBounds(this.R, this.J);
    }

    private int O() {
        return Math.min(148, this.width / 2 - 4);
    }

    private int A() {
        return this.x + this.width - this.O() - 4;
    }

    private int m() {
        return Math.max(this.O() - 20 - 4, Math.min(this.O(), 72));
    }

    private int T() {
        return this.P() - 4 - this.m();
    }

    private int P() {
        return this.x + this.width - 4 - 20;
    }

    private boolean v(double d, double d2) {
        return this.i instanceof KeybindSetting && Render2D.contains(d, d2, this.P(), this.y + 2, 20, 20);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean d() {
        Setting<?> setting = this.i;
        if (!(setting instanceof NumberSetting)) return false;
        NumberSetting numberSetting = (NumberSetting)setting;
        if (this.b) return true;
        if (numberSetting.hasDecimalUnit()) return true;
        if (numberSetting.rangeUpper() == null) return false;
        return true;
    }

    private int B() {
        return this.d() ? this.x + 6 : this.A();
    }

    private int v() {
        return this.d() ? this.y + 29 : this.y + 11;
    }

    private int k() {
        return Math.max(1, this.d() ? this.width - 12 : this.O() - this.Y() - 14);
    }

    private NumberSetting w() {
        NumberSetting numberSetting;
        Setting<?> setting = this.i;
        if (setting instanceof NumberSetting) {
            NumberSetting numberSetting2 = (NumberSetting)setting;
            numberSetting = numberSetting2.rangeUpper();
        } else {
            numberSetting = null;
        }
        return numberSetting;
    }

    private int Y() {
        if (!this.d()) {
            return 44;
        }
        if (MinecraftClient.getInstance() == null) {
            return 44;
        }
        if (this.E < 0) {
            this.E = Math.clamp((long)(FontManager.uiWidth(((NumberSetting)this.i).getWidestDisplayValue()) + 10), 44, 96);
        }
        return this.E;
    }

    private int h() {
        return this.x + this.width - 4 - this.Y();
    }

    private String S() {
        Setting setting = this.i;
        if (setting instanceof NumberSetting) {
            long l;
            NumberSetting numberSetting = (NumberSetting)setting;
            setting = numberSetting.rangeUpper();
            long l2 = Double.doubleToLongBits((Double)numberSetting.getValue());
            long l3 = l = setting == null ? 0L : Double.doubleToLongBits((Double)setting.getValue());
            if (this.e == null || this.j != l2 || this.s != l) {
                this.e = numberSetting.hasDecimalUnit() || setting != null || numberSetting.isCompactAmount() ? numberSetting.getDisplayValue() : BigDecimal.valueOf((Double)numberSetting.getValue()).stripTrailingZeros().toPlainString();
                this.j = l2;
                this.s = l;
            }
            return this.e;
        }
        setting = this.i;
        if (setting instanceof KeybindSetting) {
            KeybindSetting keybindSetting = (KeybindSetting)setting;
            return InputBinding.name((Integer)keybindSetting.getValue());
        }
        setting = this.i;
        if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            return modeSetting.getModeLabel((String)modeSetting.getValue());
        }
        return this.i.getValueAsString();
    }

    public void popupBounds(int n, int n2) {
        Setting<?> setting;
        if (this.G == null && (setting = this.i) instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            this.f = modeSetting.getVisibleModes();
        }
        this.R = n;
        this.J = n2;
        this.Z = this.i instanceof ModeSetting ? this.A() : this.x;
        int n3 = this.P = this.i instanceof ModeSetting ? this.O() : this.width;
        int n4 = this.i instanceof ModeSetting ? (this.G == null ? 0 : 24) + Math.max(1, Math.min(8, this.f.size())) * this.U() : 80;
        this.q = Math.min(n4, Math.max(0, n2 - n));
        int n5 = (int)Math.round((1.0 - UiServices.animateControl(this.a, this.o ? 1.0 : 0.0, 160)) * 4.0);
        this.C = Math.clamp((long)(this.y + this.height + n5), n, Math.max(n, n2 - this.q));
        if (this.i instanceof ModeSetting) {
            this.Y = Math.clamp((long)this.Y, 0, Math.max(0, this.f.size() - Math.max(1, this.N())));
        }
        if (this.G != null) {
            this.G.x = this.Z + 3;
            this.G.y = this.C + 2;
            this.G.width = Math.max(1, this.P - 6);
            this.G.height = Math.max(0, this.n() - 4);
        }
    }

    public boolean popupContains(double d, double d2) {
        return this.popupOpen() && Render2D.contains(d, d2, this.Z, this.C, this.P, this.q);
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3;
        Setting<?> setting;
        int n4;
        int n5;
        Setting<?> setting2;
        if (!this.visible) {
            return;
        }
        boolean bl = this.contains(n, n2);
        double d = UiServices.animateControl(this.S, bl || this.focused ? 1.0 : 0.0, 150);
        int n6 = ModuleRowStyle.readableAccent(Theme.controlAccent(this.x), Theme.SOLID);
        if (this.n && (setting2 = this.i) instanceof BooleanSetting) {
            int n7;
            BooleanSetting booleanSetting = (BooleanSetting)setting2;
            double d2 = UiServices.animateControl(this.u, (Boolean)booleanSetting.getValue() != false ? 1.0 : 0.0, 150);
            int n8 = ModuleRowStyle.readableAccent(Theme.controlAccent(this.x), Theme.PANEL | 0xFF000000);
            int n9 = ColorUtil.mix(Theme.INPUT | 0xFF000000, Theme.HOVER | 0xFF000000, d);
            int n10 = ColorUtil.mix(n9, n8, d2);
            int n11 = n7 = Theme.workspaceStyle() ? this.height / 2 : 7;
            if (d2 > 0.01) {
                GlassUi.glow(drawContext, this.x, this.y, this.width, this.height, n7, 5.0f, ColorUtil.alpha(n8, 0.22 * d2));
            }
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n7, ColorUtil.mix(GlassUi.wash(n9, 0.055 + 0.03 * d), n8, d2));
            GlassUi.border(drawContext, this.x, this.y, this.width, this.height, n7, ColorUtil.mix(Theme.BORDER, n8, d2));
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n7);
            }
            this.Y(drawContext, this.width - 16, this.x + 8, this.y + (this.height - 9) / 2, ModuleRowStyle.controlInk(n10), n6);
            return;
        }
        if (d > 0.001 && Theme.workspaceStyle()) {
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL + 1, ColorUtil.alpha(Theme.TEXT, 0.028 * d));
        }
        int n12 = (n5 = this.g()) > 0 ? n5 + 8 : 0;
        int n13 = n4 = n5 > 0 ? this.y + (this.height - 26) / 2 : this.y;
        if (n5 > 0 && (setting = this.i) instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            modeSetting.drawPreview(drawContext, (String)modeSetting.getValue(), this.x + 4, this.y + 3, n5);
        }
        int n14 = n3 = this.i instanceof KeybindSetting ? this.A() - this.T() : 0;
        this.Y(drawContext, this.i instanceof BooleanSetting ? this.width - 42 : (this.d() ? this.width - this.Y() - 16 : this.width / 2 - 12 - n12 - n3), this.x + 4 + n12, n4 + 7, Theme.TEXT, n6);
        boolean bl2 = this.focused && this.keyboardFocus;
        Setting<?> setting3 = this.i;
        if (setting3 instanceof BooleanSetting) {
            BooleanSetting booleanSetting = (BooleanSetting)setting3;
            if (bl2) {
                GlassUi.focus(drawContext, this.x + this.width - 28, this.y + 6, 24, 13, 6);
            }
            GlassUi.toggle(drawContext, this.x + this.width - 28, this.y + 6, UiServices.animateControl(this.u, (Boolean)booleanSetting.getValue() != false ? 1.0 : 0.0, 180));
        } else {
            setting3 = this.i;
            if (setting3 instanceof NumberSetting) {
                NumberSetting numberSetting = (NumberSetting)setting3;
                GlassUi.input(drawContext, this.h(), this.y + 3, this.Y(), 20, this.t || bl2 ? 1.0 : d * 0.3);
                String label = FontManager.uiEllipsis((String)(this.t ? this.U + "_" : this.S()), this.Y() - 10);
                FontManager.uiDraw(drawContext, label, this.h() + this.Y() - 6 - FontManager.uiWidth(label), this.y + 7, this.t ? Theme.TEXT : ColorUtil.mix(Theme.MUTED, Theme.TEXT, d));
                if (this.D) {
                    this.h.reset(numberSetting.getPercent());
                }
                double d3 = UiServices.animateControl(this.h, numberSetting.getPercent(), 160);
                NumberSetting numberSetting2 = this.w();
                if (Theme.workspaceStyle()) {
                    double d4 = -1.0;
                    if (numberSetting2 != null) {
                        if (this.D) {
                            this.c.reset(numberSetting2.getPercent());
                        }
                        d4 = UiServices.animateControl(this.c, numberSetting2.getPercent(), 160);
                    }
                    this.B(drawContext, d3, d4, Math.max(d, this.D ? 1.0 : 0.0), n6);
                    return;
                }
                GlassUi.round(drawContext, this.B(), this.v() + 1, this.k(), 2, 1, Theme.BORDER);
                if (numberSetting2 == null) {
                    GlassUi.round(drawContext, this.B(), this.v() + 1, (int)((double)this.k() * d3), 2, 1, n6);
                    SettingControl.v(drawContext, this.B() + (int)((double)this.k() * d3), this.v() + 2, d);
                } else {
                    if (this.D) {
                        this.c.reset(numberSetting2.getPercent());
                    }
                    double d5 = UiServices.animateControl(this.c, numberSetting2.getPercent(), 160);
                    int n15 = (int)((double)this.k() * d3);
                    int n16 = (int)((double)this.k() * d5);
                    GlassUi.round(drawContext, this.B() + n15, this.v() + 1, Math.max(0, n16 - n15), 2, 1, n6);
                    SettingControl.v(drawContext, this.B() + n15, this.v() + 2, d);
                    SettingControl.v(drawContext, this.B() + n16, this.v() + 2, d);
                }
            } else {
                int n17 = this.i instanceof KeybindSetting ? this.T() : this.A();
                int n18 = this.i instanceof KeybindSetting ? this.m() : this.O();
                GlassUi.input(drawContext, n17, n4 + 2, n18, 20, this.o || this.O || bl2 ? 1.0 : d * 0.3);
                if (this.i instanceof StringSetting) {
                    this.v.bounds(n17, this.y + 2, n18);
                    this.v.height = 20;
                    if (!this.X) {
                        this.v.value = this.S();
                    }
                    this.v.render(drawContext, n, n2);
                } else {
                    Setting<?> setting4 = this.i;
                    if (setting4 instanceof ColorSetting) {
                        ColorSetting colorSetting = (ColorSetting)setting4;
                        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(String.format("#%08X", colorSetting.getValue()), n18 - 28), n17 + 6, this.y + 6, Theme.MUTED);
                        GlassUi.round(drawContext, this.x + this.width - 23, this.y + 6, 14, 12, 3, (Integer)colorSetting.getValue());
                        RoundedUi.rim(drawContext, this.x + this.width - 23, this.y + 6, 14.0f, 12.0f, 3.0f, ColorUtil.fade(Theme.EDGE, 2.0), ColorUtil.fade(Theme.EDGE_LOW, 2.5));
                    } else {
                        int n19;
                        Object object = this.i;
                        if (object instanceof ModeSetting) {
                            ModeSetting modeSetting = (ModeSetting)object;
                            n19 = SettingControl.j(drawContext, modeSetting, (String)modeSetting.getValue(), n17 + 6, n4 + 4);
                        } else {
                            n19 = 0;
                        }
                        int n20 = n19;
                        boolean bl3 = this.i instanceof KeybindSetting keybind && keybind.getValue() < 0;
                        Setting<?> setting5 = this.i;
                        object = setting5 instanceof KeybindSetting keybind && keybind.acceptsPrimaryButtons() ? "Press or click\u2026" : "Press key\u2026";
                        int n21 = (this.i instanceof KeybindSetting ? n18 - 12 : n18 - 22) - n20;
                        FontManager.uiDraw(drawContext, FontManager.uiEllipsis((String)(this.O ? object : this.S()), n21), n17 + 6 + n20, n4 + 6, this.O ? n6 : (bl3 ? Theme.MUTED : Theme.TEXT));
                        if (this.i instanceof ModeSetting) {
                            UiIcons.draw(drawContext, this.o ? UiIcons.CHEVRON_UP : UiIcons.CHEVRON_DOWN, this.x + this.width - 20, n4 + 5, 14, Theme.MUTED);
                        }
                        if (this.i instanceof KeybindSetting) {
                            this.o(drawContext, n, n2, !bl3, d);
                        }
                    }
                }
            }
        }
    }

    private void o(DrawContext drawContext, int n, int n2, boolean bl, double d) {
        int n3 = this.P();
        int n4 = this.y + 2;
        double d2 = UiServices.animateControl(this.Q, bl && this.v(n, n2) ? 1.0 : 0.0, 160);
        GlassUi.input(drawContext, n3, n4, 20, 20, bl ? Math.max(d * 0.3, d2 * 0.6) : 0.0);
        int n5 = bl ? ColorUtil.mix(Theme.MUTED, Theme.TEXT, d2) : ColorUtil.alpha(Theme.MUTED, 0.35);
        UiIcons.draw(drawContext, UiIcons.named("x"), n3 + 4, n4 + 4, 12, n5);
    }

    private void B(DrawContext drawContext, double d, double d2, double d3, int n) {
        switch (Theme.look().slider()) {
            case "Minimal": 
            case "Classic": {
                this.b(drawContext, d, d2, d3, n, Theme.look().slider().equals("Classic"));
                return;
            }
        }
        float f = this.v() + 2;
        float f2 = this.k();
        float f3 = this.B();
        float f4 = 6.0f + (float)d3;
        float f5 = f4 / 2.0f;
        float f6 = f - f5;
        boolean bl = d2 >= 0.0;
        RoundedUi.round(drawContext, f3, f6, f2, f4, f5, ColorUtil.alpha(Theme.TEXT, 0.1));
        RoundedUi.rim(drawContext, f3, f6, f2, f4, f5, ColorUtil.alpha(Theme.BORDER, 0.5), ColorUtil.alpha(Theme.BORDER, 0.5));
        float f7 = bl ? (float)((double)f2 * Math.min(d, d2)) : 0.0f;
        float f8 = (float)((double)f2 * (bl ? Math.max(d, d2) : d));
        float f9 = f3 + Math.max(0.0f, Math.min(f7 - f5, f2 - f4));
        float f10 = f3 + Math.min(f2, Math.max(f8 + f5, f7 + f4));
        float f11 = Math.max(f4, f10 - f9);
        int n2 = ColorUtil.mix(n, Theme.secondary | 0xFF000000, 0.6);
        if (d3 > 0.01) {
            GlassUi.glow(drawContext, f9, f6, f11, f4, f5, 5.0f, ColorUtil.alpha(n, 0.35 * d3));
        }
        RoundedUi.horizontalGradient(drawContext, f9, f6, f11, f4, f5, n2, n);
        RoundedUi.gradient(drawContext, f9, f6, f11, f4 / 2.0f, f5, 0x38FFFFFF, 0xFFFFFF);
        float f12 = f4 - 2.5f;
        if (bl) {
            SettingControl.r(drawContext, f9 + f5, f, f12, this.D && this.z == 1 ? 1.0 : 0.0, n);
            SettingControl.r(drawContext, f9 + f11 - f5, f, f12, this.D && this.z == 2 ? 1.0 : 0.0, n);
        } else {
            SettingControl.r(drawContext, f9 + f11 - f5, f, f12, this.D ? 1.0 : 0.0, n);
        }
    }

    private void b(DrawContext drawContext, double d, double d2, double d3, int n, boolean bl) {
        float f = this.v() + 2;
        float f2 = this.k();
        float f3 = this.B();
        float f4 = bl ? 4.0f : 2.5f + (float)d3;
        float f5 = f - f4 / 2.0f;
        boolean bl2 = d2 >= 0.0;
        RoundedUi.round(drawContext, f3, f5, f2, f4, f4 / 2.0f, ColorUtil.alpha(Theme.TEXT, bl ? 0.14 : 0.16));
        float f6 = bl2 ? (float)((double)f2 * Math.min(d, d2)) : 0.0f;
        float f7 = (float)((double)f2 * (bl2 ? Math.max(d, d2) : d));
        float f8 = Math.max(f4, f7 - f6);
        if (bl) {
            if (d3 > 0.01) {
                GlassUi.glow(drawContext, f3 + f6, f5, f8, f4, f4 / 2.0f, 5.0f, ColorUtil.alpha(n, 0.4 * d3));
            }
            RoundedUi.horizontalGradient(drawContext, f3 + f6, f5, f8, f4, f4 / 2.0f, ColorUtil.mix(n, Theme.secondary | 0xFF000000, 0.6), n);
        } else {
            RoundedUi.round(drawContext, f3 + f6, f5, f8, f4, f4 / 2.0f, n);
        }
        float f9 = (float)(bl ? 7 : 6) + 2.0f * (float)d3;
        if (bl2) {
            SettingControl.Y(drawContext, f3 + f6, f, f9, n, bl);
        }
        SettingControl.Y(drawContext, f3 + f7, f, f9, n, bl);
    }

    private static void Y(DrawContext drawContext, float f, float f2, float f3, int n, boolean bl) {
        float f4 = f - f3 / 2.0f;
        float f5 = f2 - f3 / 2.0f;
        RoundedUi.glow(drawContext, f4, f5, f3, f3, f3 / 2.0f, 1.5f, 0x40000000, 0x50000000);
        RoundedUi.round(drawContext, f4, f5, f3, f3, f3 / 2.0f, bl ? -1 : Theme.SOLID | 0xFF000000);
        RoundedUi.ring(drawContext, f4, f5, f3, f3, f3 / 2.0f, n);
    }

    private static void r(DrawContext drawContext, float f, float f2, float f3, double d, int n) {
        float f4 = f - f3 / 2.0f;
        float f5 = f2 - f3 / 2.0f;
        RoundedUi.glow(drawContext, f4, f5, f3, f3, f3 / 2.0f, 1.5f, 0x46000000, 0x52000000);
        if (d > 0.01) {
            GlassUi.glow(drawContext, f4, f5, f3, f3, f3 / 2.0f, 5.0f, ColorUtil.alpha(n, 0.45 * d));
        }
        RoundedUi.round(drawContext, f4, f5, f3, f3, f3 / 2.0f, -1);
    }

    private static void v(DrawContext drawContext, int n, int n2, double d) {
        int n3 = 8 + (int)Math.round(d);
        RoundedUi.round(drawContext, n - n3 / 2 - 1, n2 - n3 / 2 - 1, n3 + 2, n3 + 2, (float)n3 / 2.0f + 1.0f, 0x33000000);
        RoundedUi.round(drawContext, n - n3 / 2, n2 - n3 / 2, n3, n3, (float)n3 / 2.0f, -723722);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderPopup(DrawContext drawContext, int n, int n2) {
        if (!this.popupOpen()) {
            return;
        }
        try (UiOpacity uiOpacity = UiOpacity.push(UiServices.animateControl(this.a, 1.0, 160));){
            boolean bl = Theme.workspaceStyle();
            if (bl) {
                GlassUi.card(drawContext, this.Z, this.C, this.P, this.q, Theme.RADIUS_CARD, Theme.ELEVATED, 1.0);
            } else {
                GlassUi.shadow(drawContext, this.Z, this.C, this.P, this.q);
                GlassUi.material(drawContext, this.Z, this.C, this.P, this.q, Theme.RADIUS_CONTROL, Theme.ELEVATED, 1.0);
            }
            drawContext.enableScissor(this.Z, this.C, this.Z + this.P, this.C + this.q);
            try {
                Setting<?> setting = this.i;
                if (setting instanceof ModeSetting) {
                    ModeSetting modeSetting = (ModeSetting)setting;
                    if (this.G != null) {
                        this.G.render(drawContext, n, n2);
                    }
                    int n3 = this.C + this.n();
                    int n4 = Math.min(this.f.size() - this.Y, this.N());
                    int n5 = this.U();
                    if (this.f.isEmpty() && this.N() > 0) {
                        FontManager.uiDraw(drawContext, "No matching blocks", this.Z + 8, n3 + 6, Theme.MUTED);
                    }
                    for (int i = 0; i < n4; ++i) {
                        int n6;
                        boolean bl2;
                        String string = this.f.get(i + this.Y);
                        int n7 = n3 + i * n5;
                        boolean bl3 = Render2D.contains(n, n2, this.Z, n7, this.P, n5);
                        boolean bl4 = modeSetting.is(string);
                        boolean bl5 = bl2 = bl3 || this.G != null && this.d == i + this.Y;
                        if (bl && bl4) {
                            GlassUi.round(drawContext, this.Z + 2, n7 + 1, this.P - 4, n5 - 2, Theme.RADIUS_CONTROL, Theme.accentSoft(this.Z, bl2 ? 1.3 : 1.0));
                        } else if (bl2 || bl4) {
                            GlassUi.round(drawContext, this.Z + 2, n7 + 1, this.P - 4, n5 - 2, Theme.RADIUS_CONTROL, bl ? ColorUtil.alpha(Theme.TEXT, 0.08) : Theme.HOVER);
                        }
                        if (modeSetting.previewSize() > 0) {
                            modeSetting.drawPreview(drawContext, string, this.Z + 5, n7 + 3, n5 - 6);
                            n6 = n5 - 4;
                        } else {
                            n6 = SettingControl.j(drawContext, modeSetting, string, this.Z + 8, n7 + 2);
                        }
                        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(modeSetting.getModeLabel(string), this.P - 16 - n6), this.Z + 8 + n6, n7 + (n5 - 8) / 2, bl4 || bl3 ? Theme.TEXT : ColorUtil.mix(Theme.MUTED, Theme.TEXT, 0.5));
                    }
                    GlassUi.scrollbar(drawContext, this.Z + this.P - 3, n3, this.N() * n5, this.f.size() * n5, this.Y * n5);
                } else {
                    setting = this.i;
                    if (setting instanceof ColorSetting) {
                        ColorSetting colorSetting = (ColorSetting)setting;
                        float[] hsv = this.colorHsv((Integer)colorSetting.getValue());
                        String[] stringArray = new String[]{"H", "S", "V", "A"};
                        int n8 = Math.max(1, this.P - 28);
                        for (int i = 0; i < 4; ++i) {
                            int n9 = this.C + 6 + i * 18;
                            FontManager.uiDraw(drawContext, stringArray[i], this.Z + 5, n9, Theme.MUTED);
                            for (int j = 0; j < n8; j += 3) {
                                float f = (float)j / (float)n8;
                                int n10 = switch (i) {
                                    case 0 -> ColorUtil.hsv(f, 1.0f, 1.0f);
                                    case 1 -> ColorUtil.hsv((float)hsv[0], f, (float)hsv[2]);
                                    case 2 -> ColorUtil.hsv((float)hsv[0], (float)hsv[1], f);
                                    default -> ColorUtil.mix(Theme.BACKGROUND, (Integer)colorSetting.getValue() | 0xFF000000, f);
                                };
                                Render2D.rect(drawContext, this.Z + 20 + j, n9, Math.min(3, n8 - j), 10, n10);
                            }
                            float object = i < 3 ? hsv[i] : (float)((Integer)colorSetting.getValue() >>> 24) / 255.0f;
                            Render2D.outline(drawContext, this.Z + 19 + (int)(object * (float)n8), n9 - 1, 3, 12, Theme.TEXT);
                        }
                    }
                }
            }
            finally {
                drawContext.disableScissor();
            }
            if (!bl) {
                RoundedUi.rim(drawContext, this.Z, this.C, this.P, this.q, Theme.RADIUS_CONTROL, ColorUtil.fade(Theme.EDGE, 1.5), ColorUtil.fade(Theme.EDGE_LOW, 1.5));
            }
        }
    }

    private static int j(DrawContext drawContext, ModeSetting modeSetting, String string, int n, int n2) {
        int n3 = modeSetting.drawModeIcon(drawContext, string, n, n2);
        if (n3 > 0) {
            return n3;
        }
        ItemStack itemStack = modeSetting.getModeIcon(string);
        if (itemStack.isEmpty()) {
            return 0;
        }
        drawContext.drawItem(itemStack, n, n2);
        return 18;
    }

    public boolean popupClick(double d, double d2, int n) {
        if (!this.popupContains(d, d2)) {
            return false;
        }
        if (n != 0) {
            return true;
        }
        Setting<?> setting = this.i;
        if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            if (this.G != null && d2 < (double)(this.C + this.n())) {
                this.G.click(d, d2, n);
                return true;
            }
            int n2 = (int)(d2 - (double)this.C - (double)this.n()) / this.U();
            if (n2 < 0 || n2 >= this.N() || n2 + this.Y >= this.f.size()) {
                return true;
            }
            this.d(modeSetting, this.f.get(n2 + this.Y));
            this.closePopup();
            GuiSounds.play(GuiSounds.Cue.CLICK);
        } else if (this.i instanceof ColorSetting) {
            this.V = Math.clamp((long)((int)(d2 - (double)this.C - 6.0) / 18), 0, 3);
            this.D = true;
            this.drag(d, d2);
        }
        return true;
    }

    private void d(ModeSetting modeSetting, String string) {
        UiServices.setMode(modeSetting, string);
    }

    public void popupScroll(double d) {
        if (this.i instanceof ModeSetting) {
            this.Y -= (int)d;
            this.popupBounds(this.R, this.J);
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        Setting setting;
        NumberSetting numberSetting;
        if (!this.contains(d, d2)) {
            return false;
        }
        this.focused = true;
        if (n == 0 && this.v(d, d2) && this.i instanceof KeybindSetting keybindSetting) {
            this.O = false;
            if ((Integer)keybindSetting.getValue() != -1) {
                keybindSetting.setValue(-1);
                GuiSounds.play(GuiSounds.Cue.CLICK);
            }
            return true;
        }
        if (this.O && (n == 0 || n == 1) && this.i instanceof KeybindSetting keybindSetting && keybindSetting.acceptsPrimaryButtons()) {
            if (System.nanoTime() - this.p < 300000000L) {
                return true;
            }
            keybindSetting.setValue(InputBinding.mouse(n));
            this.O = false;
            GuiSounds.play(GuiSounds.Cue.CLICK);
            return true;
        }
        if (n == 2 && this.y() != null && !this.w) {
            this.t = false;
            this.X = false;
            this.O = false;
            this.closePopup();
            if (this.v != null) {
                this.v.blur();
            }
            this.w = true;
            GuiSounds.play(GuiSounds.Cue.CLICK);
            return true;
        }
        if (n == 1) {
            this.t = false;
            this.X = false;
            this.O = false;
            this.w = false;
            if (this.v != null) {
                this.v.blur();
            }
            if (this.i instanceof ModeSetting modeSetting) {
                this.d(modeSetting, modeSetting.getDefaultValue());
            } else {
                this.i.reset();
            }
            if (this.w() != null) {
                this.w().reset();
            }
            GuiSounds.play(GuiSounds.Cue.CLICK);
            return true;
        }
        if (n != 0) {
            return false;
        }
        if (this.w) {
            this.w = false;
            return true;
        }
        Setting<?> setting2 = this.i;
        if (setting2 instanceof BooleanSetting) {
            setting = (BooleanSetting)setting2;
            ((BooleanSetting)setting).toggle();
            GuiSounds.play((Boolean)setting.getValue() != false ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
        } else {
            setting2 = this.i;
            if (setting2 instanceof NumberSetting) {
                numberSetting = (NumberSetting)setting2;
                if (this.w() != null) {
                    if (d2 >= (double)(this.y + 22)) {
                        double d3 = this.Q(d);
                        this.z = Math.abs(d3 - (Double)numberSetting.getValue()) > Math.abs(d3 - (Double)this.w().getValue()) ? 2 : 1;
                        this.D = true;
                        this.drag(d, d2);
                    }
                } else if (this.d() ? d2 < (double)(this.y + 24) && d >= (double)(this.h() - 4) : d >= (double)(this.h() - 4)) {
                    this.U = numberSetting.getEditValueAsString();
                    this.t = true;
                    this.T = true;
                } else if (this.d() ? d2 >= (double)(this.y + 22) : d >= (double)(this.A() - 4)) {
                    this.X();
                    this.D = true;
                    this.drag(d, d2);
                }
            } else {
                setting2 = this.i;
                if (setting2 instanceof ModeSetting) {
                    ModeSetting modeSetting = (ModeSetting)setting2;
                    this.o = !this.o;
                    GuiSounds.play(this.o ? GuiSounds.Cue.SETTINGS_OPEN : GuiSounds.Cue.SETTINGS_CLOSE);
                    if (this.G != null) {
                        this.G.value = "";
                        this.G.focused = this.o;
                    }
                    this.f = modeSetting.getVisibleModes();
                    this.d = Math.max(0, this.f.indexOf(modeSetting.getValue()));
                    this.Y = Math.max(0, this.d - 2);
                    this.popupBounds(this.R, this.J);
                } else if (this.i instanceof ColorSetting) {
                    this.o = !this.o;
                    GuiSounds.play(this.o ? GuiSounds.Cue.SETTINGS_OPEN : GuiSounds.Cue.SETTINGS_CLOSE);
                } else if (this.i instanceof StringSetting) {
                    this.v.bounds(this.A(), this.y + 2, this.O());
                    this.v.height = 20;
                    this.v.value = this.S();
                    this.X = true;
                    this.v.click(this.A() + 2, this.y + 4, 0);
                    this.v.selectContents();
                } else if (this.i instanceof KeybindSetting) {
                    this.O = true;
                    this.p = System.nanoTime();
                    GuiSounds.play(GuiSounds.Cue.CLICK);
                }
            }
        }
        return true;
    }

    @Override
    public void drag(double d, double d2) {
        Setting setting;
        Setting<?> setting2;
        if (!this.D) {
            return;
        }
        if (this.w() != null) {
            if (this.y(this.Q(d))) {
                GuiSounds.play(GuiSounds.Cue.SLIDER);
            }
        } else {
            setting2 = this.i;
            if (setting2 instanceof NumberSetting) {
                setting = (NumberSetting)setting2;
                double d3 = (Double)setting.getValue();
                ((NumberSetting)setting).setFromPercent((d - (double)this.B()) / (double)this.k());
                if (d3 != (Double)setting.getValue()) {
                    GuiSounds.play(GuiSounds.Cue.SLIDER);
                }
            }
        }
        if ((setting2 = this.i) instanceof ColorSetting) {
            setting = (ColorSetting)setting2;
            double d4 = Math.clamp((d - (double)this.Z - 20.0) / (double)Math.max(1, this.P - 28), 0.0, 1.0);
            int n = (Integer)setting.getValue();
            float[] fArray = this.colorHsv(n);
            if (this.V < 3) {
                fArray[this.V] = (float)d4;
            }
            int n2 = this.V == 3 ? (int)(d4 * 255.0) : n >>> 24;
            colorHue = fArray[0];
            colorSaturation = fArray[1];
            int next = ColorUtil.hsv(fArray[0], fArray[1], fArray[2]) & 0xFFFFFF | n2 << 24;
            colorObserved = next;
            setting.setValue(next);
            if (n != (Integer)setting.getValue()) {
                GuiSounds.play(GuiSounds.Cue.SLIDER);
            }
        }
    }

    private float[] colorHsv(int color) {
        float[] hsv = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
        if (!colorInitialized || color != colorObserved) {
            if (!colorInitialized || hsv[1] > 0.0001f) colorHue = hsv[0];
            if (!colorInitialized || hsv[2] > 0.0001f) colorSaturation = hsv[1];
            colorObserved = color;
            colorInitialized = true;
        }
        hsv[0] = colorHue;
        hsv[1] = colorSaturation;
        return hsv;
    }

    private double Q(double d) {
        NumberSetting numberSetting = (NumberSetting)this.i;
        return numberSetting.getMin() + Math.clamp((d - (double)this.B()) / (double)this.k(), 0.0, 1.0) * (numberSetting.getMax() - numberSetting.getMin());
    }

    private boolean y(double d) {
        NumberSetting numberSetting = (NumberSetting)this.i;
        NumberSetting numberSetting2 = this.w();
        double d2 = (Double)numberSetting.getValue();
        double d3 = (Double)numberSetting2.getValue();
        if (this.z == 1) {
            numberSetting.setValue(Math.min(d, (Double)numberSetting2.getValue()));
        } else {
            numberSetting2.setValue(Math.max(d, (Double)numberSetting.getValue()));
        }
        return d2 != (Double)numberSetting.getValue() || d3 != (Double)numberSetting2.getValue();
    }

    private void X() {
        if (!this.t) {
            return;
        }
        try {
            ((NumberSetting)this.i).setFromEditString(this.U);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        this.t = false;
    }

    private void r() {
        Setting<?> setting;
        if (!this.X || !((setting = this.i) instanceof StringSetting)) {
            return;
        }
        StringSetting stringSetting = (StringSetting)setting;
        try {
            stringSetting.setValue(this.v.value);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        this.X = false;
        this.v.blur();
    }

    @Override
    public void release() {
        this.D = false;
    }

    @Override
    public void blur() {
        super.blur();
        this.O = false;
        this.w = false;
        this.closePopup();
        this.X();
        this.r();
    }

    public boolean textFocus() {
        return this.focused && (this.t || this.X || this.O || this.w || this.o && this.G != null);
    }

    @Override
    public boolean captureMouse(int n) {
        Setting<?> setting;
        if (!this.focused || !InputBinding.capturable(n)) {
            return false;
        }
        int n2 = InputBinding.mouse(n);
        if (this.O && (setting = this.i) instanceof KeybindSetting) {
            KeybindSetting keybindSetting = (KeybindSetting)setting;
            keybindSetting.setValue(n2);
            this.O = false;
            GuiSounds.play(GuiSounds.Cue.CLICK);
            return true;
        }
        if (this.w) {
            this.w = false;
            this.c(n2);
            return true;
        }
        return false;
    }

    @Override
    public boolean character(int n) {
        NumberSetting numberSetting;
        boolean bl;
        if (this.focused && this.X) {
            return this.v.character(n);
        }
        if (this.focused && this.o && this.G != null) {
            return this.G.character(n);
        }
        Setting<?> setting = this.i;
        boolean bl2 = bl = setting instanceof NumberSetting && (numberSetting = (NumberSetting)setting).isCompactAmount() && "kKmMbBtT,$".indexOf(n) >= 0;
        if (!this.focused || !this.t || "0123456789.-+eE".indexOf(n) < 0 && !bl) {
            return false;
        }
        if (this.T) {
            this.U = "";
            this.T = false;
        }
        if (this.U.length() < 24) {
            this.U = this.U + (char)n;
            GuiSounds.play(GuiSounds.Cue.TYPING);
        }
        return true;
    }

    @Override
    public boolean key(int n) {
        Setting setting;
        Setting<?> setting2;
        if (!this.focused) {
            return false;
        }
        if (this.X) {
            if (n == 256) {
                this.X = false;
                this.v.blur();
                return true;
            }
            if (n == 257 || n == 335) {
                this.r();
                return true;
            }
            return this.v.key(n);
        }
        if (this.O && (setting2 = this.i) instanceof KeybindSetting) {
            KeybindSetting keybindSetting = (KeybindSetting)setting2;
            keybindSetting.setValue(n == 256 || n == 261 ? -1 : n);
            this.O = false;
            return true;
        }
        if (this.w) {
            this.w = false;
            this.c(n == 256 || n == 261 ? -1 : n);
            return true;
        }
        if (this.t) {
            if (n == 256) {
                this.t = false;
            } else if (n == 257) {
                this.X();
            } else if (n == 259) {
                this.U = this.T || this.U.isEmpty() ? "" : this.U.substring(0, this.U.length() - 1);
                this.T = false;
            }
            return true;
        }
        if (this.o && n == 256) {
            this.closePopup();
            return true;
        }
        if (this.o && this.G != null && (setting2 = this.i) instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting2;
            if (n == 264 || n == 265) {
                this.d = Math.clamp((long)(this.d + (n == 264 ? 1 : -1)), 0, Math.max(0, this.f.size() - 1));
                if (this.d < this.Y) {
                    this.Y = this.d;
                } else if (this.d >= this.Y + Math.max(1, this.N())) {
                    this.Y = this.d - Math.max(1, this.N()) + 1;
                }
                this.popupBounds(this.R, this.J);
                return true;
            }
            if (n == 257 || n == 335) {
                if (!this.f.isEmpty()) {
                    this.d(modeSetting, this.f.get(this.d));
                    this.closePopup();
                    GuiSounds.play(GuiSounds.Cue.CLICK);
                }
                return true;
            }
            return this.G.key(n);
        }
        setting2 = this.i;
        if (setting2 instanceof ModeSetting) {
            setting = (ModeSetting)setting2;
            if (this.o && (n == 264 || n == 265)) {
                List<String> modes = ((ModeSetting)setting).getVisibleModes();
                int n2 = Math.clamp((long)(modes.indexOf(setting.getValue()) + (n == 264 ? 1 : -1)), 0, modes.size() - 1);
                this.d((ModeSetting)setting, modes.get(n2));
                this.Y = Math.max(0, n2 - 2);
                this.popupBounds(this.R, this.J);
                return true;
            }
        }
        if ((setting2 = this.i) instanceof NumberSetting) {
            setting = (NumberSetting)setting2;
            if (this.w() != null && (n == 262 || n == 263)) {
                double d = this.z == 1 ? (Double)setting.getValue() : (Double)this.w().getValue();
                if (this.y(d + (double)(n == 262 ? 1 : -1) * ((NumberSetting)setting).getStep())) {
                    GuiSounds.play(GuiSounds.Cue.SLIDER);
                }
                return true;
            }
        }
        if ((setting2 = this.i) instanceof NumberSetting) {
            setting = (NumberSetting)setting2;
            if (n == 262 || n == 263) {
                double d = (Double)setting.getValue();
                ((NumberSetting)setting).setValue(d + (double)(n == 262 ? 1 : -1) * ((NumberSetting)setting).getStep());
                if (d != (Double)setting.getValue()) {
                    GuiSounds.play(GuiSounds.Cue.SLIDER);
                }
                return true;
            }
        }
        if (n == 257 || n == 32) {
            return this.click(this.n ? (double)this.x + (double)this.width / 2.0 : (double)(this.x + 2), this.y + 2, 0);
        }
        return false;
    }
}


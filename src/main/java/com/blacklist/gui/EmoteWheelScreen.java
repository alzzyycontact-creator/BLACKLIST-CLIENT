/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.control.InputBinding;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClientInterfaceScreen;
import com.blacklist.gui.EmoteWheelArt;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class EmoteWheelScreen
extends Screen
implements ClientInterfaceScreen {
    private static final int e = 50;
    private static final int D = 48;
    private static final int I = 7;
    private static final int C = 420;
    private static final int[] b = new int[]{0, 4, 1, 5, 2, 6, 3, 7};
    private static final double V = 0.06;
    private static final double r = 0.045;
    private static final double g = 0.5;
    private static final double q = 0.1;
    private static final double K = 0.4;
    private static final double G = 36.0;
    private static final double F = 0.5;
    private static final double n = 0.7;
    private static final double a = 0.045;
    private static final int T = 12;
    private static final int Q = 11;
    private final Emotes t;
    private final Animation S = new Animation(0.0);
    private final Animation[] N = new Animation[8];
    private final Animation[] v = new Animation[8];
    private final Animation J = new Animation(0.0);
    private int z = -1;
    private double k = Double.NaN;
    private double X = Double.NaN;
    private long p;
    private float u = 1.0f;
    private boolean R;

    public EmoteWheelScreen(Emotes emotes) {
        super((Text)Text.literal((String)"Emotes"));
        this.t = emotes;
        for (int i = 0; i < 8; ++i) {
            this.N[i] = new Animation(0.0);
            this.v[i] = new Animation(0.0);
        }
        this.S.to(1.0, 420, Animation.Ease.LINEAR);
    }

    public static int placeAt(double d, double d2, double d3) {
        if (d * d + d2 * d2 < d3 * d3) {
            return -1;
        }
        double d4 = Math.atan2(d, -d2);
        return Math.floorMod((int)Math.round(d4 / 0.7853981633974483), 8);
    }

    public static int slotAt(double d, double d2, double d3) {
        int n = EmoteWheelScreen.placeAt(d, d2, d3);
        return n < 0 ? -1 : b[n];
    }

    public static int placeOf(int n) {
        for (int i = 0; i < 8; ++i) {
            if (b[i] != n) continue;
            return i;
        }
        throw new IllegalArgumentException("No wheel place for slot " + n);
    }

    private void d(double d, double d2) {
        double d3 = d - (double)this.width / 2.0;
        double d4 = d2 - (double)this.height / 2.0;
        this.z = EmoteWheelScreen.slotAt(d3, d4, 54.0f * this.u);
        this.k = this.z < 0 ? Double.NaN : Math.atan2(d4, d3);
    }

    private void k() {
        if (this.R) {
            return;
        }
        this.R = true;
        List<String> list = this.t.slotLabels();
        if (this.z >= 0 && !"Empty".equals(list.get(this.z))) {
            this.t.play(this.z);
        } else if (this.z < 0 && this.t.isPlaying()) {
            this.t.stop("stopped from the wheel");
        } else {
            BlacklistLog.debug("Emotes", "Wheel closed without an emote ({})", this.z < 0 ? "hub" : "empty slot " + (this.z + 1));
        }
        this.close();
    }

    public void tick() {
        int n = this.t.wheelKeyCode();
        boolean bl = InputBinding.down(this.client.getWindow().getHandle(), n);
        if (!this.t.isRuntimeActive() || this.client.player == null) {
            this.close();
        } else if (!bl) {
            this.k();
        }
    }

    public boolean keyReleased(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == this.t.wheelKeyCode()) {
            this.k();
            return true;
        }
        return super.keyReleased(keyInput);
    }

    public void mouseMoved(double d, double d2) {
        this.d(d, d2);
    }

    public boolean mouseClicked(Click click, boolean bl) {
        this.d(click.comp_4798(), click.comp_4799());
        if (KeyCodes.button(click) == 0) {
            this.k();
        } else {
            this.close();
        }
        return true;
    }

    public boolean shouldPause() {
        return false;
    }

    private static double d(double d, double d2, double d3) {
        return Math.clamp((d - d2) / d3, 0.0, 1.0);
    }

    public void renderBackground(DrawContext drawContext, int n, int n2, float f) {
        double d = Animation.Ease.QUAD_OUT.apply(EmoteWheelScreen.d(this.S.value(), 0.0, 0.5));
        Render2D.rect(drawContext, 0, 0, this.width, this.height, ColorUtil.alpha(-16777216, 0.28 * d));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        super.render(drawContext, n, n2, f);
        List<String> list = this.t.slotLabels();
        double d = this.S.value();
        int n3 = this.width / 2;
        int n4 = this.height / 2;
        this.u = (float)Math.min(1.0, (double)(Math.min(this.width, this.height) - 24) / 328.0);
        this.d(n, n2);
        this.E();
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)n3, (float)n4);
            drawContext.getMatrices().scale(this.u, this.u);
            for (int i = 0; i < 8; ++i) {
                this.R(drawContext, i, list.get(b[i]), d);
            }
            this.t(drawContext, list, d);
            this.F(drawContext, list, d);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        double d2 = Animation.Ease.CUBIC_OUT.apply(EmoteWheelScreen.d(d, 0.45, 0.4));
        try (UiOpacity uiOpacity = UiOpacity.push(d2);){
            this.c(drawContext, n3, n4 + Math.round(154.0f * this.u) + (int)Math.round((1.0 - d2) * 6.0));
        }
    }

    private void E() {
        long l = System.nanoTime();
        double d = this.p == 0L ? 0.0 : Math.min(0.1, (double)(l - this.p) / 1.0E9);
        this.p = l;
        this.J.to(this.z >= 0 ? 1.0 : 0.0, 160);
        if (this.z < 0) {
            return;
        }
        double d2 = (double)EmoteWheelScreen.placeOf(this.z) * 0.7853981633974483;
        if (Double.isNaN(this.X) || this.J.value() <= 0.02) {
            this.X = d2;
            return;
        }
        double d3 = Math.IEEEremainder(d2 - this.X, Math.PI * 2);
        this.X = Math.abs(d3) < 1.0E-4 ? d2 : this.X + d3 * (1.0 - Math.exp(-d / 0.045));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void R(DrawContext drawContext, int n, String string, double d) {
        int n2 = b[n];
        boolean bl = "Empty".equals(string);
        EmoteCatalog.Entry entry = EmoteCatalog.find(string);
        boolean bl2 = this.t.isPlaying() && string.equals(this.t.playingLabel());
        double d2 = this.N[n2].to(n2 == this.z ? 1.0 : 0.0, 160);
        double d3 = this.v[n2].to(this.z >= 0 && n2 != this.z ? 1.0 : 0.0, 160);
        double d4 = EmoteWheelScreen.d(d, 0.06 + (double)n * 0.045, 0.5);
        double d5 = Animation.Ease.BACK_OUT.apply(d4);
        double d6 = Animation.Ease.CUBIC_OUT.apply(d4);
        double d7 = (double)n * 0.7853981633974483 - (1.0 - d6) * 0.5;
        double d8 = d2 * 7.0 - (1.0 - d5) * 36.0;
        double d9 = 0.7 + 0.30000000000000004 * d5;
        double d10 = bl ? d2 * 0.4 : d2;
        int n3 = ColorUtil.alpha(Theme.SOLID, bl ? 0.7 : 0.92 - 0.08 * d3);
        int n4 = ColorUtil.mix(n3, ColorUtil.alpha(ColorUtil.mix(Theme.SOLID, Theme.accent, 0.3), 0.96), d10);
        int n5 = ColorUtil.mix(ColorUtil.alpha(-1381654, 0.09), bl ? ColorUtil.alpha(-1381654, 0.3) : Theme.accent, Math.max(d2, bl2 ? 0.7 : 0.0));
        try (UiOpacity uiOpacity = UiOpacity.push(Math.min(1.0, d4 * 3.0));){
            EmoteWheelArt.wedge(drawContext, d7, d8, d9, n4, n5, 0);
            double d11 = 98.0 + d8;
            int n6 = (int)Math.round(Math.sin(d7) * d11);
            int n7 = (int)Math.round(-Math.cos(d7) * d11);
            double d12 = EmoteWheelScreen.d(d, 0.06 + (double)n * 0.045 + 0.1, 0.4);
            double d13 = (0.4 + 0.6 * Animation.Ease.BACK_OUT.apply(d12)) * (1.0 + 0.1 * d2);
            try (UiOpacity uiOpacity2 = UiOpacity.push(Math.min(1.0, d12 * 3.0));){
                drawContext.getMatrices().pushMatrix();
                try {
                    drawContext.getMatrices().translate((float)n6, (float)n7);
                    drawContext.getMatrices().scale((float)d13, (float)d13);
                    if (bl || entry == null) {
                        EmoteWheelScreen.w(drawContext, d2, d3);
                    } else {
                        int n8 = ColorUtil.mix(ColorUtil.mix(-1184275, -1, d2), -5855578, d3);
                        int n9 = 192;
                        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, entry.icon(), -25, -25, 0.0f, 0.0f, 50, 50, n9, n9, n9, n9, UiOpacity.color(n8));
                    }
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
        }
    }

    private static void w(DrawContext drawContext, double d, double d2) {
        int n = ColorUtil.mix(ColorUtil.mix(Theme.QUIET, Theme.MUTED, d), Theme.SOLID, 0.25 * d2);
        FontManager.Role role = FontManager.Role.BODY;
        Render2D.rect(drawContext, -5, -9, 11, 1, n);
        Render2D.rect(drawContext, 0, -14, 1, 11, n);
        FontManager.uiDraw(drawContext, "Empty", -FontManager.uiWidth("Empty", role) / 2, 4, n, role);
    }

    private void t(DrawContext drawContext, List<String> list, double d) {
        double d2 = this.J.value();
        if (Double.isNaN(this.X) || d2 <= 0.0) {
            return;
        }
        boolean bl = this.z >= 0 && "Empty".equals(list.get(this.z));
        double d3 = this.z < 0 ? 1.0 : EmoteWheelScreen.d(d, 0.06 + (double)EmoteWheelScreen.placeOf(this.z) * 0.045, 0.5);
        int n = ColorUtil.alpha(bl ? Theme.QUIET : Theme.accent, d2 * d3);
        EmoteWheelArt.edge(drawContext, this.X, 7.0 * d2, n);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void F(DrawContext drawContext, List<String> list, double d) {
        double d2 = EmoteWheelScreen.d(d, 0.0, 0.4);
        double d3 = 0.55 + 0.45 * Animation.Ease.BACK_OUT.apply(d2);
        try (UiOpacity uiOpacity = UiOpacity.push(Math.min(1.0, d2 * 2.5));){
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().scale((float)d3, (float)d3);
                this.J(drawContext, list);
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }
    }

    private void J(DrawContext drawContext, List<String> list) {
        String string;
        String string2;
        Render2D.circle(drawContext, 0, 0, 48, ColorUtil.alpha(Theme.SOLID, 0.9));
        GlassUi.border(drawContext, -48, -48, 97, 97, 48, ColorUtil.alpha(-1381654, 0.12));
        int n = -1381654;
        if (this.z >= 0) {
            string2 = list.get(this.z);
            boolean bl = "Empty".equals(string2);
            String string3 = bl ? "No emote" : (string = this.t.isPlaying() && string2.equals(this.t.playingLabel()) ? "Replay" : "Play");
            if (bl) {
                n = Theme.QUIET;
            }
        } else {
            string2 = this.t.isPlaying() ? "Stop" : "Cancel";
            string = this.t.isPlaying() ? this.t.playingLabel() : "Emotes";
            n = Theme.MUTED;
        }
        FontManager.Role role = FontManager.Role.MODULE;
        List<String> list2 = EmoteWheelScreen.a(string2, role, 84);
        int n2 = -(list2.size() * 12 + 11) / 2;
        for (String string4 : list2) {
            FontManager.uiDraw(drawContext, string4, -FontManager.uiWidth(string4, role) / 2, n2, n, role);
            n2 += 12;
        }
        Object object = FontManager.Role.EYEBROW;
        string = EmoteWheelScreen.M(string, object, 78);
        FontManager.uiDraw(drawContext, string, -FontManager.uiWidth(string, object) / 2, n2 + 2, Theme.MUTED, object);
        if (!Double.isNaN(this.k)) {
            int n3 = (int)Math.round(Math.cos(this.k) * 51.0);
            int n4 = (int)Math.round(Math.sin(this.k) * 51.0);
            Render2D.circle(drawContext, n3, n4, 2, Theme.accent);
        }
    }

    private void c(DrawContext drawContext, int n, int n2) {
        String string = InputBinding.name(this.t.wheelKeyCode());
        String string2 = "Release " + string + " to play  \u00b7  Esc to cancel";
        FontManager.Role role = FontManager.Role.HELP;
        FontManager.uiDraw(drawContext, string2, n - FontManager.uiWidth(string2, role) / 2, n2, Theme.MUTED, role);
    }

    private static List<String> a(String string, FontManager.Role role, int n) {
        if (FontManager.uiWidth(string, role) <= n) {
            return List.of(string);
        }
        int n2 = string.indexOf(32);
        while (n2 >= 0) {
            String string2 = string.substring(0, n2);
            String string3 = string.substring(n2 + 1);
            if (FontManager.uiWidth(string2, role) <= n && FontManager.uiWidth(string3, role) <= n) {
                return List.of(string2, string3);
            }
            n2 = string.indexOf(32, n2 + 1);
        }
        return List.of(EmoteWheelScreen.M(string, role, n));
    }

    private static String M(String string, FontManager.Role role, int n) {
        if (FontManager.uiWidth(string, role) <= n) {
            return string;
        }
        String string2 = string;
        while (string2.length() > 1 && FontManager.uiWidth(string2 + "...", role) > n) {
            string2 = string2.substring(0, string2.length() - 1);
        }
        return string2.strip() + "...";
    }
}


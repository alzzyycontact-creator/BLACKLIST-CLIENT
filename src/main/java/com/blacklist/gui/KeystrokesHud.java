/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.ReferenceHud;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.gui.DrawContext;

public final class KeystrokesHud {
    public static final int KEY = 21;
    public static final int GAP = 4;
    public static final int SPACE = 13;
    public static final int RADIUS = 4;
    public static final int LABEL = 10;
    public static final int SUBLABEL = 7;
    public static final double PRESS_RATE = 34.0;
    public static final double RELEASE_RATE = 12.0;
    public static final long ASSIST_HOLD = 90000000L;
    private static final Map<String, Float> H = new HashMap<String, Float>();
    private static final Clicks t = new Clicks();
    private static final Clicks y = new Clicks();
    private static Object S;
    private static long X;
    private static long L;
    private static long c;

    private KeystrokesHud() {
    }

    public static boolean active() {
        HudModule hudModule = HudModule.getInstance();
        return hudModule != null && hudModule.showExtra("keystrokes");
    }

    public static void click(int n) {
        if (!KeystrokesHud.active() || MinecraftClient.getInstance().currentScreen != null || n > 1 || n < 0) {
            return;
        }
        (n == 0 ? t : y).add(System.nanoTime());
    }

    public static void assistedAttack() {
        if (!KeystrokesHud.active()) {
            return;
        }
        long l = System.nanoTime();
        t.add(l);
        L = l;
    }

    public static void assistedForwardRelease() {
        if (KeystrokesHud.active()) {
            c = System.nanoTime();
        }
    }

    public static boolean holding(long l, long l2) {
        return l2 != 0L && l - l2 >= 0L && l - l2 < 90000000L;
    }

    public static int cps(boolean bl) {
        return (bl ? t : y).count(System.nanoTime());
    }

    public static int width(HudModule hudModule) {
        return KeystrokesHud.C(hudModule) * 2 + 63 + 8;
    }

    public static int height(HudModule hudModule) {
        int n = KeystrokesHud.C(hudModule) * 2 + 42 + 4;
        if (((Boolean)hudModule.keystrokesMouse.getValue()).booleanValue()) {
            n += 25;
        }
        if (((Boolean)hudModule.keystrokesSpace.getValue()).booleanValue()) {
            n += 17;
        }
        return n;
    }

    private static int C(HudModule hudModule) {
        return ((Double)hudModule.keystrokesPadding.getValue()).intValue();
    }

    public static float approach(float f, boolean bl, double d) {
        double d2 = 1.0 - Math.exp(-(bl ? 34.0 : 12.0) * Math.clamp(d, 0.0, 0.1));
        return (float)((double)f + (double)((float)(bl ? 1 : 0) - f) * d2);
    }

    public static void draw(DrawContext drawContext, HudModule hudModule, int n, int n2, boolean bl) {
        int n3;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        long l = System.nanoTime();
        double d = X == 0L ? 0.016666666666666666 : (double)(l - X) / 1.0E9;
        X = l;
        if (S != minecraftClient.world) {
            H.clear();
            t.clear();
            y.clear();
            c = 0L;
            L = 0L;
            S = minecraftClient.world;
        }
        int n4 = KeystrokesHud.width(hudModule);
        int n5 = KeystrokesHud.height(hudModule);
        GlassUi.hudBlurBehind(drawContext, n, n2, n4, n5, 8.0f);
        Render2D.rounded(drawContext, n, n2, n4, n5, 8.0f, ColorUtil.alpha(-16119284, (Double)hudModule.keystrokesBackground.getValue() / 255.0));
        ReferenceHud.panelGlow(drawContext, n, n2, n4, n5, 8.0f);
        ReferenceHud.lightSweep(drawContext, n, n2, n4, n5, 8);
        GameOptions gameOptions = minecraftClient.options;
        boolean bl2 = (Boolean)hudModule.keystrokesArrows.getValue();
        int n6 = n + KeystrokesHud.C(hudModule);
        int n7 = n2 + KeystrokesHud.C(hudModule);
        int n8 = 25;
        boolean bl3 = KeystrokesHud.Q(gameOptions.forwardKey, bl) && !KeystrokesHud.holding(l, c);
        KeystrokesHud.L(drawContext, bl2 ? "\u2191" : "W", null, bl3, n6 + n8, n7, 21, 21, d);
        KeystrokesHud.L(drawContext, bl2 ? "\u2190" : "A", null, KeystrokesHud.Q(gameOptions.leftKey, bl), n6, n7 += n8, 21, 21, d);
        KeystrokesHud.L(drawContext, bl2 ? "\u2193" : "S", null, KeystrokesHud.Q(gameOptions.backKey, bl), n6 + n8, n7, 21, 21, d);
        KeystrokesHud.L(drawContext, bl2 ? "\u2192" : "D", null, KeystrokesHud.Q(gameOptions.rightKey, bl), n6 + n8 * 2, n7, 21, 21, d);
        n7 += n8;
        int n9 = 71;
        if (((Boolean)hudModule.keystrokesMouse.getValue()).booleanValue()) {
            int n10 = (n9 - 4) / 2;
            n3 = ((Boolean)hudModule.keystrokesCps.getValue()).booleanValue() ? 1 : 0;
            boolean bl4 = KeystrokesHud.Q(gameOptions.attackKey, bl) || !bl && KeystrokesHud.holding(l, L);
            KeystrokesHud.L(drawContext, "LMB", n3 != 0 ? KeystrokesHud.cps(true) + " CPS" : null, bl4, n6, n7, n10, 21, d);
            KeystrokesHud.L(drawContext, "RMB", n3 != 0 ? KeystrokesHud.cps(false) + " CPS" : null, KeystrokesHud.Q(gameOptions.useKey, bl), n6 + n9 - n10, n7, n10, 21, d);
            n7 += n8;
        }
        if (((Boolean)hudModule.keystrokesSpace.getValue()).booleanValue()) {
            float f = KeystrokesHud.v("Space", KeystrokesHud.Q(gameOptions.jumpKey, bl), d);
            KeystrokesHud.C(drawContext, n6, n7, n9, 13, f);
            n3 = Math.round((float)n9 * 0.3f);
            Render2D.rounded(drawContext, n6 + (n9 - n3) / 2, n7 + 6 - 1, n3, 2.0f, 1.0f, ColorUtil.mix(-7697772, -1, f));
        }
    }

    private static boolean Q(KeyBinding keyBinding, boolean bl) {
        return !bl && keyBinding.isPressed();
    }

    private static float v(String string, boolean bl, double d) {
        float f = KeystrokesHud.approach(H.getOrDefault(string, Float.valueOf(0.0f)).floatValue(), bl, d);
        H.put(string, Float.valueOf(f));
        return f;
    }

    private static void C(DrawContext drawContext, int n, int n2, int n3, int n4, float f) {
        Render2D.rounded(drawContext, n, n2, n3, n4, 4.0f, ColorUtil.alpha(-1, 0.055 * (double)(1.0f - f)));
        if (f <= 0.01f) {
            return;
        }
        RoundedUi.glow(drawContext, n, n2, n3, n4, 4.0f, 6.0f * f, ColorUtil.fade(Theme.accent, 0.45 * (double)f), ColorUtil.fade(Theme.accent, 0.45 * (double)f));
        Render2D.rounded(drawContext, n, n2, n3, n4, 4.0f, ColorUtil.fade(Theme.accent, 0.9 * (double)f));
    }

    private static void L(DrawContext drawContext, String string, String string2, boolean bl, int n, int n2, int n3, int n4, double d) {
        float f = KeystrokesHud.v(string, bl, d);
        KeystrokesHud.C(drawContext, n, n2, n3, n4, f);
        int n5 = ColorUtil.mix(Theme.MUTED, -1, f);
        double d2 = (double)n + (double)n3 / 2.0;
        if (string2 == null) {
            BlacklistHud.text(drawContext, string, d2 - (double)BlacklistHud.textWidth(string, 10.0) / 2.0, HudText.centered(n2, n4, 10.0), 10.0, n5);
            return;
        }
        double d3 = (double)n2 + (double)n4 / 2.0 - 7.536818504333496;
        BlacklistHud.text(drawContext, string, d2 - (double)BlacklistHud.textWidth(string, 10.0) / 2.0, d3, 10.0, n5);
        BlacklistHud.text(drawContext, string2, d2 - (double)BlacklistHud.textWidth(string2, 7.0) / 2.0, d3 + 10.0, 7.0, ColorUtil.mix(-7697772, -1, f));
    }

    public static final class Clicks {
        public static final long WINDOW = 1000000000L;
        private final ArrayDeque<Long> o = new ArrayDeque();

        public void add(long l) {
            this.o.addLast(l);
            this.m(l);
        }

        public int count(long l) {
            this.m(l);
            return this.o.size();
        }

        public void clear() {
            this.o.clear();
        }

        private void m(long l) {
            while (!this.o.isEmpty() && l - this.o.peekFirst() > 1000000000L) {
                this.o.removeFirst();
            }
        }
    }
}


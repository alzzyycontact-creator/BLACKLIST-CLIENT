/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.entity.effect.StatusEffect
 *  net.minecraft.entity.effect.StatusEffectInstance
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.registry.Registries
 */
package com.blacklist.gui;

import com.blacklist.control.InputBinding;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHudLoadout;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleRegistry;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;

public final class BlacklistHud {
    public static final int HEADER = 32;
    public static final int PAD = 12;
    public static final int TEXT = 13;
    public static final int HEADER_COLOR = -267645934;
    private static final Map<Module, Float> k = new IdentityHashMap<Module, Float>();
    private static final Map<Identifier, Float> L = new HashMap<Identifier, Float>();
    private static Object b;
    private static Object c;
    private static long s;
    private static long i;
    private static final Map<Identifier, Row> B;
    public static final int PROGRESS_MIN_WIDTH = 196;
    public static final int PROGRESS_MAX_WIDTH = 300;
    public static final int PROGRESS_HEIGHT = 80;
    private static final int o = -41892;
    private static final int I = -30070;
    static final float STROKE_WIDTH = 1.6f;
    static final float CARD_RADIUS = 12.0f;
    private static final double x = 11.0;

    private BlacklistHud() {
    }

    public static void clear() {
        k.clear();
        L.clear();
        B.clear();
        c = null;
        b = null;
        i = 0L;
        s = 0L;
    }

    private static void h() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (b != minecraftClient.world || c != minecraftClient.player) {
            BlacklistHud.clear();
            b = minecraftClient.world;
            c = minecraftClient.player;
        }
    }

    public static int textWidth(String string) {
        return BlacklistHud.textWidth(string, 13.0);
    }

    public static int textWidth(String string, double d) {
        return (int)Math.ceil(HudText.width(string, d));
    }

    public static String ellipsis(String string, double d, double d2) {
        return HudText.ellipsis(string, d, d2);
    }

    public static int keyWidth(int n, int n2) {
        return n + n2 + (int)Math.ceil(54.0);
    }

    public static int potionWidth(int n, int n2, int n3) {
        return 26 + (int)Math.ceil(16.799999999999997) + n3 + n + 48 + n2;
    }

    public static float approach(float f, boolean bl) {
        return BlacklistHud.approach(f, bl, 0.016666666666666666);
    }

    public static float approach(float f, boolean bl, double d) {
        double d2 = 1.0 - Math.pow(0.85, Math.clamp(d, 0.0, 0.25) * 60.0);
        return (float)((double)f + (double)((float)(bl ? 1 : 0) - f) * d2);
    }

    private static double m(long l, long l2) {
        return l == 0L ? 0.016666666666666666 : (double)Math.max(0L, l2 - l) / 1.0E9;
    }

    public static String duration(int n, boolean bl) {
        int n2 = Math.max(0, n / 20);
        return bl ? "\u221e" : String.format(Locale.ROOT, "%d:%02d", n2 / 60, n2 % 60);
    }

    /**
     * The colour a status effect's line is drawn in.
     *
     * <p>The categories are vanilla's own, so a modded effect that declares itself harmful
     * is coloured the same as Poison without a list to maintain. Harmful effects are red,
     * beneficial ones green, and anything neutral keeps the panel default so the two
     * colours that mean something stay rare enough to stand out.
     */
    private static int effectTint(StatusEffect effect) {
        if (effect == null) {
            return 0;
        }
        if (effect.getCategory() == StatusEffectCategory.HARMFUL) {
            return com.blacklist.render.DamageForecast.LETHAL;
        }
        if (effect.getCategory() == StatusEffectCategory.BENEFICIAL) {
            return com.blacklist.render.DamageForecast.SAFE;
        }
        return 0;
    }

    private static Panel I(String string, List<Row> list, boolean bl) {
        int n = Math.max(168, BlacklistHud.textWidth(string) + 28 + 24);
        double d = 48.0;
        for (Row row : list) {
            n = Math.max(n, row.width());
            d += (double)((float)(bl ? 22 : 23) * row.alpha());
        }
        return new Panel(string, List.copyOf(list), n, (int)Math.ceil(d), bl);
    }

    public static Panel keybinds(boolean bl) {
        BlacklistHud.h();
        long l = System.nanoTime();
        double d = BlacklistHud.m(s, l);
        if (!bl) {
            s = l;
        }
        ArrayList<Row> arrayList = new ArrayList<Row>();
        for (Module module : HudServices.interfaceModules()) {
            float f = 0.0f;
            boolean bl2;
            HudModule hudModule = HudModule.getInstance();
            boolean bl3 = bl2 = module.getKeyBind() >= 0 && (module.isEnabled() || hudModule != null && hudModule.keyDisplay.is("Always"));
            float f2 = bl ? (float)(bl2 ? 1 : 0) : (f = BlacklistHud.approach(k.getOrDefault(module, Float.valueOf(0.0f)).floatValue(), bl2, d));
            if (f < 0.05f && !bl2) {
                if (bl) continue;
                k.remove(module);
                continue;
            }
            if (!bl) {
                k.put(module, Float.valueOf(f));
            }
            if (f <= 0.05f) continue;
            String string = module.getDisplayName();
            String string2 = module.getKeyBind() < 0 ? "None" : InputBinding.name(module.getKeyBind()).toUpperCase(Locale.ROOT);
            arrayList.add(new Row(string, string2, null, BlacklistHud.keyWidth(BlacklistHud.textWidth(string), BlacklistHud.textWidth(string2)), f));
        }
        if (bl && arrayList.isEmpty()) {
            arrayList.add(new Row("Backtrack", "R", null, BlacklistHud.keyWidth(BlacklistHud.textWidth("Backtrack"), BlacklistHud.textWidth("R")), 1.0f));
            arrayList.add(new Row("Speed", "V", null, BlacklistHud.keyWidth(BlacklistHud.textWidth("Speed"), BlacklistHud.textWidth("V")), 1.0f));
        }
        return BlacklistHud.I("KeyBinds", arrayList, true);
    }

    public static Panel casino(boolean bl) {
        String string = HudServices.casinoTitle();
        List<String[]> list = HudServices.casinoRows();
        ArrayList<Row> arrayList = new ArrayList<Row>();
        for (String[] stringArray : list) {
            arrayList.add(new Row(stringArray[0], stringArray[1], null, BlacklistHud.keyWidth(BlacklistHud.textWidth(stringArray[0]), BlacklistHud.textWidth(stringArray[1])), 1.0f));
        }
        Panel panel = BlacklistHud.I(string, arrayList, true);
        return new Panel(panel.title(), panel.rows(), panel.width(), panel.height(), true, "store");
    }

    public static Panel potions(boolean bl) {
        BlacklistHud.h();
        long l = System.nanoTime();
        double d = BlacklistHud.m(i, l);
        if (!bl) {
            i = l;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList<Row> arrayList = new ArrayList<Row>();
        HashSet<Identifier> hashSet = new HashSet<Identifier>();
        if (minecraftClient.player != null) {
            for (StatusEffectInstance object : minecraftClient.player.getStatusEffects()) {
                float f;
                Identifier identifier = Registries.STATUS_EFFECT.getId((StatusEffect)object.getEffectType().value());
                hashSet.add(identifier);
                float f2 = f = bl ? 1.0f : BlacklistHud.approach(L.getOrDefault(identifier, Float.valueOf(0.0f)).floatValue(), true, d);
                if (!bl) {
                    L.put(identifier, Float.valueOf(f));
                }
                String string = ((StatusEffect)object.getEffectType().value()).getName().getString() + (String)(object.getAmplifier() > 0 ? " " + (object.getAmplifier() + 1) : "");
                String string2 = BlacklistHud.duration(object.getDuration(), object.isInfinite());
                Identifier identifier2 = Identifier.of((String)identifier.getNamespace(), (String)("mob_effect/" + identifier.getPath()));
                Row row = new Row(string, string2, identifier2, BlacklistHud.potionWidth(BlacklistHud.textWidth(string), BlacklistHud.textWidth(string2), BlacklistHud.textWidth(">")), f, BlacklistHud.effectTint((StatusEffect)object.getEffectType().value()));
                arrayList.add(row);
                if (bl) continue;
                B.put(identifier, row);
            }
        }
        if (!bl) {
            Iterator<Map.Entry<Identifier, Float>> iterator = L.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry entry = (Map.Entry)iterator.next();
                if (hashSet.contains(entry.getKey())) continue;
                float f = BlacklistHud.approach(((Float)entry.getValue()).floatValue(), false, d);
                if (f <= 0.05f) {
                    iterator.remove();
                    B.remove(entry.getKey());
                    continue;
                }
                entry.setValue(Float.valueOf(f));
                Row row = B.get(entry.getKey());
                if (row == null) continue;
                arrayList.add(new Row(row.label(), row.value(), row.icon(), row.width(), f, row.tint()));
            }
        }
        if (bl && arrayList.isEmpty()) {
            for (String[] stringArray : List.of(new String[]{"Speed 2", "0:45", "speed"}, new String[]{"Strength", "0:30", "strength"})) {
                arrayList.add(new Row(stringArray[0], stringArray[1], Identifier.ofVanilla((String)("mob_effect/" + stringArray[2])), BlacklistHud.potionWidth(BlacklistHud.textWidth(stringArray[0]), BlacklistHud.textWidth(stringArray[1]), BlacklistHud.textWidth(">")), 1.0f));
            }
        }
        arrayList.sort(Comparator.comparingInt(Row::width).reversed());
        return BlacklistHud.I("Potions", arrayList, false);
    }

    public static void text(DrawContext drawContext, String string, double d, double d2, int n) {
        BlacklistHud.text(drawContext, string, d, d2, 13.0, n);
    }

    public static void text(DrawContext drawContext, String string, double d, double d2, double d3, int n) {
        HudText.draw(drawContext, string, d, d2, d3, n);
    }

    public static void icon(DrawContext drawContext, String string, int n, int n2, int n3, int n4) {
        Identifier identifier = Identifier.of((String)"blacklist-client", (String)("textures/gui/blacklist/" + string + ".png"));
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, n, n2, 0.0f, 0.0f, n3, n3, 16, 16, 16, 16, UiOpacity.color(n4));
    }

    public static void vectorIcon(DrawContext drawContext, String string, int n, int n2, int n3, int n4) {
        if (!HudText.icon(drawContext, string, n, n2, n3, n4)) {
            UiIcons.draw(drawContext, UiIcons.named(string), n, n2, n3, n4);
        }
    }

    private static int P(Panel panel) {
        return panel.keys() ? 22 : 23;
    }

    public static List<HudPlacement.Bounds> regions(Panel panel, int n, int n2, boolean bl) {
        ArrayList<HudPlacement.Bounds> arrayList = new ArrayList<HudPlacement.Bounds>();
        arrayList.add(new HudPlacement.Bounds(n, n2, panel.width(), panel.height()));
        double d = n2 + 39;
        for (Row row : panel.rows()) {
            int n3 = panel.keys() ? 22 : 23;
            arrayList.add(new HudPlacement.Bounds(n, (int)Math.floor(d), panel.width(), (int)Math.ceil((float)n3 * row.alpha())));
            d += (double)((float)n3 * row.alpha());
        }
        return arrayList;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(DrawContext drawContext, Panel panel, int n, int n2, boolean bl) {
        boolean bl2 = panel.icon() != null;
        BlacklistHudLoadout.background(drawContext, n, n2, panel.width(), panel.height(), panel.title(), bl2 ? panel.icon() : (panel.keys() ? "keyboard" : "flask-conical"), true);
        List<HudPlacement.Bounds> list = BlacklistHud.regions(panel, n, n2, bl);
        for (int i = 0; i < panel.rows().size(); ++i) {
            Row row = panel.rows().get(i);
            HudPlacement.Bounds bounds = list.get(i + 1);
            int n3 = bounds.y();
            int n4 = bounds.height();
            double d = row.alpha();
            if (WyvernHud.active()) WyvernHud.row(drawContext, n, n3, panel.width(), n4, d);
            drawContext.enableScissor(n, n3, n + panel.width(), n3 + n4);
            try {
                Object object;
                double d2 = HudText.centered(n3, BlacklistHud.P(panel), 13.0) - (double)(BlacklistHud.P(panel) - n4) / 2.0;
                int n5 = n + 12;
                if (!panel.keys() && !bl2) {
                    drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, row.icon(), n5, n3 + (n4 - 15) / 2, 15, 15, ColorUtil.fade(-1, d));
                    n5 += 22;
                }
                int n6 = BlacklistHud.textWidth(row.value());
                int n7 = n6 + 12;
                int n8 = n + panel.width() - 12 - n6;
                // A row that carries its own colour wins over the panel default, which is
                // how the potion list marks the effects that are actively hurting.
                int n9 = row.tint() != 0 ? row.tint() : -1250068;
                if (panel.keys() && !bl2) {
                    object = HudServices.registry();
                    boolean bl3 = ((ModuleRegistry)object).getModules().stream().anyMatch(module -> module.isEnabled() && module.getDisplayName().equals(row.label()));
                    n9 = bl3 ? Theme.accent : -1494422292;
                    Render2D.rounded(drawContext, n8 - 6, n3 + (n4 - 17) / 2, n7, 17.0f, 4.0f, ColorUtil.fade(-1275068416, d));
                }
                object = BlacklistHud.ellipsis(row.label(), n8 - n5 - 14, 13.0);
                BlacklistHud.text(drawContext, (String)object, n5, d2, ColorUtil.fade(n9, d));
                BlacklistHud.text(drawContext, row.value(), n8, d2, ColorUtil.fade(-4671294, d));
                continue;
            }
            finally {
                drawContext.disableScissor();
            }
        }
    }

    public static float[][] edgePath(float f, float f2, float f3, float f4, float f5) {
        f5 = Math.max(0.0f, Math.min(f5, Math.min(f3, f4) / 2.0f));
        ArrayList<float[]> arrayList = new ArrayList<float[]>();
        arrayList.add(new float[]{f, f2 + f4 / 2.0f});
        float[][] fArrayArray = new float[][]{{f + f5, f2 + f5, (float)Math.PI}, {f + f3 - f5, f2 + f5, 4.712389f}, {f + f3 - f5, f2 + f4 - f5, 0.0f}, {f + f5, f2 + f4 - f5, 1.5707964f}};
        int n = Math.max(2, (int)Math.ceil(f5 / 1.5f));
        for (float[] fArray : fArrayArray) {
            for (int i = 0; i <= n; ++i) {
                double d = (double)fArray[2] + 1.5707963267948966 * (double)i / (double)n;
                arrayList.add(new float[]{(float)((double)fArray[0] + Math.cos(d) * (double)f5), (float)((double)fArray[1] + Math.sin(d) * (double)f5)});
            }
        }
        arrayList.add(new float[]{f, f2 + f4 / 2.0f});
        return arrayList.toArray(new float[0][]);
    }

    public static float pathLength(float[][] fArray) {
        float f = 0.0f;
        for (int i = 1; i < fArray.length; ++i) {
            f += (float)Math.hypot(fArray[i][0] - fArray[i - 1][0], fArray[i][1] - fArray[i - 1][1]);
        }
        return f;
    }

    private static void U(DrawContext drawContext, int n, int n2, int n3, int n4, double d, int n5) {
        float f = 0.8f;
        RoundedUi.ring(drawContext, n, n2, n3, n4, 12.0f, 0x1CFFFFFF);
        if (d <= 0.001) {
            return;
        }
        float[][] fArray = BlacklistHud.edgePath((float)n + f, (float)n2 + f, (float)n3 - f * 2.0f, (float)n4 - f * 2.0f, 12.0f - f);
        float f2 = BlacklistHud.pathLength(fArray);
        float f3 = f2 * (float)Math.min(1.0, d);
        float f4 = 0.0f;
        int n6 = n5 == -41892 ? n5 : ColorUtil.mix(n5, Theme.secondary | 0xFF000000, 0.6);
        for (int i = 1; i < fArray.length && f4 < f3; ++i) {
            float[] fArray2 = fArray[i];
            float[] fArray3 = fArray[i - 1];
            float f5 = (float)Math.hypot(fArray2[0] - fArray3[0], fArray2[1] - fArray3[1]);
            if (f5 <= 0.0f) continue;
            float f6 = Math.min(1.0f, (f3 - f4) / f5);
            float f7 = fArray3[0] + (fArray2[0] - fArray3[0]) * f6;
            float f8 = fArray3[1] + (fArray2[1] - fArray3[1]) * f6;
            int n7 = ColorUtil.mix(n6, n5, Math.min(1.0f, (f4 + f5 * f6 / 2.0f) / Math.max(1.0f, f3)));
            Render2D.line(drawContext, fArray3[0], fArray3[1], f7, f8, 1.6f, n7);
            f4 += f5 * f6;
        }
    }

    public static int progressWidth(String string, String string2, String string3, String string4, String string5) {
        int n = BlacklistHud.textWidth(string) + 28 + 24;
        int n2 = BlacklistHud.textWidth(string2) + BlacklistHud.textWidth(string3) + 14 + 24;
        int n3 = BlacklistHud.textWidth(string4, 11.0) + BlacklistHud.textWidth(string5, 11.0) + 14 + 24;
        return Math.clamp((long)Math.max(n, Math.max(n2, n3)), 196, 300);
    }

    public static void progress(DrawContext drawContext, int n, int n2, int n3, String string, String string2, String string3, String string4, String string5, String string6, double d, boolean bl) {
        BlacklistHudLoadout.background(drawContext, n, n2, n3, 80, string, string2, true);
        int n4 = n + 12;
        int n5 = n + n3 - 12;
        int n6 = bl ? -41892 : Theme.accent | 0xFF000000;
        double d2 = HudText.centered(n2 + 37, 18.0, 13.0);
        int n7 = string4.isEmpty() ? 0 : BlacklistHud.textWidth(string4);
        BlacklistHud.text(drawContext, BlacklistHud.ellipsis(string3, n5 - n4 - n7 - 10, 13.0), n4, d2, 13.0, bl ? -30070 : -1250068);
        if (!string4.isEmpty()) {
            BlacklistHud.text(drawContext, string4, n5 - n7, d2, 13.0, n6);
        }
        BlacklistHud.U(drawContext, n, n2, n3, 80, d, n6);
        double d3 = HudText.lowercaseCentered(n2 + 57, 14.0, 11.0);
        int n8 = string6.isEmpty() ? 0 : BlacklistHud.textWidth(string6, 11.0);
        BlacklistHud.text(drawContext, BlacklistHud.ellipsis(string5, n5 - n4 - n8 - (string6.isEmpty() ? 0 : 10), 11.0), n4, d3, 11.0, -4671294);
        if (!string6.isEmpty()) {
            BlacklistHud.text(drawContext, string6, n5 - n8, d3, 11.0, -7697770);
        }
    }

    static {
        B = new HashMap<Identifier, Row>();
    }

    /**
     * One line inside a HUD panel.
     *
     * <p>{@code tint} is the colour the row's label is drawn in, or zero for the panel's
     * muted default. It exists so a potion that is hurting the player can be drawn red and
     * a beneficial one green without every caller having to know the panel's palette.
     */
    public record Row(String label, String value, Identifier icon, int width, float alpha, int tint) {
        /** A row with no colour of its own. */
        public Row(String label, String value, Identifier icon, int width, float alpha) {
            this(label, value, icon, width, alpha, 0);
        }
    }

    public record Panel(String title, List<Row> rows, int width, int height, boolean keys, String icon) {
        public Panel(String string, List<Row> list, int n, int n2, boolean bl) {
            this(string, list, n, n2, bl, null);
        }
    }
}


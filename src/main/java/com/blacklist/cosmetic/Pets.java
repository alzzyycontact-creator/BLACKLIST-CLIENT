/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.PetsFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.cosmetic;

import com.blacklist.loader.Companion;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render2D;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderServices;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.gui.DrawContext;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class Pets
extends Module {
    private static final boolean G = Pets.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<Companion> d;
    private static Supplier<Companion> g;
    private static Pets c;
    private final ModeSetting u = this.addSetting(new ModeSetting("Pet", "Companion style", "Tung Tung Tung Sahur", "Dragon", "Jellyfish", "Rune Orb", "Ghost", "Tung Tung Tung Sahur"));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Realism", "Detailed anatomy, natural finishes and reactive gaze", false));
    private final ModeSetting b = this.addSetting(new ModeSetting("Realistic Pet", "Detailed companion style", "Tung Tung Tung Sahur", "Dragon", "Jellyfish", "Rune Orb", "Bee", "Ghost", "Tung Tung Tung Sahur"));
    private final NumberSetting j = this.addSetting(new NumberSetting("Realistic Size", "Detailed companion size", 1.0, 0.5, 2.5, 0.05));
    private final NumberSetting S = this.addSetting(new NumberSetting("Size", "Pet size", 1.3, 0.5, 2.5, 0.05));
    private final ModeSetting H = this.addSetting(new ModeSetting("Position", "Where the companion follows", "Shoulder", "Shoulder", "Orbit", "Behind"));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Sparkle trail", "Sparks follow the companion", true));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("In first person", "Show the companion in first person", true));
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Speech bubbles", "Show notifications above an on-screen companion", true));
    private final ModeSetting m = this.addSetting(new ModeSetting("Color mode", "Realistic companion palette", "Natural", "Natural", "Theme", "Custom"));
    private final ColorSetting n = this.addSetting(new ColorSetting("Custom color", "Realistic companion glow", -1459895));
    private final Map<String, Finish> B = new LinkedHashMap<String, Finish>();
    private final ArrayDeque<Bubble> l = new ArrayDeque();
    private Bubble K;
    private long O;
    private final Companion p = G ? null : new com.blacklist.loader.features.render.rb();

    public Pets() {
        super("Pets", "A little pet that follows you around and talks in speech bubbles. Only you can see it", Category.RENDER, -1);
        c = this;
        this.u.visibleWhen(() -> (Boolean)this.L.getValue() == false);
        this.S.visibleWhen(() -> (Boolean)this.L.getValue() == false);
        this.b.visibleWhen(() -> (Boolean)this.L.getValue());
        this.j.visibleWhen(() -> (Boolean)this.L.getValue());
        this.B.put("Dragon", new Finish(this, "Dragon", 50, "Scales", "Obsidian", "Gold"));
        this.B.put("Jellyfish", new Finish(this, "Jellyfish", 70, "Glass", "Energy", "Crystal"));
        this.B.put("Rune Orb", new Finish(this, "Rune Orb", 70, "Glass", "Crystal", "Obsidian"));
        this.B.put("Ghost", new Finish(this, "Ghost", 50, "Wisp", "Silk", "Glass"));
        this.T.onChange(bl -> {
            if (!bl.booleanValue()) {
                this.r2();
                this.l.clear();
                this.K = null;
            }
        });
        this.m.visibleWhen(() -> (Boolean)this.L.getValue() != false && !Pets.staticModel((String)this.b.getValue()));
        this.n.visibleWhen(() -> this.m.isVisible() && this.m.is("Custom"));
    }

    public static Pets getInstance() {
        return c;
    }

    public List<Setting<?>> companionSettings() {
        return List.of(this.L, this.u, this.b, this.S, this.j);
    }

    public List<Setting<?>> followSettings() {
        return List.of(this.H, this.x, this.s, this.T);
    }

    public List<Setting<?>> finishSettings() {
        ArrayList<Setting<?>> arrayList = new ArrayList<>(List.of(this.m, this.n));
        for (Finish finish : this.B.values()) {
            arrayList.addAll(List.of(finish.material, finish.natural, finish.color));
        }
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> glowSettings() {
        ArrayList<Setting<?>> arrayList = new ArrayList<>();
        for (Finish finish : this.B.values()) {
            arrayList.addAll(List.of(finish.glow, finish.glowColor));
        }
        return List.copyOf(arrayList);
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.debug("Pets", "Local companion activated: {}", this.u.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        this.r2();
        this.l.clear();
        this.K = null;
        Companion companion = this.m();
        if (companion != null) {
            companion.clear();
        }
    }

    private void r2() {
        long l;
        Bubble bubble = this.K;
        long l2 = this.O;
        List<Bubble> list = List.copyOf(this.l);
        this.K = null;
        this.l.clear();
        if (bubble != null && (l = bubble.duration - (System.nanoTime() - l2) / 1000000L) > 0L) {
            RenderServices.restoreNotification(bubble.title, bubble.text, bubble.type, l);
        }
        for (Bubble bubble2 : list) {
            RenderServices.restoreNotification(bubble2.title, bubble2.text, bubble2.type, bubble2.duration);
        }
    }

    public void react() {
        if (!this.isRuntimeActive()) {
            return;
        }
        Companion companion = this.m();
        if (companion != null) {
            companion.react(1.5, true);
        }
    }

    public void prepare(float f, CameraRenderState cameraRenderState) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            Companion companion = this.m();
            if (companion != null) {
                companion.prepare(null, f, cameraRenderState);
            }
            return;
        }
        Companion companion = this.s();
        if (companion != null && companion.prepare(this.r(), f, cameraRenderState)) {
            this.r2();
            this.l.clear();
            this.K = null;
        }
    }

    public Companion.Look menuLook() { return isOperational()?r():null; }

    private Companion.Look r() {
        double d;
        int n;
        int n2;
        boolean bl = (Boolean)this.L.getValue();
        String string = bl ? (String)this.b.getValue() : (String)this.u.getValue();
        boolean bl2 = Pets.staticModel(string);
        Finish finish = this.B.getOrDefault(string, this.B.get("Dragon"));
        if (bl2) {
            n2 = -1;
            n = Theme.accent;
            d = (Boolean)this.s.getValue() != false ? 0.5 : 0.0;
        } else if (bl) {
            int n3;
            n2 = n3 = (switch (string) {
                case "Dragon" -> -10976403;
                case "Ghost" -> -1840922;
                case "Jellyfish" -> -7288099;
                case "Rune Orb" -> -4025601;
                default -> -2116013;
            });
            n = switch ((String)this.m.getValue()) {
                case "Theme" -> Theme.accent;
                case "Custom" -> (Integer)this.n.getValue();
                default -> n3;
            };
            d = 0.6;
        } else {
            n2 = finish.body();
            n = finish.glowColor();
            d = (Double)finish.glow.getValue() / 100.0;
        }
        return new Companion.Look(string, bl, bl2, Pets.visualScale(string, bl ? (Double)this.j.getValue() : (Double)this.S.getValue()), (String)this.H.getValue(), (Boolean)this.s.getValue(), (Boolean)this.x.getValue(), (String)finish.material.getValue(), n2, n, d);
    }

    public static double visualScale(String string, double d) {
        return d * (string.equals("Tung Tung Tung Sahur") ? 1.2 : 1.0);
    }

    static boolean staticModel(String string) {
        return string.equals("Tung Tung Tung Sahur");
    }

    public boolean preparedGlowing() {
        Companion companion = this.m();
        return companion != null && companion.glowing();
    }

    public void render(Render3D render3D, boolean bl) {
        Companion companion = this.m();
        if (companion != null) {
            companion.render(render3D, bl);
        }
    }

    private ProjectedBox.Label W() {
        Companion companion = this.m();
        return companion == null ? null : companion.label();
    }

    private long C() {
        Companion companion = this.m();
        return companion == null ? 0L : companion.visibleAt();
    }

    public boolean acceptNotification(String string, String string2, String string3, long l) {
        int n;
        switch (string3) {
            case "WARNING": {
                n = -996986;
                break;
            }
            case "DANGER": {
                n = -1415819;
                break;
            }
            default: {
                n = Theme.accent;
            }
        }
        if (!this.isRuntimeActive() || !VisualRuntime.available() || Pets.getMc().options.hudHidden || RenderServices.clickGui(Pets.getMc().currentScreen) || !((Boolean)this.T.getValue()).booleanValue() || this.W() == null || System.nanoTime() - this.C() > 250000000L) {
            return false;
        }
        this.l.removeIf(bubble -> bubble.title.equals(string));
        if (this.K != null && this.K.title.equals(string)) {
            this.K = null;
        }
        this.l.addLast(new Bubble(string, string2 == null ? "" : string2, n, Math.max(0L, l), string3));
        while (this.l.size() > 4) {
            this.l.removeFirst();
        }
        Companion object = this.m();
        if (object != null) {
            object.react(0.6, false);
        }
        return true;
    }

    public void dismissNotification(String string) {
        this.l.removeIf(bubble -> bubble.title.equals(string));
        if (this.K != null && this.K.title.equals(string)) {
            this.K = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderHud(DrawContext drawContext) {
        ProjectedBox.Label label = this.W();
        if (!this.isRuntimeActive() || !((Boolean)this.T.getValue()).booleanValue() || label == null) {
            return;
        }
        long l = System.nanoTime();
        if (this.K != null && (l - this.O) / 1000000L > this.K.duration + 220L) {
            this.K = null;
        }
        if (this.K == null && !this.l.isEmpty()) {
            this.K = this.l.removeFirst();
            this.O = l;
        }
        if (this.K == null) {
            return;
        }
        double d = (double)(l - this.O) / 1000000.0;
        double d2 = Math.clamp(d / 120.0, 0.0, 1.0) * (1.0 - Math.clamp((d - (double)this.K.duration) / 220.0, 0.0, 1.0));
        double d3 = Math.clamp(d / 220.0, 0.0, 1.0);
        double d4 = 1.0 + 2.70158 * Math.pow(d3 - 1.0, 3.0) + 1.70158 * Math.pow(d3 - 1.0, 2.0);
        String string = FontManager.ellipsis(this.K.title, 220, FontManager.Weight.MEDIUM);
        String string2 = FontManager.ellipsis(this.K.text, 220, FontManager.Weight.REGULAR);
        int n = Math.max(90, Math.max(FontManager.width(string, FontManager.Weight.MEDIUM), FontManager.width(string2)) + 24);
        int n2 = Math.clamp((long)Math.round(label.x() - (float)n / 2.0f), 4, Math.max(4, Pets.getMc().getWindow().getScaledWidth() - n - 4));
        int n3 = Math.max(4, Math.round(label.y()) - 42);
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(label.x(), label.y());
            drawContext.getMatrices().scale((float)d4, (float)d4);
            drawContext.getMatrices().translate(-label.x(), -label.y());
            Render2D.rounded(drawContext, n2, n3, n, 34.0f, 7.0f, ColorUtil.fade(-185207568, d2));
            int n4 = Math.clamp((long)Math.round(label.x()), n2 + 10, n2 + n - 10);
            for (int i = 0; i < 6; ++i) {
                drawContext.fill(n4 - 5 + i, n3 + 34 + i, n4 + 5 - i, n3 + 35 + i, ColorUtil.fade(-185207568, d2));
            }
            Render2D.rounded(drawContext, n2 + 8, n3 + 9, 3.0f, 3.0f, 1.0f, ColorUtil.fade(this.K.color, d2));
            FontManager.draw(drawContext, string, n2 + 16, n3 + 5, ColorUtil.fade(-14539990, d2), FontManager.Weight.MEDIUM);
            FontManager.draw(drawContext, string2, n2 + 8, n3 + 19, ColorUtil.fade(-11381667, d2));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private Companion s() {
        return G ? (d == null ? null : d.get()) : this.p;
    }

    private Companion m() {
        return G ? (g == null ? null : g.get()) : this.p;
    }

    public static void useStreamedCompanion(Supplier<Companion> supplier, Supplier<Companion> supplier2) {
        if (!G) {
            throw new IllegalStateException("The streamed Pets host requires its bootstrap marker");
        }
        d = Objects.requireNonNull(supplier);
        g = Objects.requireNonNull(supplier2);
    }

    private final class Finish {
        final ModeSetting material;
        final BooleanSetting natural;
        final ColorSetting color;
        final NumberSetting glow;
        final ColorSetting glowColor;

        Finish(Pets pets, String string, int n, String ... stringArray) {
            this.material = (ModeSetting)pets.addSetting(new ModeSetting(string + " finish", "Companion surface finish", stringArray[0], stringArray));
            this.natural = (BooleanSetting)pets.addSetting(new BooleanSetting(string + " natural colours", "Use the finish palette", false));
            this.color = (ColorSetting)pets.addSetting(new ColorSetting(string + " colour", "Main companion color", -1459895));
            this.glow = (NumberSetting)pets.addSetting(new NumberSetting(string + " glow", "Magic glow strength in percent", n, 0.0, 100.0, 5.0));
            this.glowColor = (ColorSetting)pets.addSetting(new ColorSetting(string + " glow colour", "Companion glow color", -1459895));
            this.material.visibleWhen(() -> pets.u.is(string) && (Boolean)pets.L.getValue() == false);
            this.natural.visibleWhen(() -> this.material.isVisible());
            this.color.visibleWhen(() -> this.material.isVisible() && (Boolean)this.natural.getValue() == false);
            this.glow.visibleWhen(() -> this.material.isVisible());
            this.glowColor.visibleWhen(() -> this.material.isVisible() && (Double)this.glow.getValue() > 0.0);
        }

        int body() {
            int n;
            if (((Boolean)this.natural.getValue()).booleanValue()) {
                n = switch ((String)this.material.getValue()) {
                    case "Scales" -> -10252932;
                    case "Obsidian" -> -13356471;
                    case "Gold" -> -2247330;
                    case "Energy" -> -5341185;
                    case "Crystal" -> -6496791;
                    case "Wisp" -> -2037525;
                    case "Silk" -> -4412714;
                    default -> -5054483;
                };
            } else {
                n = ((Integer)this.color.getValue()).equals(this.color.getDefaultValue()) ? Theme.accent : (Integer)this.color.getValue();
            }
            return switch ((String)this.material.getValue()) {
                case "Gold" -> ColorUtil.mix(n, -12168, 0.4);
                case "Obsidian" -> ColorUtil.mix(n, -15724259, 0.65);
                case "Crystal" -> ColorUtil.mix(n, -1639937, 0.25);
                case "Silk" -> ColorUtil.mix(n, -1122056, 0.18);
                default -> n;
            };
        }

        int glowColor() {
            return ((Integer)this.glowColor.getValue()).equals(this.glowColor.getDefaultValue()) ? Theme.accent : (Integer)this.glowColor.getValue();
        }
    }

    private record Bubble(String title, String text, int color, long duration, String type) {
    }
}


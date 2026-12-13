/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.render.CrosshairFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.module.modules.render;

import com.google.gson.JsonObject;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.loader.CrosshairPainter;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.CrosshairDrawing;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;

public final class CustomCrosshair
extends Module {
    public static final String IMAGE = "Tung Tung";
    public static final String DRAW = "Draw Your Own";
    public static final List<String> SHAPES = List.of("67", "Draw Your Own", "Cross", "Dot", "Heart", "Crown");
    public static final List<String> STROKED = List.of("Cross");
    private static final Map<String, String> K = Map.of("6-7", "67", "Custom Image", "Tung Tung");
    private static final boolean w = CustomCrosshair.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CrosshairPainter> b;
    private static Supplier<CrosshairPainter> F;
    private static CustomCrosshair U;
    private final ModeSetting z = this.addSetting(new ModeSetting(this, "Style", "Crosshair geometry", "BL Logo", (String[])Stream.concat(SHAPES.stream(), Stream.of("BL Logo", "Tung Tung")).toArray(String[]::new)){

        @Override
        public boolean acceptsValue(String string) {
            return K.containsKey(string) || super.acceptsValue(string);
        }

        @Override
        public void setValue(String string) {
            super.setValue(K.getOrDefault(string, string));
        }
    });
    private final StringSetting k = this.addSetting(new StringSetting("Drawing", "Cells of the drawn crosshair", CrosshairDrawing.DEFAULT.encode()));
    private final NumberSetting G = this.addSetting(new NumberSetting("Size", "Shape radius; half the image width", 7.0, 2.0, 24.0, 1.0));
    private final NumberSetting T = this.addSetting(new NumberSetting("Thickness", "Line width", 1.0, 1.0, 5.0, 1.0));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Theme Color", "Follow the interface accent color", true));
    private final ColorSetting i = this.addSetting(new ColorSetting("Color", "Crosshair color and opacity", -16737281));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Outline", "Thin dark contour for bright and dark scenery", false));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Spin", "Continuously rotate the crosshair", true));
    private final NumberSetting D = this.addSetting(new NumberSetting("Spin Speed", "Degrees per second", 180.0, 30.0, 720.0, 15.0));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("Click Spin", "Turn a quarter on each left click", false));
    private final NumberSetting N = this.addSetting(new NumberSetting("Click Spin Time", "Milliseconds per quarter turn", 350.0, 100.0, 1000.0, 25.0));
    private final CrosshairPainter h = w ? null : new com.blacklist.loader.features.render.rt();
    private String t;
    private CrosshairDrawing P = CrosshairDrawing.DEFAULT;

    public CustomCrosshair() {
        super("CustomCrosshair", "Change how your crosshair looks", Category.RENDER, -1);
        U = this;
        this.D.visibleWhen(this.x::getValue);
        this.i.visibleWhen(() -> (Boolean)this.L.getValue() == false);
        this.N.visibleWhen(this.Q::getValue);
        this.T.visibleWhen(() -> STROKED.contains(this.z.getValue()));
        this.v.visibleWhen(() -> !this.z.is(IMAGE) && !this.z.is("BL Logo"));
        this.k.visibleWhen(() -> false);
        this.z.onChange(string -> BlacklistLog.info("Crosshair", "Style selected: {}", string));
        this.x.onChange(bl -> BlacklistLog.info("Crosshair", "Spin {}", bl != false ? "enabled" : "disabled"));
        this.Q.onChange(bl -> {
            this.Y();
            BlacklistLog.info("Crosshair", "Click Spin {}", bl != false ? "enabled" : "disabled");
        });
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"customcrosshair"), (drawContext, renderTickCounter) -> {
            Object object;
            Screen screen;
            MinecraftClient minecraftClient = CustomCrosshair.getMc();
            if (!(this.isOperational() && this.isInGame() && this.t() != null && !minecraftClient.options.hudHidden && minecraftClient.options.getPerspective().isFirstPerson() && (minecraftClient.currentScreen == null || minecraftClient.currentScreen.getClass() == ChatScreen.class || (screen = minecraftClient.currentScreen) instanceof HudEditorScreen && ((HudEditorScreen)(object = (HudEditorScreen)screen)).livePreview()))) {
                return;
            }
            if ((drawContext = StreamProofRuntime.route(drawContext, false, false)) == null) {
                return;
            }
            HudOverlay.beginFrame(drawContext);
            object = HudOverlay.element("crosshair");
            if (((HudOverlay.Element)object).hidden()) {
                return;
            }
            ((HudOverlay.Element)object).fit(minecraftClient.getWindow().getScaledWidth(), minecraftClient.getWindow().getScaledHeight());
            ((HudOverlay.Element)object).begin(drawContext, ((HudOverlay.Element)object).x(minecraftClient.getWindow().getScaledWidth()), ((HudOverlay.Element)object).y(minecraftClient.getWindow().getScaledHeight()));
            try {
                this.E(drawContext, ((HudOverlay.Element)object).x(minecraftClient.getWindow().getScaledWidth()) + ((HudOverlay.Element)object).width / 2, ((HudOverlay.Element)object).y(minecraftClient.getWindow().getScaledHeight()) + ((HudOverlay.Element)object).height / 2);
            }
            finally {
                ((HudOverlay.Element)object).end(drawContext);
            }
        });
    }

    public static void preview(DrawContext drawContext, int n, int n2) {
        if (U != null) {
            U.t(drawContext, n, n2, true);
        }
    }

    public static int previewRadius() {
        CrosshairPainter crosshairPainter;
        CrosshairPainter crosshairPainter2 = crosshairPainter = U == null ? null : U.t();
        if (crosshairPainter == null) {
            return 10;
        }
        return U.Z(crosshairPainter);
    }

    private int Z(CrosshairPainter crosshairPainter) {
        return crosshairPainter.radius(this.z.is(IMAGE), (String)this.z.getValue(), ((Double)this.G.getValue()).intValue(), ((Double)this.T.getValue()).intValue(), (Boolean)this.v.getValue(), (Boolean)this.x.getValue() != false || (Boolean)this.Q.getValue() != false);
    }

    public List<Setting<?>> shapeSettings() {
        return List.of(this.z, this.k, this.G, this.T);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.L, this.i, this.v, this.x, this.D, this.Q, this.N);
    }

    public boolean usesImage() {
        return this.z.is(IMAGE);
    }

    public boolean drawsOwn() {
        return this.z.is(DRAW);
    }

    public CrosshairDrawing drawing() {
        String string = (String)this.k.getValue();
        if (!string.equals(this.t)) {
            this.t = string;
            try {
                this.P = CrosshairDrawing.decode(string);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                this.P = CrosshairDrawing.DEFAULT;
                BlacklistLog.warn("Crosshair", "Saved drawing is unreadable ({}); showing the default until it is edited", illegalArgumentException.getMessage());
            }
        }
        return this.P;
    }

    public void paint(int n, int n2, boolean bl) {
        CrosshairDrawing crosshairDrawing = this.drawing().with(n, n2, bl);
        if (crosshairDrawing != this.P) {
            this.k.setValue(crosshairDrawing.encode());
        }
    }

    public void clearDrawing() {
        this.k.setValue(CrosshairDrawing.EMPTY.encode());
        BlacklistLog.info("Crosshair", "Drawing cleared", new Object[0]);
    }

    public static void migrate(JsonObject jsonObject) {
        if (jsonObject.has("Style") && jsonObject.get("Style").isJsonPrimitive()) {
            String style = jsonObject.get("Style").getAsString();
            if (style.equals("Hex Star") || style.equals("Star of David") || style.equals("Star")) jsonObject.addProperty("Style", "Cross");
        }
        if (jsonObject.has("Theme Color") || !jsonObject.has("Color")) {
            return;
        }
        try {
            int n = (int)jsonObject.get("Color").getAsDouble();
            jsonObject.addProperty("Theme Color", Boolean.valueOf(n == -1381654 || n == Theme.accent));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    private int q() {
        return (Boolean)this.L.getValue() != false ? Theme.accent | 0xFF000000 : (Integer)this.i.getValue();
    }

    public int canvasColor() {
        return this.q() | 0xFF000000;
    }

    @Override
    public void onEnable() {
        CrosshairPainter crosshairPainter = this.s();
        if (crosshairPainter != null) {
            crosshairPainter.reset();
        }
    }

    @Override
    public void onDisable() {
        CrosshairPainter crosshairPainter = this.s();
        if (crosshairPainter != null) {
            crosshairPainter.close();
        }
    }

    public static void click(int n) {
        CustomCrosshair customCrosshair;
        block5: {
            block4: {
                customCrosshair = U;
                if (n != 0 || customCrosshair == null || !customCrosshair.isOperational() || !((Boolean)customCrosshair.Q.getValue()).booleanValue()) break block4;
                if (customCrosshair.getMc().player == null) break block4;
                if (customCrosshair.getMc().currentScreen == null) break block5;
            }
            return;
        }
        CrosshairPainter crosshairPainter = customCrosshair.t();
        if (crosshairPainter != null) {
            crosshairPainter.queueTurn(System.nanoTime(), (Double)customCrosshair.N.getValue() / 1000.0);
        }
    }

    private void Y() {
        CrosshairPainter crosshairPainter = this.s();
        if (crosshairPainter != null) {
            crosshairPainter.resetTurn();
        }
    }

    private double n() {
        CrosshairPainter crosshairPainter = this.t();
        return crosshairPainter == null ? 0.0 : crosshairPainter.spin((Boolean)this.x.getValue(), (Double)this.D.getValue());
    }

    private void E(DrawContext drawContext, int n, int n2) {
        this.t(drawContext, n, n2, false);
    }

    private void t(DrawContext drawContext, int n, int n2, boolean bl) {
        CrosshairPainter crosshairPainter = this.t();
        if (crosshairPainter == null) {
            return;
        }
        MinecraftClient minecraftClient = CustomCrosshair.getMc();
        int n3 = ((Double)this.G.getValue()).intValue();
        int n4 = ((Double)this.T.getValue()).intValue();
        int n5 = this.q();
        boolean bl2 = this.z.is(IMAGE);
        crosshairPainter.prepare(drawContext, bl2, n3, bl);
        if (!bl && n5 >>> 24 != 0) {
            HudOverlay.Element element = HudOverlay.element("crosshair");
            int n6 = this.Z(crosshairPainter);
            HudOverlay.recordRendered(element, new HudPlacement.Bounds(element.x(minecraftClient.getWindow().getScaledWidth()) + (int)Math.floor(((double)element.width / 2.0 - (double)n6) * element.scale()), element.y(minecraftClient.getWindow().getScaledHeight()) + (int)Math.floor(((double)element.height / 2.0 - (double)n6) * element.scale()), (int)Math.ceil((double)(2 * n6) * element.scale()), (int)Math.ceil((double)(2 * n6) * element.scale())));
        }
        double d = this.n() + crosshairPainter.turnAngle((Boolean)this.Q.getValue(), (Double)this.N.getValue() / 1000.0);
        crosshairPainter.draw(drawContext, n, n2, bl2, (String)this.z.getValue(), n3, n4, this.drawing(), n5, (Boolean)this.v.getValue(), d, bl);
    }

    public static boolean isActive() {
        return U != null && U.isOperational() && U.t() != null;
    }

    private CrosshairPainter t() {
        return w ? (b == null ? null : b.get()) : this.h;
    }

    private CrosshairPainter s() {
        return w ? (F == null ? null : F.get()) : this.h;
    }

    public static void useStreamedPainter(Supplier<CrosshairPainter> supplier, Supplier<CrosshairPainter> supplier2) {
        if (!w) {
            throw new IllegalStateException("The streamed Custom Crosshair host requires its bootstrap marker");
        }
        b = Objects.requireNonNull(supplier);
        F = Objects.requireNonNull(supplier2);
    }
}


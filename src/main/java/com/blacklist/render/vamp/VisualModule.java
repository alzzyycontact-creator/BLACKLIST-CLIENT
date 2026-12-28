package com.blacklist.render.vamp;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;


public abstract class VisualModule {
    public final String name;
    public final String description;
    public final Map<String, VSetting> settings = new LinkedHashMap<>();

    /** Set by the Vamp bridge: true while the module is switched on in the menu. */
    BooleanSupplier active = () -> false;

    // colour, driven by the bridge's "Color Mode" (0 = custom, 1 = theme accent, 2 = rainbow) and "Color" settings
    private boolean hasColor = false;
    int defaultRgb = 0xFFFFFF;
    int colorMode = 1;
    int customRgb = 0xFFFFFF;

    protected VisualModule(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public boolean isActive() {
        try {
            return active.getAsBoolean();
        } catch (Throwable t) {
            return false;
        }
    }

    protected void num(String n, double def, double min, double max, double step) {
        settings.put(n, VSetting.num(n, def, min, max, step));
    }

    protected void bool(String n, boolean def) {
        settings.put(n, VSetting.bool(n, def));
    }

    protected void mode(String n, int def, String... options) {
        settings.put(n, VSetting.mode(n, def, options));
    }

    /** Show setting `n` only while toggle `dep` is ON. */
    protected void req(String n, String dep) {
        settings.get(n).requires = dep;
    }

    /** Show setting `n` only while mode `dep` equals option index `val`. */
    protected void reqIs(String n, String dep, int val) {
        settings.get(n).requires = dep;
        settings.get(n).requiresValue = val;
    }

    /** Index of a mode setting. */
    public int m(String n) {
        return (int) Math.round(settings.get(n).value);
    }

    /** This visual has a colour: the menu shows a colour picker with Custom / Theme / Rainbow. */
    protected void color(int r, int g, int b) {
        hasColor = true;
        defaultRgb = (r << 16) | (g << 8) | b;
        customRgb = defaultRgb;
    }

    public boolean hasColor() {
        return hasColor;
    }

    public double v(String n) {
        return settings.get(n).value;
    }

    public boolean b(String n) {
        return settings.get(n).on();
    }

    /** Current colour as 0xRRGGBB. phase (0..1) shifts the hue in rainbow mode. */
    public int rgb(double phase) {
        if (colorMode == 2) {
            double h = ((System.currentTimeMillis() / 4000.0) + phase) % 1.0;
            return Gfx.hsv(h, 0.65, 1.0);
        }
        if (colorMode == 1) {
            return com.blacklist.render.Theme.accent & 0xFFFFFF;
        }
        return customRgb;
    }

    public void reset() {}

    /** Called every client tick (20/s) while enabled. */
    public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity player) {}

    /** Called every frame while enabled. Emit geometry with Gfx. t = seconds, pt = partial tick. */
    public abstract void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity player, float pt, double t);
}

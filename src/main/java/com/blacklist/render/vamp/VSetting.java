package com.blacklist.render.vamp;

/**
 * One adjustable value of a visual: slider, on/off toggle or a mode list.
 * The Vamp menu shows each of these as a real Vamp setting (see VisualBridgeModule) and copies
 * the chosen value back here before every tick and frame.
 */
public final class VSetting {
    public final String name;
    public final double min, max, step;
    public final boolean toggle;
    public final double defaultValue;
    public double value;
    /** If set, this setting is only shown while the setting with this name is ON (or equals requiresValue). */
    public String requires = null;
    public int requiresValue = -1;
    /** Labels for a mode setting (value = index). */
    public String[] options = null;

    private VSetting(String name, double def, double min, double max, double step, boolean toggle) {
        this.name = name;
        this.value = def;
        this.defaultValue = def;
        this.min = min;
        this.max = max;
        this.step = step;
        this.toggle = toggle;
    }

    public static VSetting num(String name, double def, double min, double max, double step) {
        return new VSetting(name, def, min, max, step, false);
    }

    public static VSetting bool(String name, boolean def) {
        return new VSetting(name, def ? 1 : 0, 0, 1, 1, true);
    }

    public static VSetting mode(String name, int def, String... options) {
        VSetting s = new VSetting(name, def, 0, options.length - 1, 1, false);
        s.options = options;
        return s;
    }

    public boolean on() {
        return value > 0.5;
    }
}

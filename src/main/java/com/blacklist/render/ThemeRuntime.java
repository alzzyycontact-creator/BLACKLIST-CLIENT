package com.blacklist.render;

import java.util.Locale;

/**
 * Holds the selected {@link ThemePreset} and applies it to the global colours.
 *
 * <p>Kept separate from {@link Theme} because that class is a bag of mutable colours that
 * every screen reads directly, while this one is the small amount of state behind them.
 * The distinction matters for save and load: only the preset name and the two optional
 * overrides are persisted, and everything else is re-derived on the next frame.
 *
 * <p>A player can also pick two colours by hand instead of a preset. In that case the
 * preset is still recorded, so clearing the overrides returns to a known theme rather than
 * to whatever the last manual colour happened to be.
 */
public final class ThemeRuntime {
    private static ThemePreset preset = ThemePreset.GRAPHITE;
    private static Integer customAccent;
    private static Integer customSecondary;

    private ThemeRuntime() {
    }

    public static ThemePreset preset() {
        return preset;
    }

    /**
     * Switches to a preset and drops any manual colours.
     *
     * <p>Dropping them is deliberate: a theme button that leaves half the old colours in
     * place looks broken, so choosing a preset always means a fully coherent look.
     */
    public static void preset(ThemePreset next) {
        preset = next == null ? ThemePreset.GRAPHITE : next;
        customAccent = null;
        customSecondary = null;
        apply();
    }

    /** Sets a manual accent, keeping the preset for its label and surfaces. */
    public static void accent(int argb) {
        customAccent = argb;
        apply();
    }

    /** Sets a manual secondary, used by gradients and the glint fallback. */
    public static void secondary(int argb) {
        customSecondary = argb;
        apply();
    }

    public static boolean custom() {
        return customAccent != null || customSecondary != null;
    }

    public static int accent() {
        return customAccent != null ? customAccent : preset.accent();
    }

    public static int secondary() {
        return customSecondary != null ? customSecondary : preset.secondary();
    }

    /** Whether the current combination wants inverted surfaces. */
    public static boolean light() {
        return preset.light();
    }

    /**
     * Writes the current accent and secondary into {@link Theme}.
     *
     * <p>Called on every theme change, on load, and once at startup. Cheap enough that the
     * HUD editor can call it while the player drags a colour picker.
     */
    public static void apply() {
        Theme.accent = accent();
        Theme.secondary = secondary();
    }

    /** Cycles to the next preset, for a keybind or a HUD button. */
    public static void cycle() {
        preset(preset.next());
    }

    /** The value persisted in the config file. */
    public static String saveName() {
        return preset.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Restores a saved theme, tolerating an absent or stale entry.
     *
     * <p>An unknown name falls back to Graphite rather than throwing, which keeps an old
     * config from breaking the interface after a preset is renamed.
     */
    public static void load(String name, Integer savedAccent, Integer savedSecondary) {
        preset = ThemePreset.byName(name);
        customAccent = savedAccent;
        customSecondary = savedSecondary;
        apply();
    }
}

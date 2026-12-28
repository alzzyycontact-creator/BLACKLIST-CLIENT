package com.blacklist.render;

/**
 * The client's colour themes.
 *
 * <p>Each theme is an accent plus a secondary, and everything else in the interface already
 * derives from those two: {@code Theme.workspace} tints its panels from the accent, the HUD
 * glow follows it, and the module list edge picks it up. So a theme is two integers rather
 * than a full palette, which keeps the whole UI consistent without every screen needing to
 * know about it.
 *
 * <p>The light themes flip the surface colours as well, because deriving a light interface
 * from a dark accent produces muddy mid-greys; {@link #light()} says which ones need that.
 */
public enum ThemePreset {
    /** The stock look: cool graphite with a pale accent. */
    GRAPHITE("Graphite", 0xFFE6E8EC, 0xFF9AA3B2, false),
    /** Deep blue, the calm default for long sessions. */
    OCEAN("Ocean", 0xFF4FA8FF, 0xFF7FD4FF, false),
    /** Our own purple, matching the launcher icon. */
    BLACKLIST("BlackList", 0xFFB07CFF, 0xFF7A5CFF, false),
    /** Warm amber, easy on the eyes at night. */
    EMBER("Ember", 0xFFFFB454, 0xFFFF7A45, false),
    /** Acid green, the classic client colour. */
    TOXIC("Toxic", 0xFF7CF29A, 0xFF3FD97A, false),
    /** Crimson, for a hostile look. */
    CRIMSON("Crimson", 0xFFFF5A6E, 0xFFFF8A6B, false),
    /** Pink and cyan, deliberately loud. */
    NEON("Neon", 0xFFFF5FD2, 0xFF4FF0FF, false),
    /** Clean white surfaces with a blue accent. */
    DAYLIGHT("Daylight", 0xFF3D7BFF, 0xFF6FA3FF, true),
    /** Paper and ink, for screenshots. */
    PAPER("Paper", 0xFF2B2B2B, 0xFF6B6B6B, true),
    /** Autumn browns and gold. */
    SANDSTONE("Sandstone", 0xFFD9A86C, 0xFFB57A45, false),
    /** Cold violet, close to our glint amethyst preset. */
    AMETHYST("Amethyst", 0xFFC08CFF, 0xFF7B4FD8, false),
    /** Sea green and brass. */
    VERDIGRIS("Verdigris", 0xFF4FD8B4, 0xFF3FA37F, false),
    /** Near monochrome, for a minimal HUD. */
    ASH("Ash", 0xFFCFCFCF, 0xFF8A8A8A, false);

    private final String label;
    private final int accent;
    private final int secondary;
    private final boolean light;

    ThemePreset(String label, int accent, int secondary, boolean light) {
        this.label = label;
        this.accent = accent;
        this.secondary = secondary;
        this.light = light;
    }

    public String label() {
        return label;
    }

    public int accent() {
        return accent;
    }

    public int secondary() {
        return secondary;
    }

    /** Whether the surface colours should invert for this theme. */
    public boolean light() {
        return light;
    }

    /** The next theme in the list, wrapping, for a cycle keybind. */
    public ThemePreset next() {
        ThemePreset[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    /** Looks a theme up by name, falling back to Graphite so a stale config still loads. */
    public static ThemePreset byName(String name) {
        if (name != null) {
            for (ThemePreset preset : values()) {
                if (preset.name().equalsIgnoreCase(name) || preset.label.equalsIgnoreCase(name)) {
                    return preset;
                }
            }
        }
        return GRAPHITE;
    }

    /**
     * Applies this theme to the global {@link Theme} colours.
     *
     * <p>Only the accent and secondary are written; the derived surfaces are recomputed by
     * {@code Theme.workspace} every frame, so a theme change takes effect on the next frame
     * without any screen needing to be rebuilt.
     */
    public void apply() {
        Theme.accent = accent;
        Theme.secondary = secondary;
    }
}

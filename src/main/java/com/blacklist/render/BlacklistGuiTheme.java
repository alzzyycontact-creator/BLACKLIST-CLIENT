package com.blacklist.render;

import com.blacklist.config.MenuPreferences;
import java.util.Arrays;
import java.util.List;

/** Coordinated palettes for the single BlackList GUI, not separate layouts. */
public enum BlacklistGuiTheme {
    VIOLET("BlackList Violet", 0xFF9B5CFF, 0xFF5CC8FF, 0xFF181322, 0xFF241C31),
    MIDNIGHT("Midnight Blue", 0xFF6EA8FF, 0xFF72E2D5, 0xFF101923, 0xFF1C2938),
    JADE("Jade", 0xFF67DDB1, 0xFF8EC9FF, 0xFF101E1B, 0xFF1C302A),
    EMBER("Ember", 0xFFFFAD70, 0xFFFF718F, 0xFF241813, 0xFF35251D);

    private final String label;
    private final int accent, secondary, base, card;

    BlacklistGuiTheme(String label, int accent, int secondary, int base, int card) {
        this.label = label; this.accent = accent; this.secondary = secondary;
        this.base = base; this.card = card;
    }

    public String label() { return label; }
    public int accent() { return accent; }
    public static List<String> labels() { return Arrays.stream(values()).map(BlacklistGuiTheme::label).toList(); }
    public static BlacklistGuiTheme named(String label) {
        return Arrays.stream(values()).filter(theme -> theme.label.equals(label)).findFirst().orElse(VIOLET);
    }
    public void apply(MenuPreferences preferences) {
        preferences.clickGuiTheme = label;
        preferences.clickGuiGradient = false;
        Theme.accent = accent;
        Theme.secondary = secondary;
    }
    public Colors colors(boolean light) {
        if (light) return new Colors(0xFFF3F1F8, 0xFFFEFDFF, 0xFFE5E1EF, 0xFF24212D, 0xFF61596F);
        return new Colors(base, card, ColorUtil.mix(card, 0xFFFFFFFF, .07), 0xFFF4F1FA, 0xFFB7AEC8);
    }
    public record Colors(int window, int card, int hover, int text, int muted) { }
}

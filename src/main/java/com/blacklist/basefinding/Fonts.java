package com.blacklist.basefinding;

/**
 * Font faces the label code can ask for.
 *
 * <p>The original shipped four faces. This client has one, so every name resolves to it
 * rather than to a fallback that silently draws nothing: a label in the wrong face is
 * readable, a label in no face is not.
 */
public final class Fonts {
    private Fonts() {
    }

    public static String bold(String text) {
        return text;
    }

    public static String serif(String text) {
        return text;
    }

    public static String serifItalic(String text) {
        return text;
    }

    public static String sans(String text) {
        return text;
    }
}

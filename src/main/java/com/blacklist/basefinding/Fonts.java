package com.blacklist.basefinding;

import net.minecraft.text.Text;

/**
 * Font faces the label code can ask for.
 *
 * <p>The original shipped four faces; this client has one. Every name returns the text
 * unchanged rather than a differently styled host, because a label in the wrong face is
 * readable and a label rendered through a face that does not exist is not.
 */
public final class Fonts {
    private Fonts() {
    }

    public static Text bold(String text) {
        return Text.literal(text);
    }

    public static Text serif(String text) {
        return Text.literal(text);
    }

    public static Text serifItalic(String text) {
        return Text.literal(text);
    }

    public static Text sans(String text) {
        return Text.literal(text);
    }
}

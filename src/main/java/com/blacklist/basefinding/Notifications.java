package com.blacklist.basefinding;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * The one-line notices the finders post.
 *
 * <p>The original pushed these into its own notification stack. This client has one chat,
 * and a finder's notice belongs where the player already reads: a chat line that names the
 * finder, so five finders running at once can still be told apart. The chat line is local -
 * nothing here is sent to the server.
 *
 * <p>Throttling lives here rather than at each call site because the failure mode is the
 * same for all of them: a busy area would otherwise turn one event into a hundred lines.
 */
public final class Notifications {
    /** The same message will not be repeated inside this window. */
    private static final long REPEAT_WINDOW_MS = 1500L;
    private static String lastMessage = "";
    private static long lastAt;

    private Notifications() {
    }

    /** Posts a notice attributed to a module, unless the same one was just posted. */
    public static void info(String module, String text) {
        info(module, text, true);
    }

    /**
     * Posts a notice, optionally repeating.
     *
     * <p>{@code allowRepeat} false means the window applies; true bypasses it for the cases
     * where the player explicitly asked for this one event.
     */
    public static void info(String module, String text, boolean allowRepeat) {
        if (text == null || text.isBlank()) {
            return;
        }
        long now = System.currentTimeMillis();
        String key = module + "\0" + text;
        if (!allowRepeat && key.equals(lastMessage) && now - lastAt < REPEAT_WINDOW_MS) {
            return;
        }
        lastMessage = key;
        lastAt = now;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("[" + module + "] ").formatted(Formatting.LIGHT_PURPLE)
                            .append(Text.literal(text).formatted(Formatting.WHITE)),
                    false);
        }
    }

    /** A warning in the same shape, coloured so it is not mistaken for a find. */
    public static void warn(String module, String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && text != null) {
            client.player.sendMessage(
                    Text.literal("[" + module + "] ").formatted(Formatting.LIGHT_PURPLE)
                            .append(Text.literal(text).formatted(Formatting.YELLOW)),
                    false);
        }
    }
}

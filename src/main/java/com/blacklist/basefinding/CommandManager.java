package com.blacklist.basefinding;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Where the ported finders report to.
 *
 * <p>The original had a command system of its own and the finders called it to say
 * something. The client already has chat, so this is the whole of that system reduced to
 * the one method the finders use: a local line nothing is sent to the server for.
 */
public final class CommandManager {
    private CommandManager() {
    }

    /** Writes a line to the player's chat, locally. */
    public static void say(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && message != null && !message.isBlank()) {
            client.player.sendMessage(Text.literal(message), false);
        }
    }
}

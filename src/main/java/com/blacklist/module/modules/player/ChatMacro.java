package com.blacklist.module.modules.player;

import com.blacklist.control.InputBinding;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.client.gui.screen.ChatScreen;

/** Three independent shortcuts. Preview is the default; nothing is sent without a key press. */
public final class ChatMacro extends Module {
    private final BooleanSetting instant = addSetting(new BooleanSetting("Send Instantly", "Send instead of opening the chat preview; choose keys not shared by other actions", false));
    private final StringSetting[] messages = new StringSetting[3];
    private final KeybindSetting[] keys = new KeybindSetting[3];
    private final boolean[] held = new boolean[3];
    private long lastSend;

    public ChatMacro() {
        super("Chat Macro", "Open or send a configured chat message or /command", Category.PLAYER, -1);
        for (int i = 0; i < keys.length; i++) {
            int slot = i + 1;
            messages[i] = addSetting(new StringSetting("Message " + slot, "Text or /command for this slot", "").placeholder("/say hello"));
            keys[i] = addSetting(new KeybindSetting("Key " + slot, "Shortcut for this slot; use a unique key", -1).withoutPrimaryButtons());
        }
    }

    @Override public void onEnable() {
        Arrays.fill(held, false);
        var client = getMc();
        if (client != null && client.getWindow() != null) {
            for (int i = 0; i < keys.length; i++) held[i] = InputBinding.down(client.getWindow().getHandle(), keys[i].getValue());
        }
        lastSend = 0;
    }
    @Override public void onDisable() { Arrays.fill(held, false); }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.SERVER_STATE_MODIFYING); }

    @Override public void onTick() {
        var client = getMc();
        if (client.getWindow() == null) return;
        boolean usable = client.currentScreen == null && client.getOverlay() == null && client.isWindowFocused() && !client.isPaused();
        int chosen = -1;
        for (int i = 0; i < keys.length; i++) {
            boolean down = InputBinding.down(client.getWindow().getHandle(), keys[i].getValue());
            if (usable && down && !held[i] && chosen == -1 && !messages[i].getValue().isBlank()) chosen = i;
            held[i] = down;
        }
        if (chosen < 0) return;
        String text = messages[chosen].getValue().strip();
        if (!instant.getValue()) {
            client.setScreen(new ChatScreen(text, false));
        } else if (System.nanoTime() - lastSend >= 500_000_000L) {
            if (text.startsWith("/")) {
                if (text.length() == 1) return;
                client.player.networkHandler.sendChatCommand(text.substring(1));
            } else client.player.networkHandler.sendChatMessage(text);
            lastSend = System.nanoTime();
        }
    }
}

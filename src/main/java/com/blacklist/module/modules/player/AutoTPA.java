package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.Set;
import net.minecraft.text.Text;

/** Uses ordinary chat commands; the server decides whether it supports or accepts them. */
public final class AutoTPA extends Module {
    private final StringSetting target = addSetting(new StringSetting("Player", "Minecraft player name; letters, digits and underscore", "").placeholder("Player name"));
    private final ModeSetting command = addSetting(new ModeSetting("Request", "Send /tpa or /tpahere", "TPA", "TPA", "TPA Here"));
    private final NumberSetting interval = addSetting(new NumberSetting("Interval Seconds", "Delay between requests", 30, 5, 300, 5));
    private final NumberSetting limit = addSetting(new NumberSetting("Max Requests", "Stop automatically after this many requests", 1, 1, 10, 1));
    private int ticks, sent;

    public AutoTPA() { super("Auto TPA", "Send a limited number of teleport requests to a player", Category.PLAYER, -1); }
    static boolean validTarget(String name) { return name != null && name.matches("[A-Za-z0-9_]{1,16}"); }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.SERVER_STATE_MODIFYING); }
    @Override public void onEnable() {
        ticks = 0;
        sent = 0;
        if (!validTarget(target.getValue().strip())) {
            getMc().player.sendMessage(Text.literal("Auto TPA: enter a valid player name first."), true);
            disable();
        }
    }
    // Do not resume a request sequence automatically on another server/session.
    @Override public void suspendForDisconnect() { disable(); }
    @Override public void onDisable() { ticks = sent = 0; }
    @Override public void onTick() {
        String player = target.getValue().strip();
        if (!validTarget(player)) {
            getMc().player.sendMessage(Text.literal("Auto TPA stopped: invalid player name."), true);
            disable();
            return;
        }
        if (++ticks < interval.getValue().intValue() * 20) return;
        ticks = 0;
        getMc().player.networkHandler.sendChatCommand((command.is("TPA Here") ? "tpahere " : "tpa ") + player);
        if (++sent >= limit.getValue().intValue()) disable();
    }
    @Override public String getStatus() { return isRuntimeActive() ? sent + "/" + limit.getValue().intValue() + " sent" : ""; }
}

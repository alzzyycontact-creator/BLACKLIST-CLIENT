package com.blacklist.module.modules.bot;

import com.blacklist.control.ControlServices;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.LinkedHashSet;
import java.util.Set;

/** Noble 4.2.10 tournament-trained UHC fighter, bundled as an upstream engine. */
public final class UhcBot extends NobleBotModule {
    private final ModeSetting skill = addSetting(new ModeSetting("Skill", "Noble UHC skill profile", "Pro", "Noob", "Average", "Good", "Pro", "Unbeatable"));
    private final ModeSetting style = addSetting(new ModeSetting("Playstyle", "Noble UHC combat style", "Balanced", "Balanced", "Aggressive", "Defensive", "Archer", "Trapper"));
    private final BooleanSetting trained = addSetting(new BooleanSetting("Tournament Strategy", "Apply Noble's bundled tournament-trained parameters", true));
    private final StringSetting allies = addSetting(new StringSetting("Allies", "Comma-separated players the bot never attacks", ""));
    private final StringSetting center = addSetting(new StringSetting("Arena Center", "Optional x,z position to walk to when idle", ""));
    private NobleUhcBridge bridge;

    public UhcBot() {
        super("UHC Bot", "Noble tournament-trained UHC combat, navigation, healing and utility policy");
    }

    public java.util.List<Setting<?>> profileSettings() {
        return java.util.List.of(skill, style, trained);
    }

    public java.util.List<Setting<?>> arenaSettings() {
        return java.util.List.of(allies, center);
    }

    private String allyList() {
        Set<String> names = new LinkedHashSet<>();
        MiddleClickFriend friends = ControlServices.module(MiddleClickFriend.class);
        if (friends != null) names.addAll(friends.getFriends());
        for (String name : allies.getValue().split(",")) {
            if (!name.isBlank()) names.add(name.trim());
        }
        return String.join(",", names);
    }

    @Override
    public void onEnable() {
        if (!claimEngine()) return;
        try {
            bridge = new NobleUhcBridge(skill.getValue(), style.getValue(), trained.getValue(), allyList(), center.getValue());
            BlacklistLog.info("NobleBots", "UHC Bot enabled: {} / {}", skill.getValue(), style.getValue());
        } catch (ReflectiveOperationException | java.io.IOException | RuntimeException error) {
            bridge = null;
            status("Engine unavailable");
            BlacklistLog.error("NobleBots", "Cannot start Noble UHC engine", error);
            disable();
        }
    }

    @Override
    public void onDisable() {
        if (bridge != null) {
            bridge.close();
            bridge = null;
        }
        NobleBotSupport.releaseInputs(getMc());
        status("Off");
    }

    @Override
    protected void engineTick() {
        if (bridge == null) return;
        bridge.update(skill.getValue(), style.getValue(), trained.getValue(), allyList(), center.getValue());
        bridge.tick();
        status(bridge.status());
    }

    @Override
    protected void frame() {
        if (bridge != null) bridge.frame();
    }
}

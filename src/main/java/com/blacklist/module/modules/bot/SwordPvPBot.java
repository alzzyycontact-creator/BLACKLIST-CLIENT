package com.blacklist.module.modules.bot;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;

/** Noble 4.2.10 SMP melee engine exposed with Noble's Sword PvP Bot controls. */
public final class SwordPvPBot extends NobleBotModule {
    private final ModeSetting playstyle = addSetting(new ModeSetting("Playstyle", "Untouchable keeps more space; Aggressive closes in and crits more", "Untouchable", "Untouchable", "Aggressive"));
    private final NumberSetting range = addSetting(new NumberSetting("Fight Range", "Maximum distance at which the bot acquires a player", 16.0, 6.0, 32.0, 1.0));
    private final ModeSetting turnSpeed = addSetting(new ModeSetting("Turn Speed", "Noble human-aim response speed", "Normal", "Smooth", "Normal", "Fast"));
    private final BooleanSetting strafe = addSetting(new BooleanSetting("Strafe", "Circle the target while the Noble engine controls the fight", true));
    private final BooleanSetting jumpReset = addSetting(new BooleanSetting("Jump Reset", "Jump after taking a hit to reduce knockback", true));
    private final BooleanSetting crits = addSetting(new BooleanSetting("Crit Hits", "Time falling hits and jump-crit escaping enemies", true));
    private final ModeSetting reaction = addSetting(new ModeSetting("Reaction", "Target reaction profile", "Pro", "Average", "Pro", "Instant"));
    private final ModeSetting targeting = addSetting(new ModeSetting("Targeting", "Keep the first target or acquire the nearest", "Lock first", "Lock first", "Nearest"));
    private final Map<String, BooleanSetting> options = new LinkedHashMap<>();
    private NobleSmpBridge bridge;
    private String selection = "";
    private int strafeTick;

    public SwordPvPBot() {
        super("Sword PvP Bot", "Noble-derived local melee automation with human aim, W-tap, crits and jump reset");
        for (String name : List.of("W-Tap", "Shield", "Shield Axe", "Cobwebs", "Lava", "Water", "Pearls",
                "Chase Pearls", "Golden Apples", "Potions", "Auto Refill", "Style Spins", "No Rising Hits")) {
            boolean enabled = !name.equals("Lava") && !name.equals("Water");
            options.put(name, addSetting(new BooleanSetting(name, "Advanced Noble SMP engine option", enabled)));
        }
    }

    public List<Setting<?>> combatSettings() {
        return List.of(playstyle, range, turnSpeed, strafe, jumpReset, crits);
    }

    public List<Setting<?>> targetingSettings() {
        return List.of(reaction, targeting);
    }

    public List<Setting<?>> advancedSettings() {
        return List.copyOf(options.values());
    }

    private boolean option(String name) {
        BooleanSetting setting = options.get(name);
        return setting != null && setting.getValue();
    }

    private float aimSpeed() {
        return switch (turnSpeed.getValue()) {
            case "Smooth" -> 750.0f;
            case "Fast" -> 1150.0f;
            default -> 950.0f;
        };
    }

    private String selection() {
        StringBuilder value = new StringBuilder();
        value.append(playstyle.getValue()).append('\n').append(range.getValue()).append('\n')
                .append(turnSpeed.getValue()).append('\n').append(reaction.getValue()).append('\n')
                .append(targeting.getValue()).append('\n').append(jumpReset.getValue()).append('\n')
                .append(crits.getValue());
        for (Map.Entry<String, BooleanSetting> entry : options.entrySet()) value.append('\n').append(entry.getKey()).append('=').append(entry.getValue().getValue());
        return value.toString();
    }

    @Override
    public void onEnable() {
        if (!claimEngine()) return;
        selection = "";
        BlacklistLog.info("NobleBots", "Sword PvP Bot enabled");
    }

    @Override
    public void onDisable() {
        if (bridge != null) {
            bridge.close();
            bridge = null;
        }
        NobleBotSupport.releaseInputs(MinecraftClient.getInstance());
        status("Off");
    }

    @Override
    protected void engineTick() {
        String next = selection();
        if (bridge == null || !next.equals(selection)) {
            if (bridge != null) bridge.close();
            Map<String, String> modes = new LinkedHashMap<>();
            modes.put("mode", playstyle.is("Aggressive") ? "AGGRESSIVE" : "COMBO");
            modes.put("reaction", reaction.getValue().toUpperCase(java.util.Locale.ROOT));
            modes.put("targeting", targeting.is("Nearest") ? "NEAREST" : "LOCK_FIRST");
            modes.put("hotbar", "KEEP");
            Map<String, Boolean> values = new LinkedHashMap<>();
            values.put("crits", crits.getValue());
            values.put("wtap", option("W-Tap"));
            values.put("jumpReset", jumpReset.getValue());
            values.put("shield", option("Shield"));
            values.put("axe", option("Shield Axe"));
            values.put("webs", option("Cobwebs"));
            values.put("lava", option("Lava"));
            values.put("water", option("Water"));
            values.put("pearls", option("Pearls"));
            values.put("chasePearls", option("Chase Pearls"));
            values.put("gapples", option("Golden Apples"));
            values.put("potions", option("Potions"));
            values.put("refill", option("Auto Refill"));
            values.put("spins", option("Style Spins"));
            values.put("noRisingHits", option("No Rising Hits"));
            try {
                bridge = new NobleSmpBridge(range.getValue(), modes, values, aimSpeed(),
                        playstyle.is("Untouchable") ? 3.0 : 2.2);
            } catch (ReflectiveOperationException | RuntimeException error) {
                bridge = null;
                status("Engine unavailable");
                BlacklistLog.error("NobleBots", "Cannot start Noble Sword engine", error);
                disable();
                return;
            }
            selection = next;
        }
        bridge.tick();
        if (strafe.getValue() && bridge.target() != null && getMc().currentScreen == null) {
            boolean left = (strafeTick++ % 40) < 20;
            getMc().options.leftKey.setPressed(left);
            getMc().options.rightKey.setPressed(!left);
        }
        status(bridge.status());
    }

    @Override
    protected void frame() {
        if (bridge != null) bridge.frame();
    }
}

package com.blacklist.module.modules.bot;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;

/** Noble 4.2.10 Sword PvP Bot controls over the recovered local melee engine. */
public final class SwordPvPBot extends NobleBotModule {
    private final ModeSetting playstyle = addSetting(new ModeSetting("Playstyle", "Untouchable keeps just outside the enemy's reach and only steps in to hit first. Aggressive stands closer and crits more.", "Untouchable", "Untouchable", "Aggressive"));
    private final NumberSetting range = addSetting(new NumberSetting("Fight Range", "How far away the bot looks for a player to fight. It keeps chasing a player it is already fighting.", 16.0, 6.0, 32.0, 1.0));
    private final ModeSetting turnSpeed = addSetting(new ModeSetting("Turn Speed", "How fast the bot turns your view. Smooth looks the most human.", "Normal", "Smooth", "Normal", "Fast"));
    private final BooleanSetting strafe = addSetting(new BooleanSetting("Strafe", "Circles left and right around the enemy so their hits miss.", true));
    private final BooleanSetting jumpReset = addSetting(new BooleanSetting("Jump Reset", "Jumps the moment you get hit so you take less knockback.", true));
    private final BooleanSetting crits = addSetting(new BooleanSetting("Crit Hits", "Jump-crits an enemy who runs away or turns their back. Never when they can hit you.", true));
    private NobleSmpBridge bridge;
    private String selection = "";
    private int strafeTick;

    public SwordPvPBot() {
        super("Sword PvP Bot", "Sword PvP combat with human aim, strafing, critical hits and jump reset");
    }

    private float aimSpeed() {
        return switch (turnSpeed.getValue()) {
            case "Smooth" -> 750.0f;
            case "Fast" -> 1150.0f;
            default -> 950.0f;
        };
    }

    private String selection() {
        return playstyle.getValue() + '\n' + range.getValue() + '\n' + turnSpeed.getValue()
                + '\n' + strafe.getValue() + '\n' + jumpReset.getValue() + '\n' + crits.getValue();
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
            modes.put("reaction", "PRO");
            modes.put("targeting", "LOCK_FIRST");
            modes.put("hotbar", "KEEP");
            Map<String, Boolean> values = new LinkedHashMap<>();
            values.put("crits", crits.getValue());
            values.put("wtap", true);
            values.put("jumpReset", jumpReset.getValue());
            values.put("shield", true);
            values.put("axe", true);
            values.put("webs", true);
            values.put("lava", true);
            values.put("water", true);
            values.put("pearls", true);
            values.put("chasePearls", true);
            values.put("gapples", true);
            values.put("potions", true);
            values.put("refill", true);
            values.put("spins", false);
            values.put("noRisingHits", true);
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

    /** Current target, exposed for diagnostics and the isolated-world smoke test. */
    public boolean targets(net.minecraft.entity.player.PlayerEntity player) {
        return player != null && bridge != null && bridge.target() == player;
    }

    @Override
    protected void frame() {
        if (bridge != null) bridge.frame();
    }

    @Override
    public net.minecraft.item.ItemStack botIcon() {
        return BotItems.sword();
    }

    @Override
    public String botCode() {
        return "SBX-02";
    }
}

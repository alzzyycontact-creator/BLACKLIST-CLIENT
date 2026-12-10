package com.blacklist.module.modules.bot;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;

/** Noble 4.2.10's complete SMP bot, backed by the recovered local combat engine. */
public final class SmpBot extends NobleBotModule {
    private final ModeSetting mode = addSetting(new ModeSetting("Mode", "SMP combat profile", "Unbeatable", "Unbeatable", "Aggressive", "Passive", "Combo"));
    private final ModeSetting reaction = addSetting(new ModeSetting("Reaction", "Target reaction profile", "Pro", "Pro", "Average", "Instant"));
    private final ModeSetting targeting = addSetting(new ModeSetting("Targeting", "Keep the first target or acquire the nearest", "Lock first", "Lock first", "Nearest"));
    private final ModeSetting hotbar = addSetting(new ModeSetting("Hotbar", "Keep the current hotbar or let the client sort combat items", "Keep mine", "Keep mine", "Auto-sort"));
    private final Map<String, BooleanSetting> options = new LinkedHashMap<>();
    private NobleSmpBridge bridge;

    public SmpBot() {
        super("SMP Bot", "SMP combat with shields, axes, utility and inventory control");
        for (String name : List.of("Critical Hits", "W-Tap", "Jump Reset", "Shield", "Shield Axe", "Cobwebs",
                "Lava", "Water", "Pearls", "Chase Pearls", "Golden Apples", "Potions", "Auto Refill",
                "Style Spins", "No Rising Hits")) {
            options.put(name, addSetting(new BooleanSetting(name, "SMP engine option", true)));
        }
    }

    private Map<String, String> modes() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("mode", mode.getValue().toUpperCase(Locale.ROOT));
        values.put("reaction", reaction.getValue().toUpperCase(Locale.ROOT));
        values.put("targeting", targeting.is("Nearest") ? "NEAREST" : "LOCK_FIRST");
        values.put("hotbar", hotbar.is("Auto-sort") ? "SORT" : "KEEP");
        return values;
    }

    private Map<String, Boolean> options() {
        Map<String, Boolean> values = new LinkedHashMap<>();
        values.put("crits", option("Critical Hits"));
        values.put("wtap", option("W-Tap"));
        values.put("jumpReset", option("Jump Reset"));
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
        return values;
    }

    private boolean option(String name) {
        BooleanSetting setting = options.get(name);
        return setting != null && setting.getValue();
    }

    @Override
    public void onEnable() {
        if (!claimEngine()) return;
        try {
            bridge = new NobleSmpBridge(16.0, modes(), options(), 950.0f, 2.7f, false);
            BlacklistLog.info("NobleBots", "SMP Bot enabled: {} / {}", mode.getValue(), reaction.getValue());
        } catch (ReflectiveOperationException | RuntimeException error) {
            bridge = null;
            status("Engine unavailable");
            BlacklistLog.error("NobleBots", "Cannot start Noble SMP engine", error);
            disable();
        }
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
        if (bridge == null) return;
        bridge.update(modes(), options());
        bridge.tick();
        status(bridge.status());
    }

    @Override
    protected void frame() {
        if (bridge != null) bridge.frame();
    }

    @Override
    public net.minecraft.item.ItemStack botIcon() {
        return BotItems.shield();
    }

    @Override
    public String botCode() {
        return "SMX-01";
    }
}

package com.blacklist.module.modules.bot;

import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

/** Reflective facade over Noble 4.2.10's tournament-trained UHC fighter. */
final class NobleUhcBridge implements AutoCloseable {
    private final Object config;
    private final Object fighter;
    private final Method setSkillAndStyle;
    private final Method setPolicy;
    private final Method toggle;
    private final Method tick;
    private final Method onFrame;
    private final Method onLeave;
    private final Path parameters;
    private String selection = "";

    NobleUhcBridge(String skill, String style, boolean tournament, String allies, String center)
            throws ReflectiveOperationException, IOException {
        Class<?> configType = NobleBotSupport.load("net.nobleclient.upstream.uhc.BotConfig");
        Class<?> fighterType = NobleBotSupport.load("net.nobleclient.upstream.uhc.Fighter");
        config = configType.getConstructor().newInstance();
        NobleBotSupport.setBoolean(config, "enabled", false);
        NobleBotSupport.set(config, "logDir", "");
        parameters = FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/uhc/tournament-trained.json");
        Files.createDirectories(parameters.getParent());
        if (!Files.exists(parameters)) {
            try (InputStream input = NobleUhcBridge.class.getResourceAsStream("/assets/blacklist-client/uhc/tournament-trained.json")) {
                if (input == null) throw new IOException("Missing bundled Noble UHC strategy");
                Files.copy(input, parameters, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        NobleBotSupport.set(config, "paramsFile", parameters.toString());
        configType.getMethod("setAllies", String.class).invoke(config, allies);
        configType.getMethod("setCenter", String.class).invoke(config, center);
        NobleBotSupport.setEnum(config, "skill", skill);
        NobleBotSupport.setEnum(config, "style", style);
        fighter = fighterType.getConstructor(configType).newInstance(config);
        setSkillAndStyle = fighterType.getMethod("setSkillAndStyle",
                NobleBotSupport.load("net.nobleclient.upstream.uhc.Skill"),
                NobleBotSupport.load("net.nobleclient.upstream.uhc.Style"));
        Class<?> policyType = NobleBotSupport.load("net.nobleclient.upstream.uhc.Policy");
        setPolicy = fighterType.getMethod("setPolicy", policyType);
        toggle = fighterType.getMethod("toggle");
        tick = fighterType.getMethod("tick");
        onFrame = fighterType.getMethod("onFrame");
        onLeave = fighterType.getDeclaredMethod("onLeave");
        onLeave.setAccessible(true);
        apply(skill, style, tournament, allies, center);
        toggle.invoke(fighter);
    }

    private void apply(String skill, String style, boolean tournament, String allies, String center)
            throws ReflectiveOperationException {
        String next = skill + "\n" + style + "\n" + tournament + "\n" + allies + "\n" + center;
        if (next.equals(selection)) return;
        config.getClass().getMethod("setAllies", String.class).invoke(config, allies);
        config.getClass().getMethod("setCenter", String.class).invoke(config, center);
        Class<?> skillType = NobleBotSupport.load("net.nobleclient.upstream.uhc.Skill");
        Class<?> styleType = NobleBotSupport.load("net.nobleclient.upstream.uhc.Style");
        Object level = NobleBotSupport.enumValue(skillType, skill);
        Object approach = NobleBotSupport.enumValue(styleType, style);
        setSkillAndStyle.invoke(fighter, level, approach);
        if (tournament) {
            Class<?> heuristicType = NobleBotSupport.load("net.nobleclient.upstream.uhc.HeuristicPolicy");
            Object params = heuristicType.getMethod("paramsFor", skillType, styleType).invoke(null, level, approach);
            Class<?> paramsType = NobleBotSupport.load("net.nobleclient.upstream.uhc.HeuristicPolicy$Params");
            NobleBotSupport.load("net.nobleclient.upstream.uhc.ParamsFile")
                    .getMethod("apply", String.class, paramsType).invoke(null, parameters.toString(), params);
            config.getClass().getMethod("applyTricks", paramsType).invoke(config, params);
            Object policy = heuristicType.getConstructor(skillType, paramsType).newInstance(level, params);
            setPolicy.invoke(fighter, policy);
        }
        selection = next;
    }

    void update(String skill, String style, boolean tournament, String allies, String center) {
        try {
            apply(skill, style, tournament, allies, center);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot update Noble UHC policy", error);
        }
    }

    void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        try {
            boolean enabled = fighter.getClass().getField("enabled").getBoolean(fighter);
            if (client.world == null || client.player == null || client.currentScreen != null || !client.isWindowFocused()) {
                if (enabled) toggle.invoke(fighter);
                return;
            }
            if (!enabled) toggle.invoke(fighter);
            tick.invoke(fighter);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Noble UHC tick failed", error);
        }
    }

    void frame() {
        try {
            onFrame.invoke(fighter);
        } catch (ReflectiveOperationException error) {
            BlacklistLog.debug("NobleUHC", "Noble UHC frame failed");
        }
    }

    String status() {
        try {
            Field targetField = fighter.getClass().getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(fighter);
            return target == null ? "Waiting for an enemy" : "Target acquired";
        } catch (ReflectiveOperationException error) {
            return "Ready";
        }
    }

    @Override
    public void close() {
        try {
            NobleBotSupport.releaseInputs(MinecraftClient.getInstance());
            if (fighter.getClass().getField("enabled").getBoolean(fighter)) toggle.invoke(fighter);
            onLeave.invoke(fighter);
        } catch (ReflectiveOperationException error) {
            BlacklistLog.debug("NobleUHC", "Noble UHC release failed");
        }
    }
}

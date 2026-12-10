package com.blacklist.module.modules.bot;

import com.blacklist.render.BlacklistLog;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/** Reflective facade over Noble 4.2.10's self-contained SMP combat engine. */
final class NobleSmpBridge implements AutoCloseable {
    private final Object config;
    private final Object bot;
    private final Object aim;
    private final Method setEnabled;
    private final Method tick;
    private final Method frame;

    NobleSmpBridge(double range, Map<String, String> modes, Map<String, Boolean> options,
                   float aimSpeed, double spacing) throws ReflectiveOperationException {
        this(range, modes, options, aimSpeed, spacing, true);
    }

    NobleSmpBridge(double range, Map<String, String> modes, Map<String, Boolean> options,
                   float aimSpeed, double spacing, boolean customTuning) throws ReflectiveOperationException {
        Class<?> configType = NobleBotSupport.load("net.nobleclient.upstream.smp.Config");
        Class<?> hostType = NobleBotSupport.load("net.nobleclient.upstream.smp.Host");
        Class<?> botType = NobleBotSupport.load("net.nobleclient.upstream.smp.Bot");
        config = configType.getConstructor().newInstance();
        for (Map.Entry<String, String> entry : modes.entrySet()) {
            NobleBotSupport.setEnum(config, entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Boolean> entry : options.entrySet()) {
            NobleBotSupport.setBoolean(config, entry.getKey(), entry.getValue());
        }
        NobleBotSupport.setBoolean(config, "customTuning", customTuning);
        NobleBotSupport.setBoolean(config, "hud", false);
        if (customTuning) {
            Object preset = configType.getMethod("preset",
                            NobleBotSupport.load("net.nobleclient.upstream.smp.Config$Mode"),
                            NobleBotSupport.load("net.nobleclient.upstream.smp.Config$Reaction"))
                    .invoke(null, NobleBotSupport.get(config, "mode"), NobleBotSupport.get(config, "reaction"));
            for (Field field : preset.getClass().getFields()) {
                if (field.getName().equals("spacing")) field.setFloat(preset, (float) spacing);
                if (field.getName().equals("aimSpeed")) field.setFloat(preset, aimSpeed);
            }
            NobleBotSupport.set(config, "custom", preset);
        }
        Object host = NobleBotSupport.createHost(configType.getClassLoader(), hostType);
        bot = botType.getConstructor(configType, hostType).newInstance(config, host);
        aim = botType.getField("aim").get(bot);
        setEnabled = botType.getMethod("setEnabled", boolean.class);
        tick = botType.getMethod("tick");
        frame = aim.getClass().getMethod("frame");
        setEnabled.invoke(bot, true);
    }

    void configure(float aimSpeed) {
        try {
            Field maxSpeed = aim.getClass().getField("maxSpeed");
            maxSpeed.setFloat(aim, aimSpeed);
        } catch (ReflectiveOperationException error) {
            BlacklistLog.debug("NobleSMP", "Could not update aim speed");
        }
    }

    void update(Map<String, String> modes, Map<String, Boolean> options) {
        try {
            for (Map.Entry<String, String> entry : modes.entrySet()) {
                NobleBotSupport.setEnum(config, entry.getKey(), entry.getValue());
            }
            for (Map.Entry<String, Boolean> entry : options.entrySet()) {
                NobleBotSupport.setBoolean(config, entry.getKey(), entry.getValue());
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not update Noble SMP configuration", error);
        }
    }

    void tick() {
        try {
            tick.invoke(bot);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Noble SMP tick failed", error);
        }
    }

    void frame() {
        try {
            frame.invoke(aim);
        } catch (ReflectiveOperationException error) {
            BlacklistLog.debug("NobleSMP", "Noble SMP frame failed");
        }
    }

    PlayerEntity target() {
        try {
            Object target = bot.getClass().getField("target").get(bot);
            return target instanceof PlayerEntity player ? player : null;
        } catch (ReflectiveOperationException error) {
            return null;
        }
    }

    String status() {
        try {
            Object doing = bot.getClass().getField("doing").get(bot);
            return doing == null ? "Off" : doing.toString();
        } catch (ReflectiveOperationException error) {
            return "Off";
        }
    }

    @Override
    public void close() {
        try {
            NobleBotSupport.releaseInputs(MinecraftClient.getInstance());
            setEnabled.invoke(bot, false);
        } catch (ReflectiveOperationException error) {
            BlacklistLog.debug("NobleSMP", "Noble SMP release failed");
        }
    }
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.weather.WeatherFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.WeatherEffect;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import java.util.Objects;
import java.util.function.Supplier;

public class NoWeather
extends Module {
    private static final boolean D = NoWeather.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WeatherEffect> j;
    private static boolean l;

    public NoWeather() {
        super("NoWeather", "Hides rain and snow", Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        l = true;
    }

    @Override
    public void onDisable() {
        l = false;
    }

    public static boolean isActive() {
        if (!l) {
            return false;
        }
        WeatherEffect weatherEffect = D ? (j == null ? null : j.get()) : com.blacklist.loader.features.weather.u.H;
        return weatherEffect != null && weatherEffect.hidden();
    }

    public static void useStreamedEffect(Supplier<WeatherEffect> supplier) {
        if (!D) {
            throw new IllegalStateException("The streamed weather host requires its bootstrap marker");
        }
        j = Objects.requireNonNull(supplier);
    }

    static {
        l = false;
    }
}


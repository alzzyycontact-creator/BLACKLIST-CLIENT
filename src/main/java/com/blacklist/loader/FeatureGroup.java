package com.blacklist.loader;

import java.io.IOException;
import java.util.Objects;
import java.util.Set;

/** A group of features compiled into this JAR, not an executable encrypted payload. */
public final class FeatureGroup implements AutoCloseable {
    private static final Set<String> IDS = Set.of("prism-hud", "time-changer", "custom-fov", "no-weather", "fullbright", "hud", "visuals", "gameplay", "combat", "render", "automation", "donut");
    private final String id;
    private boolean closed;

    private FeatureGroup(String id) { this.id = id; }

    public static FeatureGroup bundled(String id) throws IOException {
        if (id == null || !IDS.contains(id)) throw new IOException("Unknown bundled feature group: " + id);
        return new FeatureGroup(id);
    }

    String id() { return id; }

    public synchronized <T> T createFactory(Class<T> type) throws IOException, ReflectiveOperationException {
        Objects.requireNonNull(type);
        if (closed) throw new IOException("Feature group is closed");
        Object factory = switch (id) {
            case "prism-hud" -> new com.blacklist.loader.features.pilot.d();
            case "time-changer" -> new com.blacklist.loader.features.time.l();
            case "custom-fov" -> new com.blacklist.loader.features.fov.y();
            case "no-weather" -> new com.blacklist.loader.features.weather.u();
            case "fullbright" -> new com.blacklist.loader.features.brightness.BrightnessEffectRuntime();
            case "hud" -> new com.blacklist.loader.features.hud.j();
            case "visuals" -> new com.blacklist.loader.features.visuals.k();
            case "gameplay" -> new com.blacklist.loader.features.gameplay.p();
            case "combat" -> new com.blacklist.loader.features.combat.CombatFeatureBundle();
            case "render" -> new com.blacklist.loader.features.render.RenderFeatureBundle();
            case "automation" -> new com.blacklist.loader.features.automation.s();
            case "donut" -> new com.blacklist.loader.features.donut.DonutFeatureBundle();
            default -> throw new IOException("Unknown bundled feature group: " + id);
        };
        if (!type.isInstance(factory)) throw new IOException("Feature group type mismatch: " + id);
        return type.cast(factory);
    }

    @Override public synchronized void close() { closed = true; }
}

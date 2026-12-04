/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.ParticleGroupFactory
 *  net.minecraft.particle.ParticleType
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.ParticleGrouping;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleRemovalPolicy;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class ParticleRemover
extends Module {
    private static final String Y = "";
    private static final boolean S = ParticleRemover.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ParticleGrouping> w;
    private static ParticleRemover J;
    private static final Map<ParticleType<?>, String> B;
    private final Map<String, BooleanSetting> F = new LinkedHashMap<String, BooleanSetting>();

    public ParticleRemover() {
        super("Particle Remover", "Hides the particles you choose", Category.VISUALS, -1);
        J = this;
        for (ParticleRemovalPolicy.Group group : ParticleRemovalPolicy.GROUPS) {
            final String string = group.label();
            this.F.put(group.key(), this.addSetting(new BooleanSetting(this, group.key(), group.description(), false){

                @Override
                public String getDisplayName() {
                    return string;
                }
            }));
        }
    }

    public static ParticleRemover getInstance() {
        return J;
    }

    public List<Setting<?>> particleSettings() {
        return List.copyOf(this.getSettings());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    public static boolean removes(String string) {
        ParticleRemover particleRemover = J;
        if (particleRemover == null || !particleRemover.isRuntimeActive()) {
            return false;
        }
        BooleanSetting booleanSetting = particleRemover.F.get(string);
        return booleanSetting != null && (Boolean)booleanSetting.getValue() != false;
    }

    public static boolean hides(ParticleType<?> particleType2) {
        ParticleRemover particleRemover = J;
        if (particleRemover == null || !particleRemover.isRuntimeActive() || particleType2 == null) {
            return false;
        }
        ParticleGrouping particleGrouping = ParticleRemover.grouping();
        if (particleGrouping == null) {
            return false;
        }
        if (ParticleRemover.removes("all")) {
            return true;
        }
        String string = B.computeIfAbsent(particleType2, particleType -> ParticleRemover.H(particleGrouping, particleType));
        return !string.isEmpty() && ParticleRemover.removes(string);
    }

    public static boolean hidesTerrain() {
        if (ParticleRemover.grouping() == null) {
            return false;
        }
        return ParticleRemover.removes("all") || ParticleRemover.removes("blocks");
    }

    public static ParticleGrouping grouping() {
        return S ? (w == null ? null : w.get()) : com.blacklist.loader.features.visuals.t.w;
    }

    public static void useStreamedGrouping(Supplier<ParticleGrouping> supplier) {
        if (!S) {
            throw new IllegalStateException("The streamed Particle Remover host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
    }

    private static String H(ParticleGrouping particleGrouping, ParticleType<?> particleType) {
        Identifier identifier = Registries.PARTICLE_TYPE.getId(particleType);
        String string = identifier == null ? null : particleGrouping.group(identifier.toString());
        return string == null ? Y : string;
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return Y;
        }
        if (ParticleRemover.removes("all")) {
            return "Hiding all particles";
        }
        long l = this.F.values().stream().filter(Setting::getValue).count();
        return l == 0L ? "Nothing selected" : "Hiding " + l + (l == 1L ? " group" : " groups");
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Particle Remover", "Enabled; selected={}; particles already on screen finish normally", this.F.entrySet().stream().filter(entry -> (Boolean)((BooleanSetting)entry.getValue()).getValue()).map(Map.Entry::getKey).toList());
    }

    @Override
    public void onDisable() {
        BlacklistLog.info("Particle Remover", "Disabled; new particles spawn normally again", new Object[0]);
    }

    static {
        B = new ConcurrentHashMap();
    }
}


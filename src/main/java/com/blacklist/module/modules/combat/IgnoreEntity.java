/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.IgnoreFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.PlacementPick;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;

public final class IgnoreEntity
extends Module {
    private static IgnoreEntity m;
    private static final boolean R;
    private static Supplier<PlacementPick> w;

    public IgnoreEntity() {
        super("IgnoreEntity", "Lets you place blocks, crystals and fluids through entities", Category.COMBAT, -1);
        m = this;
    }

    public static boolean ignores(Entity entity2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (m == null || !m.isRuntimeActive() || entity2 == null || minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.options.useKey.isPressed()) {
            return false;
        }
        PlacementPick placementPick = IgnoreEntity.t();
        return placementPick != null && placementPick.placing(minecraftClient.player);
    }

    private static PlacementPick t() {
        return R ? (w == null ? null : w.get()) : com.blacklist.loader.features.combat.s8.l;
    }

    public static void useStreamedPick(Supplier<PlacementPick> supplier) {
        if (!R) {
            throw new IllegalStateException("The streamed IgnoreEntity host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("IgnoreEntity", "Placement entity pick filter active", new Object[0]);
    }

    @Override
    public void onDisable() {
        BlacklistLog.debug("IgnoreEntity", "Placement entity pick filter released", new Object[0]);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    static {
        R = IgnoreEntity.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


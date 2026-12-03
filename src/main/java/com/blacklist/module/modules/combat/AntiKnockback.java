/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.KnockbackFactory
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.KnockbackScale;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public class AntiKnockback
extends Module {
    private static final boolean W = AntiKnockback.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<KnockbackScale> U;
    private final NumberSetting Y = this.addSetting(new NumberSetting("Horizontal", "Horizontal KB multiplier", 0.0, 0.0, 1.0, 0.05));
    private final NumberSetting z = this.addSetting(new NumberSetting("Vertical", "Vertical KB multiplier", 0.0, 0.0, 1.0, 0.05));

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public AntiKnockback() {
        super("AntiKnockback", "Cuts down knockback from hits and explosions", Category.COMBAT, -1);
    }

    public double getHorizontalMultiplier() {
        return (Double)this.Y.getValue();
    }

    public double getVerticalMultiplier() {
        return (Double)this.z.getValue();
    }

    public static KnockbackScale scaling() {
        return W ? (U == null ? null : U.get()) : com.blacklist.loader.features.gameplay.o.E;
    }

    public static void useStreamedScaling(Supplier<KnockbackScale> supplier) {
        if (!W) {
            throw new IllegalStateException("The streamed AntiKnockback host requires its bootstrap marker");
        }
        U = Objects.requireNonNull(supplier);
    }
}


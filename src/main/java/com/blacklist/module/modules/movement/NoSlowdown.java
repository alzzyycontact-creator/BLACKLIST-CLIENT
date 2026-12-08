/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.SlowdownFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.block.BlockState
 */
package com.blacklist.module.modules.movement;

import com.blacklist.loader.SlowdownRules;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

public class NoSlowdown
extends Module {
    private final BooleanSetting o = this.addSetting(new BooleanSetting("Items", "No item use slowdown", true));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Webs", "No cobweb slowdown", true));
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Soul Sand", "No soul sand slowdown", true));
    private static final boolean S = NoSlowdown.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SlowdownRules> n;
    private static NoSlowdown C;

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public NoSlowdown() {
        super("NoSlowdown", "Stops items and blocks from slowing you down as much", Category.MOVEMENT, -1);
        C = this;
    }

    public static NoSlowdown getInstance() {
        return C;
    }

    public boolean noItemSlowdown() {
        return this.isRuntimeActive() && (Boolean)this.o.getValue() != false && NoSlowdown.rules() != null;
    }

    public boolean noWebSlowdown() {
        return this.isRuntimeActive() && (Boolean)this.U.getValue() != false;
    }

    public boolean noSoulSandSlowdown() {
        return this.isRuntimeActive() && (Boolean)this.N.getValue() != false;
    }

    public static boolean skipsStuck(BlockState blockState) {
        NoSlowdown noSlowdown = C;
        if (noSlowdown == null || !noSlowdown.noWebSlowdown()) {
            return false;
        }
        SlowdownRules slowdownRules = NoSlowdown.rules();
        return slowdownRules != null && slowdownRules.skipsStuck(blockState);
    }

    public static boolean skipsBlockSpeed(Entity entity) {
        NoSlowdown noSlowdown = C;
        if (noSlowdown == null || !noSlowdown.noSoulSandSlowdown()) {
            return false;
        }
        SlowdownRules slowdownRules = NoSlowdown.rules();
        return slowdownRules != null && slowdownRules.skipsBlockSpeed(entity.getEntityWorld().getBlockState(entity.getBlockPos()), entity.getEntityWorld().getBlockState(entity.getVelocityAffectingPos()));
    }

    public static SlowdownRules rules() {
        return S ? (n == null ? null : n.get()) : com.blacklist.loader.features.gameplay.u.Y;
    }

    public static void useStreamedRules(Supplier<SlowdownRules> supplier) {
        if (!S) {
            throw new IllegalStateException("The streamed No Slowdown host requires its bootstrap marker");
        }
        n = Objects.requireNonNull(supplier);
    }
}


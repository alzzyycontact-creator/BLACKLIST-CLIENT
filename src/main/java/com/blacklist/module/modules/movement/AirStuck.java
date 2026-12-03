/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.HoldFactory
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.MotionHold;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.math.Vec3d;

public final class AirStuck
extends Module {
    private static final boolean x = AirStuck.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<MotionHold> k;
    private static AirStuck F;

    public AirStuck() {
        super("AirStuck", "Keeps you frozen in place", Category.MOVEMENT, -1);
        F = this;
    }

    public static AirStuck getInstance() {
        return F;
    }

    public boolean shouldFreeze() {
        if (!(this.isRuntimeActive() && this.isInGame() && MovementControl.canMove())) {
            return false;
        }
        MotionHold motionHold = AirStuck.f();
        return motionHold != null && motionHold.holds(AirStuck.mc.player);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.CONSTRAINT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onTick() {
        if (this.shouldFreeze()) {
            AirStuck.mc.player.setVelocity(Vec3d.ZERO);
        }
    }

    @Override
    public String getStatus() {
        return this.shouldFreeze() ? "Holding" : "";
    }

    private static MotionHold f() {
        return x ? (k == null ? null : k.get()) : com.blacklist.loader.features.gameplay.z.R;
    }

    public static void useStreamedHold(Supplier<MotionHold> supplier) {
        if (!x) {
            throw new IllegalStateException("The streamed AirStuck host requires its bootstrap marker");
        }
        k = Objects.requireNonNull(supplier);
    }
}


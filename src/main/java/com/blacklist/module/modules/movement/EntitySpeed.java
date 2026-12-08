/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.VehicleFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.VehicleBoost;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class EntitySpeed
extends Module {
    private static final boolean c = EntitySpeed.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<VehicleBoost> M;
    private final NumberSetting d = this.addSetting(new NumberSetting("Speed", "Entity speed multiplier", 2.0, 1.0, 5.0, 0.1));

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public EntitySpeed() {
        super("EntitySpeed", "Makes whatever you're riding go faster", Category.MOVEMENT, -1);
    }

    @Override
    public void onTick() {
        Vec3d vec3d;
        if (!this.isInGame()) {
            return;
        }
        if (!MovementControl.canMove()) {
            return;
        }
        if (!EntitySpeed.mc.player.hasVehicle()) {
            return;
        }
        Entity entity = EntitySpeed.mc.player.getVehicle();
        if (entity == null) {
            return;
        }
        VehicleBoost vehicleBoost = EntitySpeed.W();
        if (vehicleBoost == null) {
            return;
        }
        double d = 0.0;
        double d2 = 0.0;
        if (EntitySpeed.mc.options.forwardKey.isPressed()) {
            d += 1.0;
        }
        if (EntitySpeed.mc.options.backKey.isPressed()) {
            d -= 1.0;
        }
        if (EntitySpeed.mc.options.leftKey.isPressed()) {
            d2 += 1.0;
        }
        if (EntitySpeed.mc.options.rightKey.isPressed()) {
            d2 -= 1.0;
        }
        if ((vec3d = vehicleBoost.velocity(EntitySpeed.mc.player.getYaw(), d, d2, (Double)this.d.getValue(), entity.getVelocity())) != null) {
            entity.setVelocity(vec3d);
        }
    }

    private static VehicleBoost W() {
        return c ? (M == null ? null : M.get()) : com.blacklist.loader.features.gameplay.mf.C;
    }

    public static void useStreamedBoost(Supplier<VehicleBoost> supplier) {
        if (!c) {
            throw new IllegalStateException("The streamed Entity Speed host requires its bootstrap marker");
        }
        M = Objects.requireNonNull(supplier);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ElytraControl;
import com.blacklist.control.MovementControl;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Set;
import net.minecraft.util.math.Vec3d;

public class ElytraFly
extends Module {
    private final NumberSetting W = this.addSetting(new NumberSetting("Speed", "Target flight speed", 1.5, 0.5, 5.0, 0.1));
    private final ModeSetting d = this.addSetting(new ModeSetting("Mode", "Bounded elytra assistance", "Boost", "Boost", "Glide", "Control"));

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public ElytraFly() {
        super("ElytraFly", "Gives you control over elytra speed and flight", Category.MOVEMENT, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame() || !ElytraFly.mc.player.isGliding() || !MovementControl.canMove() || ElytraControl.flightClaimedByOther(this)) {
            return;
        }
        Vec3d vec3d = ElytraFly.mc.player.getVelocity();
        Vec3d vec3d2 = ElytraFly.mc.player.getRotationVector().multiply(((Double)this.W.getValue()).doubleValue());
        if (this.d.is("Glide")) {
            Vec3d vec3d3 = new Vec3d(vec3d.x, 0.0, vec3d.z);
            if (vec3d3.length() > (Double)this.W.getValue()) {
                vec3d3 = vec3d3.normalize().multiply(((Double)this.W.getValue()).doubleValue());
            }
            vec3d2 = new Vec3d(vec3d3.x, Math.max(vec3d.y, -0.02), vec3d3.z);
        }
        ElytraFly.mc.player.setVelocity(MovementControl.approach(vec3d, vec3d2, this.d.is("Boost") ? 0.04 : 0.08));
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.RearmFactory
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ControlServices;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.JumpRearm;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;

public final class NoJumpDelay
extends Module {
    private static final boolean t = NoJumpDelay.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<JumpRearm> O;
    private static NoJumpDelay j;
    private final NumberSetting U = this.addSetting(new NumberSetting("Jump Cooldown", "Ticks before a held jump can rearm after a grounded jump", 0.0, 0.0, 10.0, 1.0));

    public NoJumpDelay() {
        super("No Jump Delay", "Gets rid of the wait between jumps on the ground", Category.MOVEMENT, -1);
        j = this;
    }

    public static int rearm(LivingEntity livingEntity, int n) {
        NoJumpDelay noJumpDelay = j;
        if (noJumpDelay == null || !noJumpDelay.isRuntimeActive()) {
            return n;
        }
        MinecraftClient minecraftClient = NoJumpDelay.getMc();
        if (livingEntity != minecraftClient.player || minecraftClient.player == null || !MovementControl.canMove() || ControlServices.cameraOwned() || minecraftClient.currentScreen != null || !minecraftClient.isWindowFocused() || livingEntity.hasVehicle() || livingEntity.isTouchingWater() || livingEntity.isInLava() || minecraftClient.player.getAbilities().flying || minecraftClient.player.isGliding()) {
            return n;
        }
        AirStuck airStuck = AirStuck.getInstance();
        Fly fly = Fly.getInstance();
        if (airStuck != null && airStuck.shouldFreeze() || ControlServices.elytraHoldsMotion() || fly != null && fly.controlsMotion()) {
            return n;
        }
        JumpRearm jumpRearm = NoJumpDelay.Z();
        return jumpRearm == null ? n : jumpRearm.delay((Double)noJumpDelay.U.getValue());
    }

    private static JumpRearm Z() {
        return t ? (O == null ? null : O.get()) : com.blacklist.loader.features.gameplay.d.c;
    }

    public static void useStreamedRearm(Supplier<JumpRearm> supplier) {
        if (!t) {
            throw new IllegalStateException("The streamed No Jump Delay host requires its bootstrap marker");
        }
        O = Objects.requireNonNull(supplier);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("NoJumpDelay", "Native grounded jump cooldown: {} ticks", ((Double)this.U.getValue()).intValue());
    }

    @Override
    public String getStatus() {
        int n = ((Double)this.U.getValue()).intValue();
        return n == 0 ? "Ready immediately" : n + (n == 1 ? " tick cooldown" : " ticks cooldown");
    }
}


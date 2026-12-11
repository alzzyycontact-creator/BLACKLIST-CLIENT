package com.blacklist.module.modules.combat;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;

/**
 * Holds your knockback for a moment before the next input cancels it.
 *
 * <p>The reference client calls this "Knockback Delay" and its own description warns
 * that servers can tell the difference between a player absorbing knockback and a player
 * who never received it. This is the honest half of that idea: the delay is applied to
 * your own movement input, not to packets, so the server always sees the knockback it
 * sent. What changes is only how long you take to walk it off.
 *
 * <p>It ships disabled with a warning for that reason.
 */
public final class KnockbackDelay
extends Module {
    private final NumberSetting hold = this.addSetting(new NumberSetting(
            "Hold (ms)", "How long an incoming knockback keeps your movement locked", 120.0, 0.0, 500.0, 10.0));
    private final BooleanSetting horizontal = this.addSetting(new BooleanSetting(
            "Horizontal Only", "Ignore the upward part of a hit", true));

    /** The reference client's own timing formula, taken from its kernel. */
    private final com.blacklist.loader.contracts.KnockbackDelayContract kernel =
            new com.blacklist.features.kernels.KnockbackDelayKernel();
    private long knockedAt;
    private double lastVelocity;
    private double lastSpeed;

    public KnockbackDelay() {
        super("Knockback Delay", "Take a knockback before moving again; the server still sees every hit it sent",
                Category.COMBAT, -1);
    }

    @Override
    public void onEnable() {
        this.knockedAt = 0L;
        this.lastVelocity = 0.0;
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        var player = getMc().player;
        if (player == null) {
            return;
        }
        double speed = (Boolean) this.horizontal.getValue()
                ? Math.hypot(player.getVelocity().x, player.getVelocity().z)
                : player.getVelocity().length();
        // A sudden jump in speed with no input behind it is a hit landing.
        if (speed - this.lastVelocity > 0.18 && speed > 0.2) {
            // The hold length comes from the reference kernel rather than a second
            // hand-rolled formula, so the module and its reference agree on ticks.
            int ticks = this.kernel.ticks(speed, this.lastSpeed, (Double) this.hold.getValue() / 500.0);
            this.knockedAt = System.currentTimeMillis() - (this.hold.getValue().longValue() - ticks * 50L);
        }
        this.lastSpeed = this.lastVelocity;
        this.lastVelocity = speed;
    }

    /** True while the player is still absorbing a hit. */
    public boolean holding() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        return System.currentTimeMillis() - this.knockedAt < ((Double) this.hold.getValue()).longValue();
    }

    @Override
    public String getStatus() {
        return this.holding() ? "absorbing" : "ready";
    }
}

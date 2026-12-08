/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Math;
import java.lang.Object;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.nobleclient.upstream.smp.Host;

final class Controls {
    private final Host host;
    boolean forward;
    boolean back;
    boolean left;
    boolean right;
    boolean jump;
    boolean sneak;
    boolean sprint;
    boolean use;
    boolean attack;
    int attackClicks;
    int useClicks;
    boolean swapHands;
    boolean openInventory;
    private boolean owned;

    Controls(Host host) {
        this.host = host;
    }

    void clear() {
        this.attack = false;
        this.use = false;
        this.sprint = false;
        this.sneak = false;
        this.jump = false;
        this.right = false;
        this.left = false;
        this.back = false;
        this.forward = false;
        this.useClicks = 0;
        this.attackClicks = 0;
        this.openInventory = false;
        this.swapHands = false;
    }

    void walk(double dx, double dz) {
        this.right = false;
        this.left = false;
        this.back = false;
        this.forward = false;
        double len = Math.sqrt((double)(dx * dx + dz * dz));
        PlayerEntity p = this.host.player();
        if (len < 1.0E-4 || p == null) {
            return;
        }
        float yaw = p.getYaw() * ((float)Math.PI / 180);
        double along = -(dx /= len) * (double)MathHelper.sin((double)yaw) + (dz /= len) * (double)MathHelper.cos((double)yaw);
        double toLeft = dx * (double)MathHelper.cos((double)yaw) + dz * (double)MathHelper.sin((double)yaw);
        this.forward = along > 0.38;
        this.back = along < -0.38;
        this.left = toLeft > 0.38;
        this.right = toLeft < -0.38;
    }

    void clickAttack() {
        ++this.attackClicks;
    }

    void clickUse() {
        ++this.useClicks;
    }

    void swapHands() {
        this.swapHands = true;
    }

    void openInventory() {
        this.openInventory = true;
    }

    void apply() {
        this.host.apply(this);
        this.useClicks = 0;
        this.attackClicks = 0;
        this.openInventory = false;
        this.swapHands = false;
        this.owned = true;
    }

    void release() {
        if (!this.owned) {
            return;
        }
        this.clear();
        this.apply();
        this.owned = false;
    }
}

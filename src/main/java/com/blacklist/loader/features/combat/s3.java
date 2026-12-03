/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ForwardTap
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.ForwardTap;
import com.blacklist.loader.features.combat.i;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

public final class s3
implements ForwardTap {
    private final i.c w = new i.c();
    private final i.j R = new i.j();

    public boolean qualifies(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, float f2, boolean bl7) {
        return i.qualifies(bl, bl2, bl3, bl4, bl5, bl6, f2, bl7);
    }

    public void forgetAttack() {
        this.R.clear();
    }

    public void beginAttack(Object object, Object object2, boolean bl) {
        this.R.n(object, object2, bl);
    }

    public void observeAttack(Object object, Object object2) {
        this.R.Q(object, object2);
    }

    public boolean finishAttack(Object object, Object object2) {
        return this.R.A(object, object2);
    }

    public void arm(int n2) {
        this.w.arm(n2);
    }

    public boolean poll(int n2, boolean bl) {
        return this.w.poll(n2, bl);
    }

    public boolean suppressing(int n2) {
        return this.w.suppressing(n2);
    }

    public boolean pending() {
        return this.w.pending();
    }

    public void clear() {
        this.w.clear();
        this.R.clear();
    }

    public PlayerInput release(PlayerInput playerInput) {
        return i.release(playerInput);
    }

    public Vec2f vector(PlayerInput playerInput) {
        return i.vector(playerInput);
    }
}


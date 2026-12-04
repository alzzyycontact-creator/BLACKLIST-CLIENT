/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec2f
 */
package com.blacklist.loader;

import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

public interface ForwardTap
extends AutoCloseable {
    public boolean qualifies(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, float var7, boolean var8);

    public void forgetAttack();

    public void beginAttack(Object var1, Object var2, boolean var3);

    public void observeAttack(Object var1, Object var2);

    public boolean finishAttack(Object var1, Object var2);

    public void arm(int var1);

    public boolean poll(int var1, boolean var2);

    public boolean suppressing(int var1);

    public boolean pending();

    public void clear();

    public PlayerInput release(PlayerInput var1);

    public Vec2f vector(PlayerInput var1);

    @Override
    default public void close() {
        this.clear();
    }
}


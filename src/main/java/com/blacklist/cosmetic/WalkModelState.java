/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 */
package com.blacklist.cosmetic;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public interface WalkModelState {
    public void blacklistRestoreWalkRig();

    public void blacklistApplyJoints(float[] var1, PlayerEntityRenderState var2);
}


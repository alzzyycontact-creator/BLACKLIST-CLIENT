package com.blacklist.cosmetic;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public interface WalkModelState {
    public void blacklistRestoreWalkRig();

    public void blacklistApplyJoints(float[] var1, PlayerEntityRenderState var2);
}


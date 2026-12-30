package com.blacklist.mixin.cosmetic;

import com.blacklist.cosmetic.CrystalIdentity;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value={EndCrystalEntityRenderState.class})
public class CrystalStateMixin
implements CrystalIdentity {
    @Unique
    private int W = Integer.MIN_VALUE;

    @Override
    public int blacklistCrystalId() {
        return this.W;
    }

    @Override
    public void blacklistCrystalId(int n) {
        this.W = n;
    }
}


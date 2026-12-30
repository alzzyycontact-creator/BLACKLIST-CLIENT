package com.blacklist.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={ClientPlayerInteractionManager.class})
public interface LungeGameModeAccessor {
    @Invoker(value="syncSelectedSlot")
    public void blacklistSyncCarriedItem();

    @Accessor(value="blockBreakingCooldown")
    public int blacklistDestroyDelay();

    @Accessor(value="blockBreakingCooldown")
    public void blacklistDestroyDelay(int var1);

    @Accessor(value="currentBreakingProgress")
    public float blacklistDestroyProgress();

    @Accessor(value="breakingBlock")
    public boolean blacklistIsDestroying();

    @Accessor(value="currentBreakingPos")
    public BlockPos blacklistDestroyBlockPos();

    @Accessor(value="currentBreakingPos")
    public void blacklistDestroyBlockPos(BlockPos var1);

    @Accessor(value="lastSelectedSlot")
    public int blacklistCarriedIndex();
}


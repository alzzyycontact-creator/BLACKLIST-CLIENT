package com.blacklist.mixin;

import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={KeyBinding.class})
public interface CombatKeyAccessor {
    @Accessor(value="timesPressed")
    public int blacklistClickCount();

    @Accessor(value="timesPressed")
    public void blacklistSetClickCount(int var1);
}


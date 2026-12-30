package com.blacklist.mixin.audio;

import net.minecraft.client.sound.Source;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Source.class})
public interface ChannelSourceAccessor {
    @Accessor(value="pointer")
    public int blacklist$source();
}


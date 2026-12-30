package com.blacklist.mixin;

import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={HandledScreen.class})
public interface HoverTotemScreenAccessor {
    @Accessor(value="focusedSlot")
    public Slot blacklistHoveredSlot();
}


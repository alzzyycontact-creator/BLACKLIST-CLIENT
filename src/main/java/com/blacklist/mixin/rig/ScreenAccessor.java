package com.blacklist.mixin.rig;

import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Screen.class})
public interface ScreenAccessor {
    @Accessor(value="title")
    public Text BlacklistRig$getTitle();

    @Mutable
    @Accessor(value="title")
    public void BlacklistRig$setTitle(Text var1);
}


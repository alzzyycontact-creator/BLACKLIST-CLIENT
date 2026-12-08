/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={HandledScreen.class})
public interface Ui3DScreenAccessor {
    @Accessor(value="x")
    public int blacklistLeftPos();

    @Accessor(value="y")
    public int blacklistTopPos();

    @Accessor(value="backgroundWidth")
    public int blacklistImageWidth();

    @Accessor(value="backgroundHeight")
    public int blacklistImageHeight();
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.dialog.type.Dialog
 *  net.minecraft.client.gui.screen.dialog.DialogScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin.bot;

import net.minecraft.dialog.type.Dialog;
import net.minecraft.client.gui.screen.dialog.DialogScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={DialogScreen.class})
public interface BotDialogAccessor {
    @Accessor(value="dialog")
    public Dialog blacklist$dialog();
}


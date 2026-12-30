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


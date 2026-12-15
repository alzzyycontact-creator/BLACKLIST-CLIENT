package com.blacklist.mixin;

import com.blacklist.module.modules.player.AntiFarmLag;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundSystem.class)
public abstract class AntiFarmLagSoundMixin {
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;", at = @At("HEAD"), cancellable = true)
    private void blacklist$farmMachineRepeats(SoundInstance sound, CallbackInfoReturnable<SoundSystem.PlayResult> cir) {
        if (AntiFarmLag.dropMachineSound(sound)) cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
    }
}

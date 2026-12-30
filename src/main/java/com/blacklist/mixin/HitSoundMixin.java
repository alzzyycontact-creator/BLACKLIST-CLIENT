package com.blacklist.mixin;

import com.blacklist.module.modules.render.HitSounds;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={SoundSystem.class})
public class HitSoundMixin {
    @Inject(method={"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistMuteVanillaHit(SoundInstance soundInstance, CallbackInfoReturnable<SoundSystem.PlayResult> callbackInfoReturnable) {
        HitSounds hitSounds = HitSounds.getInstance();
        if (hitSounds != null && hitSounds.shouldMuteVanillaHit(soundInstance)) {
            callbackInfoReturnable.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
        }
    }
}


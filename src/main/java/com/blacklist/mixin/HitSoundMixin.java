/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundSystem
 *  net.minecraft.client.sound.SoundSystem$PlayResult
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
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


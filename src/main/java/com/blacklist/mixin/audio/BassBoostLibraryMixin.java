package com.blacklist.mixin.audio;

import com.blacklist.audio.BassBoostAudio;
import net.minecraft.client.sound.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SoundEngine.class})
public abstract class BassBoostLibraryMixin {
    @Shadow
    private long devicePointer;

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void blacklist$createBassBoost(CallbackInfo callbackInfo) {
        BassBoostAudio.contextCreated(this.devicePointer);
    }

    @Inject(method={"close"}, at={@At(value="INVOKE", target="Lorg/lwjgl/openal/ALC10;alcDestroyContext(J)V")})
    private void blacklist$releaseBassBoost(CallbackInfo callbackInfo) {
        BassBoostAudio.contextDestroying();
    }
}


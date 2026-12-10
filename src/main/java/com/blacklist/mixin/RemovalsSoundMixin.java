/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundSystem
 *  net.minecraft.client.sound.SoundSystem$PlayResult
 *  net.minecraft.client.sound.Channel$SourceManager
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.Removals;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.Channel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={SoundSystem.class})
public abstract class RemovalsSoundMixin {
    @Shadow
    @Final
    private Map<SoundInstance, Channel.SourceManager> sources;
    @Unique
    private final Set<SoundInstance> T = new HashSet<SoundInstance>();

    @Shadow
    private float getAdjustedVolume(SoundInstance soundInstance) {
        throw new AssertionError((Object)"Mixin shadow");
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void activeChannels(CallbackInfo callbackInfo) {
        if (Removals.getInstance() == null || !Removals.getInstance().isRuntimeActive() && this.T.isEmpty()) {
            return;
        }
        this.T.retainAll(this.sources.keySet());
        for (Map.Entry<SoundInstance, Channel.SourceManager> entry : this.sources.entrySet()) {
            SoundInstance soundInstance = entry.getKey();
            if (Removals.blocksSound(soundInstance.getId().toString())) {
                if (!this.T.add(soundInstance)) continue;
                entry.getValue().run(source -> source.setVolume(0.0f));
                continue;
            }
            if (!this.T.remove(soundInstance)) continue;
            float f = this.getAdjustedVolume(soundInstance);
            entry.getValue().run(source -> source.setVolume(f));
        }
    }

    @Inject(method={"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"}, at={@At(value="HEAD")}, cancellable=true)
    private void sound(SoundInstance soundInstance, CallbackInfoReturnable<SoundSystem.PlayResult> callbackInfoReturnable) {
        if (Removals.blocksSound(soundInstance.getId().toString())) {
            callbackInfoReturnable.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
        }
    }

    @Inject(method={"getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"}, at={@At(value="RETURN")}, cancellable=true)
    private void activeSound(SoundInstance soundInstance, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if (Removals.blocksSound(soundInstance.getId().toString())) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(0.0f));
        }
    }
}


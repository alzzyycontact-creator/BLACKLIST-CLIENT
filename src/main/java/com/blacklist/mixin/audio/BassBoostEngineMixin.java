/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundSystem
 *  net.minecraft.client.sound.Source
 *  net.minecraft.client.sound.Channel$SourceManager
 *  net.minecraft.client.sound.SoundExecutor
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.audio;

import com.blacklist.audio.BassBoostAudio;
import com.blacklist.module.modules.player.BassBooster;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.Source;
import net.minecraft.client.sound.Channel;
import net.minecraft.client.sound.SoundExecutor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SoundSystem.class})
public abstract class BassBoostEngineMixin {
    @Shadow
    @Final
    private SoundExecutor taskQueue;
    @Shadow
    @Final
    private Map<SoundInstance, Channel.SourceManager> sources;

    @Inject(method={"tick(Z)V"}, at={@At(value="HEAD")})
    private void blacklist$syncBassBoost(boolean bl, CallbackInfo callbackInfo) {
        BassBoostAudio.sync(BassBooster.tuning(), (Executor)this.taskQueue, this.sources);
    }

    @WrapOperation(method={"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/sound/Channel$SourceManager;run(Ljava/util/function/Consumer;)V", ordinal=0)})
    private void q(Channel.SourceManager sourceManager, Consumer<Source> consumer, Operation<Void> operation, SoundInstance soundInstance) {
        operation.call(new Object[]{sourceManager, consumer});
        BassBoostAudio.started(soundInstance, sourceManager);
    }
}


package com.blacklist.mixin;

import com.blacklist.module.modules.finding.SoundDebug;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class SoundDebugPacketMixin {
    @Inject(method = "onPlaySound", at = @At("HEAD"))
    private void blacklist$soundEvidence(PlaySoundS2CPacket packet, CallbackInfo ci) {
        SoundDebug.receive(packet.getSound().value().id().toString(), packet.getX(), packet.getY(), packet.getZ());
    }
}

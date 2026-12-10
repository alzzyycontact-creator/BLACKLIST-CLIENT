/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket
 *  net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.finding.FindingLight;
import com.blacklist.module.modules.finding.MotionScanner;
import com.blacklist.module.modules.finding.PrimeChunkFinder;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class FindingLightMixin {
    @Shadow
    private ClientWorld world;

    @Inject(method={"onChunkData"}, at={@At(value="TAIL")})
    private void captureChunkLight(ChunkDataS2CPacket chunkDataS2CPacket, CallbackInfo callbackInfo) {
        PrimeChunkFinder.capture(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData(), true);
        FindingLight.capture(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData());
        MotionScanner.capture(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData());
    }

    @Inject(method={"onLightUpdate"}, at={@At(value="TAIL")})
    private void captureLightUpdate(LightUpdateS2CPacket lightUpdateS2CPacket, CallbackInfo callbackInfo) {
        PrimeChunkFinder.capture(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData(), false);
        FindingLight.capture(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData());
        MotionScanner.capture(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData());
    }
}


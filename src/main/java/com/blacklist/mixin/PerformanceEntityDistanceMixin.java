package com.blacklist.mixin;

import com.blacklist.module.modules.player.Performance;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={WorldRenderer.class})
public abstract class PerformanceEntityDistanceMixin {
    @ModifyArg(method={"fillEntityRenderStates"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;setRenderDistanceMultiplier(D)V")})
    private double blacklist$entityDistance(double d) {
        return Performance.entityViewScale(d);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.particle.ParticlesMode
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.WorldRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.Performance;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={ClientWorld.class})
public abstract class PerformanceParticlesMixin {
    @ModifyExpressionValue(method={"getParticlesMode"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;", ordinal=0)})
    private Object t(Object object) {
        Object object2;
        if (object instanceof ParticlesMode) {
            ParticlesMode particlesMode = (ParticlesMode)object;
            object2 = Performance.particleStatus(particlesMode);
        } else {
            object2 = object;
        }
        return object2;
    }

    @Mixin(value={WorldRenderer.class})
    public static abstract class Weather {
        @ModifyExpressionValue(method={"tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;", ordinal=0)})
        private Object h(Object object) {
            Object object2;
            if (object instanceof ParticlesMode) {
                ParticlesMode particlesMode = (ParticlesMode)object;
                object2 = Performance.particleStatus(particlesMode);
            } else {
                object2 = object;
            }
            return object2;
        }
    }
}


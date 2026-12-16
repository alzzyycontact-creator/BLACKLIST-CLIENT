/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.render;

import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.modules.combat.BacktrackEsp;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.effect.WorldVisualEffect;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.MinecraftClient;

final class VisualEffects {
    private static List<WorldVisualEffect> J = List.of();

    static void init(List<Module> list) {
        J = list.stream().map(VisualEffects::V).filter(Objects::nonNull).toList();
    }

    private static WorldVisualEffect V(Module module) {
        if (module instanceof WorldVisualEffect) {
            WorldVisualEffect worldVisualEffect = (WorldVisualEffect)((Object)module);
            return worldVisualEffect;
        }
        if (module instanceof Backtrack) {
            Backtrack backtrack = (Backtrack)module;
            return BacktrackEsp.of(backtrack);
        }
        return null;
    }

    static void tick(MinecraftClient minecraftClient) {
        com.blacklist.render.vamp.ExpandedVisuals.tick(minecraftClient);
        for (WorldVisualEffect worldVisualEffect : J) {
            if (!VisualEffects.R(worldVisualEffect)) continue;
            VisualRuntime.stage(worldVisualEffect.effectName(), () -> worldVisualEffect.tick(minecraftClient));
        }
    }

    static void prepare(float f, CameraRenderState cameraRenderState) {
        for (WorldVisualEffect worldVisualEffect : J) {
            if (!VisualEffects.R(worldVisualEffect)) continue;
            VisualRuntime.stage(worldVisualEffect.effectName(), () -> {
                long l = RenderProfiler.begin();
                try {
                    worldVisualEffect.prepare(f, cameraRenderState);
                }
                finally {
                    RenderProfiler.end(worldVisualEffect.effectName() + " preparation CPU", l);
                }
            });
        }
    }

    static void render(Render3D render3D, boolean bl) {
        if (!bl) {
            var sky=com.blacklist.gui.MenuServices.getModules().stream().filter(m->m instanceof com.blacklist.module.modules.render.ShaderSkies).findFirst().orElse(null);
            if(sky instanceof com.blacklist.module.modules.render.ShaderSkies shader) VisualRuntime.stage("Shader Skies",()->shader.onWorldRender(com.blacklist.render.VisualClock.partial(),render3D.worldViewMatrix()));
            VisualRuntime.stage("Glass Body",()->com.blacklist.module.modules.render.Glass.renderBody(render3D.worldViewMatrix()));
            com.blacklist.render.vamp.ExpandedVisuals.render(render3D);
        }
        if (bl && EffectBudgets.quality == PostEffects.Quality.Off) {
            return;
        }
        for (WorldVisualEffect worldVisualEffect : J) {
            if (!VisualEffects.R(worldVisualEffect)) continue;
            VisualRuntime.stage(worldVisualEffect.effectName(), () -> {
                long l = RenderProfiler.begin();
                try {
                    worldVisualEffect.render(render3D, bl);
                    render3D.softParticles(false);
                    render3D.blend(ParticleEmitter.Blend.ALPHA);
                    RenderProfiler.end(worldVisualEffect.effectName() + (bl ? " glow CPU" : " base CPU"), l);
                }
                catch (Throwable throwable) {
                    render3D.softParticles(false);
                    render3D.blend(ParticleEmitter.Blend.ALPHA);
                    RenderProfiler.end(worldVisualEffect.effectName() + (bl ? " glow CPU" : " base CPU"), l);
                    throw throwable;
                }
            });
        }
    }

    private static boolean R(WorldVisualEffect worldVisualEffect) {
        Module module;
        if (worldVisualEffect instanceof BacktrackEsp) {
            BacktrackEsp backtrackEsp = (BacktrackEsp)worldVisualEffect;
            return backtrackEsp.active();
        }
        return !(worldVisualEffect instanceof Module) || (module = (Module)((Object)worldVisualEffect)).isRuntimeActive();
    }

    static boolean glowing() {
        return EffectBudgets.quality != PostEffects.Quality.Off && J.stream().anyMatch(worldVisualEffect -> VisualEffects.R(worldVisualEffect) && !VisualRuntime.quarantined(worldVisualEffect.effectName()) && worldVisualEffect.glowing());
    }

    static boolean soft() {
        return EffectBudgets.quality != PostEffects.Quality.Off && J.stream().anyMatch(worldVisualEffect -> VisualEffects.R(worldVisualEffect) && !VisualRuntime.quarantined(worldVisualEffect.effectName()) && worldVisualEffect.soft());
    }

    static void clear() {
        com.blacklist.module.modules.render.Glass.release();
        com.blacklist.gui.MenuServices.getModules().stream().filter(m->m instanceof com.blacklist.module.modules.render.ShaderSkies)
                .forEach(m->((com.blacklist.module.modules.render.ShaderSkies)m).release());
        com.blacklist.render.vamp.ExpandedVisuals.clear();
        for (WorldVisualEffect worldVisualEffect : J) {
            VisualEffects.clear(worldVisualEffect.effectName());
        }
    }

    static void clear(String string) {
        for (WorldVisualEffect worldVisualEffect : J) {
            if (!worldVisualEffect.effectName().equals(string)) continue;
            try {
                worldVisualEffect.clear();
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.once("Render", "Effect cleanup failed: " + string, runtimeException);
            }
        }
    }

    private VisualEffects() {
    }
}


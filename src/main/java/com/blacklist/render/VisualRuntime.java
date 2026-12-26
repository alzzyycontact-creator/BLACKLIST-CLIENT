/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.render;

import com.blacklist.gui.HudOverlay;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.cosmetic.CrystalChams;
import com.blacklist.cosmetic.Pets;
import com.blacklist.material.SnowGround;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.AuraIndicator;
import com.blacklist.module.modules.render.AmbientParticles;
import com.blacklist.module.modules.render.BlockOverlay;
import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.DamageMarkers;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.LineGlyphs;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.PearlParticles;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.TargetAura;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.modules.render.WorldLyrics;
import com.blacklist.render.BodyTrailEngine;
import com.blacklist.render.DistanceFogRenderer;
import com.blacklist.render.EntityMaskRenderer;
import com.blacklist.render.GlassMaterial;
import com.blacklist.render.GuiAurora;
import com.blacklist.render.HandChamsRenderer;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.LocalizedRefraction;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RenderServices;
import com.blacklist.render.SceneResources;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.Theme;
import com.blacklist.render.TrailEngine;
import com.blacklist.render.UiFont;
import com.blacklist.render.UiGoo;
import com.blacklist.render.VisualClock;
import com.blacklist.render.VisualEffects;
import com.blacklist.render.WorldLightingTint;
import com.blacklist.render.block.PlacementHighlight;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.emote.YartSmoke;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;

public final class VisualRuntime {
    public static final ParticleEngine PARTICLES = new ParticleEngine();
    public static final TrailEngine TRAILS = new TrailEngine();
    public static final BodyTrailEngine BODY_TRAILS = new BodyTrailEngine();
    private static List<PlacementHighlight> e = List.of();
    private static RenderBatch m;
    private static ClientWorld H;
    private static boolean b;
    private static int S;
    private static LivingEntity X;
    private static double q;
    private static WorldRenderState E;
    private static float Q;
    private static EntityRenderState f;
    private static ModelVisualRenderer.Material U;
    private static double G;
    private static double y;
    private static int M;
    private static boolean z;
    private static boolean T;
    private static Boolean V;
    private static final Set<String> K;
    private static int r;

    public static void stage(String string, Runnable runnable) {
        if (r != PostEffects.resourceGeneration) {
            K.clear();
            r = PostEffects.resourceGeneration;
        }
        if (K.contains(string)) {
            return;
        }
        try {
            runnable.run();
        }
        catch (RuntimeException runtimeException) {
            Module module;
            K.add(string);
            BlacklistLog.error("Render", "Cosmetic stage=" + string + "; suspended until resource reload (F3+T). Other stages remain enabled", runtimeException);
            try {
                com.blacklist.gui.NotificationManager.getInstance().pushStandard("Visual paused: " + string,
                        "F3+T retries · latest.log · other visuals OK",
                        com.blacklist.gui.NotificationManager.NotifType.WARNING, 8000L);
            } catch (RuntimeException notificationError) {
                BlacklistLog.once("Render", "Could not display render failure notification", notificationError);
            }
            try {
                VisualEffects.clear(string);
                if (string.equals("Chams") && (module = Chams.getInstance()) != null) {
                    ((Chams)module).clear();
                }
                if (string.equals("CrystalChams") && (module = CrystalChams.getInstance()) != null) {
                    ((CrystalChams)module).clear();
                }
                if (string.equals("Pets") && (module = Pets.getInstance()) != null) {
                    ((Pets)module).clear();
                }
                if (string.equals("CryptoPets") && (module = CryptoPets.getInstance()) != null) {
                    ((CryptoPets)module).clear();
                }
                if (string.equals("EmoteProps")) {
                    Emotes.clearProps();
                    YartSmoke.clear();
                }
                if (string.equals("PlayerModel") && (module = PlayerModel.getInstance()) != null) {
                    ((PlayerModel)module).suspendRendering();
                }
                if (string.equals("SnowGround") && (module = SnowGround.getInstance()) != null) {
                    ((SnowGround)module).suspendRendering();
                }
                if (string.equals("Finisher") && (module = KillFX.getInstance()) != null) {
                    ((KillFX)module).clear();
                }
                if (m != null) {
                    m.discard();
                }
            } catch (RuntimeException cleanupError) {
                BlacklistLog.once("Render", "Quarantined stage cleanup failed: " + string, cleanupError);
            }
        }
    }

    public static boolean quarantined(String string) {
        return !VisualRuntime.stageAvailable(string);
    }

    public static boolean stageAvailable(String string) {
        return r != PostEffects.resourceGeneration || !K.contains(string);
    }

    private static void I(String string, Render3D render3D, Runnable runnable) {
        VisualRuntime.stage(string, () -> {
            try {
                runnable.run();
            }
            finally {
                render3D.softParticles(false);
                render3D.blend(ParticleEmitter.Blend.ALPHA);
            }
        });
    }

    private static void U(WorldExtractionContext worldExtractionContext) {
        WorldLyrics worldLyrics;
        DamageMarkers damageMarkers;
        Wings wings;
        ChinaHat chinaHat;
        Chams chams;
        CryptoPets cryptoPets;
        Pets pets;
        CrystalChams crystalChams;
        KillFX killFX;
        JumpFX jumpFX;
        RenderFrameContext.frustum(worldExtractionContext.frustum());
        E = worldExtractionContext.worldState();
        T = false;
        for (PlacementHighlight object2 : e) {
            VisualRuntime.stage(object2.stageName(), () -> object2.extract(worldExtractionContext));
        }
        Q = worldExtractionContext.tickCounter().getTickProgress(false);
        CameraRenderState cameraRenderState = VisualRuntime.E.cameraRenderState;
        GlassMaterial.prepare(cameraRenderState);
        VisualEffects.prepare(Q, cameraRenderState);
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null) {
            VisualRuntime.stage("PlayerModel", () -> playerModel.prepare(Q, cameraRenderState.pos));
        }
        if ((jumpFX = JumpFX.getInstance()) != null) {
            VisualRuntime.stage("JumpFX", jumpFX::prepare);
        }
        if ((killFX = KillFX.getInstance()) != null) {
            VisualRuntime.stage("KillFX", () -> killFX.prepare(cameraRenderState));
        }
        if ((crystalChams = CrystalChams.getInstance()) != null) {
            VisualRuntime.stage("CrystalChams", () -> crystalChams.prepare(Q));
        }
        if ((pets = Pets.getInstance()) != null) {
            VisualRuntime.stage("Pets", () -> pets.prepare(Q, cameraRenderState));
        }
        if ((cryptoPets = CryptoPets.getInstance()) != null) {
            VisualRuntime.stage("CryptoPets", () -> cryptoPets.prepare(Q, cameraRenderState));
        }
        VisualRuntime.stage("EmoteProps", () -> {
            Emotes.prepareProps(Q);
            YartSmoke.prepare(Q);
        });
        SnowGround snowGround = SnowGround.getInstance();
        if (snowGround != null) {
            VisualRuntime.stage("SnowGround", () -> snowGround.prepare(Q, cameraRenderState));
        }
        VisualRuntime.stage("Trails", () -> TRAILS.prepare(cameraRenderState.pos, Q));
        VisualRuntime.stage("Body Trails", () -> BODY_TRAILS.prepare(cameraRenderState.pos, Q));
        VisualRuntime.stage("GhostEcho", () -> Trails.prepareGhosts(cameraRenderState.pos));
        VisualRuntime.stage("Comets", () -> SelfVisuals.prepareComets(Q));
        VisualRuntime.stage("HitZone", AuraIndicator::prepare);
        TargetAura targetAura = TargetAura.getInstance();
        if (targetAura != null) {
            VisualRuntime.stage("TargetAura", () -> targetAura.prepare(Q));
        }
        VisualRuntime.stage("Particles", () -> PARTICLES.prepare(cameraRenderState.pos, Q, worldExtractionContext.frustum()));
        AmbientParticles ambientParticles = AmbientParticles.getInstance();
        if (ambientParticles != null && ambientParticles.isOperational()) {
            VisualRuntime.stage("Ambient Particles", () -> ambientParticles.field().prepare(cameraRenderState.pos, Q, worldExtractionContext.frustum()));
        }
        if ((chams = Chams.getInstance()) != null) {
            VisualRuntime.stage("Chams", () -> chams.prepare(Q, worldExtractionContext.frustum()));
        }
        if ((chinaHat = ChinaHat.getInstance()) != null) {
            VisualRuntime.stage("ChinaHat", () -> chinaHat.prepare(Q));
        }
        PlayerModel hatModel = PlayerModel.getInstance();
        if (hatModel != null) {
            VisualRuntime.stage("PlayerModelHat", () -> hatModel.prepareHat(Q));
        }
        if ((wings = Wings.getInstance()) != null) {
            VisualRuntime.stage("Wings", () -> wings.prepare(Q));
        }
        if ((damageMarkers = DamageMarkers.getInstance()) != null) {
            VisualRuntime.stage("DamageMarkers", () -> damageMarkers.prepare(cameraRenderState));
        }
        if ((worldLyrics = WorldLyrics.getInstance()) != null) {
            VisualRuntime.stage("WorldLyrics", () -> worldLyrics.prepare(cameraRenderState));
        }
        f = null;
        SelfVisuals selfVisuals = SelfVisuals.getInstance();
        U = null;
        z = false;
        y = 0.0;
        if (selfVisuals != null && selfVisuals.active() && selfVisuals.outlineStyle()) {
            VisualRuntime.stage("SelfVisuals", () -> {
                f = ModelVisualRenderer.snapshot((Entity)MinecraftClient.getInstance().player, Q);
                U = !selfVisuals.materialStyle() ? null : (selfVisuals.material() == null ? ModelVisualRenderer.Material.TINT : selfVisuals.material());
                G = selfVisuals.bodyOpacity();
                M = Theme.accent;
                y = selfVisuals.glassStyle() && (Boolean)selfVisuals.glassEnhanced.getValue() != false ? (Double)selfVisuals.glassRefraction.getValue() : 0.0;
                z = selfVisuals.materialStyle() && (Boolean)selfVisuals.modelBloom.getValue() != false && (!selfVisuals.glassStyle() || EffectBudgets.quality != PostEffects.Quality.Off);
            });
        }
    }

    public static boolean available() {
        return !b;
    }

    public static List<EntityRenderState> levelEntityStates() {
        return E == null ? List.of() : VisualRuntime.E.entityRenderStates;
    }

    public static boolean replacesSelf(EntityRenderState entityRenderState) {
        return f != null && U != null && E != null && VisualRuntime.E.entityRenderStates.contains(entityRenderState);
    }

    public static void init() {
        VisualEffects.init(RenderServices.modules());
        e = RenderServices.modules().stream().map(PlacementHighlight::of).filter(Objects::nonNull).toList();
        ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
            JumpFX jumpFX = JumpFX.getInstance();
            if (jumpFX != null && !minecraftClient.isPaused()) {
                jumpFX.afterMovement();
            }
            if (!minecraftClient.isPaused()) {
                VisualEffects.tick(minecraftClient);
            }
        });
        ClientTickEvents.START_CLIENT_TICK.register(minecraftClient -> {
            Module module;
            FlameHands.checkHands();
            if (minecraftClient.world != H) {
                PlayerModel playerModel;
                BlockOverlay blockOverlay;
                JumpFX jumpFX;
                KillFX killFX;
                WorldLyrics worldLyrics;
                DamageMarkers damageMarkers;
                CryptoPets cryptoPets;
                Pets pets;
                VisualEffects.clear();
                VisualRuntime.stage("Scene resource cleanup", SceneResources::close);
                VisualRuntime.stage("Refraction cleanup", LocalizedRefraction::close);
                EchoHand.closeHands();
                HandChamsRenderer.close();
                FlameHands.clearHands();
                module = CrystalChams.getInstance();
                if (module != null) {
                    ((CrystalChams)module).clear();
                }
                if ((pets = Pets.getInstance()) != null) {
                    pets.clear();
                }
                if ((cryptoPets = CryptoPets.getInstance()) != null) {
                    cryptoPets.clear();
                }
                if ((damageMarkers = DamageMarkers.getInstance()) != null) {
                    damageMarkers.clear();
                }
                if ((worldLyrics = WorldLyrics.getInstance()) != null) {
                    worldLyrics.clearVisuals();
                }
                if ((killFX = KillFX.getInstance()) != null) {
                    killFX.clear();
                }
                e.forEach(PlacementHighlight::clear);
                H = minecraftClient.world;
                E = null;
                f = null;
                PARTICLES.clear();
                TRAILS.clear();
                BODY_TRAILS.clear();
                Trails.clearGhosts();
                SelfVisuals.clearComets();
                AmbientParticles ambientParticles = AmbientParticles.getInstance();
                if (ambientParticles != null) {
                    ambientParticles.clear();
                }
                if ((jumpFX = JumpFX.getInstance()) != null) {
                    jumpFX.clear();
                }
                if ((blockOverlay = BlockOverlay.getInstance()) != null) {
                    blockOverlay.clear();
                }
                WorldColor.resetGrade();
                MotionBlur.closeResources();
                DistanceFogRenderer.close();
                EntityMaskRenderer.close();
                WorldLightingTint.close();
                SoftParticles.close();
                ModelVisualRenderer.clear();
                Chams chams = Chams.getInstance();
                if (chams != null) {
                    chams.clear();
                }
                if ((playerModel = PlayerModel.getInstance()) != null) {
                    playerModel.clear();
                }
                X = null;
                HudOverlay.clearTarget();
                HudOverlay.clearRendered();
                BlacklistLog.debug("Render", "World changed; transient effects cleared", new Object[0]);
            }
            if (!minecraftClient.isPaused()) {
                VisualClock.tick();
                Trails.tickGhosts();
                PARTICLES.tick(1.0, (vec3d, vec3d2) -> ParticleContact.trace(minecraftClient.world, vec3d, vec3d2));
                TRAILS.tick();
                BODY_TRAILS.tick();
                KillFX killEffect = KillFX.getInstance();
                if (killEffect != null) {
                    VisualRuntime.stage("KillFX", () -> VisualRuntime.R(killEffect));
                }
            }
        });
        WorldRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((worldExtractionContext, hitResult) -> {
            BlockOverlay blockOverlay = BlockOverlay.getInstance();
            if (blockOverlay != null) {
                blockOverlay.extract(worldExtractionContext, hitResult);
            }
        });
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((worldRenderContext, outlineRenderState) -> {
            BlockOverlay blockOverlay = BlockOverlay.getInstance();
            return blockOverlay == null || StreamProofRuntime.hidingWorldEffects() || !blockOverlay.replaces(outlineRenderState.pos(), worldRenderContext.worldState());
        });
        WorldRenderEvents.END_EXTRACTION.register(VisualRuntime::U);
        WorldRenderEvents.BEFORE_ENTITIES.register(worldRenderContext -> StreamProofRuntime.afterOpaqueTerrain());
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(worldRenderContext -> StreamProofRuntime.worldPass(() -> VisualRuntime.y(worldRenderContext)));
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> StreamProofRuntime.worldEffects(worldRenderContext, () -> VisualRuntime.x(worldRenderContext)));
        DistanceFogRenderer.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            SnowGround snowGround;
            SkyShader skyShader;
            PearlParticles pearlParticles;
            LineGlyphs lineGlyphs;
            BlockOverlay blockOverlay;
            JumpFX jumpFX;
            KillFX killFX;
            WorldLyrics worldLyrics;
            StreamProofRuntime.shutdown();
            VisualEffects.clear();
            VisualRuntime.stage("Scene resource cleanup", SceneResources::close);
            VisualRuntime.stage("Refraction cleanup", LocalizedRefraction::close);
            EchoHand.closeHands();
            FlameHands.clearHands();
            DamageMarkers damageMarkers = DamageMarkers.getInstance();
            if (damageMarkers != null) {
                damageMarkers.clear();
            }
            if ((worldLyrics = WorldLyrics.getInstance()) != null) {
                worldLyrics.clear();
            }
            if ((killFX = KillFX.getInstance()) != null) {
                killFX.clear();
            }
            e.forEach(PlacementHighlight::clear);
            PostEffects.close();
            SoftParticles.close();
            DistanceFogRenderer.close();
            EntityMaskRenderer.close();
            WorldLightingTint.close();
            Chams chams = Chams.getInstance();
            if (chams != null) {
                chams.clear();
            }
            Trails.clearGhosts();
            SelfVisuals.clearComets();
            AmbientParticles ambientParticles = AmbientParticles.getInstance();
            if (ambientParticles != null) {
                ambientParticles.clear();
            }
            if ((jumpFX = JumpFX.getInstance()) != null) {
                jumpFX.clear();
            }
            if ((blockOverlay = BlockOverlay.getInstance()) != null) {
                blockOverlay.clear();
            }
            if ((lineGlyphs = LineGlyphs.getInstance()) != null) {
                lineGlyphs.clear();
            }
            if ((pearlParticles = PearlParticles.getInstance()) != null) {
                pearlParticles.clear();
            }
            if ((skyShader = SkyShader.getInstance()) != null) {
                skyShader.clear();
            }
            if ((snowGround = SnowGround.getInstance()) != null) {
                snowGround.clear();
            }
            RenderServices.closeMenuBackground();
            GuiAurora.close();
            UiFont.close();
            UiGoo.close();
            RenderServices.closeClickGuiExit();
            if (m != null) {
                m.close();
            }
        });
        BlacklistLog.info("Render", "Shared effects initialized; depth-tested ribbons, particle pool, bloom and blur", new Object[0]);
    }

    public static void attack(LivingEntity livingEntity) {
        VisualRuntime.engage(livingEntity);
        HitFX hitFX = HitFX.getInstance();
        if (hitFX != null && hitFX.isOperational()) {
            hitFX.emit(livingEntity);
        }
    }

    public static void engage(LivingEntity livingEntity) {
        X = livingEntity;
        q = VisualClock.tickTime();
    }

    public static LivingEntity target() {
        return X != null && X.isAlive() && X.getEntityWorld() == MinecraftClient.getInstance().world && VisualClock.tickTime() - q < 3.0 ? X : null;
    }

    private static void J() {
        SceneResources.beginFrame();
        LocalizedRefraction.beginFrame();
        if (S != PostEffects.resourceGeneration) {
            S = PostEffects.resourceGeneration;
            ShaderManager.check(ShaderManager.WORLD);
            Render3D.checkSprites();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void y(WorldRenderContext worldRenderContext) {
        if (S != PostEffects.resourceGeneration) {
            b = false;
        }
        if (b || worldRenderContext.matrices() == null || worldRenderContext.worldState() != E) {
            return;
        }
        if (MinecraftClient.getInstance().world == null) {
            return;
        }
        if (m == null) {
            m = new RenderBatch();
        }
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        String string = "shader initialization before translucent terrain";
        try {
            VisualRuntime.J();
            T = true;
            EntityRenderState entityRenderState = f;
            string = "SelfVisuals outline mask / player material before translucent terrain";
            VisualRuntime.J(worldRenderContext, entityRenderState);
            string = "Comets before translucent terrain";
            Render3D render3D = new Render3D(worldRenderContext.matrices(), m, worldRenderContext.worldState().cameraRenderState);
            VisualRuntime.I("Comets", render3D, () -> {
                SelfVisuals.renderComets(render3D, false);
                m.draw();
            });
            SceneResources.colorChanged();
            SceneResources.depthChanged();
            if (entityRenderState != null && z || SelfVisuals.cometsGlowing()) {
                SceneResources.captureOpaqueDepth();
            }
        }
        catch (RuntimeException runtimeException) {
            b = true;
            BlacklistLog.error("Render", "VisualRuntime stage=" + string + "; output attachments restored; retry on resource reload", runtimeException);
        }
        finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
        }
    }

    private static void J(WorldRenderContext worldRenderContext, EntityRenderState entityRenderState) {
        if (entityRenderState != null && !Boolean.valueOf(T).equals(V)) {
            V = T;
            if (T) {
                BlacklistLog.info("SelfVisuals", "Drawing before translucent terrain; glass, water and ice blend over the player", new Object[0]);
            } else {
                BlacklistLog.warn("SelfVisuals", "Hook before translucent terrain did not run; drawing at END_MAIN, where glass hides the player", new Object[0]);
            }
        }
        VisualRuntime.stage("SelfVisuals outline", () -> EntityMaskRenderer.render(worldRenderContext.matrices(), entityRenderState));
        if (entityRenderState != null && U == ModelVisualRenderer.Material.GLASS && y > 0.0 && GlassMaterial.available()) {
            VisualRuntime.stage("Liquid Glass refraction", () -> LocalizedRefraction.render("Liquid Glass", () -> {
                try {
                    ModelVisualRenderer.draw(entityRenderState, worldRenderContext.matrices(), m, ModelVisualRenderer.Material.GLASS_MASK, -1, G, true, false);
                    m.draw();
                }
                finally {
                    m.discard();
                }
            }, y));
        }
        if (entityRenderState != null && U != null && (U != ModelVisualRenderer.Material.GLASS || GlassMaterial.available())) {
            VisualRuntime.stage("SelfVisuals", () -> {
                long l = RenderProfiler.begin();
                ModelVisualRenderer.draw(entityRenderState, worldRenderContext.matrices(), m, U, M, G, true);
                m.draw();
                SceneResources.colorChanged();
                SceneResources.depthChanged();
                RenderProfiler.end("SelfVisuals body material", l);
            });
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void x(WorldRenderContext worldRenderContext) {
        if (S != PostEffects.resourceGeneration) {
            b = false;
        }
        if (b || worldRenderContext.matrices() == null || worldRenderContext.worldState() != E) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == null) {
            return;
        }
        if (m == null) {
            m = new RenderBatch();
        }
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        String string = "shader initialization";
        try {
            WorldLyrics worldLyrics;
            AmbientParticles ambientParticles;
            if (T) {
                SceneResources.colorChanged();
                SceneResources.depthChanged();
            } else {
                VisualRuntime.J();
            }
            float f = Q;
            Render3D render3D = new Render3D(worldRenderContext.matrices(), m, worldRenderContext.worldState().cameraRenderState);
            string = "Chams nearest-surface gradient silhouette";
            Chams chams = Chams.getInstance();
            if (chams != null) {
                VisualRuntime.stage("Chams", () -> StreamProofRuntime.captured(() -> chams.render(worldRenderContext.matrices(), m, f)));
            }
            string = "Wings Ender Dragon opaque pass";
            Wings wings = Wings.getInstance();
            if (wings != null && wings.isOperational() && wings.enderDragon()) {
                VisualRuntime.stage("Wings", () -> {
                    if (wings.renderDragon(worldRenderContext.matrices(), m)) {
                        m.draw();
                        SceneResources.colorChanged();
                        SceneResources.depthChanged();
                    }
                });
            }
            boolean bl = (ambientParticles = AmbientParticles.getInstance()) != null && ambientParticles.isOperational() && !K.contains("Ambient Particles");
            SoftParticles.prepare(!K.contains("Particles") && PARTICLES.preparedSoft() || bl && ambientParticles.field().soft() || VisualEffects.soft());
            string = "Particles/Trails/Body Trails/TargetAura/GhostEcho/Comets/HitZone/BlockOverlay base geometry";
            VisualRuntime.c(worldRenderContext, render3D, f, false);
            PlayerModel playerModel = PlayerModel.getInstance();
            if (playerModel != null) {
                VisualRuntime.stage("PlayerModel", () -> playerModel.render(worldRenderContext.matrices(), m));
            }
            if (RenderServices.orderDropperPresent()) {
                VisualRuntime.stage("Order Dropper", () -> RenderServices.orderDropperSelection(worldRenderContext.matrices(), m, worldRenderContext.worldState().cameraRenderState.pos));
            }
            m.draw();
            SceneResources.colorChanged();
            SceneResources.depthChanged();
            string = "Placement highlight Galaxy boxes";
            PlacementHighlight.beginSurfaces();
            for (PlacementHighlight object2 : e) {
                VisualRuntime.stage(object2.stageName(), () -> object2.collectSurface(worldRenderContext.worldState()));
            }
            VisualRuntime.stage("PlacementHighlight galaxy", () -> StreamProofRuntime.captured(() -> PlacementHighlight.drawSurfaces(worldRenderContext.matrices())));
            EntityRenderState entityRenderState = VisualRuntime.f;
            string = "SelfVisuals outline mask / player material";
            if (!T) {
                VisualRuntime.J(worldRenderContext, entityRenderState);
            }
            TargetAura targetAura = TargetAura.getInstance();
            DamageMarkers damageMarkers = DamageMarkers.getInstance();
            if (damageMarkers != null) {
                VisualRuntime.stage("DamageMarkers", () -> damageMarkers.render(worldRenderContext.matrices(), worldRenderContext.worldState().cameraRenderState));
            }
            if ((worldLyrics = WorldLyrics.getInstance()) != null) {
                VisualRuntime.stage("WorldLyrics", () -> worldLyrics.render(worldRenderContext.matrices(), worldRenderContext.worldState().cameraRenderState, false));
            }
            JumpFX jumpFX = JumpFX.getInstance();
            BlockOverlay blockOverlay = BlockOverlay.getInstance();
            KillFX killFX = KillFX.getInstance();
            string = "ChinaHat after player materials";
            ChinaHat chinaHat = ChinaHat.getInstance();
            if (chinaHat != null) {
                VisualRuntime.stage("ChinaHat", () -> {
                    chinaHat.render(render3D, f);
                    m.draw();
                });
            }
            PlayerModel hatModel = PlayerModel.getInstance();
            if (hatModel != null && hatModel.hatPreview() != null) {
                VisualRuntime.stage("PlayerModelHat", () -> {
                    hatModel.renderHat(render3D);
                    m.draw();
                });
            }
            string = "Wings after player materials";
            if (wings != null && wings.isOperational() && !wings.enderDragon()) {
                VisualRuntime.I("Wings", render3D, () -> wings.render(render3D, m));
            }
            Framebuffer framebuffer = VisualEffects.glowing() || VisualRuntime.r(VisualClock.time()) || !K.contains("Particles") && PARTICLES.preparedGlowing() || bl && ambientParticles.field().glowing() || !K.contains("Trails") && TRAILS.preparedGlowing() || !K.contains("Body Trails") && BODY_TRAILS.preparedGlowing() || !K.contains("BlockOverlay") && blockOverlay != null && blockOverlay.glowing(worldRenderContext.worldState()) || e.stream().anyMatch(placementHighlight -> !K.contains(placementHighlight.stageName()) && placementHighlight.glowing(worldRenderContext.worldState())) || !K.contains("Comets") && SelfVisuals.cometsGlowing() || !K.contains("JumpFX") && jumpFX != null && jumpFX.glowing() || !K.contains("KillFX") && killFX != null && killFX.glowing() || !K.contains("HitZone") && AuraIndicator.glowing() || !K.contains("GhostEcho") && Trails.ghostsGlowing() || !K.contains("TargetAura") && targetAura != null && targetAura.glowing() || !K.contains("SelfVisuals") && entityRenderState != null && z && VisualRuntime.stageAvailable("SelfVisuals bloom") || !K.contains("Wings") && wings != null && wings.glowing() || !K.contains("ChinaHat") && chinaHat != null && chinaHat.glowing() || !K.contains("WorldLyrics") && worldLyrics != null && worldLyrics.glowing() ? PostEffects.beginGlow() : null;
            string = "explicit bloom mask / composite";
            if (framebuffer != null) {
                GpuTextureView gpuTextureView3;
                RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
                RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
                VisualRuntime.c(worldRenderContext, render3D, f, true);
                if (worldLyrics != null && worldLyrics.glowing()) {
                    VisualRuntime.stage("WorldLyrics", () -> worldLyrics.render(worldRenderContext.matrices(), worldRenderContext.worldState().cameraRenderState, true));
                }
                if (wings != null && wings.glowing()) {
                    VisualRuntime.I("Wings", render3D, () -> wings.renderGlow(render3D, m));
                }
                if (chinaHat != null && !K.contains("ChinaHat") && chinaHat.glowing()) {
                    VisualRuntime.stage("ChinaHat", () -> chinaHat.renderGlow(render3D, m));
                }
                Object object = gpuTextureView3 = T ? SceneResources.opaqueDepth() : null;
                if (gpuTextureView3 != null) {
                    RenderSystem.outputDepthTextureOverride = gpuTextureView3;
                }
                if (T) {
                    VisualRuntime.I("Comets", render3D, () -> {
                        SelfVisuals.renderComets(render3D, true);
                        m.draw();
                    });
                }
                if (entityRenderState != null && z) {
                    VisualRuntime.stage("SelfVisuals bloom", () -> {
                        ModelVisualRenderer.draw(entityRenderState, worldRenderContext.matrices(), m, U == ModelVisualRenderer.Material.GLASS ? ModelVisualRenderer.Material.GLASS_GLOW : U, M, U == ModelVisualRenderer.Material.GLASS ? G * 0.25 : 0.25, true, false);
                        m.draw();
                    });
                }
                RenderSystem.outputColorTextureOverride = gpuTextureView;
                RenderSystem.outputDepthTextureOverride = gpuTextureView2;
                PostEffects.compositeGlow();
            }
        }
        catch (RuntimeException runtimeException) {
            b = true;
            BlacklistLog.error("Render", "VisualRuntime stage=" + string + "; output attachments restored; retry on resource reload", runtimeException);
        }
        finally {
            WorldLyrics worldLyrics;
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            DamageMarkers damageMarkers = DamageMarkers.getInstance();
            if (damageMarkers != null) {
                damageMarkers.endFrame();
            }
            if ((worldLyrics = WorldLyrics.getInstance()) != null) {
                worldLyrics.endFrame();
            }
            if (m != null) {
                m.endFrame();
            }
            VisualRuntime.stage("Refraction cleanup", LocalizedRefraction::endFrame);
            VisualRuntime.stage("Scene resource cleanup", SceneResources::endFrame);
        }
    }

    public static void renderPetHud(DrawContext drawContext) {
        if (!VisualRuntime.available()) {
            return;
        }
        Pets pets = Pets.getInstance();
        if (pets != null) {
            VisualRuntime.stage("Pets", () -> pets.renderHud(drawContext));
        }
    }

    private static boolean r(double d) {
        LineGlyphs lineGlyphs = LineGlyphs.getInstance();
        PearlParticles pearlParticles = PearlParticles.getInstance();
        CrystalChams crystalChams = CrystalChams.getInstance();
        Pets pets = Pets.getInstance();
        CryptoPets cryptoPets = CryptoPets.getInstance();
        return !K.contains("Pets") && pets != null && pets.preparedGlowing() || !K.contains("CryptoPets") && cryptoPets != null && cryptoPets.preparedGlowing() || !K.contains("CrystalChams") && crystalChams != null && crystalChams.preparedGlowing() || !K.contains("LineGlyphs") && lineGlyphs != null && lineGlyphs.glowing(d) || !K.contains("PearlParticles") && pearlParticles != null && pearlParticles.glowing(d);
    }

    private static void c(WorldRenderContext worldRenderContext, Render3D render3D, float f, boolean bl) {
        PearlParticles pearlParticles;
        BlockOverlay blockOverlay;
        KillFX killFX;
        JumpFX jumpFX;
        AmbientParticles ambientParticles;
        CryptoPets cryptoPets;
        Pets pets;
        CrystalChams crystalChams;
        RenderBatch renderBatch = m;
        VisualEffects.render(render3D, bl);
        for (PlacementHighlight object2 : e) {
            VisualRuntime.I(object2.stageName(), render3D, () -> object2.render(render3D, bl, worldRenderContext.worldState()));
        }
        SnowGround snowGround = SnowGround.getInstance();
        if (!bl && snowGround != null) {
            VisualRuntime.I("SnowGround", render3D, () -> snowGround.render(render3D));
        }
        if ((crystalChams = CrystalChams.getInstance()) != null) {
            VisualRuntime.I("CrystalChams", render3D, () -> crystalChams.render(render3D, bl));
        }
        if ((pets = Pets.getInstance()) != null) {
            VisualRuntime.I("Pets", render3D, () -> pets.render(render3D, bl));
        }
        if ((cryptoPets = CryptoPets.getInstance()) != null) {
            VisualRuntime.I("CryptoPets", render3D, () -> cryptoPets.render(render3D, bl));
        }
        VisualRuntime.I("EmoteProps", render3D, () -> {
            Emotes.renderProps(render3D, bl);
            YartSmoke.render(render3D, bl);
        });
        VisualRuntime.I("Particles", render3D, () -> PARTICLES.render(render3D, worldRenderContext.worldState().cameraRenderState.pos, f, bl));
        VisualRuntime.I("Trails", render3D, () -> TRAILS.render(render3D, f, bl));
        VisualRuntime.I("Body Trails", render3D, () -> BODY_TRAILS.render(render3D, bl));
        if (!T) {
            VisualRuntime.I("Comets", render3D, () -> SelfVisuals.renderComets(render3D, bl));
        }
        if ((ambientParticles = AmbientParticles.getInstance()) != null && ambientParticles.isOperational()) {
            VisualRuntime.I("Ambient Particles", render3D, () -> ambientParticles.field().render(render3D, worldRenderContext.worldState().cameraRenderState.pos, f, bl));
        }
        if ((jumpFX = JumpFX.getInstance()) != null) {
            VisualRuntime.I("JumpFX", render3D, () -> jumpFX.render(render3D, bl));
        }
        if ((killFX = KillFX.getInstance()) != null) {
            VisualRuntime.I("Finisher", render3D, () -> killFX.render(render3D, worldRenderContext.matrices(), renderBatch, bl));
        }
        if ((blockOverlay = BlockOverlay.getInstance()) != null) {
            VisualRuntime.I("BlockOverlay", render3D, () -> blockOverlay.render(render3D, bl, worldRenderContext.worldState()));
        }
        VisualRuntime.I("HitZone", render3D, () -> AuraIndicator.renderZone(render3D, bl));
        TargetAura targetAura = TargetAura.getInstance();
        if (targetAura != null) {
            VisualRuntime.I("TargetAura", render3D, () -> targetAura.render(render3D, f, bl));
        }
        VisualRuntime.I("GhostEcho", render3D, () -> Trails.renderGhosts(worldRenderContext.matrices(), renderBatch, bl));
        LineGlyphs lineGlyphs = LineGlyphs.getInstance();
        if (lineGlyphs != null) {
            VisualRuntime.stage("LineGlyphs", () -> lineGlyphs.render(worldRenderContext.matrices(), renderBatch, worldRenderContext.worldState().cameraRenderState, VisualClock.time(), bl));
        }
        if ((pearlParticles = PearlParticles.getInstance()) != null) {
            VisualRuntime.stage("PearlParticles", () -> pearlParticles.render(worldRenderContext.matrices(), renderBatch, worldRenderContext.worldState().cameraRenderState, VisualClock.time(), bl));
        }
        VisualRuntime.stage("Shared geometry", renderBatch::draw);
    }

    private static /* synthetic */ void R(KillFX killFX) {
        killFX.tick();
    }

    static {
        S = -1;
        K = new HashSet<String>();
        r = -1;
    }
}


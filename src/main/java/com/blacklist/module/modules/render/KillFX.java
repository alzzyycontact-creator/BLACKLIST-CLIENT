/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.KillFxFactory
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.KillFinishers;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.VisualRuntime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public final class KillFX
extends Module {
    public static final int MAXIMUM = 4;
    public static final double RETIRE = 0.45;
    private static final boolean D = KillFX.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<KillFinishers> t;
    private static Supplier<KillFinishers> f;
    private static KillFX x;
    private final ModeSetting d = this.addSetting(new ModeSetting("Style", "Choose a finisher or vary each kill", "Random", "Random", "Barrage", "Nova Beam", "One Punch", "Singularity", "Blade Rain", "Absolute Zero", "Time Stop", "Thunder", "Blood Moon", "Spirit Dragon", "Thousand Cuts", "Skyfall", "Tung Tung", "Sakura", "BL", "Soul Extraction", "Soul Burst"));
    private final ModeSetting H = this.addSetting(new ModeSetting("Colors", "Authored palettes, your theme or custom colors", "Style", "Style", "Theme", "Custom"));
    private final ColorSetting c = this.addSetting(new ColorSetting("Primary Color", "Main energy color", -10101505));
    private final ColorSetting Q = this.addSetting(new ColorSetting("Secondary Color", "Trail and impact color", -32547));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Bloom", "Use the shared world bloom pass", true));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Sound", "Local windup and finishing cues", true));
    private final NumberSetting w = this.addSetting(new NumberSetting("Volume", "Local sound volume", 0.55, 0.0, 1.0, 0.05));
    private final NumberSetting U = this.addSetting(new NumberSetting("Render Distance", "Maximum distance in blocks", 48.0, 8.0, 64.0, 4.0));
    private final KillFinishers z = D ? null : new com.blacklist.loader.features.render.b();

    public KillFX() {
        super("Finisher", "Plays a finisher effect when a player you hit dies", Category.VISUALS, -1);
        x = this;
        this.c.visibleWhen(() -> this.H.is("Custom"));
        this.Q.visibleWhen(() -> this.H.is("Custom"));
        this.w.visibleWhen(() -> (Boolean)this.n.getValue());
        this.d.onChange(string -> {
            this.clear();
            BlacklistLog.info("KillFX", "Style changed: {}; active finishers cleared", string);
        });
    }

    public static KillFX getInstance() {
        return x;
    }

    public List<Setting<?>> effectSettings() {
        return List.of(this.d, this.H, this.c, this.Q);
    }

    public Setting<?> styleSetting() {
        return this.d;
    }

    public List<Setting<?>> feedbackSettings() {
        return List.of(this.j, this.n, this.w);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.U);
    }

    @Override
    public List<String> getSearchAliases() { return List.of("KillFX"); }

    public String styleDescription() {
        return switch ((String)this.d.getValue()) {
            case "Barrage" -> "A violet flurry of punches wreathes the body in purple flame before it detonates in a smoke cloud.";
            case "Nova Beam" -> "Energy gathers crackling in the victim's chest, then a beam from your position tears through them.";
            case "One Punch" -> "Energy converges for one instant, then a single cataclysmic punch shockwave.";
            case "Singularity" -> "A black hole opens, spiralling debris into its accretion disc before collapsing in a flash.";
            case "Blade Rain" -> "Golden summoning circles open and holy swords rain down, finished by a colossal blade slamming into the ground.";
            case "Absolute Zero" -> "Frost races over the body and freezes it solid, then the ice shatters.";
            case "Time Stop" -> "Time halts with dust hanging mid-air — then reality cracks and time resumes.";
            case "Thunder" -> "Three lightning bolts hammer the victim out of a clear sky.";
            case "Blood Moon" -> "A blood moon rises, crimson rain falls, and a red pulse detonates.";
            case "Spirit Dragon" -> "An ethereal dragon coils out of the body and ascends into the sky.";
            case "Thousand Cuts" -> "A blizzard of slash lines shreds the body, finished by a cross-cut.";
            case "Skyfall" -> "The victim is hurled into the sky inside spiralling rings, then crashes back down as a meteor.";
            case "Soul Burst" -> "A pillar of light rises as small souls spiral upward from the victim.";
            case "Soul Extraction" -> "A soul rises from the victim and travels along a luminous arc to your position at the kill.";
            case "BL" -> "Lifts the victim and assembles its skinned parts into a glowing Blacklist BL emblem facing your view.";
            case "Tung Tung" -> "Summons a towering Tung Tung Sahur, who raises his wooden bat and slams the victim to the ground.";
            case "Sakura" -> "A petal shockwave drops the victim, the body blooms into a swirling sphere under a pillar of light, then bursts and settles into a glowing yin-yang seal.";
            default -> "Varies between all finishers without repeating the last animation.";
        };
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("KillFX", "Enabled: {}; server death events only, four playing finishers maximum", this.d.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        KillFinishers killFinishers = this.D();
        if (killFinishers != null) {
            killFinishers.clear();
        }
    }

    private KillFinishers E() {
        MinecraftClient minecraftClient = KillFX.getMc();
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this) || !this.isRuntimeActive() || minecraftClient.world == null || minecraftClient.player == null) {
            this.clear();
            return null;
        }
        KillFinishers killFinishers = this.l();
        if (killFinishers != null) {
            killFinishers.track(minecraftClient.world, minecraftClient.player, PostEffects.resourceGeneration);
        }
        return killFinishers;
    }

    private KillFinishers.Options I() {
        return new KillFinishers.Options((String)this.d.getValue(), (String)this.H.getValue(), (Integer)this.c.getValue(), (Integer)this.Q.getValue(), (Boolean)this.j.getValue(), (Boolean)this.n.getValue(), (Double)this.w.getValue(), (Double)this.U.getValue());
    }

    public void onAttack(Entity target) {
        KillFinishers finishers = this.E();
        if (finishers != null) finishers.attack(target);
    }

    public void onDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
        KillFinishers killFinishers = this.E();
        if (killFinishers != null) {
            killFinishers.damage(entityDamageS2CPacket);
        }
    }

    public void onEntityEvent(EntityStatusS2CPacket entityStatusS2CPacket) {
        KillFinishers killFinishers = this.E();
        if (killFinishers != null) {
            killFinishers.entityEvent(entityStatusS2CPacket, this.I());
        }
    }

    public void tick() {
        KillFinishers killFinishers = this.E();
        if (killFinishers != null) {
            killFinishers.tick();
        }
    }

    public void prepare(CameraRenderState cameraRenderState) {
        KillFinishers killFinishers;
        KillFinishers killFinishers2 = this.D();
        if (killFinishers2 != null) {
            killFinishers2.endFrame();
        }
        if ((killFinishers = this.E()) != null) {
            killFinishers.prepare(cameraRenderState, (Double)this.U.getValue());
        }
    }

    public boolean hasFinishers() {
        KillFinishers killFinishers = this.D();
        return killFinishers != null && killFinishers.hasFinishers();
    }

    public void tag(Entity entity, EntityRenderState entityRenderState) {
        if (!this.isRuntimeActive()) {
            return;
        }
        KillFinishers killFinishers = this.l();
        if (killFinishers != null) {
            killFinishers.tag(entity, entityRenderState);
        }
    }

    public boolean replaces(EntityRenderState entityRenderState) {
        if (!this.isRuntimeActive() || !VisualRuntime.available() || !VisualRuntime.stageAvailable("KillFX") || ModelVisualRenderer.isSubmitting()) {
            return false;
        }
        KillFinishers killFinishers = this.l();
        return killFinishers != null && killFinishers.replaces(entityRenderState, KillFX.getMc().world, PostEffects.resourceGeneration);
    }

    public boolean glowing() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        KillFinishers killFinishers = this.l();
        return killFinishers != null && killFinishers.glowing();
    }

    public void render(Render3D render3D, MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isRuntimeActive()) {
            return;
        }
        KillFinishers killFinishers = this.l();
        if (killFinishers != null) {
            killFinishers.render(render3D, matrixStack, renderBatch, bl);
        }
    }

    private KillFinishers l() {
        return D ? (t == null ? null : t.get()) : this.z;
    }

    private KillFinishers D() {
        return D ? (f == null ? null : f.get()) : this.z;
    }

    public static void useStreamedFinishers(Supplier<KillFinishers> supplier, Supplier<KillFinishers> supplier2) {
        if (!D) {
            throw new IllegalStateException("The streamed KillFX host requires its bootstrap marker");
        }
        t = Objects.requireNonNull(supplier);
        f = Objects.requireNonNull(supplier2);
    }
}


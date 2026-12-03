/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.util.Hand
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.InputBinding;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.emote.HitProp;
import com.blacklist.render.emote.Smoke;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class YartHit
extends Module {
    private static final int G = 3;
    private static final int h = 6;
    private static YartHit k;
    public final KeybindSetting hitKey = this.addSetting(new KeybindSetting("Hit Key", "Press to take a hit whenever you want", 72));
    public final ModeSetting model;
    private final Map<HitProp, Smoke.Emitters> s;
    private HitProp u;
    private EmoteAnimation D;
    private Smoke.Track n;
    private int o;
    private int t;
    private boolean j;
    private boolean S;
    private Object M;
    private Object g;

    public YartHit() {
        super("Yart", "Press a key to hit a yart or a vape and blow out real smoke, even while you move", Category.RENDER, -1);
        this.model = this.addSetting(new ModeSetting("Model", "What you smoke: a rolled yart with a glowing ember, or a box-mod vape that blows big clouds", HitProp.YART.label, HitProp.labels()));
        this.s = new EnumMap<HitProp, Smoke.Emitters>(HitProp.class);
        k = this;
    }

    public static YartHit getInstance() {
        return k;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    public int hitKeyCode() {
        return (Integer)this.hitKey.getValue();
    }

    public boolean isHitting() {
        return this.D != null && !this.j;
    }

    @Override
    public void onEnable() {
        this.S = this.t();
        BlacklistLog.debug("Yart", "Ready; hit key={}, model={}", this.hitKey.getValue(), this.model.getValue());
    }

    @Override
    public void onDisable() {
        this.R("module disabled");
    }

    @Override
    public void onTick() {
        MinecraftClient minecraftClient = YartHit.getMc();
        boolean bl = this.t();
        if (bl && !this.S && minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused()) {
            this.hit();
        }
        this.S = bl;
        this.J();
    }

    private boolean t() {
        MinecraftClient minecraftClient = YartHit.getMc();
        return (Integer)this.hitKey.getValue() >= 0 && minecraftClient.getWindow() != null && InputBinding.down(minecraftClient.getWindow().getHandle(), (Integer)this.hitKey.getValue());
    }

    public void hit() {
        String string;
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient minecraftClient = YartHit.getMc();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (this.isHitting()) {
            BlacklistLog.debug("Yart", "Hit ignored: one is already playing (tick {})", this.o);
            return;
        }
        Emotes emotes = Emotes.getInstance();
        if (emotes != null && emotes.idling() && clientPlayerEntity != null && clientPlayerEntity.isAlive()) {
            emotes.stopIdle("Yart hit");
        }
        if ((string = YartHit.b(clientPlayerEntity)) != null) {
            BlacklistLog.debug("Yart", "Hit refused: {}", string);
            return;
        }
        HitProp hitProp2 = HitProp.byLabel((String)this.model.getValue());
        EmoteAnimation emoteAnimation = EmoteCatalog.load(hitProp2.entry());
        if (emoteAnimation == null) {
            return;
        }
        Smoke.Emitters emitters = this.s.computeIfAbsent(hitProp2, hitProp -> Smoke.Emitters.of(emoteAnimation, hitProp));
        this.u = hitProp2;
        this.D = emoteAnimation;
        this.n = new Smoke.Track(emitters, clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ());
        this.t = 0;
        this.o = 0;
        this.j = false;
        this.M = clientPlayerEntity;
        this.g = minecraftClient.world;
        this.j(clientPlayerEntity);
        boolean bl = minecraftClient.options.getPerspective().isFirstPerson();
        BlacklistLog.info("Yart", "Hit {} ({} view, moving={}, crouching={})", this.u.label, bl ? "first-person" : "third-person", clientPlayerEntity.getVelocity().horizontalLengthSquared() > 1.0E-4, clientPlayerEntity.isInSneakingPose());
    }

    private static String b(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null || !clientPlayerEntity.isAlive()) {
            return "no living player";
        }
        if (clientPlayerEntity.isSpectator()) {
            return "spectator";
        }
        Emotes emotes = Emotes.getInstance();
        if (emotes != null && emotes.isPlaying()) {
            return "an emote is playing";
        }
        return YartHit.t(clientPlayerEntity);
    }

    private static String t(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity.isSleeping()) {
            return "sleeping";
        }
        if (clientPlayerEntity.isInSwimmingPose()) {
            return "swimming";
        }
        if (clientPlayerEntity.isGliding()) {
            return "gliding";
        }
        if (clientPlayerEntity.isUsingItem() && clientPlayerEntity.getActiveHand() == Hand.field_5808) {
            return "using the main-hand item";
        }
        return null;
    }

    private void j(ClientPlayerEntity clientPlayerEntity) {
        Vec3d vec3d = clientPlayerEntity.getVelocity();
        this.n.record(this.o, clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ(), clientPlayerEntity.getHeadYaw(), clientPlayerEntity.getScale(), clientPlayerEntity.isInSneakingPose(), vec3d.x, vec3d.y, vec3d.z);
    }

    public void stop(String string) {
        if (this.D == null || this.j) {
            return;
        }
        this.j = true;
        this.t = 0;
        BlacklistLog.info("Yart", "{} hit ended after {} ticks: {}", this.u.label, this.o, string);
    }

    private void R(String string) {
        if (this.D != null && !this.j) {
            BlacklistLog.info("Yart", "{} hit ended after {} ticks: {}", this.u.label, this.o, string);
        }
        this.D = null;
        this.u = null;
        this.n = null;
        this.j = false;
        this.g = null;
        this.M = null;
    }

    private void J() {
        String string;
        if (this.D == null) {
            return;
        }
        MinecraftClient minecraftClient = YartHit.getMc();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.M || minecraftClient.world != this.g || !clientPlayerEntity.isAlive()) {
            this.R("world or player changed");
            return;
        }
        if (this.j) {
            if (++this.t >= 6) {
                this.R("blend finished");
            }
            return;
        }
        ++this.o;
        this.j(clientPlayerEntity);
        Emotes emotes = Emotes.getInstance();
        String string2 = string = emotes != null && emotes.isPlaying() ? "an emote started" : YartHit.t(clientPlayerEntity);
        if (string != null) {
            this.stop(string);
        } else if (this.D.finished(this.o)) {
            this.stop("hit finished");
        }
    }

    private float p(float f) {
        float f2 = Math.min(1.0f, ((float)this.o + (this.j ? 0.0f : f)) / 3.0f);
        float f3 = this.j ? 1.0f - Math.min(1.0f, ((float)this.t + f) / 6.0f) : 1.0f;
        float f4 = Math.min(f2, f3);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    public static void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        YartHit yartHit = k;
        if (yartHit == null || yartHit.D == null || !yartHit.isRuntimeActive() || playerLikeEntity != YartHit.getMc().player) {
            return;
        }
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float f2 = yartHit.p(f);
        if (f2 <= 0.0f) {
            return;
        }
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        yartHit.D.sample(yartHit.o, yartHit.j ? 0.0f : f, fArray);
        if (playerEntityRenderState.isInSneakingPose) {
            int n = EmoteAnimation.Part.HEAD.ordinal() * 10 + 1;
            fArray[n] = fArray[n] + 4.2f;
            int n2 = EmoteAnimation.Part.RIGHT_ARM.ordinal() * 10 + 1;
            fArray[n2] = fArray[n2] + 4.2f;
        }
        emoteRenderState.blacklist$setEmoteWeight(f2);
        emoteRenderState.blacklist$setEmoteProp(yartHit.u.model, (float)yartHit.o + (yartHit.j ? 0.0f : f));
        playerEntityRenderState.bodyYaw += f2 * playerEntityRenderState.relativeHeadYaw;
    }

    public static SmokeSource smokeSource(float f) {
        YartHit yartHit = k;
        if (yartHit == null || yartHit.D == null || yartHit.n == null || !yartHit.isRuntimeActive()) {
            return null;
        }
        ClientPlayerEntity clientPlayerEntity = YartHit.getMc().player;
        if (clientPlayerEntity == null || clientPlayerEntity != yartHit.M) {
            return null;
        }
        float f2 = (float)(yartHit.o + (yartHit.j ? yartHit.t : 0)) + f;
        float f3 = MathHelper.lerpAngleDegrees((float)f, (float)clientPlayerEntity.lastHeadYaw, (float)clientPlayerEntity.headYaw);
        return new SmokeSource(yartHit.n, f2, yartHit.j ? yartHit.o : Integer.MAX_VALUE, yartHit.j, clientPlayerEntity.getLerpedPos(f), f3, clientPlayerEntity.getScale(), clientPlayerEntity.isInSneakingPose() ? 0.37109375f * clientPlayerEntity.getScale() : 0.0f, yartHit.p(f));
    }

    public static View view(float f) {
        YartHit yartHit = k;
        if (yartHit == null || yartHit.D == null || !yartHit.isRuntimeActive()) {
            return null;
        }
        ClientPlayerEntity clientPlayerEntity = YartHit.getMc().player;
        if (clientPlayerEntity == null || clientPlayerEntity != yartHit.M) {
            return null;
        }
        float f2 = yartHit.j && yartHit.o <= 58 ? Math.min(1.0f, ((float)yartHit.t + f) / 6.0f) : 0.0f;
        return new View(yartHit.u, (float)yartHit.o + (yartHit.j ? 0.0f : f), f2);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Idle";
        }
        if (this.isHitting()) {
            return "Hitting the " + this.u.label.toLowerCase(Locale.ROOT);
        }
        int n = (Integer)this.hitKey.getValue();
        return n < 0 ? "Hit key unbound" : "Press " + InputBinding.name(n);
    }

    public record SmokeSource(Smoke.Track track, float age, int lastEmission, boolean stopping, Vec3d feet, float facing, float scale, float drop, float weight) {
    }

    public record View(HitProp prop, float age, float exit) {
    }
}


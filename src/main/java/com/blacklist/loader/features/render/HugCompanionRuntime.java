package com.blacklist.loader.features.render;

import com.blacklist.control.InputBinding;
import com.blacklist.loader.HugCompanion;
import com.blacklist.module.modules.player.FakeGirlfriend;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.AssetInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.util.Util;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HugCompanionRuntime
implements HugCompanion {
    private static final UUID B = UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000003");
    private static final int L = -2000000003;
    private static final Map<String, SkinTextures> P = new ConcurrentHashMap<String, SkinTextures>();
    private static final long k = 600000000L;
    private static final byte r = 127;
    private static final double d = 12.0;
    private static final double a = 0.9;
    private static final double Y = 0.55;
    static final double jx = 0.32;
    private static final double g = 0.95;
    private static final double R = 0.2;
    private static final int l = 20;
    private static final int u = 100;
    private static final int b = 5;
    private static final int w = 40;
    private static final int H = 16748487;
    public static final float jM = 1.3f;
    public static final float I = 0.16f;
    public static final float J = 1.2f;
    public static final float W = 1.72f;
    public static final float e = 0.2f;
    public static final float F = 1.05f;
    private static final float m = 0.45f;
    private static final float Z = -0.12f;
    private static final float f = 0.08f;
    private static final float X = 0.045f;
    private static final float j = 0.16f;
    private static final String[] S = new String[]{"hiii, i'm here!", "missed you <3", "hey you :)"};
    private static final String[] p = new String[]{"can i have a hug?", "come here you", "hug time!!", "hold still, i want a hug", "i need a hug rn"};
    private static final String[] K = new String[]{"hehe <3", "ok you can go now", "best hug ever", "never let go next time", "<3"};
    private static final String[] D = new String[]{"hey! i wasn't done", "rude...", "come back :(", "ok fine, later then"};
    private static final String[] O = new String[]{"where are we going?", "you're so good at this game", "can we build a house together?", "i'm right behind you", "don't fall in lava ok", "are we there yet", "you look cute today"};
    private final Random Q = Random.create();
    private HugCompanion.Choice U;
    private g c;
    private h y = com.blacklist.loader.features.render.HugCompanionRuntime.h.i;
    private float i;
    private float A;
    private float jz;
    private int G;
    private int N;
    private int n;
    private int hV;
    private int C;
    private boolean t;
    private boolean E;
    private boolean z;
    private boolean q;
    private Vec3d v;
    private Supplier<SkinTextures> M;
    private String s = "";
    private String x = "";
    private String V = "";
    private long T;
    private long o;

    private static MinecraftClient y() {
        return MinecraftClient.getInstance();
    }

    public String status() {
        if (!this.V.isEmpty()) {
            return this.V;
        }
        if (this.z) {
            return "Dancing";
        }
        return switch (this.y.ordinal()) {
            default -> throw new MatchException(null, null);
            case 2, 3 -> "Hugging";
            case 1 -> "Coming for a hug";
            case 0 -> this.G <= 0 ? "Wants a hug" : "Following";
        };
    }

    public boolean isGirlfriend(String string) {
        return this.c != null && this.c.getGameProfile().name().equals(string);
    }

    public boolean owns(Object object) {
        return this.c != null && this.c == object;
    }

    public void spawn(ClientPlayerEntity clientPlayerEntity, HugCompanion.Choice choice) {
        this.U = choice;
        this.i = clientPlayerEntity.getYaw();
        this.y = com.blacklist.loader.features.render.HugCompanionRuntime.h.i;
        this.N = 0;
        this.n = 0;
        this.q = false;
        this.z = false;
        this.t = false;
        this.E = this.O();
        this.G = this.F();
        this.C = this.P();
        this.e(clientPlayerEntity);
        this.s = this.m();
        this.T = System.nanoTime() - 600000000L;
        this.I(S);
        BlacklistLog.debug((String)"FakeGirlfriend", (String)"Spawned {} (skin {}, height {}%, first hug in {} ticks)", (Object[])new Object[]{choice.name(), choice.skin(), Math.round(choice.height()), this.G});
    }

    public void remove() {
        if (this.c != null) {
            this.c.discard();
        }
        this.c = null;
        this.y = com.blacklist.loader.features.render.HugCompanionRuntime.h.i;
        this.z = false;
        ++this.o;
        this.M = null;
        this.x = "";
        this.V = "";
        BlacklistLog.debug((String)"FakeGirlfriend", (String)"Removed", (Object[])new Object[0]);
    }

    public void tick(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, HugCompanion.Choice choice) {
        boolean bl;
        this.U = choice;
        if (clientPlayerEntity == null || clientWorld == null) {
            return;
        }
        if (this.c == null || this.c.isRemoved() || this.c.getEntityWorld() != clientWorld) {
            BlacklistLog.debug((String)"FakeGirlfriend", (String)"Respawning {} in the current level", (Object[])new Object[]{choice.name()});
            this.e(clientPlayerEntity);
        }
        this.n();
        boolean bl2 = this.O();
        if (bl2 && !this.E && HugCompanionRuntime.y().currentScreen == null) {
            this.Y();
        }
        this.E = bl2;
        Emotes emotes = Emotes.getInstance();
        boolean bl3 = bl = choice.copyEmotes() && emotes != null && emotes.isRuntimeActive() && emotes.emoting();
        if (bl != this.z) {
            this.z = bl;
            BlacklistLog.debug((String)"FakeGirlfriend", (String)(bl ? "Dancing along with {}" : "Emote over, back to {}"), (Object[])new Object[]{bl ? emotes.playingLabel() : "following"});
        }
        boolean bl4 = clientPlayerEntity.getVelocity().horizontalLengthSquared() > 0.001;
        this.N = bl4 || !clientPlayerEntity.isOnGround() || clientPlayerEntity.isUsingItem() || clientPlayerEntity.hasVehicle() ? 0 : this.N + 1;
        this.i = MathHelper.lerpAngleDegrees(bl4 ? 0.25f : 0.08f, this.i, clientPlayerEntity.getYaw());
        this.c.F();
        if (this.z) {
            if (this.y != com.blacklist.loader.features.render.HugCompanionRuntime.h.i) {
                this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.i, "emote started");
            }
            this.Z(clientPlayerEntity);
            return;
        }
        this.q = false;
        ++this.n;
        switch (this.y.ordinal()) {
            case 0: {
                this.e(clientPlayerEntity, bl4);
                break;
            }
            case 1: {
                this.o(clientPlayerEntity);
                break;
            }
            case 2: {
                this.a(clientPlayerEntity);
                break;
            }
            case 3: {
                this.J(clientPlayerEntity);
            }
        }
    }

    public void hugEveryChanged(HugCompanion.Choice choice) {
        this.U = choice;
        this.G = Math.min(this.G, this.F());
    }

    private boolean O() {
        MinecraftClient minecraftClient = HugCompanionRuntime.y();
        return this.U.hugKey() >= 0 && minecraftClient.getWindow() != null && minecraftClient.isWindowFocused() && InputBinding.down((long)minecraftClient.getWindow().getHandle(), (int)this.U.hugKey());
    }

    private void Y() {
        if (this.y != com.blacklist.loader.features.render.HugCompanionRuntime.h.i || this.z) {
            return;
        }
        this.G = 0;
        this.t = true;
        BlacklistLog.debug((String)"FakeGirlfriend", (String)"Hug asked for with the key", (Object[])new Object[0]);
    }

    private int F() {
        int n2 = (int)Math.round(this.U.hugEvery() * 20.0);
        return Math.max(20, n2 + this.Q.nextInt(n2 / 2 + 1) - n2 / 4);
    }

    private int P() {
        return 1800 + this.Q.nextInt(1800);
    }

    private void h(h h2, String string) {
        if (this.y == h2) {
            return;
        }
        BlacklistLog.debug((String)"FakeGirlfriend", (String)"{} -> {} after {} ticks: {}", (Object[])new Object[]{this.y, h2, this.n, string});
        this.y = h2;
        this.n = 0;
    }

    private void e(ClientPlayerEntity clientPlayerEntity, boolean bl) {
        Vec3d vec3d = this.g(clientPlayerEntity);
        if (this.c.getEntityPos().squaredDistanceTo(vec3d) > 144.0) {
            this.c.getInterpolator().clear();
            this.c.refreshPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, clientPlayerEntity.getYaw(), 0.0f);
            this.c.resetPosition();
        } else {
            float f2 = bl ? clientPlayerEntity.getYaw() : rz.b(this.c, clientPlayerEntity);
            this.c.updateTrackedPositionAndAngles(vec3d, f2, bl ? 0.0f : rz.I(this.c, clientPlayerEntity));
        }
        this.c.updateTrackedHeadRotation(bl ? clientPlayerEntity.getHeadYaw() : rz.b(this.c, clientPlayerEntity), 3);
        this.V(clientPlayerEntity.isSneaking());
        if (this.G > 0) {
            --this.G;
        }
        if (this.hV > 0) {
            --this.hV;
        }
        if (--this.C <= 0) {
            this.C = this.P();
            this.I(O);
        }
        if (this.G > 0 || this.hV > 0 || this.N < (this.t ? 1 : 20)) {
            return;
        }
        Vec3d vec3d2 = null;
        for (float f3 : new float[]{0.0f, 90.0f, -90.0f, 180.0f}) {
            vec3d2 = HugCompanionRuntime.Q(clientPlayerEntity, clientPlayerEntity.getYaw() + f3);
            if (vec3d2 == null) continue;
            this.A = clientPlayerEntity.getYaw() + f3;
            break;
        }
        if (vec3d2 == null) {
            this.hV = 40;
            BlacklistLog.debug((String)"FakeGirlfriend", (String)"No room to hug here; trying again in {} ticks", (Object[])new Object[]{40});
            return;
        }
        this.v = this.c.getEntityPos();
        this.t = false;
        this.I(p);
        this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.N, "wants a hug");
    }

    private void o(ClientPlayerEntity clientPlayerEntity) {
        if (this.N == 0) {
            this.hV = 40;
            this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.i, "you moved");
            return;
        }
        Vec3d vec3d = HugCompanionRuntime.Q(clientPlayerEntity, this.A);
        if (vec3d == null || this.n > 100) {
            this.hV = 40;
            this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.i, vec3d == null ? "hug spot blocked" : "could not reach you");
            return;
        }
        Vec3d vec3d2 = vec3d.subtract(this.v);
        double d2 = vec3d2.length();
        boolean bl = d2 <= 0.2;
        Vec3d vec3d3 = bl ? vec3d : this.v.add(vec3d2.multiply(0.2 / d2));
        Vec3d vec3d4 = bl ? null : rz.a(clientPlayerEntity, vec3d3);
        this.v = vec3d4 != null ? vec3d4 : vec3d3;
        float f2 = d2 > 1.0E-4 ? (float)(MathHelper.atan2(vec3d2.z, vec3d2.x) * 57.2957763671875) - 90.0f : this.c.getYaw();
        this.c.updateTrackedPositionAndAngles(this.v, bl ? rz.b(this.c, clientPlayerEntity) : f2, 0.0f);
        this.c.updateTrackedHeadRotation(rz.b(this.c, clientPlayerEntity), 3);
        this.V(false);
        if (bl && this.c.getEntityPos().squaredDistanceTo(vec3d) < 0.0025000000000000005) {
            if (this.U.hearts()) {
                this.A(clientPlayerEntity, 3);
            }
            this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.Q, "reached you");
        }
    }

    private void a(ClientPlayerEntity clientPlayerEntity) {
        this.r(clientPlayerEntity);
        if (HugCompanionRuntime.X(clientPlayerEntity.getEntityPos(), this.c.getEntityPos()) > 0.95) {
            this.I(D);
            this.P("you walked away");
            return;
        }
        if (this.U.hearts() && this.n % 6 == 0) {
            this.A(clientPlayerEntity, 1);
        }
        if ((long)this.n >= Math.round(this.U.hugLength() * 20.0)) {
            this.I(K);
            this.P("hug finished");
        }
    }

    private void P(String string) {
        this.G = this.F();
        this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.D, string);
    }

    private void J(ClientPlayerEntity clientPlayerEntity) {
        this.r(clientPlayerEntity);
        if (this.n >= 5) {
            this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.i, "let go");
        }
    }

    private void r(ClientPlayerEntity clientPlayerEntity) {
        float f2 = rz.b(this.c, clientPlayerEntity);
        this.c.updateTrackedPositionAndAngles(this.c.getEntityPos(), f2, rz.I(this.c, clientPlayerEntity));
        this.c.updateTrackedHeadRotation(f2, 2);
        this.c.setBodyYaw(f2);
        this.V(false);
    }

    private void Z(ClientPlayerEntity clientPlayerEntity) {
        if (!this.q) {
            this.jz = clientPlayerEntity.getYaw();
        }
        this.q = true;
        this.c.updateTrackedPositionAndAngles(this.c.getEntityPos(), this.jz, 0.0f);
        this.c.updateTrackedHeadRotation(this.jz, 3);
        this.c.setBodyYaw(this.jz);
        this.V(false);
    }

    private void V(boolean bl) {
        this.c.setSneaking(bl);
        this.c.setPose(bl ? EntityPose.CROUCHING : EntityPose.STANDING);
    }

    private Vec3d g(ClientPlayerEntity clientPlayerEntity) {
        float f2 = this.i * ((float)Math.PI / 180);
        double d2 = MathHelper.cos(f2);
        double d3 = MathHelper.sin(f2);
        double d4 = -MathHelper.sin(f2);
        double d5 = MathHelper.cos(f2);
        for (double d6 : new double[]{0.9, -0.9, 0.0}) {
            double d7 = d6 == 0.0 ? 1.4500000000000002 : 0.55;
            Vec3d vec3d = rz.a(clientPlayerEntity, new Vec3d(clientPlayerEntity.getX() + d2 * d6 - d4 * d7, clientPlayerEntity.getY(), clientPlayerEntity.getZ() + d3 * d6 - d5 * d7));
            if (vec3d == null) continue;
            return vec3d;
        }
        return new Vec3d(clientPlayerEntity.getX() + d2 * 0.9 - d4 * 0.55, clientPlayerEntity.getY(), clientPlayerEntity.getZ() + d3 * 0.9 - d5 * 0.55);
    }

    private static Vec3d Q(ClientPlayerEntity clientPlayerEntity, float f2) {
        float f3 = f2 * ((float)Math.PI / 180);
        Vec3d vec3d = new Vec3d(clientPlayerEntity.getX() - (double)MathHelper.sin(f3) * 0.32, clientPlayerEntity.getY(), clientPlayerEntity.getZ() + (double)MathHelper.cos(f3) * 0.32);
        Vec3d vec3d2 = rz.a(clientPlayerEntity, vec3d);
        return vec3d2 != null && Math.abs(vec3d2.y - clientPlayerEntity.getY()) < 0.05 ? vec3d2 : null;
    }

    private static double X(Vec3d vec3d, Vec3d vec3d2) {
        double d2 = vec3d.x - vec3d2.x;
        double d3 = vec3d.z - vec3d2.z;
        return Math.sqrt(d2 * d2 + d3 * d3);
    }

    private void A(ClientPlayerEntity clientPlayerEntity, int n2) {
        ClientWorld clientWorld = HugCompanionRuntime.y().world;
        double d2 = (clientPlayerEntity.getX() + this.c.getX()) / 2.0;
        double d3 = (clientPlayerEntity.getZ() + this.c.getZ()) / 2.0;
        double d4 = Math.max(clientPlayerEntity.getEyeY(), this.c.getEyeY()) + 0.45;
        for (int i2 = 0; i2 < n2; ++i2) {
            clientWorld.addParticleClient(ParticleTypes.HEART, d2 + (this.Q.nextDouble() - 0.5) * 0.6, d4 + this.Q.nextDouble() * 0.25, d3 + (this.Q.nextDouble() - 0.5) * 0.6, 0.0, 0.02, 0.0);
        }
    }

    private void I(String[] stringArray) {
        ClientPlayerEntity clientPlayerEntity = HugCompanionRuntime.y().player;
        if (!this.U.messages() || clientPlayerEntity == null) {
            return;
        }
        String string = stringArray[this.Q.nextInt(stringArray.length)];
        clientPlayerEntity.sendMessage(Text.literal("<").append(Text.literal(this.U.name()).withColor(16748487)).append(Text.literal("> " + string)), false);
    }

    private void e(ClientPlayerEntity clientPlayerEntity) {
        if (this.c != null) {
            this.c.discard();
        }
        ClientWorld clientWorld = HugCompanionRuntime.y().world;
        g g10 = new g(clientWorld, new GameProfile(B, this.U.name()));
        g10.setId(-2000000003);
        Vec3d vec3d = this.g(clientPlayerEntity);
        g10.refreshPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, clientPlayerEntity.getYaw(), 0.0f);
        g10.setHeadYaw(clientPlayerEntity.getYaw());
        g10.setBodyYaw(clientPlayerEntity.getYaw());
        this.c = g10;
        this.resize(this.U);
        this.q = false;
        if (this.y != com.blacklist.loader.features.render.HugCompanionRuntime.h.i) {
            this.h(com.blacklist.loader.features.render.HugCompanionRuntime.h.i, "respawned");
        }
        clientWorld.addEntity(g10);
    }

    public void rename(ClientPlayerEntity clientPlayerEntity, HugCompanion.Choice choice) {
        this.U = choice;
        if (this.c == null) {
            return;
        }
        g g10 = this.c;
        if (clientPlayerEntity == null) {
            return;
        }
        this.e(clientPlayerEntity);
        this.c.refreshPositionAndAngles(g10.getX(), g10.getY(), g10.getZ(), g10.getYaw(), g10.getPitch());
        this.c.resetPosition();
        this.c.setHeadYaw(g10.getHeadYaw());
        this.c.setBodyYaw(g10.bodyYaw);
        BlacklistLog.debug((String)"FakeGirlfriend", (String)"Renamed to {}", (Object[])new Object[]{choice.name()});
    }

    public void resize(HugCompanion.Choice choice) {
        this.U = choice;
        if (this.c == null) {
            return;
        }
        EntityAttributeInstance entityAttributeInstance = this.c.getAttributeInstance(EntityAttributes.SCALE);
        if (entityAttributeInstance != null) {
            entityAttributeInstance.setBaseValue(choice.height() / 100.0);
        }
    }

    private String m() {
        return this.U.skin().equalsIgnoreCase("From Name") ? this.U.name() : "";
    }

    private void n() {
        String string = this.m();
        long l5 = System.nanoTime();
        if (!string.equals(this.s)) {
            this.s = string;
            this.T = l5;
        }
        if (string.equals(this.x) || l5 - this.T < 600000000L) {
            return;
        }
        long l9 = ++this.o;
        this.x = string;
        this.M = null;
        this.V = "";
        if (string.isEmpty()) {
            return;
        }
        this.V = "Looking up " + string + "...";
        MinecraftClient minecraftClient = HugCompanionRuntime.y();
        CompletableFuture.supplyAsync(() -> minecraftClient.getApiServices().profileResolver().getProfileByName(string), Util.getDownloadWorkerExecutor()).whenComplete((optional, throwable) -> minecraftClient.execute(() -> this.B(l9, string, (Optional<GameProfile>)optional, (Throwable)throwable)));
    }

    private void B(long l5, String string, Optional<GameProfile> optional, Throwable throwable) {
        if (l5 != this.o) {
            return;
        }
        if (throwable != null) {
            this.V = "Skin lookup failed for " + string;
            BlacklistLog.error((String)"FakeGirlfriend", (String)("Skin lookup for " + string + " failed; " + FakeGirlfriend.SKINS[0] + " kept"), (Throwable)throwable);
        } else if (optional.isEmpty()) {
            this.V = "No player named " + string;
            BlacklistLog.warn((String)"FakeGirlfriend", (String)"No profile for {}; {} kept", (Object[])new Object[]{string, FakeGirlfriend.SKINS[0]});
        } else {
            this.M = HugCompanionRuntime.y().getSkinProvider().supplySkinTextures(optional.get(), false);
            this.V = "";
            BlacklistLog.info((String)"FakeGirlfriend", (String)"Copying the skin of {}", (Object[])new Object[]{optional.get().name()});
        }
    }

    public static SkinTextures m(String string2) {
        return P.computeIfAbsent(string2, string -> new SkinTextures(new AssetInfo.TextureAssetInfo(Identifier.ofVanilla("entity/player/slim/" + string.toLowerCase(Locale.ROOT))), null, null, PlayerSkinType.SLIM, true));
    }

    private float N(float f2) {
        float f3 = switch (this.y.ordinal()) {
            case 2 -> Math.min(1.0f, ((float)this.n + f2) / 5.0f);
            case 3 -> 1.0f - Math.min(1.0f, ((float)this.n + f2) / 5.0f);
            default -> 0.0f;
        };
        f3 = MathHelper.clamp(f3, 0.0f, 1.0f);
        return f3 * f3 * (3.0f - 2.0f * f3);
    }

    public void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f2, HugCompanion.Choice choice) {
        float f3;
        boolean bl;
        if (this.c == null) {
            return;
        }
        boolean bl2 = playerLikeEntity == this.c;
        ClientPlayerEntity clientPlayerEntity = HugCompanionRuntime.y().player;
        boolean bl3 = bl = !bl2 && playerLikeEntity == clientPlayerEntity && choice.hugBack();
        if (!bl2 && !bl) {
            return;
        }
        float f4 = this.N(f2);
        if (f4 <= 0.0f) {
            return;
        }
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        Arrays.fill(fArray, Float.NaN);
        if (bl2) {
            HugCompanionRuntime.V(fArray, 1.3f, 0.16f, 1.2f);
            HugCompanionRuntime.q(fArray, EmoteAnimation.Part.HEAD, 3, -0.12f);
            HugCompanionRuntime.q(fArray, EmoteAnimation.Part.HEAD, 4, 0.45f);
            HugCompanionRuntime.q(fArray, EmoteAnimation.Part.HEAD, 5, 0.08f);
        } else {
            HugCompanionRuntime.V(fArray, 1.72f, 0.2f, 1.05f);
            f3 = rz.b(clientPlayerEntity, this.c);
            float f5 = MathHelper.wrapDegrees(f3 - playerEntityRenderState.bodyYaw) * f4;
            playerEntityRenderState.bodyYaw += f5;
            playerEntityRenderState.relativeHeadYaw = MathHelper.clamp(MathHelper.wrapDegrees(playerEntityRenderState.relativeHeadYaw - f5), -75.0f, 75.0f);
        }
        f3 = MathHelper.sin(((float)this.n + f2) * 0.16f) * 0.045f;
        HugCompanionRuntime.q(fArray, EmoteAnimation.Part.BODY, 5, bl2 ? f3 : -f3);
        emoteRenderState.blacklist$setEmoteWeight(f4);
        emoteRenderState.blacklist$setEmoteProp(null, 0.0f);
    }

    private static void q(float[] fArray, EmoteAnimation.Part part, int n2, float f2) {
        fArray[part.ordinal() * 10 + n2] = f2;
    }

    private static void V(float[] fArray, float f2, float f3, float f4) {
        for (boolean bl : new boolean[]{true, false}) {
            float[] fArray2 = HugCompanionRuntime.W(bl, f2, f3);
            EmoteAnimation.Part part = bl ? EmoteAnimation.Part.RIGHT_ARM : EmoteAnimation.Part.LEFT_ARM;
            HugCompanionRuntime.q(fArray, part, 3, fArray2[0]);
            HugCompanionRuntime.q(fArray, part, 4, fArray2[1]);
            HugCompanionRuntime.q(fArray, part, 5, fArray2[2]);
            HugCompanionRuntime.q(fArray, part, 6, f4);
        }
    }

    public static float[] W(boolean bl, float f2, float f3) {
        float f4 = bl ? 1.0f : -1.0f;
        Quaternionf quaternionf = new Quaternionf().rotateY(f4 * f3).rotateX(-f2).rotateY(f4 * 1.5707964f);
        Vector3f vector3f = quaternionf.getEulerAnglesZYX(new Vector3f());
        return new float[]{vector3f.x, vector3f.y, vector3f.z};
    }

    static enum h {

        i,
        N,
        Q,
        D;

    }

    private final class g
    extends OtherClientPlayerEntity {
        g(ClientWorld clientWorld, GameProfile gameProfile) {
            super(clientWorld, gameProfile);
        }

        @Override
        public SkinTextures getSkin() {
            if (HugCompanionRuntime.this.U.skin().equalsIgnoreCase("From Name")) {
                return HugCompanionRuntime.this.M != null ? HugCompanionRuntime.this.M.get() : HugCompanionRuntime.m(FakeGirlfriend.SKINS[0]);
            }
            return HugCompanionRuntime.m(HugCompanionRuntime.this.U.skin());
        }

        @Override
        public boolean canHit() {
            return false;
        }

        @Override
        public boolean isAttackable() {
            return false;
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        public void pushAwayFrom(Entity entity2) {
        }

        @Override
        protected void tickCramming() {
        }

        void F() {
            if ((Byte)this.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID) != 127) {
                this.getDataTracker().set(PLAYER_MODE_CUSTOMIZATION_ID, (byte)127);
            }
        }
    }
}


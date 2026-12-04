/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.FriendPair
 *  com.blacklist.loader.FriendPair$Choice
 *  com.blacklist.module.modules.render.Emotes
 *  com.blacklist.render.BlacklistLog
 *  com.mojang.authlib.GameProfile
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.FriendPair;
import com.blacklist.loader.features.render.rz;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.BlacklistLog;
import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;

public final class wr
implements FriendPair {
    private static final UUID[] Y = new UUID[]{UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000001"), UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000002")};
    private static final int[] C = new int[]{-2000000001, -2000000002};
    private static final long y = 600000000L;
    private static final byte M = 127;
    private static final double j = 12.0;
    private static final double u = 0.35;
    private final r[] D = new r[]{new r(0), new r(1)};
    private FriendPair.Choice Z;
    private float t;
    private boolean T;

    private static MinecraftClient M() {
        return MinecraftClient.getInstance();
    }

    public String status(FriendPair.Choice choice) {
        if (this.T) {
            return "Dancing";
        }
        for (r r10 : this.D) {
            if (r10.c.isEmpty()) continue;
            return r10.c;
        }
        return choice.behavior();
    }

    public boolean isFriend(String string) {
        for (r r10 : this.D) {
            if (r10.O == null || !r10.O.getGameProfile().name().equals(string)) continue;
            return true;
        }
        return false;
    }

    public boolean owns(Object object) {
        for (r r10 : this.D) {
            if (r10.O == null || r10.O != object) continue;
            return true;
        }
        return false;
    }

    public void spawn(ClientPlayerEntity clientPlayerEntity, FriendPair.Choice choice) {
        this.Z = choice;
        this.t = clientPlayerEntity.getYaw();
        this.T = false;
        for (r r10 : this.D) {
            r10.k(clientPlayerEntity);
            r10.R = r10.t();
            r10.t = System.nanoTime() - 600000000L;
        }
        BlacklistLog.debug((String)"FakeFriends", (String)"Spawned {} and {} ({}, spacing {})", (Object[])new Object[]{choice.name(0), choice.name(1), choice.behavior(), choice.spacing()});
    }

    public void remove() {
        for (r r10 : this.D) {
            r10.a();
        }
        this.T = false;
        BlacklistLog.debug((String)"FakeFriends", (String)"Removed", (Object[])new Object[0]);
    }

    public void rename(int n2, ClientPlayerEntity clientPlayerEntity, FriendPair.Choice choice) {
        this.Z = choice;
        this.D[n2].C(clientPlayerEntity);
    }

    public void tick(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, FriendPair.Choice choice) {
        boolean bl;
        this.Z = choice;
        if (clientPlayerEntity == null || clientWorld == null) {
            return;
        }
        Emotes emotes = Emotes.getInstance();
        boolean bl2 = bl = choice.copyEmotes() && emotes != null && emotes.isRuntimeActive() && emotes.emoting();
        if (bl != this.T) {
            this.T = bl;
            BlacklistLog.debug((String)"FakeFriends", (String)(bl ? "Dancing along with {}" : "Emote over, back to {}"), (Object[])new Object[]{bl ? emotes.playingLabel() : choice.behavior()});
        }
        boolean bl3 = clientPlayerEntity.getVelocity().horizontalLengthSquared() > 0.001;
        this.t = MathHelper.lerpAngleDegrees(bl3 ? 0.25f : 0.08f, this.t, clientPlayerEntity.getYaw());
        for (r r10 : this.D) {
            if (r10.O == null || r10.O.isRemoved() || r10.O.getEntityWorld() != clientWorld) {
                BlacklistLog.debug((String)"FakeFriends", (String)"Respawning {} in the current level", (Object[])new Object[]{choice.name(r10.v)});
                r10.k(clientPlayerEntity);
            }
            r10.w(clientPlayerEntity);
            r10.L();
        }
    }

    private boolean O() {
        return this.Z.behavior().equalsIgnoreCase("Follow");
    }

    private Vec3d W(ClientPlayerEntity clientPlayerEntity, int n2) {
        double d2 = (double)(n2 == 0 ? 1 : -1) * this.Z.spacing();
        float f2 = this.t * ((float)Math.PI / 180);
        double d3 = MathHelper.cos(f2);
        double d4 = MathHelper.sin(f2);
        double d5 = -MathHelper.sin(f2);
        double d6 = MathHelper.cos(f2);
        Vec3d vec3d = new Vec3d(clientPlayerEntity.getX() + d3 * d2 - d5 * 0.35, clientPlayerEntity.getY(), clientPlayerEntity.getZ() + d4 * d2 - d6 * 0.35);
        Vec3d vec3d2 = rz.a(clientPlayerEntity, vec3d);
        if (vec3d2 != null) {
            return vec3d2;
        }
        double d7 = 0.35 + this.Z.spacing() * (double)(n2 + 1);
        Vec3d vec3d3 = rz.a(clientPlayerEntity, new Vec3d(clientPlayerEntity.getX() - d5 * d7, clientPlayerEntity.getY(), clientPlayerEntity.getZ() - d6 * d7));
        return vec3d3 != null ? vec3d3 : vec3d;
    }

    private final class r {
        final int v;
        n O;
        float Y;
        boolean A;
        Supplier<SkinTextures> a;
        String R = "";
        String N = "";
        String c = "";
        long t;
        long x;

        r(int n2) {
            this.v = n2;
        }

        String c() {
            return wr.this.Z.name(this.v);
        }

        void k(ClientPlayerEntity clientPlayerEntity) {
            if (this.O != null) {
                this.O.discard();
            }
            ClientWorld clientWorld = wr.M().world;
            n n2 = new n(clientWorld, new GameProfile(wr.Y[this.v], this.c()));
            n2.setId(C[this.v]);
            Vec3d vec3d = wr.this.W(clientPlayerEntity, this.v);
            float f2 = wr.this.O() ? clientPlayerEntity.getYaw() : clientPlayerEntity.getYaw() + 180.0f;
            n2.refreshPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, f2, 0.0f);
            n2.setHeadYaw(f2);
            n2.setBodyYaw(f2);
            this.O = n2;
            this.A = false;
            clientWorld.addEntity(n2);
        }

        void C(ClientPlayerEntity clientPlayerEntity) {
            if (this.O == null) {
                return;
            }
            n n2 = this.O;
            if (clientPlayerEntity == null) {
                return;
            }
            this.k(clientPlayerEntity);
            this.O.refreshPositionAndAngles(n2.getX(), n2.getY(), n2.getZ(), n2.getYaw(), n2.getPitch());
            this.O.resetPosition();
            this.O.setHeadYaw(n2.getHeadYaw());
            this.O.setBodyYaw(n2.bodyYaw);
            BlacklistLog.debug((String)"FakeFriends", (String)"Friend {} renamed to {}", (Object[])new Object[]{this.v + 1, this.c()});
        }

        void a() {
            if (this.O != null) {
                this.O.discard();
            }
            this.O = null;
            ++this.x;
            this.a = null;
            this.N = "";
            this.c = "";
        }

        void w(ClientPlayerEntity clientPlayerEntity) {
            n n2 = this.O;
            n2.K(wr.this.Z.skin().equalsIgnoreCase("Yours") ? clientPlayerEntity : null);
            if (wr.this.T) {
                if (!this.A) {
                    this.Y = wr.this.O() ? clientPlayerEntity.getYaw() : n2.getYaw();
                }
                this.A = true;
                n2.updateTrackedPositionAndAngles(n2.getEntityPos(), this.Y, 0.0f);
                n2.updateTrackedHeadRotation(this.Y, 3);
                n2.setBodyYaw(this.Y);
                this.D(false);
                return;
            }
            this.A = false;
            if (wr.this.O()) {
                Vec3d vec3d = wr.this.W(clientPlayerEntity, this.v);
                if (n2.getEntityPos().squaredDistanceTo(vec3d) > 144.0) {
                    n2.getInterpolator().clear();
                    n2.refreshPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
                    n2.resetPosition();
                } else {
                    n2.updateTrackedPositionAndAngles(vec3d, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
                }
                n2.updateTrackedHeadRotation(clientPlayerEntity.getHeadYaw(), 3);
                this.D(wr.this.Z.copySneak() && clientPlayerEntity.isSneaking());
            } else {
                float f2 = rz.b(n2, clientPlayerEntity);
                n2.updateTrackedPositionAndAngles(n2.getEntityPos(), f2, rz.I(n2, clientPlayerEntity));
                n2.updateTrackedHeadRotation(f2, 3);
                this.D(false);
            }
        }

        void D(boolean bl) {
            this.O.setSneaking(bl);
            this.O.setPose(bl ? EntityPose.CROUCHING : EntityPose.STANDING);
        }

        String t() {
            return wr.this.Z.skin().equalsIgnoreCase("From Names") ? this.c() : "";
        }

        void L() {
            String string = this.t();
            long l5 = System.nanoTime();
            if (!string.equals(this.R)) {
                this.R = string;
                this.t = l5;
            }
            if (string.equals(this.N) || l5 - this.t < 600000000L) {
                return;
            }
            long l9 = ++this.x;
            this.N = string;
            this.a = null;
            this.c = "";
            if (string.isEmpty()) {
                return;
            }
            this.c = "Looking up " + string + "...";
            MinecraftClient minecraftClient = wr.M();
            CompletableFuture.supplyAsync(() -> minecraftClient.getApiServices().profileResolver().getProfileByName(string), Util.getDownloadWorkerExecutor()).whenComplete((optional, throwable) -> minecraftClient.execute(() -> this.G(l9, string, (Optional<GameProfile>)optional, (Throwable)throwable)));
        }

        void G(long l5, String string, Optional<GameProfile> optional, Throwable throwable) {
            if (l5 != this.x) {
                return;
            }
            if (throwable != null) {
                this.c = "Skin lookup failed for " + string;
                BlacklistLog.error((String)"FakeFriends", (String)("Skin lookup for " + string + " failed; default skin kept"), (Throwable)throwable);
            } else if (optional.isEmpty()) {
                this.c = "No player named " + string;
                BlacklistLog.warn((String)"FakeFriends", (String)"No profile for {}; default skin kept", (Object[])new Object[]{string});
            } else {
                this.a = wr.M().getSkinProvider().supplySkinTextures(optional.get(), false);
                this.c = "";
                BlacklistLog.info((String)"FakeFriends", (String)"Friend {} copies the skin of {}", (Object[])new Object[]{this.v + 1, optional.get().name()});
            }
        }

        private final class n
        extends OtherClientPlayerEntity {
            n(ClientWorld clientWorld, GameProfile gameProfile) {
                super(clientWorld, gameProfile);
            }

            @Override
            public SkinTextures getSkin() {
                ClientPlayerEntity clientPlayerEntity = wr.M().player;
                if (wr.this.Z.skin().equalsIgnoreCase("Yours") && clientPlayerEntity != null) {
                    return clientPlayerEntity.getSkin();
                }
                if (wr.this.Z.skin().equalsIgnoreCase("From Names") && r.this.a != null) {
                    return r.this.a.get();
                }
                return super.getSkin();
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
            public void pushAwayFrom(Entity entity) {
            }

            @Override
            protected void tickCramming() {
            }

            void K(ClientPlayerEntity clientPlayerEntity) {
                byte by;
                byte by2 = by = clientPlayerEntity == null ? (byte)127 : (byte)((Byte)clientPlayerEntity.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID));
                if ((Byte)this.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID) != by) {
                    this.getDataTracker().set(PLAYER_MODE_CUSTOMIZATION_ID, by);
                }
            }
        }
    }
}


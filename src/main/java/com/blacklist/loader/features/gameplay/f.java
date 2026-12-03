/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.StrafeOrbit
 *  com.blacklist.loader.StrafeOrbit$Host
 *  com.blacklist.module.modules.combat.aura.Aura
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.StrafeOrbit;
import com.blacklist.loader.features.gameplay.v;
import com.blacklist.module.modules.combat.aura.Aura;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class f
implements StrafeOrbit {
    private static final int S = 3;
    private static final int U = 10;
    private static final float N = 25.0f;
    private static final double x = 1.0471975511965976;
    private static final double G = 0.7;
    private static final double R = 1.0;
    private static final float[] J = new float[]{0.0f, 0.0f};
    private ClientPlayerEntity d;
    private ClientPlayerEntity K;
    private ClientWorld r;
    private LivingEntity F;
    private long D;
    private boolean m;
    private int b = 1;
    private int v;
    private int P;
    private int B;
    private float[] o;
    private float E;
    private String k = "";
    private PlayerInput X;
    private PlayerInput t;
    private Vec2f h;
    private Vec2f z;

    public void reset() {
        this.clear();
        this.v = 0;
    }

    public void clear() {
        this.P();
        this.d = null;
        this.r = null;
        this.F = null;
        this.m = false;
        this.k = "";
        this.o = null;
        this.B = 0;
        this.P = 0;
    }

    public void tick(StrafeOrbit.Host host) {
        this.P();
        this.m = false;
        if (this.v > 0) {
            --this.v;
            this.clear();
            host.status("Recovering after position correction");
            return;
        }
        LivingEntity livingEntity = host.availableTarget();
        if (livingEntity == null) {
            this.clear();
            return;
        }
        if (livingEntity != this.F || !host.direction().equals(this.k)) {
            this.b = host.clockwise() ? 1 : -1;
            this.k = host.direction();
            this.o = null;
            this.B = 0;
            host.diagnostic("Orbit target acquired: entity=" + livingEntity.getId());
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.d = minecraftClient.player;
        this.r = minecraftClient.world;
        this.D = minecraftClient.world.getTime();
        this.F = livingEntity;
    }

    public boolean current(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity) {
        return host.active() && this.prepared(host, clientPlayerEntity);
    }

    public boolean prepared(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return this.v == 0 && clientPlayerEntity != null && clientPlayerEntity == this.d && clientPlayerEntity == minecraftClient.player && this.r == minecraftClient.world && this.D == minecraftClient.world.getTime() && this.F != null && host.availableTarget() == this.F;
    }

    public boolean corrected() {
        boolean bl = this.v == 0;
        this.clear();
        this.v = 20;
        return bl;
    }

    public double ring(Vec3d vec3d, Box box, double d2, double d3) {
        return f.R(vec3d, box, d2, d3);
    }

    public PlayerInput assistInput(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        if (!this.current(host, clientPlayerEntity)) {
            return playerInput;
        }
        if (playerInput.sneak()) {
            this.clear();
            host.status("Paused for sneak input");
            return playerInput;
        }
        if (!host.fast()) {
            return this.Z(host, clientPlayerEntity, playerInput);
        }
        Vec3d vec3d = this.P(host);
        Vec2f vec2f = f.K(vec3d, clientPlayerEntity.getYaw());
        return this.Y(clientPlayerEntity, playerInput, vec2f, new PlayerInput(vec2f.y > 0.1f, vec2f.y < -0.1f, vec2f.x > 0.1f, vec2f.x < -0.1f, playerInput.comp_3163() || this.R(host, clientPlayerEntity, vec3d.lengthSquared() > 0.0), playerInput.sneak(), playerInput.comp_3165()));
    }

    private PlayerInput Z(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        float[] fArray = this.v(host);
        boolean bl = fArray[0] > 0.0f;
        boolean bl2 = fArray[0] != 0.0f || fArray[1] != 0.0f;
        return this.Y(clientPlayerEntity, playerInput, new Vec2f(fArray[1], fArray[0]).normalize(), new PlayerInput(bl, fArray[0] < 0.0f, fArray[1] > 0.0f, fArray[1] < 0.0f, playerInput.comp_3163() || this.R(host, clientPlayerEntity, bl2), playerInput.sneak(), bl && !clientPlayerEntity.horizontalCollision));
    }

    private boolean R(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity, boolean bl) {
        return bl && host.autoJump() && clientPlayerEntity.isOnGround() && clientPlayerEntity.getVelocity().y <= 0.0 && !clientPlayerEntity.getAbilities().allowFlying && MinecraftClient.getInstance().world.isSpaceEmpty(clientPlayerEntity, clientPlayerEntity.getBoundingBox().stretch(0.0, 1.3, 0.0));
    }

    private PlayerInput Y(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput, Vec2f vec2f, PlayerInput playerInput2) {
        this.K = clientPlayerEntity;
        this.X = playerInput;
        this.h = clientPlayerEntity.input.movementVector;
        this.z = vec2f;
        this.t = playerInput2;
        clientPlayerEntity.input.movementVector = vec2f;
        return playerInput2;
    }

    public boolean usingOrbitInput() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return this.K != null && this.K == minecraftClient.player && this.r == minecraftClient.world && this.D == minecraftClient.world.getTime() && this.K.input.movementVector == this.z;
    }

    private void P() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.K != null && this.K == minecraftClient.player && this.r == minecraftClient.world && this.D == minecraftClient.world.getTime()) {
            if (this.K.input.playerInput == this.t) {
                this.K.input.playerInput = this.X;
            }
            if (this.K.input.movementVector == this.z) {
                this.K.input.movementVector = this.h;
            }
        }
        this.K = null;
        this.t = null;
        this.X = null;
        this.z = null;
        this.h = null;
    }

    public Vec3d movement(StrafeOrbit.Host host, ClientPlayerEntity clientPlayerEntity, Vec3d vec3d) {
        if (this.m) {
            return vec3d;
        }
        if (!this.current(host, clientPlayerEntity)) {
            this.P();
            return vec3d;
        }
        this.m = true;
        if (!host.fast()) {
            return vec3d;
        }
        Vec3d vec3d2 = this.P(host);
        Vec3d vec3d3 = new Vec3d(vec3d2.x, vec3d.y, vec3d2.z);
        clientPlayerEntity.setVelocity(vec3d3);
        return vec3d3;
    }

    private float[] v(StrafeOrbit.Host host) {
        double d2;
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        float f2 = clientPlayerEntity.getYaw();
        if (this.B > 0) {
            --this.B;
        }
        if ((d2 = f.R(clientPlayerEntity.getEyePos(), this.F.getBoundingBox(), host.distance(), host.reach())) <= 0.0) {
            this.o = null;
            return J;
        }
        if (this.o != null && this.P-- > 0 && Math.abs(MathHelper.wrapDegrees(f2 - this.E)) <= 25.0f && this.p(host, this.o, f2)) {
            return this.o;
        }
        Vec3d vec3d = this.F.getBoundingBox().getCenter();
        float[] fArray = f.K(clientPlayerEntity.getEntityPos(), vec3d, d2, this.b, f2);
        if (!this.p(host, fArray, f2)) {
            float[] fArray2;
            float[] fArray3 = fArray2 = this.B == 0 ? f.K(clientPlayerEntity.getEntityPos(), vec3d, d2, -this.b, f2) : null;
            if (fArray2 == null || !this.p(host, fArray2, f2)) {
                this.o = null;
                host.status("Orbit blocked by terrain or edge");
                return J;
            }
            this.b = -this.b;
            this.B = 10;
            fArray = fArray2;
            host.diagnostic("Reversed orbit at blocked path or edge");
        }
        if (!Arrays.equals(fArray, this.o)) {
            host.diagnostic(String.format(Locale.ROOT, "Keys forward=%.0f strafe=%.0f distance=%.2f ring=%.2f", Float.valueOf(fArray[0]), Float.valueOf(fArray[1]), clientPlayerEntity.getEntityPos().subtract(vec3d).horizontalLength(), d2));
        }
        this.o = fArray;
        this.P = 2;
        this.E = f2;
        host.status("Orbiting");
        return fArray;
    }

    private boolean p(StrafeOrbit.Host host, float[] fArray, float f2) {
        Vec3d vec3d = com.blacklist.loader.features.gameplay.v.x(fArray[1], fArray[0], f2);
        return this.o(host, vec3d.multiply(MinecraftClient.getInstance().player.isOnGround() ? 0.7 : 1.0));
    }

    private Vec3d P(StrafeOrbit.Host host) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        double d2 = f.R(clientPlayerEntity.getEyePos(), this.F.getBoundingBox(), host.radius(), host.reach());
        if (d2 <= 0.0) {
            return Vec3d.ZERO;
        }
        Vec3d vec3d = this.F.getBoundingBox().getCenter();
        Vec3d vec3d2 = f.s(clientPlayerEntity.getEntityPos(), vec3d, d2, host.speed(), this.b, clientPlayerEntity.getYaw());
        if (this.o(host, vec3d2)) {
            host.status("Orbiting");
            return vec3d2;
        }
        Vec3d vec3d3 = f.s(clientPlayerEntity.getEntityPos(), vec3d, d2, host.speed(), -this.b, clientPlayerEntity.getYaw());
        if (this.o(host, vec3d3)) {
            this.b = -this.b;
            host.diagnostic("Reversed orbit at blocked path or edge");
            host.status("Orbiting");
            return vec3d3;
        }
        host.status("Orbit blocked by terrain or edge");
        return Vec3d.ZERO;
    }

    private boolean o(StrafeOrbit.Host host, Vec3d vec3d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        Box box = clientPlayerEntity.getBoundingBox().contract(0.001);
        if (!minecraftClient.world.isSpaceEmpty(clientPlayerEntity, box.stretch(vec3d.x, Math.max(0.0, clientPlayerEntity.getVelocity().y), vec3d.z))) {
            return false;
        }
        int n2 = Math.max(1, (int)Math.ceil(vec3d.horizontalLength() / 0.25));
        double d2 = clientPlayerEntity.isOnGround() ? 0.6 : 2.0;
        for (int i2 = 1; i2 <= n2; ++i2) {
            double d3 = clientPlayerEntity.getX() + vec3d.x * (double)i2 / (double)n2;
            double d4 = clientPlayerEntity.getZ() + vec3d.z * (double)i2 / (double)n2;
            if (!minecraftClient.world.isChunkLoaded(BlockPos.ofFloored(d3, clientPlayerEntity.getY(), d4))) {
                return false;
            }
            if (!host.avoidEdges() || !minecraftClient.world.isBlockSpaceEmpty(clientPlayerEntity, new Box(d3 - 0.1, box.minY - d2, d4 - 0.1, d3 + 0.1, box.minY, d4 + 0.1))) continue;
            return false;
        }
        return true;
    }

    public static float[] K(Vec3d vec3d, Vec3d vec3d2, double d2, int n2, float f2) {
        if (!(Double.isFinite(d2) && !(d2 <= 0.0) && Float.isFinite(f2) && Double.isFinite(vec3d.x) && Double.isFinite(vec3d.z) && Double.isFinite(vec3d2.x) && Double.isFinite(vec3d2.z))) {
            return J;
        }
        return Aura.correctedKeys((double)f.w(vec3d, vec3d2, d2, n2, f2), (float)f2);
    }

    public static double w(Vec3d vec3d, Vec3d vec3d2, double d2, int n2, float f2) {
        double d3 = vec3d.x - vec3d2.x;
        double d4 = vec3d.z - vec3d2.z;
        double d5 = Math.hypot(d3, d4);
        if (d5 < 1.0E-4) {
            return f2;
        }
        double d6 = d3 / d5;
        double d7 = d4 / d5;
        double d8 = n2 >= 0 ? 1.0 : -1.0;
        double d9 = Math.clamp((d5 - d2) * 1.0471975511965976, -1.5707963267948966, 1.5707963267948966);
        double d10 = -d7 * d8 * Math.cos(d9) - d6 * Math.sin(d9);
        double d11 = d6 * d8 * Math.cos(d9) - d7 * Math.sin(d9);
        return MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d11, d10)) - 90.0);
    }

    public static Vec3d s(Vec3d vec3d, Vec3d vec3d2, double d2, double d3, int n2, float f2) {
        if (!(Double.isFinite(d2) && Double.isFinite(d3) && !(d2 <= 0.0) && !(d3 <= 0.0) && Double.isFinite(vec3d.x) && Double.isFinite(vec3d.z) && Double.isFinite(vec3d2.x) && Double.isFinite(vec3d2.z) && Float.isFinite(f2))) {
            return Vec3d.ZERO;
        }
        double d4 = vec3d.x - vec3d2.x;
        double d5 = vec3d.z - vec3d2.z;
        double d6 = d4 * d4 + d5 * d5 < 1.0E-8 ? Math.toRadians(f2) : Math.atan2(d5, d4);
        Vec3d vec3d3 = new Vec3d(vec3d2.x + Math.cos(d6 += (double)((n2 >= 0 ? 1 : -1) * 2) * Math.asin(Math.min(1.0, d3 / (2.0 * d2)))) * d2 - vec3d.x, 0.0, vec3d2.z + Math.sin(d6) * d2 - vec3d.z);
        double d7 = vec3d3.length();
        return d7 > d3 ? vec3d3.multiply(d3 / d7) : vec3d3;
    }

    public static double R(Vec3d vec3d, Box box, double d2, double d3) {
        double d4 = Math.max(box.minY - vec3d.y, Math.max(0.0, vec3d.y - box.maxY));
        double d5 = Math.max(0.0, d3 - 0.25);
        double d6 = d5 * d5 - d4 * d4;
        if (!Double.isFinite(d6) || d6 <= 0.0) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(d2, Math.sqrt(d6) + Math.min(box.getLengthX(), box.getLengthZ()) / 2.0));
    }

    public static Vec2f K(Vec3d vec3d, float f2) {
        if (vec3d.horizontalLengthSquared() < 1.0E-8) {
            return Vec2f.ZERO;
        }
        Vec3d vec3d2 = vec3d.normalize();
        double d2 = Math.toRadians(f2);
        double d3 = Math.cos(d2);
        double d4 = Math.sin(d2);
        return new Vec2f((float)(d3 * vec3d2.x + d4 * vec3d2.z), (float)(-d4 * vec3d2.x + d3 * vec3d2.z));
    }
}


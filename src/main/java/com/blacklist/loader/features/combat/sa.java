/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ControlServices
 *  com.blacklist.loader.MouseAssist
 *  com.blacklist.loader.MouseAssist$Nudge
 *  com.blacklist.module.modules.player.MiddleClickFriend
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.loader.MouseAssist;
import com.blacklist.loader.features.combat.l;
import com.blacklist.loader.features.combat.q;
import com.blacklist.module.modules.player.MiddleClickFriend;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class sa
implements MouseAssist {
    static final String U = "No eligible target";
    private final q.u r = new q.u();
    private PlayerEntity f;
    private PlayerEntity j;
    private long l;
    private double e = 1.0;
    private String x = "Waiting for input";

    public MouseAssist.Nudge frame(ClientPlayerEntity clientPlayerEntity, double d2, double d3, double d4, long l5, double d5, double d6, double d7, boolean bl) {
        boolean bl2;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl3 = bl2 = d2 != 0.0 || d3 != 0.0 || this.r.x(l5);
        if (!bl2) {
            this.r.clear();
            this.x = "Waiting for mouse movement";
            return MouseAssist.Nudge.STILL;
        }
        float[] fArray = q.q(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), d2, d3);
        Vec3d vec3d = Vec3d.fromPolar(fArray[1], fArray[0]);
        this.L(this.b(clientPlayerEntity, l5, fArray[0], fArray[1], vec3d, d5, d6));
        float[] fArray2 = this.f == null ? null : q.D(clientPlayerEntity.getEyePos(), vec3d, q.t(this.f.getBoundingBox()), d5);
        double d8 = fArray2 == null ? 0.0 : com.blacklist.loader.features.combat.l.s((double)(fArray2[0] - fArray[0]));
        double d9 = fArray2 == null ? 0.0 : (double)(fArray2[1] - fArray[1]);
        double d10 = q.t(minecraftClient.options.getMouseSensitivity().getValue(), minecraftClient.options.getPerspective().isFirstPerson(), clientPlayerEntity.isUsingSpyglass());
        MouseAssist.Nudge nudge = this.r.N(d2, d3, d8, d9, fArray2 != null, bl, d4, d7, this.e, d10, l5);
        this.x = this.f == null ? U : (fArray2 == null ? "On target" : (this.r.v(d8, d9, bl) ? "Following your mouse direction" : "Assisting " + this.f.getName().getString()));
        return nudge;
    }

    public String status() {
        return this.x;
    }

    public void hit(PlayerEntity playerEntity, long l5) {
        this.j = playerEntity;
        this.l = l5;
    }

    public void bind(boolean bl, Object object) {
        if (bl || this.j != null && this.j.getEntityWorld() != object) {
            this.j = null;
        }
    }

    public void expireHit(Object object, long l5) {
        if (this.j != null && (!this.j.isAlive() || this.j.isRemoved() || this.j.getEntityWorld() != object || l5 - this.l > 30000L)) {
            this.j = null;
        }
    }

    public void reset() {
        this.r.clear();
        this.f = null;
    }

    private PlayerEntity b(ClientPlayerEntity clientPlayerEntity, long l5, float f2, float f3, Vec3d vec3d, double d2, double d3) {
        PlayerEntity playerEntity;
        q.a<PlayerEntity> a2;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList arrayList = new ArrayList(2);
        long l9 = l5 - this.l;
        if (l9 >= 0L && l9 <= 1500L && (a2 = this.m(this.j, f2, f3, vec3d, d2, d3)) != null) {
            arrayList.add(a2);
        }
        if ((a2 = this.m(this.f, f2, f3, vec3d, d2, d3)) != null) {
            arrayList.add(a2);
        }
        if ((playerEntity = q.M(arrayList, this.j, l9, this.f, d2, d3)) != null) {
            return playerEntity;
        }
        ArrayList arrayList2 = new ArrayList();
        for (PlayerEntity playerEntity2 : minecraftClient.world.getNonSpectatingEntities(PlayerEntity.class, clientPlayerEntity.getBoundingBox().expand(d2 + 0.5))) {
            q.a<PlayerEntity> a3 = this.m(playerEntity2, f2, f3, vec3d, d2, d3);
            if (a3 == null) continue;
            arrayList2.add(a3);
        }
        return q.M(arrayList2, this.j, l5 - this.l, this.f, d2, d3);
    }

    private void L(PlayerEntity playerEntity) {
        if (this.f == playerEntity) {
            return;
        }
        this.f = playerEntity;
        this.e = ThreadLocalRandom.current().nextDouble(0.85, 1.15);
        this.r.k();
    }

    private q.a<PlayerEntity> m(PlayerEntity playerEntity, float f2, float f3, Vec3d vec3d, double d2, double d3) {
        double[] dArray = new double[2];
        if (playerEntity == null || playerEntity == MinecraftClient.getInstance().player || sa.O(playerEntity, f2, f3, vec3d, dArray, true, d2, d3) != null) {
            return null;
        }
        return new q.a<PlayerEntity>(playerEntity, dArray[0], dArray[1]);
    }

    private static String O(PlayerEntity playerEntity, float f2, float f3, Vec3d vec3d, double[] dArray, boolean bl, double d2, double d3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!playerEntity.isAlive() || playerEntity.isRemoved() || playerEntity.getEntityWorld() != minecraftClient.world) {
            return "not alive in this world";
        }
        if (playerEntity.isSpectator()) {
            return "in spectator mode";
        }
        if (playerEntity.isCreative()) {
            return "in creative mode";
        }
        if (!playerEntity.isAttackable()) {
            return "not attackable";
        }
        if (playerEntity.isInvisible()) {
            return "invisible";
        }
        if (minecraftClient.player.getVehicle() == playerEntity) {
            return "your vehicle";
        }
        if (!minecraftClient.player.shouldDamagePlayer(playerEntity)) {
            return "on your team";
        }
        if (minecraftClient.player.networkHandler.getPlayerListEntry(playerEntity.getUuid()) == null) {
            return "not in the player list (NPC or bot)";
        }
        MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
        if (middleClickFriend != null && middleClickFriend.isFriend(playerEntity.getName().getString())) {
            return "a friend";
        }
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        double d4 = vec3d2.distanceTo(q.x(vec3d2, playerEntity.getBoundingBox()));
        double d5 = d2 + (bl ? 0.5 : 0.0);
        dArray[0] = d4;
        if (d4 > d5) {
            return String.format(Locale.ROOT, "out of range (%.1f of %.1f blocks)", d4, d5);
        }
        Box box = q.t(playerEntity.getBoundingBox());
        float[] fArray = q.D(vec3d2, vec3d, box, d2);
        double d6 = q.N(f2, f3, fArray);
        double d7 = d3 / 2.0 * (bl ? 1.3 : 1.0);
        dArray[1] = d6;
        if (d6 > d7) {
            return String.format(Locale.ROOT, "outside FOV (%.0f of %.0f degrees)", d6, d7);
        }
        Vec3d vec3d3 = q.P(vec3d2, vec3d, box, d2);
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d3, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, minecraftClient.player));
        if (blockHitResult.getType() != HitResult.Type.field_1333 && blockHitResult.getPos().squaredDistanceTo(vec3d2) < vec3d3.squaredDistanceTo(vec3d2) - 0.001) {
            return "behind a block";
        }
        return null;
    }

    public String nearestRejection(ClientPlayerEntity clientPlayerEntity, double d2, double d3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (clientPlayerEntity == null || minecraftClient.world == null) {
            return "";
        }
        PlayerEntity playerEntity = null;
        double d4 = Double.MAX_VALUE;
        for (PlayerEntity object2 : minecraftClient.world.getNonSpectatingEntities(PlayerEntity.class, clientPlayerEntity.getBoundingBox().expand(16.0))) {
            double d5;
            if (object2 == clientPlayerEntity || !((d5 = object2.squaredDistanceTo(clientPlayerEntity)) < d4)) continue;
            d4 = d5;
            playerEntity = object2;
        }
        if (playerEntity == null) {
            return "; no other players within 16 blocks";
        }
        Vec3d vec3d = Vec3d.fromPolar(clientPlayerEntity.getPitch(), clientPlayerEntity.getYaw());
        String string = sa.O(playerEntity, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), vec3d, new double[2], false, d2, d3);
        return "; nearest " + playerEntity.getName().getString() + " is " + (string == null ? "eligible" : string);
    }
}


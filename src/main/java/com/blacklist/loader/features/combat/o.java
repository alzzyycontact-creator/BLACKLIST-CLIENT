/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatServices
 *  com.blacklist.control.ControlServices
 *  com.blacklist.loader.PacketBacktrack
 *  com.blacklist.loader.PacketBacktrack$Settings
 *  com.blacklist.module.modules.combat.Backtrack
 *  com.blacklist.module.modules.player.MiddleClickFriend
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 *  io.netty.channel.ChannelFutureListener
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.loader.PacketBacktrack;
import com.blacklist.loader.features.combat.s0;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import io.netty.channel.ChannelFutureListener;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;

public final class o
implements PacketBacktrack {
    private static final int a = 65536;
    private static final long A = System.nanoTime();
    private PacketBacktrack.Settings l;
    private Entity Z;
    private String e = "Old";
    private final s0 M = new s0(65536);
    private final ArrayDeque<Runnable> f = new ArrayDeque();
    private final TrackedPosition g = new TrackedPosition();
    private boolean R;
    private boolean E;
    private long J;
    private long W;
    private long O;
    private int K;
    private final ArrayDeque<Runnable> F = new ArrayDeque();
    private final ArrayDeque<Long> v = new ArrayDeque();
    private TrackedPosition n;
    private boolean D;
    private ClientPlayNetworkHandler H;
    private ClientWorld o;

    private static MinecraftClient l() {
        return MinecraftClient.getInstance();
    }

    public void enable(PacketBacktrack.Settings settings) {
        this.l = settings;
        this.e = (String)this.l.version().getValue();
        this.K = ThreadLocalRandom.current().nextInt(0, 101);
        this.f(false, false, false, null);
        this.m(false, false, null);
    }

    public void disable(PacketBacktrack.Settings settings) {
        this.l = settings;
        this.f(true, false, true, "Stopped");
        this.m(true, false, "Stopped");
    }

    public void close() {
        if (this.l != null) {
            this.disable(this.l);
        }
    }

    public int routing(PacketBacktrack.Settings settings) {
        return settings.version().is("Old") ? (this.Z != null || this.M.P() > 0 ? 1 : 0) : (!this.F.isEmpty() ? 2 : 0);
    }

    public boolean holding() {
        return this.M.P() > 0;
    }

    public boolean replaying() {
        return this.M.replaying() || this.D || this.E;
    }

    public boolean releasingPongs() {
        return this.E;
    }

    public Entity target() {
        return this.Z;
    }

    public int held() {
        return this.M.P() + this.F.size();
    }

    private static long p() {
        return (System.nanoTime() - A) / 1000000L;
    }

    private void P() {
        String string = (String)this.l.version().getValue();
        if (string.equals(this.e)) {
            return;
        }
        this.f(true, false, false, "Version changed");
        this.m(true, false, "Version changed");
        this.e = string;
    }

    private boolean s() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        return this.H != null && minecraftClient.getNetworkHandler() == this.H && minecraftClient.world == this.o && this.H.getConnection().isOpen();
    }

    private void o() {
        if (this.M.P() > 0 || !this.f.isEmpty() || !this.F.isEmpty()) {
            return;
        }
        this.H = com.blacklist.loader.features.combat.o.l().getNetworkHandler();
        this.o = com.blacklist.loader.features.combat.o.l().world;
    }

    public boolean receive(PacketBacktrack.Settings settings, Packet<?> packet2, Runnable runnable) {
        this.l = settings;
        this.P();
        return this.l.version().is("New") ? this.y(packet2, runnable) : this.b(packet2, runnable);
    }

    public boolean holdOutgoing(PacketBacktrack.Settings settings, ClientConnection clientConnection, Packet<?> packet2, ChannelFutureListener channelFutureListener, boolean bl) {
        this.l = settings;
        this.P();
        if (this.l.version().is("New") || !(packet2 instanceof CommonPongC2SPacket) || this.M.P() == 0) {
            return false;
        }
        this.f.addLast(() -> clientConnection.send(packet2, channelFutureListener, bl));
        return true;
    }

    public void attacked(PacketBacktrack.Settings settings, Entity entity) {
        this.l = settings;
        this.P();
        if (this.l.version().is("New")) {
            this.J(entity);
            return;
        }
        this.W = com.blacklist.loader.features.combat.o.p();
        this.K = ThreadLocalRandom.current().nextInt(0, 101);
        if (this.l.targetMode().is("Attack")) {
            this.z(entity);
        }
    }

    public void tick(PacketBacktrack.Settings settings) {
        boolean bl;
        this.l = settings;
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        this.P();
        if (this.l.version().is("New")) {
            this.D();
            return;
        }
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.f(false, true, false, "World unavailable");
            return;
        }
        if (this.l.targetMode().is("Range")) {
            Entity entity = this.g();
            if (entity == null) {
                this.f(true, false, true, "No target in range");
            } else {
                this.z(entity);
            }
        }
        boolean bl2 = bl = this.M.P() > 0;
        if (bl && this.r(this.V())) {
            return;
        }
        if (this.T()) {
            if (bl && this.M.I(com.blacklist.loader.features.combat.o.p())) {
                this.y("Window ended");
                this.f(false, false, true, null);
            }
        } else if (bl) {
            this.y("Target no longer eligible");
            this.f(false, false, true, null);
        }
    }

    private boolean b(Packet<?> packet2, Runnable runnable) {
        boolean bl;
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || minecraftClient.world == null || minecraftClient.getNetworkHandler() == null || minecraftClient.isInSingleplayer()) {
            return false;
        }
        if (com.blacklist.loader.features.combat.o.v(packet2)) {
            return false;
        }
        if (this.S(packet2)) {
            this.f(true, false, true, "Server boundary packet");
            return false;
        }
        boolean bl2 = this.T();
        boolean bl3 = bl = this.M.P() > 0;
        if (!bl && !bl2) {
            return false;
        }
        Entity entity = this.Z;
        if (!bl && !(packet2 instanceof CommonPingS2CPacket)) {
            this.t(packet2, entity);
            return false;
        }
        if (entity != null) {
            Vec3d vec3d = this.t(packet2, entity);
            if (vec3d != null && this.r(entity.getType().getDimensions().getBoxAt(vec3d))) {
                return false;
            }
            if (vec3d != null && this.a(entity, vec3d)) {
                this.y("Target moved closer");
                return false;
            }
        }
        if (!bl) {
            if (entity != null && this.c(this.V())) {
                return false;
            }
            this.o();
            long l5 = com.blacklist.loader.features.combat.o.Y(this.l.delayMin(), this.l.delayMax());
            if (this.M.holding()) {
                this.M.q();
            }
            this.M.r(com.blacklist.loader.features.combat.o.p(), l5);
            BlacklistLog.debug((String)"Backtrack", (String)"Old window opened for {} ms", (Object[])new Object[]{l5});
        }
        if (this.M.i(runnable)) {
            return true;
        }
        this.y("Packet capacity reached");
        return false;
    }

    private static boolean v(Packet<?> packet2) {
        PlaySoundS2CPacket playSoundS2CPacket;
        return packet2 instanceof ChatMessageS2CPacket || packet2 instanceof GameMessageS2CPacket || packet2 instanceof ProfilelessChatMessageS2CPacket || packet2 instanceof OverlayMessageS2CPacket || packet2 instanceof PlaySoundS2CPacket && (playSoundS2CPacket = (PlaySoundS2CPacket)packet2).getSound().comp_349() == SoundEvents.field_15115;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean S(Packet<?> packet2) {
        if (packet2 instanceof PlayerPositionLookS2CPacket) return true;
        if (packet2 instanceof DisconnectS2CPacket) return true;
        if (packet2 instanceof HealthUpdateS2CPacket) {
            HealthUpdateS2CPacket healthUpdateS2CPacket = (HealthUpdateS2CPacket)packet2;
            if (healthUpdateS2CPacket.getHealth() <= 0.0f) return true;
        }
        if (!(packet2 instanceof EntitiesDestroyS2CPacket)) return false;
        EntitiesDestroyS2CPacket entitiesDestroyS2CPacket = (EntitiesDestroyS2CPacket)packet2;
        if (this.Z == null) return false;
        if (!com.blacklist.loader.features.combat.o.v(entitiesDestroyS2CPacket, this.Z.getId())) return false;
        return true;
    }

    private Vec3d t(Packet<?> packet2, Entity entity) {
        return entity == null || com.blacklist.loader.features.combat.o.l().world == null ? null : com.blacklist.loader.features.combat.o.F(this.g, packet2, com.blacklist.loader.features.combat.o.l().world, entity);
    }

    static Vec3d F(TrackedPosition trackedPosition, Packet<?> packet2, ClientWorld clientWorld, Entity entity) {
        EntityPositionSyncS2CPacket entityPositionSyncS2CPacket;
        EntityPositionS2CPacket entityPositionS2CPacket;
        EntityS2CPacket entityS2CPacket;
        Vec3d vec3d = null;
        if (packet2 instanceof EntityS2CPacket && (entityS2CPacket = (EntityS2CPacket)packet2).isPositionChanged() && entityS2CPacket.getEntity(clientWorld) == entity) {
            vec3d = com.blacklist.loader.features.combat.o.L(trackedPosition, entityS2CPacket);
        } else if (packet2 instanceof EntityPositionS2CPacket && (entityPositionS2CPacket = (EntityPositionS2CPacket)packet2).entityId() == entity.getId()) {
            vec3d = entityPositionS2CPacket.comp_3239().isEmpty() ? entityPositionS2CPacket.comp_3238().comp_3148() : EntityPosition.apply(new EntityPosition(trackedPosition.getPos(), entity.getVelocity(), entity.getYaw(), entity.getPitch()), entityPositionS2CPacket.comp_3238(), entityPositionS2CPacket.comp_3239()).comp_3148();
        } else if (packet2 instanceof EntityPositionSyncS2CPacket && (entityPositionSyncS2CPacket = (EntityPositionSyncS2CPacket)packet2).comp_3223() == entity.getId()) {
            vec3d = com.blacklist.loader.features.combat.o.G(entityPositionSyncS2CPacket);
        }
        if (vec3d != null) {
            trackedPosition.setPos(vec3d);
        }
        return vec3d;
    }

    private boolean a(Entity entity, Vec3d vec3d) {
        Box box = entity.getType().getDimensions().getBoxAt(vec3d);
        Box box2 = com.blacklist.loader.features.combat.o.l().player.getBoundingBox();
        return com.blacklist.loader.features.combat.o.t(box2, box) < com.blacklist.loader.features.combat.o.t(box2, entity.getBoundingBox());
    }

    private boolean T() {
        return this.Z != null && this.Z.isAlive() && this.F(this.Z);
    }

    private boolean F(Entity entity) {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || entity == null) {
            return false;
        }
        boolean bl = this.p(entity);
        long l5 = com.blacklist.loader.features.combat.o.p();
        if (bl) {
            this.J = l5;
        }
        return (bl || this.J != 0L && l5 - this.J <= ((Double)this.l.trackingBuffer().getValue()).longValue()) && this.o(entity) && minecraftClient.player.age > 10 && (double)this.K < (Double)this.l.chance().getValue() && l5 >= this.O && ((Boolean)this.l.pauseHurt().getValue() == false || !this.R) && this.W != 0L && l5 - this.W <= ((Double)this.l.attackWindow().getValue()).longValue();
    }

    private boolean o(Entity entity) {
        LivingEntity livingEntity;
        block6: {
            block5: {
                MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
                if (!(entity instanceof LivingEntity)) break block5;
                livingEntity = (LivingEntity)entity;
                if (minecraftClient.player != null && entity != minecraftClient.player) break block6;
            }
            return false;
        }
        if (!livingEntity.isAlive() || livingEntity.isRemoved() || livingEntity.isSpectator() || !livingEntity.canHit()) {
            return false;
        }
        if (!(entity instanceof PlayerEntity)) {
            return true;
        }
        MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
        return middleClickFriend == null || !middleClickFriend.isFriend(entity.getName().getString());
    }

    private boolean p(Entity entity) {
        double d2 = Math.sqrt(com.blacklist.loader.features.combat.o.t(com.blacklist.loader.features.combat.o.l().player.getBoundingBox(), entity.getBoundingBox()));
        return d2 >= Math.min((Double)this.l.rangeMin().getValue(), (Double)this.l.rangeMax().getValue()) && d2 <= Math.max((Double)this.l.rangeMin().getValue(), (Double)this.l.rangeMax().getValue());
    }

    private Entity g() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        double d2 = Math.min((Double)this.l.rangeMin().getValue(), (Double)this.l.rangeMax().getValue());
        double d3 = Math.max((Double)this.l.rangeMin().getValue(), (Double)this.l.rangeMax().getValue());
        Box box = minecraftClient.player.getBoundingBox();
        Entity entity = null;
        double d4 = Double.MAX_VALUE;
        for (Entity entity2 : minecraftClient.world.getOtherEntities(minecraftClient.player, box.expand(d3 + 1.0), this::o)) {
            double d5 = Math.sqrt(com.blacklist.loader.features.combat.o.t(box, entity2.getBoundingBox()));
            if (!(d5 >= d2) || !(d5 <= d3) || !(d5 < d4)) continue;
            entity = entity2;
            d4 = d5;
        }
        return entity;
    }

    /*
     * Unable to fully structure code
     */
    private void z(Entity var1_1) {
        if (!(var1_1 instanceof LivingEntity)) {
            this.R = false;
        } else {
            LivingEntity var2_2 = (LivingEntity)var1_1;
            if ((double)var2_2.hurtTime < (Double)this.l.hurtTime().getValue()) {
                this.R = false;
            }
        }
        if (!this.F(var1_1)) {
            return;
        }
        if (var1_1 != this.Z) {
            this.f(true, false, false, "Target changed");
            this.g.setPos(var1_1.getTrackedPosition().getPos());
        }
        this.Z = var1_1;
    }

    private void f(boolean bl, boolean bl2, boolean bl3, String string) {
        if (bl && !bl2) {
            this.y(string);
        } else if (bl2) {
            this.Y(string);
        }
        if (this.Z != null && bl3) {
            this.O = com.blacklist.loader.features.combat.o.p() + com.blacklist.loader.features.combat.o.Y(this.l.nextMin(), this.l.nextMax());
        }
        this.Z = null;
        this.R = false;
        this.g.setPos(Vec3d.ZERO);
    }

    private void y(String string) {
        int n2 = this.M.P() + this.f.size();
        if (n2 == 0) {
            this.M.q();
            return;
        }
        if (com.blacklist.loader.features.combat.o.l().getNetworkHandler() == null || !this.s()) {
            this.Y(string + "; session changed");
            return;
        }
        this.E = true;
        try {
            while (!this.f.isEmpty() && this.s()) {
                this.f.removeFirst().run();
            }
        }
        finally {
            this.E = false;
            this.f.clear();
        }
        this.M.l(this::s);
        if (string != null) {
            BlacklistLog.debug((String)"Backtrack", (String)"Released {} held packets: {}", (Object[])new Object[]{n2, string});
        }
    }

    private void Y(String string) {
        int n2 = this.M.P() + this.f.size();
        this.M.q();
        this.f.clear();
        if (n2 > 0 && string != null) {
            BlacklistLog.debug((String)"Backtrack", (String)"Discarded {} held packets: {}", (Object[])new Object[]{n2, string});
        }
    }

    private void D() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.m(true, true, "World unavailable");
            return;
        }
        if (!this.b()) {
            this.m(true, false, "Target left New range");
        } else if (!this.r(this.V())) {
            this.N(false, null);
        }
    }

    private boolean y(Packet<?> packet2, Runnable runnable) {
        HealthUpdateS2CPacket healthUpdateS2CPacket;
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.m(true, true, "World unavailable");
            return false;
        }
        if (packet2 instanceof PlayerPositionLookS2CPacket || packet2 instanceof DisconnectS2CPacket || packet2 instanceof HealthUpdateS2CPacket && (healthUpdateS2CPacket = (HealthUpdateS2CPacket)packet2).getHealth() <= 0.0f) {
            this.m(true, false, "Server boundary packet");
            return false;
        }
        if (this.F.isEmpty() && !this.b()) {
            return false;
        }
        this.n(packet2);
        if (this.Z == null || com.blacklist.loader.features.combat.o.s(packet2) || !com.blacklist.loader.features.combat.o.J(packet2)) {
            return false;
        }
        if (this.F.size() >= 65536) {
            this.N(true, "Packet capacity reached");
            return false;
        }
        if (this.F.isEmpty()) {
            this.o();
            BlacklistLog.debug((String)"Backtrack", (String)"New queue opened with {} ms delay", (Object[])new Object[]{((Double)this.l.newDelay().getValue()).longValue()});
        }
        this.F.addLast(runnable);
        this.v.addLast(com.blacklist.loader.features.combat.o.p());
        return true;
    }

    private static boolean s(Packet<?> packet2) {
        return packet2 instanceof PlaySoundS2CPacket || packet2 instanceof HealthUpdateS2CPacket || packet2 instanceof EntityTrackerUpdateS2CPacket;
    }

    private static boolean J(Packet<?> packet2) {
        return packet2 instanceof CommonPingS2CPacket || packet2 instanceof EntitySetHeadYawS2CPacket || packet2 instanceof EntityPositionS2CPacket || packet2 instanceof EntityPositionSyncS2CPacket || packet2 instanceof EntityVelocityUpdateS2CPacket || packet2 instanceof EntityS2CPacket || packet2 instanceof ParticleS2CPacket || packet2 instanceof ExplosionS2CPacket;
    }

    private void n(Packet<?> packet2) {
        EntityPositionSyncS2CPacket entityPositionSyncS2CPacket;
        Object object;
        Object object2;
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || minecraftClient.world == null || this.Z == null) {
            return;
        }
        Vec3d vec3d = null;
        if (packet2 instanceof EntityS2CPacket && ((EntityS2CPacket)(object2 = (EntityS2CPacket)packet2)).isPositionChanged() && ((EntityS2CPacket)object2).getEntity(minecraftClient.world) == this.Z && this.n != null) {
            vec3d = com.blacklist.loader.features.combat.o.L(this.n, (EntityS2CPacket)object2);
        } else if (packet2 instanceof EntityPositionS2CPacket && ((EntityPositionS2CPacket)(object = (EntityPositionS2CPacket)packet2)).entityId() == this.Z.getId()) {
            vec3d = ((EntityPositionS2CPacket)object).comp_3238().comp_3148();
        } else if (packet2 instanceof EntityPositionSyncS2CPacket && (entityPositionSyncS2CPacket = (EntityPositionSyncS2CPacket)packet2).comp_3223() == this.Z.getId()) {
            vec3d = com.blacklist.loader.features.combat.o.G(entityPositionSyncS2CPacket);
        }
        if (vec3d == null) {
            return;
        }
        if (this.n == null) {
            this.n = new TrackedPosition();
        }
        this.n.setPos(vec3d);
        object2 = this.Z.getBoundingBox().offset(vec3d.subtract(this.Z.getEntityPos()));
        if (this.r((Box)object2) || !((Boolean)this.l.onlyAttack().getValue()).booleanValue()) {
            return;
        }
        object = minecraftClient.player.getEntityPos();
        if (com.blacklist.loader.features.combat.o.U((Vec3d)object, (Box)object2) < com.blacklist.loader.features.combat.o.U((Vec3d)object, this.Z.getBoundingBox())) {
            this.N(true, "Target moved closer");
        }
    }

    private boolean b() {
        return this.Z != null && this.Z.isAlive() && this.O(this.Z);
    }

    private boolean O(Entity entity) {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (minecraftClient.player == null || !(entity instanceof PlayerEntity) || entity == minecraftClient.player) {
            return false;
        }
        double d2 = com.blacklist.loader.features.combat.o.U(minecraftClient.player.getEntityPos(), entity.getBoundingBox());
        double d3 = Math.min((Double)this.l.newRangeMin().getValue(), (Double)this.l.newRangeMax().getValue());
        double d4 = Math.max((Double)this.l.newRangeMin().getValue(), (Double)this.l.newRangeMax().getValue());
        return d2 >= d3 * d3 && d2 <= d4 * d4;
    }

    private void J(Entity entity) {
        if (!this.O(entity)) {
            return;
        }
        if (entity != this.Z) {
            this.m(true, false, "Target changed");
            this.n = new TrackedPosition();
            this.n.setPos(entity.getEntityPos());
            BlacklistLog.debug((String)"Backtrack", (String)"New target {}", (Object[])new Object[]{entity.getName().getString()});
        }
        this.Z = entity;
    }

    private void m(boolean bl, boolean bl2, String string) {
        if (bl2) {
            this.s(string);
        } else if (bl) {
            this.N(true, string);
        }
        this.Z = null;
        this.n = null;
    }

    private void N(boolean bl, String string) {
        if (this.D || this.F.isEmpty()) {
            return;
        }
        if (com.blacklist.loader.features.combat.o.l().getNetworkHandler() == null || !this.s()) {
            this.s((String)(string == null ? "Session changed" : string + "; session changed"));
            return;
        }
        long l5 = com.blacklist.loader.features.combat.o.p();
        long l9 = ((Double)this.l.newDelay().getValue()).longValue();
        int n2 = 0;
        this.D = true;
        try {
            while (!this.F.isEmpty() && (bl || l5 - this.v.peekFirst() >= l9) && this.s()) {
                this.v.removeFirst();
                this.F.removeFirst().run();
                ++n2;
            }
            if (!this.s()) {
                this.s("Session changed during release");
            }
        }
        catch (Error | RuntimeException throwable) {
            this.F.clear();
            this.v.clear();
            throw throwable;
        }
        finally {
            this.D = false;
        }
        if (n2 > 0 && string != null) {
            BlacklistLog.debug((String)"Backtrack", (String)"Released {} held updates: {}", (Object[])new Object[]{n2, string});
        }
    }

    private void s(String string) {
        int n2 = this.F.size();
        this.F.clear();
        this.v.clear();
        if (n2 > 0 && string != null) {
            BlacklistLog.debug((String)"Backtrack", (String)"Discarded {} held updates: {}", (Object[])new Object[]{n2, string});
        }
    }

    static long Y(NumberSetting numberSetting, NumberSetting numberSetting2) {
        int n2 = Math.round((float)Math.min((Double)numberSetting.getValue(), (Double)numberSetting2.getValue()));
        int n3 = Math.round((float)Math.max((Double)numberSetting.getValue(), (Double)numberSetting2.getValue()));
        return n3 > n2 ? (long)ThreadLocalRandom.current().nextInt(n2, n3 + 1) : (long)Math.max(0, n2);
    }

    static double t(Box box, Box box2) {
        double d2 = Math.max(0.0, Math.max(box.minX - box2.maxX, box2.minX - box.maxX));
        double d3 = Math.max(0.0, Math.max(box.minY - box2.maxY, box2.minY - box.maxY));
        double d4 = Math.max(0.0, Math.max(box.minZ - box2.maxZ, box2.minZ - box.maxZ));
        return d2 * d2 + d3 * d3 + d4 * d4;
    }

    static double U(Vec3d vec3d, Box box) {
        return vec3d.squaredDistanceTo(new Vec3d(MathHelper.clamp(vec3d.x, box.minX, box.maxX), MathHelper.clamp(vec3d.y, box.minY, box.maxY), MathHelper.clamp(vec3d.z, box.minZ, box.maxZ)));
    }

    private boolean c(Box box) {
        MinecraftClient minecraftClient = com.blacklist.loader.features.combat.o.l();
        if (box == null || minecraftClient.player == null || !((Boolean)this.l.releaseReach().getValue()).booleanValue()) {
            return false;
        }
        double d2 = (Double)this.l.releaseDistance().getValue();
        return com.blacklist.loader.features.combat.o.U(minecraftClient.player.getEyePos(), box) > d2 * d2;
    }

    private boolean r(Box box) {
        if (!this.c(box)) {
            return false;
        }
        String string = String.format(Locale.ROOT, "Target out of reach (%.1f blocks)", Math.sqrt(com.blacklist.loader.features.combat.o.U(com.blacklist.loader.features.combat.o.l().player.getEyePos(), box)));
        if (this.M.P() + this.F.size() > 0) {
            CombatServices.backtrackReleased((Backtrack)this.l.owner(), (Box)box);
        }
        if (this.l.version().is("New")) {
            this.m(true, false, string);
        } else {
            this.y(string);
            this.f(false, false, true, null);
        }
        return true;
    }

    public Box serverBox(PacketBacktrack.Settings settings) {
        this.l = settings;
        return this.V();
    }

    private Box V() {
        if (this.Z == null) {
            return null;
        }
        if (this.l.version().is("New")) {
            return this.n == null ? null : this.Z.getBoundingBox().offset(this.n.getPos().subtract(this.Z.getEntityPos()));
        }
        return !this.Z.isAlive() || this.g.getPos().equals(Vec3d.ZERO) ? null : this.Z.getType().getDimensions().getBoxAt(this.g.getPos());
    }

    private static boolean v(EntitiesDestroyS2CPacket entitiesDestroyS2CPacket, int n2) {
        return entitiesDestroyS2CPacket.getEntityIds().contains(n2);
    }

    private static Vec3d L(TrackedPosition trackedPosition, EntityS2CPacket entityS2CPacket) {
        return trackedPosition.withDelta(entityS2CPacket.getDeltaX(), entityS2CPacket.getDeltaY(), entityS2CPacket.getDeltaZ());
    }

    private static Vec3d G(EntityPositionSyncS2CPacket entityPositionSyncS2CPacket) {
        return entityPositionSyncS2CPacket.comp_3224().comp_3148();
    }
}


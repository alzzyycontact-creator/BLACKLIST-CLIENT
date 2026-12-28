/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KillFinishers
 *  com.blacklist.loader.KillFinishers$Options
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.ParticleContact
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.SahurRenderer
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.kill.KillAttribution
 *  net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KillFinishers;
import com.blacklist.loader.features.render.gb;
import com.blacklist.loader.features.render.gq;
import com.blacklist.loader.features.render.gr;
import com.blacklist.loader.features.render.h;
import com.blacklist.loader.features.render.r8;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.wj;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SahurRenderer;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.kill.KillAttribution;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class b
implements KillFinishers {
    private final KillAttribution c = new KillAttribution();
    private final gq V = new gq();
    private final ArrayList<z> z = new ArrayList();
    private List<m> u = List.of();
    private Object Z;
    private Object J;
    private int Y = -1;
    private int v = -1;
    private long t;
    private Vec3d f;
    private gr H;
    private CameraRenderState U;
    private static final RenderStateDataKey<v> P = RenderStateDataKey.create(() -> "Blacklist KillFX confirmed victim");

    public void clear() {
        this.c.clear();
        this.z.clear();
        this.u = List.of();
        this.V.clear();
        if (this.H != null) {
            this.H.close();
            this.H = null;
        }
        this.U = null;
        this.J = null;
        this.Z = null;
        this.f = null;
        this.Y = -1;
    }

    public void track(ClientWorld clientWorld, ClientPlayerEntity clientPlayerEntity, int n2) {
        if (this.Z != clientWorld || this.J != clientPlayerEntity || this.Y != n2 || this.f != null && this.f.squaredDistanceTo(clientPlayerEntity.getEntityPos()) > 256.0) {
            this.clear();
            this.Z = clientWorld;
            this.J = clientPlayerEntity;
            this.Y = n2;
        }
        this.f = clientPlayerEntity.getEntityPos();
    }

    public void attack(Entity entity) {
        if (entity instanceof PlayerEntity && entity != MinecraftClient.getInstance().player) {
            this.c.attack(entity, VisualClock.tickTime());
        }
    }

    public void damage(EntityDamageS2CPacket entityDamageS2CPacket) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.world.getEntityById(entityDamageS2CPacket.entityId());
        if (entity instanceof PlayerEntity && entity != minecraftClient.player) {
            this.c.damage(entity, entityDamageS2CPacket.createDamageSource(minecraftClient.world).getAttacker(), minecraftClient.player, VisualClock.tickTime());
        }
    }

    public void entityEvent(EntityStatusS2CPacket entityStatusS2CPacket, KillFinishers.Options options) {
        int n2 = 0;
        int n3 = 0;
        AbstractClientPlayerEntity abstractClientPlayerEntity;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = entityStatusS2CPacket.getEntity(minecraftClient.world);
        if (!(entity instanceof AbstractClientPlayerEntity) || (abstractClientPlayerEntity = (AbstractClientPlayerEntity)entity) == minecraftClient.player) {
            return;
        }
        if (entityStatusS2CPacket.getStatus() == 35) {
            this.c.protectedFromDeath((Object)abstractClientPlayerEntity);
            this.z.removeIf(z2 -> z2.R == abstractClientPlayerEntity);
            this.u = this.u.stream().filter(m10 -> m10.E.R != abstractClientPlayerEntity).toList();
            return;
        }
        if (entityStatusS2CPacket.getStatus() != 3 || !this.c.death((Object)abstractClientPlayerEntity, VisualClock.tickTime())) {
            return;
        }
        if (abstractClientPlayerEntity.getEntityPos().squaredDistanceTo(minecraftClient.player.getEntityPos()) > options.distance() * options.distance()) {
            return;
        }
        double d2 = VisualClock.tickTime();
        w3.j j2 = this.l(options.style());
        n3 = j2 == w3.j.X ? -19633 : (j2 == w3.j.T ? -5144321 : -10101505);
        n2 = j2 == w3.j.X ? -8915729 : (j2 == w3.j.T ? -8328705 : -32547);
        if (j2 == w3.j.l) {
            n3 = -8474625;
            n2 = -1444097;
        }
        if (j2 == w3.j.n || j2 == w3.j.I) {
            n3 = -18594;
            n2 = -5188;
        }
        if (j2 == w3.j.Q) {
            n3 = -22842;
            n2 = -3337;
        }
        if (j2 == w3.j.z) {
            n3 = -7938817;
            n2 = -1114881;
        }
        if (j2 == w3.j.Y) {
            n3 = -13242230;
            n2 = -50360;
        }
        if (j2 == w3.j.SOUL_ARC || j2 == w3.j.SOUL_BURST) { n3 = 0xff44d8ee; n2 = 0xffcefaff; }
        if (j2 == w3.j.T) { n3 = 0xFFFFE9B0; n2 = 0xFF9A5CFF; }
        if (j2 == w3.j.BARRAGE) { n3 = 0xFFB04DFF; n2 = 0xFFFFC4F2; }
        if (j2 == w3.j.NOVA_BEAM) { n3 = 0xFF38B6FF; n2 = 0xFFD8F6FF; }
        if (j2 == w3.j.ONE_PUNCH) { n3 = 0xFFFF9A1F; n2 = 0xFFFFE9B0; }
        if (j2 == w3.j.BLADE_RAIN) { n3 = 0xFFFFD23F; n2 = 0xFFFFF3B0; }
        if (j2 == w3.j.ABSOLUTE_ZERO) { n3 = 0xFF9BE8FF; n2 = 0xFFFFFFFF; }
        if (j2 == w3.j.TIME_STOP) { n3 = 0xFF2EE6C8; n2 = 0xFF9FFFEF; }
        if (j2 == w3.j.THUNDER) { n3 = 0xFFFFE14D; n2 = 0xFFBFE3FF; }
        if (j2 == w3.j.BLOOD_MOON) { n3 = 0xFFFF1E3C; n2 = 0xFFFF5A6E; }
        if (j2 == w3.j.SPIRIT_DRAGON) { n3 = 0xFF2EE6A8; n2 = 0xFF9FFFE0; }
        if (j2 == w3.j.THOUSAND_CUTS) { n3 = 0xFFFFFFFF; n2 = 0xFFFF3355; }
        if (j2 == w3.j.SKYFALL) { n3 = 0xFFFF8A2A; n2 = 0xFFFFD23F; }
        if (options.colors().equals("Custom")) {
            n3 = options.primary();
            n2 = options.secondary();
        } else if (options.colors().equals("Theme")) {
            n3 = Theme.accent;
            n2 = Theme.secondary;
        }
        long l5 = abstractClientPlayerEntity.getUuid().getMostSignificantBits() ^ abstractClientPlayerEntity.getUuid().getLeastSignificantBits() ^ ++this.t;
        double d3 = Math.toRadians(abstractClientPlayerEntity.bodyYaw);
        w3 w32 = new w3(j2, abstractClientPlayerEntity.getEntityPos(), d3, d2, l5, abstractClientPlayerEntity.getSkin().model() == PlayerSkinType.SLIM);
        w32.soulDestination = minecraftClient.player.getEntityPos().add(0.0, 1.2, 0.0);
        List<z> list = this.z.stream().filter(z2 -> !z2.C()).toList();
        if (list.size() >= 4) {
            list.getFirst().r(d2);
            BlacklistLog.debug((String)"Finisher", (String)"Finisher limit reached; retiring the oldest ({}) over {}s", (Object[])new Object[]{list.getFirst().T.Z, 0.45});
        }
        while (this.z.size() >= 8) {
            this.z.removeFirst();
        }
        z z3 = new z(abstractClientPlayerEntity, w32, n3, n2, options.bloom(), options.sound(), options.volume());
        this.z.add(z3);
        this.H(z3, j2 == w3.j.X ? SoundEvents.ITEM_FIRECHARGE_USE : (j2 == w3.j.Q ? SoundEvents.BLOCK_CHERRY_LEAVES_BREAK : (j2 == w3.j.z ? SoundEvents.ENTITY_PLAYER_HURT_FREEZE : (j2 == w3.j.Y ? SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value() : (j2 == w3.j.I ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP : (j2 == w3.j.n ? SoundEvents.ENTITY_IRON_GOLEM_ATTACK : SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE))))), 0.8f);
        BlacklistLog.debug((String)"Finisher", (String)"Confirmed player death: id={}, style={}, source=recent observed server damage", (Object[])new Object[]{abstractClientPlayerEntity.getId(), j2});
    }

    private w3.j l(String string) {
        if (!string.equals("Random")) {
            return switch (string) {
                case "Soul Extraction" -> w3.j.SOUL_ARC;
                case "Soul Burst" -> w3.j.SOUL_BURST;
                case "Singularity" -> w3.j.T;
                case "BL" -> w3.j.l;
                case "Tung Tung" -> w3.j.n;
                case "Sakura" -> w3.j.Q;
                case "Barrage" -> w3.j.BARRAGE;
                case "Nova Beam" -> w3.j.NOVA_BEAM;
                case "One Punch" -> w3.j.ONE_PUNCH;
                case "Blade Rain" -> w3.j.BLADE_RAIN;
                case "Absolute Zero" -> w3.j.ABSOLUTE_ZERO;
                case "Time Stop" -> w3.j.TIME_STOP;
                case "Thunder" -> w3.j.THUNDER;
                case "Blood Moon" -> w3.j.BLOOD_MOON;
                case "Spirit Dragon" -> w3.j.SPIRIT_DRAGON;
                case "Thousand Cuts" -> w3.j.THOUSAND_CUTS;
                case "Skyfall" -> w3.j.SKYFALL;
                default -> w3.j.X;
            };
        }
        w3.j[] pool = java.util.Arrays.stream(w3.j.values())
                .filter(style -> style != w3.j.b && style != w3.j.X && style != w3.j.Y && style != w3.j.I && style != w3.j.z)
                .toArray(w3.j[]::new);
        int n2 = pool.length;
        int n3 = Math.floorMod(this.t * 31L + Double.doubleToLongBits(VisualClock.tickTime()), n2);
        if (n3 == this.v) {
            n3 = (n3 + 1) % n2;
        }
        this.v = n3;
        return pool[n3];
    }

    public void tick() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = VisualClock.tickTime();
        this.c.expire(d2, object -> {
            Entity entity;
            return object instanceof Entity && !(entity = (Entity)object).isRemoved() && entity.getEntityWorld() == minecraftClient.world;
        });
        this.z.removeIf(z2 -> z2.T.x(d2) || z2.C() && d2 - z2.v >= 0.45);
        for (z z3 : this.z) {
            if (z3.O && !z3.R.isRemoved() && z3.R.isAlive() && !z3.C()) {
                z3.r(d2);
                BlacklistLog.debug((String)"Finisher", (String)"Victim id={} alive again; retiring its {} finisher", (Object[])new Object[]{z3.R.getId(), z3.T.Z});
            }
            z3.O = z3.O | !z3.R.isAlive();
            z3.T.G(d2, (vec3d, vec3d2) -> ParticleContact.trace((ClientWorld)minecraftClient.world, (Vec3d)vec3d, (Vec3d)vec3d2));
            x[] xArray = b.f(z3.T.Z);
            while (z3.s < xArray.length && d2 - z3.T.S >= xArray[z3.s].o()) {
                x x2 = xArray[z3.s++];
                z3.i = true;
                if (z3.C()) continue;
                this.H(z3, x2.m(), x2.f());
            }
        }
    }

    private static x[] f(w3.j j2) {
        x[] xArray;
        switch (j2) {
            default: {
                throw new MatchException(null, null);
            }
            case SOUL_ARC, SOUL_BURST: {
                xArray = new x[]{new x(1.0, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 0.85f)};
                break;
            }
            case b: {
                x[] xArray2 = new x[1];
                xArray = xArray2;
                xArray2[0] = new x(0.85, SoundEvents.ITEM_TRIDENT_THUNDER.value(), 1.25f);
                break;
            }
            case T: {
                x[] xArray3 = new x[1];
                xArray = xArray3;
                xArray3[0] = new x(1.9, SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), 1.25f);
                break;
            }
            case I: {
                x[] xArray4 = new x[1];
                xArray = xArray4;
                xArray4[0] = new x(1.62, SoundEvents.ENTITY_PLAYER_BIG_FALL, 1.25f);
                break;
            }
            case n: {
                x[] xArray5 = new x[1];
                xArray = xArray5;
                xArray5[0] = new x(1.56, SoundEvents.BLOCK_ANVIL_LAND, 1.25f);
                break;
            }
            case l: {
                x[] xArray6 = new x[1];
                xArray = xArray6;
                xArray6[0] = new x(1.85, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 1.25f);
                break;
            }
            case X: {
                x[] xArray7 = new x[1];
                xArray = xArray7;
                xArray7[0] = new x(1.25, SoundEvents.BLOCK_BEACON_DEACTIVATE, 1.25f);
                break;
            }
            case Q: {
                x[] xArray8 = new x[3];
                xArray8[0] = new x(1.0, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.4f);
                xArray8[1] = new x(3.2, SoundEvents.ENTITY_BREEZE_WIND_BURST.value(), 1.1f);
                xArray = xArray8;
                xArray8[2] = new x(5.0, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.9f);
                break;
            }
            case z: {
                x[] xArray9 = new x[3];
                xArray9[0] = new x(0.95, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.6f);
                xArray9[1] = new x(1.32, SoundEvents.BLOCK_GLASS_BREAK, 0.75f);
                xArray = xArray9;
                xArray9[2] = new x(1.87, SoundEvents.BLOCK_AMETHYST_CLUSTER_FALL, 1.3f);
                break;
            }
            case Y: {
                x[] xArray10 = new x[10];
                xArray10[0] = new x(0.7, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.75f);
                xArray10[1] = new x(1.1, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.9f);
                xArray10[2] = new x(1.45, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.05f);
                xArray10[3] = new x(1.75, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.25f);
                xArray10[4] = new x(2.0, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.5f);
                xArray10[5] = new x(2.3, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.6f);
                xArray10[6] = new x(2.6, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), 0.5f);
                xArray10[7] = new x(2.64, SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(), 0.5f);
                xArray10[8] = new x(2.82, SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY, 0.8f);
                xArray = xArray10;
                xArray10[9] = new x(3.25, SoundEvents.ENTITY_VILLAGER_NO, 0.85f);
                break;
            }
            case BARRAGE: {
                xArray = new x[]{new x(0.15, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.3f), new x(1.85, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.2f)};
                break;
            }
            case NOVA_BEAM: {
                xArray = new x[]{new x(0.1, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.4f), new x(1.35, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.3f)};
                break;
            }
            case ONE_PUNCH: {
                xArray = new x[]{new x(0.1, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 1.2f), new x(0.85, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.6f)};
                break;
            }
            case BLADE_RAIN: {
                xArray = new x[]{new x(0.3, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.4f), new x(2.1, SoundEvents.BLOCK_GLASS_BREAK, 0.9f)};
                break;
            }
            case ABSOLUTE_ZERO: {
                xArray = new x[]{new x(0.2, SoundEvents.ENTITY_PLAYER_HURT_FREEZE, 1.0f), new x(1.45, SoundEvents.BLOCK_GLASS_BREAK, 1.1f)};
                break;
            }
            case TIME_STOP: {
                xArray = new x[]{new x(0.1, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.9f), new x(1.5, SoundEvents.BLOCK_GLASS_BREAK, 1.2f)};
                break;
            }
            case THUNDER: {
                xArray = new x[]{new x(0.3, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f), new x(0.95, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.3f), new x(1.6, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.2f)};
                break;
            }
            case BLOOD_MOON: {
                xArray = new x[]{new x(0.3, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 0.9f), new x(2.3, SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), 1.2f)};
                break;
            }
            case SPIRIT_DRAGON: {
                xArray = new x[]{new x(0.2, SoundEvents.ENTITY_BREEZE_WIND_BURST.value(), 1.1f), new x(2.5, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f)};
                break;
            }
            case THOUSAND_CUTS: {
                xArray = new x[]{new x(0.15, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.6f), new x(2.35, SoundEvents.ITEM_TRIDENT_THUNDER.value(), 1.2f)};
                break;
            }
            case SKYFALL: {
                xArray = new x[]{new x(0.15, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.1f), new x(0.85, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.5f)};
                break;
            }
        }
        return xArray;
    }

    private void H(z z2, SoundEvent soundEvent, float f2) {
        if (!z2.S || z2.c <= 0.0 || MinecraftClient.getInstance().world == null) {
            return;
        }
        Vec3d vec3d = z2.T.P;
        MinecraftClient.getInstance().world.playSoundClient(vec3d.x, vec3d.y, vec3d.z, soundEvent, SoundCategory.PLAYERS, (float)z2.c, f2, false);
    }

    public void endFrame() {
        if (this.H != null) {
            this.H.endFrame();
        }
        this.U = null;
        this.u = List.of();
    }

    public void prepare(CameraRenderState cameraRenderState, double d2) {
        Vec3d vec3d = cameraRenderState.pos;
        if (this.z.isEmpty()) {
            return;
        }
        ArrayList<gr.s> arrayList = new ArrayList<gr.s>();
        Vector3f vector3f = cameraRenderState.orientation.transform(new Vector3f(1.0f, 0.0f, 0.0f));
        Vector3f vector3f2 = cameraRenderState.orientation.transform(new Vector3f(0.0f, 1.0f, 0.0f));
        Vec3d vec3d2 = new Vec3d(vector3f.x, vector3f.y, vector3f.z);
        Vec3d vec3d3 = new Vec3d(vector3f2.x, vector3f2.y, vector3f2.z);
        this.V.prepare();
        ArrayList<m> arrayList2 = new ArrayList<m>();
        for (z z2 : this.z) {
            if (z2.T.P.squaredDistanceTo(vec3d) > d2 * d2) continue;
            if (z2.U == null) {
                EntityRenderState entityRenderState = ModelVisualRenderer.snapshot((Entity)z2.R, (float)1.0f);
                if (!(entityRenderState instanceof PlayerEntityRenderState)) {
                    BlacklistLog.once((String)"KillFX", (String)"Native avatar snapshot unavailable; leaving original corpse visible", null);
                    continue;
                }
                PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)entityRenderState;
                z2.U = playerEntityRenderState;
            }
            double d3 = Math.max(0.0, VisualClock.time() - z2.T.S);
            h.f f2 = z2.T.Z == w3.j.l ? h.m(h.E(z2.T, d3), vec3d, vec3d2, vec3d3) : (z2.T.V() != null ? z2.T.V().i(vec3d, VisualClock.time()) : h.W);
            w3.n[] nArray = new w3.n[6];
            double d4 = z2.a(VisualClock.time());
            if (z2.T.V() != null) {
                if (this.H == null) {
                    this.H = new gr();
                }
                if (this.H.i()) {
                    try {
                        z2.T.V().Z(f2, d3, d4, this.H::m, arrayList);
                    }
                    catch (RuntimeException runtimeException) {
                        BlacklistLog.once((String)"KillFX", (String)"Rug Pull chart labels failed; the chart continues without text", (Throwable)runtimeException);
                    }
                }
            }
            for (int i2 = 0; i2 < nArray.length; ++i2) {
                w3.n pose = z2.T.Y(i2, d3, VisualClock.partial(), f2);
                nArray[i2] = d4 >= 1.0 ? pose : new w3.n(pose.W(), pose.v(), pose.y(), pose.L(), pose.b(), pose.f() * d4, pose.j(), pose.O(), pose.z(), pose.n());
            }
            gb.l l5 = null;
            r8.e flossPose = null;
            if (z2.T.Z == w3.j.n) {
                SahurRenderer.prepareStrike();
                if (z2.M == null) {
                    z2.M = new gb(SahurRenderer.data());
                    BlacklistLog.debug((String)"Finisher", (String)"Tung Tung ready: shared Sahur mesh, height={} blocks, articulated bat strike at {}s", (Object[])new Object[]{3.6, 1.56});
                }
                l5 = z2.M.Q(z2.T, d3, vec3d);
            }
            if (z2.T.Z == w3.j.I) {
                SahurRenderer.prepareStrike();
                if (z2.w == null) {
                    z2.w = new r8(SahurRenderer.data());
                    BlacklistLog.debug((String)"Finisher", (String)"Tung Tung Floss ready: articulated jump, landing at {}s, four Floss cycles, expiry={}s", (Object[])new Object[]{1.62, 7.5});
                }
                flossPose = z2.w.z(z2.T, d3, vec3d);
            }
            arrayList2.add(new m(z2, z2.U, nArray, d3, vec3d, f2, l5, flossPose, this.Y, d4));
        }
        this.u = List.copyOf(arrayList2);
        if (this.H != null) {
            this.H.J(arrayList, cameraRenderState);
            this.U = cameraRenderState;
        }
    }

    public boolean hasFinishers() {
        return !this.z.isEmpty();
    }

    public void tag(Entity entity, EntityRenderState entityRenderState) {
        if (entity.getEntityWorld() != this.Z) {
            return;
        }
        for (z z2 : this.z) {
            if (z2.R != entity) continue;
            entityRenderState.setData(P, new v(entity, this.Z, this.Y));
            return;
        }
    }

    public boolean replaces(EntityRenderState entityRenderState, Object object, int n2) {
        v v2 = (v)entityRenderState.getData(P);
        if (v2 == null || v2.g != object || v2.j != n2) {
            return false;
        }
        for (m m10 : this.u) {
            if (m10.E.R != v2.b || !this.z.contains(m10.E) || m10.k != v2.j) continue;
            if (!(m10.u < 0.25)) {
                if (!(entityRenderState instanceof LivingEntityRenderState)) continue;
                LivingEntityRenderState livingEntityRenderState = (LivingEntityRenderState)entityRenderState;
                if (!(livingEntityRenderState.deathTime > 0.0f)) continue;
            }
            return true;
        }
        return false;
    }

    public boolean glowing() {
        return this.u.stream().anyMatch(m10 -> m10.E.q);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(Render3D render3D, MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        long l5 = RenderProfiler.begin();
        try {
            for (m m10 : this.u) {
                if (m10.k != PostEffects.resourceGeneration || bl && !m10.E.q) continue;
                this.V.i(m10.G, m10.E.T, m10.b, m10.j, matrixStack, renderBatch, m10.E.t, bl);
                if (!bl && m10.U != null) {
                    SahurRenderer.render((MatrixStack)matrixStack, (RenderBatch)renderBatch, (Matrix4f)m10.U.L(), (float[])m10.U.d(), (int[])m10.U.V(), (double)(m10.U.X() * m10.y));
                }
                if (!bl && m10.L != null) {
                    SahurRenderer.render((MatrixStack)matrixStack, (RenderBatch)renderBatch, (Matrix4f)m10.L.P(), (float[])m10.L.g(), (int[])m10.L.u(), (double)(m10.L.C() * m10.y));
                }
                wj.O(render3D, m10.E.T, m10.b, m10.u, m10.E.t, m10.E.d, bl, m10.y, m10.n, m10.U, m10.L);
                if (!bl) {
                    com.blacklist.loader.WorldSmoke.finisherRendered();
                    com.blacklist.gui.KillFxReview.rendered("Classic",null);
                }
            }
            if (!bl && this.H != null && this.U != null) {
                this.H.r(matrixStack, this.U, false, false, 1.0);
            }
        }
        finally {
            RenderProfiler.end((String)"KillFX", (long)l5);
        }
    }

    private static final class z {
        final AbstractClientPlayerEntity R;
        final w3 T;
        final int t;
        final int d;
        final boolean q;
        final boolean S;
        final double c;
        PlayerEntityRenderState U;
        gb M;
        r8 w;
        boolean i;
        boolean O;
        int s;
        double v = Double.NaN;

        z(AbstractClientPlayerEntity abstractClientPlayerEntity, w3 w32, int n2, int n3, boolean bl, boolean bl2, double d2) {
            this.R = abstractClientPlayerEntity;
            this.T = w32;
            this.t = n2;
            this.d = n3;
            this.q = bl;
            this.S = bl2;
            this.c = d2;
        }

        boolean C() {
            return !Double.isNaN(this.v);
        }

        void r(double d2) {
            if (!this.C()) {
                this.v = d2;
            }
        }

        double a(double d2) {
            return this.C() ? 1.0 - w3.N((d2 - this.v) / 0.45) : 1.0;
        }
    }

    private static final class x {
        private final double I;
        private final SoundEvent S;
        private final float d;

        private x(double d2, SoundEvent soundEvent, float f2) {
            this.I = d2;
            this.S = soundEvent;
            this.d = f2;
        }




        public double o() {
            return this.I;
        }

        public SoundEvent m() {
            return this.S;
        }

        public float f() {
            return this.d;
        }
    }

    private static final class m {
        private final z E;
        private final PlayerEntityRenderState G;
        private final w3.n[] b;
        private final double u;
        private final Vec3d j;
        private final h.f n;
        private final gb.l U;
        private final r8.e L;
        private final int k;
        private final double y;

        private m(z z2, PlayerEntityRenderState playerEntityRenderState, w3.n[] nArray, double d2, Vec3d vec3d, h.f f2, gb.l l5, r8.e e2, int n2, double d3) {
            this.E = z2;
            this.G = playerEntityRenderState;
            this.b = nArray;
            this.u = d2;
            this.j = vec3d;
            this.n = f2;
            this.U = l5;
            this.L = e2;
            this.k = n2;
            this.y = d3;
        }




        public z N() {
            return this.E;
        }

        public PlayerEntityRenderState q() {
            return this.G;
        }

        public w3.n[] P() {
            return this.b;
        }

        public double W() {
            return this.u;
        }

        public Vec3d v() {
            return this.j;
        }

        public h.f b() {
            return this.n;
        }

        public gb.l y() {
            return this.U;
        }

        public r8.e o() {
            return this.L;
        }

        public int f() {
            return this.k;
        }

        public double V() {
            return this.y;
        }
    }

    private static final class v {
        private final Object b;
        private final Object g;
        private final int j;

        private v(Object object, Object object2, int n2) {
            this.b = object;
            this.g = object2;
            this.j = n2;
        }




        public Object E() {
            return this.b;
        }

        public Object a() {
            return this.g;
        }

        public int V() {
            return this.j;
        }
    }
}


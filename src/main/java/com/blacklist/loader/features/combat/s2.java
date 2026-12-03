/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraReturn
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.CrystalAim
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.PlacementControl$NativePlacement
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.SilentAim
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.CrystalPlanner
 *  com.blacklist.loader.CrystalPlanner$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.AutoCrystal
 *  com.blacklist.module.modules.combat.aura.AuraRotation
 *  com.blacklist.module.modules.combat.aura.RotationMath
 *  com.blacklist.module.modules.combat.aura.SlothRotation
 *  com.blacklist.module.modules.player.MiddleClickFriend
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.CrystalAim;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.SilentAim;
import com.blacklist.control.Swings;
import com.blacklist.loader.CrystalPlanner;
import com.blacklist.loader.features.combat.d;
import com.blacklist.loader.features.combat.r;
import com.blacklist.loader.features.combat.s4;
import com.blacklist.loader.features.combat.sw;
import com.blacklist.loader.features.combat.u;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.modules.combat.aura.SlothRotation;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;

public final class s2
implements CrystalPlanner {
    private static final int E = 24;
    private static final int G = 96;
    private static final int w = 24;
    public static final double o = 1.5;
    private static final int A = 20;
    private static final int b = 20;
    private final MinecraftClient L = MinecraftClient.getInstance();
    private CrystalPlanner.Host zV;
    private v Y;
    private long C;
    private String p = "";
    private final Map<LivingEntity, m> j = new IdentityHashMap<LivingEntity, m>();
    private LivingEntity R;
    private long s;
    private long k;
    private int Q;
    private int X;
    private int y;
    private int lV;
    private int O;
    private final Map<List<Object>, k> M = new HashMap<List<Object>, k>();
    private long x = Long.MIN_VALUE;
    private final Map<LivingEntity, Vec3d[]> U = new IdentityHashMap<LivingEntity, Vec3d[]>();
    private a g;
    private long Z;
    private final SlothRotation I = new SlothRotation();
    private boolean v;
    private final SilentAim K = new SilentAim();
    private BlockPos T;
    private LivingEntity dE;
    private Object m;
    private Object B;
    private int c;
    private Object h;
    private LivingEntity J;
    private long a;
    private long P;
    private final CrystalAim W = new CrystalAim();
    private final d H = new d();
    private final s4 S = new s4();
    public static final int t = 8;

    public static double D(double d2, double d3, double d4) {
        double d5 = d4 > 0.0 && d2 <= d4 ? Math.min(d3, 1.5) : d3;
        return Math.min(d5, d2);
    }

    public static boolean z(String string, double d2, boolean bl, double d3, boolean bl2, double d4) {
        if (Double.isNaN(d2)) {
            return true;
        }
        if (bl) {
            return false;
        }
        return switch (string) {
            case "Lethal" -> bl2;
            case "Damage" -> false;
            default -> bl2 || d3 >= d2 + d4;
        };
    }

    public static l C(d.w w10, boolean bl, boolean bl2, int n2, int n3, double d2, double d3, double d4, double d5, boolean bl3) {
        if (w10 == d.w.W) {
            return !bl && bl3 && d2 > 0.0 && d3 >= d5 ? com.blacklist.loader.features.combat.s2.l.y : com.blacklist.loader.features.combat.s2.l.x;
        }
        if (w10 == d.w.p) {
            return bl3 && n2 >= n3 && d2 > 0.0 && d3 >= d5 ? com.blacklist.loader.features.combat.s2.l.y : com.blacklist.loader.features.combat.s2.l.x;
        }
        if (bl2 && bl3 && n2 >= n3 + 2 && d3 >= d5 && d3 >= d4 + Math.max(1.5, d4 / 2.0)) {
            return com.blacklist.loader.features.combat.s2.l.Y;
        }
        return d4 >= d5 ? com.blacklist.loader.features.combat.s2.l.i : com.blacklist.loader.features.combat.s2.l.x;
    }

    public static int W(double[] dArray) {
        int n2 = 0;
        for (int i2 = 1; i2 < dArray.length; ++i2) {
            if (!(dArray[i2] / (double)(10 + i2) > dArray[n2] / (double)(10 + n2))) continue;
            n2 = i2;
        }
        return n2 > 0 && dArray[n2] >= dArray[0] + 1.5 ? n2 : 0;
    }

    public CameraReturn returnTurn() {
        return this.K;
    }

    public void reset(CrystalPlanner.Host host) {
        this.zV = host;
        this.S.clear();
        this.u();
        this.t();
        this.T = null;
        this.dE = null;
        this.P = 0L;
        this.C = 0L;
        this.H.clear();
        this.j.clear();
        this.U.clear();
        this.g = null;
        this.Z = 0L;
        this.I.reset();
        this.M.clear();
        this.z();
    }

    public void forget() {
        if (this.zV != null) {
            this.reset(this.zV);
        }
    }

    public void dTapChanged(CrystalPlanner.Host host) {
        this.zV = host;
        this.H.clear();
        this.M.clear();
        this.u();
    }

    public void launchHitChanged(CrystalPlanner.Host host) {
        this.zV = host;
        this.g = null;
        this.u();
    }

    public void killPauseOff() {
        this.P = 0L;
    }

    public void rotationChanged(CrystalPlanner.Host host) {
        this.zV = host;
        this.u();
        this.t();
    }

    private void t() {
        this.B = null;
        this.m = null;
        CameraState.release((CameraState.Owner)CameraState.Owner.AUTOCRYSTAL);
    }

    public boolean holdsView(CrystalPlanner.Host host, ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld) {
        if (this.m != clientPlayerEntity || this.B != clientWorld || clientPlayerEntity.age < this.c) {
            return false;
        }
        int n2 = clientPlayerEntity.age - this.c;
        return n2 <= 1 || (this.S.a() || this.S.f()) && (double)n2 <= host.responseTimeout();
    }

    private boolean G(LivingEntity livingEntity) {
        return livingEntity.isAlive() && !livingEntity.isRemoved() && this.D(livingEntity);
    }

    private boolean D(LivingEntity livingEntity) {
        if (livingEntity == this.L.player || livingEntity.isSpectator() || livingEntity.getEntityWorld() != this.L.world || (double)this.L.player.distanceTo(livingEntity) > this.zV.targetRange() || this.L.player.isTeammate(livingEntity)) {
            return false;
        }
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (!this.zV.players() || playerEntity.getAbilities().invulnerable) {
                return false;
            }
            MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
            return middleClickFriend == null || !middleClickFriend.isFriend(playerEntity.getName().getString());
        }
        return this.zV.mobs() && livingEntity instanceof Monster;
    }

    private w m(Vec3d vec3d, List<LivingEntity> list) {
        return this.f(vec3d, list, null, null, com.blacklist.loader.features.combat.s2.z.R, false);
    }

    private static double M(LivingEntity livingEntity) {
        return livingEntity.getHealth() + livingEntity.getAbsorptionAmount();
    }

    private double X(LivingEntity livingEntity) {
        return s2.D(s2.M(livingEntity), this.zV.minDamage(), this.zV.facePlaceHealth());
    }

    private Vec3d[] S(LivingEntity livingEntity) {
        return this.U(livingEntity).x();
    }

    private m U(LivingEntity livingEntity2) {
        return this.j.computeIfAbsent(livingEntity2, livingEntity -> {
            boolean bl;
            double d2 = livingEntity.getX() - livingEntity.lastX;
            double d3 = livingEntity.getY() - livingEntity.lastY;
            double d4 = livingEntity.getZ() - livingEntity.lastZ;
            boolean bl2 = bl = !livingEntity.isOnGround();
            if (d2 * d2 + d4 * d4 > 1.0 || Math.abs(d3) > 4.0) {
                return this.X((LivingEntity)livingEntity, Vec3d.ZERO, Vec3d.ZERO, false);
            }
            return this.X((LivingEntity)livingEntity, Vec3d.ZERO, new Vec3d(d2, bl ? d3 : 0.0, d4), bl);
        });
    }

    private m X(LivingEntity livingEntity, Vec3d vec3d, Vec3d vec3d2, boolean bl) {
        Vec3d[] Vec3dArray = new Vec3d[25];
        Vec3d[] Vec3dArray2 = new Vec3d[25];
        Vec3dArray[0] = vec3d;
        Vec3dArray2[0] = vec3d2;
        double d2 = vec3d2.x;
        double d3 = vec3d2.y;
        double d4 = vec3d2.z;
        Vec3d vec3d3 = vec3d;
        Box box = livingEntity.getBoundingBox();
        for (int i2 = 1; i2 <= 24; ++i2) {
            Vec3d vec3d4 = vec3d3.add(d2, d3, d4);
            if (d2 == 0.0 && d3 == 0.0 && d4 == 0.0) {
                vec3d4 = vec3d3;
            } else if (!this.L.world.isSpaceEmpty(livingEntity, box.offset(vec3d4))) {
                Vec3d vec3d5 = vec3d3.add(d2, 0.0, d4);
                vec3d4 = d3 != 0.0 && this.L.world.isSpaceEmpty(livingEntity, box.offset(vec3d5)) ? vec3d5 : vec3d3;
                d3 = 0.0;
                if (vec3d4 == vec3d3) {
                    d4 = 0.0;
                    d2 = 0.0;
                }
            } else if (bl) {
                d3 = r.a(d3);
                d2 *= 0.91;
                d4 *= 0.91;
            }
            Vec3dArray[i2] = vec3d3 = vec3d4;
            Vec3dArray2[i2] = new Vec3d(d2, d3, d4);
        }
        return new m(Vec3dArray, Vec3dArray2);
    }

    private int S() {
        return Math.clamp((long)(this.m() + 1), 0, 12);
    }

    private Vec3d[] O(LivingEntity livingEntity, Vec3d vec3d, int n2) {
        m m10 = this.U(livingEntity);
        Vec3d vec3d2 = m10.x()[n2];
        double d2 = sw.j(vec3d, livingEntity, null, vec3d2);
        Vec3d vec3d3 = u.J(livingEntity.getEntityPos().add(vec3d2), livingEntity.getStandingEyeHeight(), vec3d, 6.0, d2, this.A(livingEntity));
        return this.X(livingEntity, vec3d2, m10.O()[n2].add(vec3d3), !livingEntity.isOnGround() || vec3d3.y > 0.0).x();
    }

    private double A(LivingEntity livingEntity) {
        double d2 = livingEntity.getAttributeValue(EntityAttributes.EXPLOSION_KNOCKBACK_RESISTANCE);
        double d3 = 0.0;
        try {
            RegistryEntry.Reference reference = this.L.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.BLAST_PROTECTION);
            for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                d3 += (double)livingEntity.getEquippedStack(equipmentSlot).getEnchantments().getLevel(reference) * 0.15;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return Math.clamp(Math.max(d2, d3), 0.0, 1.0);
    }

    private int X() {
        return Math.max(Math.max(1, this.zV.breakDelay()), 2 * this.m() + 2);
    }

    private boolean h() {
        return this.zV.dTap() && this.zV.chainCrystals();
    }

    private static boolean k(LivingEntity livingEntity, Vec3d vec3d, Vec3d[] Vec3dArray, int n2) {
        Box box = new Box(BlockPos.ofFloored(vec3d)).stretch(0.0, 1.0, 0.0);
        for (int i2 = 1; i2 <= Math.clamp((long)n2, 1, 24); ++i2) {
            if (livingEntity.getBoundingBox().offset(Vec3dArray[i2]).intersects(box)) continue;
            return true;
        }
        return false;
    }

    private int R() {
        int n2 = (int)this.zV.responseTimeout();
        return this.h() ? Math.min(n2, this.m() + 3) : n2;
    }

    private boolean d(Vec3d vec3d) {
        return !this.zV.antiSelf() || sw.C(sw.L(this.L.player, vec3d, null), this.zV.maxSelf(), this.L.player.getHealth() + this.L.player.getAbsorptionAmount());
    }

    private LivingEntity y(List<LivingEntity> list) {
        return this.dE != null && list.contains(this.dE) ? this.dE : (list.isEmpty() ? null : list.get(0));
    }

    private k e(Vec3d vec3d, LivingEntity livingEntity, long l5) {
        List<LivingEntity> list;
        if (livingEntity == null || !this.h()) {
            return null;
        }
        if (this.x != l5) {
            this.M.clear();
            this.x = l5;
        }
        if (this.M.containsKey(list = List.of(vec3d, livingEntity))) {
            return this.M.get(list);
        }
        k k2 = this.D(vec3d, livingEntity, l5);
        this.M.put(list, k2);
        return k2;
    }

    private k D(Vec3d vec3d, LivingEntity livingEntity, long l5) {
        l l9;
        Object[] objectArray;
        if (!this.G(livingEntity) || livingEntity.getEntityPos().distanceTo(vec3d) > 12.0 || !this.d(vec3d)) {
            return null;
        }
        int n2 = this.S();
        d.w w10 = this.H.E(livingEntity.getId(), l5, this.P(), this.e());
        int n3 = (int)this.H.g(livingEntity.getId(), l5, this.P(), this.e());
        int n4 = this.X();
        Vec3d[] Vec3dArray = this.S(livingEntity);
        double d2 = Double.NaN;
        double d3 = Double.NaN;
        double d4 = Double.NaN;
        boolean bl = false;
        if (w10 == d.w.W && !livingEntity.isOnGround()) {
            int n5;
            double[] damageByTick = new double[9];
            for (n5 = 0; n5 <= 8; ++n5) {
                damageByTick[n5] = sw.A(livingEntity, vec3d, null, Vec3dArray[Math.clamp((long)(n2 + n5), 0, 24)]);
            }
            n5 = s2.W(damageByTick);
            if (n5 > 0 && damageByTick[n5] >= this.X(livingEntity)) {
                return new k(com.blacklist.loader.features.combat.s2.l.i, livingEntity, damageByTick[n5], damageByTick[n5], damageByTick[n5]);
            }
        }
        if (w10 == d.w.C) {
            d4 = sw.A(livingEntity, vec3d, null, Vec3dArray[Math.clamp((long)(n2 + n3), 0, 24)]);
            if (this.zV.liftCrystals() && n3 >= n4 + 2 && (bl = s2.k(livingEntity, vec3d, (Vec3d[])(objectArray = (Object[])this.O(livingEntity, vec3d, n2)), n3 - n4))) {
                d3 = sw.A(livingEntity, vec3d, null, (Vec3d)objectArray[Math.clamp((long)n3, 1, 24)]);
            }
        } else {
            Vec3d[] Vec3dArray2;
            int n6 = w10 == d.w.p ? n3 : 10 + this.e();
            d2 = sw.A(livingEntity, vec3d, null, Vec3dArray[n2]);
            if (d2 > 0.0 && n6 >= n4 && (bl = s2.k(livingEntity, vec3d, Vec3dArray2 = this.O(livingEntity, vec3d, n2), n6 - n4))) {
                d3 = sw.A(livingEntity, vec3d, null, Vec3dArray2[Math.clamp((long)n6, 1, 24)]);
            }
        }
        if ((l9 = s2.C(w10, this.u(livingEntity, l5), this.zV.liftCrystals(), n3, n4, d2, d3, d4, this.X(livingEntity), bl)) == com.blacklist.loader.features.combat.s2.l.x) {
            return null;
        }
        if (l9 == com.blacklist.loader.features.combat.s2.l.y) {
            return new k(l9, livingEntity, d2, d3, d2 + d3);
        }
        if (l9 == com.blacklist.loader.features.combat.s2.l.Y) {
            return new k(l9, livingEntity, 0.0, d3, d3 - d4);
        }
        return new k(l9, livingEntity, d4, d4, d4);
    }

    private Vec3d R(LivingEntity livingEntity) {
        return this.S(livingEntity)[Math.clamp((long)this.zV.predictTicks(), 0, 12)];
    }

    private Vec3d d(LivingEntity livingEntity) {
        return livingEntity.isOnGround() ? Vec3d.ZERO : this.S(livingEntity)[Math.clamp((long)(this.m() + 1), 0, 12)];
    }

    private int m() {
        if (this.L.getNetworkHandler() == null) {
            return 0;
        }
        PlayerListEntry playerListEntry = this.L.getNetworkHandler().getPlayerListEntry(this.L.player.getUuid());
        return playerListEntry == null ? 0 : Math.clamp((long)((playerListEntry.getLatency() + 49) / 50), 0, 10);
    }

    private boolean h(LivingEntity livingEntity, long l5) {
        return this.zV.launchHit() && this.zV.breakCrystals() && livingEntity.isOnGround() && this.R(livingEntity, l5) == d.w.W && InteractionController.distance((Entity)livingEntity) <= this.F() + 0.5;
    }

    private Vec3d[] N(LivingEntity livingEntity2) {
        return this.U.computeIfAbsent(livingEntity2, livingEntity -> {
            Object object;
            Vec3d[] Vec3dArray;
            double d2;
            double d3 = livingEntity.getX() - this.L.player.getX();
            double d4 = Math.hypot(d3, d2 = livingEntity.getZ() - this.L.player.getZ());
            if (d4 < 1.0E-4) {
                d3 = 0.0;
                d2 = 1.0;
                d4 = 1.0;
            }
            double[] dArray = r.q(s2.O(livingEntity), this.E());
            Vec3d[] Vec3dArray2 = r.o(dArray[0], dArray[1], d3 / d4, d2 / d4);
            int n2 = 0;
            if (livingEntity instanceof PlayerEntity) {
                Vec3dArray = (Vec3d[])livingEntity;
                if (this.L.getNetworkHandler() != null && (object = this.L.getNetworkHandler().getPlayerListEntry(Vec3dArray.getUuid())) != null) {
                    n2 = Math.clamp((long)(((PlayerListEntry)object).getLatency() / 50), 0, 4);
                }
            }
            Vec3dArray = new Vec3d[Vec3dArray2.length];
            object = Vec3d.ZERO;
            for (int i2 = 0; i2 < Vec3dArray2.length; ++i2) {
                Vec3d vec3d = Vec3dArray2[Math.max(0, i2 - n2)];
                if (this.L.world.isSpaceEmpty((Entity)livingEntity, livingEntity.getBoundingBox().offset(vec3d))) {
                    object = vec3d;
                }
                Vec3dArray[i2] = object;
            }
            return Vec3dArray;
        });
    }

    private static double O(LivingEntity livingEntity) {
        double d2 = livingEntity.getAttributeValue(EntityAttributes.KNOCKBACK_RESISTANCE);
        double d3 = 0.0;
        for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            AttributeModifiersComponent attributeModifiersComponent = livingEntity.getEquippedStack(equipmentSlot).get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attributeModifiersComponent == null) continue;
            for (AttributeModifiersComponent.Entry entry : attributeModifiersComponent.modifiers()) {
                if (!entry.attribute().equals(EntityAttributes.KNOCKBACK_RESISTANCE) || entry.modifier().operation() != EntityAttributeModifier.Operation.ADD_VALUE) continue;
                d3 += entry.modifier().value();
            }
        }
        return Math.clamp(Math.max(d2, d3), 0.0, 1.0);
    }

    private double E() {
        int n2;
        try {
            RegistryEntry.Reference reference = this.L.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.KNOCKBACK);
            n2 = this.L.player.getMainHandStack().getEnchantments().getLevel(reference);
        }
        catch (RuntimeException runtimeException) {
            n2 = 0;
        }
        return n2 + (this.L.player.isSprinting() ? 1 : 0);
    }

    private double[] m(LivingEntity livingEntity, Vec3d vec3d, BlockPos blockPos) {
        Vec3d[] Vec3dArray = this.N(livingEntity);
        double d2 = 0.0;
        for (int i2 = 2; i2 <= 9; ++i2) {
            d2 = Math.max(d2, Vec3dArray[i2].y);
        }
        double d3 = 0.0;
        int n2 = -1;
        for (int i3 = 2; i3 <= 9; ++i3) {
            double d4;
            if (Vec3dArray[i3].y < d2 * 0.8 - 1.0E-6 || !this.G(livingEntity.getBoundingBox().offset(Vec3dArray[i3]), vec3d) || !((d4 = (double)sw.A(livingEntity, vec3d, blockPos, Vec3dArray[i3])) > d3)) continue;
            d3 = d4;
            n2 = i3;
        }
        return new double[]{d3, n2};
    }

    private boolean G(Box box, Vec3d vec3d) {
        Vec3d vec3d2 = this.L.player.getEyePos();
        Vec3d vec3d3 = vec3d.add(0.0, 1.0, 0.0);
        double d2 = this.F();
        for (Vec3d vec3d4 : new Vec3d[]{vec3d3, vec3d3.add(0.0, 0.8, 0.0), vec3d3.add(0.8, 0.0, 0.0), vec3d3.add(-0.8, 0.0, 0.0), vec3d3.add(0.0, 0.0, 0.8), vec3d3.add(0.0, 0.0, -0.8)}) {
            if (!(vec3d2.distanceTo(vec3d4) <= d2) || InteractionGeometry.occludes((Vec3d)vec3d2, (Vec3d)vec3d4, (Box)box)) continue;
            return true;
        }
        return false;
    }

    private w f(Vec3d vec3d, List<LivingEntity> list, t t2, BlockPos blockPos, z z2, boolean bl) {
        double d2 = sw.L(this.L.player, vec3d, blockPos);
        if (this.zV.antiSelf() && !sw.C(d2, this.zV.maxSelf(), this.L.player.getHealth() + this.L.player.getAbsorptionAmount())) {
            if (t2 != null) {
                ++t2.T;
                t2.g = Math.min(t2.g, d2);
            }
            return null;
        }
        long l5 = this.L.world.getTime();
        Object object = null;
        for (LivingEntity livingEntity : list) {
            double[] object2;
            if (!this.G(livingEntity)) continue;
            double d3 = sw.A(livingEntity, vec3d, blockPos, z2 == com.blacklist.loader.features.combat.s2.z.z ? this.R(livingEntity) : this.d(livingEntity));
            int n2 = -1;
            if ((d3 < this.X(livingEntity) || bl && d3 < s2.M(livingEntity)) && this.h(livingEntity, l5) && livingEntity.getEntityPos().distanceTo(vec3d) <= 4.0 && (object2 = this.m(livingEntity, vec3d, blockPos))[0] > d3) {
                d3 = object2[0];
                n2 = (int)object2[1];
            }
            if (d3 <= 0.0 || d3 < this.X(livingEntity)) {
                if (t2 == null) continue;
                t2.S = Math.max(t2.S, d3);
                continue;
            }
            if (bl && d3 < s2.M(livingEntity)) {
                if (t2 == null || !Double.isNaN(t2.i) && !(d3 - s2.M(livingEntity) > t2.j - t2.i)) continue;
                t2.j = d3;
                t2.i = s2.M(livingEntity);
                continue;
            }
            object2 = new w(livingEntity, d3, d2, d3 >= s2.M(livingEntity), n2);
            if (object != null) {
                double d4 = ((w)object2).m();
                double d5 = ((w)object).m();
                double d6 = ((w)object2).q() >= 0 && ((w)object).q() < 0 ? 0.5 : 0.0;
                if (!(d4 > d5 + d6)) continue;
            }
            object = object2;
        }
        return object;
    }

    private Optional<Vec3d> h(EndCrystalEntity endCrystalEntity, Vec3d vec3d) {
        return InteractionController.reachablePoint((Entity)endCrystalEntity, (double)this.F(), (Vec3d)(vec3d == null ? endCrystalEntity.getBoundingBox().getCenter() : vec3d), (Vec3d)vec3d);
    }

    public void tick(CrystalPlanner.Host host) {
        Object object;
        Object object2;
        Object object3;
        Object object4;
        this.zV = host;
        this.j.clear();
        this.U.clear();
        if (!host.ready()) {
            this.u();
            host.status("Paused: held-use optimizer, screen, focus, camera, item use or weakness");
            return;
        }
        long l5 = this.L.world.getTime();
        if (l5 < this.P) {
            this.u();
            host.status(String.format(Locale.ROOT, "Paused after kill: %.1f s left", (double)(this.P - l5) / 20.0));
            return;
        }
        this.S.z(l5, n2 -> this.L.world.getEntityById(n2) != null, blockPos -> !this.L.world.getOtherEntities(null, new Box(blockPos.up()).stretch(0.0, 1.0, 0.0), entity -> entity instanceof EndCrystalEntity).isEmpty());
        if (this.S.a() || this.S.f()) {
            host.highlight(this.T);
            if (this.dE != null && this.G(this.dE)) {
                host.engage(this.dE);
            }
        } else {
            this.T = null;
        }
        if (this.Y != null && this.Y.J() == null && (double)(l5 - this.Y.V()) < host.scanInterval() && this.F(this.Y)) {
            this.U(this.Y, l5);
            return;
        }
        this.Y = null;
        ArrayList<LivingEntity> arrayList = new ArrayList<LivingEntity>();
        Iterator<Entity> iterator = this.L.world.getEntities().iterator();
        while (iterator.hasNext()) {
            object4 = iterator.next();
            if (!(object4 instanceof LivingEntity) || !this.G((LivingEntity)(object3 = (LivingEntity)object4))) continue;
            arrayList.add((LivingEntity)object3);
        }
        arrayList.sort(Comparator.comparingDouble(this.L.player::squaredDistanceTo));
        if (arrayList.size() > 8) {
            arrayList = new ArrayList(arrayList.subList(0, 8));
        }
        if (arrayList.isEmpty()) {
            host.status("No target (enable Mobs to test on hostile mobs)");
            return;
        }
        if (host.dTap()) {
            this.H.R(l5);
        }
        if (this.R != null && l5 - this.k > 20L) {
            this.z();
        }
        if (!(this.g == null || l5 <= this.g.A() + 6L && this.g.o().isAlive() && !this.g.o().isRemoved() && this.G(this.g.N()))) {
            this.g = null;
        }
        Iterator<Entity> iterator2 = iterator = this.h() ? this.y(arrayList) : null;
        if (host.breakCrystals() && !host.weaknessBlocksAttack()) {
            object4 = null;
            object3 = null;
            object2 = null;
            v v2 = null;
            object = null;
            double d2 = Double.NEGATIVE_INFINITY;
            double d3 = Double.NEGATIVE_INFINITY;
            double d4 = Double.NEGATIVE_INFINITY;
            long l9 = Long.MAX_VALUE;
            Iterator object5 = this.L.world.getEntities().iterator();
            while (object5.hasNext()) {
                Optional<Vec3d> optional;
                Optional<Vec3d> optional2;
                Optional<Vec3d> optional3;
                Object object6;
                Entity entity = object5.next();
                if (!(entity instanceof EndCrystalEntity)) continue;
                EndCrystalEntity endCrystalEntity = (EndCrystalEntity)entity;
                if (!this.S.y(l5, entity.getId()) || InteractionController.distance((Entity)entity) > this.F()) continue;
                if (this.g != null && endCrystalEntity == this.g.o()) {
                    object6 = this.h(endCrystalEntity, null);
                    long l10 = this.g.A() - l5;
                    optional3 = this.m(entity.getEntityPos(), arrayList);
                    optional2 = ((Optional)object6).isEmpty() ? "Hit crystal: waiting for a clear hit on the crystal" : (l10 > 0L ? String.format(Locale.ROOT, "Hit crystal: crystal goes off in %d ticks", l10) : null);
                    object4 = new v(null, endCrystalEntity, this.g.N(), l5, ((Optional)object6).orElse(endCrystalEntity.getBoundingBox().getCenter()), null, -1, (String)((Object)optional2), optional3 == null ? 0.0 : ((w)((Object)optional3)).N());
                    continue;
                }
                object6 = this.m(entity.getEntityPos(), arrayList);
                k k2 = this.e(entity.getEntityPos(), (LivingEntity)((Object)iterator), l5);
                if (k2 != null && k2.g() != com.blacklist.loader.features.combat.s2.l.i && (object6 == null || ((w)object6).q() >= 0 && !this.u(((w)object6).target(), l5) || this.R(((w)object6).target(), l5) == d.w.C)) {
                    Optional<Vec3d> optional4 = this.h(endCrystalEntity, null);
                    if (!optional4.isPresent() || !(k2.N() > d4)) continue;
                    d4 = k2.N();
                    object2 = new v(null, endCrystalEntity, k2.B(), l5, optional4.get(), null, -1, null, k2.k(), k2);
                    continue;
                }
                if (k2 != null && k2.g() == com.blacklist.loader.features.combat.s2.l.i && this.R(k2.B(), l5) == d.w.W) {
                    Optional<Object> optional5 = object == null ? this.h(endCrystalEntity, null) : Optional.empty();
                    if (!optional5.isPresent()) continue;
                    object = new v(null, endCrystalEntity, k2.B(), l5, (Vec3d)optional5.get(), null, -1, null, k2.k(), k2);
                    l9 = 0L;
                    continue;
                }
                if (object6 == null) {
                    long l11;
                    if (k2 == null || k2.g() != com.blacklist.loader.features.combat.s2.l.i || !(optional2 = (l11 = this.H.g(k2.B().getId(), l5, this.P(), this.e())) < l9 ? this.h(endCrystalEntity, null) : Optional.empty()).isPresent()) continue;
                    object = new v(null, endCrystalEntity, k2.B(), l5, optional2.get(), null, -1, null, k2.k(), k2);
                    l9 = l11;
                    continue;
                }
                if (((w)object6).q() >= 0) {
                    Optional optional6;
                    Optional optional7 = optional6 = this.u(((w)object6).target(), l5) ? InteractionController.reachablePoint((Entity)((w)object6).target(), (double)this.F(), (Vec3d)((w)object6).target().getBoundingBox().getCenter(), null) : Optional.empty();
                    if (optional6.isPresent()) {
                        if (!(((w)object6).m() > d3)) continue;
                        d3 = ((w)object6).m();
                        v2 = new v(null, endCrystalEntity, ((w)object6).target(), l5, (Vec3d)optional6.get(), null, ((w)object6).q(), null, ((w)object6).N());
                        continue;
                    }
                    optional3 = this.h(endCrystalEntity, null);
                    if (!optional3.isPresent() || object != null || !(InteractionController.distance((Entity)((w)object6).target()) <= this.F()) || !((w)object6).target().isOnGround()) continue;
                    object = new v(null, endCrystalEntity, ((w)object6).target(), l5, (Vec3d)optional3.get(), null, -1, this.b(((w)object6).target()), ((w)object6).N());
                    continue;
                }
                if (this.R(((w)object6).target(), l5) == d.w.C) {
                    long l12 = this.H.g(((w)object6).target().getId(), l5, this.P(), this.e());
                    if (l12 >= l9 || (optional2 = this.h(endCrystalEntity, null)).isEmpty()) continue;
                    object = new v(null, endCrystalEntity, ((w)object6).target(), l5, optional2.get(), null, ((w)object6).N());
                    l9 = l12;
                    continue;
                }
                if (((w)object6).m() <= d2 || (optional = this.h(endCrystalEntity, null)).isEmpty()) continue;
                d2 = ((w)object6).m();
                object3 = new v(null, endCrystalEntity, ((w)object6).target(), l5, optional.get(), null, ((w)object6).N());
            }
            if (object3 != null && object4 == null && (object5 = this.D((v)object3, l5)) != null) {
                object3 = object5;
            }
            Object object7 = object4 != null ? object4 : (object3 != null ? object3 : (object2 != null ? object2 : (object5 = v2 != null ? v2 : object)));
            if (object5 != null) {
                this.Y = object5;
                this.U(this.Y, l5);
                return;
            }
        }
        if (this.S.f()) {
            host.status("Waiting for crystal removal");
            return;
        }
        if (!host.place()) {
            host.status("No suitable crystal to break");
            return;
        }
        if (this.S.a()) {
            host.status("Waiting for crystal spawn");
            return;
        }
        if (!this.S.e(l5)) {
            host.status("Placement cooldown");
            return;
        }
        if (this.I() == -1) {
            host.status("No crystals in hands or hotbar");
            return;
        }
        object4 = null;
        object3 = null;
        object2 = new t();
        int n3 = (int)Math.ceil(this.L());
        object = BlockPos.ofFloored(this.L.player.getEyePos());
        for (BlockPos blockPos2 : BlockPos.iterate(((BlockPos)object).add(-n3, -n3, -n3), ((BlockPos)object).add(n3, n3, n3))) {
            BlockPos blockPos3 = blockPos2.toImmutable();
            BlockHitResult blockHitResult = this.I(blockPos3, null);
            if (blockHitResult == null) continue;
            ++((t)object2).K;
            w w10 = this.f(Vec3d.ofBottomCenter(blockPos3.up()), arrayList, (t)object2, null, com.blacklist.loader.features.combat.s2.z.z, false);
            if (w10 == null || object3 != null && !(w10.m() > ((w)object3).m())) continue;
            object4 = blockHitResult;
            object3 = w10;
        }
        if (host.placeObsidian() && (object3 == null || !((w)object3).e() && !host.obsidianMode().equals("Damage"))) {
            v v3 = this.W(arrayList, (w)object3, l5, (t)object2);
            if (v3 != null) {
                this.Y = v3;
                this.U(this.Y, l5);
                return;
            }
            if (object4 == null) {
                host.status(this.p);
                return;
            }
        }
        if (object4 == null) {
            host.status(this.V((t)object2));
            return;
        }
        this.Y = new v(((BlockHitResult)object4).getBlockPos(), null, ((w)object3).target(), l5, ((HitResult)object4).getPos(), null, ((w)object3).q(), null, ((w)object3).N());
        this.U(this.Y, l5);
    }

    private String b(LivingEntity livingEntity) {
        if (!livingEntity.isOnGround()) {
            return "Hit crystal: waiting for the target to land";
        }
        if (InteractionController.distance((Entity)livingEntity) > this.F()) {
            return "Hit crystal: waiting for the target in hit reach";
        }
        if (!InteractionController.cooldownReady()) {
            return "Hit crystal: waiting for the attack charge";
        }
        return "Hit crystal: waiting for a clear hit";
    }

    /*
     * WARNING - void declaration
     */
    private v W(List<LivingEntity> list, w w10, long l5, t t2) {
        w var16_15;
        Object object;
        double d2;
        boolean bl = this.zV.obsidianMode().equals("Lethal");
        double d3 = d2 = w10 == null ? Double.NaN : w10.N();
        if (l5 < this.C) {
            this.p = "Waiting for a crystal on the new obsidian";
            return null;
        }
        if (PlacementControl.slot((Item)Items.OBSIDIAN, (boolean)this.zV.autoSwitch()) == -1) {
            this.p = this.V(t2) + "; no obsidian in hands or hotbar";
            return null;
        }
        Vec3d vec3d = this.L.player.getEyePos();
        double d4 = this.L();
        int n2 = (int)Math.ceil(d4);
        BlockPos blockPos = BlockPos.ofFloored(vec3d);
        ArrayList<e> arrayList = new ArrayList<e>();
        for (BlockPos object22 : BlockPos.iterate(blockPos.add(-n2, -n2, -n2), blockPos.add(n2, n2, n2))) {
            if (!this.q(object22, vec3d, d4)) continue;
            object = Vec3d.ofBottomCenter(object22.up());
            double d5 = Double.MAX_VALUE;
            for (LivingEntity livingEntity : list) {
                double d6;
                double d7 = livingEntity.getEntityPos().add(this.R(livingEntity)).distanceTo((Vec3d)object);
                if (this.h(livingEntity, l5)) {
                    for (int i2 = 2; i2 <= 9; ++i2) {
                        d7 = Math.min(d7, livingEntity.getEntityPos().add(this.N(livingEntity)[i2]).distanceTo((Vec3d)object));
                    }
                }
                double d8 = d6 = bl ? s2.M(livingEntity) : this.X(livingEntity);
                if (w10 != null && this.zV.obsidianMode().equals("Best")) {
                    d6 = Math.max(d6, Math.min(s2.M(livingEntity), d2 + this.zV.obsidianGain()));
                }
                if (!((double)sw.P(d7, 1.0) * 1.5 >= d6)) continue;
                d5 = Math.min(d5, d7);
            }
            if (!(d5 < Double.MAX_VALUE)) continue;
            arrayList.add(new e(object22.toImmutable(), d5));
        }
        arrayList.sort(Comparator.comparingDouble(e::h));
        t t3 = new t();
        var16_15 = null;
        object = null;
        BlockPos blockPos2 = null;
        int n3 = 0;
        for (e e2 : arrayList.subList(0, Math.min(96, arrayList.size()))) {
            BlockHitResult blockHitResult;
            if (n3 >= 24) break;
            BlockPos blockPos3 = e2.K();
            if (!this.b(blockPos3) || !this.r(blockPos3, vec3d, d4) || (blockHitResult = PlacementControl.placementHit((BlockPos)blockPos3, (Item)Items.OBSIDIAN, (double)d4, (boolean)true, (boolean)this.zV.autoSwitch())) == null) continue;
            ++t3.K;
            ++n3;
            w w11 = this.f(Vec3d.ofBottomCenter(blockPos3.up()), list, t3, blockPos3, com.blacklist.loader.features.combat.s2.z.z, bl);
            if (w11 == null || !s2.z(this.zV.obsidianMode(), d2, false, w11.N(), w11.e(), this.zV.obsidianGain()) || var16_15 != null && w11.m() <= var16_15.m()) continue;
            var16_15 = w11;
            object = blockHitResult;
            blockPos2 = blockPos3;
        }
        if (var16_15 == null) {
            this.p = this.f(t3, bl);
            return null;
        }
        return new v(blockPos2, null, var16_15.target(), l5, ((HitResult)object).getPos(), (BlockHitResult)object, var16_15.q(), null, var16_15.N());
    }

    private boolean q(BlockPos blockPos, Vec3d vec3d, double d2) {
        if (vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > (d2 + 1.0) * (d2 + 1.0) || !PlacementControl.replaceable((BlockPos)blockPos) || !this.L.world.isAir(blockPos.up())) {
            return false;
        }
        if (this.zV.breakCrystals() && InteractionGeometry.distance((Vec3d)vec3d, (Box)AutoCrystal.crystalBox((BlockPos)blockPos)) > this.F()) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (!PlacementControl.usableSupport((BlockPos)blockPos.offset(direction))) continue;
            return true;
        }
        return false;
    }

    private boolean b(BlockPos blockPos) {
        return this.L.world.getOtherEntities(null, new Box(blockPos).stretch(0.0, 2.0, 0.0)).isEmpty();
    }

    private boolean r(BlockPos blockPos, Vec3d vec3d, double d2) {
        List<Entity> list = this.L.world.getOtherEntities(this.L.player, new Box(vec3d, Vec3d.ofCenter(blockPos)).expand(1.0), entity -> entity.canHit() && !entity.isSpectator());
        for (Vec3d vec3d2 : AutoCrystal.aimPoints((BlockPos)blockPos, (Vec3d)vec3d)) {
            if (vec3d.squaredDistanceTo(vec3d2) > d2 * d2 || this.L.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.L.player)).getType() != HitResult.Type.MISS || !list.stream().noneMatch(entity -> InteractionGeometry.occludes((Vec3d)vec3d, (Vec3d)vec3d2, (Box)entity.getBoundingBox()))) continue;
            return true;
        }
        return false;
    }

    private BlockHitResult d(BlockHitResult blockHitResult, BlockPos blockPos, Vec3d vec3d) {
        BlockHitResult blockHitResult2 = PlacementControl.supportHit((BlockPos)blockHitResult.getBlockPos(), (Vec3d)vec3d, (double)this.L());
        if (blockHitResult2 == null || blockHitResult2.getSide() != blockHitResult.getSide() || !PlacementControl.usableSupport((BlockPos)blockHitResult2.getBlockPos())) {
            return null;
        }
        PlacementControl.NativePlacement nativePlacement = PlacementControl.nativePlacement((BlockHitResult)blockHitResult2, (Item)Items.OBSIDIAN, (boolean)this.zV.autoSwitch());
        return nativePlacement != null && nativePlacement.target().equals(blockPos) ? blockHitResult2 : null;
    }

    private String f(t t2, boolean bl) {
        if (t2.K == 0) {
            return "No reachable obsidian or bedrock base, or open spot to place one";
        }
        if (bl && !Double.isNaN(t2.i) && t2.T < t2.K) {
            return String.format(Locale.ROOT, "No lethal obsidian spot: best %.1f HP against %.1f HP health", t2.j, t2.i);
        }
        return this.V(t2);
    }

    public void entityEvent(CrystalPlanner.Host host, EntityStatusS2CPacket entityStatusS2CPacket) {
        LivingEntity livingEntity;
        this.zV = host;
        Entity entity = entityStatusS2CPacket.getEntity(this.L.world);
        if (!(entity instanceof LivingEntity) || !this.D(livingEntity = (LivingEntity)entity)) {
            return;
        }
        this.P = this.L.world.getTime() + Math.round(host.killPause() * 20.0);
        this.S.clear();
        this.u();
        this.t();
        this.T = null;
        this.dE = null;
        this.g = null;
        this.Z = 0L;
        host.status(String.format(Locale.ROOT, "Paused after kill: %.1f s left", host.killPause()));
        BlacklistLog.info((String)"AutoCrystal", (String)"{} died nearby; placing and breaking paused for {} s to protect drops", (Object[])new Object[]{livingEntity.getName().getString(), (int)host.killPause()});
    }

    private String V(t t2) {
        if (t2.K == 0) {
            return "No reachable obsidian or bedrock base";
        }
        if (t2.T == t2.K) {
            return String.format(Locale.ROOT, "Self damage too high: lowest %.1f HP, Max Self Damage %.1f", t2.g, this.zV.maxSelf());
        }
        return String.format(Locale.ROOT, "Target damage too low: best %.1f HP, Min Damage %.1f", t2.S, this.zV.minDamage());
    }

    private void u() {
        this.Y = null;
        this.h = null;
        this.J = null;
        this.W.clear();
        InteractionController.cancel((Module)this.zV.module());
    }

    private double L() {
        return Math.min(this.zV.range(), Math.min(this.zV.placeRange(), this.L.player.getBlockInteractionRange()));
    }

    private double F() {
        return Math.min(this.zV.range(), Math.min(this.zV.breakRange(), this.L.player.getEntityInteractionRange()));
    }

    private int P() {
        if (!this.zV.pingCompensation() || this.L.getNetworkHandler() == null) {
            return 0;
        }
        PlayerListEntry playerListEntry = this.L.getNetworkHandler().getPlayerListEntry(this.L.player.getUuid());
        return playerListEntry == null ? 0 : Math.clamp((long)(playerListEntry.getLatency() / 50), 0, 10);
    }

    private int e() {
        return this.zV.windowOffset();
    }

    private d.w R(LivingEntity livingEntity, long l5) {
        return this.zV.dTap() ? this.H.E(livingEntity.getId(), l5, this.P(), this.e()) : d.w.W;
    }

    private boolean l(v v2) {
        if (v2.J() != null) {
            return true;
        }
        if (v2.Q() == null || v2.X()) {
            return false;
        }
        long l5 = this.L.world.getTime();
        if (v2.F() != null) {
            return v2.F().g() == com.blacklist.loader.features.combat.s2.l.i;
        }
        if (this.g != null && v2.Q() == this.g.o()) {
            return l5 < this.g.A();
        }
        return this.R(v2.c(), l5) == d.w.C;
    }

    private boolean u(LivingEntity livingEntity, long l5) {
        return this.h(livingEntity, l5) && InteractionController.cooldownReady() && InteractionController.distance((Entity)livingEntity) <= this.F();
    }

    private v D(v v2, long l5) {
        if (!this.zV.dTap() || !this.u(v2.c(), l5)) {
            return null;
        }
        Optional optional = InteractionController.reachablePoint((Entity)v2.c(), (double)this.F(), (Vec3d)v2.c().getBoundingBox().getCenter(), null);
        if (optional.isEmpty()) {
            return null;
        }
        double[] dArray = this.m(v2.c(), v2.Q().getEntityPos(), null);
        boolean bl = dArray[1] >= 0.0 && dArray[0] > v2.K();
        return new v(null, v2.Q(), v2.c(), l5, (Vec3d)optional.get(), null, bl ? (int)dArray[1] : 1, null, bl ? dArray[0] : v2.K());
    }

    public void damage(EntityDamageS2CPacket entityDamageS2CPacket, long l5) {
        this.H.a(entityDamageS2CPacket.entityId(), l5, entityDamageS2CPacket.sourceType().isIn(DamageTypeTags.IS_EXPLOSION));
    }

    private boolean F(v v2) {
        if (!this.zV.ready() || !this.G(v2.c())) {
            return false;
        }
        long l5 = this.L.world.getTime();
        if (v2.Q() != null) {
            boolean bl;
            if (!this.zV.breakCrystals() || !v2.Q().isAlive() || v2.Q().isRemoved() || !this.S.y(l5, v2.Q().getId())) {
                return false;
            }
            if (v2.X()) {
                return !this.zV.weaknessBlocksAttack() && this.u(v2.c(), l5) && InteractionController.reachablePoint((Entity)v2.c(), (double)this.F(), (Vec3d)v2.U(), (Vec3d)v2.U()).isPresent();
            }
            boolean bl2 = bl = this.g != null && v2.Q() == this.g.o();
            if (bl && v2.J() != null) {
                return true;
            }
            if (this.h(v2.Q(), v2.U()).isEmpty()) {
                return false;
            }
            if (v2.F() != null) {
                k k2 = this.zV.weaknessBlocksAttack() ? null : this.e(v2.Q().getEntityPos(), v2.c(), l5);
                return k2 != null && k2.g() == v2.F().g();
            }
            if (v2.J() != null || bl) {
                return true;
            }
            return !this.zV.weaknessBlocksAttack() && this.m(v2.Q().getEntityPos(), List.of(v2.c())) != null;
        }
        if (v2.n() != null) {
            Vec3d vec3d = this.L.player.getEyePos();
            return this.zV.place() && this.zV.placeObsidian() && this.S.e(l5) && l5 >= this.C && this.I() != -1 && PlacementControl.slot((Item)Items.OBSIDIAN, (boolean)this.zV.autoSwitch()) != -1 && this.q(v2.y(), vec3d, this.L()) && this.b(v2.y()) && this.r(v2.y(), vec3d, this.L()) && this.d(v2.n(), v2.y(), v2.U().subtract(vec3d)) != null && this.f(Vec3d.ofBottomCenter(v2.y().up()), List.of(v2.c()), null, v2.y(), com.blacklist.loader.features.combat.s2.z.z, this.zV.obsidianMode().equals("Lethal")) != null;
        }
        return this.zV.place() && this.S.e(l5) && this.I() != -1 && this.I(v2.y(), v2.U()) != null && this.f(Vec3d.ofBottomCenter(v2.y().up()), List.of(v2.c()), null, null, com.blacklist.loader.features.combat.s2.z.z, false) != null;
    }

    private boolean B(v v2) {
        if (v2.n() != null) {
            return this.d(v2.n(), v2.y(), this.L.player.getRotationVector()) != null;
        }
        if (v2.X()) {
            return InteractionController.eligible((Entity)v2.c(), (double)this.F());
        }
        return v2.Q() != null ? InteractionController.eligible((Entity)v2.Q(), (double)this.F()) : InteractionController.blockHit((BlockPos)v2.y(), (double)this.L()) != null;
    }

    public void prepare(CrystalPlanner.Host host) {
        boolean bl;
        this.zV = host;
        long l5 = this.L.world.getTime();
        Module module = host.module();
        boolean bl2 = bl = this.Y != null && this.a == l5 && InteractionController.canAim((Module)module) && this.F(this.Y);
        if (!bl) {
            this.W.clear();
            this.v = false;
            if (host.visible() && this.Q(l5) && host.ready() && InteractionController.canAim((Module)module) && !RotationController.hasOwner()) {
                this.c(this.V(), this.dE, false);
            }
            return;
        }
        if (host.visible() && !this.c(this.Y.U(), this.Y.c(), true)) {
            this.W.clear();
            return;
        }
        this.v = this.B(this.Y);
        this.W.sample((long)this.L.player.age, this.v);
        boolean bl3 = this.W.ready((long)this.L.player.age, host.aimHold());
        host.status((String)(this.l(this.Y) ? this.z(this.Y) + (bl3 ? ", aimed" : ", aiming") : (bl3 ? "Aim ready" : (!host.visible() ? "Waiting for your crosshair" : (this.Y.n() != null ? "Aiming at obsidian spot" : (this.Y.X() ? "Aiming launch hit" : (this.Y.F() != null && this.Y.Q() != null ? (this.Y.F().g() == com.blacklist.loader.features.combat.s2.l.Y ? "Aiming lift crystal" : "Aiming chain crystal") : "Aiming at crystal action")))))));
    }

    private boolean Q(long l5) {
        return this.dE != null && l5 <= this.Z && this.G(this.dE);
    }

    private Vec3d V() {
        if (this.T != null && (this.S.a() || this.S.f())) {
            return AutoCrystal.crystalBox((BlockPos)this.T).getCenter();
        }
        Box box = this.dE.getBoundingBox();
        return new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * 0.35, box.getCenter().z);
    }

    private boolean c(Vec3d vec3d, LivingEntity livingEntity, boolean bl) {
        if (!CameraState.canAcquire((CameraState.Owner)CameraState.Owner.AUTOCRYSTAL)) {
            return false;
        }
        CameraState.acquire((CameraState.Owner)CameraState.Owner.AUTOCRYSTAL);
        this.m = this.L.player;
        this.B = this.L.world;
        this.c = this.L.player.age;
        AuraRotation auraRotation = new AuraRotation(this.L.player.getYaw(), this.L.player.getPitch());
        float[] fArray = RotationController.toward((Vec3d)this.L.player.getEyePos(), (Vec3d)vec3d);
        AuraRotation auraRotation2 = this.I.rotate(auraRotation, new AuraRotation(fArray[0], fArray[1]), livingEntity, bl, !bl || this.v);
        float[] fArray2 = CrystalAim.step((float)auraRotation.yaw, (float)auraRotation.pitch, (float)auraRotation2.yaw, (float)auraRotation2.pitch, (double)this.zV.turnSpeed());
        auraRotation2 = RotationMath.gcdStep((AuraRotation)auraRotation, (AuraRotation)new AuraRotation(fArray2[0], fArray2[1]));
        RotationController.request((RotationController.Owner)RotationController.Owner.AUTOCRYSTAL, (float)auraRotation2.yaw, (float)auraRotation2.pitch, (double)1.0);
        RotationController.commit();
        return true;
    }

    private boolean n(v v2) {
        return this.Y == v2 && this.a == this.L.world.getTime() && this.F(v2) && !this.l(v2) && this.W.ready((long)this.L.player.age, this.zV.aimHold()) && this.B(v2);
    }

    private void U(v v2, long l5) {
        Record record;
        BlockPos blockPos = v2.y() != null ? v2.y() : v2.Q().getBlockPos().down();
        this.zV.highlight(blockPos);
        this.zV.engage(v2.c());
        this.dE = v2.c();
        this.Z = l5 + 20L;
        this.a = l5;
        Record record2 = v2.n() != null ? new n(v2.y()) : (v2.X() ? new c(v2.c()) : (record = v2.Q() == null ? v2.y() : v2.Q()));
        if (!Objects.equals(this.h, record) || this.J != v2.c()) {
            this.W.clear();
        }
        this.h = record;
        this.J = v2.c();
        Module module = this.zV.module();
        if (this.l(v2)) {
            this.zV.status(this.z(v2));
        } else if (v2.X()) {
            InteractionController.requestTracked((Module)module, (Entity)v2.c(), (double)this.F(), (boolean)true, () -> this.n(v2), (int)1, () -> {
                long l52d = this.L.world.getTime();
                this.g = new a(v2.c(), v2.Q(), l52d, l52d + (long)Math.max(1, v2.i()));
                if (this.zV.dTap()) {
                    this.H.A(v2.c().getId(), l52d, this.P(), false);
                    this.J(v2.c(), l52d, 4);
                }
                this.T = blockPos;
                this.zV.status("Launch hit; crystal goes off in " + Math.max(1, v2.i()) + " ticks");
                BlacklistLog.info((String)"AutoCrystal", (String)"Launch hit on {}: crystal at {} goes off {} ticks later for about {} HP (sprint {}, knockback push {}, resistance {})", (Object[])new Object[]{v2.c().getName().getString(), blockPos.toShortString(), Math.max(1, v2.i()), s2.k(v2.K()), this.L.player.isSprinting(), this.E(), s2.k(s2.O(v2.c()))});
                this.u();
            }, string -> {
                if (this.n(v2)) {
                    this.zV.status("Waiting: " + string);
                }
            });
        } else if (v2.Q() != null) {
            InteractionController.requestTracked((Module)module, (Entity)v2.Q(), (double)this.F(), (boolean)false, () -> this.n(v2), (int)1, () -> {
                long l52d = this.L.world.getTime();
                this.S.c(l52d, v2.Q().getId(), this.zV.breakDelay(), this.R());
                Object object = "";
                if (this.g != null && v2.Q() == this.g.o()) {
                    object = ", " + (l52d - this.g.J()) + " ticks after the launch hit";
                    this.g = null;
                }
                if (this.zV.dTap()) {
                    object = (String)object + this.G(v2, l52d);
                }
                BlacklistLog.info((String)"AutoCrystal", (String)"Broke crystal at {}: about {} HP on {}{}; feet {} blocks above its base", (Object[])new Object[]{blockPos.toShortString(), s2.k(v2.K()), v2.c().getName().getString(), object, s2.k(v2.c().getY() - (double)blockPos.getY() - 1.0)});
                this.T = blockPos;
                this.zV.status("Waiting for crystal removal");
                this.u();
            }, string -> {
                if (this.n(v2)) {
                    this.zV.status("Waiting: " + string);
                }
            });
        } else if (v2.n() != null) {
            InteractionController.requestUse((Module)module, () -> this.M(v2), () -> this.n(v2));
        } else {
            InteractionController.requestUse((Module)module, () -> this.C(v2), () -> this.n(v2));
        }
    }

    private static String k(double d2) {
        return String.format(Locale.ROOT, "%.1f", d2);
    }

    private String G(v v2, long l5) {
        String string;
        LivingEntity livingEntity = v2.c();
        d.w w10 = this.H.E(livingEntity.getId(), l5, this.P(), this.e());
        String string2 = v2.F() == null ? "" : (string = String.format(Locale.ROOT, ", chain %s setting up about %s HP at the window end", v2.F().g() == com.blacklist.loader.features.combat.s2.l.Y ? "lift" : "opener", s2.k(v2.F().s())));
        if (v2.F() != null) {
            this.J(livingEntity, l5, v2.F().g() == com.blacklist.loader.features.combat.s2.l.Y ? 1 : 0);
        }
        if (w10 == d.w.p) {
            this.H.m(livingEntity.getId(), l5);
            if (v2.F() == null) {
                this.J(livingEntity, l5, 3);
            }
            return ", D-Tap first tap" + string;
        }
        if (w10 == d.w.C) {
            return ", inside the window" + string;
        }
        this.H.A(livingEntity.getId(), l5, this.P(), true);
        if (v2.F() == null) {
            this.J(livingEntity, l5, 2);
        }
        return ", outside any window" + string;
    }

    private void J(LivingEntity livingEntity, long l5, int n2) {
        if (!this.zV.dTap()) {
            return;
        }
        if (livingEntity != this.R) {
            this.z();
            this.R = livingEntity;
            this.s = l5;
        }
        this.k = l5;
        if (n2 == 0) {
            ++this.Q;
        } else if (n2 == 1) {
            ++this.X;
        } else if (n2 == 2) {
            ++this.y;
        } else if (n2 == 3) {
            ++this.lV;
        } else {
            ++this.O;
        }
    }

    private void z() {
        if (this.R != null && this.Q + this.X + this.y + this.lV > 1) {
            BlacklistLog.info((String)"AutoCrystal", (String)"D-Tap chain on {} over {} ticks: {} full crystals, {} first taps, {} openers, {} lifts, {} launch hits", (Object[])new Object[]{this.R.getName().getString(), this.k - this.s, this.y, this.lV, this.Q, this.X, this.O});
        }
        this.R = null;
        this.O = 0;
        this.lV = 0;
        this.y = 0;
        this.X = 0;
        this.Q = 0;
    }

    private String z(v v2) {
        if (v2.J() != null) {
            return v2.J();
        }
        if (this.g != null && v2.Q() == this.g.o()) {
            return String.format(Locale.ROOT, "Hit crystal: crystal goes off in %d ticks", this.g.A() - this.L.world.getTime());
        }
        if (v2.F() != null && this.R(v2.c(), this.L.world.getTime()) != d.w.C) {
            return "D-Tap: holding the crystal while " + v2.c().getName().getString() + " falls toward it";
        }
        return String.format(Locale.ROOT, "D-Tap: crystal ready, window on %s ends in %d ticks", v2.c().getName().getString(), this.H.g(v2.c().getId(), this.L.world.getTime(), this.P(), this.e()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void M(v v2) {
        BlockHitResult blockHitResult = this.d(v2.n(), v2.y(), this.L.player.getRotationVector());
        int n2 = PlacementControl.slot((Item)Items.OBSIDIAN, (boolean)this.zV.autoSwitch());
        if (blockHitResult == null || n2 == -1) {
            return;
        }
        int n3 = this.L.player.getInventory().getSelectedSlot();
        boolean bl = n2 >= 0 && n2 != n3;
        try {
            if (bl) {
                this.L.player.getInventory().setSelectedSlot(n2);
            }
            Hand hand = n2 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
            ActionResult actionResult = this.L.interactionManager.interactBlock(this.L.player, hand, blockHitResult);
            long l5 = this.L.world.getTime();
            if (actionResult.isAccepted()) {
                Swings.use((LivingEntity)this.L.player, (Hand)hand);
                this.S.S(l5, this.zV.obsidianDelay());
                this.C = l5 + (long)this.R();
                this.zV.status("Placed obsidian; crystal next");
                BlacklistLog.info((String)"AutoCrystal", (String)"Obsidian at {} for {} ({} mode): its crystal does about {} HP{}", (Object[])new Object[]{v2.y().toShortString(), v2.c().getName().getString(), this.zV.obsidianMode(), s2.k(v2.K()), v2.i() >= 0 ? " after a launch hit, " + v2.i() + " ticks into the flight" : ""});
            } else {
                this.S.S(l5, this.zV.placeDelay());
                this.zV.status("Obsidian placement rejected; retrying");
            }
            this.u();
        }
        finally {
            if (bl) {
                this.L.player.getInventory().setSelectedSlot(n3);
            }
        }
    }

    private int I() {
        if (this.L.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            return -2;
        }
        int n2 = this.L.player.getInventory().getSelectedSlot();
        if (this.L.player.getMainHandStack().isOf(Items.END_CRYSTAL)) {
            return n2;
        }
        if (this.zV.autoSwitch()) {
            for (int i2 = 0; i2 < 9; ++i2) {
                if (!this.L.player.getInventory().getStack(i2).isOf(Items.END_CRYSTAL)) continue;
                return i2;
            }
        }
        return -1;
    }

    private BlockHitResult I(BlockPos blockPos, Vec3d vec3d) {
        Object object;
        if (!this.L.world.isChunkLoaded(blockPos) || !this.L.world.getWorldBorder().contains(blockPos)) {
            return null;
        }
        BlockState blockState = this.L.world.getBlockState(blockPos);
        if (!blockState.isOf(Blocks.OBSIDIAN) && !blockState.isOf(Blocks.BEDROCK) || !this.L.world.isAir(blockPos.up()) || !this.L.world.getOtherEntities(null, new Box(blockPos.up()).stretch(0.0, 1.0, 0.0)).isEmpty()) {
            return null;
        }
        Vec3d vec3d2 = this.L.player.getEyePos();
        double d2 = this.L();
        if (vec3d2.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > (d2 + 1.0) * (d2 + 1.0)) {
            return null;
        }
        if (this.zV.breakCrystals() && InteractionGeometry.distance((Vec3d)vec3d2, (Box)AutoCrystal.crystalBox((BlockPos)blockPos)) > this.F()) {
            return null;
        }
        if (vec3d != null && (object = InteractionController.blockHit((BlockPos)blockPos, (double)d2, (Vec3d)vec3d.subtract(vec3d2))) != null) {
            return object;
        }
        for (Vec3d vec3d3 : AutoCrystal.aimPoints((BlockPos)blockPos, (Vec3d)vec3d2)) {
            BlockHitResult blockHitResult = InteractionController.blockHit((BlockPos)blockPos, (double)d2, (Vec3d)vec3d3.subtract(vec3d2));
            if (blockHitResult == null) continue;
            return blockHitResult;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void C(v v2) {
        BlockPos blockPos = v2.y();
        BlockHitResult blockHitResult = InteractionController.blockHit((BlockPos)blockPos, (double)this.L());
        int n2 = this.I();
        if (blockHitResult == null || n2 == -1 || this.I(blockPos, blockHitResult.getPos()) == null) {
            return;
        }
        int n3 = this.L.player.getInventory().getSelectedSlot();
        boolean bl = n2 >= 0 && n2 != n3;
        try {
            if (bl) {
                this.L.player.getInventory().setSelectedSlot(n2);
            }
            Hand hand = n2 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
            ActionResult actionResult = this.L.interactionManager.interactBlock(this.L.player, hand, blockHitResult);
            this.S.F(this.L.world.getTime(), blockPos, this.zV.placeDelay(), actionResult.isAccepted(), this.R());
            if (actionResult.isAccepted()) {
                Swings.use((LivingEntity)this.L.player, (Hand)hand);
                this.T = blockPos;
                this.C = 0L;
                this.zV.status("Waiting for crystal spawn");
                BlacklistLog.info((String)"AutoCrystal", (String)"Crystal on {} for {}: about {} HP{}", (Object[])new Object[]{blockPos.toShortString(), v2.c().getName().getString(), s2.k(v2.K()), v2.i() >= 0 ? " after a launch hit, " + v2.i() + " ticks into the flight" : ""});
            } else {
                this.zV.status("Placement rejected; retrying");
            }
            this.u();
        }
        finally {
            if (bl) {
                this.L.player.getInventory().setSelectedSlot(n3);
            }
        }
    }

    public static enum l {

        x,
        y,
        Y,
        i;

    }

    private static final class a {
        private final LivingEntity w;
        private final EndCrystalEntity A;
        private final long W;
        private final long m;

        private a(LivingEntity livingEntity, EndCrystalEntity endCrystalEntity, long l5, long l9) {
            this.w = livingEntity;
            this.A = endCrystalEntity;
            this.W = l5;
            this.m = l9;
        }




        public LivingEntity N() {
            return this.w;
        }

        public EndCrystalEntity o() {
            return this.A;
        }

        public long J() {
            return this.W;
        }

        public long A() {
            return this.m;
        }
    }

    private static enum z {

        R,
        z;

    }

    private static final class t {
        int K;
        int T;
        double g = Double.MAX_VALUE;
        double S;
        double j;
        double i = Double.NaN;

        private t() {
        }
    }

    private static final class w {
        private final LivingEntity U;
        private final double E;
        private final double d;
        private final boolean t;
        private final int s;

        private w(LivingEntity livingEntity, double d2, double d3, boolean bl, int n2) {
            this.U = livingEntity;
            this.E = d2;
            this.d = d3;
            this.t = bl;
            this.s = n2;
        }

        double m() {
            return this.t ? 1000.0 - this.d : this.E - this.d * 0.25;
        }




        public LivingEntity target() {
            return this.U;
        }

        public double N() {
            return this.E;
        }

        public double j() {
            return this.d;
        }

        public boolean e() {
            return this.t;
        }

        public int q() {
            return this.s;
        }
    }

    private static final class m {
        private final Vec3d[] f;
        private final Vec3d[] Y;

        private m(Vec3d[] Vec3dArray, Vec3d[] Vec3dArray2) {
            this.f = Vec3dArray;
            this.Y = Vec3dArray2;
        }




        public Vec3d[] x() {
            return this.f;
        }

        public Vec3d[] O() {
            return this.Y;
        }
    }

    private static final class k {
        private final l I;
        private final LivingEntity T;
        private final double N;
        private final double v;
        private final double u;

        private k(l l5, LivingEntity livingEntity, double d2, double d3, double d4) {
            this.I = l5;
            this.T = livingEntity;
            this.N = d2;
            this.v = d3;
            this.u = d4;
        }




        public l g() {
            return this.I;
        }

        public LivingEntity B() {
            return this.T;
        }

        public double k() {
            return this.N;
        }

        public double s() {
            return this.v;
        }

        public double N() {
            return this.u;
        }
    }

    private static final class v {
        private final BlockPos U;
        private final EndCrystalEntity N;
        private final LivingEntity x;
        private final long r;
        private final Vec3d a;
        private final BlockHitResult H;
        private final int C;
        private final String l;
        private final double m;
        private final k Y;

        v(BlockPos blockPos, EndCrystalEntity endCrystalEntity, LivingEntity livingEntity, long l5, Vec3d vec3d, BlockHitResult blockHitResult, int n2, String string, double d2) {
            this(blockPos, endCrystalEntity, livingEntity, l5, vec3d, blockHitResult, n2, string, d2, null);
        }

        v(BlockPos blockPos, EndCrystalEntity endCrystalEntity, LivingEntity livingEntity, long l5, Vec3d vec3d, BlockHitResult blockHitResult, double d2) {
            this(blockPos, endCrystalEntity, livingEntity, l5, vec3d, blockHitResult, -1, null, d2);
        }

        private v(BlockPos blockPos, EndCrystalEntity endCrystalEntity, LivingEntity livingEntity, long l5, Vec3d vec3d, BlockHitResult blockHitResult, int n2, String string, double d2, k k2) {
            this.U = blockPos;
            this.N = endCrystalEntity;
            this.x = livingEntity;
            this.r = l5;
            this.a = vec3d;
            this.H = blockHitResult;
            this.C = n2;
            this.lV = string;
            this.m = d2;
            this.Y = k2;
        }

        boolean X() {
            return this.C >= 0 && this.U == null;
        }




        public BlockPos y() {
            return this.U;
        }

        public EndCrystalEntity Q() {
            return this.N;
        }

        public LivingEntity c() {
            return this.x;
        }

        public long V() {
            return this.r;
        }

        public Vec3d U() {
            return this.a;
        }

        public BlockHitResult n() {
            return this.H;
        }

        public int i() {
            return this.C;
        }

        public String J() {
            return this.lV;
        }

        public double K() {
            return this.m;
        }

        public k F() {
            return this.Y;
        }
    }

    private static final class e {
        private final BlockPos m;
        private final double l;

        private e(BlockPos blockPos, double d2) {
            this.m = blockPos;
            this.lV = d2;
        }




        public BlockPos K() {
            return this.m;
        }

        public double h() {
            return this.lV;
        }
    }

    private static final class n {
        private final BlockPos Y;

        private n(BlockPos blockPos) {
            this.Y = blockPos;
        }




        public BlockPos F() {
            return this.Y;
        }
    }

    private static final class c {
        private final LivingEntity j;

        private c(LivingEntity livingEntity) {
            this.j = livingEntity;
        }




        public LivingEntity i() {
            return this.j;
        }
    }
}


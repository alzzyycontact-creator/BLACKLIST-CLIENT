/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ControlServices
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.combat.aura.AuraRaycast
 *  com.blacklist.module.modules.player.MiddleClickFriend
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.player.MiddleClickFriend;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.ToDoubleFunction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class t {
    public static final int p = 3;
    public static final double E = 0.1;
    private LivingEntity T;
    private Integer w;
    private int N;
    private String S = "";

    public LivingEntity f(h h2, ToDoubleFunction<LivingEntity> toDoubleFunction) {
        int n2;
        LivingEntity livingEntity;
        LivingEntity object = null;
        Entity object2 = null;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.S = "";
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.reset();
            return null;
        }
        double d2 = minecraftClient.player.getVelocity().length() * 2.0;
        double d3 = h2.j() + Math.min(3.0, d2);
        LivingEntity object3 = null;
        if (h2.C() && this.w != null) {
            object2 = minecraftClient.world.getEntityById(this.w);
            if (object2 instanceof LivingEntity && ((LivingEntity)(object = (LivingEntity)object2)).isAlive() && this.d((LivingEntity)object, h2) && t.J((LivingEntity)object) <= d3 && t.W((LivingEntity)object, h2.r()) && (h2.d() || minecraftClient.player.canSee((Entity)object))) {
                object3 = object;
                if (t.T((LivingEntity)object, toDoubleFunction) >= 0.0) {
                    this.N = 0;
                    this.T = object3;
                    return this.T;
                }
                ++this.N;
                if (this.N < 3) {
                    this.T = object3;
                    return this.T;
                }
            } else {
                this.S = "focus lost";
                this.w = null;
                this.N = 0;
            }
        }
        ArrayList<LivingEntity> object4 = new ArrayList<LivingEntity>();
        for (Entity entity : minecraftClient.world.getEntities()) {
            if (!(entity instanceof LivingEntity) || !this.d(livingEntity = (LivingEntity)entity, h2) || !(t.J(livingEntity) <= d3) || !t.W(livingEntity, h2.r()) || !h2.d() && !minecraftClient.player.canSee(livingEntity)) continue;
            object4.add(livingEntity);
        }
        if (object4.isEmpty()) {
            this.reset();
            return null;
        }
        object4.sort(t.n(h2.Q()));
        if (!h2.C()) {
            this.T = (LivingEntity)object4.getFirst();
            return this.T;
        }
        double[] dists = new double[object4.size()];
        for (n2 = 0; n2 < dists.length; ++n2) {
            dists[n2] = t.T((LivingEntity)object4.get(n2), toDoubleFunction);
        }
        n2 = t.D(object3 == null ? -1 : object4.indexOf(object3), dists, this.N);
        livingEntity = (LivingEntity)object4.get(n2);
        if (object3 != null && livingEntity != object3) {
            this.S = "focus out of reach, another target in reach";
        } else if (object3 == null && this.S.isEmpty()) {
            String string = this.S = dists[n2] >= 0.0 ? "acquired in reach" : "acquired in tracking range";
        }
        if (livingEntity != object3) {
            this.N = 0;
        }
        this.T = livingEntity;
        this.w = this.T.getId();
        return this.T;
    }

    public static int D(int n2, double[] dArray, int n3) {
        if (dArray.length == 0) {
            return -1;
        }
        if (n2 >= 0) {
            if (dArray[n2] >= 0.0 || n3 < 3) {
                return n2;
            }
            for (int i2 = 0; i2 < dArray.length; ++i2) {
                if (i2 == n2 || !(dArray[i2] >= 0.1)) continue;
                return i2;
            }
            return n2;
        }
        for (int i3 = 0; i3 < dArray.length; ++i3) {
            if (!(dArray[i3] >= 0.0)) continue;
            return i3;
        }
        return 0;
    }

    private static double T(LivingEntity livingEntity, ToDoubleFunction<LivingEntity> toDoubleFunction) {
        return toDoubleFunction.applyAsDouble(livingEntity) - AuraRaycast.distance((ClientPlayerEntity)MinecraftClient.getInstance().player, (Box)livingEntity.getBoundingBox());
    }

    public String c() {
        return this.S;
    }

    public boolean d(LivingEntity livingEntity, h h2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (livingEntity == minecraftClient.player) {
            return false;
        }
        if (!livingEntity.isAlive() || livingEntity.getHealth() <= 0.0f || livingEntity.isRemoved()) {
            return false;
        }
        if (livingEntity == minecraftClient.player.getControllingVehicle()) {
            return false;
        }
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (playerEntity.isSpectator()) {
                return false;
            }
            if (t.n(playerEntity)) {
                return false;
            }
            if (!h2.M()) {
                return false;
            }
            if (!h2.v() && playerEntity.isInvisible()) {
                return false;
            }
            return h2.R() || !t.d(playerEntity);
        }
        if (livingEntity instanceof AnimalEntity) {
            return h2.e();
        }
        if (!(livingEntity instanceof MobEntity) || livingEntity instanceof ArmorStandEntity) {
            return false;
        }
        return h2.q();
    }

    private static boolean n(PlayerEntity playerEntity) {
        MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
        return middleClickFriend != null && middleClickFriend.isFriend(playerEntity.getName().getString());
    }

    private static boolean d(PlayerEntity playerEntity) {
        for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (playerEntity.getEquippedStack(equipmentSlot).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private static double J(LivingEntity livingEntity) {
        return AuraRaycast.closest((Entity)livingEntity).subtract(MinecraftClient.getInstance().player.getEyePos()).length();
    }

    private static double L(LivingEntity livingEntity) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Vec3d vec3d2 = Aura.viewVector();
        Vec3d vec3d3 = AuraRaycast.closest((Entity)livingEntity).subtract(vec3d).normalize();
        return Math.acos(MathHelper.clamp(vec3d2.dotProduct(vec3d3), -1.0, 1.0)) * 57.29577951308232;
    }

    private static boolean W(LivingEntity livingEntity, double d2) {
        return d2 >= 360.0 || t.L(livingEntity) <= Math.max(0.0, d2) * 0.5;
    }

    private static Comparator<LivingEntity> n(String string) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        Comparator<LivingEntity> comparator = Comparator.comparingDouble(clientPlayerEntity::squaredDistanceTo);
        return switch (string) {
            case "Health" -> Comparator.comparingDouble((LivingEntity livingEntity) -> livingEntity.getHealth() + livingEntity.getAbsorptionAmount()).thenComparing(comparator);
            case "FOV" -> Comparator.comparingDouble(t::L).thenComparing(comparator);
            case "Armor" -> Comparator.comparingDouble(LivingEntity::getArmor).thenComparingDouble(livingEntity -> livingEntity.getHealth() + livingEntity.getAbsorptionAmount());
            default -> comparator;
        };
    }

    public LivingEntity M() {
        return this.T;
    }

    public void reset() {
        this.T = null;
        this.w = null;
        this.N = 0;
    }

    public static final class h {
        private final double t;
        private final boolean B;
        private final boolean E;
        private final boolean D;
        private final boolean G;
        private final boolean K;
        private final boolean Y;
        private final boolean V;
        private final String w;
        private final double Q;

        public h(double d2, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7, String string, double d3) {
            this.t = d2;
            this.B = bl;
            this.E = bl2;
            this.D = bl3;
            this.G = bl4;
            this.K = bl5;
            this.Y = bl6;
            this.V = bl7;
            this.w = string;
            this.Q = d3;
        }




        public double j() {
            return this.t;
        }

        public boolean M() {
            return this.B;
        }

        public boolean q() {
            return this.E;
        }

        public boolean e() {
            return this.D;
        }

        public boolean v() {
            return this.G;
        }

        public boolean R() {
            return this.K;
        }

        public boolean C() {
            return this.Y;
        }

        public boolean d() {
            return this.V;
        }

        public String Q() {
            return this.w;
        }

        public double r() {
            return this.Q;
        }
    }
}


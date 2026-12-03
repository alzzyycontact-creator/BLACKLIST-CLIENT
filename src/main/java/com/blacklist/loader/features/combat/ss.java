/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.loader.AuraControl
 *  com.blacklist.loader.AuraControl$Settings
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.RodSwap
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.combat.aura.AuraRaycast
 *  com.blacklist.module.modules.combat.aura.AuraRotation
 *  com.blacklist.module.modules.combat.aura.FunTimeRotation
 *  com.blacklist.module.modules.combat.aura.LegitRotation
 *  com.blacklist.module.modules.combat.aura.MatrixRotation
 *  com.blacklist.module.modules.combat.aura.PolarRotation
 *  com.blacklist.module.modules.combat.aura.RotationMath
 *  com.blacklist.module.modules.combat.aura.RotationMode
 *  com.blacklist.module.modules.combat.aura.SlothRotation
 *  com.blacklist.module.modules.combat.aura.TpsTracker
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.render.BlacklistLog
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.loader.features.combat;

import net.minecraft.entity.Entity;

import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.RotationController;
import com.blacklist.loader.AuraControl;
import com.blacklist.loader.features.combat.f;
import com.blacklist.loader.features.combat.h;
import com.blacklist.loader.features.combat.j;
import com.blacklist.loader.features.combat.sg;
import com.blacklist.loader.features.combat.st;
import com.blacklist.loader.features.combat.t;
import com.blacklist.loader.features.combat.w;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.RodSwap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.FunTimeRotation;
import com.blacklist.module.modules.combat.aura.LegitRotation;
import com.blacklist.module.modules.combat.aura.MatrixRotation;
import com.blacklist.module.modules.combat.aura.PolarRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.modules.combat.aura.RotationMode;
import com.blacklist.module.modules.combat.aura.SlothRotation;
import com.blacklist.module.modules.combat.aura.TpsTracker;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.LambdaMetafactory;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.MouseInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import org.lwjgl.glfw.GLFW;

public final class ss
implements AuraControl {
    private final t V = new t();
    private f k;
    private final j h = new j();
    private final sg e = new sg();
    private final SlothRotation b = SlothRotation.eased();
    private final h j = new h();
    private LivingEntity C;
    private double B = Double.NaN;
    private String J = "No lock";
    private final FunTimeRotation q = new FunTimeRotation();
    private final PolarRotation U = new PolarRotation();
    private final MatrixRotation p = new MatrixRotation();
    private final LegitRotation Q = new LegitRotation();
    private RotationMode P;
    private LivingEntity g;
    private LivingEntity D;
    private float c;
    private float X;
    private long S;
    private int x = Integer.MIN_VALUE;
    private double R = 1.0;
    private boolean M;
    private int r;
    private boolean d;
    private String A = "Idle";

    private f n(Aura aura) {
        if (this.k == null) {
            this.k = new f((Module)aura);
        }
        return this.k;
    }

    public void enable(Aura aura) {
        this.n(aura).reset();
        this.V.reset();
        this.h.reset();
        st.reset();
        this.D = null;
        this.g = null;
        Aura.sprintReset = false;
        this.X = 0.0f;
        this.c = 0.0f;
        this.S = 0L;
        this.x = Integer.MIN_VALUE;
        this.R = 1.0;
        this.V();
        this.N();
        this.j.reset();
        this.A = "Idle";
    }

    public void disable(Aura aura) {
        this.D = null;
        this.g = null;
        Aura.sprintReset = false;
        this.X = 0.0f;
        this.c = 0.0f;
        this.S = 0L;
        this.x = Integer.MIN_VALUE;
        this.R = 1.0;
        this.V();
        ss.b();
        if (this.P != null) {
            this.P.reset();
        }
        this.P = null;
        if (this.k != null) {
            this.k.i(MinecraftClient.getInstance().player);
            this.k.j(MinecraftClient.getInstance());
            this.k.reset();
        }
        this.V.reset();
        this.h.reset();
        st.reset();
        this.N();
        this.j.reset();
        this.A = "Idle";
    }

    public void close() {
        this.disable(null);
    }

    public void returnShieldSlot() {
        if (this.k != null) {
            this.k.R(MinecraftClient.getInstance());
        }
    }

    public LivingEntity target() {
        return this.g;
    }

    public String status() {
        return this.A;
    }

    public boolean resetting(ClientPlayerEntity clientPlayerEntity) {
        return this.k != null && this.k.resetting(clientPlayerEntity);
    }

    public boolean blocksUse() {
        return this.M || this.r > 0;
    }

    public double indicatorReach(LivingEntity livingEntity) {
        return livingEntity != null && livingEntity == this.C ? this.B : Double.NaN;
    }

    public String zone(LivingEntity livingEntity) {
        return livingEntity != this.C ? "No lock" : this.J;
    }

    /*
     * Unable to fully structure code
     * Could not resolve type clashes
     */
    public void tick(Aura var1_1, AuraControl.Settings var2_2, String var3_3) {
        MinecraftClient var4_4 = MinecraftClient.getInstance();
        ClientPlayerEntity var5_5 = var4_4.player;
        f var6_6 = this.n(var1_1);
        if (this.r > 0) {
            --this.r;
        }
        var6_6.n();
        boolean var7_7 = var2_2.auraMode().is("Blatant");
        boolean var8_8 = var2_2.version().is("1.8");
        boolean var9_9 = var3_3 != null;
        boolean var10_10 = var9_9 == false && var6_6.s(var5_5, var8_8, (Boolean)var2_2.tpsSync().getValue(), (Boolean)var2_2.randomizeTiming().getValue(), var7_7) != false;
        float var11_11 = var6_6.b(var5_5, var8_8, (Boolean)var2_2.tpsSync().getValue(), (Boolean)var2_2.randomizeTiming().getValue(), var7_7);
        boolean var12_12 = (Boolean)var2_2.throughWalls().getValue() != false || (Boolean)var2_2.wallBypass().getValue() != false;
        double var13_13 = Math.max((Double)var2_2.attackRange().getValue() + (Double)var2_2.aimRange().getValue(), RodSwap.trackingRange());
        t.h var15_14 = new t.h(var13_13, (Boolean)var2_2.players().getValue(), (Boolean)var2_2.mobs().getValue(), (Boolean)var2_2.animals().getValue(), (Boolean)var2_2.invisibles().getValue(), (Boolean)var2_2.naked().getValue(), (Boolean)var2_2.focusTarget().getValue(), var12_12, (String)var2_2.sortMode().getValue(), (Double)var2_2.fov().getValue());
        this.g = this.V.f(var15_14, (ToDoubleFunction<LivingEntity>)(e -> this.z(var1_1, var2_2, e)));
        AuraRotation var16_15 = new AuraRotation(var5_5.getYaw(), var5_5.getPitch());
        if (this.g != this.D) {
            if (this.P != null) {
                this.P.targetChanged(this.g);
            }
            st.reset();
            this.j.S();
            String var55_59 = this.V.c().isEmpty() ? "" : "; " + this.V.c();
            if (this.g != null) {
                this.S = System.currentTimeMillis();
                var6_6.y();
                ss.T(String.format(Locale.ROOT, "Target %s: entity=%d (%s) distance=%.2f reach=%.2f%s", new Object[]{this.D == null ? "acquired" : "switched from " + this.D.getId(), this.g.getId(), this.g.getType().getTranslationKey(), AuraRaycast.distance((ClientPlayerEntity)var5_5, (Box)this.g.getBoundingBox()), this.meleeReach(var1_1, var2_2, this.g), var55_59}));
            } else {
                ss.b();
                ss.T("Target lost" + var55_59);
            }
            this.D = this.g;
        }
        if (this.g == null) {
            this.V();
            Aura.sprintReset = false;
            var6_6.i(var5_5);
            this.S = 0L;
            ss.b();
            this.N();
            this.A = "No target";
            return;
        }
        RotationMode var17_16 = this.N(var2_2);
        if (var17_16 != this.P) {
            if (this.P != null) {
                this.P.reset();
            }
            this.P = var17_16;
        }
        Box var18_17 = this.g.getBoundingBox();
        double var19_18 = this.meleeReach(var1_1, var2_2, this.g);
        double var21_19 = AuraRaycast.distance((ClientPlayerEntity)var5_5, (Box)var18_17);
        boolean var23_20 = var21_19 <= var19_18;
        this.C = this.g;
        this.B = var19_18;
        if (com.blacklist.loader.features.combat.h.r()) {
            ss.u(this.j.n(var19_18, var1_1.getRange(), System.currentTimeMillis()));
        }
        float var24_21 = 1.25f;
        if (var23_20) {
            AuraRotation var25_22 = RotationMath.toward((Vec3d)st.O(var18_17));
            var24_21 = Math.max(var24_21, (float)this.P.ticksToReach(var16_15, var25_22) + 0.35f);
            var24_21 = Math.max(var24_21, var7_7 ? 1.0f : 4.5f);
        }
        boolean var25_23 = var9_9 == false && var23_20 != false && (var10_10 != false || var11_11 <= var24_21);
        boolean var26_24 = var23_20 != false && this.S > 0L && System.currentTimeMillis() - this.S < (var7_7 ? 150L : 500L);
        boolean var27_25 = var23_20 != false && (var7_7 != false || var25_23 != false || var26_24 != false);
        Vec3d var28_26 = this.a(var2_2, this.g, var27_25);
        Vec3d var29_27 = RodSwap.auraAim((LivingEntity)this.g);
        if (var29_27 != null) {
            var28_26 = var29_27;
        }
        AuraRotation var30_28 = RotationMath.toward((Vec3d)var28_26);
        var27_25 = var23_20 != false && (var7_7 != false || var25_23 != false);
        boolean var31_29;
        if (!var27_25 || var10_10 || var11_11 <= (var7_7 ? 0.5f : 1.15f)) {
            var31_29 = true;
        } else {
            var31_29 = false;
        }
        boolean var32_30 = this.q(var2_2, var31_29);
        boolean var33_31 = this.P == this.Q;
        long var34_32;
        long var36_34;
        float var38_36;
        if (this.S > 0L && !var27_25 && !var33_31 && (var38_36 = MathHelper.clamp((float)(var34_32 = System.currentTimeMillis() - this.S) / (float)(var36_34 = var7_7 ? 0L : 120L), 0.0f, 1.0f)) < 1.0f) {
            var30_28 = new AuraRotation(var16_15.yaw + RotationMath.wrappedDelta((float)var16_15.yaw, (float)var30_28.yaw) * var38_36, var16_15.pitch + (var30_28.pitch - var16_15.pitch) * var38_36);
        }
        AuraRotation var34_33 = ss.n(var5_5);
        boolean var35_39 = AuraRaycast.hits((ClientPlayerEntity)var5_5, (Box)var18_17.expand(this.g.getTargetingMargin()), (float)var34_33.yaw, (float)var34_33.pitch, (double)((Double)var2_2.attackRange().getValue() + 1.0), (boolean)var12_12);
        boolean var36_35 = var27_25 != false || var29_27 != null;
        AuraRotation var37_40 = this.P.rotate(var16_15, var30_28, this.g, var36_35, var35_39);
        if (var7_7 && !var33_31) {
            this.c += 0.015f;
            double var38_37 = this.e.L(this.c, 0.0, 0.0);
            double var40_41 = this.e.L(0.0, this.c, 0.0);
            float var42_43 = var36_35 ? 0.15f : 1.0f;
            var37_40.yaw += (float)(var38_37 * 0.11999999731779099 * (double)var42_43);
            var37_40.pitch = MathHelper.clamp(var37_40.pitch + (float)(var40_41 * 0.07999999821186066 * (double)var42_43), -90.0f, 90.0f);
        }
        if (((Boolean)var2_2.deliberateMiss().getValue()).booleanValue()) {
            this.h.h(((Double)var2_2.missThreshold().getValue()).intValue());
            this.h.tick();
            if (this.h.active()) {
                var37_40 = this.h.z(var37_40);
            }
        } else {
            this.h.reset();
        }
        var37_40 = this.P == this.Q ? this.Q.filter(var16_15, var37_40) : RotationMath.gcdStep((AuraRotation)var16_15, (AuraRotation)var37_40);
        ss.N(var1_1, var37_40);
        boolean var38_38 = RotationController.owns((RotationController.Owner)RotationController.Owner.AURA) != false && InteractionController.manualUseThisTick() == false;
        Box var39_45 = var18_17.expand(this.g.getTargetingMargin());
        boolean var40_42 = var38_38 != false && AuraRaycast.hits((ClientPlayerEntity)var5_5, (Box)var39_45, (float)var37_40.yaw, (float)var37_40.pitch, (double)var19_18, (boolean)var12_12) != false;
        AuraRotation var41_46 = var40_42 != false || var7_7 != false && var38_38 != false ? var37_40 : var34_33;
        LivingEntity var42_44 = this.g;
        f.q var44_47 = null;
        String var43_48;
        if (var9_9) {
            var6_6.i(var5_5);
            var43_48 = "Paused: " + var3_3;
        } else if (var32_30) {
            var43_48 = "Lowering shield";
        } else if (((Boolean)var2_2.deliberateMiss().getValue()).booleanValue() && this.h.active()) {
            var43_48 = "Deliberate miss";
        } else {
            Box var45_49 = var18_17;
            double var46_51 = var19_18;
            boolean var48_52 = true;
            if (((Boolean)var2_2.entityRaycast().getValue()).booleanValue()) {
                net.minecraft.util.hit.EntityHitResult var49_53 = AuraRaycast.entity((ClientPlayerEntity)var5_5, (float)var41_46.yaw, (float)var41_46.pitch, (double)var19_18, (boolean)var12_12);
                var48_52 = false;
                Entity var51_54;
                LivingEntity var50_56;
                if (var49_53 != null && (var51_54 = var49_53.getEntity()) instanceof LivingEntity && this.V.d((LivingEntity)(var50_56 = (LivingEntity)var51_54), var15_14)) {
                    double var51_55 = this.meleeReach(var1_1, var2_2, (LivingEntity)var50_56);
                    Box var53_57 = var50_56.getBoundingBox();
                    if (AuraRaycast.distance((ClientPlayerEntity)var5_5, (Box)var53_57) <= var51_55) {
                        var42_44 = var50_56;
                        var45_49 = var53_57;
                        var46_51 = var51_55;
                        var48_52 = true;
                    }
                }
            }
            LivingEntity bypassTarget = var42_44;
            Runnable var54_58 = (Boolean)var2_2.wallBypass().getValue() != false ? (Runnable)(() -> ss.x(bypassTarget)) : null;
            var44_47 = var6_6.l(var5_5, new f.i((LivingEntity)var42_44, var45_49, var41_46.yaw, var41_46.pitch, var46_51, var12_12, ss.H(var2_2), ss.f(var2_2), (Boolean)var2_2.shieldBreaker().getValue(), (Boolean)var2_2.noEating().getValue(), (Boolean)var2_2.raycast().getValue() != false && var12_12 == false, var48_52, (Boolean)var2_2.autoJump().getValue(), (Boolean)var2_2.predictCriticals().getValue(), var54_58, var8_8, (Boolean)var2_2.tpsSync().getValue(), (Boolean)var2_2.randomizeTiming().getValue(), var7_7, ((Double)var2_2.minCps().getValue()).floatValue(), ((Double)var2_2.maxCps().getValue()).floatValue()));
            this.k();
            var43_48 = var44_47.v;
            if (var44_47 == f.q.V && ((Boolean)var2_2.deliberateMiss().getValue()).booleanValue()) {
                this.h.o();
            }
        }
        boolean var45_50 = var23_20 != false && AuraRaycast.hits((ClientPlayerEntity)var5_5, (Box)var39_45, (float)var41_46.yaw, (float)var41_46.pitch, (double)var19_18, (boolean)var12_12) != false;
        this.T(var5_5, this.g, (LivingEntity)var42_44, (String)var43_48, var44_47, var23_20, var45_50, var41_46 == var37_40, var21_19, var19_18);
    }

    private void T(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, LivingEntity livingEntity2, String string, f.q q2, boolean bl, boolean bl2, boolean bl3, double d2, double d3) {
        boolean bl4 = livingEntity2 != null && livingEntity2 != livingEntity;
        String string2 = this.A = bl4 ? string + " \u00b7 ray on " + livingEntity2.getName().getString() : string;
        String string3 = !bl ? "Outside reach" : (bl2 ? "Valid attack ray" : (this.J = "Inside reach: " + (q2 == f.q.l ? "obstruction" : "alignment")));
        if (!com.blacklist.loader.features.combat.h.r()) {
            return;
        }
        long l5 = System.currentTimeMillis();
        String string4 = String.format(Locale.ROOT, "focus=%d victim=%d distance=%.2f reach=%.2f charge=%.3f threshold=%.3f facing=%s ground=%s fall=%.2f", livingEntity.getId(), livingEntity2 == null ? -1 : livingEntity2.getId(), d2, d3, Float.valueOf(clientPlayerEntity.getAttackCooldownProgress(0.5f)), Float.valueOf(this.k.m()), bl3 ? "this tick" : "last sent", clientPlayerEntity.isOnGround(), clientPlayerEntity.fallDistance);
        if (q2 == f.q.V) {
            ss.u(this.j.O(string4, l5));
        }
        ss.u(this.j.U(this.A, string4, l5));
    }

    private void N() {
        this.C = null;
        this.B = Double.NaN;
        this.J = "No lock";
    }

    private static void u(String string) {
        if (string != null) {
            BlacklistLog.debug((String)"Aura", (String)string, (Object[])new Object[0]);
        }
    }

    public void pause(Aura aura, String string) {
        if (this.g != null || this.D != null) {
            ss.T("Paused: " + string);
        }
        this.D = null;
        this.g = null;
        Aura.sprintReset = false;
        this.n(aura).i(MinecraftClient.getInstance().player);
        this.V();
        ss.b();
        this.N();
        this.A = string;
    }

    public double meleeReach(Aura aura, AuraControl.Settings settings, LivingEntity livingEntity) {
        return Math.max(0.0, aura.getRange() - this.V(settings, livingEntity));
    }

    private double V(AuraControl.Settings settings, LivingEntity livingEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!((Boolean)settings.dynamicReach().getValue()).booleanValue() || minecraftClient.player == null || livingEntity == null) {
            return 0.0;
        }
        Box box = livingEntity.getBoundingBox();
        double d2 = (box.minX + box.maxX) * 0.5 - minecraftClient.player.getX();
        double d3 = (box.minZ + box.maxZ) * 0.5 - minecraftClient.player.getZ();
        Vec3d vec3d = minecraftClient.player.getVelocity();
        double d4 = Aura.closingSpeed((double)d2, (double)d3, (double)vec3d.x, (double)vec3d.z, (double)(livingEntity.getX() - livingEntity.lastX), (double)(livingEntity.getZ() - livingEntity.lastZ));
        return Aura.safeReachAllowance((double)d4, (double)this.R(), (boolean)settings.auraMode().is("Blatant"));
    }

    private double R() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n2 = minecraftClient.player.age;
        if (this.x == Integer.MIN_VALUE || n2 < this.x || n2 - this.x >= 20) {
            PlayerListEntry playerListEntry;
            double d2 = 1.0;
            if (minecraftClient.getNetworkHandler() != null && (playerListEntry = minecraftClient.getNetworkHandler().getPlayerListEntry(minecraftClient.player.getUuid())) != null) {
                d2 = (float)playerListEntry.getLatency() / 50.0f;
            }
            this.R = MathHelper.clamp(d2, 0.5, 3.0);
            this.x = n2;
        }
        return this.R;
    }

    private Vec3d a(AuraControl.Settings settings, LivingEntity livingEntity, boolean bl) {
        boolean bl2;
        boolean bl3;
        boolean bl4;
        double d2 = (Double)settings.attackRange().getValue() + (Double)settings.aimRange().getValue();
        boolean bl5 = bl4 = this.P == this.Q;
        boolean bl6 = bl3 = this.P == this.Q && (Boolean)settings.predict().getValue() != false && !bl;
        Vec3d vec3d = bl3 ? w.C(livingEntity, ss.w(settings)) : ((Boolean)settings.predict().getValue() != false && !bl && !bl5 ? w.C(livingEntity, ss.k(settings)) : livingEntity.getEntityPos());
        Box box = livingEntity.getBoundingBox().offset(vec3d.x - livingEntity.getX(), vec3d.y - livingEntity.getY(), vec3d.z - livingEntity.getZ());
        ModeSetting modeSetting = settings.aimPoint();
        Vec3d vec3d2 = !bl5 && !modeSetting.is("Center") && (!settings.auraMode().is("Normal") || modeSetting.is("Head") || modeSetting.is("Body") || modeSetting.is("Multipoint")) ? (modeSetting.is("Multipoint") ? st.b(livingEntity, box, d2) : (modeSetting.is("Head") ? new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * (double)0.78f, box.getCenter().z) : (modeSetting.is("Body") ? new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * (double)0.55f, box.getCenter().z) : st.O(box)))) : new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * (double)0.6f, box.getCenter().z);
        if (bl && bl4) {
            vec3d2 = ss.Y(livingEntity, box, vec3d2);
        }
        boolean bl7 = bl2 = !(bl || !settings.auraMode().is("Normal") && !bl4 || bl5 && !bl4 || bl4 && ss.Y(livingEntity));
        if (bl2) {
            float f2 = bl4 ? 0.032f : 0.012f;
            double d3 = livingEntity.getWidth() * (bl4 ? 0.24f : 0.15f);
            double d4 = livingEntity.getHeight() * (bl4 ? 0.16f : 0.12f);
            this.X += f2;
            double d5 = this.e.L(this.X, 120.0, 0.0) * d3;
            double d6 = this.e.L(0.0, this.X, 240.0) * d4;
            double d7 = this.e.L(0.0, 120.0, this.X) * d3;
            vec3d2 = ss.w(vec3d2.add(d5, d6, d7), box);
        }
        if (((Boolean)settings.smartAim().getValue()).booleanValue() && !((Boolean)settings.throughWalls().getValue()).booleanValue() && !((Boolean)settings.wallBypass().getValue()).booleanValue()) {
            vec3d2 = st.m(box, vec3d2, d2);
        }
        return vec3d2;
    }

    private static double k(AuraControl.Settings settings) {
        float f2;
        double d2 = 1.0;
        if (((Boolean)settings.tpsSync().getValue()).booleanValue() && Float.isFinite(f2 = TpsTracker.tps()) && f2 > 0.0f) {
            d2 = 20.0f / MathHelper.clamp(f2, 10.0f, 20.0f);
        }
        return MathHelper.clamp((Double)settings.predictValue().getValue() * d2, 0.0, 4.0);
    }

    private static double w(AuraControl.Settings settings) {
        return MathHelper.clamp(Math.max(1.0, ss.k(settings)) + 1.0, 1.0, 3.0);
    }

    private static Vec3d Y(LivingEntity livingEntity, Box box, Vec3d vec3d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || livingEntity == null || box == null) {
            return vec3d;
        }
        Vec3d vec3d2 = livingEntity.getVelocity();
        Vec3d vec3d3 = clientPlayerEntity.getVelocity();
        double d2 = (livingEntity.getX() - livingEntity.lastX) * (double)0.7f + vec3d2.x * (double)0.3f - vec3d3.x;
        double d3 = (livingEntity.getY() - livingEntity.lastY) * (double)0.7f + vec3d2.y * (double)0.3f - vec3d3.y;
        double d4 = (livingEntity.getZ() - livingEntity.lastZ) * (double)0.7f + vec3d2.z * (double)0.3f - vec3d3.z;
        double d5 = Math.min((double)0.08f, box.getLengthX() * 0.25);
        double d6 = Math.min((double)0.08f, box.getLengthZ() * 0.25);
        double d7 = Math.min((double)0.12f, box.getLengthY() * (double)0.12f);
        double d8 = box.getLengthX() * (double)0.22f;
        double d9 = box.getLengthZ() * (double)0.22f;
        double d10 = box.getLengthY() * (double)0.1f;
        Vec3d vec3d4 = box.getCenter();
        return new Vec3d(MathHelper.clamp(vec3d4.x + MathHelper.clamp(d2 * (double)0.65f, -d8, d8), box.minX + d5, box.maxX - d5), MathHelper.clamp(vec3d4.y + MathHelper.clamp(d3 * (double)0.45f, -d10, d10), box.minY + d7, box.maxY - d7), MathHelper.clamp(vec3d4.z + MathHelper.clamp(d4 * (double)0.65f, -d9, d9), box.minZ + d6, box.maxZ - d6));
    }

    private static boolean Y(LivingEntity livingEntity) {
        double d2;
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (livingEntity == null || clientPlayerEntity == null) {
            return false;
        }
        Vec3d vec3d = livingEntity.getVelocity();
        Vec3d vec3d2 = clientPlayerEntity.getVelocity();
        double d3 = (livingEntity.getX() - livingEntity.lastX) * (double)0.7f + vec3d.x * (double)0.3f - vec3d2.x;
        return d3 * d3 + (d2 = (livingEntity.getZ() - livingEntity.lastZ) * (double)0.7f + vec3d.z * (double)0.3f - vec3d2.z) * d2 >= (double)0.0025f;
    }

    private static Vec3d w(Vec3d vec3d, Box box) {
        double d2 = 0.001f;
        return new Vec3d(MathHelper.clamp(vec3d.x, box.minX + d2, box.maxX - d2), MathHelper.clamp(vec3d.y, box.minY + d2, box.maxY - d2), MathHelper.clamp(vec3d.z, box.minZ + d2, box.maxZ - d2));
    }

    private RotationMode N(AuraControl.Settings settings) {
        return switch ((String)settings.rotation().getValue()) {
            case "FunTime" -> this.q;
            case "Polar" -> this.U;
            case "Matrix" -> this.p;
            case "Legit" -> this.Q;
            default -> this.b;
        };
    }

    private static f.g H(AuraControl.Settings settings) {
        return switch ((String)settings.criticals().getValue()) {
            case "Always" -> f.g.D;
            case "None" -> f.g.c;
            default -> f.g.C;
        };
    }

    private static f.r f(AuraControl.Settings settings) {
        return switch ((String)settings.sprintMode().getValue()) {
            case "Keep Sprint" -> f.r.D;
            case "None" -> f.r.P;
            default -> f.r.E;
        };
    }

    private boolean q(AuraControl.Settings settings, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!((Boolean)settings.shieldUnpress().getValue()).booleanValue() || !bl) {
            this.V();
            return false;
        }
        if (this.M) {
            return false;
        }
        if (!minecraftClient.player.isUsingItem() || !(minecraftClient.player.getActiveItem().getItem() instanceof ShieldItem)) {
            return false;
        }
        if (minecraftClient.interactionManager == null) {
            return false;
        }
        if (minecraftClient.options != null) {
            minecraftClient.options.useKey.setPressed(false);
            this.d = true;
        }
        minecraftClient.interactionManager.stopUsingItem(minecraftClient.player);
        this.M = true;
        return true;
    }

    private void k() {
        if (this.M) {
            this.r = 1;
        }
        this.M = false;
        this.X();
    }

    private void V() {
        this.M = false;
        this.r = 0;
        this.X();
    }

    private void X() {
        MinecraftClient minecraftClient;
        MinecraftClient minecraftClient2 = minecraftClient = this.d ? MinecraftClient.getInstance() : null;
        if (!this.d || minecraftClient.options == null) {
            this.d = false;
            return;
        }
        int n2 = ss.I();
        boolean bl = n2 >= 0 && minecraftClient.getWindow() != null ? GLFW.glfwGetMouseButton((long)minecraftClient.getWindow().getHandle(), (int)n2) == 1 : minecraftClient.options.useKey.isPressed();
        minecraftClient.options.useKey.setPressed(bl);
        this.d = false;
    }

    private static int I() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.options == null) {
            return -1;
        }
        for (int i2 = 0; i2 <= 7; ++i2) {
            if (!minecraftClient.options.useKey.matchesMouse(new Click(0.0, 0.0, new MouseInput(i2, 0)))) continue;
            return i2;
        }
        return -1;
    }

    private static void J(LivingEntity livingEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null || livingEntity == null) {
            return;
        }
        Vec3d vec3d = minecraftClient.player.getEyePos();
        Vec3d vec3d2 = livingEntity.getEyePos().subtract(vec3d);
        double d2 = vec3d2.length();
        if (d2 < 0.01) {
            return;
        }
        Vec3d vec3d3 = vec3d2.normalize();
        for (double d3 = 0.5; d3 < d2; d3 += 0.5) {
            Vec3d vec3d4 = vec3d.add(vec3d3.multiply(d3));
            BlockPos blockPos = new BlockPos((int)Math.floor(vec3d4.x), (int)Math.floor(vec3d4.y), (int)Math.floor(vec3d4.z));
            if (minecraftClient.world.isAir(blockPos)) continue;
            minecraftClient.player.networkHandler.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, Direction.UP));
            minecraftClient.player.networkHandler.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK, blockPos, Direction.UP));
        }
    }

    private static void N(Aura aura, AuraRotation auraRotation) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.currentScreen == null && !MovementControl.enabled((String)"Freelook") && !MovementControl.enabled((String)"Freecam")) {
            CameraState.acquire((CameraState.Owner)CameraState.Owner.AURA);
        }
        RotationController.request((Module)aura, (RotationController.Owner)RotationController.Owner.AURA, (float)auraRotation.yaw, (float)auraRotation.pitch, (double)1.0);
    }

    private static void b() {
        CameraState.release((CameraState.Owner)CameraState.Owner.AURA);
    }

    private static AuraRotation n(ClientPlayerEntity clientPlayerEntity) {
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)clientPlayerEntity;
        return new AuraRotation(combatLocalPlayerAccessor.blacklistYRotLast(), combatLocalPlayerAccessor.blacklistXRotLast());
    }

    private static void T(String string) {
        BlacklistLog.debug((String)"Aura", (String)string, (Object[])new Object[0]);
    }

    private static /* synthetic */ void x(LivingEntity livingEntity) {
        ss.J(livingEntity);
    }

    private /* synthetic */ double z(Aura aura, AuraControl.Settings settings, LivingEntity livingEntity) {
        return this.meleeReach(aura, settings, livingEntity);
    }
}


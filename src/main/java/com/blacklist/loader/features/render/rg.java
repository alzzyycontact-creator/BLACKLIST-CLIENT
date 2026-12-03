/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MenuPicture
 *  com.blacklist.loader.MenuPicture$Native
 *  com.blacklist.loader.WingPair
 *  com.blacklist.loader.WingPair$Look
 *  com.blacklist.loader.WingPair$MenuFrame
 *  com.blacklist.loader.WingPair$MenuWearer
 *  com.blacklist.module.modules.render.Ui3D
 *  com.blacklist.module.modules.render.Wings
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.VisualRuntime
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.MenuPicture;
import com.blacklist.loader.WingPair;
import com.blacklist.loader.features.render.bd;
import com.blacklist.loader.features.render.wz;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import com.blacklist.render.VisualRuntime;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class rg
implements WingPair {
    private List<b> G = List.of();
    private List<g> D = List.of();
    private final IdentityHashMap<Object, wz.i> F = new IdentityHashMap();
    private ClientWorld a;
    private ClientWorld e;
    private bd.q C;
    private final MatrixStack Q = new MatrixStack();
    private final MatrixStack m = new MatrixStack();
    private Set<EntityRenderState> T = Set.of();
    private Map<Integer, EntityRenderState> S = Map.of();
    private boolean g;
    private boolean r;

    public void clear() {
        this.G = List.of();
        this.D = List.of();
        this.a = null;
        this.F.clear();
        this.e = null;
        this.T = Set.of();
        this.S = Map.of();
        this.g = false;
        this.r = false;
    }

    public boolean covers(BipedEntityRenderState bipedEntityRenderState) {
        PlayerEntityRenderState playerEntityRenderState;
        block6: {
            block5: {
                Set<EntityRenderState> set = this.T;
                if (set.isEmpty()) {
                    return false;
                }
                if (set.contains(bipedEntityRenderState)) {
                    return true;
                }
                if (!(bipedEntityRenderState instanceof PlayerEntityRenderState)) break block5;
                playerEntityRenderState = (PlayerEntityRenderState)bipedEntityRenderState;
                if (ModelVisualRenderer.isSubmitting()) break block6;
            }
            return false;
        }
        EntityRenderState entityRenderState = this.S.get(playerEntityRenderState.id);
        return entityRenderState != null && VisualRuntime.levelEntityStates().contains(entityRenderState);
    }

    private static boolean p(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.getEquippedStack(EquipmentSlot.field_6174);
        return itemStack.isOf(Items.field_8833) || itemStack.contains(DataComponentTypes.field_54197);
    }

    private static boolean k(MinecraftClient minecraftClient, PlayerEntity playerEntity) {
        if (!playerEntity.isGliding()) {
            return false;
        }
        return !minecraftClient.world.getEntitiesByClass(FireworkRocketEntity.class, playerEntity.getBoundingBox().expand(1.5), value -> value.isAlive() && !value.wasShotAtAngle()).isEmpty();
    }

    /*
     * Unable to fully structure code
     */
    public void prepare(WingPair.Look var1_1, float var2_2) {
        this.G = List.of();
        this.D = List.of();
        this.a = null;
        this.T = Set.of();
        this.S = Map.of();
        if (var1_1 == null) {
            this.F.clear();
            this.e = null;
            return;
        }
        MinecraftClient var3_3 = MinecraftClient.getInstance();
        if (this.e != var3_3.world) {
            this.F.clear();
            this.e = var3_3.world;
        }
        ArrayList<b> var4_4 = new ArrayList<b>();
        ArrayList<g> var5_5 = new ArrayList<g>();
        Set<AbstractClientPlayerEntity> var6_6 = Collections.newSetFromMap(new IdentityHashMap<AbstractClientPlayerEntity, Boolean>());
        int var7_7 = 0;
        float var8_8 = var1_1.size();
        boolean var9_9 = var1_1.dragon();
        boolean var10_10 = var1_1.replaceElytra();
        HashSet<Integer> var11_11 = new HashSet<Integer>();
        boolean var12_12 = false;
        boolean var13_13 = false;
        int var14_14 = var1_1.dragonColor();
        int var15_15 = var1_1.first();
        int var16_16 = var1_1.second();
        int var17_17 = Wings.primary((int)var15_15, (int)var16_16, (double)VisualClock.time());
        int var18_18 = Wings.secondary((int)var15_15, (int)var16_16, (double)VisualClock.time());
        for (AbstractClientPlayerEntity var20_20 : var3_3.world.getPlayers()) {
            if (var20_20 == var3_3.player ? var1_1.self() == false || var3_3.options.getPerspective().isFirstPerson() != false : var1_1.others().test(var20_20) == false || var7_7 >= 32) continue;
            boolean var21_21 = rg.p(var20_20);
            if (!var20_20.isAlive() || var20_20.isInvisible() || var20_20.isSpectator() || var20_20.isSleeping() || var20_20.isTouchingWater() || var20_20.isCrawling() || var21_21 && !var10_10 || var20_20.squaredDistanceTo(var3_3.player) > 9216.0) continue;
            if (var20_20 != var3_3.player) {
                ++var7_7;
            }
            float var22_22 = Ui3D.bodyYaw((Entity)var20_20, (float)MathHelper.lerpAngleDegrees(var2_2, var20_20.lastBodyYaw, var20_20.bodyYaw), (float)var2_2);
            float var23_23 = (float)var20_20.age + var2_2;
            float var24_24 = var20_20.limbAnimator.getAmplitude(var2_2);
            Vec3d var25_25 = var20_20.getLerpedPos(var2_2);
            wz.i var26_26 = this.F.computeIfAbsent(var20_20, (Function<Object, wz.i>)rg::t);
            var26_26.d(var23_23, var20_20.isInSneakingPose(), var24_24, var20_20.isGliding(), rg.v(var20_20), var25_25);
            boolean var27_27 = rg.k(var3_3, var20_20);
            var26_26.A(var27_27);
            float var28_28 = wz.k(var20_20.elytraFlightController.leftWingRoll(var2_2));
            var6_6.add(var20_20);
            if (var9_9) {
                float var29_29 = bd.G(var26_26.N(), var20_20.isGliding(), (float)var20_20.getGlidingTicks() + var2_2);
                var26_26.S(bd.o(var26_26.Y(), var26_26.T(), var26_26.i(), var29_29));
                if (var14_14 >>> 24 == 0) continue;
                bd.c var30_31 = bd.L(var26_26.Z() + bd.O(var20_20.getId()), var26_26.Y(), var26_26.T(), var26_26.i(), var29_29, var28_28, var26_26.a(), var26_26.X());
                var5_5.add(new g(ModelVisualRenderer.snapshot((Entity)var20_20, (float)var2_2), (bd.c)var30_31, var8_8, var14_14));
                if (var21_21) {
                    var11_11.add(var20_20.getId());
                }
                if (var20_20 != var3_3.player) continue;
                var12_12 = var21_21;
                var13_13 = var27_27;
                continue;
            }
            EntityRenderState var29_30 = ModelVisualRenderer.snapshot((Entity)var20_20, (float)var2_2);
            MatrixStack.Entry var30_31 = ModelVisualRenderer.bodyPose((EntityRenderState)var29_30, (MatrixStack)this.m);
            boolean var31_32;
            if (var29_30 instanceof BipedEntityRenderState && ((BipedEntityRenderState)var29_30).isInSneakingPose) {
                var31_32 = true;
            } else {
                var31_32 = false;
            }
            float var32_33 = var30_31 == null ? var26_26.N() : bd.G(var26_26.N(), var20_20.isGliding(), (float)var20_20.getGlidingTicks() + var2_2);
            wz.e var33_35 = wz.R(var26_26.T(), var32_33, (float)var20_20.getGlidingTicks() + var2_2, var20_20.getPitch(var2_2), var28_28, var26_26.a(), var26_26.X());
            wz.j var34_36 = wz.L(var23_23, var26_26.Y(), var26_26.T(), var32_33, var28_28, var26_26.a(), var26_26.X());
            Vec3d var35_37 = var30_31 == null ? var25_25 : var3_3.gameRenderer.getCamera().getCameraPos();
            Matrix4f var36_38 = var30_31 == null ? wz.e(var33_35, var22_22, var23_23, var26_26.Y(), var8_8, -1) : new Matrix4f((Matrix4fc)var30_31.getPositionMatrix()).mul((Matrix4fc)wz.F(var33_35, var23_23, var26_26.Y(), var8_8, -1, var31_32));
            Matrix4f var37_39 = var30_31 == null ? wz.e(var33_35, var22_22, var23_23, var26_26.Y(), var8_8, 1) : new Matrix4f((Matrix4fc)var30_31.getPositionMatrix()).mul((Matrix4fc)wz.F(var33_35, var23_23, var26_26.Y(), var8_8, 1, var31_32));
            var4_4.add(new b(wz.Y(var35_37, var36_38, -1, var34_36, var17_17, var18_18, var8_8), wz.Y(var35_37, var37_39, 1, var34_36, var17_17, var18_18, var8_8)));
            if (var21_21) {
                var11_11.add(var20_20.getId());
            }
            if (var20_20 != var3_3.player) continue;
            var12_12 = var21_21;
            var13_13 = var27_27;
        }
        this.F.keySet().removeIf((Predicate<Object>)(o -> rg.B(var6_6, o)));
        this.a = var3_3.world;
        this.G = List.copyOf(var4_4);
        this.D = List.copyOf(var5_5);
        this.l(var11_11);
        if (var12_12 != this.g) {
            this.g = var12_12;
            BlacklistLog.info((String)"Wings", (String)(var12_12 != false ? "Replacing your elytra with " + var1_1.style() + " wings; native elytra layer " + (this.S.containsKey(var3_3.player.getId()) != false ? "skipped and cape shown" : "not found in this frame's world states, so it still draws") : "Stopped replacing your elytra (first person, elytra off or wings hidden)"), (Object[])new Object[0]);
        }
        if (var13_13 != this.r) {
            this.r = var13_13;
            if (var13_13) {
                BlacklistLog.debug((String)"Wings", (String)"Rocket boost: power strokes on your wings", (Object[])new Object[0]);
            }
        }
    }

    private void l(Set<Integer> set) {
        if (set.isEmpty()) {
            return;
        }
        Set set2 = Collections.newSetFromMap(new IdentityHashMap());
        HashMap<Integer, EntityRenderState> hashMap = new HashMap<Integer, EntityRenderState>();
        for (EntityRenderState entityRenderState : VisualRuntime.levelEntityStates()) {
            if (!(entityRenderState instanceof PlayerEntityRenderState)) continue;
            PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)entityRenderState;
            if (!set.contains(playerEntityRenderState.id)) continue;
            set2.add(entityRenderState);
            hashMap.put(playerEntityRenderState.id, entityRenderState);
        }
        this.T = set2;
        this.S = hashMap;
    }

    private static boolean v(PlayerEntity playerEntity) {
        return !playerEntity.isOnGround() && !playerEntity.hasVehicle() && !playerEntity.isClimbing() && !playerEntity.isGliding();
    }

    /*
     * Unable to fully structure code
     */
    public boolean renderDragon(MatrixStack var1_1, RenderBatch var2_2) {
        if (this.a != MinecraftClient.getInstance().world || this.D.isEmpty()) {
            return false;
        }
        if (this.C == null) {
            this.C = bd.q.c();
            BlacklistLog.info((String)"Wings", (String)"Ender Dragon wing parts ready from the vanilla layer definition; texture={}", (Object[])new Object[]{bd.b});
        }
        long var3_3 = RenderProfiler.begin();
        boolean var5_4 = false;
        for (g var7_6 : this.D) {
            MatrixStack.Entry var8_7 = ModelVisualRenderer.bodyPose((EntityRenderState)var7_6.g, (MatrixStack)var1_1);
            if (var8_7 == null) continue;
            this.Q.peek().copy(var8_7);
            this.C.b(var7_6.C);
            EntityRenderState var11_10 = var7_6.g;
            boolean var9_8;
            if (var11_10 instanceof BipedEntityRenderState && ((BipedEntityRenderState)var11_10).isInSneakingPose) {
                var9_8 = true;
            } else {
                var9_8 = false;
            }
            this.C.t(this.Q, var2_2.getBuffer(bd.Q(var7_6.i)), var7_6.Q, var9_8, var7_6.g.light, var7_6.i);
            var5_4 = true;
        }
        RenderProfiler.end((String)"Wings Ender Dragon attachment and submission", (long)var3_3);
        return var5_4;
    }

    public void render(Render3D render3D, RenderBatch renderBatch) {
        if (this.a != MinecraftClient.getInstance().world) {
            return;
        }
        for (wz.u u2 : wz.u.values()) {
            for (b b3 : this.G) {
                wz.O((GeometrySink)render3D, b3.r, u2);
                wz.O((GeometrySink)render3D, b3.M, u2);
            }
            renderBatch.draw();
        }
    }

    public boolean glowing() {
        return this.a == MinecraftClient.getInstance().world && this.G.stream().anyMatch(b3 -> wz.R(b3.r));
    }

    public void renderGlow(Render3D render3D, RenderBatch renderBatch) {
        if (!this.glowing()) {
            return;
        }
        for (b b3 : this.G) {
            wz.P(render3D, b3.r);
            wz.P(render3D, b3.M);
        }
        renderBatch.draw();
    }

    /*
     * Enabled aggressive block sorting
     */
    public WingPair.MenuWearer menuWearer(WingPair.MenuWearer menuWearer) {
        f f2;
        if (menuWearer instanceof f) {
            f f3 = (f)menuWearer;
            if (f3.Y == this) {
                f2 = menuWearer;
                return f2;
            }
        }
        f2 = new f(this);
        return f2;
    }

    private static /* synthetic */ boolean B(Set set, Object object) {
        return !set.contains(object);
    }

    private static /* synthetic */ wz.i t(Object object) {
        return new wz.i();
    }

    private static final class g {
        private final EntityRenderState g;
        private final bd.c C;
        private final float Q;
        private final int i;

        private g(EntityRenderState entityRenderState, bd.c c2, float f2, int n2) {
            this.g = entityRenderState;
            this.C = c2;
            this.Q = f2;
            this.i = n2;
        }




        public EntityRenderState r() {
            return this.g;
        }

        public bd.c e() {
            return this.C;
        }

        public float size() {
            return this.Q;
        }

        public int S() {
            return this.i;
        }
    }

    private static final class b {
        private final wz.n r;
        private final wz.n M;

        private b(wz.n n2, wz.n n3) {
            this.r = n2;
            this.M = n3;
        }




        public wz.n J() {
            return this.r;
        }

        public wz.n L() {
            return this.M;
        }
    }

    private static final class f
    implements WingPair.MenuWearer {
        private final rg Y;
        private final wz.i S = new wz.i();
        private bd.q m;

        f(rg rg2) {
            this.Y = rg2;
        }

        public WingPair.MenuFrame advance(float f2, float f3, boolean bl) {
            this.S.d(f2, false, f3, false, false, Vec3d.ZERO);
            bd.c c2 = null;
            if (bl) {
                if (this.m == null) {
                    this.m = bd.q.c();
                }
                this.S.S(bd.o(this.S.Y(), 0.0f, 0.0f, 0.0f));
                c2 = bd.A(this.S.Z(), this.S.Y(), 0.0f, 0.0f, 0.0f);
            }
            return new k(this.S.Y(), this.m, c2);
        }
    }

    public static final class k
   
    implements WingPair.MenuFrame {
        private final float v;
        private final bd.q G;
        private final bd.c P;

        public k(float f2, bd.q q2, bd.c c2) {
            this.v = f2;
            this.G = q2;
            this.P = c2;
        }

        public void luminous(MenuPicture menuPicture, Matrix4f matrix4f, float f2, float f3, int n2, int n3) {
            wz.e e2 = wz.d(0.0f, 0.0f, 0.0f, 0.0f);
            wz.j j2 = wz.D(f2, this.v, 0.0f, 0.0f);
            wz.n[] nArray = new wz.n[2];
            int n4 = -1;
            int n5 = 0;
            while (n4 <= 1) {
                Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrix4f).mul((Matrix4fc)wz.F(e2, f2, this.v, f3, n4, false));
                nArray[n5] = wz.Y(Vec3d.ZERO, matrix4f2, n4, j2, n2, n3, f3);
                n4 += 2;
                ++n5;
            }
            for (wz.u u2 : wz.u.values()) {
                for (wz.n n6 : nArray) {
                    wz.O((GeometrySink)menuPicture, n6, u2);
                }
            }
        }

        public MenuPicture.Native dragon(float f2, int n2, int n3) {
            if (this.G == null || this.P == null) {
                return null;
            }
            bd.q q2 = this.G;
            bd.c c2 = this.P;
            return new MenuPicture.Native(bd.Q(n2), (entry, vertexConsumer) -> {
                MatrixStack matrixStack = new MatrixStack();
                matrixStack.peek().copy(entry);
                q2.b(c2);
                q2.t(matrixStack, vertexConsumer, f2, false, n3, n2);
            });
        }




        public float walking() {
            return this.v;
        }

        public bd.q E() {
            return this.G;
        }

        public bd.c e() {
            return this.P;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.KnifeKind
 *  com.blacklist.loader.KnifeSkins$Look
 *  com.blacklist.module.modules.render.FlameHands
 *  com.blacklist.module.modules.render.SwordModels
 *  com.blacklist.module.modules.render.ViewModel
 *  com.blacklist.render.HandPlacement
 *  com.blacklist.render.Poses
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.effect.weapon.WeaponTrailRenderer
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector2f
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.Swings;
import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.KnifeSkins;
import com.blacklist.loader.features.render.bb;
import com.blacklist.loader.features.render.be;
import com.blacklist.loader.features.render.bf;
import com.blacklist.loader.features.render.bm;
import com.blacklist.loader.features.render.e;
import com.blacklist.loader.features.render.g5;
import com.blacklist.loader.features.render.go;
import com.blacklist.loader.features.render.i;
import com.blacklist.loader.features.render.j;
import com.blacklist.loader.features.render.o;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.render.HandPlacement;
import com.blacklist.render.Poses;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import com.blacklist.render.effect.weapon.WeaponTrailRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.SwingAnimationType;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.LimbAnimator;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class rc {
    static final float j = (float)(Math.tan(Math.toRadians(35.0)) / (0.75 * Math.tan(Math.toRadians(34.0))));
    static final float[][] D = new float[][]{{0.36f, 0.16f, 0.78f, 1.0f, 0.25f, 0.78f, 0.2f, 0.82f, 1.0f}, {0.42f, 0.14f, 0.8f, 0.85f, 0.2f, 0.95f, 0.55f, 0.4f, 1.0f}, {0.62f, 0.07f, 0.25f, 1.0f, 0.42f, 0.55f, 1.0f, 0.7f, 0.3f}, {0.12f, 0.25f, 0.7f, 0.15f, 0.85f, 1.0f, 0.7f, 0.95f, 1.0f}, {0.28f, 0.31f, 0.36f, 0.62f, 0.68f, 0.78f, 0.92f, 0.95f, 1.0f}};
    private static final float[] K = new float[]{1.3f, 1.0f, 1.9f};
    private static final float[] N = new float[]{0.011f, -0.017f, 0.007f};
    private static final float[] z = new float[]{-0.031f, -0.052f, -0.095f};
    private static final float Y = 1.0E-6f;
    private static final boolean S = true;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean Y(o o2, KnifeSkins.Look look, AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, ItemStack itemStack, float f2, float f3, float f4, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n2) {
        int n3;
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        KnifeKind knifeKind = look.kind();
        i i2 = be.s(knifeKind, bl = abstractClientPlayerEntity.getSkin().model() == PlayerSkinType.SLIM);
        if (i2 == null) {
            return false;
        }
        Arm arm2 = hand == Hand.MAIN_HAND ? abstractClientPlayerEntity.getMainArm() : abstractClientPlayerEntity.getMainArm().getOpposite();
        int n4 = n3 = arm2 == Arm.RIGHT ? 1 : -1;
        if (knifeKind.nativeSwing()) {
            return rc.t(abstractClientPlayerEntity, hand, arm2, n3, itemStack, f2, f3, f4, matrixStack, orderedRenderCommandQueue, n2, o2, look, i2);
        }
        j j2 = o2.X(hand);
        if (abstractClientPlayerEntity.isUsingItem() || !minecraftClient.isWindowFocused()) {
            j2.G();
        }
        double d2 = VisualClock.tickTime() + (double)Math.clamp(f4, 0.0f, 1.0f) * 0.05;
        j.p p2 = j2.b(o2.b(hand, itemStack), knifeKind, d2, f2, look.idle());
        if (knifeKind == KnifeKind.M9) com.blacklist.loader.WorldSmoke.m9Rendered(p2.T);
        Matrix4f[] matrix4fArray = o2.J(hand).K(i2, knifeKind, p2, n3, look.scale(), d2);
        Vector3f vector3f = new Vector3f((float)n3 * look.x(), look.y() + p2.X, look.z());
        Vector3f vector3f2 = matrix4fArray[0].transformPosition(new Vector3f((float)n3 * knifeKind.gripX, knifeKind.gripY, knifeKind.gripZ));
        matrixStack.push();
        try {
            int n5;
            rc.A(matrixStack, hand, n3, new Vector3f((Vector3fc)vector3f2).add((Vector3fc)vector3f).mul(j, j, 1.0f));
            matrixStack.scale(j, j, 1.0f);
            matrixStack.translate(vector3f.x, vector3f.y, vector3f.z);
            if (!abstractClientPlayerEntity.isInvisible()) {
                matrixStack.push();
                try {
                    Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)matrix4fArray[1]);
                    matrixStack.scale(0.72f, 0.72f, 0.72f);
                    rc.W(abstractClientPlayerEntity, hand, arm2, n3, knifeKind, matrixStack, orderedRenderCommandQueue, n2);
                }
                finally {
                    matrixStack.pop();
                }
            }
            Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)matrix4fArray[0]);
            for (n5 = 0; n5 < i2.Z().size(); ++n5) {
                i.l l5 = i2.Z().get(n5);
                matrixStack.push();
                try {
                    Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)matrix4fArray[n5 + 2]);
                    HandPlacement.captureMesh((Hand)hand, (n3 < 0 ? 1 : 0) != 0, (MatrixStack)matrixStack, (float[])l5.T(), (int)n3);
                    if (l5.k().equals("blade")) {
                        WeaponTrailRenderer.knife((Hand)hand, (ItemStack)itemStack, (float[])l5.T(), (int)n3, (MatrixStack)matrixStack, (float)f2, (p2.T == 3 ? 1 : 0) != 0, (OrderedRenderCommandQueue)orderedRenderCommandQueue);
                    }
                    if (l5.r() && look.finish() != 6) {
                        int n6 = LightmapTextureManager.pack(Math.max(LightmapTextureManager.getBlockLightCoordinates(n2), 11), LightmapTextureManager.getSkyLightCoordinates(n2));
                        if (look.finish() == 5 && be.emeraldAvailable()) {
                            orderedRenderCommandQueue.submitCustom(matrixStack, rc.Y(be.emeraldTexture(), look.glint() && itemStack.hasGlint()),
                                    (entry, vertices) -> emerald(l5, entry, rc.R(entry), vertices, n6, n3));
                        } else {
                            float[] fArray = D[look.finish() >= 0 && look.finish() < D.length ? look.finish() : 0];
                            orderedRenderCommandQueue.submitCustom(matrixStack, rc.Y(be.A(0), look.glint() && itemStack.hasGlint()), (entry, vertexConsumer) -> rc.c(l5, entry, (Vector3fc)rc.R(entry), vertexConsumer, n6, n3, 0, fArray, d2));
                            for (int i3 = 1; i3 <= 2; ++i3) {
                                int n7 = i3;
                                orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, RenderLayers.eyes(be.A(i3)), (entry, vertexConsumer) -> rc.c(l5, entry, (Vector3fc)rc.R(entry), vertexConsumer, n6, n3, n7, fArray, d2));
                            }
                        }
                    } else {
                        orderedRenderCommandQueue.submitCustom(matrixStack, rc.Y(be.e(knifeKind), look.glint() && itemStack.hasGlint()), (entry, vertexConsumer) -> rc.f(l5, entry, vertexConsumer, n2, n3, false));
                    }
                    if (!look.glint() || !itemStack.hasGlint()) continue;
                    orderedRenderCommandQueue.getBatchingQueue(2).submitCustom(matrixStack, rc.S(), (entry, vertexConsumer) -> rc.f(l5, entry, vertexConsumer, n2, n3, true));
                    continue;
                }
                finally {
                    matrixStack.pop();
                }
            }
            n5 = 1;
            return n5 != 0;
        }
        finally {
            matrixStack.pop();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean t(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, Arm arm2, int n2, ItemStack itemStack, float f2, float f3, float f4, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n3, o o2, KnifeSkins.Look look, i i2) {
        boolean bl = abstractClientPlayerEntity.isUsingItem() && abstractClientPlayerEntity.getActiveHand() == hand && !SwordModels.borrowsSwordModel((ItemStack)itemStack);
        KnifeKind knifeKind = look.kind();
        if (bl) {
            o2.c(hand, itemStack, knifeKind);
        }
        if (bl || abstractClientPlayerEntity.isUsingRiptide() || Swings.animation((ItemStack)itemStack).type() != SwingAnimationType.WHACK) {
            if (knifeKind == KnifeKind.SILICONE) {
                o2.m(hand).clear();
            }
            return false;
        }
        matrixStack.push();
        try {
            bm bm2;
            Object object;
            go go2;
            double d2 = VisualClock.tickTime() + (double)Math.clamp(f4, 0.0f, 1.0f) * 0.05;
            float f5 = 0.0f;
            Vector2f vector2f = null;
            if (knifeKind == KnifeKind.LEDGER || knifeKind == KnifeKind.SILICONE) {
                go2 = o2.H(hand);
                object = o2.b(hand, itemStack);
                boolean bl2 = !SwordModels.continues((ItemStack)itemStack, (ItemStack)abstractClientPlayerEntity.getStackInHand(hand));
                float f6 = go2.Q(object, f3, bl2);
                float f7 = look.scale();
                boolean bl3 = Swings.arm((LivingEntity)abstractClientPlayerEntity) == hand;
                int n4 = Swings.time((LivingEntity)abstractClientPlayerEntity);
                if (knifeKind == KnifeKind.LEDGER) {
                    go2.p(bl3, n4, d2);
                    f5 = (float)n2 * go2.R(d2);
                    bm2 = bf.g(n2, f6, f7);
                } else {
                    float f8 = o2.m(hand).i(object, bl3 && !bl2, n4, d2);
                    LimbAnimator limbAnimator = abstractClientPlayerEntity.limbAnimator;
                    boolean bl4 = !bl2 && abstractClientPlayerEntity.isOnGround() && !abstractClientPlayerEntity.hasVehicle() && !abstractClientPlayerEntity.isTouchingWater();
                    vector2f = bb.n(f8, limbAnimator.getAnimationProgress(f4), bl4 ? limbAnimator.getAmplitude(f4) : 0.0f);
                    bm2 = bf.S(n2, f6, f7);
                }
            } else {
                bm2 = bf.p(n2, f2, f3);
            }
            Vector3f offset = new Vector3f((float)n2 * look.x(), look.y(), look.z());
            rc.A(matrixStack, hand, n2, bm2.c().getTranslation(new Vector3f()).add(offset));
            matrixStack.translate(offset.x, offset.y, offset.z);
            if (knifeKind == KnifeKind.WATCH) {
                object = o2.X(hand);
                if (!MinecraftClient.getInstance().isWindowFocused()) {
                    ((j)object).G();
                }
                e.j j2 = o2.b(hand).z(((j)object).b(o2.b(hand, itemStack), knifeKind, d2, f2, false), d2);
                bm2 = bf.z(bm2, n2, j2.b(), j2.c());
            }
            if (!abstractClientPlayerEntity.isInvisible()) {
                matrixStack.push();
                try {
                    Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)bm2.I());
                    matrixStack.scale(0.72f, 0.72f, 0.72f);
                    rc.W(abstractClientPlayerEntity, hand, arm2, n2, knifeKind, matrixStack, orderedRenderCommandQueue, n3);
                }
                finally {
                    matrixStack.pop();
                }
            }
            Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)bm2.c());
            object = vector2f;
            for (i.l l5 : i2.Z()) {
                matrixStack.push();
                try {
                    if (l5.k().equals("case")) {
                        bf.r(matrixStack, look.scale());
                    }
                    int n5 = knifeKind == KnifeKind.LEDGER || l5.k().equals("case") ? 1 : n2;
                    HandPlacement.captureMesh((Hand)hand, (n2 < 0 ? 1 : 0) != 0, (MatrixStack)matrixStack, (float[])l5.T(), (int)n5);
                    if (object != null) {
                        Vector2f uv = (Vector2f)object;
                        orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entityTranslucent(be.e(knifeKind)), (arg_0, arg_1) -> rc.G(l5, n3, n2, uv, arg_0, arg_1));
                        continue;
                    }
                    if (f5 != 0.0f && l5.k().equals("swivel")) {
                        matrixStack.multiplyPositionMatrix((Matrix4fc)bf.Q(l5.e(), l5.L(), l5.K(), f5));
                    }
                    orderedRenderCommandQueue.submitCustom(matrixStack, rc.Y(be.e(knifeKind), look.glint() && itemStack.hasGlint()), (entry, vertexConsumer) -> rc.f(l5, entry, vertexConsumer, n3, n5, false));
                    if (!look.glint() || !itemStack.hasGlint()) continue;
                    orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, rc.S(), (entry, vertexConsumer) -> rc.f(l5, entry, vertexConsumer, n3, n5, true));
                }
                finally {
                    matrixStack.pop();
                }
            }
            boolean bl5 = true;
            return bl5;
        }
        finally {
            matrixStack.pop();
        }
    }

    static void Y(i.l l5, MatrixStack.Entry entry, Vector3fc vector3fc, VertexConsumer vertexConsumer, int n2, int n3, Vector2f vector2f) {
        long l9 = RenderProfiler.begin();
        float[] fArray = l5.T();
        float f2 = vector2f.length();
        float f3 = f2 > 1.0E-5f ? 1.0f / f2 : 0.0f;
        float f4 = Math.min(f2, 1.25f) / 0.455f;
        float f5 = vector2f.x * f3;
        float f6 = vector2f.y * f3;
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f2 = new Vector3f();
        Vector3f vector3f3 = new Vector3f();
        for (int i2 = 0; i2 < fArray.length; i2 += 32) {
            for (int i3 = 0; i3 < 4; ++i3) {
                int n4 = i2 + i.p(n3, i3) * 8;
                vector3f.set(fArray[n4], fArray[n4 + 1], fArray[n4 + 2]);
                vector3f2.set(fArray[n4 + 5], fArray[n4 + 6], fArray[n4 + 7]);
                bb.n(f4, f5, f6, vector3f, vector3f2);
                vector3f.x *= (float)n3;
                vector3f2.x *= (float)n3;
                float f7 = vector3fc == null ? 1.0f : vector3f2.dot((Vector3fc)vector3f3.set(vector3fc).sub((Vector3fc)vector3f).normalize());
                float f8 = 1.0f - Math.abs(Math.clamp(f7, -1.0f, 1.0f));
                f8 *= f8;
                float f9 = 0.27f + 0.3f * Math.clamp(f7 * 3.0f, 0.0f, 1.0f) + 0.4f * f8;
                int n5 = rc.F(f9, 0.98f + 0.02f * f8, 0.41f + 0.44f * f8, 0.63f + 0.33f * f8);
                entry.getPositionMatrix().transformPosition(vector3f);
                entry.getNormalMatrix().transform(vector3f2).normalize();
                vertexConsumer.vertex(vector3f.x, vector3f.y, vector3f.z, n5, fArray[n4 + 3], fArray[n4 + 4], OverlayTexture.DEFAULT_UV, n2, vector3f2.x, vector3f2.y, vector3f2.z);
            }
        }
        rc.F(l9, fArray.length / 8);
    }

    private static void A(MatrixStack matrixStack, Hand hand, int n2, Vector3f vector3f) {
        ViewModel viewModel = ViewModel.getInstance();
        if (viewModel == null || !viewModel.isRuntimeActive()) {
            return;
        }
        viewModel.translate(matrixStack, hand, n2 < 0);
        matrixStack.translate(vector3f.x, vector3f.y, vector3f.z);
        viewModel.shapeItem(matrixStack, hand, n2 < 0);
        matrixStack.translate(-vector3f.x, -vector3f.y, -vector3f.z);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void W(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, Arm arm2, int n2, KnifeKind knifeKind, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n3) {
        PlayerEntityRenderer<AbstractClientPlayerEntity> playerEntityRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(abstractClientPlayerEntity);
        matrixStack.push();
        try {
            boolean bl = abstractClientPlayerEntity.getSkin().model() == PlayerSkinType.SLIM;
            g5.l(matrixStack, knifeKind, n2, bl);
            Identifier identifier = abstractClientPlayerEntity.getSkin().body().texturePath();
            if (arm2 == Arm.RIGHT) {
                playerEntityRenderer.renderRightArm(matrixStack, orderedRenderCommandQueue, n3, identifier, abstractClientPlayerEntity.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
            } else {
                playerEntityRenderer.renderLeftArm(matrixStack, orderedRenderCommandQueue, n3, identifier, abstractClientPlayerEntity.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
            }
            PlayerEntityModel playerEntityModel = (PlayerEntityModel)playerEntityRenderer.getModel();
            HandPlacement.captureArm((Hand)hand, (n2 < 0 ? 1 : 0) != 0, (MatrixStack)matrixStack, (ModelPart)(arm2 == Arm.RIGHT ? playerEntityModel.rightArm : playerEntityModel.leftArm));
            FlameHands.capture((Arm)arm2, (MatrixStack)matrixStack, (OrderedRenderCommandQueue)orderedRenderCommandQueue, (boolean)true);
        }
        finally {
            matrixStack.pop();
        }
    }

    private static void f(i.l l5, MatrixStack.Entry entry, VertexConsumer vertexConsumer, int n2, int n3, boolean bl) {
        long l9 = RenderProfiler.begin();
        float[] fArray = l5.T();
        Vector3f vector3f = bl ? null : rc.R(entry);
        Vector3f vector3f2 = new Vector3f();
        Vector3f vector3f3 = new Vector3f();
        int n4 = 0;
        for (int i2 = 0; i2 < fArray.length; i2 += 32) {
            if (vector3f != null && !rc.G(fArray, i2, n3, (Vector3fc)vector3f)) continue;
            for (int i3 = 0; i3 < 4; ++i3) {
                int n5 = i2 + i.p(n3, i3) * 8;
                rc.D(vertexConsumer, entry, vector3f2, vector3f3, fArray, n5, n3, -1, bl ? (float)n3 * fArray[n5] : fArray[n5 + 3], bl ? fArray[n5 + 1] : fArray[n5 + 4], n2);
            }
            n4 += 4;
        }
        rc.F(l9, n4);
    }

    static void c(i.l l5, MatrixStack.Entry entry, Vector3fc vector3fc, VertexConsumer vertexConsumer, int n2, int n3, int n4, float[] fArray, double d2) {
        long l9 = RenderProfiler.begin();
        float[] fArray2 = l5.T();
        float[] fArray3 = l5.N();
        float[] fArray4 = l5.Q();
        int[] nArray = l5.X();
        float f2 = K[n4];
        float f3 = (float)(d2 * (double)N[n4] % 1.0) + (n4 == 1 ? 0.37f : 0.0f);
        float f4 = (float)(d2 * (double)z[n4] % 1.0);
        float f5 = (float)(d2 % 3600.0);
        float f6 = n4 == 1 ? f5 * 1.3f : f5 * 3.1f;
        float f7 = (float)Math.cos(f6);
        float f8 = (float)Math.sin(f6);
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f2 = new Vector3f();
        int n5 = 0;
        for (int i2 = 0; i2 < fArray2.length; i2 += 32) {
            if (vector3fc != null && !rc.G(fArray2, i2, n3, vector3fc)) continue;
            n5 += 4;
            for (int i3 = 0; i3 < 4; ++i3) {
                int n6;
                float var32_30;
                int n7 = i2 + i.p(n3, i3) * 8;
                float f9 = fArray3[n7 / 4];
                float f10 = fArray3[n7 / 4 + 1];
                if (n4 == 0) {
                    var32_30 = 1.25f * (float)(nArray[n7 / 8] & 0xFF) / 255.0f;
                    n6 = rc.F(1.0f, fArray[0] * var32_30, fArray[1] * var32_30, fArray[2] * var32_30);
                } else if (n4 == 1) {
                    var32_30 = 0.5f + 0.5f * (fArray4[n7 / 2] * f7 - fArray4[n7 / 2 + 1] * f8);
                    n6 = rc.F(0.85f, fArray[3] + (fArray[6] - fArray[3]) * var32_30, fArray[4] + (fArray[7] - fArray[4]) * var32_30, fArray[5] + (fArray[8] - fArray[5]) * var32_30);
                } else {
                    n6 = rc.F(0.75f + 0.25f * (fArray4[n7 / 2 + 2] * f7 - fArray4[n7 / 2 + 3] * f8), 1.0f, 1.0f, 1.0f);
                }
                rc.D(vertexConsumer, entry, vector3f, vector3f2, fArray2, n7, n3, n6, f9 * f2 + f3, f10 * f2 + f4, n2);
            }
        }
        rc.F(l9, n5);
    }

    // Geometry-projected UVs share the same gemstone texture across every
    // knife without duplicating either the mesh or its inspect animation.
    private static final java.util.Map<i.l, float[]> EMERALD_UV = new java.util.WeakHashMap<>();

    static void clearEmeraldUvCache() { EMERALD_UV.clear(); }

    static float[] emeraldUv(i.l part) {
        return EMERALD_UV.computeIfAbsent(part, key -> {
            float[] projected = key.N();
            float maxX = 0.0001f, maxY = 0.0001f;
            for (int i = 0; i < projected.length; i += 2) {
                maxX = Math.max(maxX, projected[i]);
                maxY = Math.max(maxY, projected[i + 1]);
            }
            float[] uv = new float[projected.length];
            for (int i = 0; i < projected.length; i += 2) {
                uv[i] = 0.01f + 0.98f * projected[i] / maxX;
                uv[i + 1] = 0.01f + 0.98f * projected[i + 1] / maxY;
            }
            return uv;
        });
    }

    private static void emerald(i.l part, MatrixStack.Entry entry, Vector3fc eye, VertexConsumer vertices, int light, int hand) {
        long started = RenderProfiler.begin();
        float[] mesh = part.T(), uv = emeraldUv(part);
        int[] shade = part.X();
        Vector3f position = new Vector3f(), normal = new Vector3f();
        int count = 0;
        for (int offset = 0; offset < mesh.length; offset += 32) {
            if (eye != null && !G(mesh, offset, hand, eye)) continue;
            for (int j = 0; j < 4; j++) {
                int vertex = offset + i.p(hand, j) * 8;
                D(vertices, entry, position, normal, mesh, vertex, hand, shade[vertex / 8],
                        uv[vertex / 4], uv[vertex / 4 + 1], light);
            }
            count += 4;
        }
        if (count > 0) com.blacklist.loader.WorldSmoke.emeraldRendered();
        F(started, count);
    }

    /** Draw the same meshes and materials in the small, interactive GUI preview. */
    public static boolean preparePreview(KnifeKind kind) {
        be.P();
        return be.z(kind) != null;
    }

    public static void renderPreview(KnifeKind kind, int finish, MatrixStack matrices,
                                     net.minecraft.client.render.VertexConsumerProvider.Immediate buffers) {
        i mesh = be.z(kind);
        if (mesh == null) return;
        double time = VisualClock.tickTime();
        for (i.l part : mesh.Z()) {
            if (part.r() && finish == 5 && be.emeraldAvailable()) {
                emerald(part, matrices.peek(), null, buffers.getBuffer(rc.Y(be.emeraldTexture(), false)), 0xF000F0, 1);
                buffers.draw();
            } else if (part.r() && finish != 6) {
                float[] palette = D[finish >= 0 && finish < D.length ? finish : 0];
                for (int layer = 0; layer < 3; layer++) {
                    RenderLayer type = layer == 0 ? rc.Y(be.A(0), false) : RenderLayers.eyes(be.A(layer));
                    c(part, matrices.peek(), null, buffers.getBuffer(type), 0xF000F0, 1, layer, palette, time);
                    buffers.draw();
                }
            } else {
                // The preview matrix is orthographic. Let the GPU perform culling
                // rather than using the first-person camera-space heuristic.
                float[] data = part.T();
                VertexConsumer vertices = buffers.getBuffer(rc.Y(be.e(kind), false));
                Vector3f position = new Vector3f(), normal = new Vector3f();
                for (int vertex = 0; vertex < data.length; vertex += 8)
                    D(vertices, matrices.peek(), position, normal, data, vertex, 1, -1,
                            data[vertex + 3], data[vertex + 4], 0xF000F0);
                buffers.draw();
            }
        }
        com.blacklist.loader.WorldSmoke.knifePreviewRendered();
    }

    private static Vector3f R(MatrixStack.Entry entry) {
        return rc.c((Matrix4fc)new Matrix4f((Matrix4fc)RenderSystem.getModelViewStack()).mul((Matrix4fc)entry.getPositionMatrix()));
    }

    static Vector3f c(Matrix4fc matrix4fc) {
        Vector3f vector3f = new Matrix4f(matrix4fc).invert().transformPosition(new Vector3f());
        return vector3f.isFinite() ? vector3f : null;
    }

    static boolean G(float[] fArray, int n2, int n3, Vector3fc vector3fc) {
        int n4 = n2 + i.p(n3, 0) * 8;
        int n5 = n2 + i.p(n3, 1) * 8;
        int n6 = n2 + i.p(n3, 2) * 8;
        int n7 = n2 + i.p(n3, 3) * 8;
        return rc.z(fArray, n4, n5, n6, n3, vector3fc) || rc.z(fArray, n6, n7, n4, n3, vector3fc);
    }

    private static boolean z(float[] fArray, int n2, int n3, int n4, int n5, Vector3fc vector3fc) {
        float f2;
        float f3;
        float f4 = fArray[n2 + 1];
        float f5 = fArray[n3 + 1] - f4;
        float f6 = fArray[n2 + 2];
        float f7 = fArray[n4 + 2] - f6;
        float f8 = fArray[n3 + 2] - f6;
        float f9 = fArray[n4 + 1] - f4;
        float f10 = f5 * f7 - f8 * f9;
        float f11 = (float)n5 * fArray[n2];
        float f12 = (float)n5 * fArray[n4] - f11;
        float f13 = (float)n5 * fArray[n3] - f11;
        float f14 = f8 * f12 - f13 * f7;
        float f15 = f13 * f9 - f5 * f12;
        float f16 = f10 * f10 + f14 * f14 + f15 * f15;
        if (f16 == 0.0f) {
            return false;
        }
        float f17 = vector3fc.x() - f11;
        float f18 = f10 * f17 + f14 * (f3 = vector3fc.y() - f4) + f15 * (f2 = vector3fc.z() - f6);
        return f18 >= 0.0f || f18 * f18 < 1.0E-6f * f16 * (f17 * f17 + f3 * f3 + f2 * f2);
    }

    private static void D(VertexConsumer vertexConsumer, MatrixStack.Entry entry, Vector3f vector3f, Vector3f vector3f2, float[] fArray, int n2, int n3, int n4, float f2, float f3, int n5) {
        entry.getPositionMatrix().transformPosition((float)n3 * fArray[n2], fArray[n2 + 1], fArray[n2 + 2], vector3f);
        entry.getNormalMatrix().transform((float)n3 * fArray[n2 + 5], fArray[n2 + 6], fArray[n2 + 7], vector3f2).normalize();
        vertexConsumer.vertex(vector3f.x, vector3f.y, vector3f.z, n4, f2, f3, OverlayTexture.DEFAULT_UV, n5, vector3f2.x, vector3f2.y, vector3f2.z);
    }

    private static void F(long l5, int n2) {
        if (l5 == 0L) {
            return;
        }
        RenderProfiler.add((String)"Sword Skins vertices", (long)n2);
        RenderProfiler.add((String)"Sword Skins emit (us)", (long)((System.nanoTime() - l5) / 1000L));
    }

    private static int F(float f2, float f3, float f4, float f5) {
        return Math.round(Math.clamp(f2, 0.0f, 1.0f) * 255.0f) << 24 | Math.round(Math.clamp(f3, 0.0f, 1.0f) * 255.0f) << 16 | Math.round(Math.clamp(f4, 0.0f, 1.0f) * 255.0f) << 8 | Math.round(Math.clamp(f5, 0.0f, 1.0f) * 255.0f);
    }

    private rc() {
    }

    private static RenderLayer Y(Identifier identifier, boolean bl) {
        return RenderLayers.entitySolid(identifier);
    }

    private static RenderLayer S() {
        return RenderLayers.glint();
    }

    private static /* synthetic */ void G(i.l l5, int n2, int n3, Vector2f vector2f, MatrixStack.Entry entry, VertexConsumer vertexConsumer) {
        rc.Y(l5, entry, (Vector3fc)rc.R(entry), vertexConsumer, n2, n3, vector2f);
    }
}


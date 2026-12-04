/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.DragonEntityModel;
import net.minecraft.client.model.ModelPart;

public final class bd {
    public static final Identifier b = Identifier.ofVanilla("textures/entity/enderdragon/dragon.png");
    public static final float V = 0.15f;
    public static final float T = 2.25f;
    public static final float K = 3.4f;
    public static final float F = 4.2f;
    public static final int N = 48;
    public static final float I = 50.0f;
    public static final float G = 64.0f;
    public static final float H = 34.0f;
    public static final float j = 10.0f;
    public static final float o = 20.0f;
    public static final float M = 14.0f;
    public static final float h = 13.0f;
    public static final float J = 14.0f;

    public static float Z(boolean bl) {
        return bl ? 4.2f : 3.4f;
    }

    public static float d(float f2) {
        return 2.1f + 4.0f * (float)Math.sqrt(2.0) * 0.15f * f2;
    }

    public static float o(float f2, float f3, float f4, float f5) {
        float f6 = bd.j(f2);
        float f7 = bd.j(f3);
        float f8 = bd.j(f4);
        float f9 = bd.j(f5);
        float f10 = 0.12566371f * (1.0f + 0.45f * f6 + 1.1f * f8) * (1.0f - 0.25f * f7);
        return bd.Q(f10, 0.09817477f, f9);
    }

    public static c A(float f2, float f3, float f4, float f5, float f6) {
        float f7 = bd.j(f3);
        float f8 = bd.j(f4);
        float f9 = bd.j(f5);
        float f10 = bd.j(f6);
        float f11 = bd.Q(-85.0f, -78.0f, f7);
        float f12 = -12.0f - 6.0f * f7 - 10.0f * f8 - 4.0f * f9 * (1.0f - f7);
        float f13 = -28.0f + 16.0f * f8;
        float f14 = -6.0f + 6.0f * f7 + 2.0f * f8;
        float f15 = (0.16f + 0.06f * f7 + 0.3f * f9 * (1.0f - 0.35f * f7)) * (1.0f - 0.6f * f8);
        f11 = bd.Q(f11, -85.0f, f10);
        f12 = bd.Q(f12, -8.0f, f10);
        f13 = bd.Q(f13, -4.0f, f10);
        f14 = bd.Q(f14, -5.0f, f10);
        f15 = bd.Q(f15, 0.1f, f10);
        return new c(bd.v(f11) - (float)Math.cos(f2) * 0.2f * f15, bd.v(f12) + (float)Math.sin(f2 - 0.6f) * 0.24f * f15, bd.v(f13) - (float)(Math.sin(f2) + 0.125) * 0.8f * f15, bd.v(f14) - (float)(Math.sin(f2 + 2.0f) + 0.5) * 0.75f * 0.6f * f15);
    }

    public static c L(float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9) {
        c c2 = bd.A(f2, f3, f4, f5, f6);
        float f10 = bd.j(f6);
        float f11 = bd.j(f7) * f10;
        float f12 = bd.j(f8) * f10;
        if (f11 == 0.0f && f12 == 0.0f) {
            return c2;
        }
        return new c(c2.q(), c2.s() - bd.v(34.0f * f11 + f12 * (14.0f + 13.0f * (float)Math.sin(f9))), c2.T() + bd.v(10.0f * f11), c2.G() + bd.v(-20.0f * f11 + 14.0f * f12 * (float)Math.cos(f9 - 0.55f)));
    }

    public static float G(float f2, boolean bl, float f3) {
        return bl ? f2 * Math.clamp(f3 * f3 / 100.0f, 0.0f, 1.0f) : f2;
    }

    public static float O(int n2) {
        double d2 = (double)n2 * 0.6180339887498949 % 1.0;
        return (float)((d2 < 0.0 ? d2 + 1.0 : d2) * 2.0 * Math.PI);
    }

    public static RenderLayer Q(int n2) {
        return n2 >>> 24 == 255 ? RenderLayers.entityCutoutNoCull(b) : RenderLayers.entityTranslucent(b);
    }

    private static float j(float f2) {
        return Math.clamp(f2, 0.0f, 1.0f);
    }

    private static float Q(float f2, float f3, float f4) {
        return f2 + (f3 - f2) * f4;
    }

    private static float v(float f2) {
        return f2 * ((float)Math.PI / 180);
    }

    private bd() {
    }

    public static final class c {
        private final float i;
        private final float I;
        private final float w;
        private final float y;

        public c(float f2, float f3, float f4, float f5) {
            this.i = f2;
            this.I = f3;
            this.w = f4;
            this.y = f5;
        }




        public float q() {
            return this.i;
        }

        public float s() {
            return this.I;
        }

        public float T() {
            return this.w;
        }

        public float G() {
            return this.y;
        }
    }

    public static final class q {
        private final ModelPart Z;
        private final ModelPart g;
        private final ModelPart O;
        private final ModelPart L;

        public q(ModelPart modelPart) {
            ModelPart modelPart2 = modelPart.getChild("body");
            this.Z = modelPart2.getChild("left_wing");
            this.g = this.Z.getChild("left_wing_tip");
            this.O = modelPart2.getChild("right_wing");
            this.L = this.O.getChild("right_wing_tip");
        }

        public static q c() {
            return new q(DragonEntityModel.createTexturedModelData().createModel());
        }

        public ModelPart l(int n2) {
            return n2 > 0 ? this.Z : this.O;
        }

        public void b(c c2) {
            this.Z.setOrigin(0.0f, 0.0f, 0.0f);
            this.O.setOrigin(0.0f, 0.0f, 0.0f);
            this.Z.setAngles(c2.q(), c2.s(), c2.T());
            this.O.setAngles(c2.q(), -c2.s(), -c2.T());
            this.g.setAngles(0.0f, 0.0f, c2.G());
            this.L.setAngles(0.0f, 0.0f, -c2.G());
        }

        public static void C(MatrixStack matrixStack, int n2, float f2, boolean bl) {
            matrixStack.translate((float)n2 * 2.25f / 16.0f, bd.Z(bl) / 16.0f, bd.d(f2) / 16.0f);
            float f3 = 0.15f * f2;
            matrixStack.scale(f3, f3, f3);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        public void t(MatrixStack matrixStack, VertexConsumer vertexConsumer, float f2, boolean bl, int n2, int n3) {
            for (int i2 = -1; i2 <= 1; i2 += 2) {
                matrixStack.push();
                try {
                    q.C(matrixStack, i2, f2, bl);
                    this.l(i2).render(matrixStack, vertexConsumer, n2, OverlayTexture.DEFAULT_UV, n3);
                    continue;
                }
                finally {
                    matrixStack.pop();
                }
            }
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.mixin.cosmetic.WalkModelPartAccess
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.g2;
import com.blacklist.mixin.cosmetic.WalkModelPartAccess;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;

public final class ru {
    public static final int X = 0;
    public static final int D = 1;
    public static final int r = 2;
    public static final int g = 3;
    public static final double N = 0.5;
    public static final double Mz = 2.5;
    public static final int Y = 0;
    public static final int H = 1;
    public static final int x = 2;
    public static final int MO = 3;
    public static final int P = 4;
    public static final int Z = 5;
    static final String G = "blacklist_boobs";
    static final String A = "blacklist_butt";
    static final int s = 2;
    static final float E = -2.0f;
    static final float t = 5.0f;
    static final int F = 4;
    static final float d = 1.7f;
    static final float h = (float)Math.toRadians(6.0);
    static final float K = 0.12f;
    static final float M7 = 0.06f;
    static final float m = 0.25f;
    static final float M = 1.0f;
    static final int k = 20;
    static final int y = 36;
    static final int f = 24;
    private static final Set<Direction> p = EnumSet.of(Direction.field_11043, Direction.field_11039, Direction.field_11034);
    private static final Set<Direction> a = EnumSet.of(Direction.field_11036);
    static final float Q = 11.5f;
    static final float R = 2.0f;
    static final int[][] c = new int[][]{{1, 9, 2, 6, -1, 2}, {3, 7, 0, 8, -1, 2}, {2, 8, 1, 7, 1, 4}, {3, 7, 2, 6, 3, 5}};
    static final int Mq = 8;
    static final float e = (float)Math.toRadians(8.0);
    static final float M1 = 0.45f;
    static final float j = 0.25f;
    static final float v = 0.35f;
    static final i C = new i("skin", 0.0f, 24, 40, 56, 104, 64);
    static final i Mk = new i("pants", 0.5f, 24, 72, 24, 104, 64);
    static final i o = new i("leggings", 1.0f, 24, 40, 24, 40, 32);
    static final i I = new i("chestplate", 2.0f, 72, 48, 64, 48, 32);
    private static final ru i = new ru();
    private static final float[] n = new float[5];
    static Function<ModelPart, Map<String, ModelPart>> b = modelPart -> ((WalkModelPartAccess)modelPart).blacklistWalkChildren();
    private final ModelPart z;
    private final ModelPart q;
    private final ModelPart W;
    private final ModelPart MR;
    private final ModelPart B;
    private final ModelPart[] S;
    private final float[] l;
    private final int[] MF;
    private final float u;
    private final boolean w;
    private final ModelPart[] T;
    private final List<ModelPart> V = new ArrayList<ModelPart>();
    private final i[] O;
    private ModelPart J;
    private ModelPart[] U = new ModelPart[0];
    private float Ml = -1.0f;
    private u L;
    Object Md;

    private ru() {
        this.B = null;
        this.MR = null;
        this.W = null;
        this.q = null;
        this.z = null;
        this.S = new ModelPart[0];
        this.l = new float[0];
        this.MF = new int[0];
        this.u = 64.0f;
        this.w = false;
        this.T = new ModelPart[0];
        this.O = new i[0];
    }

    private ru(int n2, ModelPart modelPart, ModelPart modelPart2, ModelPart modelPart3, ModelPart modelPart4, ModelPart modelPart5, ModelPart modelPart6) {
        this.z = modelPart;
        this.q = modelPart3;
        this.W = modelPart4;
        this.MR = modelPart5;
        this.B = modelPart6;
        boolean bl = this.w = n2 == 2;
        if (n2 == 2) {
            this.S = new ModelPart[]{modelPart};
            this.l = new float[]{1.0f};
            this.MF = new int[]{20};
            this.u = 32.0f;
            this.O = new i[]{I};
        } else if (n2 == 3) {
            this.S = new ModelPart[0];
            this.l = new float[0];
            this.MF = new int[0];
            this.u = 32.0f;
            this.O = new i[]{o};
        } else {
            i[] iArray;
            int[] nArray;
            float[] fArray;
            ModelPart[] ModelPartArray;
            if (modelPart2 != null) {
                ModelPart[] ModelPartArray2 = new ModelPart[2];
                ModelPartArray2[0] = modelPart;
                ModelPartArray = ModelPartArray2;
                ModelPartArray2[1] = modelPart2;
            } else {
                ModelPart[] ModelPartArray3 = new ModelPart[1];
                ModelPartArray = ModelPartArray3;
                ModelPartArray3[0] = modelPart;
            }
            this.S = ModelPartArray;
            if (modelPart2 != null) {
                float[] fArray2 = new float[2];
                fArray2[0] = 0.0f;
                fArray = fArray2;
                fArray2[1] = 0.25f;
            } else {
                float[] fArray3 = new float[1];
                fArray = fArray3;
                fArray3[0] = 0.0f;
            }
            this.l = fArray;
            if (modelPart2 != null) {
                int[] nArray2 = new int[2];
                nArray2[0] = 20;
                nArray = nArray2;
                nArray2[1] = 36;
            } else {
                int[] nArray3 = new int[1];
                nArray = nArray3;
                nArray3[0] = 20;
            }
            this.MF = nArray;
            this.u = 64.0f;
            if (modelPart5 != null || modelPart6 != null) {
                i[] iArray2 = new i[2];
                iArray2[0] = C;
                iArray = iArray2;
                iArray2[1] = Mk;
            } else {
                i[] iArray3 = new i[1];
                iArray = iArray3;
                iArray3[0] = C;
            }
            this.O = iArray;
        }
        this.T = new ModelPart[this.S.length];
    }

    public static void motion(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f2, float f3, float f4, float[] fArray) {
        if (f4 > 0.0f) {
            g2.K(playerLikeEntity, f2, f4, fArray);
            fArray[4] = ru.p(f4);
        }
        if (f3 > 0.0f && playerEntityRenderState.capeVisible) {
            ru.a(playerEntityRenderState, f3, fArray);
        }
    }

    static float p(float f2) {
        return 0.25f * Math.min(f2, 1.6f);
    }

    public static ru a(PlayerEntityModel playerEntityModel, ru ru2, int n2, float f2, float f3, float[] fArray) {
        if (ru2 == null) {
            if (n2 == 0 || f2 <= 0.0f && f3 <= 0.0f) {
                return null;
            }
            ru ru3 = ru2 = n2 == 1 ? new ru(n2, playerEntityModel.body, playerEntityModel.jacket, playerEntityModel.rightLeg, playerEntityModel.leftLeg, playerEntityModel.rightPants, playerEntityModel.leftPants) : new ru(n2, playerEntityModel.body, null, playerEntityModel.rightLeg, playerEntityModel.leftLeg, null, null);
        }
        return ru.g(ru2, f2, f3, fArray, n2 == 1 ? "skin" : (n2 == 2 ? "chestplate" : "leggings"));
    }

    public static ru D(ModelPart modelPart, ModelPart modelPart2, ModelPart modelPart3, PlayerEntityRenderState playerEntityRenderState, ru ru2, float f2, float f3, float f4) {
        if (ru2 == null) {
            if (f2 <= 0.0f && f3 <= 0.0f) {
                return null;
            }
            ru2 = new ru(1, modelPart, ru.z(modelPart, "jacket"), modelPart2, modelPart3, ru.z(modelPart2, "right_pants"), ru.z(modelPart3, "left_pants"));
        }
        ru.n[4] = f3 > 0.0f ? ru.p(f4) : 0.0f;
        ru2 = ru.g(ru2, f2, f3, n, "menu");
        if (f3 > 0.0f && playerEntityRenderState != null && ru2 != i) {
            ru.a(playerEntityRenderState, f3, n);
        }
        return ru2;
    }

    private static ModelPart z(ModelPart modelPart, String string) {
        return modelPart != null && modelPart.hasChild(string) ? modelPart.getChild(string) : null;
    }

    void f() {
        for (ModelPart modelPart : this.T) {
            if (modelPart == null) continue;
            modelPart.visible = false;
        }
        if (this.J != null) {
            this.J.visible = false;
        }
    }

    private static ru g(ru ru2, float f2, float f3, float[] fArray, String string) {
        try {
            ru2.E(f2, f3, fArray, string);
            return ru2;
        }
        catch (RuntimeException runtimeException) {
            for (ModelPart modelPart : ru2.T) {
                if (modelPart == null) continue;
                modelPart.visible = false;
            }
            if (ru2.J != null) {
                ru2.J.visible = false;
            }
            BlacklistLog.once((String)"Boobs", (String)("Boobs and butt unavailable on this " + string + " model; it stays flat"), (Throwable)runtimeException);
            return i;
        }
    }

    private void E(float f2, float f3, float[] fArray, String string) {
        boolean bl;
        boolean bl2;
        boolean bl3 = bl2 = this.T.length > 0 && f2 > 0.0f;
        if (bl2 && f2 != this.Ml) {
            boolean bl4 = this.Ml < 0.0f;
            this.l(f2);
            if (bl4) {
                BlacklistLog.info((String)"Boobs", (String)"Installed on a {} model at size {}", (Object[])new Object[]{string, Float.valueOf(f2)});
            }
        }
        float f4 = fArray == null ? 0.0f : fArray[0];
        float f5 = fArray == null ? 0.0f : fArray[1];
        float f6 = this.L == null ? 0.0f : Math.clamp(-(f4 * 0.05f + f5 * 0.2f), -this.L.M(), this.L.k());
        for (ModelPart modelPart : this.T) {
            if (modelPart == null) continue;
            modelPart.visible = bl2;
            modelPart.originY = -f4;
        }
        for (ModelPart modelPart2 : this.V) {
            modelPart2.pitch = modelPart2.getDefaultTransform().pitch() + f6;
        }
        boolean bl5 = bl = this.O.length > 0 && f3 > 0.0f;
        if (bl && this.J == null) {
            this.c();
            BlacklistLog.info((String)"Boobs", (String)"Installed the butt on a {} model at size {}", (Object[])new Object[]{string, Float.valueOf(f3)});
        }
        if (this.J == null) {
            return;
        }
        this.J.visible = bl;
        if (!bl) {
            return;
        }
        this.J.originY = fArray == null ? 0.0f : -fArray[2];
        this.J.originZ = fArray == null ? 0.0f : Math.min(-fArray[3], 0.45f * f3);
        float f7 = 0.5f * f3;
        float f8 = fArray == null ? 0.0f : fArray[4];
        for (int i2 = 0; i2 < this.U.length; ++i2) {
            ModelPart modelPart3 = this.U[i2];
            boolean bl6 = i2 % 2 == 0;
            modelPart3.yScale = modelPart3.zScale = f7;
            modelPart3.xScale = modelPart3.zScale;
            ModelPart modelPart4 = bl6 ? this.q : this.W;
            float f9 = modelPart3.pitch = modelPart4 == null ? 0.0f : f8 * modelPart4.pitch;
            if (this.O[i2 / 2] != Mk) continue;
            ModelPart modelPart5 = bl6 ? this.MR : this.B;
            modelPart3.visible = modelPart5 == null || modelPart5.visible;
        }
    }

    private void l(float f2) {
        u u2;
        this.L = u2 = ru.W(f2);
        this.V.clear();
        for (int i2 = 0; i2 < this.S.length; ++i2) {
            Map<String, ModelPart> map = this.w ? Map.of("plate", ru.s(-4, 8, u2, this.l[i2], this.MF[i2], this.u, 0.0f)) : Map.of("right", ru.s(-4, 4, u2, this.l[i2], this.MF[i2], this.u, u2.O()), "left", ru.s(0, 4, u2, this.l[i2], this.MF[i2], this.u, -u2.O()));
            this.V.addAll(map.values());
            ModelPart modelPart = new ModelPart(List.of(), map);
            modelPart.visible = false;
            b.apply(this.S[i2]).put(G, modelPart);
            this.T[i2] = modelPart;
        }
        this.Ml = f2;
    }

    private void c() {
        LinkedHashMap<String, ModelPart> linkedHashMap = new LinkedHashMap<String, ModelPart>();
        ModelPart[] ModelPartArray = new ModelPart[this.O.length * 2];
        for (int i2 = 0; i2 < this.O.length; ++i2) {
            ModelPartArray[2 * i2] = ru.s(this.O[i2], true);
            ModelPartArray[2 * i2 + 1] = ru.s(this.O[i2], false);
            linkedHashMap.put(this.O[i2].P() + "_right", ModelPartArray[2 * i2]);
            linkedHashMap.put(this.O[i2].P() + "_left", ModelPartArray[2 * i2 + 1]);
        }
        ModelPart modelPart = new ModelPart(List.of(), linkedHashMap);
        modelPart.visible = false;
        b.apply(this.z).put(A, modelPart);
        this.U = ModelPartArray;
        this.J = modelPart;
    }

    static u W(float f2) {
        float f3 = 5.0f * (float)Math.pow(f2, 0.45);
        float f4 = 1.7f * (float)Math.pow(f2, 0.73);
        float f5 = (float)Math.asin(Math.min(1.0f, f4 / f3));
        float f6 = h * Math.min(1.0f, f2);
        float f7 = (4.19f - 4.25f * (float)Math.sin(f6)) / (float)Math.cos(f6) - 0.25f * (float)Math.sqrt(2.0);
        float f8 = Math.max(0.0f, f7 / (float)Math.cos(f5) - 0.05f - f3 * (float)Math.tan(f5));
        float f9 = Math.clamp((float)Math.atan(Math.tan(f5) + (double)(f8 / (2.0f * f3))) - f5, 0.0f, 0.12f);
        float f10 = f3 * (float)Math.tan(f5 + f9) + 0.05f;
        float f11 = f10 <= f7 ? 0.12f : Math.clamp(f5 - (float)Math.acos(f7 / f10), 0.0f, 0.12f);
        int n2 = Math.max(1, (int)Math.ceil(f10 - 1.0E-4f));
        return new u(f3, f4, f5, n2, f10 / (float)n2, f6, f9, f11);
    }

    static ModelPart s(int n2, int n3, u u2, float f2, int n4, float f3, float f4) {
        int n5 = u2.x();
        float f5 = u2.q();
        ModelPart.Cuboid cuboid = new ModelPart.Cuboid(24 + n2 - n5, n4 + 2 - n5, n2, 0.0f, 0.0f, n3, f5, n5, f2, f2, f2, false, 64.0f, f3, p);
        ModelPart.Cuboid cuboid2 = new ModelPart.Cuboid(24 + n2 - n5 - n3, Math.round((float)(n4 + 2) + f5) - n5, n2, 0.0f, 0.0f, n3, f5, n5, f2, f2, f2, false, 64.0f, f3, a);
        ModelPart modelPart = new ModelPart(List.of(cuboid, cuboid2), Map.of());
        ModelTransform modelTransform = new ModelTransform(0.0f, 2.0f, -2.0f, -u2.p(), f4, 0.0f, 1.0f, 1.0f, u2.e());
        modelPart.setDefaultTransform(modelTransform);
        modelPart.setTransform(modelTransform);
        return modelPart;
    }

    static ModelPart s(i i2, boolean bl) {
        Object object;
        int n2 = bl ? i2.x() : i2.t();
        int n3 = bl ? i2.T() : i2.n();
        int n4 = bl ? -c[0][0] : c[0][1];
        float f2 = i2.d();
        ArrayList<ModelPart.Cuboid> arrayList = new ArrayList<ModelPart.Cuboid>();
        for (int i3 = 0; i3 < c.length; ++i3) {
            int[] quad = c[i3];
            int n5 = bl ? -quad[1] : quad[0];
            int n6 = bl ? -quad[0] : quad[1];
            int n7 = quad[2];
            int n8 = quad[3];
            int n9 = quad[4];
            int n10 = quad[5];
            int n11 = n6 - n5;
            int n12 = n8 - n7;
            int n13 = n10 - n9;
            int n14 = n2 + n4 - n6;
            int n15 = n3 + n7;
            List<Direction> list = i3 < 2 ? List.of(Direction.field_11035, Direction.field_11043, Direction.field_11039, Direction.field_11034, Direction.field_11033, Direction.field_11036) : List.of(Direction.field_11035, Direction.field_11039, Direction.field_11034, Direction.field_11033, Direction.field_11036);
            for (Direction direction : list) {
                int n16;
                int n17;
                if (direction == Direction.field_11035) {
                    n17 = n14 - 2 * n13 - n11;
                    n16 = n15 - n13;
                } else if (direction == Direction.field_11043) {
                    n17 = n14 - n13;
                    n16 = n15 - n13;
                } else if (direction == Direction.field_11039) {
                    n17 = Math.clamp((long)(n14 + n11), n2, n2 + 8 - n13);
                    n16 = n15 - n13;
                } else if (direction == Direction.field_11034) {
                    n17 = Math.clamp((long)(n14 - n13), n2, n2 + 8 - n13) - n13 - n11;
                    n16 = n15 - n13;
                } else if (direction == Direction.field_11033) {
                    n17 = n14 - n13;
                    n16 = Math.clamp((long)n15, n3, n3 + 8 - n13);
                } else {
                    n17 = n14 - n13 - n11;
                    n16 = Math.clamp((long)(n3 + n8), n3, n3 + 8 - n13);
                }
                arrayList.add(new ModelPart.Cuboid(n17, n16, n5, (float)n7 - 4.0f, n9, n11, n12, n13, f2, f2, f2, false, 128.0f, 2 * i2.I(), EnumSet.of(direction)));
            }
        }
        ModelPart modelPart = new ModelPart(arrayList, Map.of());
        object = new ModelTransform(0.0f, 11.5f, 2.0f, 0.0f, bl ? -e : e, 0.0f, 0.5f, 0.5f, 0.5f);
        modelPart.setDefaultTransform((ModelTransform)object);
        modelPart.setTransform((ModelTransform)object);
        return modelPart;
    }

    static void a(PlayerEntityRenderState playerEntityRenderState, float f2, float[] fArray) {
        float f3;
        boolean bl;
        boolean bl2 = playerEntityRenderState.equippedChestStack != null && !playerEntityRenderState.equippedChestStack.isEmpty();
        boolean bl3 = bl = playerEntityRenderState.equippedLegsStack != null && !playerEntityRenderState.equippedLegsStack.isEmpty();
        float f4 = bl2 ? I.d() : (bl ? o.d() : Mk.d());
        float f5 = ru.c(f2, f4, fArray[2], fArray[3], fArray[4] * (f3 = Math.abs((float)Math.cos(playerEntityRenderState.limbSwingAnimationProgress * 0.6662f)) * 1.4f * Math.min(1.0f, playerEntityRenderState.limbSwingAmplitude)), bl2);
        float f6 = 2.0f * (f5 - 6.0f - playerEntityRenderState.field_53536);
        if (f6 > playerEntityRenderState.field_53537) {
            playerEntityRenderState.field_53537 = Math.min(150.0f, f6);
        }
    }

    static float c(float f2, float f3, float f4, float f5, float f6, boolean bl) {
        float f7 = bl ? -0.85f : 0.0f;
        float f8 = 2.0f + (bl ? 1.1f : 0.0f);
        float f9 = 0.5f * f2;
        float f10 = (float)Math.sin(e);
        float f11 = (float)Math.cos(e);
        double d2 = 0.0;
        for (int[] nArray : c) {
            for (float f12 : new float[]{f6, -f6}) {
                float f13 = (float)Math.cos(f12);
                float f14 = (float)Math.sin(f12);
                for (float f15 : new float[]{-((float)nArray[1] + f3), -((float)nArray[0] - f3)}) {
                    for (float f16 : new float[]{(float)nArray[2] - f3 - 4.0f, (float)nArray[3] + f3 - 4.0f}) {
                        float f17 = f15 * f9;
                        float f18 = f16 * f9;
                        float f19 = ((float)nArray[5] + f3) * f9;
                        float f20 = f18 * f13 - f19 * f14;
                        float f21 = f18 * f14 + f19 * f13;
                        float f22 = f17 * f10 + f21 * f11;
                        float f23 = 11.5f - f4 + f20;
                        float f24 = 2.0f - f5 + f22;
                        d2 = Math.max(d2, Math.toDegrees(Math.atan2(f24 - f8 + 0.35f, f23 - f7)));
                    }
                }
            }
        }
        return (float)d2;
    }

    static List<ModelPart> A(ru ru2) {
        return ru2 == null ? List.of() : Arrays.stream(ru2.T).filter(Objects::nonNull).toList();
    }

    static List<ModelPart> G(ru ru2) {
        return ru2 == null ? List.of() : List.of(ru2.U);
    }

    static final class i {
        private final String p;
        private final float O;
        private final int x;
        private final int t;
        private final int i;
        private final int s;
        private final int G;

        i(String string, float f2, int n2, int n3, int n4, int n5, int n6) {
            this.p = string;
            this.O = f2;
            this.x = n2;
            this.t = n3;
            this.i = n4;
            this.s = n5;
            this.G = n6;
        }




        public String P() {
            return this.p;
        }

        public float d() {
            return this.O;
        }

        public int x() {
            return this.x;
        }

        public int T() {
            return this.t;
        }

        public int t() {
            return this.i;
        }

        public int n() {
            return this.s;
        }

        public int I() {
            return this.G;
        }
    }

    static final class u {
        private final float U;
        private final float r;
        private final float k;
        private final int x;
        private final float n;
        private final float R;
        private final float w;
        private final float V;

        u(float f2, float f3, float f4, int n2, float f5, float f6, float f7, float f8) {
            this.U = f2;
            this.r = f3;
            this.k = f4;
            this.x = n2;
            this.n = f5;
            this.R = f6;
            this.w = f7;
            this.V = f8;
        }




        public float q() {
            return this.U;
        }

        public float L() {
            return this.r;
        }

        public float p() {
            return this.k;
        }

        public int x() {
            return this.x;
        }

        public float e() {
            return this.n;
        }

        public float O() {
            return this.R;
        }

        public float M() {
            return this.w;
        }

        public float k() {
            return this.V;
        }
    }
}


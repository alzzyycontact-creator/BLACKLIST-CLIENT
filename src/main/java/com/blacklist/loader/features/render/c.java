/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.cosmetic.CosmeticGeometry
 *  com.blacklist.loader.CrystalModels
 *  com.blacklist.loader.CrystalModels$Look
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.Render3D
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.cosmetic.CosmeticGeometry;
import com.blacklist.loader.CrystalModels;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class c
implements CrystalModels {
    private i Q;

    public void clear() {
        this.Q = null;
    }

    public boolean replaces(int n2) {
        i i2 = this.Q;
        return i2 != null && i2.a.stream().anyMatch(f2 -> f2.V == n2);
    }

    public void prepare(CrystalModels.Look look, IntUnaryOperator intUnaryOperator, float f2) {
        this.Q = null;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList<f> arrayList = new ArrayList<f>();
        for (Entity entity : minecraftClient.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity)) continue;
            EndCrystalEntity endCrystalEntity = (EndCrystalEntity)entity;
            if (entity.squaredDistanceTo(minecraftClient.player) > 9216.0) continue;
            if (arrayList.size() >= 128) break;
            float f3 = (float)endCrystalEntity.endCrystalAge + f2;
            double d2 = Math.sin((double)f3 * 0.2) / 2.0 + 0.5;
            double d3 = (d2 * d2 + d2) * 0.4 * look.bounce();
            Vec3d vec3d = endCrystalEntity.getLerpedPos(f2);
            Vec3d vec3d2 = vec3d.add(0.0, 1.2 + d3, 0.0);
            int n2 = look.original() ? ColorUtil.alpha((int)-3707905, (double)(look.opacity() / 100.0)) : intUnaryOperator.applyAsInt((int)(vec3d.x * 7.0 + vec3d.z * 13.0));
            arrayList.add(new f(endCrystalEntity.getId(), vec3d2, vec3d, f3, Math.toRadians((double)(f3 * 3.0f) * look.spin()), n2, look.base() == null ? endCrystalEntity.shouldShowBottom() : look.base().booleanValue()));
        }
        this.Q = new i(look.model(), look.scale(), look.rings(), look.glow(), List.copyOf(arrayList));
    }

    public boolean glowing() {
        return this.Q != null && this.Q.T && !this.Q.a.isEmpty();
    }

    public void render(Render3D render3D, boolean bl) {
        i i2 = this.Q;
        if (i2 == null || bl && !i2.T) {
            return;
        }
        for (f f2 : i2.a) {
            int n2 = f2.A;
            int n3 = ColorUtil.mix((int)n2, (int)ColorUtil.alpha((int)-1, (double)((double)(n2 >>> 24) / 255.0)), (double)0.35);
            CosmeticGeometry cosmeticGeometry = new CosmeticGeometry(render3D, f2.L, new Quaternionf(), i2.D, bl);
            if (!bl && f2.b) {
                CosmeticGeometry string = new CosmeticGeometry(render3D, f2.f, new Quaternionf(), 1.0, false);
                string.box(0.0, 0.125, 0.0, 0.375, 0.125, 0.375, -14278098);
                string.ring(0.27, 0.012, new Quaternionf(), n2);
            }
            switch (i2.N) {
                case "Gem": {
                    cosmeticGeometry.gem(0.13, 0.24, 0.07, -f2.e * 1.7, n3);
                    if (bl) break;
                    cosmeticGeometry.gem(0.36, 0.6, 0.22, f2.e, ColorUtil.fade((int)n2, (double)0.85));
                    break;
                }
                case "Orb": {
                    double d2 = 0.85 + 0.15 * Math.sin((double)f2.Q * 0.25);
                    cosmeticGeometry.ellipsoid(0.0, 0.0, 0.0, 0.15 * d2, 0.15 * d2, 0.15 * d2, n3);
                    if (bl) break;
                    cosmeticGeometry.ellipsoid(0.0, 0.0, 0.0, 0.42, 0.42, 0.42, ColorUtil.fade((int)n2, (double)0.7));
                    cosmeticGeometry.ring(0.48, 0.03, new Quaternionf().rotationY((float)f2.e).rotateX(0.35f), ColorUtil.mix((int)n2, (int)-1459895, (double)0.4));
                    break;
                }
                default: {
                    float f3 = (float)Math.sqrt(0.5);
                    Quaternionf quaternionf = new Quaternionf().rotationY((float)f2.e).rotateAxis(1.0471976f, f3, 0.0f, f3);
                    Quaternionf quaternionf2 = new Quaternionf((Quaternionfc)quaternionf).mul((Quaternionfc)new Quaternionf().setAngleAxis(1.0471976f, f3, 0.0f, f3).rotateY((float)f2.e * 1.4f));
                    CosmeticGeometry cosmeticGeometry2 = new CosmeticGeometry(render3D, f2.L, quaternionf2, i2.D, bl);
                    cosmeticGeometry2.box(0.0, 0.0, 0.0, 0.126, 0.126, 0.126, n3);
                    if (bl) break;
                    cosmeticGeometry2.box(0.0, 0.0, 0.0, 0.225, 0.225, 0.225, ColorUtil.fade((int)n2, (double)0.55));
                    CosmeticGeometry cosmeticGeometry3 = new CosmeticGeometry(render3D, f2.L, quaternionf, i2.D, false);
                    cosmeticGeometry3.box(0.0, 0.0, 0.0, 0.3, 0.3, 0.3, ColorUtil.fade((int)n2, (double)0.5));
                    int n4 = ColorUtil.mix((int)n2, (int)-1459895, (double)0.55);
                    for (int i3 = 0; i3 < 3; ++i3) {
                        for (int i4 = -1; i4 <= 1; i4 += 2) {
                            for (int i5 = -1; i5 <= 1; i5 += 2) {
                                double[] dArray = new double[3];
                                double[] dArray2 = new double[]{0.022, 0.022, 0.022};
                                dArray[(i3 + 1) % 3] = (double)i4 * 0.3;
                                dArray[(i3 + 2) % 3] = (double)i5 * 0.3;
                                dArray2[i3] = 0.322;
                                cosmeticGeometry3.box(dArray[0], dArray[1], dArray[2], dArray2[0], dArray2[1], dArray2[2], n4);
                            }
                        }
                    }
                }
            }
            if (!i2.d) continue;
            for (int i6 = 0; i6 < 2; ++i6) {
                cosmeticGeometry.ring(0.62 + (double)i6 * 0.1, 0.008, new Quaternionf().rotationY((float)(f2.e * (i6 == 0 ? 1.6 : -1.2) + (double)i6)).rotateX(0.5f + (float)i6 * 0.6f), ColorUtil.fade((int)n3, (double)0.9));
            }
        }
    }

    private static final class i {
        private final String N;
        private final double D;
        private final boolean d;
        private final boolean T;
        private final List<f> a;

        private i(String string, double d2, boolean bl, boolean bl2, List<f> list) {
            this.N = string;
            this.D = d2;
            this.d = bl;
            this.T = bl2;
            this.a = list;
        }




        public String x() {
            return this.N;
        }

        public double m() {
            return this.D;
        }

        public boolean S() {
            return this.d;
        }

        public boolean p() {
            return this.T;
        }

        public List<f> i() {
            return this.a;
        }
    }

    private static final class f {
        private final int V;
        private final Vec3d L;
        private final Vec3d f;
        private final float Q;
        private final double e;
        private final int A;
        private final boolean b;

        private f(int n2, Vec3d vec3d, Vec3d vec3d2, float f2, double d2, int n3, boolean bl) {
            this.V = n2;
            this.L = vec3d;
            this.f = vec3d2;
            this.Q = f2;
            this.e = d2;
            this.A = n3;
            this.b = bl;
        }




        public int T() {
            return this.V;
        }

        public Vec3d H() {
            return this.L;
        }

        public Vec3d x() {
            return this.f;
        }

        public float p() {
            return this.Q;
        }

        public double h() {
            return this.e;
        }

        public int R() {
            return this.A;
        }

        public boolean j() {
            return this.b;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.util.Arm
 *  net.minecraft.util.math.Direction
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.model.ModelTransform
 *  net.minecraft.client.model.Dilation
 *  net.minecraft.client.model.ModelPartBuilder
 *  net.minecraft.client.model.TexturedModelData
 *  net.minecraft.client.model.ModelData
 *  net.minecraft.client.model.ModelPartData
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.client.model.ModelPart$Quad
 *  net.minecraft.client.model.ModelPart$Vertex
 *  net.minecraft.client.model.ModelPart$Cuboid
 *  net.minecraft.util.math.RotationAxis
 *  org.joml.Quaternionfc
 */
package com.blacklist.cosmetic;

import com.blacklist.mixin.cosmetic.WalkModelPartAccess;
import com.blacklist.render.Poses;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Direction;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class WalkRig {
    private static final float c = 4.0f;
    private static final float o = 6.0f;
    private final ModelPart[] S;
    private final ModelPart[] J;
    private final ModelPart[] l;
    private final ModelPart[] W;
    private final boolean[] Y = new boolean[8];
    private final boolean[] b = new boolean[8];
    private boolean j;

    public WalkRig(PlayerEntityModel playerEntityModel) {
        this.S = new ModelPart[]{playerEntityModel.rightArm, playerEntityModel.leftArm, playerEntityModel.rightLeg, playerEntityModel.leftLeg, playerEntityModel.rightSleeve, playerEntityModel.leftSleeve, playerEntityModel.rightPants, playerEntityModel.leftPants};
        this.J = new ModelPart[4];
        this.l = new ModelPart[4];
        this.W = new ModelPart[8];
        for (int i = 0; i < 4; ++i) {
            float f = i < 2 ? 4.0f : 6.0f;
            Box box = Box.of(this.S[i]);
            if (box == null) continue;
            ModelPart modelPart = this.S[i + 4];
            Box box2 = modelPart.getDefaultTransform().equals((Object)ModelTransform.NONE) ? Box.of(modelPart) : null;
            LinkedHashMap<String, ModelPart> linkedHashMap = new LinkedHashMap<String, ModelPart>();
            LinkedHashMap<String, ModelPart> linkedHashMap2 = new LinkedHashMap<String, ModelPart>();
            if (box2 != null) {
                this.W[i] = new ModelPart(List.of(box2.upper(f)), Map.of());
                this.W[i + 4] = new ModelPart(box2.lower(f), Map.of());
                linkedHashMap2.put("layer", this.W[i + 4]);
                this.b[i + 4] = true;
            }
            this.l[i] = new ModelPart(box.lower(f), linkedHashMap2);
            this.l[i].setDefaultTransform(ModelTransform.origin((float)0.0f, (float)f, (float)0.0f));
            this.l[i].resetTransform();
            linkedHashMap.put("joint", this.l[i]);
            if (this.W[i] != null) {
                linkedHashMap.put("layer", this.W[i]);
            }
            ModelPart modelPart2 = new ModelPart(List.of(box.upper(f)), linkedHashMap);
            modelPart2.visible = false;
            this.J[i] = modelPart2;
            this.b[i] = true;
            ((WalkModelPartAccess)this.S[i]).blacklistWalkChildren().put("blacklist_walk_joint", modelPart2);
        }
    }

    public static ModelPart limb(int n, boolean bl) {
        int n2;
        float f;
        int n3;
        boolean bl2 = n < 2;
        boolean bl3 = (n & 1) == 1;
        int n4 = n3 = bl2 && bl ? 3 : 4;
        float f2 = bl2 ? (bl3 ? -1.0f : (bl ? -2.0f : -3.0f)) : -2.0f;
        float f3 = bl2 ? -2.0f : 0.0f;
        float f4 = f = bl2 ? 4.0f : 6.0f;
        int n5 = bl2 ? (bl3 ? 32 : 40) : (bl3 ? 16 : 0);
        int n6 = n2 = bl3 ? 48 : 16;
        int n7 = bl2 ? (bl3 ? 48 : 40) : (bl3 ? 0 : 0);
        int n8 = bl3 ? 48 : 32;
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot().addChild("upper", ModelPartBuilder.create().uv(n5, n2).cuboid(f2, f3, -2.0f, (float)n3, 6.0f, 4.0f), ModelTransform.NONE);
        modelPartData.addChild("layer", ModelPartBuilder.create().uv(n7, n8).cuboid(f2, f3, -2.0f, (float)n3, 6.0f, 4.0f, new Dilation(0.25f)), ModelTransform.NONE);
        ModelPartData modelPartData2 = modelPartData.addChild("joint", ModelPartBuilder.create().uv(n5, n2 + 5).cuboid(f2, -1.0f, -2.0f, (float)n3, 7.0f, 4.0f), ModelTransform.origin((float)0.0f, (float)f, (float)0.0f));
        modelPartData2.addChild("layer", ModelPartBuilder.create().uv(n7, n8 + 5).cuboid(f2, -1.0f, -2.0f, (float)n3, 7.0f, 4.0f, new Dilation(0.25f)), ModelTransform.NONE);
        return TexturedModelData.of((ModelData)modelData, (int)64, (int)64).createModel().getChild("upper");
    }

    public static ModelPart.Cuboid rebuild(List<ModelPart.Cuboid> list) {
        Box box = Box.of(list);
        return box == null ? null : box.whole();
    }

    public static List<ModelPart.Cuboid> lower(List<ModelPart.Cuboid> list, boolean bl) {
        Box box = Box.of(list);
        return box == null ? null : box.lower(bl ? 6.0f : 4.0f);
    }

    public void restore() {
        if (this.j) {
            for (int i = 0; i < 8; ++i) {
                if (!this.b[i]) continue;
                this.S[i].hidden = this.Y[i];
            }
        }
        for (ModelPart modelPart : this.J) {
            if (modelPart == null) continue;
            modelPart.visible = false;
        }
        this.j = false;
    }

    public void hand(Arm arm, MatrixStack matrixStack) {
        ModelPart modelPart = this.l[arm == Arm.field_6183 ? 0 : 1];
        if (!this.j || modelPart == null) {
            return;
        }
        matrixStack.translate(0.0, 0.25, 0.0);
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotation(modelPart.pitch));
        matrixStack.translate(0.0, -0.25, 0.0);
    }

    public void apply(float[] fArray, PlayerEntityRenderState playerEntityRenderState) {
        int n;
        if (fArray == null) {
            return;
        }
        for (n = 0; n < 8; ++n) {
            if (!this.b[n]) continue;
            this.Y[n] = this.S[n].hidden;
            this.S[n].hidden = true;
        }
        for (n = 0; n < 4; ++n) {
            if (this.J[n] == null) continue;
            this.J[n].visible = true;
            this.l[n].pitch = fArray[n];
            if (this.W[n] == null) continue;
            this.W[n].visible = this.W[n + 4].visible = this.S[n + 4].visible;
        }
        this.j = true;
    }

    private record Box(int u, int v, float x, float y, float z, float w, float h, float d, float growX, float growY, float growZ, boolean mirror, float texW, float texH) {
        static Box of(ModelPart modelPart) {
            return Box.of(((WalkModelPartAccess)modelPart).blacklistWalkCubes());
        }

        static Box of(List<ModelPart.Cuboid> list) {
            ModelPart.Vertex[] VertexArray;
            if (list.size() != 1) {
                return null;
            }
            ModelPart.Cuboid cuboid = list.getFirst();
            float f = cuboid.maxX - cuboid.minX;
            float f2 = cuboid.maxY - cuboid.minY;
            float f3 = cuboid.maxZ - cuboid.minZ;
            if (f <= 0.0f || f2 <= 0.0f || f3 <= 0.0f) {
                return null;
            }
            float f4 = Float.MAX_VALUE;
            float f5 = -3.4028235E38f;
            float f6 = Float.MAX_VALUE;
            float f7 = -3.4028235E38f;
            float f8 = Float.MAX_VALUE;
            float f9 = -3.4028235E38f;
            float f10 = Float.MAX_VALUE;
            float f11 = Float.MAX_VALUE;
            for (ModelPart.Quad QuadArray : cuboid.sides) {
                ModelPart.Vertex[] VertexArray2 = QuadArray.vertices();
                int n = VertexArray2.length;
                for (int i = 0; i < n; ++i) {
                    VertexArray = VertexArray2[i];
                    f4 = Math.min(f4, VertexArray.comp_4804());
                    f5 = Math.max(f5, VertexArray.comp_4804());
                    f6 = Math.min(f6, VertexArray.comp_4805());
                    f7 = Math.max(f7, VertexArray.comp_4805());
                    f8 = Math.min(f8, VertexArray.comp_4806());
                    f9 = Math.max(f9, VertexArray.comp_4806());
                    f10 = Math.min(f10, VertexArray.u());
                    f11 = Math.min(f11, VertexArray.v());
                }
            }
            float f12 = 0.0f;
            float f13 = 0.0f;
            Boolean bl = null;
            for (ModelPart.Quad quad : cuboid.sides) {
                VertexArray = quad.vertices();
                float f14 = Float.MAX_VALUE;
                float f15 = -3.4028235E38f;
                float f16 = Float.MAX_VALUE;
                float f17 = -3.4028235E38f;
                boolean bl2 = true;
                boolean bl3 = true;
                for (ModelPart.Vertex vertex : VertexArray) {
                    f14 = Math.min(f14, vertex.u());
                    f15 = Math.max(f15, vertex.u());
                    f16 = Math.min(f16, vertex.v());
                    f17 = Math.max(f17, vertex.v());
                    bl2 &= (double)Math.abs(vertex.comp_4805() - f6) < 1.0E-4;
                    bl3 &= (double)Math.abs(vertex.comp_4804() - VertexArray[0].comp_4804()) < 1.0E-4;
                }
                if (bl2 && f15 > f14 && f17 > f16) {
                    f12 = f / (f15 - f14);
                    f13 = f3 / (f17 - f16);
                }
                if (!bl3 || !((double)Math.abs(f14 - f10) < 1.0E-5)) continue;
                bl = (double)Math.abs(VertexArray[0].comp_4804() - f5) < 1.0E-4;
            }
            if (f12 <= 0.0f || f13 <= 0.0f || bl == null) {
                return null;
            }
            return new Box(Math.round(f10 * f12), Math.round(f11 * f13), cuboid.minX, cuboid.minY, cuboid.minZ, f, f2, f3, (f5 - f4 - f) / 2.0f, (f7 - f6 - f2) / 2.0f, (f9 - f8 - f3) / 2.0f, bl, Math.round(f12), Math.round(f13));
        }

        ModelPart.Cuboid whole() {
            return this.cube(this.y, this.h, 0);
        }

        ModelPart.Cuboid upper(float f) {
            return this.cube(this.y, f - this.y, 0);
        }

        List<ModelPart.Cuboid> lower(float f) {
            float f2 = f - 1.0f;
            EnumSet<Direction> enumSet = EnumSet.of(Direction.field_11036);
            return List.of(this.cube(f2 - f, this.y + this.h - f2, Math.round(f2 - this.y), EnumSet.complementOf(enumSet)), this.cube(f2 - f, this.y + this.h - f2, 0, enumSet));
        }

        private ModelPart.Cuboid cube(float f, float f2, int n) {
            return this.cube(f, f2, n, EnumSet.allOf(Direction.class));
        }

        private ModelPart.Cuboid cube(float f, float f2, int n, EnumSet<Direction> enumSet) {
            return new ModelPart.Cuboid(this.u, this.v + n, this.x, f, this.z, this.w, f2, this.d, this.growX, this.growY, this.growZ, this.mirror, this.texW, this.texH, enumSet);
        }
    }
}


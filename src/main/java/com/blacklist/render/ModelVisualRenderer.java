/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.texture.Sprite
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue$Custom
 *  net.minecraft.client.render.command.RenderCommandQueue
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderSetup$Builder
 *  net.minecraft.client.render.RenderSetup$TextureSpec
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.OverlayTexture
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.client.render.model.BakedQuad
 *  net.minecraft.item.ItemDisplayContext
 *  net.minecraft.client.render.entity.model.PlayerCapeModel
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.DistanceFogRenderer;
import com.blacklist.render.GlassMaterial;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class ModelVisualRenderer
implements InvocationHandler {
    private static final Map<Key, RenderLayer> c = new LinkedHashMap<Key, RenderLayer>();
    private static final Map<PipelineKey, RenderPipeline> w = new HashMap<PipelineKey, RenderPipeline>();
    private static final ModelVisualRenderer H = new ModelVisualRenderer();
    private final OrderedRenderCommandQueue F = (OrderedRenderCommandQueue)Proxy.newProxyInstance(OrderedRenderCommandQueue.class.getClassLoader(), new Class[]{OrderedRenderCommandQueue.class}, (InvocationHandler)this);
    private final MatrixStack k = new MatrixStack();
    private final CameraRenderState r = new CameraRenderState();
    private RenderBatch x;
    private Material S;
    private int E;
    private double q;
    private double Z;
    private double V;
    private boolean R;
    private boolean X;
    private boolean Y;
    private SelfVisuals I;
    private int D = -1;
    private boolean N;
    private boolean m;
    private boolean C;
    private boolean T;
    private MatrixStack.Entry P;
    private boolean t;
    private boolean v;
    private boolean z;
    private int u;
    private int p;
    private int n;
    private double L = 1.0;
    private double f;
    private float b;
    private float g;
    private float W;
    private float M;
    private float Q;
    private float K;
    private float A;
    private float e;
    private float o;
    private float B;
    private final Matrix4f s = new Matrix4f();
    private static final Identifier d = Identifier.of((String)"minecraft", (String)"textures/block/white_concrete.png");
    private static final EnumSet<Material> h = EnumSet.range(Material.CHAMS_SOLID, Material.CHAMS_GHOST);
    private static final EnumSet<Material> j = EnumSet.range(Material.SURFACE_PLASMA, Material.SURFACE_WIREFRAME);

    public static void beginScreenArea(int n, int n2) {
        ModelVisualRenderer modelVisualRenderer = ModelVisualRenderer.H;
        modelVisualRenderer.u = n;
        modelVisualRenderer.p = n2;
        modelVisualRenderer.g = Float.POSITIVE_INFINITY;
        modelVisualRenderer.b = Float.POSITIVE_INFINITY;
        modelVisualRenderer.M = Float.NEGATIVE_INFINITY;
        modelVisualRenderer.W = Float.NEGATIVE_INFINITY;
        boolean bl = modelVisualRenderer.v = !DistanceFogRenderer.worldProjection(modelVisualRenderer.s);
        if (modelVisualRenderer.v) {
            if (!modelVisualRenderer.z) {
                modelVisualRenderer.z = true;
                BlacklistLog.warn("Render", "World projection not captured; model post passes cover the whole screen", new Object[0]);
            }
            return;
        }
        modelVisualRenderer.s.mul((Matrix4fc)RenderSystem.getModelViewMatrix());
        modelVisualRenderer.t = true;
        modelVisualRenderer.K();
    }

    public static int[] endScreenArea() {
        ModelVisualRenderer modelVisualRenderer = ModelVisualRenderer.H;
        modelVisualRenderer.t = false;
        if (modelVisualRenderer.v) {
            return null;
        }
        if (modelVisualRenderer.b > modelVisualRenderer.W) {
            return new int[4];
        }
        int n = (int)Math.floor(modelVisualRenderer.b);
        int n2 = (int)Math.floor(modelVisualRenderer.g);
        return new int[]{n, n2, (int)Math.ceil(modelVisualRenderer.W) - n, (int)Math.ceil(modelVisualRenderer.M) - n2};
    }

    private void K() {
        this.A = Float.POSITIVE_INFINITY;
        this.K = Float.POSITIVE_INFINITY;
        this.Q = Float.POSITIVE_INFINITY;
        this.B = Float.NEGATIVE_INFINITY;
        this.o = Float.NEGATIVE_INFINITY;
        this.e = Float.NEGATIVE_INFINITY;
    }

    private void u() {
        if (this.Q > this.e || this.v) {
            return;
        }
        if (this.Q <= 0.0f && this.e >= 0.0f && this.K <= 0.0f && this.o >= 0.0f && this.A <= 0.0f && this.B >= 0.0f) {
            this.v = true;
            return;
        }
        boolean bl = false;
        ProjectedBox.Area area = ProjectedBox.area(new Box((double)this.Q, (double)this.K, (double)this.A, (double)this.e, (double)this.o, (double)this.B), Vec3d.ZERO, this.s, this.u, this.p, bl);
        this.K();
        if (area == null) {
            return;
        }
        this.b = Math.min(this.b, area.left());
        this.W = Math.max(this.W, area.right());
        this.g = Math.min(this.g, area.top());
        this.M = Math.max(this.M, area.bottom());
    }

    public static EntityRenderState snapshot(Entity entity2, float f) {
        return MinecraftClient.getInstance().getEntityRenderDispatcher().getAndUpdateRenderState(entity2, f);
    }

    public static boolean isSubmitting() {
        return ModelVisualRenderer.H.x != null || ModelVisualRenderer.H.N;
    }

    public static Matrix4f headTransform(EntityRenderState entityRenderState, MatrixStack matrixStack) {
        MatrixStack.Entry entry2 = ModelVisualRenderer.T(entityRenderState, matrixStack, false);
        if (entry2 == null && !ModelVisualRenderer.H.C) {
            ModelVisualRenderer.H.C = true;
            BlacklistLog.warn("ChinaHat", "Native head attachment unavailable for this renderer; cone uses upright fallback and cap is skipped, retry after world/resource cleanup", new Object[0]);
        }
        return entry2 == null ? null : new Matrix4f((Matrix4fc)entry2.getPositionMatrix());
    }

    public static MatrixStack.Entry bodyPose(EntityRenderState entityRenderState, MatrixStack matrixStack) {
        MatrixStack.Entry entry2 = ModelVisualRenderer.T(entityRenderState, matrixStack, true);
        if (entry2 == null && !ModelVisualRenderer.H.T) {
            ModelVisualRenderer.H.T = true;
            BlacklistLog.warn("Wings", "Native body attachment unavailable for this renderer; Luminous uses its upright fallback and Ender Dragon is skipped, retry after world/resource cleanup", new Object[0]);
        }
        return entry2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static MatrixStack.Entry T(EntityRenderState entityRenderState, MatrixStack matrixStack, boolean bl) {
        Vec3d vec3d;
        ModelVisualRenderer modelVisualRenderer = ModelVisualRenderer.H;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        modelVisualRenderer.r.pos = vec3d = minecraftClient.gameRenderer.getCamera().getCameraPos();
        modelVisualRenderer.r.orientation.set((Quaternionfc)minecraftClient.gameRenderer.getCamera().getRotation());
        modelVisualRenderer.k.peek().copy(matrixStack.peek());
        modelVisualRenderer.N = true;
        modelVisualRenderer.m = bl;
        modelVisualRenderer.P = null;
        try {
            minecraftClient.getEntityRenderDispatcher().render(entityRenderState, modelVisualRenderer.r, entityRenderState.x - vec3d.x, entityRenderState.y - vec3d.y, entityRenderState.z - vec3d.z, modelVisualRenderer.k, modelVisualRenderer.F);
            MatrixStack.Entry entry2 = modelVisualRenderer.P;
            return entry2;
        }
        finally {
            modelVisualRenderer.N = false;
            modelVisualRenderer.P = null;
            while (!modelVisualRenderer.k.isEmpty()) {
                modelVisualRenderer.k.pop();
            }
        }
    }

    public static void clear() {
        ModelVisualRenderer.H.C = false;
        ModelVisualRenderer.H.T = false;
        c.clear();
        w.clear();
    }

    public static void drawKillPart(ModelPart modelPart, MatrixStack matrixStack, RenderBatch renderBatch, Identifier identifier, int n, double d, double d2, boolean bl) {
        Material material;
        if (ModelVisualRenderer.H.D != PostEffects.resourceGeneration) {
            ModelVisualRenderer.clear();
            ModelVisualRenderer.H.D = PostEffects.resourceGeneration;
        }
        material = d2 > 0.0 ? (bl ? Material.DISSOLVE_GLOW : Material.DISSOLVE) : Material.ORIGINAL;
        if (bl && d2 <= 0.0) {
            return;
        }
        MaterialConsumer materialConsumer = new MaterialConsumer(renderBatch.getBuffer(ModelVisualRenderer.t(identifier, material, false)), material, n, d, 0.0, 0.0, null);
        materialConsumer.O = (int)(Math.clamp(d2, 0.0, 1.0) * 4096.0);
        modelPart.render(matrixStack, (VertexConsumer)materialConsumer, 0xF000F0, OverlayTexture.DEFAULT_UV);
    }

    public static void draw(EntityRenderState entityRenderState, MatrixStack matrixStack, RenderBatch renderBatch, Material material, int n, double d, boolean bl) {
        ModelVisualRenderer.draw(entityRenderState, matrixStack, renderBatch, material, n, d, bl, true);
    }

    public static void draw(EntityRenderState entityRenderState, MatrixStack matrixStack, RenderBatch renderBatch, Material material, int n, double d, boolean bl, boolean bl2) {
        H.s(entityRenderState, matrixStack, renderBatch, material, n, d, bl, bl2);
    }

    private void s(EntityRenderState entityRenderState, MatrixStack matrixStack, RenderBatch renderBatch, Material material, int n, double d, boolean bl, boolean bl2) {
        if (this.D != PostEffects.resourceGeneration) {
            ModelVisualRenderer.clear();
            this.D = PostEffects.resourceGeneration;
        }
        this.x = renderBatch;
        this.S = material;
        this.E = n;
        this.q = d;
        this.R = bl;
        this.Y = bl2;
        this.X = material == Material.MASK;
        this.I = bl ? SelfVisuals.getInstance() : null;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d = minecraftClient.gameRenderer.getCamera().getCameraPos();
        this.Z = entityRenderState.y - vec3d.y;
        this.V = entityRenderState.x - vec3d.x;
        this.r.pos = vec3d;
        this.r.orientation.set((Quaternionfc)minecraftClient.gameRenderer.getCamera().getRotation());
        this.k.peek().copy(matrixStack.peek());
        try {
            minecraftClient.getEntityRenderDispatcher().render(entityRenderState, this.r, entityRenderState.x - vec3d.x, entityRenderState.y - vec3d.y, entityRenderState.z - vec3d.z, this.k, this.F);
        }
        catch (RuntimeException runtimeException) {
            throw new IllegalStateException("ModelVisualRenderer stage=vanilla layer submission material=" + String.valueOf((Object)material) + " entity=" + String.valueOf(entityRenderState.entityType), runtimeException);
        }
        finally {
            while (!this.k.isEmpty()) {
                this.k.pop();
            }
            this.x = null;
            this.I = null;
            if (this.t) {
                this.u();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public Object invoke(Object object, Method method, Object[] objectArray) throws Throwable {
        if (method.isDefault()) {
            return InvocationHandler.invokeDefault(object, method, objectArray);
        }
        String string = ModelVisualRenderer.U(method);
        if (this.N && method.getDeclaringClass() != Object.class && !string.equals("submitModel") && !string.equals("order")) {
            return null;
        }
        switch (string) {
            case "order": {
                return this.F;
            }
            case "submitModel": {
                Model model2 = (Model)objectArray[0];
                Object object2 = objectArray[1];
                MatrixStack matrixStack = (MatrixStack)objectArray[2];
                if (this.N) {
                    if (this.P != null || !(model2 instanceof PlayerEntityModel)) return null;
                    PlayerEntityModel playerEntityModel = (PlayerEntityModel)model2;
                    model2.setAngles(object2);
                    matrixStack.push();
                    try {
                        (this.m ? playerEntityModel.body : playerEntityModel.head).applyTransform(matrixStack);
                        this.P = matrixStack.peek().copy();
                        return null;
                    }
                    finally {
                        matrixStack.pop();
                    }
                }
                RenderLayer renderLayer = (RenderLayer)objectArray[3];
                boolean bl = model2 instanceof PlayerEntityModel;
                if (this.R && model2 instanceof PlayerCapeModel ? ModelVisualRenderer.glass(this.S) || this.I == null || !this.I.stylesCape() : this.R && !this.X && !bl && (this.I == null || (ModelVisualRenderer.glass(this.S) ? !GlassMaterial.affectArmor() : (Boolean)this.I.armor.getValue() == false))) {
                    return null;
                }
                VertexConsumer vertexConsumer = this.x(renderLayer);
                if (vertexConsumer == null) {
                    return null;
                }
                Object object3 = objectArray[7];
                if (object3 instanceof Sprite) {
                    Sprite sprite = (Sprite)object3;
                    vertexConsumer = sprite.getTextureSpecificVertexConsumer(vertexConsumer);
                }
                model2.setAngles(object2);
                model2.render(matrixStack, vertexConsumer, ((Integer)objectArray[4]).intValue(), ((Integer)objectArray[5]).intValue(), ((Integer)objectArray[6]).intValue());
                return null;
            }
            case "submitItem": {
                if (this.R && !this.X && (this.I == null || this.I.glassStyle() || !((Boolean)this.I.items.getValue()).booleanValue())) {
                    return null;
                }
                MatrixStack matrixStack2 = (MatrixStack)objectArray[0];
                int[] nArray = (int[])objectArray[5];
                RenderLayer renderLayer2 = (RenderLayer)objectArray[7];
                RenderSetup.TextureSpec textureSpec = (RenderSetup.TextureSpec)renderLayer2.renderSetup.textures.get("Sampler0");
                if (textureSpec == null) {
                    return null;
                }
                VertexConsumer vertexConsumer2 = this.V(textureSpec.location());
                for (BakedQuad bakedQuad : ModelVisualRenderer.itemQuads(objectArray[6])) {
                    int n = bakedQuad.tintIndex();
                    ModelVisualRenderer.C(vertexConsumer2, matrixStack2.peek(), bakedQuad, n >= 0 && n < nArray.length ? nArray[n] : -1, (Integer)objectArray[2], (Integer)objectArray[3]);
                }
                return null;
            }
            case "submitCustomGeometry": {
                if (this.R && !this.X && (this.I == null || this.I.glassStyle() || !((Boolean)this.I.items.getValue()).booleanValue())) {
                    return null;
                }
                RenderLayer renderLayer3 = (RenderLayer)objectArray[1];
                VertexConsumer vertexConsumer3 = this.x(renderLayer3);
                if (vertexConsumer3 == null) return null;
                ((OrderedRenderCommandQueue.Custom)objectArray[2]).render(((MatrixStack)objectArray[0]).peek(), vertexConsumer3);
                return null;
            }
            case "toString": {
                return "Blacklist visual model collector";
            }
            case "hashCode": {
                return System.identityHashCode(this);
            }
            case "equals": {
                return object == objectArray[0];
            }
        }
        return null;
    }

    private static String U(Method method) {
        if (method.getDeclaringClass() == Object.class) {
            return method.getName();
        }
        Class<?>[] classArray = method.getParameterTypes();
        if (classArray.length == 1 && classArray[0] == Integer.TYPE && method.getReturnType() == RenderCommandQueue.class) {
            return "order";
        }
        if (classArray.length == 10 && classArray[0] == Model.class) {
            return "submitModel";
        }
        if (classArray.length == 9 && classArray[0] == MatrixStack.class && classArray[1] == ItemDisplayContext.class) {
            return "submitItem";
        }
        if (classArray.length == 3 && classArray[0] == MatrixStack.class && classArray[1] == RenderLayer.class && classArray[2] == OrderedRenderCommandQueue.Custom.class) {
            return "submitCustomGeometry";
        }
        return "";
    }

    private static void C(VertexConsumer vertexConsumer, MatrixStack.Entry entry2, BakedQuad bakedQuad, int n, int n2, int n3) {
        vertexConsumer.quad(entry2, bakedQuad, (float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, (float)(n >>> 24 & 0xFF) / 255.0f, n2, n3);
    }

    public static List<BakedQuad> itemQuads(Object object) {
        return (List)object;
    }

    public static OrderedRenderCommandQueue firstPersonItems(OrderedRenderCommandQueue orderedRenderCommandQueue) {
        SelfVisuals selfVisuals = SelfVisuals.getInstance();
        if (selfVisuals == null || !selfVisuals.isOperational() || !selfVisuals.materialStyle() || selfVisuals.glassStyle() || !((Boolean)selfVisuals.items.getValue()).booleanValue()) {
            return orderedRenderCommandQueue;
        }
        Material material = selfVisuals.material();
        if (material == null) {
            return orderedRenderCommandQueue;
        }
        return (OrderedRenderCommandQueue)ModelVisualRenderer.h((RenderCommandQueue)orderedRenderCommandQueue, selfVisuals, material, true);
    }

    private static Object h(RenderCommandQueue renderCommandQueue, SelfVisuals selfVisuals, Material material, boolean bl) {
        Class clazz = bl ? OrderedRenderCommandQueue.class : RenderCommandQueue.class;
        return Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(object, method, objectArray);
            }
            String string = ModelVisualRenderer.U(method);
            if (string.equals("order")) {
                return ModelVisualRenderer.h(((OrderedRenderCommandQueue)renderCommandQueue).getBatchingQueue(((Integer)objectArray[0]).intValue()), selfVisuals, material, false);
            }
            if (string.equals("submitItem")) {
                MatrixStack matrixStack = (MatrixStack)objectArray[0];
                int n = (Integer)objectArray[2];
                int n2 = (Integer)objectArray[3];
                int[] nArray = (int[])((int[])objectArray[5]).clone();
                List<BakedQuad> list = List.copyOf(ModelVisualRenderer.itemQuads(objectArray[6]));
                LinkedHashMap<Identifier, List> linkedHashMap = new LinkedHashMap<Identifier, List>();
                for (BakedQuad bakedQuad : list) {
                    RenderSetup.TextureSpec textureSpec = (RenderSetup.TextureSpec)((RenderLayer)objectArray[7]).renderSetup.textures.get("Sampler0");
                    if (textureSpec == null) {
                        return method.invoke((Object)renderCommandQueue, objectArray);
                    }
                    linkedHashMap.computeIfAbsent(textureSpec.location(), identifier -> new ArrayList()).add(bakedQuad);
                }
                double d = matrixStack.peek().getPositionMatrix().m30();
                double d2 = matrixStack.peek().getPositionMatrix().m31();
                double d3 = (Double)selfVisuals.opacity.getValue();
                for (Map.Entry entry : linkedHashMap.entrySet()) {
                    List list2 = List.copyOf((Collection)entry.getValue());
                    renderCommandQueue.submitCustom(matrixStack, ModelVisualRenderer.t((Identifier)entry.getKey(), material, true), (entry2, vertexConsumer) -> {
                        MaterialConsumer materialConsumer = new MaterialConsumer(vertexConsumer, material, Theme.accent, d3, d, d2, selfVisuals);
                        Iterator iterator = list2.iterator();
                        while (iterator.hasNext()) {
                            BakedQuad bakedQuad;
                            int n3 = (bakedQuad = (BakedQuad)iterator.next()).tintIndex();
                            ModelVisualRenderer.C(materialConsumer, entry2, bakedQuad, n3 >= 0 && n3 < nArray.length ? nArray[n3] : -1, n, n2);
                        }
                    });
                }
                return null;
            }
            try {
                return method.invoke((Object)renderCommandQueue, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        });
    }

    public static boolean submitArm(ModelPart modelPart, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, RenderLayer renderLayer, int n, int n2, Sprite sprite) {
        SelfVisuals selfVisuals = SelfVisuals.getInstance();
        if (selfVisuals == null || !selfVisuals.isOperational() || !selfVisuals.materialStyle() || !((Boolean)selfVisuals.arms.getValue()).booleanValue() || selfVisuals.glassStyle() && !GlassMaterial.available()) {
            return false;
        }
        RenderSetup.TextureSpec textureSpec = (RenderSetup.TextureSpec)renderLayer.renderSetup.textures.get("Sampler0");
        if (textureSpec == null) {
            return false;
        }
        Material material = selfVisuals.material() == null ? Material.TINT : selfVisuals.material();
        double d = matrixStack.peek().getPositionMatrix().m31();
        double d2 = matrixStack.peek().getPositionMatrix().m30();
        orderedRenderCommandQueue.submitCustom(matrixStack, ModelVisualRenderer.t(textureSpec.location(), material, true), (entry2, vertexConsumer) -> {
            long l = RenderProfiler.begin();
            MatrixStack matrixStack2d = new MatrixStack();
            matrixStack2d.peek().copy(entry2);
            VertexConsumer materialConsumer = new MaterialConsumer(vertexConsumer, material, Theme.accent, selfVisuals.bodyOpacity(), d2, d, selfVisuals);
            if (sprite != null) {
                materialConsumer = sprite.getTextureSpecificVertexConsumer((VertexConsumer)materialConsumer);
            }
            try {
                modelPart.render(matrixStack2d, (VertexConsumer)materialConsumer, n, n2);
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.once("SelfVisuals", "First-person arm stage=geometry shader=model/material failed; restoring vanilla on next frame", runtimeException);
                if (selfVisuals.glassStyle()) {
                    GlassMaterial.suspend(runtimeException);
                } else {
                    selfVisuals.disable();
                }
            }
            finally {
                RenderProfiler.end("SelfVisuals", l);
            }
        });
        return true;
    }

    public static VertexConsumer surface(RenderBatch renderBatch, Material material) {
        if (!ModelVisualRenderer.chams(material)) {
            throw new IllegalArgumentException("World surfaces use chams styles, not " + String.valueOf((Object)material));
        }
        if (ModelVisualRenderer.H.D != PostEffects.resourceGeneration) {
            ModelVisualRenderer.clear();
            ModelVisualRenderer.H.D = PostEffects.resourceGeneration;
        }
        return renderBatch.getBuffer(ModelVisualRenderer.t(d, material, false));
    }

    public static void surfaceVertex(VertexConsumer vertexConsumer, MatrixStack.Entry entry2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n, int n2, double d, double d2, double d3, double d4) {
        vertexConsumer.vertex(entry2, f, f2, f3);
        vertexConsumer.color(ColorUtil.fade(n, d));
        vertexConsumer.texture(f4, f5);
        vertexConsumer.overlay(n2 >> 8 & 0xFFFF, n2 & 0xFF | (int)Math.round(Math.clamp(d2, 0.0, 1.0) * 255.0) << 8);
        vertexConsumer.light(Math.floorMod((long)(d4 * 4096.0), 4096), (int)Math.round(d3 * 256.0));
        vertexConsumer.normal(entry2, f6, f7, f8);
    }

    public static int surfaceBox(RenderBatch renderBatch, MatrixStack.Entry entry2, Material material, Box box, int n) {
        if (!ModelVisualRenderer.i(material)) {
            throw new IllegalArgumentException("Surface boxes use mask materials, not " + String.valueOf((Object)material));
        }
        if (ModelVisualRenderer.H.D != PostEffects.resourceGeneration) {
            ModelVisualRenderer.clear();
            ModelVisualRenderer.H.D = PostEffects.resourceGeneration;
        }
        MaterialConsumer materialConsumer = new MaterialConsumer(renderBatch.getBuffer(ModelVisualRenderer.C(d, material, true, false)), material, n, 1.0, box.minX, box.minY, null);
        float f = (float)box.minX;
        float f2 = (float)box.minY;
        float f3 = (float)box.minZ;
        float f4 = (float)box.maxX;
        float f5 = (float)box.maxY;
        float f6 = (float)box.maxZ;
        int n2 = ProjectedBox.cameraFaces(box);
        if ((n2 & 1) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, 0.0f, -1.0f, 0.0f, f, f2, f3, f4, f2, f3, f4, f2, f6, f, f2, f6);
        }
        if ((n2 & 2) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, 0.0f, 1.0f, 0.0f, f, f5, f3, f, f5, f6, f4, f5, f6, f4, f5, f3);
        }
        if ((n2 & 4) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, 0.0f, 0.0f, -1.0f, f, f2, f3, f, f5, f3, f4, f5, f3, f4, f2, f3);
        }
        if ((n2 & 8) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, 0.0f, 0.0f, 1.0f, f, f2, f6, f4, f2, f6, f4, f5, f6, f, f5, f6);
        }
        if ((n2 & 0x10) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, -1.0f, 0.0f, 0.0f, f, f2, f3, f, f2, f6, f, f5, f6, f, f5, f3);
        }
        if ((n2 & 0x20) != 0) {
            ModelVisualRenderer.G(materialConsumer, entry2, 1.0f, 0.0f, 0.0f, f4, f2, f3, f4, f5, f3, f4, f5, f6, f4, f2, f6);
        }
        if (ModelVisualRenderer.H.t) {
            H.u();
        }
        return Integer.bitCount(n2);
    }

    private static void G(VertexConsumer vertexConsumer, MatrixStack.Entry entry2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15) {
        ModelVisualRenderer.U(vertexConsumer, entry2, f4, f5, f6, 0.0f, 0.0f, f, f2, f3);
        ModelVisualRenderer.U(vertexConsumer, entry2, f7, f8, f9, 1.0f, 0.0f, f, f2, f3);
        ModelVisualRenderer.U(vertexConsumer, entry2, f10, f11, f12, 1.0f, 1.0f, f, f2, f3);
        ModelVisualRenderer.U(vertexConsumer, entry2, f13, f14, f15, 0.0f, 1.0f, f, f2, f3);
    }

    private static void U(VertexConsumer vertexConsumer, MatrixStack.Entry entry2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        vertexConsumer.vertex(entry2, f, f2, f3);
        vertexConsumer.color(-1);
        vertexConsumer.texture(f4, f5);
        vertexConsumer.overlay(0, 0);
        vertexConsumer.light(240, 240);
        vertexConsumer.normal(entry2, f6, f7, f8);
    }

    public static void checkGlass() {
        ModelVisualRenderer.t(Identifier.of((String)"minecraft", (String)"textures/entity/player/wide/steve.png"), Material.GLASS, true);
    }

    public static boolean glass(Material material) {
        return material == Material.GLASS || material == Material.GLASS_MASK || material == Material.GLASS_GLOW;
    }

    public static boolean chams(Material material) {
        return h.contains((Object)material);
    }

    public static boolean surfaceStyle(Material material) {
        return j.contains((Object)material);
    }

    public static boolean emissive(Material material) {
        return material == Material.SURFACE_PLASMA || material == Material.SURFACE_FORCEFIELD || material == Material.SURFACE_WIREFRAME;
    }

    public static void surfaceParameters(int n, double d, double d2) {
        ModelVisualRenderer.H.n = n;
        ModelVisualRenderer.H.L = Math.clamp(d, 0.05, 4.0);
        ModelVisualRenderer.H.f = Double.isFinite(d2) ? d2 - Math.floor(d2) : 0.0;
    }

    private static boolean i(Material material) {
        return material == Material.CHAMS_SURFACE || ModelVisualRenderer.surfaceStyle(material);
    }

    private VertexConsumer V(Identifier identifier) {
        boolean bl = ModelVisualRenderer.i(this.S);
        return new MaterialConsumer(this.x.getBuffer(ModelVisualRenderer.C(identifier, this.S, bl || this.R && !this.X && this.S != Material.GLASS_MASK && this.S != Material.GLASS_GLOW, !bl)), this.S, this.E, this.q, this.V, this.Z, this.I);
    }

    static boolean preserveGlint(Material material, boolean bl, boolean bl2) {
        return bl && bl2 && (material == Material.RAINBOW || material == Material.HOLOGRAM || material == Material.TINT || material == Material.ORIGINAL || material == Material.GLASS || ModelVisualRenderer.chams(material) && material != Material.CHAMS_GHOST);
    }

    private VertexConsumer x(RenderLayer renderLayer) {
        if (renderLayer.getRenderPipeline() == RenderPipelines.GLINT) {
            return ModelVisualRenderer.preserveGlint(this.S, this.R, this.Y) ? this.x.getBuffer(renderLayer) : null;
        }
        RenderSetup.TextureSpec textureSpec = (RenderSetup.TextureSpec)renderLayer.renderSetup.textures.get("Sampler0");
        return textureSpec == null ? null : this.V(textureSpec.location());
    }

    private static RenderLayer t(Identifier identifier, Material material, boolean bl) {
        return ModelVisualRenderer.C(identifier, material, bl, true);
    }

    private static RenderLayer C(Identifier identifier, Material material, boolean bl, boolean bl2) {
        PipelineKey pipelineKey;
        RenderPipeline renderPipeline;
        Key key = new Key(identifier, material, bl, bl2);
        RenderLayer renderLayer = c.get(key);
        if (renderLayer != null) {
            return renderLayer;
        }
        if (c.size() >= 256) {
            c.clear();
        }
        if ((renderPipeline = w.get(pipelineKey = new PipelineKey(material, bl))) == null) {
            RenderPipeline.Builder builder2 = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)("model_" + material.name().toLowerCase(Locale.ROOT) + (bl ? "_solid" : "_transparent")))).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"model/material")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"model/material")).withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS).withDepthTestFunction(material == Material.CHAMS_HIDDEN ? DepthTestFunction.GREATER_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(bl).withCull(material != Material.MASK && !ModelVisualRenderer.i(material));
            if (ModelVisualRenderer.i(material)) {
                builder2.withoutBlend();
                builder2.withShaderDefine("CHAMS_SURFACE");
            }
            if (ModelVisualRenderer.surfaceStyle(material)) {
                builder2.withShaderDefine("CHAMS_FX");
                builder2.withShaderDefine("FX_" + material.name().substring("SURFACE_".length()));
            }
            if (ModelVisualRenderer.glass(material)) {
                builder2.withShaderDefine("LIQUID_GLASS");
            }
            if (material == Material.GLASS_MASK) {
                builder2.withShaderDefine("GLASS_MASK");
            }
            if (material == Material.GLASS_GLOW) {
                builder2.withShaderDefine("GLASS_GLOW");
            }
            if (material == Material.GLASS_MASK) {
                builder2.withoutBlend();
            }
            if (material == Material.RAINBOW) {
                builder2.withShaderDefine("RAINBOW");
            }
            if (material == Material.MASK || material == Material.SILHOUETTE || material == Material.CHAMS_VISIBLE || material == Material.CHAMS_HIDDEN) {
                builder2.withShaderDefine("SILHOUETTE");
            }
            if (material == Material.HOLOGRAM) {
                builder2.withShaderDefine("HOLOGRAM");
            }
            if (material == Material.MASK) {
                builder2.withShaderDefine("DEPTH_BIAS");
            }
            if (ModelVisualRenderer.chams(material)) {
                builder2.withShaderDefine("CHAMS_STYLE");
                builder2.withShaderDefine("STYLE_" + material.name().substring("CHAMS_".length()));
            }
            if (material == Material.CHAMS_VISIBLE || material == Material.CHAMS_HIDDEN) {
                builder2.withShaderDefine("CHAMS");
            }
            if (material == Material.DISSOLVE || material == Material.DISSOLVE_GLOW) {
                builder2.withShaderDefine("DISSOLVE");
            }
            if (material == Material.DISSOLVE_GLOW) {
                builder2.withShaderDefine("DISSOLVE_GLOW");
            }
            renderPipeline = builder2.build();
            ShaderManager.check(renderPipeline);
            w.put(pipelineKey, renderPipeline);
            BlacklistLog.info("Shader", "Player material initialized: {} shader=model/material", new Object[]{material});
        }
        RenderSetup.Builder builder2 = RenderSetup.builder((RenderPipeline)renderPipeline).texture("Sampler0", identifier);
        if (bl2) {
            builder2.translucent();
        }
        RenderLayer renderLayer2 = RenderLayer.of((String)("blacklist_model_" + String.valueOf((Object)material) + (bl2 ? "" : "_ordered")), (RenderSetup)builder2.build());
        c.put(key, renderLayer2);
        return renderLayer2;
    }

    public static enum Material {

        ORIGINAL,
        TINT,
        HOLOGRAM,
        SILHOUETTE,
        RAINBOW,
        MASK,
        CHAMS_VISIBLE,
        CHAMS_HIDDEN,
        DISSOLVE,
        DISSOLVE_GLOW,
        GLASS,
        GLASS_MASK,
        GLASS_GLOW,
        CHAMS_SURFACE,
        CHAMS_SOLID,
        CHAMS_GLOW,
        CHAMS_METALLIC,
        CHAMS_CAMO,
        CHAMS_MARBLE,
        CHAMS_GLITTER,
        CHAMS_GHOST,
        SURFACE_PLASMA,
        SURFACE_FORCEFIELD,
        SURFACE_FRACTURE,
        SURFACE_GALAXY,
        SURFACE_WIREFRAME;

    }

    static final class MaterialConsumer
    implements VertexConsumer {
        private final VertexConsumer j;
        private final Material S;
        private final int P;
        private final double s;
        private final double A;
        private final double w;
        private final boolean b;
        private final boolean N;
        private final boolean W;
        private final boolean L;
        private final boolean Q;
        private final boolean m;
        private final int D;
        private final int p;
        private final int G;
        private final int q;
        private final int t;
        private final int I;
        private final int i;
        private final int x;
        private final int E;
        private final double u;
        private final double y;
        private final double R;
        private final int v;
        private float V;
        private float o;
        private int O;
        private int H = -1;

        MaterialConsumer(VertexConsumer vertexConsumer, Material material, int n, double d, double d2, double d3, SelfVisuals selfVisuals) {
            this.j = vertexConsumer;
            this.S = material;
            this.P = n;
            this.s = d;
            this.A = d2;
            this.w = d3;
            this.L = ModelVisualRenderer.glass(material) && selfVisuals != null;
            this.D = GlassMaterial.environmentRG();
            this.p = GlassMaterial.environmentB();
            this.u = this.L ? GlassMaterial.phase(selfVisuals) : 0.0;
            this.Q = ModelVisualRenderer.chams(material) && selfVisuals != null;
            int n2 = this.Q ? selfVisuals.chamsSecondary() : 0;
            this.G = n2 >> 8 & 0xFFFF;
            this.q = this.Q ? n2 & 0xFF | (int)Math.round((Double)selfVisuals.shading.getValue() * 255.0) << 8 : 0;
            this.t = this.Q ? (int)Math.round((Double)selfVisuals.patternScale.getValue() * 256.0) : 0;
            this.m = ModelVisualRenderer.surfaceStyle(material);
            this.I = this.m ? ModelVisualRenderer.H.n >> 8 & 0xFFFF : 0;
            this.i = this.m ? ModelVisualRenderer.H.n & 0xFF : 0;
            this.x = this.m ? (int)Math.round(ModelVisualRenderer.H.L * 256.0) : 0;
            this.E = this.m ? (int)Math.min(4095L, Math.round(ModelVisualRenderer.H.f * 4096.0)) : 0;
            this.b = material == Material.RAINBOW && selfVisuals != null;
            this.N = this.b && selfVisuals.direction.is("Horizontal");
            double d4 = this.y = this.b ? (Double)selfVisuals.scale.getValue() : 0.0;
            this.R = this.Q ? VisualClock.time() * (Double)selfVisuals.patternSpeed.getValue() % 1.0 : (!this.b || selfVisuals.direction.is("Static") ? 0.0 : VisualClock.time() * (Double)selfVisuals.speed.getValue() * (double)(selfVisuals.direction.is("Upward") ? -1 : 1) % 1.0);
            boolean bl = this.W = this.b || this.L || this.Q || this.m || material == Material.MASK || material == Material.SILHOUETTE || material == Material.CHAMS_VISIBLE || material == Material.CHAMS_SURFACE || material == Material.CHAMS_HIDDEN;
            int n3 = this.b ? 0xFF000000 | (int)((Double)selfVisuals.saturation.getValue() * 255.0) << 16 | (int)((Double)selfVisuals.brightness.getValue() * 255.0) << 8 : (this.L ? GlassMaterial.encodedColor(selfVisuals, 1.0) : (this.Q ? selfVisuals.chamsPrimary() : n));
            this.v = ColorUtil.fade(n3, d);
        }

        public VertexConsumer vertex(float f, float f2, float f3) {
            this.V = f;
            this.o = f2;
            ModelVisualRenderer modelVisualRenderer = ModelVisualRenderer.H;
            if (modelVisualRenderer.t) {
                modelVisualRenderer.Q = Math.min(modelVisualRenderer.Q, f);
                modelVisualRenderer.e = Math.max(modelVisualRenderer.e, f);
                modelVisualRenderer.K = Math.min(modelVisualRenderer.K, f2);
                modelVisualRenderer.o = Math.max(modelVisualRenderer.o, f2);
                modelVisualRenderer.A = Math.min(modelVisualRenderer.A, f3);
                modelVisualRenderer.B = Math.max(modelVisualRenderer.B, f3);
            }
            if (this.L || this.m) {
                ++this.H;
            }
            this.j.vertex(f, f2, f3);
            return this;
        }

        public VertexConsumer color(int n, int n2, int n3, int n4) {
            return this.color(n4 << 24 | n << 16 | n2 << 8 | n3);
        }

        public VertexConsumer color(int n) {
            int n2;
            int n3 = this.O;
            if (this.L) {
                n3 = (int)(this.u * 4096.0);
            } else if (this.Q) {
                n3 = (int)(this.R * 4096.0);
            } else if (this.m) {
                n3 = this.E;
            } else if (this.b) {
                double d = this.N ? (double)this.V - this.A : (double)this.o - this.w;
                double d2 = d * this.y + this.R;
                n3 = Math.clamp(Math.round(d2 * 4096.0), Short.MIN_VALUE, Short.MAX_VALUE);
            }
            int n4 = this.H & 3;
            n2 = n4 == 2 ? 3 : (n4 == 3 ? 2 : n4);
            this.j.light(n3, this.L ? n2 : (this.Q ? this.t : (this.m ? this.x << 2 | n2 : 0)));
            this.j.color(this.W ? this.v : ColorUtil.fade(this.S == Material.ORIGINAL ? n : ColorUtil.mix(n, this.P, 0.85), this.s));
            return this;
        }

        public VertexConsumer texture(float f, float f2) {
            this.j.texture(f, f2);
            return this;
        }

        public VertexConsumer overlay(int n, int n2) {
            if (this.m) {
                int n3 = Math.clamp(Math.round(((double)this.o - this.w) * 32.0), 0, 255);
                this.j.overlay(this.I, this.i | n3 << 8);
                return this;
            }
            this.j.overlay(this.L ? this.D : (this.Q ? this.G : n), this.L ? this.p : (this.Q ? this.q : n2));
            return this;
        }

        public VertexConsumer light(int n, int n2) {
            return this;
        }

        public VertexConsumer normal(float f, float f2, float f3) {
            this.j.normal(f, f2, f3);
            return this;
        }

        public VertexConsumer lineWidth(float f) {
            return this;
        }
    }

    private record Key(Identifier texture, Material material, boolean depthWrite, boolean sorted) {
    }

    private record PipelineKey(Material material, boolean depthWrite) {
    }
}


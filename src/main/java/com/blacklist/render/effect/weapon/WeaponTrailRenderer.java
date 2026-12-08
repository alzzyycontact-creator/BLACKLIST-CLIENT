/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  net.minecraft.client.render.item.ItemRenderState
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.util.Hand
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.model.BakedQuad
 *  net.minecraft.item.ItemDisplayContext
 *  org.joml.Matrix4fc
 *  org.joml.Vector3fc
 */
package com.blacklist.render.effect.weapon;

import com.blacklist.module.modules.render.AstralWeaponTrails;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
import com.blacklist.render.effect.weapon.WeaponBladeGeometry;
import com.blacklist.render.effect.weapon.WeaponTrailGeometry;
import com.blacklist.render.effect.weapon.WeaponTrailHistory;
import com.blacklist.render.effect.weapon.WeaponTrailSource;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.item.ItemDisplayContext;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

public final class WeaponTrailRenderer {
    private static final WeaponTrailHistory[] R = new WeaponTrailHistory[]{new WeaponTrailHistory(), new WeaponTrailHistory()};
    private static final WeaponTrailSource[] V = new WeaponTrailSource[]{new WeaponTrailSource(), new WeaponTrailSource()};
    private static final LinkedHashMap<BakedQuad, WeaponBladeGeometry.Blade> G = new LinkedHashMap();
    private static final IdentityHashMap<float[], WeaponBladeGeometry.Blade> c = new IdentityHashMap();
    private static int m = -1;
    private static boolean a;
    private static boolean z;

    public static void clear() {
        for (WeaponTrailHistory object : R) {
            object.clear();
        }
        for (WeaponTrailSource weaponTrailSource : V) {
            weaponTrailSource.clear();
        }
        G.clear();
        c.clear();
        z = false;
        a = false;
    }

    public static void clear(Hand hand2) {
        int n = hand2 == Hand.MAIN_HAND ? 0 : 1;
        R[n].clear();
        V[n].clear();
    }

    public static int points() {
        return R[0].size() + R[1].size();
    }

    public static void expire(double d, double d2) {
        for (WeaponTrailHistory weaponTrailHistory : R) {
            weaponTrailHistory.expire(d, d2);
        }
    }

    private static boolean N(ItemStack itemStack) {
        AstralWeaponTrails astralWeaponTrails = AstralWeaponTrails.getInstance();
        return astralWeaponTrails != null && astralWeaponTrails.captureEnabled(itemStack);
    }

    public static void submit(ItemRenderState itemRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, OrderedRenderCommandQueue orderedRenderCommandQueue2, ItemStack itemStack, ItemDisplayContext itemDisplayContext, Hand hand2, float f, float f2, int n, int n2, int n3) {
        if (!WeaponTrailRenderer.N(itemStack) || !itemDisplayContext.isFirstPerson() || a) {
            itemRenderState.render(matrixStack, orderedRenderCommandQueue, n, n2, n3);
            return;
        }
        Capture capture = new Capture();
        OrderedRenderCommandQueue orderedRenderCommandQueue3 = (OrderedRenderCommandQueue)Proxy.newProxyInstance(OrderedRenderCommandQueue.class.getClassLoader(), new Class[]{OrderedRenderCommandQueue.class}, (object, method, objectArray) -> {
            if (method.getName().equals("submitItem")) {
                try {
                    List<BakedQuad> list = ModelVisualRenderer.itemQuads(objectArray[6]);
                    capture.observe((MatrixStack)objectArray[0], list);
                }
                catch (RuntimeException runtimeException) {
                    WeaponTrailRenderer.O(runtimeException);
                }
            }
            try {
                return method.invoke((Object)orderedRenderCommandQueue, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        });
        itemRenderState.render(matrixStack, orderedRenderCommandQueue3, n, n2, n3);
        if (capture.blade != null) {
            WeaponTrailRenderer.e(hand2, itemStack, capture.identity, capture.blade, f, f > 0.0f, orderedRenderCommandQueue2);
        } else if (!z) {
            z = true;
            BlacklistLog.debug("WeaponTrails", "No usable native sword blade quads; this model keeps ordinary rendering without a guessed trail attachment", new Object[0]);
        }
    }

    public static void knife(Hand hand2, ItemStack itemStack, float[] fArray, int n, MatrixStack matrixStack, float f, boolean bl, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (!WeaponTrailRenderer.N(itemStack) || a) {
            return;
        }
        try {
            WeaponBladeGeometry.Blade blade = c.get(fArray);
            if (blade == null) {
                blade = WeaponBladeGeometry.knife(fArray);
                if (blade == null) {
                    return;
                }
                if (c.size() >= 12) {
                    c.clear();
                }
                c.put(fArray, blade);
            }
            WeaponTrailRenderer.e(hand2, itemStack, blade, blade.transform((Matrix4fc)matrixStack.peek().getPositionMatrix(), n), f, bl, orderedRenderCommandQueue);
        }
        catch (RuntimeException runtimeException) {
            WeaponTrailRenderer.O(runtimeException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void e(Hand hand2, ItemStack itemStack, WeaponBladeGeometry.Blade blade, WeaponBladeGeometry.Blade blade2, float f, boolean bl, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        AstralWeaponTrails astralWeaponTrails = AstralWeaponTrails.getInstance();
        if (!WeaponTrailRenderer.N(itemStack) || a) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            if (m != PostEffects.resourceGeneration) {
                WeaponTrailRenderer.clear();
                m = PostEffects.resourceGeneration;
            }
            int n = hand2 == Hand.MAIN_HAND ? 0 : 1;
            WeaponTrailHistory weaponTrailHistory = R[n];
            WeaponTrailGeometry.Parameters parameters = astralWeaponTrails.parameters();
            RenderProfiler.add("Weapon trail blade captures", 1L);
            RenderProfiler.add("Weapon trail active captures", bl && f > 0.0f ? 1L : 0L);
            RenderProfiler.count(n == 0 ? "Weapon trail main swing (milli)" : "Weapon trail offhand swing (milli)", Math.round(f * 1000.0f));
            weaponTrailHistory.capture(V[n].identity(itemStack, blade), blade2.root(), blade2.tip(), VisualClock.time(), f, bl, parameters.duration(), astralWeaponTrails.historyLimit());
            WeaponTrailGeometry.Frame frame = WeaponTrailGeometry.prepare(weaponTrailHistory.snapshot(), VisualClock.time(), parameters);
            RenderProfiler.count("Weapon trail history", WeaponTrailRenderer.points());
            RenderProfiler.add("Weapon trail vertices", frame.vertices());
            if (frame.vertices() == 0) {
                return;
            }
            Materials.verify();
            if (!frame.body().isEmpty()) {
                WeaponTrailRenderer.I(orderedRenderCommandQueue, frame.body(), false);
            }
            if (!frame.light().isEmpty()) {
                WeaponTrailRenderer.I(orderedRenderCommandQueue, frame.light(), true);
            }
        }
        catch (RuntimeException runtimeException) {
            WeaponTrailRenderer.O(runtimeException);
        }
        finally {
            RenderProfiler.end("Weapon trails", l);
        }
    }

    private static void I(OrderedRenderCommandQueue orderedRenderCommandQueue, WeaponTrailGeometry.Mesh mesh, boolean bl) {
        orderedRenderCommandQueue.getBatchingQueue(bl ? 3 : 2).submitCustom(new MatrixStack(), Materials.type(bl), (entry, vertexConsumer) -> {
            try {
                for (int i = 0; i < mesh.size(); ++i) {
                    vertexConsumer.vertex(entry, mesh.x(i), mesh.y(i), mesh.z(i)).color(mesh.color(i));
                }
            }
            catch (RuntimeException runtimeException) {
                WeaponTrailRenderer.O(runtimeException);
            }
        });
    }

    private static void O(RuntimeException runtimeException) {
        for (WeaponTrailHistory weaponTrailHistory : R) {
            weaponTrailHistory.clear();
        }
        if (!a) {
            BlacklistLog.error("WeaponTrails", "Native blade capture/submission failed; trails suspended until toggle or resource reload", runtimeException);
        }
        a = true;
    }

    private WeaponTrailRenderer() {
    }

    private static final class Capture {
        WeaponBladeGeometry.Blade blade;
        WeaponBladeGeometry.Blade identity;

        private Capture() {
        }

        void observe(MatrixStack matrixStack, List<BakedQuad> list) {
            Object object;
            if (list.isEmpty()) {
                return;
            }
            BakedQuad bakedQuad = list.getFirst();
            WeaponBladeGeometry.Blade blade = G.get(bakedQuad);
            if (blade == null) {
                Vector3fc vector3fc;
                int n;
                object = new ArrayList(Math.min(4096, list.size() * 4));
                for (BakedQuad bakedQuad2 : list) {
                    if (bakedQuad2.face().getAxis() == Direction.Axis.Z) continue;
                    for (n = 0; n < 4 && ((ArrayList)object).size() < 4096; ++n) {
                        vector3fc = bakedQuad2.getPosition(n);
                        ((ArrayList)object).add(new Vec3d((double)vector3fc.x(), (double)vector3fc.y(), (double)vector3fc.z()));
                    }
                }
                if (((ArrayList)object).size() < 4) {
                    for (BakedQuad bakedQuad2 : list) {
                        for (n = 0; n < 4 && ((ArrayList)object).size() < 4096; ++n) {
                            vector3fc = bakedQuad2.getPosition(n);
                            ((ArrayList)object).add(new Vec3d((double)vector3fc.x(), (double)vector3fc.y(), (double)vector3fc.z()));
                        }
                    }
                }
                if ((blade = WeaponBladeGeometry.sword((List<Vec3d>)object)) == null) {
                    return;
                }
                if (G.size() >= 32) {
                    G.remove(G.keySet().iterator().next());
                }
                G.put(bakedQuad, blade);
            }
            object = blade.transform((Matrix4fc)matrixStack.peek().getPositionMatrix(), 1);
            if (this.blade == null || ((WeaponBladeGeometry.Blade)object).length() > this.blade.length()) {
                this.blade = (WeaponBladeGeometry.Blade)object;
                this.identity = blade;
            }
        }
    }

    private static final class Materials {
        private static final RenderLayer r = Materials.u(false);
        private static final RenderLayer m = Materials.u(true);
        private static int k = -1;

        private Materials() {
        }

        private static RenderLayer u(boolean bl) {
            RenderPipeline renderPipeline = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)(bl ? "weapon_trail_light" : "weapon_trail_body"))).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(bl ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT).withCull(false).build();
            return RenderLayer.of((String)(bl ? "blacklist_weapon_trail_light" : "blacklist_weapon_trail_body"), (RenderSetup)RenderSetup.builder((RenderPipeline)renderPipeline).translucent().build());
        }

        static RenderLayer type(boolean bl) {
            return bl ? m : r;
        }

        static void verify() {
            if (k == PostEffects.resourceGeneration) {
                return;
            }
            ShaderManager.check(r.getRenderPipeline());
            ShaderManager.check(m.getRenderPipeline());
            k = PostEffects.resourceGeneration;
            BlacklistLog.debug("WeaponTrails", "Native depth-tested hand ribbon materials validated for generation {}", k);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  org.joml.Vector4fc
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.VisualClock;
import net.minecraft.client.render.state.CameraRenderState;
import org.joml.Vector4fc;

public final class GlassMaterial {
    private static Parameters Y = new Parameters(0.65, 0.78, 0.8, 0.18, false);
    private static double s;
    private static int W;
    private static int V;

    public static void prepare(CameraRenderState cameraRenderState) {
        SelfVisuals selfVisuals = SelfVisuals.getInstance();
        if (selfVisuals != null) {
            Y = new Parameters((Double)selfVisuals.glassFlow.getValue(), (Double)selfVisuals.glassGloss.getValue(), (Double)selfVisuals.glassEdge.getValue(), (Double)selfVisuals.glassIridescence.getValue(), (Boolean)selfVisuals.armor.getValue());
        }
        s = VisualClock.time();
        if (RenderFrameContext.captured()) {
            Vector4fc vector4fc = RenderFrameContext.fogColor();
            W = 0xFF000000 | Math.clamp((long)Math.round(vector4fc.x() * 255.0f), 0, 255) << 16 | Math.clamp((long)Math.round(vector4fc.y() * 255.0f), 0, 255) << 8 | Math.clamp((long)Math.round(vector4fc.z() * 255.0f), 0, 255);
        }
    }

    public static boolean available() {
        if (V == PostEffects.resourceGeneration) {
            return false;
        }
        try {
            ModelVisualRenderer.checkGlass();
            return true;
        }
        catch (RuntimeException runtimeException) {
            V = PostEffects.resourceGeneration;
            BlacklistLog.error("Liquid Glass", "Standard material unavailable; native skin retained until resource reload", runtimeException);
            return false;
        }
    }

    public static boolean affectArmor() {
        return GlassMaterial.Y.armor;
    }

    public static void suspend(RuntimeException runtimeException) {
        V = PostEffects.resourceGeneration;
        BlacklistLog.error("Liquid Glass", "Material submission failed; native geometry retained until resource reload", runtimeException);
    }

    public static int encodedColor(SelfVisuals selfVisuals, double d) {
        return (int)(Math.clamp(d, 0.0, 1.0) * 255.0) << 24 | (int)(GlassMaterial.Y.gloss * 255.0) << 16 | (int)(GlassMaterial.Y.edge * 255.0) << 8 | (int)(GlassMaterial.Y.iridescence * 255.0);
    }

    public static double phase(SelfVisuals selfVisuals) {
        return s * GlassMaterial.Y.flow % (Math.PI * 2);
    }

    public static int environmentRG() {
        return W >>> 8 & 0xFFFF;
    }

    public static int environmentB() {
        return W & 0xFF;
    }

    private GlassMaterial() {
    }

    static {
        W = -7891281;
        V = -1;
    }

    private record Parameters(double flow, double gloss, double edge, double iridescence, boolean armor) {
    }
}


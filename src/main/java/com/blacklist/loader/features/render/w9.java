/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.WaypointMarkers
 *  com.blacklist.loader.WaypointMarkers$Host
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ProjectedBox
 *  com.blacklist.render.ProjectedBox$Label
 *  com.blacklist.render.Render2D
 *  com.blacklist.waypoint.Waypoint
 *  com.blacklist.waypoint.WaypointCoords
 *  org.joml.Matrix4f
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.WaypointMarkers;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render2D;
import com.blacklist.waypoint.Waypoint;
import com.blacklist.waypoint.WaypointCoords;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.text.MutableText;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class w9
implements WaypointMarkers {
    private static final int V = 64;
    private static final int t = -1;
    private static final int D = 0xD8D8D8;
    private static final int J = 0x40000000;
    private static final int m = 5;
    public static final double o = 64.0;
    private static final float C = 2.0f;

    public static double R(double d2) {
        return d2 > 64.0 ? 64.0 / d2 : 1.0;
    }

    public static float k(List<float[]> list, float f2, float f3, float f4, float f5) {
        float f6 = f3;
        boolean bl = true;
        while (bl) {
            bl = false;
            for (float[] fArray : list) {
                boolean bl2;
                boolean bl3 = bl2 = f2 - f4 < fArray[2] && f2 + f4 > fArray[0] && f6 - f5 < fArray[3] && f6 + f5 > fArray[1];
                if (!bl2) continue;
                f6 = fArray[1] - f5 - 2.0f;
                bl = true;
            }
        }
        list.add(new float[]{f2 - f4, f6 - f5, f2 + f4, f6 + f5});
        return f6;
    }

    public static double Z(double d2, double d3, double d4) {
        return d2 + (d3 - d2) * d4;
    }

    private static List<Waypoint> U(WaypointMarkers.Host host, Vec3d vec3d) {
        String string = host.dimension();
        ArrayList<Waypoint> arrayList = new ArrayList<Waypoint>();
        for (Waypoint waypoint2 : host.waypoints()) {
            if (!waypoint2.visible() || !waypoint2.dimension().equals(string)) continue;
            arrayList.add(waypoint2);
        }
        arrayList.sort(Comparator.comparingDouble(waypoint -> vec3d.squaredDistanceTo((double)waypoint.x() + 0.5, (double)waypoint.y() + 0.5, (double)waypoint.z() + 0.5)));
        return arrayList.size() > 64 ? arrayList.subList(0, 64) : arrayList;
    }

    private static Vec3d F(Vec3d vec3d, double d2, double d3, double d4, double d5) {
        return new Vec3d(w9.Z(vec3d.x, d2, d5), w9.Z(vec3d.y, d3, d5), w9.Z(vec3d.z, d4, d5));
    }

    public void drawWorld(WaypointMarkers.Host host) {
        try {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Camera camera = minecraftClient.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)camera.getRotation());
            Vec3d vec3d2 = vec3d.add((double)vector3f.x * 0.5, (double)vector3f.y * 0.5, (double)vector3f.z * 0.5);
            int n2 = minecraftClient.world.getBottomY();
            int n3 = minecraftClient.world.getTopYInclusive() + 1;
            boolean bl = host.beams();
            boolean bl2 = host.tracers();
            for (Waypoint waypoint : w9.U(host, vec3d)) {
                double d2;
                double d3 = (double)waypoint.x() + 0.5;
                double d4 = (double)waypoint.y() + 0.5;
                double d5 = (double)waypoint.z() + 0.5;
                double d6 = Math.sqrt(vec3d.squaredDistanceTo(d3, d4, d5));
                int n4 = ColorUtil.alpha((int)waypoint.color(), (double)(Math.clamp((d6 - 1.0) / 6.0, 0.0, 1.0) * 0.85));
                if (bl) {
                    d2 = w9.R(Math.hypot(d3 - vec3d.x, d5 - vec3d.z));
                    GizmoDrawing.line(w9.F(vec3d, d3, n2, d5, d2), w9.F(vec3d, d3, n3, d5, d2), n4, 2.5f).ignoreOcclusion();
                    if (d6 <= 64.0) {
                        GizmoDrawing.box(new Box(waypoint.x(), waypoint.y(), waypoint.z(), waypoint.x() + 1, waypoint.y() + 1, waypoint.z() + 1), DrawStyle.filledAndStroked(n4, 1.5f, ColorUtil.alpha((int)waypoint.color(), (double)0.12))).ignoreOcclusion();
                    }
                }
                if (!bl2) continue;
                d2 = w9.R(d6);
                GizmoDrawing.line(vec3d2, w9.F(vec3d, d3, d4, d5, d2), ColorUtil.alpha((int)waypoint.color(), (double)0.7), 1.5f).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Waypoints", (String)"World markers failed", (Throwable)runtimeException);
        }
    }

    public void drawLabels(WaypointMarkers.Host host, DrawContext drawContext) {
        try {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Camera camera = minecraftClient.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Matrix4f matrix4f = EspStyle.liveViewProjection((Matrix4f)new Matrix4f());
            Vector3f vector3f = camera.getRotation().transform(new Vector3f(0.0f, 0.025f, 0.0f));
            int n2 = minecraftClient.getWindow().getScaledWidth();
            int n3 = minecraftClient.getWindow().getScaledHeight();
            boolean bl = false;
            ArrayList<float[]> arrayList = new ArrayList<float[]>();
            for (Waypoint waypoint : w9.U(host, vec3d)) {
                double d2;
                double d3;
                double d4;
                double d5;
                double d6 = (double)waypoint.x() + 0.5;
                ProjectedBox.Label label = ProjectedBox.label((Vec3d)w9.F(vec3d, d6, d5 = (double)waypoint.y() + 1.5, d4 = (double)waypoint.z() + 0.5, d3 = w9.R(d2 = Math.sqrt(vec3d.squaredDistanceTo(d6, d5, d4)))), (Vec3d)vec3d, (Matrix4f)matrix4f, (Vector3f)vector3f, (int)n2, (int)n3, (boolean)bl);
                if (label == null) continue;
                w9.p(host, drawContext, waypoint, label, d2, arrayList);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Waypoints", (String)"Labels failed", (Throwable)runtimeException);
        }
    }

    private static float C(float f2) {
        double d2 = MinecraftClient.getInstance().getWindow().getScaleFactor();
        return (float)((double)Math.round((double)f2 * d2) / d2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void p(WaypointMarkers.Host host, DrawContext drawContext, Waypoint waypoint, ProjectedBox.Label label, double d2, List<float[]> list) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        MutableText mutableText = Text.literal(waypoint.name());
        if (host.distance()) {
            mutableText.append(Text.literal(" " + WaypointCoords.distance((double)d2)).withColor(0xD8D8D8));
        }
        int n2 = minecraftClient.textRenderer.getWidth(mutableText);
        float f2 = host.labelScale();
        float f3 = (float)(n2 + 2) * f2 / 2.0f;
        float f4 = 5.5f * f2;
        float f5 = host.beams() ? label.x() + 5.0f + f3 : label.x();
        float f6 = w9.k(list, f5, label.y(), f3, f4);
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(w9.C(f5 - f3), w9.C(f6 - f4)).scale(f2);
            Render2D.rect((DrawContext)drawContext, (int)0, (int)0, (int)(n2 + 2), (int)11, (int)0x40000000);
            drawContext.drawText(minecraftClient.textRenderer, mutableText, 1, 1, -1, true);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }
}


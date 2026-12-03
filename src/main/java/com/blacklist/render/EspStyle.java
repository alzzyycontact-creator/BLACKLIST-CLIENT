/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.debug.gizmo.VisibilityConfigurable
 *  net.minecraft.client.render.DrawStyle
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.world.debug.gizmo.TextGizmo$Style
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 *  org.joml.Matrix4f
 */
package com.blacklist.render;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.Theme;
import com.blacklist.util.EntityHealth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.debug.gizmo.VisibilityConfigurable;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.TextGizmo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

public final class EspStyle {
    private final ModeSetting A = new ModeSetting("Color", "Theme follows your live accent colors", "Theme", "Theme", "Category", "Custom", "Distance", "Health", "Rainbow");
    private final ColorSetting W = new ColorSetting("Custom Color", "Color used by Custom mode", -4291585);
    private final NumberSetting u = new NumberSetting("Line Width", "Outline width in pixels", 1.5, 0.5, 4.0, 0.25);
    private final NumberSetting S = new NumberSetting("Fill Opacity", "Soft fill for Filled mode", 0.12, 0.0, 0.5, 0.02);
    private final BooleanSetting E = new BooleanSetting("Through Walls", "Show boxes and lines behind solid blocks; silhouettes always show through", true);

    public EspStyle(Consumer<Setting<?>> consumer) {
        this(consumer, true);
    }

    public EspStyle(Consumer<Setting<?>> consumer, boolean bl) {
        this.W.visibleWhen(() -> this.A.is("Custom"));
        for (Setting setting : List.of(this.A, this.W, this.u, this.E)) {
            consumer.accept(setting);
        }
        if (bl) {
            consumer.accept(this.S);
        }
    }

    public void visibility(BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2, BooleanSupplier booleanSupplier3, BooleanSupplier booleanSupplier4) {
        this.A.visibleWhen(booleanSupplier);
        this.W.visibleWhen(() -> booleanSupplier.getAsBoolean() && this.A.is("Custom"));
        this.u.visibleWhen(booleanSupplier2);
        this.E.visibleWhen(booleanSupplier3);
        this.S.visibleWhen(booleanSupplier4);
    }

    public List<Setting<?>> paletteSettings() {
        return List.of(this.A, this.W);
    }

    public List<Setting<?>> lineSettings() {
        return List.of(this.u, this.E);
    }

    public List<Setting<?>> fillSettings() {
        return List.of(this.S);
    }

    public boolean throughWalls() {
        return (Boolean)this.E.getValue();
    }

    public double fillOpacity() {
        return (Double)this.S.getValue();
    }

    public float width() {
        return ((Double)this.u.getValue()).floatValue();
    }

    public int color(int n, double d, double d2, double d3, int n2) {
        int n3 = switch ((String)this.A.getValue()) {
            case "Category" -> n;
            case "Custom" -> (Integer)this.W.getValue();
            case "Distance" -> Theme.gradient(Math.clamp(d / d2, 0.0, 1.0));
            case "Health" -> ColorUtil.mix(-1017711, -7347266, d3);
            case "Rainbow" -> ColorUtil.hsv((float)(System.currentTimeMillis() % 6000L) / 6000.0f + (float)n2 * 0.037f, 0.45f, 1.0f);
            default -> Theme.gradient(0.25);
        };
        return ColorUtil.fade(n3, EspStyle.fade(d, d2));
    }

    public static double fade(double d, double d2) {
        if (d2 <= 0.0 || d >= d2) {
            return 0.0;
        }
        double d3 = Math.clamp((d / d2 - 0.65) / 0.35, 0.0, 1.0);
        return 1.0 - d3 * d3 * (3.0 - 2.0 * d3);
    }

    public static List<Entity> nearest(Iterable<Entity> iterable, Entity entity, double d, int n, Predicate<Entity> predicate) {
        double d2 = d * d;
        ArrayList<Entity> arrayList = new ArrayList<Entity>();
        for (Entity entity2 : iterable) {
            if (entity2 == entity || !entity2.isAlive() || !(entity.squaredDistanceTo(entity2) <= d2) || !predicate.test(entity2)) continue;
            arrayList.add(entity2);
        }
        if (arrayList.size() > 1) {
            arrayList.sort(Comparator.comparingDouble(arg_0 -> ((Entity)entity).squaredDistanceTo(arg_0)));
        }
        return arrayList.size() > n ? List.copyOf(arrayList.subList(0, Math.max(0, n))) : arrayList;
    }

    public static Matrix4f liveViewProjection(Matrix4f matrix4f) {
        return RenderFrameContext.viewProjection(matrix4f);
    }

    public static Vec3d renderPosition(Entity entity, float f) {
        return new Vec3d(MathHelper.lerp((double)f, (double)entity.lastRenderX, (double)entity.getX()), MathHelper.lerp((double)f, (double)entity.lastRenderY, (double)entity.getY()), MathHelper.lerp((double)f, (double)entity.lastRenderZ, (double)entity.getZ()));
    }

    public static Box interpolated(Entity entity, float f) {
        return entity.getBoundingBox().offset(EspStyle.renderPosition(entity, f).subtract(entity.getEntityPos())).expand(0.025);
    }

    private void v(VisibilityConfigurable visibilityConfigurable) {
        if (((Boolean)this.E.getValue()).booleanValue()) {
            visibilityConfigurable.ignoreOcclusion();
        }
    }

    public void line(Vec3d vec3d, Vec3d vec3d2, int n) {
        this.v(GizmoDrawing.line((Vec3d)vec3d, (Vec3d)vec3d2, (int)n, (float)this.width()));
    }

    public void box(Box box2, String string, int n) {
        if (n >>> 24 == 0) {
            return;
        }
        if (string.equals("Corners")) {
            double d = box2.getLengthX() * 0.25;
            double d2 = box2.getLengthY() * 0.18;
            double d3 = box2.getLengthZ() * 0.25;
            for (int i = 0; i < 2; ++i) {
                for (int j = 0; j < 2; ++j) {
                    for (int k = 0; k < 2; ++k) {
                        Vec3d vec3d = new Vec3d(i == 0 ? box2.minX : box2.maxX, j == 0 ? box2.minY : box2.maxY, k == 0 ? box2.minZ : box2.maxZ);
                        this.line(vec3d, vec3d.add(i == 0 ? d : -d, 0.0, 0.0), n);
                        this.line(vec3d, vec3d.add(0.0, j == 0 ? d2 : -d2, 0.0), n);
                        this.line(vec3d, vec3d.add(0.0, 0.0, k == 0 ? d3 : -d3), n);
                    }
                }
            }
        } else {
            int n2 = string.equals("Filled") ? ColorUtil.fade(n, (Double)this.S.getValue()) : 0;
            this.v(GizmoDrawing.box((Box)box2, (DrawStyle)DrawStyle.filledAndStroked((int)n, (float)this.width(), (int)n2)));
        }
    }

    public void healthBar(Box box2, double d, int n) {
        Vec3d vec3d = new Vec3d(box2.minX - 0.08, box2.minY, box2.minZ);
        this.v(GizmoDrawing.line((Vec3d)vec3d, (Vec3d)vec3d.add(0.0, box2.getLengthY(), 0.0), (int)ColorUtil.fade(Theme.BORDER, (double)(n >>> 24) / 255.0), (float)(this.width() + 1.0f)));
        int n2 = ColorUtil.mix(-1017711, -7347266, d);
        this.line(vec3d, vec3d.add(0.0, box2.getLengthY() * Math.clamp(d, 0.0, 1.0), 0.0), ColorUtil.alpha(n2, (double)(n >>> 24) / 255.0));
    }

    public void label(Vec3d vec3d, String string, int n) {
        this.v(GizmoDrawing.text((String)string, (Vec3d)vec3d, (TextGizmo.Style)TextGizmo.Style.left((int)n).scaled(0.7f)));
    }

    public static double health(LivingEntity livingEntity) {
        return EntityHealth.ratio(livingEntity);
    }
}


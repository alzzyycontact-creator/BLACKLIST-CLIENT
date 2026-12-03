/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ShoulderView
 *  com.blacklist.loader.ShoulderView$Facing
 *  com.blacklist.module.modules.render.Ui3D$Pose
 *  com.blacklist.render.GuiWarp
 *  com.blacklist.render.GuiWarp$Frame
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.ShoulderView;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;

public final class rh
implements ShoulderView {
    private static final double f = 3.5;
    private boolean C;

    public Ui3D.Pose cameraPose(Vec3d vec3d, float f2, float f3, Entity entity, float f4, float f5, double d2, double d3, double d4, float f6, boolean bl) {
        Vec3d vec3d2;
        float f7;
        Vec3d vec3d3 = entity.getLerpedPos(f4);
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            f7 = livingEntity.getScale();
        } else {
            f7 = 1.0f;
        }
        float f8 = f7;
        float f9 = entity.getYaw(f4);
        float f10 = f6;
        double d5 = Math.toRadians(f9);
        double d6 = Math.toRadians(f10);
        Vec3d vec3d4 = new Vec3d(-Math.sin(d5) * Math.cos(d6), -Math.sin(d6), Math.cos(d5) * Math.cos(d6));
        Vec3d vec3d5 = new Vec3d(-Math.cos(d5), 0.0, -Math.sin(d5));
        Vec3d vec3d6 = vec3d3.add(0.0, (double)entity.getHeight() * 0.6 + d4 * (double)f8, 0.0);
        double d7 = (double)(bl ? 1 : -1) * d3 * (double)f8;
        Vec3d vec3d7 = vec3d6.subtract(vec3d4.multiply(d2 * (double)f8)).add(vec3d5.multiply(d7));
        BlockHitResult blockHitResult = entity.getEntityWorld().raycast(new RaycastContext(vec3d6, vec3d7, RaycastContext.ShapeType.field_23142, RaycastContext.FluidHandling.field_1348, entity));
        if (blockHitResult.getType() != HitResult.Type.field_1333) {
            vec3d2 = blockHitResult.getPos().subtract(vec3d6);
            double d8 = vec3d2.length();
            vec3d7 = d8 < 1.0E-4 ? vec3d6 : vec3d6.add(vec3d2.multiply(Math.max(0.0, d8 - 0.2) / d8));
        }
        vec3d2 = vec3d.lerp(vec3d7, f5);
        return new Ui3D.Pose(vec3d2.x, vec3d2.y, vec3d2.z, f2 + MathHelper.wrapDegrees(f9 - f2) * f5, MathHelper.lerp(f5, f3, f10));
    }

    public ShoulderView.Facing lookAt(Vec3d vec3d, Vec3d vec3d2, float f2) {
        double d2 = vec3d2.x - vec3d.x;
        double d3 = vec3d2.y - vec3d.y;
        double d4 = vec3d2.z - vec3d.z;
        return new ShoulderView.Facing((float)Math.toDegrees(Math.atan2(-d2, d4)), (float)(-Math.toDegrees(Math.atan2(d3, Math.hypot(d2, d4)))), f2);
    }

    public void face(ShoulderView.Facing facing, LivingEntityRenderState livingEntityRenderState) {
        float f2 = livingEntityRenderState.bodyYaw;
        float f3 = f2 + livingEntityRenderState.relativeHeadYaw;
        float f4 = facing.weight();
        float f5 = f2 + MathHelper.wrapDegrees(facing.yaw() - f2) * f4;
        float f6 = f3 + MathHelper.wrapDegrees(facing.yaw() - f3) * f4;
        livingEntityRenderState.bodyYaw = f5;
        livingEntityRenderState.relativeHeadYaw = MathHelper.wrapDegrees(f6 - f5);
        if (!Float.isNaN(facing.pitch())) {
            livingEntityRenderState.pitch = MathHelper.lerp(f4, livingEntityRenderState.pitch, facing.pitch());
        }
    }

    public float bodyYaw(ShoulderView.Facing facing, float f2) {
        return f2 + MathHelper.wrapDegrees(facing.yaw() - f2) * facing.weight();
    }

    public GuiWarp.Frame layout(Screen screen, double[] dArray, double d2, boolean bl, double d3, double d4) {
        double d5 = dArray[0];
        double d6 = dArray[1];
        double d7 = dArray[2];
        double d8 = dArray[3];
        double d9 = (d5 + d7) / 2.0;
        double d10 = (d6 + d8) / 2.0;
        int n2 = bl ? 1 : -1;
        double d11 = (double)(-n2) * Math.toRadians(d3);
        double d12 = 3.5 * Math.max(1.0, (d7 - d5) / 2.0);
        double[] dArray2 = GuiWarp.Frame.of((double)d9, (double)d10, (double)0.0, (double)0.0, (double)1.0, (double)d11, (double)d12).bounds(d5, d6, d7, d8);
        double d13 = 8.0;
        double d14 = screen.width;
        double d15 = screen.height;
        double d16 = Math.min(Math.min(d4 / 100.0 * d15, d15 - 2.0 * d13) / (dArray2[3] - dArray2[1]), (d14 * 0.5 - d13) / (dArray2[2] - dArray2[0]));
        double d17 = n2 > 0 ? d14 * 0.71 : d14 * 0.29;
        double d18 = d17 - d16 * (dArray2[0] + dArray2[2]) / 2.0;
        d18 = n2 > 0 ? Math.min(d18, d14 - d13 - d16 * dArray2[2]) : Math.max(d18, d13 - d16 * dArray2[0]);
        double d19 = d15 / 2.0 - d16 * (dArray2[1] + dArray2[3]) / 2.0;
        if (d2 >= 0.999 && !this.C) {
            this.C = true;
            BlacklistLog.debug((String)"GUI", (String)"3D UI menu settled: {} content {}..{} x {}..{} (measured={}), scale {}, target {} {} in {}x{}", (Object[])new Object[]{screen.getClass().getSimpleName(), Math.round(d5), Math.round(d7), Math.round(d6), Math.round(d8), GuiWarp.content((Object)screen) != null, String.format(Locale.ROOT, "%.2f", d16), Math.round(d18), Math.round(d19), screen.width, screen.height});
        } else if (d2 < 0.5) {
            this.C = false;
        }
        double d20 = d2;
        double d21 = MathHelper.lerp(d20, 1.0, d16);
        return GuiWarp.Frame.of((double)d9, (double)d10, (double)MathHelper.lerp(d20, d9, d18), (double)MathHelper.lerp(d20, d10, d19), (double)d21, (double)(d11 * d20), (double)(d12 * d21));
    }
}


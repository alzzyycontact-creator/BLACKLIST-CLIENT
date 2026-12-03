/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CharacterBody
 *  com.blacklist.module.modules.render.Ui3D
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.SahurRenderer
 *  com.blacklist.render.emote.EmoteAnimation
 *  com.blacklist.render.emote.EmoteRenderState
 *  com.blacklist.render.kill.TungTungWalk
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.CharacterBody;
import com.blacklist.loader.features.render.bx;
import com.blacklist.loader.features.render.gl;
import com.blacklist.loader.features.render.r2;
import com.blacklist.loader.features.render.wo;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.SahurRenderer;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.kill.TungTungWalk;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;
import org.joml.Matrix4f;

public final class gt
implements CharacterBody {
    private final Matrix4f E = new Matrix4f();
    private float h;
    private boolean k;
    private TungTungWalk W;
    private bx L;
    private final Matrix4f y = new Matrix4f();
    private final float[] K = new float[EmoteAnimation.VALUES];
    private boolean p;

    public boolean ready(boolean bl) {
        return bl ? wo.z() && this.L != null : SahurRenderer.ready();
    }

    public boolean loaded(boolean bl) {
        return bl ? wo.z() && this.L != null && this.L.S() == wo.Z() : SahurRenderer.ready() && this.W != null && this.W.source() == SahurRenderer.data();
    }

    public void load(boolean bl, double d2) {
        if (bl) {
            wo.prepare();
            if (this.L == null || this.L.S() != wo.Z()) {
                this.L = new bx(wo.Z());
            }
            BlacklistLog.debug((String)"PlayerModel", (String)"Banana ready: {} triangles, {} vertices, scale={}", (Object[])new Object[]{this.L.S().i(), this.L.S().T(), d2});
            return;
        }
        SahurRenderer.prepare();
        if (this.W == null || this.W.source() != SahurRenderer.data()) {
            this.W = new TungTungWalk(SahurRenderer.data());
        }
        BlacklistLog.debug((String)"PlayerModel", (String)"Sahur ready: walk rig, {} triangles, scale={}", (Object[])new Object[]{this.W.mesh().triangles(), d2});
    }

    public long pose(boolean bl, ClientPlayerEntity clientPlayerEntity, LivingEntityRenderState livingEntityRenderState, float f2, Vec3d vec3d, float f3) {
        this.h = f3;
        this.k = clientPlayerEntity.isInSneakingPose();
        if (bl) {
            return this.a(clientPlayerEntity, livingEntityRenderState, f2, vec3d);
        }
        this.W.pose(livingEntityRenderState.limbSwingAnimationProgress, livingEntityRenderState.limbSwingAmplitude);
        r2.G(this.E, SahurRenderer.data(), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderX, clientPlayerEntity.getX()) - vec3d.x), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderY, clientPlayerEntity.getY()) - vec3d.y), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderZ, clientPlayerEntity.getZ()) - vec3d.z), (float)Math.toRadians(Ui3D.bodyYaw((Entity)clientPlayerEntity, (float)MathHelper.lerpAngleDegrees(f2, clientPlayerEntity.lastBodyYaw, clientPlayerEntity.bodyYaw), (float)f2)), this.h, this.k);
        return 0L;
    }

    private long a(ClientPlayerEntity clientPlayerEntity, LivingEntityRenderState livingEntityRenderState, float f2, Vec3d vec3d) {
        EmoteRenderState emoteRenderState;
        long l5 = System.nanoTime();
        float[] fArray = null;
        float f3 = 0.0f;
        if (livingEntityRenderState instanceof EmoteRenderState && (emoteRenderState = (EmoteRenderState)livingEntityRenderState).blacklist$emoteWeight() > 0.0f) {
            fArray = emoteRenderState.blacklist$emoteSample();
            f3 = emoteRenderState.blacklist$emoteWeight();
        }
        bx.p(this.K, livingEntityRenderState.limbSwingAnimationProgress, livingEntityRenderState.limbSwingAmplitude, livingEntityRenderState.age, livingEntityRenderState.relativeHeadYaw, livingEntityRenderState.pitch, this.k);
        if (fArray != null) {
            bx.D(this.K, fArray, f3);
        }
        this.L.f(this.K, 1.0f - f3);
        if (fArray != null && !this.p) {
            BlacklistLog.debug((String)"PlayerModel", (String)"Banana emote started", (Object[])new Object[0]);
        }
        this.p = fArray != null;
        float f4 = fArray != null ? livingEntityRenderState.bodyYaw : Ui3D.bodyYaw((Entity)clientPlayerEntity, (float)MathHelper.lerpAngleDegrees(f2, clientPlayerEntity.lastBodyYaw, clientPlayerEntity.bodyYaw), (float)f2);
        gl.K(this.y, this.L.S(), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderX, clientPlayerEntity.getX()) - vec3d.x), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderY, clientPlayerEntity.getY()) - vec3d.y), (float)(MathHelper.lerp(f2, clientPlayerEntity.lastRenderZ, clientPlayerEntity.getZ()) - vec3d.z), (float)Math.toRadians(f4), this.h, fArray, f3);
        return System.nanoTime() - l5;
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        if (bl) {
            wo.R(matrixStack, renderBatch, this.y, this.L);
        } else {
            SahurRenderer.render((MatrixStack)matrixStack, (RenderBatch)renderBatch, (Matrix4f)this.E, (float[])this.W.vertices(), (int[])this.W.mesh().colors());
        }
    }

    public void attach(boolean bl, LivingEntityRenderState livingEntityRenderState, Arm arm, MatrixStack matrixStack) {
        boolean bl2;
        boolean bl3 = bl2 = arm == Arm.field_6183;
        if (bl) {
            float f2;
            if (livingEntityRenderState instanceof EmoteRenderState) {
                EmoteRenderState emoteRenderState = (EmoteRenderState)livingEntityRenderState;
                f2 = emoteRenderState.blacklist$emoteWeight();
            } else {
                f2 = 0.0f;
            }
            float f3 = f2;
            gl.Y(matrixStack, this.L.S(), this.L.q(bl2), bl2, this.h, this.k, livingEntityRenderState.baseScale, f3 > 0.0f ? ((EmoteRenderState)livingEntityRenderState).blacklist$emoteSample() : null, f3);
            return;
        }
        r2.h(matrixStack, SahurRenderer.data(), bl2, this.W.palm(bl2, r2.G(bl2)), this.h, this.k, livingEntityRenderState.baseScale);
    }
}


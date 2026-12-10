/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.WalkChoreography
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.WalkChoreography;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class gy
implements WalkChoreography {
    public float[] pose(String string, float f2, PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
        return gy.z(string, f2, playerEntityModel, playerEntityRenderState);
    }

    public static float[] z(String string, float f2, PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
        float f3 = Math.min(1.0f, playerEntityRenderState.limbSwingAmplitude) * f2 / 100.0f;
        if (f3 < 0.02f) {
            return null;
        }
        float f4 = playerEntityRenderState.limbSwingAnimationProgress * 0.6662f;
        float f5 = (float)Math.sin(f4);
        float f6 = (float)Math.cos(f4);
        float f7 = Math.max(0.0f, f5);
        float f8 = Math.max(0.0f, -f5);
        float f9 = 0.3f + Math.max(0.0f, -f6) * 0.4f;
        float f10 = 0.3f + Math.max(0.0f, f6) * 0.4f;
        float f11 = f7 * 1.1f;
        float f12 = f8 * 1.1f;
        switch (string) {
            case "Swagger": {
                playerEntityModel.body.yaw += f5 * 0.28f * f3;
                playerEntityModel.rightArm.pitch = f6 * 1.25f * f3;
                playerEntityModel.leftArm.pitch = -f6 * 1.25f * f3;
                playerEntityModel.rightArm.roll += 0.18f * f3;
                playerEntityModel.leftArm.roll -= 0.18f * f3;
                playerEntityModel.head.roll += f5 * 0.08f * f3;
                f9 = 0.45f + Math.max(0.0f, -f6) * 0.4f;
                f10 = 0.45f + Math.max(0.0f, f6) * 0.4f;
                f11 = f7 * 0.9f;
                f12 = f8 * 0.9f;
                break;
            }
            case "Robot": {
                float f13 = (float)Math.round(f6 * 2.0f) / 2.0f;
                playerEntityModel.rightArm.pitch = f13 * 0.8f * f3;
                playerEntityModel.leftArm.pitch = -f13 * 0.8f * f3;
                playerEntityModel.leftArm.roll = 0.0f;
                playerEntityModel.rightArm.roll = 0.0f;
                playerEntityModel.rightLeg.pitch = -f13 * 0.7f * f3;
                playerEntityModel.leftLeg.pitch = f13 * 0.7f * f3;
                playerEntityModel.head.pitch = 0.0f;
                playerEntityModel.head.yaw = 0.0f;
                f10 = 1.57f;
                f9 = 1.57f;
                f11 = Math.max(0.0f, f13) * 0.6f;
                f12 = Math.max(0.0f, -f13) * 0.6f;
                break;
            }
            case "Sneaky": {
                playerEntityModel.rightArm.pitch = (-0.7f + f6 * 0.25f) * f3;
                playerEntityModel.leftArm.pitch = (-0.7f - f6 * 0.25f) * f3;
                playerEntityModel.rightArm.roll -= 0.1f * f3;
                playerEntityModel.leftArm.roll += 0.1f * f3;
                playerEntityModel.body.pitch += 0.2f * f3;
                playerEntityModel.head.pitch += 0.15f * f3;
                playerEntityModel.rightLeg.pitch = f6 * 0.7f * f3;
                playerEntityModel.leftLeg.pitch = -f6 * 0.7f * f3;
                f10 = 1.5f;
                f9 = 1.5f;
                f11 = 0.7f + f7 * 0.5f;
                f12 = 0.7f + f8 * 0.5f;
                break;
            }
            case "Hands in pockets": {
                playerEntityModel.rightArm.pitch = playerEntityModel.leftArm.pitch = 0.2f * f3;
                playerEntityModel.rightArm.roll = 0.05f;
                playerEntityModel.leftArm.roll = -0.05f;
                playerEntityModel.rightLeg.pitch *= 0.75f;
                playerEntityModel.leftLeg.pitch *= 0.75f;
                playerEntityModel.head.roll += f5 * 0.05f * f3;
                f10 = 0.9f;
                f9 = 0.9f;
                f11 = f7 * 0.6f;
                f12 = f8 * 0.6f;
                break;
            }
            case "Ninja run": {
                playerEntityModel.rightArm.pitch = playerEntityModel.leftArm.pitch = 1.25f * f3;
                playerEntityModel.rightArm.roll = 0.2f * f3;
                playerEntityModel.leftArm.roll = -0.2f * f3;
                playerEntityModel.body.pitch += 0.35f * f3;
                playerEntityModel.head.pitch -= 0.2f * f3;
                playerEntityModel.rightLeg.pitch = f6 * 1.6f * f3;
                playerEntityModel.leftLeg.pitch = -f6 * 1.6f * f3;
                f10 = 0.1f;
                f9 = 0.1f;
                f11 = f7 * 1.5f;
                f12 = f8 * 1.5f;
                break;
            }
            case "Zombie": {
                playerEntityModel.rightArm.pitch = -1.45f + f5 * 0.06f;
                playerEntityModel.leftArm.pitch = -1.45f - f5 * 0.06f;
                playerEntityModel.rightLeg.pitch *= 0.45f;
                playerEntityModel.leftLeg.pitch *= 0.45f;
                playerEntityModel.head.roll += f5 * 0.12f * f3;
                playerEntityModel.body.roll += f5 * 0.05f * f3;
                f10 = 0.15f;
                f9 = 0.15f;
                f11 = f7 * 0.3f;
                f12 = f8 * 0.3f;
                break;
            }
            case "Bouncy": {
                playerEntityModel.rightArm.pitch = f6 * 1.3f * f3;
                playerEntityModel.leftArm.pitch = -f6 * 1.3f * f3;
                playerEntityModel.rightLeg.pitch = f6 * 1.5f * f3;
                playerEntityModel.leftLeg.pitch = -f6 * 1.5f * f3;
                playerEntityModel.head.pitch += Math.abs(f5) * 0.12f * f3;
                f10 = 0.8f;
                f9 = 0.8f;
                f11 = f7 * 1.6f;
                f12 = f8 * 1.6f;
                break;
            }
            case "Runway": {
                playerEntityModel.body.roll += f5 * 0.1f * f3;
                playerEntityModel.body.yaw += f5 * 0.12f * f3;
                playerEntityModel.rightArm.pitch = f6 * 0.45f * f3;
                playerEntityModel.leftArm.pitch = -f6 * 0.45f * f3;
                playerEntityModel.rightLeg.yaw = -0.18f * f3;
                playerEntityModel.leftLeg.yaw = 0.18f * f3;
                playerEntityModel.head.roll -= f5 * 0.04f * f3;
                f10 = 0.25f;
                f9 = 0.25f;
                f11 = f7 * 0.7f;
                f12 = f8 * 0.7f;
                break;
            }
        }
        return new float[]{-f9 * f3, -f10 * f3, f11 * f3, f12 * f3};
    }
}


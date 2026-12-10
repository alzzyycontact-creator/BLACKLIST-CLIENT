/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.BipedEntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.util.math.RotationAxis
 *  org.joml.Quaternionfc
 */
package com.blacklist.render.emote;

import com.blacklist.render.Poses;
import com.blacklist.render.emote.EmoteAnimation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class EmotePose {
    private EmotePose() {
    }

    public static void apply(BipedEntityModel<?> bipedEntityModel, float[] fArray, float f) {
        EmotePose.S(bipedEntityModel.head, fArray, EmoteAnimation.Part.HEAD, f);
        EmotePose.S(bipedEntityModel.body, fArray, EmoteAnimation.Part.TORSO, f);
        EmotePose.S(bipedEntityModel.rightArm, fArray, EmoteAnimation.Part.RIGHT_ARM, f);
        EmotePose.S(bipedEntityModel.leftArm, fArray, EmoteAnimation.Part.LEFT_ARM, f);
        EmotePose.S(bipedEntityModel.rightLeg, fArray, EmoteAnimation.Part.RIGHT_LEG, f);
        EmotePose.S(bipedEntityModel.leftLeg, fArray, EmoteAnimation.Part.LEFT_LEG, f);
    }

    public static float[] bends(float[] fArray, float f) {
        EmoteAnimation.Part[] partArray = new EmoteAnimation.Part[]{EmoteAnimation.Part.RIGHT_ARM, EmoteAnimation.Part.LEFT_ARM, EmoteAnimation.Part.RIGHT_LEG, EmoteAnimation.Part.LEFT_LEG};
        float[] fArray2 = null;
        for (int i = 0; i < partArray.length; ++i) {
            float f2 = fArray[partArray[i].ordinal() * 10 + 6];
            if (Float.isNaN(f2)) continue;
            if (fArray2 == null) {
                fArray2 = new float[4];
            }
            fArray2[i] = f2 * f;
        }
        return fArray2;
    }

    public static void body(MatrixStack matrixStack, float[] fArray, float f) {
        int n = EmoteAnimation.Part.BODY.ordinal() * 10;
        matrixStack.translate(EmotePose.n(fArray[n], f), EmotePose.n(fArray[n + 1], f) + 0.7f, EmotePose.n(fArray[n + 2], f));
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotation(EmotePose.n(fArray[n + 5], f)));
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotation(EmotePose.n(fArray[n + 4], f)));
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotation(EmotePose.n(fArray[n + 3], f)));
        matrixStack.translate(0.0f, -0.7f, 0.0f);
    }

    private static void S(ModelPart modelPart, float[] fArray, EmoteAnimation.Part part, float f) {
        int n = part.ordinal() * 10;
        modelPart.originX = EmotePose.mix(modelPart.originX, fArray[n], f);
        modelPart.originY = EmotePose.mix(modelPart.originY, fArray[n + 1], f);
        modelPart.originZ = EmotePose.mix(modelPart.originZ, fArray[n + 2], f);
        modelPart.pitch = EmotePose.mix(modelPart.pitch, fArray[n + 3], f);
        modelPart.yaw = EmotePose.mix(modelPart.yaw, fArray[n + 4], f);
        modelPart.roll = EmotePose.mix(modelPart.roll, fArray[n + 5], f);
    }

    static float mix(float f, float f2, float f3) {
        return Float.isNaN(f2) ? f : f + (f2 - f) * f3;
    }

    private static float n(float f, float f2) {
        return Float.isNaN(f) ? 0.0f : f * f2;
    }
}


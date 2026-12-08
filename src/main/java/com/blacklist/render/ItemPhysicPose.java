/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.ItemEntityRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.util.math.RotationAxis
 *  org.joml.Quaternionfc
 */
package com.blacklist.render;

import com.blacklist.loader.ItemPoseModel;
import com.blacklist.module.modules.render.ItemPhysic;
import com.blacklist.render.ItemGroundState;
import com.blacklist.render.Poses;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class ItemPhysicPose {
    private ItemPhysicPose() {
    }

    public static void apply(ItemEntityRenderState itemEntityRenderState, MatrixStack matrixStack, CameraRenderState cameraRenderState) {
        ItemPhysic itemPhysic = ItemPhysic.getInstance();
        if (itemPhysic == null || !itemPhysic.appliesPose()) {
            return;
        }
        ItemPoseModel itemPoseModel = ItemPhysic.poseModel();
        if (itemPoseModel == null) {
            return;
        }
        Box box = itemEntityRenderState.itemRenderState.getModelBoundingBox();
        float f = (float)Math.sin(itemEntityRenderState.age / 10.0f + itemEntityRenderState.uniqueOffset) * 0.1f + 0.1f;
        float f2 = -((float)box.minY) + 0.0625f;
        float f3 = ItemEntity.getRotation((float)itemEntityRenderState.age, (float)itemEntityRenderState.uniqueOffset);
        ItemGroundState itemGroundState = (ItemGroundState)itemEntityRenderState;
        ItemPoseModel.Pose pose = itemPoseModel.sample(itemGroundState.blacklist$isGrounded(), itemGroundState.blacklist$isFloating(), itemPhysic.faceCamera(), itemEntityRenderState.age, itemEntityRenderState.uniqueOffset, box.minY, box.minZ, box.maxZ);
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotation(-f3));
        matrixStack.translate(0.0f, -f - f2, 0.0f);
        matrixStack.translate(0.0, pose.height(), 0.0);
        if (pose.billboard()) {
            Poses.rotate(matrixStack, (Quaternionfc)cameraRenderState.orientation);
            matrixStack.scale(1.1f, 1.1f, 1.0f);
        } else {
            Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotation((float)pose.yaw()));
            Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotation((float)pose.pitch()));
            Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotation((float)pose.roll()));
        }
    }
}


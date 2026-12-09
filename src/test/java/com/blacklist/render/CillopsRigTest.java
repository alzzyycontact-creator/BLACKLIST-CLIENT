package com.blacklist.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CillopsRigTest {
    @Test void recognisesRealRigNamesWithoutAnimatingHelpers() {
        assertEquals(CillopsRig.Role.HEAD, CillopsRig.role("head"));
        assertEquals(CillopsRig.Role.HEAD, CillopsRig.role("bip_head_011_21"));
        assertEquals(CillopsRig.Role.HEAD, CillopsRig.role("ValveBiped.Bip01_Head1_113"));
        assertEquals(CillopsRig.Role.OTHER, CillopsRig.role("headTop"));
        assertEquals(CillopsRig.Role.LEFT_ARM, CillopsRig.role("armL"));
        assertEquals(CillopsRig.Role.RIGHT_ARM, CillopsRig.role("ValveBiped.Bip01_R_UpperArm_140"));
        assertEquals(CillopsRig.Role.OTHER, CillopsRig.role("upperarm_twist_01_l_036"));
        assertEquals(CillopsRig.Role.OTHER, CillopsRig.role("Arm_target.L"));
        assertEquals(CillopsRig.Role.LEFT_LEG, CillopsRig.role("thigh_l_074"));
        assertEquals(CillopsRig.Role.RIGHT_LEG, CillopsRig.role("RightUpLeg_05"));
    }

    @Test void headTracksYawWhileRetainingItsPivot() {
        CillopsMesh.Bone head = new CillopsMesh.Bone("head", 0, 1, 3, 2);
        Matrix4f pose = new Matrix4f();
        CillopsRig.apply(pose, new Matrix4f(), head, CillopsRig.Role.HEAD, 0, 45, 0);
        Vector3f pivot = pose.transformPosition(new Vector3f(1, 3, 2));
        assertEquals(1, pivot.x, 0.0001f);
        assertEquals(3, pivot.y, 0.0001f);
        assertEquals(2, pivot.z, 0.0001f);
        Vector3f point = pose.transformPosition(new Vector3f(1, 3, 3));
        assertNotEquals(1f, point.x, 0.01f);
    }

    @Test void zeroPoseKeepsParentTransform() {
        Matrix4f parent = new Matrix4f().translate(3, 4, 5);
        Matrix4f pose = new Matrix4f();
        CillopsRig.apply(pose, parent, new CillopsMesh.Bone("armL", 0, 2, 3, 4), CillopsRig.Role.LEFT_ARM, 0, 0, 0);
        assertEquals(parent, pose);
    }

    @Test void poseEasesTowardTargetWithoutJumping() {
        CillopsRig.Pose pose = new CillopsRig.Pose(4);
        pose.target(1, 0.6f, 0f);
        pose.approach(0.25f);
        assertEquals(0.15f, pose.x(1), 0.0001f);
        assertEquals(0f, pose.y(1), 0.0001f);
        pose.approach(1f);
        assertEquals(0.6f, pose.x(1), 0.0001f);
        pose.target(1, -0.6f, 0.3f);
        pose.approach(0.5f);
        assertEquals(0f, pose.x(1), 0.0001f);
        assertEquals(0.15f, pose.y(1), 0.0001f);
    }

    @Test void poseIgnoresOutOfRangeJointIndexes() {
        CillopsRig.Pose pose = new CillopsRig.Pose(2);
        assertDoesNotThrow(() -> pose.target(-1, 1f, 1f));
        assertDoesNotThrow(() -> pose.target(9, 1f, 1f));
        assertEquals(0f, pose.x(0), 0.0001f);
    }

    @Test void headAnglesAreClampedToSixtyAndFortyDegrees() {
        assertEquals(-Math.toRadians(60.0), CillopsRig.headYawTarget(400f), 0.0001f);
        assertEquals(-Math.toRadians(-60.0), CillopsRig.headYawTarget(-400f), 0.0001f);
        assertEquals(Math.toRadians(40.0), CillopsRig.headTiltTarget(90f), 0.0001f);
        assertEquals(Math.toRadians(-40.0), CillopsRig.headTiltTarget(-90f), 0.0001f);
    }

    @Test void airborneFootingKeepsLegsStill() {
        // Zero swing multiplies to -0.0f; JUnit compares raw float bits without a delta.
        assertEquals(0f, CillopsRig.limbTarget(CillopsRig.Role.LEFT_LEG, 0f), 0.0001f);
        assertEquals(0.8f, CillopsRig.limbTarget(CillopsRig.Role.RIGHT_LEG, 1f), 0.0001f);
        assertEquals(-0.8f, CillopsRig.limbTarget(CillopsRig.Role.LEFT_LEG, 1f), 0.0001f);
        assertEquals(0.6f, CillopsRig.limbTarget(CillopsRig.Role.LEFT_ARM, 1f), 0.0001f);
    }
}

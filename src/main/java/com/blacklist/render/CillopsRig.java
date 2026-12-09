package com.blacklist.render;

import java.util.Locale;
import java.util.regex.Pattern;
import org.joml.Matrix4f;

/** The imported rigs use several naming conventions. This is a procedural
 * fallback, not the animations shipped by Cillops. Poses ease toward their
 * target each frame so sudden limb-swing changes do not pop. */
final class CillopsRig {
    enum Role { OTHER, HEAD, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG }
    private static final Pattern HEAD = Pattern.compile("(?:^|[._])(?:bip_)?head\\d*(?:_|$)");
    private static final Pattern LEFT = Pattern.compile("(?:^|[._])l(?:[._]|$)");
    private static final Pattern RIGHT = Pattern.compile("(?:^|[._])r(?:[._]|$)");
    private static final float MAX_HEAD_TILT = (float)Math.toRadians(40.0);
    private static final float MAX_HEAD_YAW = (float)Math.toRadians(60.0);

    private CillopsRig() {}

    static Role role(String raw) {
        String name = raw.toLowerCase(Locale.ROOT);
        if (HEAD.matcher(name).find()) return Role.HEAD;
        boolean left = name.contains("left") || name.endsWith("l") || LEFT.matcher(name).find();
        boolean right = name.contains("right") || name.endsWith("r") || RIGHT.matcher(name).find();
        if (left == right) return Role.OTHER;
        boolean arm = (name.startsWith("arm") || name.contains("upperarm") || name.startsWith("leftarm") || name.startsWith("rightarm"))
                && !name.contains("fore") && !name.contains("lower") && !name.contains("twist") && !name.contains("end") && !name.contains("target");
        boolean leg = (name.startsWith("thigh") || name.startsWith("leftupleg") || name.startsWith("rightupleg") || name.startsWith("bip_hip_") || name.contains("upperleg"))
                && !name.contains("twist") && !name.contains("helper") && !name.contains("end") && !name.contains("target");
        if (arm) return left ? Role.LEFT_ARM : Role.RIGHT_ARM;
        if (leg) return left ? Role.LEFT_LEG : Role.RIGHT_LEG;
        return Role.OTHER;
    }

    /**
     * Smooths every joint angle toward its target. {@code blend} is 0..1 by
     * frame time; joints holding a stored target never jump on world reload
     * because {@link #role} and the joint arrays are rebuilt together.
     */
    static final class Pose {
        private final float[] current, target;

        Pose(int joints) {
            current = new float[joints * 2];
            target = new float[joints * 2];
        }

        void target(int joint, float x, float y) {
            if (joint < 0 || joint * 2 + 1 >= target.length) return;
            target[joint * 2] = x;
            target[joint * 2 + 1] = y;
        }

        float x(int joint) {
            return current[joint * 2];
        }

        float y(int joint) {
            return current[joint * 2 + 1];
        }

        void approach(float blend) {
            float step = Math.clamp(blend, 0f, 1f);
            if (step >= 0.999f) {
                System.arraycopy(target, 0, current, 0, target.length);
                return;
            }
            for (int i = 0; i < current.length; i++) {
                current[i] += (target[i] - current[i]) * step;
            }
        }

        void reset() {
            java.util.Arrays.fill(current, 0f);
            java.util.Arrays.fill(target, 0f);
        }
    }

    /** Arm/leg swing amplitudes shared by the analytic and posed paths. */
    static float limbTarget(Role role, float walk) {
        return switch (role) {
            case LEFT_ARM -> walk * 0.6f;
            case RIGHT_ARM -> -walk * 0.6f;
            case LEFT_LEG -> -walk * 0.8f;
            case RIGHT_LEG -> walk * 0.8f;
            default -> 0f;
        };
    }

    static void apply(Matrix4f out, Matrix4f parent, CillopsMesh.Bone bone, Role role,
                      float walk, float headYaw, float pitch) {
        applyPosed(out, parent, bone, role, limbTarget(role, walk),
                role == Role.HEAD ? headYawTarget(headYaw) : 0f,
                role == Role.HEAD ? headTiltTarget(pitch) : 0f);
    }

    /** Same as {@link #apply} with pre-smoothed angles in radians. */
    static void applyPosed(Matrix4f out, Matrix4f parent, CillopsMesh.Bone bone, Role role,
                           float swing, float yaw, float tilt) {
        out.set(parent);
        if (swing != 0 || yaw != 0 || tilt != 0) {
            out.translate(bone.x(), bone.y(), bone.z()).rotateY(yaw).rotateX(swing + tilt)
                    .translate(-bone.x(), -bone.y(), -bone.z());
        }
    }

    /** Target head yaw in radians, clamped and sign-corrected for model space. */
    static float headYawTarget(float relativeHeadYaw) {
        return -Math.clamp((float)Math.toRadians(relativeHeadYaw), -MAX_HEAD_YAW, MAX_HEAD_YAW);
    }

    /** Target head pitch in radians, clamped to the visible neck range. */
    static float headTiltTarget(float pitch) {
        return Math.clamp((float)Math.toRadians(pitch), -MAX_HEAD_TILT, MAX_HEAD_TILT);
    }
}

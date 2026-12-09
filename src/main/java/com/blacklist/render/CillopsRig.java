package com.blacklist.render;

import java.util.Locale;
import java.util.regex.Pattern;
import org.joml.Matrix4f;

/** The imported rigs use several naming conventions. This is a procedural
 * fallback, not the animations shipped by Cillops. */
final class CillopsRig {
    enum Role { OTHER, HEAD, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG }
    private static final Pattern HEAD = Pattern.compile("(?:^|[._])(?:bip_)?head\\d*(?:_|$)");
    private static final Pattern LEFT = Pattern.compile("(?:^|[._])l(?:[._]|$)");
    private static final Pattern RIGHT = Pattern.compile("(?:^|[._])r(?:[._]|$)");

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

    static void apply(Matrix4f out, Matrix4f parent, CillopsMesh.Bone bone, Role role,
                      float walk, float headYaw, float pitch) {
        float x = switch (role) {
            case HEAD -> Math.clamp((float)Math.toRadians(pitch) * 0.4f, -0.4f, 0.4f);
            case LEFT_ARM -> walk * 0.6f;
            case RIGHT_ARM -> -walk * 0.6f;
            case LEFT_LEG -> -walk * 0.8f;
            case RIGHT_LEG -> walk * 0.8f;
            default -> 0f;
        };
        // Minecraft's relative head yaw uses the opposite sign from model-space rotation.
        float y = role == Role.HEAD ? -Math.clamp((float)Math.toRadians(headYaw), -1.0472f, 1.0472f) : 0f;
        out.set(parent);
        if (x != 0 || y != 0) out.translate(bone.x(), bone.y(), bone.z()).rotateY(y).rotateX(x)
                .translate(-bone.x(), -bone.y(), -bone.z());
    }
}

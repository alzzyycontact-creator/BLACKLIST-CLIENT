/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.module.modules.combat.aura.Aura;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class CameraMovement {
    private static double g;
    private static double t;
    private static Object l;
    private static int a;

    public static Vec2f transform(Vec2f vec2f, float f, float f2) {
        double d = Math.toRadians(f - f2);
        double d2 = Math.cos(d);
        double d3 = Math.sin(d);
        return new Vec2f((float)((double)vec2f.x * d2 - (double)vec2f.y * d3), (float)((double)vec2f.x * d3 + (double)vec2f.y * d2));
    }

    public static Vec2f apply(Vec2f vec2f) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || CombatServices.orbitInput() || !CameraMovement.usesView() || CameraMovement.steersKeys()) {
            return vec2f;
        }
        return CameraMovement.transform(vec2f, CameraState.movementYaw(), minecraftClient.player.getYaw());
    }

    public static boolean usesView() {
        CameraState.Owner owner = CameraState.owner();
        if (owner == CameraState.Owner.AUTOTRAP || owner == CameraState.Owner.AUTOWEB || owner == CameraState.Owner.SCAFFOLD || owner == CameraState.Owner.AUTOANCHOR || owner == CameraState.Owner.ANTITRAP || owner == CameraState.Owner.MACE || owner == CameraState.Owner.AUTOCRYSTAL || owner == CameraState.Owner.PEARLCATCH || owner == CameraState.Owner.WINDHOP || owner == CameraState.Owner.RETURN || owner == CameraState.Owner.BUILDER) {
            return true;
        }
        Aura aura = Aura.getInstance();
        return aura != null && aura.viewRelativeMovement();
    }

    public static boolean steersKeys() {
        if (!Float.isNaN(ControlServices.scaffoldHeading()) && !CombatServices.orbitInput()) {
            return true;
        }
        CameraState.Owner owner = CameraState.owner();
        return (owner == CameraState.Owner.MACE || owner == CameraState.Owner.AUTOTRAP || owner == CameraState.Owner.AUTOWEB || owner == CameraState.Owner.SCAFFOLD || owner == CameraState.Owner.AUTOANCHOR || owner == CameraState.Owner.ANTITRAP || owner == CameraState.Owner.AUTOCRYSTAL || owner == CameraState.Owner.PEARLCATCH || owner == CameraState.Owner.WINDHOP || owner == CameraState.Owner.RETURN) && !CombatServices.orbitInput();
    }

    public static PlayerInput steerKeys(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        float[] fArray;
        float f;
        float f2;
        if (clientPlayerEntity == null || !CameraMovement.steersKeys()) {
            g = 0.0;
            return playerInput;
        }
        float f3 = playerInput.comp_3159() == playerInput.comp_3160() ? 0.0f : (f2 = playerInput.comp_3159() ? 1.0f : -1.0f);
        float f4 = playerInput.comp_3161() == playerInput.comp_3162() ? 0.0f : (f = playerInput.comp_3161() ? 1.0f : -1.0f);
        if (f2 == 0.0f && f == 0.0f) {
            g = 0.0;
            return playerInput;
        }
        double d = MathHelper.wrapDegrees((double)Math.toDegrees(Aura.keyDirection(CameraMovement.E(), f2, f)));
        if (CameraMovement.f()) {
            if (clientPlayerEntity != l || clientPlayerEntity.age != a + 1 || Math.abs(MathHelper.wrapDegrees((double)(d - t))) > 30.0) {
                g = 0.0;
            }
            l = clientPlayerEntity;
            a = clientPlayerEntity.age;
            t = d;
            fArray = CameraMovement.balancedKeys(d, clientPlayerEntity.getYaw(), g);
            g = fArray[2];
        } else {
            g = 0.0;
            fArray = Aura.correctedKeys(d, clientPlayerEntity.getYaw());
        }
        clientPlayerEntity.input.movementVector = new Vec2f(fArray[1], fArray[0]).normalize();
        return new PlayerInput(fArray[0] > 0.0f, fArray[0] < 0.0f, fArray[1] > 0.0f, fArray[1] < 0.0f, playerInput.comp_3163(), playerInput.sneak(), playerInput.comp_3165());
    }

    private static boolean f() {
        return !Float.isNaN(ControlServices.scaffoldHeading()) || CameraState.owner() == CameraState.Owner.SCAFFOLD;
    }

    public static float[] balancedKeys(double d, float f, double d2) {
        double d3 = MathHelper.wrapDegrees((double)(d - (double)f));
        double d4 = Math.floor(d3 / 45.0) * 45.0;
        double d5 = d4 + 45.0;
        if (d3 - d4 < 0.001) {
            d5 = d4;
        } else if (d5 - d3 < 0.001) {
            d4 = d5;
        }
        double d6 = Math.abs(d2 + d4 - d3) <= Math.abs(d2 + d5 - d3) ? d4 : d5;
        float[] fArray = Aura.correctedKeys((double)f + d6, f);
        return new float[]{fArray[0], fArray[1], (float)Math.clamp(d2 + d6 - d3, -45.0, 45.0)};
    }

    private static float E() {
        float f = ControlServices.scaffoldHeading();
        return Float.isNaN(f) ? CameraState.movementYaw() : f;
    }

    public static float keyYaw(float f) {
        float f2 = ControlServices.scaffoldHeading();
        if (!Float.isNaN(f2)) {
            return f2;
        }
        return CameraMovement.usesView() ? CameraState.movementYaw() : f;
    }

    private CameraMovement() {
    }

    static {
        a = Integer.MIN_VALUE;
    }
}


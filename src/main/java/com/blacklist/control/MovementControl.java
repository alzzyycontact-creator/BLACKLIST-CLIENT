/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 *  net.minecraft.client.util.InputUtil$Key
 *  net.minecraft.client.util.InputUtil$Type
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.control;

import com.blacklist.control.ControlServices;
import com.blacklist.control.KeyCodes;
import com.blacklist.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MovementControl {
    public static boolean enabled(String string) {
        Module module = ControlServices.module(string);
        return module != null && module.isRuntimeActive();
    }

    public static boolean canMove() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.world != null && minecraftClient.player != null && minecraftClient.player.isAlive() && !ControlServices.cameraFree();
    }

    public static boolean canCriticalJump() {
        return MovementControl.canMove();
    }

    public static boolean physicalKeyDown(KeyBinding keyBinding) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf((KeyBinding)keyBinding);
        if (key.getCode() < 0) {
            return false;
        }
        return switch (key.getCategory()) {
            case InputUtil.Type.field_1668 -> {
                if (GLFW.glfwGetKey((long)minecraftClient.getWindow().getHandle(), (int)KeyCodes.toGlfw(key.getCode())) == 1) {
                    yield true;
                }
                yield false;
            }
            case InputUtil.Type.field_1672 -> {
                if (GLFW.glfwGetMouseButton((long)minecraftClient.getWindow().getHandle(), (int)KeyCodes.buttonToGlfw(key.getCode())) == 1) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    public static Vec3d direction() {
        GameOptions gameOptions = MinecraftClient.getInstance().options;
        return MovementControl.direction(gameOptions.forwardKey.isPressed(), gameOptions.backKey.isPressed(), gameOptions.leftKey.isPressed(), gameOptions.rightKey.isPressed());
    }

    public static Vec3d bodyDirection() {
        return ControlServices.cameraFree() ? ControlServices.detachedBodyDirection() : MovementControl.direction();
    }

    static Vec3d direction(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d = (bl ? 1 : 0) - (bl2 ? 1 : 0);
        double d2 = (bl3 ? 1 : 0) - (bl4 ? 1 : 0);
        double d3 = Math.toRadians(ControlServices.keyYaw(minecraftClient.player.getYaw()));
        return new Vec3d(-Math.sin(d3) * d + Math.cos(d3) * d2, 0.0, Math.cos(d3) * d + Math.sin(d3) * d2).normalize();
    }

    public static Vec3d approach(Vec3d vec3d, Vec3d vec3d2, double d) {
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        return vec3d.add(vec3d3.length() > d ? vec3d3.normalize().multiply(d) : vec3d3);
    }

    private MovementControl() {
    }
}


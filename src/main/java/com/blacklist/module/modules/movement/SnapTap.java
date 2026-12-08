package com.blacklist.module.modules.movement;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

/**
 * SOCD ("Last Input Priority") directional resolver for A/D and optionally W/S.
 * When opposing movement keys are held simultaneously, the most recently pressed
 * key wins immediately without neutral dead-frames, and releasing it cleanly
 * restores the still-held opposing key.
 */
public final class SnapTap extends Module {
    private static SnapTap instance;

    private final BooleanSetting strafeAxis = this.addSetting(new BooleanSetting(
            "Strafe (A / D)", "Apply last-input priority to Left and Right strafe keys", true));
    private final BooleanSetting forwardAxis = this.addSetting(new BooleanSetting(
            "Forward (W / S)", "Apply last-input priority to Forward and Back keys", false));
    private final BooleanSetting pauseInScreens = this.addSetting(new BooleanSetting(
            "Pause In Menus", "Do not alter input while a screen is open", true));

    private boolean prevLeft;
    private boolean prevRight;
    private int lastStrafe = 0; // -1 = left, +1 = right

    private boolean prevForward;
    private boolean prevBack;
    private int lastForward = 0; // -1 = back, +1 = forward

    public SnapTap() {
        super("Snap Tap", "Last-key priority for opposing movement keys (SOCD)", Category.MOVEMENT, -1);
        instance = this;
    }

    public static SnapTap getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        prevLeft = false;
        prevRight = false;
        lastStrafe = 0;
        prevForward = false;
        prevBack = false;
        lastForward = 0;
    }

    public static int nextLastDirection(boolean neg, boolean pos, boolean wasNeg, boolean wasPos, int currentLast) {
        int next = currentLast;
        if (neg && !wasNeg) {
            next = -1;
        }
        if (pos && !wasPos) {
            next = 1;
        }
        if (!neg && !pos) {
            next = 0;
        } else if (neg && !pos) {
            next = -1;
        } else if (pos && !neg) {
            next = 1;
        }
        return next;
    }

    public static PlayerInput resolveInput(
            PlayerInput input,
            boolean rawForward, boolean rawBack, boolean rawLeft, boolean rawRight,
            boolean resolveStrafe, int lastStrafeDir,
            boolean resolveForward, int lastForwardDir) {
        boolean outLeft = input.left();
        boolean outRight = input.right();
        boolean outFwd = input.forward();
        boolean outBack = input.backward();
        boolean changed = false;

        if (resolveStrafe && rawLeft && rawRight) {
            outLeft = lastStrafeDir <= 0;
            outRight = lastStrafeDir > 0;
            changed = true;
        }
        if (resolveForward && rawForward && rawBack) {
            outBack = lastForwardDir < 0;
            outFwd = lastForwardDir >= 0;
            changed = true;
        }
        if (!changed) {
            return input;
        }
        return new PlayerInput(outFwd, outBack, outLeft, outRight, input.jump(), input.sneak(), input.sprint());
    }

    public static PlayerInput assistInput(ClientPlayerEntity player, PlayerInput input) {
        SnapTap mod = instance;
        if (mod == null || !mod.isOperational() || player == null || player.input == null) {
            return input;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null) {
            return input;
        }
        if (mod.pauseInScreens.getValue() && client.currentScreen != null) {
            return input;
        }

        boolean rawLeft = client.options.leftKey.isPressed();
        boolean rawRight = client.options.rightKey.isPressed();
        boolean rawFwd = client.options.forwardKey.isPressed();
        boolean rawBack = client.options.backKey.isPressed();

        mod.lastStrafe = nextLastDirection(rawLeft, rawRight, mod.prevLeft, mod.prevRight, mod.lastStrafe);
        mod.prevLeft = rawLeft;
        mod.prevRight = rawRight;

        mod.lastForward = nextLastDirection(rawBack, rawFwd, mod.prevBack, mod.prevForward, mod.lastForward);
        mod.prevForward = rawFwd;
        mod.prevBack = rawBack;

        PlayerInput updated = resolveInput(
                input,
                rawFwd, rawBack, rawLeft, rawRight,
                mod.strafeAxis.getValue(), mod.lastStrafe,
                mod.forwardAxis.getValue(), mod.lastForward);
        if (updated != input) {
            float sx = (updated.left() ? 1.0f : 0.0f) + (updated.right() ? -1.0f : 0.0f);
            float sy = (updated.forward() ? 1.0f : 0.0f) + (updated.backward() ? -1.0f : 0.0f);
            Vec2f vec = new Vec2f(sx, sy);
            if (vec.lengthSquared() > 1.0f) {
                vec = vec.normalize();
            }
            if (updated.sneak()) {
                vec = vec.multiply(0.3f);
            }
            player.input.movementVector = vec;
        }
        return updated;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }
}

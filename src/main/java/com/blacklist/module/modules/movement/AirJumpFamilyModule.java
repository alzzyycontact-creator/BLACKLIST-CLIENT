package com.blacklist.module.modules.movement;

import com.blacklist.loader.contracts.AirJumpContract;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;

/**
 * The shared body of the reference client's air-movement modules.
 *
 * <p>That client drove Air Jump, High Jump, Long Jump, Fast Climb, Spider, Water Speed,
 * Movement Speed, Flight and Jesus from one class through a single contract, whose
 * kernel writes the new velocity into a three-element buffer. The modules differ only in
 * when the push applies and in the numbers they start with, so each concrete module below
 * supplies its trigger and its kernel, and this class supplies the arithmetic, copied
 * unchanged from the reference implementation.
 *
 * <p>Flight additionally turns on the client's own flying ability before the kernel holds
 * the player level, and withdraws it on disable, which is also how the reference behaves.
 */
public abstract class AirJumpFamilyModule
extends Module {
    /** The contract every kernel in this family implements. */
    protected final AirJumpContract kernel;

    /** Forward/back and left/right push, in blocks per tick. */
    protected final NumberSetting horizontal;

    /** Vertical push; only Long Jump and Flight expose it. */
    protected NumberSetting vertical;

    /** Scratch buffer for the new velocity, reused every tick. */
    private final double[] velocity = new double[3];

    /** The player Flight last granted flight to, so it can be taken away again. */
    private ClientPlayerEntity flightGranted;

    /** Last tick's jump key, so a held key counts as one press. */
    private boolean lastJump;

    /** Last tick's ground contact, so a press while landing still counts. */
    protected boolean wasOnGround;

    private ClientPlayerEntity tracked;

    protected AirJumpFamilyModule(String name, String description, int colour,
            AirJumpContract kernel, double horizontalDefault, double horizontalMin,
            double horizontalMax) {
        super(name, description, Category.MOVEMENT, colour);
        this.kernel = kernel;
        this.horizontal = this.addSetting(new NumberSetting("Speed",
                "How hard each tick pushes you", horizontalDefault, horizontalMin,
                horizontalMax, 0.05));
        this.vertical = this.verticalSetting();
    }

    /** Overridden by Long Jump and Flight, which let the player set their vertical speed. */
    protected NumberSetting verticalSetting() {
        return null;
    }

    /** Adds the vertical setting after the superclass constructor has run. */
    protected final NumberSetting addVertical(String label, double value, double min, double max) {
        return this.addSetting(new NumberSetting(label,
                "How hard each tick pushes you vertically", value, min, max, 0.05));
    }

    /** Whether the push should fire on this tick. */
    protected abstract boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving);

    /** Whether this module turns on the client's flying ability. Only Flight does. */
    protected boolean grantsFlight() {
        return false;
    }

    @Override
    public void onDisable() {
        if (this.flightGranted != null && this.flightGranted.getAbilities().allowFlying) {
            this.flightGranted.getAbilities().flying = false;
            this.flightGranted.sendAbilitiesUpdate();
        }
        this.flightGranted = null;
        this.lastJump = false;
        this.tracked = null;
        this.wasOnGround = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;

        // In singleplayer the ability comes from the world, so Flight only has to engage
        // it. Copied from the reference client's getServer() == null branch.
        if (client.getServer() == null && this.grantsFlight() && player != null
                && client.currentScreen == null && !player.isSpectator()
                && !player.hasVehicle() && player.getAbilities().allowFlying
                && !player.getAbilities().flying) {
            player.getAbilities().flying = true;
            player.sendAbilitiesUpdate();
            this.flightGranted = player;
        }

        if (client.currentScreen != null || player == null || player.hasVehicle()
                || player.isSpectator()) {
            this.onDisable();
            return;
        }

        if (this.tracked != player) {
            this.lastJump = false;
            this.tracked = player;
        }

        PlayerInput input = player.input.playerInput;
        boolean jumpPressed = input.jump() && !this.lastJump;
        this.lastJump = input.jump();

        int forward = Boolean.compare(input.forward(), input.backward());
        int strafe = Boolean.compare(input.left(), input.right());
        boolean moving = forward != 0 || strafe != 0;

        boolean apply = this.shouldApply(client, player, input, jumpPressed, moving);
        this.wasOnGround = player.isOnGround();
        if (!apply) {
            return;
        }

        // The pressed direction, rotated into the world by the player's yaw.
        double yaw = Math.toRadians(player.getYaw());
        double length = Math.max(1.0, Math.hypot(forward, strafe));
        double dirX = (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) / length;
        double dirZ = (Math.cos(yaw) * forward + Math.sin(yaw) * strafe) / length;

        Vec3d current = player.getVelocity();
        this.velocity[0] = current.x;
        this.velocity[1] = current.y;
        this.velocity[2] = current.z;

        // Jump beats sneak when both are held, as in the reference client.
        int lift = Boolean.compare(input.jump(), input.sneak());
        double push = this.horizontal.getValue();
        double liftSpeed = this.vertical == null ? lift : this.vertical.getValue();

        this.kernel.apply(this.velocity, dirX, dirZ, push, liftSpeed);
        player.setVelocity(this.velocity[0], this.velocity[1], this.velocity[2]);
    }
}

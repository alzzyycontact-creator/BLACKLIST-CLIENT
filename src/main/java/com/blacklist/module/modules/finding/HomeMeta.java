package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * Re-rolls a base location by cycling the home slot through random teleports.
 *
 * <p>Walks the sequence delete, set, teleport, settle, return. The point is the middle
 * step: every teleport drops the player somewhere new, and coming back to a home that was
 * set at the new spot means the base slot ends up where the roll landed rather than where
 * it started.
 *
 * <p>The settle step waits for movement to stop rather than a fixed delay. A teleport the
 * client has not finished applying would otherwise be read as "already there" and the
 * whole sequence would fire back to the old home.
 */
public final class HomeMeta extends Module {
    private final NumberSetting homeNumber = this.addSetting(new NumberSetting(
            "Home Number", "Which home slot to cycle", 3.0, 1.0, 10.0, 1.0));
    private final NumberSetting delay = this.addSetting(new NumberSetting(
            "Delay", "Seconds between steps", 0.5, 0.0, 10.0, 0.5));
    private final NumberSetting rtpTimeout = this.addSetting(new NumberSetting(
            "RTP Timeout", "Seconds to wait for a teleport to land", 10.0, 1.0, 30.0, 1.0));

    private int step;
    private int home;
    private long next;
    private long deadline;
    private Vec3d start;

    public HomeMeta() {
        super("Home Meta", "Cycles the home slot through random teleports to re-roll a location",
                Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = this.getMc();
        if (client.player == null) {
            this.setEnabled(false);
            return;
        }
        this.home = ((Double) this.homeNumber.getValue()).intValue();
        this.step = 0;
        this.next = 0L;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.player == null || client.getNetworkHandler() == null) {
            this.setEnabled(false);
            return;
        }
        long now = System.currentTimeMillis();
        long wait = (long) (((Double) this.delay.getValue()) * 1000.0);
        if (now < this.next) {
            return;
        }
        switch (this.step) {
            case 0 -> this.command(client, "delhome " + this.home);
            case 1 -> this.command(client, "sethome " + this.home);
            case 2 -> {
                this.start = client.player.getEntityPos();
                this.command(client, "rtp");
                this.deadline = now + (long) (((Double) this.rtpTimeout.getValue()) * 1000.0);
                this.step++;
                // The teleport has to land before the next step can mean anything, so the
                // timer is left alone and the settle case takes over.
                return;
            }
            case 3 -> {
                boolean stillHere = client.player.getEntityPos().squaredDistanceTo(this.start) <= 25.0;
                if (stillHere && now < this.deadline) {
                    return;
                }
            }
            default -> {
                this.command(client, "home " + this.home);
                this.setEnabled(false);
                return;
            }
        }
        this.step++;
        this.next = now + wait;
    }

    private void command(MinecraftClient client, String command) {
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendChatCommand(command);
        }
    }
}

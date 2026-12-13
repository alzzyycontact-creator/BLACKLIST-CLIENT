package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Rolls random teleports until one lands somewhere far enough out to be worth keeping.
 *
 * <p>A single teleport can put the player a few hundred blocks from spawn, which is not far
 * enough to be away from anybody. This repeats the command on a delay and keeps whichever
 * attempt went furthest, so the run ends as soon as a roll clears the distance bar instead
 * of always spending every attempt.
 *
 * <p>Smart mode also accepts an attempt that is merely the best so far once the test tries
 * run out, which matters on a server that has a distance ceiling: waiting for a roll past
 * that ceiling would never finish.
 */
public final class RtpMethod extends Module {
    private final StringSetting command = this.addSetting(new StringSetting(
            "Command", "The teleport command to repeat, without the leading slash", "rtp east"));
    private final NumberSetting delay = this.addSetting(new NumberSetting(
            "Delay (s)", "Seconds between attempts", 12.0, 3.0, 120.0, 1.0));
    private final NumberSetting timeout = this.addSetting(new NumberSetting(
            "Teleport Timeout (s)", "Seconds to wait for one attempt to land", 20.0, 5.0, 60.0, 1.0));
    private final NumberSetting maxTries = this.addSetting(new NumberSetting(
            "Max Tries", "Attempts before giving up, zero for no limit", 50.0, 0.0, 500.0, 1.0));
    private final ModeSetting mode = this.addSetting(new ModeSetting(
            "Mode", "Smart keeps the furthest roll after the test tries; Max Distance only stops past the bar",
            "Smart", "Smart", "Max Distance"));
    private final NumberSetting testTries = this.addSetting(new NumberSetting(
            "Test Tries", "Attempts before the best-so-far answer is accepted", 5.0, 1.0, 30.0, 1.0));
    private final NumberSetting maxDistance = this.addSetting(new NumberSetting(
            "Max Distance", "How far from 0,0 counts as a good roll", 5000.0, 100.0, 100000.0, 100.0));
    private final BooleanSetting square = this.addSetting(new BooleanSetting(
            "Square Distance", "Measure distance as a square rather than a circle", false));
    private final BooleanSetting notifyTries = this.addSetting(new BooleanSetting(
            "Notify Tries", "Write each attempt to chat", true));

    private int tries;
    private long next;
    private long sent;
    private long deadline;
    private Vec3d start;
    private World startWorld;
    private double best;
    private boolean waiting;

    public RtpMethod() {
        super("RTP Method", "Repeats a teleport command until it lands far enough out",
                Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = this.getMc();
        String text = ((String) this.command.getValue()).trim();
        if (client.player == null || client.world == null || text.isBlank()) {
            this.setEnabled(false);
            return;
        }
        this.tries = 0;
        this.next = 0L;
        this.best = Double.POSITIVE_INFINITY;
        this.waiting = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null || client.getNetworkHandler() == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!this.waiting) {
            if (now < this.next) {
                return;
            }
            int limit = ((Double) this.maxTries.getValue()).intValue();
            if (limit > 0 && this.tries >= limit) {
                this.say(client, "maximum attempts reached");
                this.setEnabled(false);
                return;
            }
            String text = ((String) this.command.getValue()).trim();
            if (text.startsWith("/")) {
                text = text.substring(1);
            }
            // A newline here would let a saved profile smuggle a second command in, so the
            // string is rejected rather than sanitised.
            if (text.isBlank() || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
                this.setEnabled(false);
                return;
            }
            this.start = client.player.getEntityPos();
            this.startWorld = client.world;
            this.sent = now;
            this.deadline = now + (long) (((Double) this.timeout.getValue()) * 1000.0);
            this.tries++;
            this.waiting = true;
            client.getNetworkHandler().sendChatCommand(text);
            return;
        }
        boolean moved = client.world != this.startWorld
                || client.player.getEntityPos().squaredDistanceTo(this.start) > 4096.0;
        if (!moved) {
            if (now >= this.deadline) {
                this.waiting = false;
                this.next = Math.max(now + 500L, this.sent + (long) (((Double) this.delay.getValue()) * 1000.0));
            }
            return;
        }
        Vec3d pos = client.player.getEntityPos();
        boolean squared = (Boolean) this.square.getValue();
        double distance = squared
                ? Math.max(Math.abs(pos.x), Math.abs(pos.z))
                : Math.hypot(pos.x, pos.z);
        boolean smart = "Smart".equals(this.mode.getValue());
        boolean good = distance <= (Double) this.maxDistance.getValue()
                || (smart && this.tries > ((Double) this.testTries.getValue()).intValue()
                    && distance < this.best);
        this.best = Math.min(this.best, distance);
        if (good) {
            this.say(client, "found " + client.player.getBlockPos().toShortString()
                    + " (" + Math.round(distance) + " blocks from 0,0)");
            this.setEnabled(false);
            return;
        }
        if ((Boolean) this.notifyTries.getValue()) {
            this.say(client, "attempt " + this.tries + ", distance " + Math.round(distance));
        }
        this.waiting = false;
        this.next = Math.max(now + 500L, this.sent + (long) (((Double) this.delay.getValue()) * 1000.0));
    }

    private void say(MinecraftClient client, String message) {
        if (client.player != null) {
            // Local chat rather than the server: this is the module reporting on itself, and
            // sending it to the server would just be noise nobody asked for.
            client.player.sendMessage(Text.literal("[RTP Method] " + message), false);
        }
    }
}

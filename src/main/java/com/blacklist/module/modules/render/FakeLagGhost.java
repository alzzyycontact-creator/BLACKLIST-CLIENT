package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;

/**
 * Shows where you were a few ticks ago, taken from the reference client's Fake Lag.
 *
 * <p>The reference is explicit about what this is and is not: it is a drawing of your own
 * past position, and network timing stays under vanilla control. That matters, because a
 * module that really delayed packets would desynchronise you from the server and get you
 * pulled back; a drawing costs nothing and tells you the same thing while you are
 * learning a movement.
 */
public final class FakeLagGhost
extends Module {
    private final NumberSetting delay = this.addSetting(new NumberSetting(
            "Delay (ms)", "How far back the box trails", 100.0, 50.0, 1000.0, 10.0));
    private final NumberSetting trailLength = this.addSetting(new NumberSetting(
            "Trail Length", "How many past positions are kept", 20.0, 2.0, 100.0, 1.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final Deque<Box> trail = new ArrayDeque<>();
    private int ticks;

    public FakeLagGhost() {
        super("Fake Lag Ghost", "Outline your own position a few ticks ago; network timing stays under vanilla control",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    @Override
    public void onEnable() {
        this.trail.clear();
        this.ticks = 0;
    }

    @Override
    public void onDisable() {
        this.trail.clear();
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.player == null) {
            return;
        }
        this.ticks++;
        // One sample per fifty milliseconds, so the "Delay" setting means what it says
        // instead of counting ticks and hoping the server runs at twenty.
        int interval = Math.max(1, ((Double) this.delay.getValue()).intValue() / 50);
        if (this.ticks % interval != 0) {
            return;
        }
        this.trail.addLast(client.player.getBoundingBox());
        int keep = ((Double) this.trailLength.getValue()).intValue();
        while (this.trail.size() > keep) {
            this.trail.pollFirst();
        }
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame() || this.trail.isEmpty()) {
            return;
        }
        // The oldest sample is the one worth drawing: it is the furthest back in time.
        this.style.box(this.trail.peekFirst(), "Box", -4879617);
    }

    @Override
    public String getStatus() {
        return this.trail.size() + " samples";
    }
}

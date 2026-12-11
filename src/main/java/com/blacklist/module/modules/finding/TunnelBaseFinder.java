package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.LinkedHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

/**
 * The reference client's TunnelBaseFinderFeature, ported whole.
 *
 * <p>Every chunk you enter is remembered with the spot you entered it from, so a long
 * dig leaves a trail of where you broke through. It answers a different question from
 * the hive finder: not "is there a base here" but "where have I already been", which is
 * what stops a tunnel from being walked twice.
 */
public final class TunnelBaseFinder
extends Module {
    private final BooleanSetting showVisited = this.addSetting(new BooleanSetting(
            "Show Visited Chunks", "Draw a marker in every chunk you have entered", true));
    private final NumberSetting capacity = this.addSetting(new NumberSetting(
            "Remember Chunks", "How many chunks to keep before the oldest is dropped", 64.0, 1.0, 256.0, 1.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final LinkedHashMap<ChunkPos, BlockPos> visited = new LinkedHashMap<>();
    private ClientWorld world;

    public TunnelBaseFinder() {
        super("Tunnel Base Finder", "Track visited chunks as you dig. Each marker is a place you entered",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.visited.clear();
        this.world = next;
    }

    @Override
    public void onEnable() {
        this.clear(getMc().world);
    }

    @Override
    public void onDisable() {
        this.clear(null);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world != this.world) {
            this.clear(client.world);
        }
        if (client.world == null || client.player == null) {
            return;
        }
        this.visited.putIfAbsent(client.player.getChunkPos(), client.player.getBlockPos().toImmutable());
        int limit = ((Double) this.capacity.getValue()).intValue();
        while (this.visited.size() > limit) {
            java.util.Iterator<ChunkPos> it = this.visited.keySet().iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
    }

    private void draw() {
        if (!this.isRuntimeActive() || !(Boolean) this.showVisited.getValue() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.world != this.world) {
            return;
        }
        for (BlockPos pos : this.visited.values()) {
            if (!this.world.isChunkLoaded(pos)) {
                continue;
            }
            this.style.box(new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 0.1, pos.getZ() + 1.0), "Box", -1069485);
        }
    }

    @Override
    public String getStatus() {
        return this.visited.size() + " visited";
    }
}

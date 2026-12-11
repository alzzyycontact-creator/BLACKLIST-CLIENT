package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.RenderServices;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Taken from the reference client's RangeFeature.
 *
 * <p>The trick is that it never asks the world for anything. Minecraft already raycasts
 * to the crosshair every frame, so the block under it is a value that exists anyway;
 * remembering its position costs nothing and puts nothing on the wire. Wherever you
 * look, the container is marked, and the marks survive once the chunk unloads because
 * only the coordinates are kept. That is why the module is called "bypass": no block
 * query, no chunk request, nothing for a server to notice.
 */
public final class StorageEspBypass
extends Module {
    /** Hard cap on remembered points, evicted oldest first, exactly as the reference. */
    private static final int MAX_POINTS = 256;

    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "Points further than this from you are not drawn", 64.0, 4.0, 128.0, 4.0));
    private final EspStyle style = new EspStyle(this::addSetting);
    private final LinkedHashMap<BlockPos, Mark> points = new LinkedHashMap<>();
    private ClientWorld world;

    public StorageEspBypass() {
        super("Storage ESP Bypass", "Mark containers and spawners you have looked directly at. Seen by eye, never by query",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.points.clear();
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
        if (client.world == null || client.player == null || client.currentScreen != null) {
            return;
        }
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        int tint = colorOf(state);
        if (tint == 0) {
            return;
        }
        this.points.put(pos.toImmutable(), new Mark(state, tint));
        while (this.points.size() > MAX_POINTS) {
            Iterator<BlockPos> it = this.points.keySet().iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
    }

    private void draw() {
        if (!this.isRuntimeActive()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null || client.world != this.world) {
            return;
        }
        double limit = this.range.getValue();
        double limitSquared = limit * limit;
        Vec3d eye = client.player.getEntityPos();
        Iterator<Map.Entry<BlockPos, Mark>> it = this.points.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Mark> entry = it.next();
            BlockPos pos = entry.getKey();
            Mark mark = entry.getValue();
            if (!this.world.isChunkLoaded(pos)) {
                continue;
            }
            if (pos.getSquaredDistance(eye) > limitSquared) {
                it.remove();
                continue;
            }
            if (this.world.getBlockState(pos) != mark.state()) {
                it.remove();
                continue;
            }
            this.style.box(new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0), "Box", mark.tint());
        }
    }

    /**
     * The reference client's colour table, copied value for value.
     * chest/barrel -18355, ender chest -11481180, spawner -1346221, shulker -4879617.
     */
    private static int colorOf(BlockState state) {
        if (state.isOf(net.minecraft.block.Blocks.CHEST)
                || state.isOf(net.minecraft.block.Blocks.TRAPPED_CHEST)
                || state.isOf(net.minecraft.block.Blocks.BARREL)) {
            return -18355;
        }
        if (state.isOf(net.minecraft.block.Blocks.ENDER_CHEST)) {
            return -11481180;
        }
        if (state.isOf(net.minecraft.block.Blocks.SPAWNER)) {
            return -1346221;
        }
        String id = net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString();
        if (id.startsWith("minecraft:") && id.endsWith("shulker_box")) {
            return -4879617;
        }
        return 0;
    }

    @Override
    public String getStatus() {
        return this.points.size() + " observed";
    }

    private record Mark(BlockState state, int tint) {
    }
}

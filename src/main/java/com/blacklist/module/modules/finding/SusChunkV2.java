package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * The wide version of the crosshair scan, taken from the reference client's
 * SusChunkFinderV2Kernel.
 *
 * <p>It adds the plants that only grow where a player has built: cocoa, bee nests and
 * hives, kelp, bamboo and vines. Wild terrain has them too, but not in the same places
 * and not at the same density, so seen together they are a strong hint of a base. As
 * with the narrow version, everything is read from the crosshair, so nothing is
 * requested and nothing is sent.
 */
public final class SusChunkV2
extends Module {
    private static final int MAX_POINTS = 256;
    private static final int AMETHYST = -4879617;
    private static final int PLANT = -9184870;

    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "Points further than this from you are not drawn", 64.0, 4.0, 128.0, 4.0));
    private final EspStyle style = new EspStyle(this::addSetting);
    private final LinkedHashMap<BlockPos, Mark> points = new LinkedHashMap<>();
    private ClientWorld world;

    public SusChunkV2() {
        super("Sus Chunk Finder V2", "Wide crosshair scan: amethyst, cocoa, hives, kelp, bamboo and vines",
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
        double limitSquared = this.range.getValue() * this.range.getValue();
        Vec3d eye = client.player.getEntityPos();
        Iterator<Map.Entry<BlockPos, Mark>> it = this.points.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Mark> entry = it.next();
            BlockPos pos = entry.getKey();
            if (!this.world.isChunkLoaded(pos)) {
                continue;
            }
            if (pos.getSquaredDistance(eye) > limitSquared || this.world.getBlockState(pos) != entry.getValue().state()) {
                it.remove();
                continue;
            }
            this.style.box(new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0), "Box", entry.getValue().tint());
        }
    }

    /** The reference client's switch, case for case. */
    private static int colorOf(BlockState state) {
        String id = Registries.BLOCK.getId(state.getBlock()).toString();
        return switch (id) {
            case "minecraft:amethyst_cluster" -> AMETHYST;
            case "minecraft:cocoa", "minecraft:bee_nest", "minecraft:beehive", "minecraft:kelp",
                    "minecraft:bamboo", "minecraft:vine", "minecraft:cave_vines",
                    "minecraft:cave_vines_plant" -> PLANT;
            default -> 0;
        };
    }

    @Override
    public String getStatus() {
        return this.points.size() + " observed";
    }

    private record Mark(BlockState state, int tint) {
    }
}

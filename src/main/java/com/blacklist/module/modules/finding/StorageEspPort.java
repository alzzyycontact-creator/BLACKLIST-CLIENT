package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.LoadedBlockEntityIndex;
import com.blacklist.basefinding.WorldGfx;
import com.blacklist.module.Category;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Outlines storage that is loaded, whatever it holds.
 *
 * <p>The difference from a base finder is what this is for. A finder asks "is there
 * somewhere to go"; this asks "what is in front of me", and it answers from the block
 * entities the client already has rather than by scanning chunks. That makes it cheap
 * enough to leave on, and it means a double chest outlines as one box instead of two.
 *
 * <p>Double chests are the fiddly part. The two halves are separate block entities but one
 * object, so the second half is skipped and the first half's box is stretched to cover both.
 * Skipping by position, not by facing, keeps this stable when the chest is broken and
 * replaced: the surviving half is whichever has the lower position.
 */
public final class StorageEspPort extends BaseModule {
    private final BaseSetting.Num range = this.setting(
            new BaseSetting.Num("Range", 48.0, 8.0, 128.0, 4.0));
    private final BaseSetting.Num maxBoxes = this.setting(
            new BaseSetting.Num("Max boxes", 256.0, 16.0, 1024.0, 16.0));
    private final BaseSetting.Bool chests = this.setting(new BaseSetting.Bool("Chests", true));
    private final BaseSetting.Bool enderChests = this.setting(new BaseSetting.Bool("Ender chests", true));
    private final BaseSetting.Bool shulkers = this.setting(new BaseSetting.Bool("Shulker boxes", true));
    private final BaseSetting.Bool barrels = this.setting(new BaseSetting.Bool("Barrels", true));
    private final BaseSetting.Bool hoppers = this.setting(new BaseSetting.Bool("Hoppers", false));
    private final BaseSetting.Bool dispensers = this.setting(new BaseSetting.Bool("Dispensers & droppers", false));
    private final BaseSetting.Bool furnaces = this.setting(new BaseSetting.Bool("Furnaces", false));
    private final BaseSetting.Bool fill = this.setting(new BaseSetting.Bool("Fill", true));
    private final BaseSetting.Num opacity = this.setting(
            new BaseSetting.Num("Fill opacity", 12.0, 4.0, 100.0, 2.0));
    private final BaseSetting.Num style = this.setting(
            new BaseSetting.Num("Outline", 0.0, 0.0, 2.0, 1.0));
    private final BaseSetting.Num width = this.setting(
            new BaseSetting.Num("Line width", 1.0, 1.0, 3.0, 1.0));
    private final BaseSetting.Hue chestColour = this.setting(
            new BaseSetting.Hue("Chest color", 0.12f).wheel());
    private final BaseSetting.Hue shulkerColour = this.setting(
            new BaseSetting.Hue("Shulker color", 0.82f).wheel());
    private final BaseSetting.Hue machineColour = this.setting(
            new BaseSetting.Hue("Machine color", 0.52f).wheel());

    public StorageEspPort() {
        super("Storage ESP bf", "Outlines nearby chests, shulkers and machines",
                Category.RENDER);
    }

    @Override
    public void onTick() {
        LoadedBlockEntityIndex.tick();
    }

    @Override
    public void onWorld() {
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        double limit = this.range.value() * this.range.value();
        int drawn = 0;
        for (LoadedBlockEntityIndex.Entry entry : LoadedBlockEntityIndex.snapshot()) {
            if (drawn >= this.maxBoxes.intValue()) {
                break;
            }
            BlockPos pos = entry.pos();
            if (client.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > limit) {
                continue;
            }
            int rgb = this.colourFor(entry.id());
            if (rgb < 0) {
                continue;
            }
            int fillColour = this.fill.value()
                    ? (this.opacity.intValue() * 255 / 100) << 24 | rgb
                    : 0;
            double x1 = pos.getX();
            double y1 = pos.getY();
            double z1 = pos.getZ();
            double x2 = x1 + 1.0;
            double y2 = y1 + 1.0;
            double z2 = z1 + 1.0;
            BlockState state = client.world.getBlockState(pos);
            boolean isChest = state.getBlock() instanceof ChestBlock
                    || state.getBlock() instanceof EnderChestBlock;
            if (isChest) {
                // A chest does not fill its block, so shrinking the box keeps the outline on
                // the model rather than floating a block around it.
                x1 += 0.0625;
                z1 += 0.0625;
                x2 -= 0.0625;
                z2 -= 0.0625;
                y2 -= 0.125;
                if (state.getBlock() instanceof ChestBlock
                        && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
                    Direction facing = ChestBlock.getFacing(state);
                    BlockPos other = pos.offset(facing);
                    if (client.world.getBlockState(other).getBlock() == state.getBlock()) {
                        if (other.asLong() < pos.asLong()) {
                            // The lower position owns the box; the other half would draw the
                            // same outline a second time.
                            continue;
                        }
                        if (facing.getOffsetX() > 0) {
                            x2++;
                        } else if (facing.getOffsetX() < 0) {
                            x1--;
                        }
                        if (facing.getOffsetZ() > 0) {
                            z2++;
                        } else if (facing.getOffsetZ() < 0) {
                            z1--;
                        }
                    }
                }
            }
            int line = 0xFF000000 | rgb;
            switch (this.style.intValue()) {
                case 1 -> WorldGfx.cornerBox(x1, y1, z1, x2, y2, z2, line, fillColour,
                        this.width.intValue(), 0.3);
                case 2 -> WorldGfx.box(x1, y1, z1, x2, y2, z2, line, fillColour,
                        this.width.intValue(), true);
                default -> WorldGfx.box(x1, y1, z1, x2, y2, z2, line, fillColour,
                        this.width.intValue(), false);
            }
            drawn++;
        }
    }

    /**
     * The colour for one block entity, or negative when its kind is switched off.
     *
     * <p>Chests and machines get different palettes rather than different alphas: at a
     * glance the point is "storage" versus "a farm's plumbing", and a shading difference is
     * not readable in a dark room.
     */
    private int colourFor(String id) {
        if (id.contains("shulker")) {
            return this.shulkers.value() ? this.shulkerColour.rgb() : -1;
        }
        if (id.equals("ender_chest")) {
            return this.enderChests.value() ? this.chestColour.rgb() : -1;
        }
        if (id.contains("chest")) {
            return this.chests.value() ? this.chestColour.rgb() : -1;
        }
        if (id.contains("barrel")) {
            return this.barrels.value() ? this.chestColour.rgb() : -1;
        }
        if (id.contains("hopper")) {
            return this.hoppers.value() ? this.machineColour.rgb() : -1;
        }
        if (id.contains("dispenser") || id.contains("dropper")) {
            return this.dispensers.value() ? this.machineColour.rgb() : -1;
        }
        if (id.contains("furnace") || id.contains("smoker")) {
            return this.furnaces.value() ? this.machineColour.rgb() : -1;
        }
        return -1;
    }
}

package com.blacklist.module.modules.render;

import com.blacklist.bot.BotPanel;
import com.blacklist.gui.SantaBagScreen;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

/** A cosmetic bag of local bonus items. Nothing is inserted into the real inventory. */
public final class SantaBag extends Module implements BotPanel {
    private static SantaBag instance;
    private final NumberSetting stockSize = addSetting(new NumberSetting("Gifts Per Type", "Local claims available for each gift", 3.0, 1.0, 16.0, 1.0));
    private final int[] stock = new int[5];

    public SantaBag() {
        super("Santa's Bag", "Local Christmas bonus items; no server inventory or shop commands", Category.VISUALS, -1);
        instance = this;
        refill();
        stockSize.onChange(value -> refill());
    }

    public static SantaBag getInstance() { return instance; }

    public int stock(int index) { return index >= 0 && index < stock.length ? stock[index] : 0; }

    public void refill() {
        int amount = stockSize.getValue().intValue();
        for (int i = 0; i < stock.length; i++) stock[i] = amount;
    }

    public void claim(int index) {
        if (!isRuntimeActive() || !isInGame() || stock(index) <= 0) return;
        ItemStack stack = switch (index) {
            case 0 -> new ItemStack(Items.SNOWBALL);
            case 1 -> new ItemStack(Items.COOKIE);
            case 2 -> new ItemStack(Items.GOLDEN_APPLE);
            case 3 -> new ItemStack(Items.ENDER_PEARL);
            case 4 -> new ItemStack(Items.FIREWORK_ROCKET);
            default -> ItemStack.EMPTY;
        };
        if (stack.isEmpty()) return;
        Vec3d forward = getPlayer().getRotationVec(1.0f).multiply(1.5);
        ItemEntity gift = new ItemEntity(getMc().world,
                getPlayer().getX() + forward.x, getPlayer().getEyeY() - 0.4, getPlayer().getZ() + forward.z, stack);
        gift.setId(-2_000_000 - index - (int) (System.nanoTime() & 0xFFFF));
        gift.setVelocity(forward.x * 0.15, 0.12, forward.z * 0.15);
        gift.setGlowing(true);
        gift.setToDefaultPickupDelay();
        getMc().world.addEntity(gift);
        stock[index]--;
        BlacklistLog.info("Christmas", "Local gift claimed: {} ({} left)", stack.getItem(), stock[index));
    }

    @Override
    public void onEnable() {
        refill();
        BlacklistLog.info("Christmas", "Santa's Bag ready; local gifts only");
    }

    @Override
    public List<Command> commands() {
        return List.of(new Command("Gifts", "Open Bag", () -> {
            if (!isRuntimeActive()) return "Enable Santa's Bag first";
            getMc().setScreen(new SantaBagScreen(getMc().currentScreen));
            return "Local gift bag opened";
        }));
    }

    @Override
    public String summary() {
        int total = 0;
        for (int value : stock) total += value;
        return total + " local gifts";
    }

    @Override
    public List<Group> settingGroups() {
        return List.of(new Group("Santa's Bag", List.of(stockSize)));
    }
}

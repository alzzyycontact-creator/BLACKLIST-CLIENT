package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import com.blacklist.render.Theme;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Rivals-style readout for the player under the crosshair.
 *
 * <p>Whatever the pointer rests on gets the full panel: a long health bar down the right
 * of the body that drains as they lose health, the totem count over their head, their
 * armour and held items down the left leg, and the enchantments of everything they wear
 * when the pointer is held on them. Friends from Middle Click Friend are skipped, so
 * the panel never covers someone you are not fighting.
 *
 * <p>Everything is drawn through {@link EspStyle}, which already handles the depth test
 * and the label scaling, so nothing here needs its own shader.
 */
public final class RivalsHud
extends Module {
    private final ModeSetting colourMode = this.addSetting(new ModeSetting(
            "Bar Colour", "Fixed theme or a rainbow that rolls with time",
            "Theme", "Theme", "Rainbow", "Health"));

    private final BooleanSetting healthBar = this.addSetting(new BooleanSetting(
            "Health Bar", "A long bar beside the target's right arm that drains as they bleed", true));
    private final NumberSetting barLength = this.addSetting(new NumberSetting(
            "Bar Length", "How tall the bar runs beside the arm", 1.5, 0.6, 2.4, 0.1));
    private final NumberSetting barOffset = this.addSetting(new NumberSetting(
            "Bar Offset", "Sideways distance from the body", 0.42, 0.2, 0.9, 0.02));
    private final BooleanSetting barBack = this.addSetting(new BooleanSetting(
            "Bar Frame", "Draw the dark empty track behind the fill", true));

    private final BooleanSetting totems = this.addSetting(new BooleanSetting(
            "Totem Count", "How many totems of undying they are carrying, over their head", true));
    private final BooleanSetting showName = this.addSetting(new BooleanSetting(
            "Name", "Show the target's name above the totem count", true));
    private final BooleanSetting showPing = this.addSetting(new BooleanSetting(
            "Ping", "Append their connection latency to the name", false));

    private final BooleanSetting gear = this.addSetting(new BooleanSetting(
            "Gear", "Their armour and held items, listed down the left leg", true));
    private final BooleanSetting durability = this.addSetting(new BooleanSetting(
            "Gear Durability", "Show the remaining durability of each item", true));

    private final BooleanSetting enchantments = this.addSetting(new BooleanSetting(
            "Enchantments", "List the enchantments on everything they wear", true));
    private final BooleanSetting shiftOnly = this.addSetting(new BooleanSetting(
            "Enchantments On Sneak", "Only show the enchantment list while you sneak", true));

    private final BooleanSetting setBonus = this.addSetting(new BooleanSetting(
            "Set Name", "Name the matching armour set above them, such as Netherite or Diamond", true));

    private final BooleanSetting onlyFoes = this.addSetting(new BooleanSetting(
            "Skip Friends", "Never draw the panel for someone on the Middle Click Friend list", true));

    /** The reference client's pink accent, used by the Theme mode. */
    private static final int THEME = -1381654;

    private final EspStyle style = new EspStyle(this::addSetting);

    public RivalsHud() {
        super("Rivals HUD",
                "Full readout on whoever your crosshair rests on: health, totems, gear and enchantments",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void draw() {
        MinecraftClient client = getMc();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            return;
        }
        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || hit.getType() != HitResult.Type.ENTITY) {
            return;
        }
        if (!(hit.getEntity() instanceof PlayerEntity target) || target == client.player) {
            return;
        }
        if (this.onlyFoes.getValue() && this.isFriend(target)) {
            return;
        }

        Box box = target.getBoundingBox();
        double top = box.maxY;
        Vec3d centre = new Vec3d((box.minX + box.maxX) / 2.0, top, (box.minZ + box.maxZ) / 2.0);

        if (this.healthBar.getValue()) {
            this.drawHealthBar(box, target);
        }
        double labelY = top;
        if (this.totems.getValue()) {
            int count = countTotems(target);
            this.style.label(centre.add(0.0, labelY - top + 0.55, 0.0),
                    "\u00a7e" + count + " \u00a7fTotem" + (count == 1 ? "" : "s"), this.accent());
            labelY += 0.32;
        }
        if (this.showName.getValue()) {
            String line = target.getName().getString();
            if (this.showPing.getValue()) {
                line = line + " \u00a77" + this.ping(target) + "ms";
            }
            this.style.label(centre.add(0.0, labelY - top + 0.55, 0.0), line, -1);
            labelY += 0.32;
        }
        if (this.setBonus.getValue()) {
            String set = this.setName(target);
            if (set != null) {
                this.style.label(centre.add(0.0, labelY - top + 0.55, 0.0), "\u00a7b" + set, 0xFF55FFFF);
            }
        }
        if (this.gear.getValue()) {
            this.drawGear(box, target);
        }
        if (this.enchantments.getValue()
                && (!this.shiftOnly.getValue() || client.player.isSneaking())) {
            this.drawEnchantments(box, target);
        }
    }

    /**
     * The reference layout: a tall track beside the target's right arm, filled from the
     * bottom in proportion to the health they have left. Drawn as two lines rather than a
     * quad so it reads at any distance, and the track is optional.
     */
    private void drawHealthBar(Box box, PlayerEntity target) {
        double side = this.barOffset.getValue();
        double length = this.barLength.getValue();
        // The target's right arm is on the positive X of their facing; for a purely
        // visual readout the +X side of the bounding box is close enough and stable.
        double x = box.maxX + side;
        double z = (box.minZ + box.maxZ) / 2.0;
        double base = box.minY + 0.15;
        Vec3d bottom = new Vec3d(x, base, z);
        Vec3d top = new Vec3d(x, base + length, z);

        if (this.barBack.getValue()) {
            this.style.line(bottom, top, ColorUtil.fade(Theme.BORDER, 0.85));
        }
        double ratio = Math.clamp(this.healthRatio(target), 0.0, 1.0);
        int colour = this.healthColour(ratio);
        this.style.line(bottom, bottom.add(0.0, length * ratio, 0.0), colour);
    }

    /** Fraction of the target's maximum health they still have, absorption included. */
    private double healthRatio(PlayerEntity target) {
        float max = target.getMaxHealth();
        if (max <= 0.0f) {
            return 0.0;
        }
        return Math.max(0.0, target.getHealth() + target.getAbsorptionAmount()) / (double) max;
    }

    private int healthColour(double ratio) {
        return switch (this.colourMode.getValue()) {
            case "Rainbow" -> {
                float hue = (System.currentTimeMillis() % 6000L) / 6000.0f;
                yield java.awt.Color.HSBtoRGB(hue, 0.75f, 1.0f) | 0xFF000000;
            }
            case "Health" -> ratio > 0.66 ? 0xFF5FE08A
                    : ratio > 0.33 ? 0xFFF2C94C
                    : 0xFFEB5757;
            default -> this.accent();
        };
    }

    private int accent() {
        return THEME;
    }

    /** Everything they are wearing and holding, listed down the left leg. */
    private void drawGear(Box box, PlayerEntity target) {
        double x = box.minX - 0.35;
        double z = (box.minZ + box.maxZ) / 2.0;
        double y = box.minY + 0.2;
        List<ItemStack> stacks = List.of(
                target.getEquippedStack(EquipmentSlot.HEAD),
                target.getEquippedStack(EquipmentSlot.CHEST),
                target.getEquippedStack(EquipmentSlot.LEGS),
                target.getEquippedStack(EquipmentSlot.FEET),
                target.getMainHandStack(),
                target.getOffHandStack());
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            String text = stack.getName().getString();
            if (this.durability.getValue() && stack.isDamageable()
                    && stack.getMaxDamage() > 0) {
                int left = stack.getMaxDamage() - stack.getDamage();
                int percent = (int) Math.round(100.0 * left / stack.getMaxDamage());
                text = text + " \u00a77" + percent + "%";
            }
            this.style.label(new Vec3d(x, y, z), text, 0xFFB0B7C3);
            y += 0.28;
        }
    }

    /** The enchantment lines of their whole kit, below the gear list. */
    private void drawEnchantments(Box box, PlayerEntity target) {
        double x = box.minX - 0.35;
        double z = (box.minZ + box.maxZ) / 2.0;
        double y = box.minY + 0.2 + 6 * 0.28;
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack stack = target.getEquippedStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            String enchants = this.enchantmentLine(stack);
            if (enchants.isEmpty()) {
                continue;
            }
            this.style.label(new Vec3d(x, y, z), enchants, 0xFF9BE7FF);
            y += 0.28;
        }
    }

    private String enchantmentLine(ItemStack stack) {
        StringBuilder builder = new StringBuilder();
        var components = stack.getEnchantments();
        if (components.isEmpty()) {
            return "";
        }
        for (var entry : components.getEnchantmentEntries()) {
            if (builder.length() > 0) {
                builder.append(" \u00a77");
            }
            net.minecraft.registry.entry.RegistryEntry<net.minecraft.enchantment.Enchantment> held =
                    entry.getKey();
            builder.append(net.minecraft.text.Text.translatable(held.getKey().get().getValue()
                    .toTranslationKey()).getString());
            builder.append(' ').append(entry.getIntValue());
        }
        return builder.toString();
    }

    /** Names the armour material when the four pieces agree, which is what players call a set. */
    private String setName(PlayerEntity target) {
        ItemStack helmet = target.getEquippedStack(EquipmentSlot.HEAD);
        ItemStack chest = target.getEquippedStack(EquipmentSlot.CHEST);
        ItemStack legs = target.getEquippedStack(EquipmentSlot.LEGS);
        ItemStack feet = target.getEquippedStack(EquipmentSlot.FEET);
        if (helmet.isEmpty() || chest.isEmpty() || legs.isEmpty() || feet.isEmpty()) {
            return null;
        }
        String helmetName = helmet.getName().getString();
        String chestName = chest.getName().getString();
        if (!helmetName.equals(chestName) && !helmetName.startsWith(materialOf(chestName))) {
            return null;
        }
        String material = materialOf(helmetName);
        if (material.isEmpty()) {
            return null;
        }
        if (legs.getName().getString().contains(material)
                && feet.getName().getString().contains(material)) {
            return material + " set";
        }
        return material;
    }

    private static String materialOf(String itemName) {
        for (String material : List.of("Netherite", "Diamond", "Iron", "Golden", "Chainmail",
                "Leather", "Turtle")) {
            if (itemName.contains(material)) {
                return material;
            }
        }
        return "";
    }

    /** Totems anywhere in the hotbar or main inventory. */
    private static int countTotems(PlayerEntity target) {
        int count = 0;
        for (int slot = 0; slot < target.getInventory().size(); slot++) {
            ItemStack stack = target.getInventory().getStack(slot);
            if (stack.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        ItemStack offhand = target.getEquippedStack(EquipmentSlot.OFFHAND);
        if (offhand.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) {
            count += offhand.getCount();
        }
        return count;
    }

    private int ping(PlayerEntity target) {
        MinecraftClient client = getMc();
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (handler == null) {
            return 0;
        }
        PlayerListEntry entry = handler.getPlayerListEntry(target.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private boolean isFriend(PlayerEntity target) {
        MiddleClickFriend friends = (MiddleClickFriend) LoaderWorkspace.get()
                .getModule(MiddleClickFriend.class);
        return friends != null && friends.isFriend(target.getName().getString());
    }
}

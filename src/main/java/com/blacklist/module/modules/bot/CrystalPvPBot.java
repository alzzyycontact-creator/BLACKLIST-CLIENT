package com.blacklist.module.modules.bot;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Noble SMP combat plus Noble Crystal PvP Bot's combo, anchor, pearl and safety policy. */
public final class CrystalPvPBot extends NobleBotModule {
    private final ModeSetting playstyle = addSetting(new ModeSetting("Playstyle", "Terminator keeps pressure; Balanced picks moments; Careful retreats earlier", "Terminator", "Terminator", "Balanced", "Careful"));
    private final NumberSetting range = addSetting(new NumberSetting("Fight Range", "Maximum acquisition range", 16.0, 8.0, 32.0, 1.0));
    private final ModeSetting turnSpeed = addSetting(new ModeSetting("Turn Speed", "Noble human-aim response speed", "Normal", "Smooth", "Normal", "Fast"));
    private final BooleanSetting combos = addSetting(new BooleanSetting("Combos", "Break crystals and follow with melee hits", true));
    private final BooleanSetting aggroPearls = addSetting(new BooleanSetting("Aggro Pearls", "Follow a fleeing target while keeping one escape pearl", true));
    private final BooleanSetting anchors = addSetting(new BooleanSetting("Use Anchors", "Use charged respawn anchors in the Overworld", true));
    private final BooleanSetting buildObsidian = addSetting(new BooleanSetting("Build Obsidian", "Create a crystal base beside the target", true));
    private final BooleanSetting gapples = addSetting(new BooleanSetting("Eat Gapples", "Heal when no enemy is close", true));
    private final BooleanSetting escapePearls = addSetting(new BooleanSetting("Escape Pearls", "Pearl away at critical health", true));
    private final BooleanSetting learnOpponents = addSetting(new BooleanSetting("Learn Opponents", "Lead crystal placement using locally observed movement", true));
    private final BooleanSetting protectLoot = addSetting(new BooleanSetting("Protect Loot", "Never detonate a crystal beside valuable drops", true));
    private final Map<String, BooleanSetting> options = new LinkedHashMap<>();
    private final Map<UUID, Vec3d> movement = new LinkedHashMap<>();
    private final CombatHotbarReturn hotbarReturn = new CombatHotbarReturn(this);
    private NobleSmpBridge bridge;
    private String selection = "";
    private int cooldown;
    private String action = "Ready";

    public CrystalPvPBot() {
        super("Crystal PvP Bot", "Noble-derived crystal combat with local safety checks and client-only interactions");
        for (String name : List.of("W-Tap", "Shield", "Shield Axe", "Cobwebs", "Lava", "Water", "Pearls",
                "Chase Pearls", "Golden Apples", "Potions", "Auto Refill", "Style Spins", "No Rising Hits")) {
            options.put(name, addSetting(new BooleanSetting(name, "Noble SMP engine option", true)));
        }
    }

    private boolean option(String name) {
        BooleanSetting setting = options.get(name);
        return setting != null && setting.getValue();
    }

    private float aimSpeed() {
        return switch (turnSpeed.getValue()) {
            case "Smooth" -> 750.0f;
            case "Fast" -> 1150.0f;
            default -> 950.0f;
        };
    }

    private String selection() {
        StringBuilder value = new StringBuilder();
        value.append(playstyle.getValue()).append('\n').append(range.getValue()).append('\n').append(turnSpeed.getValue());
        for (BooleanSetting setting : new BooleanSetting[]{combos, aggroPearls, anchors, buildObsidian, gapples,
                escapePearls, learnOpponents, protectLoot}) value.append('\n').append(setting.getValue());
        for (Map.Entry<String, BooleanSetting> entry : options.entrySet()) value.append('\n').append(entry.getKey()).append('=').append(entry.getValue().getValue());
        return value.toString();
    }

    @Override
    public void onEnable() {
        if (!requirePackagedRuntime()) return;
        selection = "";
        movement.clear();
        BlacklistLog.info("NobleBots", "Crystal PvP Bot enabled");
    }

    @Override
    public void onDisable() {
        if (bridge != null) {
            bridge.close();
            bridge = null;
        }
        hotbarReturn.drop(MinecraftClient.getInstance(), false);
        NobleBotSupport.releaseInputs(MinecraftClient.getInstance());
        action = "Off";
        status("Off");
    }

    @Override
    protected void engineTick() {
        String next = selection();
        if (bridge == null || !next.equals(selection)) {
            if (bridge != null) bridge.close();
            Map<String, String> modes = new LinkedHashMap<>();
            modes.put("mode", playstyle.is("Careful") ? "PASSIVE" : playstyle.is("Balanced") ? "COMBO" : "UNBEATABLE");
            modes.put("reaction", "PRO");
            modes.put("targeting", "LOCK_FIRST");
            modes.put("hotbar", "KEEP");
            Map<String, Boolean> values = new LinkedHashMap<>();
            values.put("crits", combos.getValue());
            values.put("wtap", option("W-Tap"));
            values.put("jumpReset", true);
            values.put("shield", option("Shield"));
            values.put("axe", option("Shield Axe"));
            values.put("webs", option("Cobwebs"));
            values.put("lava", option("Lava"));
            values.put("water", option("Water"));
            values.put("pearls", option("Pearls"));
            values.put("chasePearls", aggroPearls.getValue());
            values.put("gapples", gapples.getValue());
            values.put("potions", option("Potions"));
            values.put("refill", option("Auto Refill"));
            values.put("spins", option("Style Spins"));
            values.put("noRisingHits", option("No Rising Hits"));
            try {
                bridge = new NobleSmpBridge(range.getValue(), modes, values, aimSpeed(),
                        playstyle.is("Careful") ? 3.1 : playstyle.is("Balanced") ? 2.6 : 2.2);
            } catch (ReflectiveOperationException | RuntimeException error) {
                bridge = null;
                status("Engine unavailable");
                BlacklistLog.error("NobleBots", "Cannot start Noble Crystal engine", error);
                disable();
                return;
            }
            selection = next;
        }
        bridge.tick();
        if (cooldown > 0) cooldown--;
        crystalTick();
        hotbarReturn.tick(getMc(), false);
        status(bridge.status() + " · " + action);
    }

    private void crystalTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        PlayerEntity target = bridge.target();
        if (target == null || player == null || client.interactionManager == null || client.currentScreen != null) {
            action = "Waiting for target";
            return;
        }
        Vec3d targetPos = target.getEntityPos();
        Vec3d previous = movement.put(target.getUuid(), targetPos);
        if (learnOpponents.getValue() && previous != null) {
            Vec3d velocity = targetPos.subtract(previous);
            if (velocity.lengthSquared() < 4.0) targetPos = targetPos.add(velocity.multiply(2.0));
        }
        double distance = player.squaredDistanceTo(target);
        if (protectLoot.getValue() && lootNear(targetPos, 2.5)) {
            action = "Protecting loot";
            return;
        }
        if (escapePearls.getValue() && player.getHealth() <= 6.0f && distance < 36.0 && count(Items.ENDER_PEARL) > 1) {
            if (select(player, Items.ENDER_PEARL)) {
                client.doItemUse();
                action = "Escape pearl";
                cooldown = 20;
                return;
            }
        }
        if (gapples.getValue() && player.getHealth() <= 12.0f && distance > 16.0 && count(Items.GOLDEN_APPLE) > 0) {
            if (select(player, Items.GOLDEN_APPLE)) {
                client.doItemUse();
                action = "Eating golden apple";
                cooldown = 12;
                return;
            }
        }
        if (aggroPearls.getValue() && distance > 16.0 && distance < 144.0 && count(Items.ENDER_PEARL) > 1) {
            if (select(player, Items.ENDER_PEARL)) {
                client.doItemUse();
                action = "Aggro pearl";
                cooldown = 16;
                return;
            }
        }
        if (distance > 64.0 || cooldown > 0) return;
        EndCrystalEntity crystal = nearestCrystal(targetPos, 4.0);
        if (crystal != null && player.getEyePos().squaredDistanceTo(crystal.getEntityPos()) <= 20.25) {
            client.interactionManager.attackEntity(player, crystal);
            player.swingHand(Hand.MAIN_HAND);
            action = "Crystal detonation";
            cooldown = 2;
            if (combos.getValue() && player.getAttackCooldownProgress(0.0f) >= 0.95f && distance < 12.0) {
                client.interactionManager.attackEntity(player, target);
                player.swingHand(Hand.MAIN_HAND);
            }
            return;
        }
        BlockPos base = crystalBase(targetPos);
        if (base != null && count(Items.END_CRYSTAL) > 0 && select(player, Items.END_CRYSTAL)) {
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(base).add(0.0, 0.5, 0.0), Direction.UP, base, false);
            if (client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit).isAccepted()) {
                player.swingHand(Hand.MAIN_HAND);
                action = "Crystal placement";
                cooldown = 3;
            }
            return;
        }
        if (anchors.getValue() && client.world.getRegistryKey().getValue().toString().equals("minecraft:overworld")) {
            BlockPos anchor = anchorBase(targetPos);
            if (anchor != null && count(Items.RESPAWN_ANCHOR) > 0 && select(player, Items.RESPAWN_ANCHOR)) {
                BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(anchor), Direction.UP, anchor, false);
                if (client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit).isAccepted()) {
                    player.swingHand(Hand.MAIN_HAND);
                    action = "Respawn anchor";
                    cooldown = 4;
                }
                return;
            }
        }
        if (buildObsidian.getValue()) {
            BlockPos build = obsidianBase(targetPos);
            if (build != null && count(Items.OBSIDIAN) > 0 && select(player, Items.OBSIDIAN)) {
                BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(build), Direction.UP, build, false);
                if (client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit).isAccepted()) {
                    player.swingHand(Hand.MAIN_HAND);
                    action = "Obsidian combo base";
                    cooldown = 4;
                }
            }
        }
    }

    private BlockPos crystalBase(Vec3d target) {
        BlockPos center = BlockPos.ofFloored(target);
        List<BlockPos> candidates = new ArrayList<>();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if (x == 0 && z == 0) continue;
            candidates.add(center.add(x, 0, z));
        }
        candidates.add(center.down());
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : candidates) {
            if (!air(pos) || !air(pos.up()) || !solid(pos.down())) continue;
            double self = getPlayer().getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos));
            if (self < 2.0) continue;
            double score = self + getPlayer().getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) + pos.getSquaredDistance(center) * 0.2;
            if (score < bestDistance) {
                bestDistance = score;
                best = pos;
            }
        }
        return best;
    }

    private BlockPos anchorBase(Vec3d target) {
        BlockPos pos = BlockPos.ofFloored(target);
        return getMc().world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR) ? pos : null;
    }

    private BlockPos obsidianBase(Vec3d target) {
        BlockPos center = BlockPos.ofFloored(target);
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos pos = center.offset(direction);
            if (air(pos) && air(pos.up()) && solid(pos.down())) return pos;
        }
        return null;
    }

    private EndCrystalEntity nearestCrystal(Vec3d target, double radius) {
        EndCrystalEntity best = null;
        double bestDistance = radius * radius;
        for (Entity entity : getMc().world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity crystal) || entity.isRemoved()) continue;
            double distance = crystal.getEntityPos().squaredDistanceTo(target);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = crystal;
            }
        }
        return best;
    }

    private boolean lootNear(Vec3d pos, double radius) {
        for (Entity entity : getMc().world.getEntities()) {
            if (entity instanceof ItemEntity && entity.isAlive() && entity.getEntityPos().squaredDistanceTo(pos) <= radius * radius) return true;
        }
        return false;
    }

    private boolean air(BlockPos pos) {
        return getMc().world.getBlockState(pos).isAir();
    }

    private boolean solid(BlockPos pos) {
        return getMc().world.getBlockState(pos).isSolid();
    }

    private int count(net.minecraft.item.Item item) {
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getPlayer().getInventory().getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private boolean select(ClientPlayerEntity player, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getStack(i).isOf(item)) return hotbarReturn.take(player, i);
        }
        return false;
    }

    @Override
    protected void frame() {
        if (bridge != null) bridge.frame();
    }
}

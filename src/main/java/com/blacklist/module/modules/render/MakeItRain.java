package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** Spawns cash only in the client world. No inventory, packet or economy mutation. */
public final class MakeItRain extends Module {
    private static final Random RANDOM = new Random();
    private final NumberSetting rate = addSetting(new NumberSetting("Notes Per Second", "Local banknotes spawned per second", 8.0, 1.0, 40.0, 1.0));
    private final NumberSetting radius = addSetting(new NumberSetting("Radius", "Horizontal spawn radius around you", 8.0, 2.0, 24.0, 1.0));
    private final NumberSetting height = addSetting(new NumberSetting("Height", "Spawn height above you", 10.0, 4.0, 24.0, 1.0));
    private final NumberSetting lifetime = addSetting(new NumberSetting("Lifetime", "Seconds before a local note disappears", 8.0, 2.0, 20.0, 0.5));
    private final NumberSetting maximum = addSetting(new NumberSetting("Maximum Notes", "Hard client-entity limit", 96.0, 8.0, 256.0, 8.0));
    private final BooleanSetting sparkles = addSetting(new BooleanSetting("Green Sparkles", "Local festive particle trail", true));
    private final List<ItemEntity> notes = new ArrayList<>();
    private double spawnBudget;
    private int nextId = -1_000_000;

    public MakeItRain() {
        super("Make It Rain", "Client-only Christmas cash particles; no server commands or economy changes", Category.VISUALS, -1);
    }

    @Override
    public void onEnable() {
        clear();
        BlacklistLog.info("Christmas", "Make It Rain enabled; client entities only");
    }

    @Override
    public void onDisable() {
        clear();
    }

    @Override
    public void onTick() {
        if (!isRuntimeActive() || !isInGame() || getMc().isPaused()) return;
        notes.removeIf(note -> note == null || note.isRemoved() || note.age > (int) (lifetime.getValue() * 20.0));
        for (ItemEntity note : notes) {
            if (note.isRemoved()) continue;
            if (sparkles.getValue() && note.age % 4 == 0) {
                getMc().particleManager.addParticle(ParticleTypes.HAPPY_VILLAGER,
                        note.getX(), note.getY() + 0.25, note.getZ(), 0.0, 0.02, 0.0);
            }
        }
        spawnBudget += rate.getValue() / 20.0;
        int count = (int) Math.floor(spawnBudget);
        spawnBudget -= count;
        count = Math.min(count, Math.max(0, maximum.getValue().intValue() - notes.size()));
        Vec3d origin = getPlayer().getEntityPos();
        for (int i = 0; i < count; i++) {
            double angle = RANDOM.nextDouble() * Math.PI * 2.0;
            double distance = Math.sqrt(RANDOM.nextDouble()) * radius.getValue();
            double x = origin.x + Math.cos(angle) * distance;
            double z = origin.z + Math.sin(angle) * distance;
            double y = origin.y + height.getValue() + RANDOM.nextDouble() * 2.0;
            ItemStack stack = new ItemStack(RANDOM.nextBoolean() ? Items.GOLD_NUGGET : Items.EMERALD);
            ItemEntity note = new ItemEntity(getMc().world, x, y, z, stack);
            note.setId(nextId--);
            note.setVelocity((RANDOM.nextDouble() - 0.5) * 0.04, -0.12 - RANDOM.nextDouble() * 0.08,
                    (RANDOM.nextDouble() - 0.5) * 0.04);
            note.setGlowing(true);
            note.setCustomName(Text.literal("$" + (100 + RANDOM.nextInt(8900))));
            note.setCustomNameVisible(true);
            note.setToDefaultPickupDelay();
            getMc().world.addEntity(note);
            notes.add(note);
        }
    }

    private void clear() {
        for (ItemEntity note : notes) {
            if (note != null && !note.isRemoved()) {
                getMc().world.removeEntity(note.getId(), Entity.RemovalReason.DISCARDED);
            }
        }
        notes.clear();
        spawnBudget = 0.0;
    }
}

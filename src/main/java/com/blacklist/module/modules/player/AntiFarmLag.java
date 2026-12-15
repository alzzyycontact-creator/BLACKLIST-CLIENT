package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.performance.FarmRenderPolicy;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;

/** Conservative Velo-inspired client render optimizations; disabled by default. */
public final class AntiFarmLag extends Module {
    private static AntiFarmLag instance;
    public final ModeSetting mode = addSetting(new ModeSetting("Mode",
            "Auto reacts to nearby item/XP crowds or repeated machine sounds; Always applies immediately",
            "Auto", "Auto", "Always"));
    public final BooleanSetting items = addSetting(new BooleanSetting("Simple Item Stacks",
            "Render one dropped-item model instead of repeated copies; never changes item counts or pickup", true));
    public final NumberSetting detailDistance = addSetting(new NumberSetting("Item Detail Distance",
            "Keep full dropped-stack detail within this many blocks of the camera", 8, 0, 32, 1));
    public final BooleanSetting particles = addSetting(new BooleanSetting("Budget Cosmetic Particles",
            "Cap smoke, flame, splash and similar ambience; retain combat, potion and totem cues", true));
    public final NumberSetting particleBudget = addSetting(new NumberSetting("Cosmetic Particles Per Tick",
            "Maximum admitted cosmetic particle requests per client tick in farm mode", 200, 20, 1000, 20));
    public final BooleanSetting sounds = addSetting(new BooleanSetting("Reduce Machine Sound Repeats",
            "Limit repeated piston/dispenser/crafter sounds; nearby, looping and non-machine sounds stay untouched", true));
    public final NumberSetting soundRepeats = addSetting(new NumberSetting("Machine Repeats Per Tick",
            "Keep this many sounds of each machine sound type per client tick beyond eight blocks", 3, 1, 16, 1));
    public final NumberSetting itemThreshold = addSetting(new NumberSetting("Auto Item Threshold",
            "Nearby item/XP entities (not stack size) within 48 blocks; two consecutive samples activate Auto", 96, 16, 512, 16));
    public final NumberSetting soundThreshold = addSetting(new NumberSetting("Auto Machine Threshold",
            "Machine sounds observed within 48 blocks per 20 client ticks; two consecutive samples activate Auto", 48, 8, 256, 8));

    private final FarmRenderPolicy policy = new FarmRenderPolicy();
    private Object world;
    private int sampleTicks;

    public AntiFarmLag() {
        super("Anti Farm Lag", "Client-only farm render budgets. Does not change farm simulation, server TPS, block updates or lighting", Category.PLAYER, -1);
        instance = this;
        detailDistance.visibleWhen(items::getValue);
        particleBudget.visibleWhen(particles::getValue);
        soundRepeats.visibleWhen(sounds::getValue);
        itemThreshold.visibleWhen(() -> mode.is("Auto"));
        soundThreshold.visibleWhen(() -> mode.is("Auto"));
        mode.onChange(ignored -> reset());
    }

    private void reset() {
        world = null;
        sampleTicks = 0;
        policy.reset();
    }

    @Override public void onEnable() { reset(); }
    @Override public void onDisable() { reset(); }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
    @Override public String getStatus() { return isRuntimeActive() && policy.active(mode.is("Always")) ? "Active" : "Idle"; }

    @Override public void onTick() {
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) { reset(); return; }
        if (world != client.world) {
            reset();
            world = client.world;
        }
        policy.beginTick();
        if (++sampleTicks < 20) return;
        sampleTicks = 0;
        int count = 0;
        int threshold = itemThreshold.getValue().intValue();
        // No entity list allocation/sort, one scan per second, stop at the threshold.
        if (mode.is("Auto")) {
            for (Entity entity : client.world.getEntities()) {
                if (entity.isRemoved() || !(entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity)) continue;
                if (entity.squaredDistanceTo(client.player) <= 48 * 48 && ++count >= threshold) break;
            }
        }
        policy.sample(count, threshold, soundThreshold.getValue().intValue());
    }

    /** All hooks fail open during disconnect, world changes, or off-thread calls. */
    private static AntiFarmLag current() {
        AntiFarmLag module = instance;
        if (module == null || !module.isRuntimeActive()) return null;
        MinecraftClient client = getMc();
        return client != null && client.isOnThread() && client.world != null
                && client.player != null && module.world == client.world ? module : null;
    }

    public static int itemCopies(int vanillaAmount, double x, double y, double z) {
        AntiFarmLag module = current();
        if (module == null || !module.items.getValue() || !module.policy.active(module.mode.is("Always"))) return vanillaAmount;
        var camera = getMc().gameRenderer.getCamera().getCameraPos();
        double dx = camera.x - x, dy = camera.y - y, dz = camera.z - z;
        double distance = module.detailDistance.getValue();
        return FarmRenderPolicy.renderedItemCopies(vanillaAmount, dx * dx + dy * dy + dz * dz > distance * distance);
    }

    public static boolean dropCosmeticParticle(ParticleEffect effect) {
        AntiFarmLag module = current();
        if (module == null || !module.particles.getValue() || !module.policy.active(module.mode.is("Always"))) return false;
        ParticleType<?> type = effect.getType();
        // Deliberate allowlist: no portal, redstone dust, block-break, crit,
        // potion, totem, damage, explosion or other gameplay-relevant particles.
        boolean cosmetic = type == ParticleTypes.SMOKE || type == ParticleTypes.LARGE_SMOKE
                || type == ParticleTypes.WHITE_SMOKE || type == ParticleTypes.CAMPFIRE_COSY_SMOKE
                || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE || type == ParticleTypes.FLAME
                || type == ParticleTypes.SMALL_FLAME || type == ParticleTypes.LAVA
                || type == ParticleTypes.SPLASH || type == ParticleTypes.COMPOSTER
                || type == ParticleTypes.POOF || type == ParticleTypes.RAIN || type == ParticleTypes.SNOWFLAKE;
        return cosmetic && module.policy.dropParticle(true, module.particleBudget.getValue().intValue());
    }

    public static boolean dropMachineSound(SoundInstance sound) {
        AntiFarmLag module = current();
        if (module == null || sound.getCategory() != SoundCategory.BLOCKS
                || !sound.getId().getNamespace().equals("minecraft") || sound.isRepeatable() || sound.isRelative()) return false;
        int index = FarmRenderPolicy.machineSoundIndex(sound.getId().getPath());
        if (index < 0) return false;
        double distance = getMc().player.squaredDistanceTo(sound.getX(), sound.getY(), sound.getZ());
        if (distance > 48 * 48) return false;
        return module.policy.dropSound(index, module.policy.active(module.mode.is("Always")),
                module.sounds.getValue(), distance <= 8 * 8, module.soundRepeats.getValue().intValue());
    }
}

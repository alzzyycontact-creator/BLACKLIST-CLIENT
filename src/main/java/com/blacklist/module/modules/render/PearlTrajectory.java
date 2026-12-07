package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.item.WindChargeItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Predicts and renders the flight arc and landing point of pearls, bows, tridents, potions, and wind charges. */
public final class PearlTrajectory extends Module {
    private final BooleanSetting pearlsOnly = addSetting(new BooleanSetting(
            "Pearls Only", "Only draw trajectories when holding an Ender Pearl", false));
    private final BooleanSetting landingBox = addSetting(new BooleanSetting(
            "Landing Marker", "Highlight the predicted impact position", true));
    private final NumberSetting maxSteps = addSetting(new NumberSetting(
            "Max Steps", "Simulation ticks ahead", 120.0, 30.0, 200.0, 10.0));
    private final EspStyle style;

    public PearlTrajectory() {
        super("Pearl Trajectory", "Draws predicted projectile flight arcs and landing markers", Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting, true);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(ctx -> renderTrajectory());
    }

    record Ballistics(double speed, double gravity, double drag, float pitchOffset) {}

    static Ballistics classify(ItemStack stack, ClientPlayerEntity player) {
        if (stack == null || stack.isEmpty()) return null;
        Item item = stack.getItem();
        if (item instanceof EnderPearlItem || item instanceof SnowballItem || item instanceof EggItem) {
            return new Ballistics(1.5, 0.03, 0.99, 0.0f);
        }
        if (item instanceof WindChargeItem) {
            return new Ballistics(1.5, 0.0, 1.0, 0.0f);
        }
        if (item instanceof ThrowablePotionItem) {
            return new Ballistics(0.5, 0.05, 0.99, -20.0f);
        }
        if (item instanceof ExperienceBottleItem) {
            return new Ballistics(0.7, 0.07, 0.99, -20.0f);
        }
        if (item instanceof TridentItem) {
            return new Ballistics(2.5, 0.05, 0.99, 0.0f);
        }
        if (item instanceof CrossbowItem) {
            return CrossbowItem.isCharged(stack) ? new Ballistics(3.15, 0.05, 0.99, 0.0f) : null;
        }
        if (item instanceof BowItem) {
            float pull = player.isUsingItem() && player.getActiveItem() == stack
                    ? BowItem.getPullProgress(player.getItemUseTime())
                    : 1.0f;
            if (pull < 0.1f) return null;
            return new Ballistics(pull * 3.0, 0.05, 0.99, 0.0f);
        }
        return null;
    }

    private void renderTrajectory() {
        if (!isOperational() || !isInGame()) return;
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) return;

        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        Ballistics b = classify(main, player);
        ItemStack chosen = main;
        if (b == null) {
            b = classify(off, player);
            chosen = off;
        }
        if (b == null) return;
        if (pearlsOnly.getValue() && !(chosen.getItem() instanceof EnderPearlItem)) return;

        float tickDelta = client.getRenderTickCounter().getTickProgress(false);
        Vec3d eye = player.getCameraPosVec(tickDelta).subtract(0.0, 0.1, 0.0);
        float yaw = player.getYaw(tickDelta);
        float pitch = player.getPitch(tickDelta) + b.pitchOffset();

        float yawRad = yaw * ((float) Math.PI / 180.0f);
        float pitchRad = pitch * ((float) Math.PI / 180.0f);
        double vx = -MathHelper.sin(yawRad) * MathHelper.cos(pitchRad) * b.speed();
        double vy = -MathHelper.sin(pitchRad) * b.speed();
        double vz = MathHelper.cos(yawRad) * MathHelper.cos(pitchRad) * b.speed();

        Vec3d pos = eye;
        Vec3d vel = new Vec3d(vx, vy, vz);
        int color = style.color(-6723841, 0.0, 128.0, 1.0, 0);
        int steps = maxSteps.getValue().intValue();
        Vec3d impact = null;

        for (int i = 0; i < steps; i++) {
            Vec3d next = pos.add(vel);
            BlockHitResult hit = client.world.raycast(new RaycastContext(
                    pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity) player));
            if (hit.getType() != HitResult.Type.MISS) {
                impact = hit.getPos();
                style.line(pos, impact, color);
                break;
            }
            if (i > 0) {
                style.line(pos, next, color);
            }
            pos = next;
            vel = vel.multiply(b.drag()).subtract(0.0, b.gravity(), 0.0);
            if (pos.y < client.world.getBottomY() - 32) break;
        }

        if (impact != null && landingBox.getValue()) {
            Box marker = new Box(
                    impact.x - 0.28, impact.y - 0.06, impact.z - 0.28,
                    impact.x + 0.28, impact.y + 0.06, impact.z + 0.28);
            style.box(marker, "Filled", ColorUtil.alpha(color, 0.9));
        }
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}

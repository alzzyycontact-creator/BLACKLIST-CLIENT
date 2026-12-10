/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.HitBoxFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.PickMargin;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HitBoxes
extends Module {
    private static HitBoxes b;
    private static final boolean d;
    private static Supplier<PickMargin> C;
    private final NumberSetting u = this.addSetting(new NumberSetting("Expand", "Extra blocks added on every side of a hitbox", 0.3, 0.05, 1.0, 0.05));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Players", "Expand other players", true));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Mobs", "Expand mobs, animals and other living entities", true));

    public HitBoxes() {
        super("HitBoxes", "Makes other entities' hitboxes bigger for your crosshair. Your reach stays the same", Category.COMBAT, -1);
        b = this;
    }

    public static HitBoxes getInstance() {
        return b;
    }

    @Override
    public String getDisplayName() {
        return "Hitbox Expander";
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("HitBoxes", "Hitbox");
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("HitBoxes", "Enabled: expand={} players={} mobs={}; pick radius only, range unchanged", this.u.getValue(), this.B.getValue(), this.F.getValue());
    }

    @Override
    public void onDisable() {
        BlacklistLog.debug("HitBoxes", "Disabled; native pick radius restored", new Object[0]);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        if (!((Boolean)this.B.getValue()).booleanValue() && !((Boolean)this.F.getValue()).booleanValue()) {
            return "No target types selected";
        }
        return String.format(Locale.ROOT, "Expanding by %.2f blocks", this.u.getValue());
    }

    public static float pickExpansion(Entity entity) {
        HitBoxes hitBoxes = b;
        if (hitBoxes == null || !hitBoxes.isEnabled() || !(entity instanceof LivingEntity)) {
            return 0.0f;
        }
        MinecraftClient minecraftClient = HitBoxes.getMc();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || entity == clientPlayerEntity) {
            return 0.0f;
        }
        PickMargin pickMargin = HitBoxes.C();
        if (pickMargin == null) {
            return 0.0f;
        }
        float f = pickMargin.margin(entity, clientPlayerEntity, minecraftClient.world, (Boolean)hitBoxes.B.getValue(), (Boolean)hitBoxes.F.getValue(), ((Double)hitBoxes.u.getValue()).floatValue());
        return f != 0.0f && hitBoxes.isRuntimeActive() ? f : 0.0f;
    }

    private static PickMargin C() {
        return d ? (C == null ? null : C.get()) : com.blacklist.loader.features.combat.sc.d;
    }

    public static void useStreamedMargin(Supplier<PickMargin> supplier) {
        if (!d) {
            throw new IllegalStateException("The streamed HitBoxes host requires its bootstrap marker");
        }
        C = Objects.requireNonNull(supplier);
    }

    static {
        d = HitBoxes.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


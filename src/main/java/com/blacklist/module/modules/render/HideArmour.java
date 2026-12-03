/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.ArmourFactory
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.ArmourVisibility;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HideArmour
extends Module {
    private static volatile HideArmour x;
    private static final boolean J;
    private static Supplier<ArmourVisibility> U;
    public final BooleanSetting selfOnly = this.addSetting(new BooleanSetting("Self Only", "Hide only your own armour and keep it on other players", false));

    public HideArmour() {
        super("Hide Armour", "Hides the armour players are wearing", Category.RENDER, -1);
        x = this;
        this.selfOnly.onChange(bl -> BlacklistLog.info("HideArmour", "Hiding armour on {}", HideArmour.b(bl)));
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("Hide Armor", "No Armor", "No Armour");
    }

    public static boolean hides(PlayerEntityRenderState playerEntityRenderState) {
        ArmourVisibility armourVisibility;
        HideArmour hideArmour = x;
        if (hideArmour == null || !hideArmour.isOperational()) {
            return false;
        }
        Object object = J ? (U == null ? null : U.get()) : (armourVisibility = com.blacklist.loader.features.visuals.e.r);
        if (armourVisibility == null) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = hideArmour.getPlayer();
        return armourVisibility.hides((Boolean)hideArmour.selfOnly.getValue(), clientPlayerEntity != null && playerEntityRenderState.id == clientPlayerEntity.getId());
    }

    public static void useStreamedVisibility(Supplier<ArmourVisibility> supplier) {
        if (!J) {
            throw new IllegalStateException("The streamed Hide Armour host requires its bootstrap marker");
        }
        U = Objects.requireNonNull(supplier);
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("HideArmour", "Hiding armour on {}", HideArmour.b((Boolean)this.selfOnly.getValue()));
    }

    private static String b(boolean bl) {
        return bl ? "your own player only" : "every player";
    }

    static {
        J = HideArmour.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


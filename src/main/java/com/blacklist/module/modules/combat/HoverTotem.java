/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.HoverTotemFactory
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.loader.TotemHover;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.AutoTotem;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public final class HoverTotem
extends Module {
    private static HoverTotem Y;
    private final BooleanSetting o = this.addSetting(new BooleanSetting("Hotbar Refill", "After filling the offhand, move hovered totems into the chosen hotbar slot", false));
    private final NumberSetting l = this.addSetting(new NumberSetting("Hotbar Slot", "Hotbar slot to refill, replacing its current item when needed", 1.0, 1.0, 9.0, 1.0));
    private static final boolean c;
    private static Supplier<TotemHover> b;

    public HoverTotem() {
        super("HoverTotem", "Moves the totem you hover over into your offhand or a hotbar slot you pick", Category.COMBAT, -1);
        this.l.visibleWhen(this.o::getValue);
        Y = this;
    }

    public static HoverTotem getInstance() {
        return Y;
    }

    @Override
    public String getDisplayName() {
        return "Hover Totem";
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("HoverTotem", "Ready for native container hover swaps; AutoTotem has priority", new Object[0]);
    }

    @Override
    public void onTick() {
        HandledScreen handledScreen;
        Object object;
        block5: {
            block4: {
                if (!this.isInGame() || HoverTotem.mc.interactionManager == null || !HoverTotem.mc.player.isAlive() || HoverTotem.mc.player.isSpectator() || HoverTotem.mc.player.isInCreativeMode() || CameraState.free() || !mc.isWindowFocused() || !((object = HoverTotem.mc.currentScreen) instanceof HandledScreen)) break block4;
                handledScreen = (HandledScreen)object;
                if (!AutoTotem.busy()) break block5;
            }
            return;
        }
        object = this.V();
        if (object != null) {
            ((TotemHover)object).swap(mc, handledScreen, (Boolean)this.o.getValue(), ((Double)this.l.getValue()).intValue());
        }
    }

    private TotemHover V() {
        if (c) {
            return b == null ? null : b.get();
        }
        return com.blacklist.loader.features.combat.su.J;
    }

    public static void useStreamedHover(Supplier<TotemHover> supplier) {
        if (!c) {
            throw new IllegalStateException("The streamed Hover Totem host requires its bootstrap marker");
        }
        b = Objects.requireNonNull(supplier);
    }

    static {
        c = HoverTotem.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


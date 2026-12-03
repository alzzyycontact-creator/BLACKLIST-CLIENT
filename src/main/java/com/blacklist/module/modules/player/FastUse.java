/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.UseFactory
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.InteractionController;
import com.blacklist.loader.UseInterval;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayerEntity;

public final class FastUse
extends Module {
    public static final int VANILLA_INTERVAL = 4;
    private static final boolean K = FastUse.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<UseInterval> w;
    private static FastUse b;
    private final NumberSetting H = this.addSetting(new NumberSetting("Use Interval", "Ticks between uses while Use is held. Vanilla is 4", 1.0, 1.0, 4.0, 1.0));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Blocks", "Place blocks faster", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Projectiles", "Throw experience bottles, pearls, snowballs, eggs, potions, wind charges and fireworks faster", true));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Other Items", "Use every other item faster", true));

    public FastUse() {
        super("Fast Use", "Gets rid of the wait between using items", Category.PLAYER, -1);
        b = this;
    }

    public static int cooldown(int n) {
        FastUse fastUse = b;
        if (fastUse == null || !fastUse.isRuntimeActive() || InteractionController.automatedInteraction()) {
            return n;
        }
        ClientPlayerEntity clientPlayerEntity = FastUse.getMc().player;
        if (clientPlayerEntity == null) {
            return n;
        }
        UseInterval useInterval = FastUse.p();
        if (useInterval == null) {
            return n;
        }
        int n2 = useInterval.interval(clientPlayerEntity.getMainHandStack(), clientPlayerEntity.getOffHandStack(), (Boolean)fastUse.x.getValue(), (Boolean)fastUse.Y.getValue(), (Boolean)fastUse.B.getValue(), (Double)fastUse.H.getValue());
        return n2 < 0 ? n : Math.min(n, n2);
    }

    private static UseInterval p() {
        return K ? (w == null ? null : w.get()) : com.blacklist.loader.features.gameplay.x.G;
    }

    public static void useStreamedInterval(Supplier<UseInterval> supplier) {
        if (!K) {
            throw new IllegalStateException("The streamed Fast Use host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("FastUse", "Enabled; use interval {} ticks (blocks {}, projectiles {}, other items {})", ((Double)this.H.getValue()).intValue(), this.x.getValue(), this.Y.getValue(), this.B.getValue());
    }

    @Override
    public String getStatus() {
        int n = ((Double)this.H.getValue()).intValue();
        return n == 1 ? "Every tick" : n + " ticks";
    }
}


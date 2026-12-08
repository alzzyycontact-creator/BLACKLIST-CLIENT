/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 */
package com.blacklist.module.modules.player;

import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.render.BlacklistLog;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerInteractionManager;

public final class NoBreakDelay
extends Module {
    public NoBreakDelay() {
        super("No Break Delay", "Gets rid of the wait between breaking blocks", Category.PLAYER, -1);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        return this.isEnabled() ? "Ready immediately" : "";
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("NoBreakDelay", "Enabled; the native post-break delay is cleared each tick", new Object[0]);
    }

    @Override
    public void onTick() {
        LungeGameModeAccessor lungeGameModeAccessor;
        ClientPlayerInteractionManager clientPlayerInteractionManager = NoBreakDelay.mc.interactionManager;
        if (clientPlayerInteractionManager instanceof LungeGameModeAccessor && (lungeGameModeAccessor = (LungeGameModeAccessor)clientPlayerInteractionManager).blacklistDestroyDelay() > 0) {
            lungeGameModeAccessor.blacklistDestroyDelay(0);
        }
    }
}


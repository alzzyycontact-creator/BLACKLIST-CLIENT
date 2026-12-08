package com.blacklist.module.modules.bot;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.render.BlacklistLog;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

/** Common lifecycle for the Noble-derived bot modules. */
public abstract class NobleBotModule extends Module {
    private String status = "";

    protected NobleBotModule(String name, String description) {
        super(name, description, Category.COMBAT, -1);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            if (isRuntimeActive()) frame();
        });
    }

    protected final boolean requirePackagedRuntime() {
        if (!NobleBotSupport.packagedRuntime()) {
            status = "Packaged runtime required";
            BlacklistLog.warn("NobleBots", "{} needs the remapped distribution runtime; named development worlds cannot load intermediary Noble classes", getName());
            disable();
            return false;
        }
        com.blacklist.loader.LoaderWorkspace workspace = com.blacklist.loader.LoaderWorkspace.get();
        if (workspace != null) {
            for (Module other : workspace.getModules()) {
                if (other != this && other instanceof NobleBotModule && other.isEnabled()) other.disable();
            }
        }
        return true;
    }

    protected abstract void engineTick();
    protected void frame() {}

    @Override
    public void onTick() {
        if (isRuntimeActive()) engineTick();
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public java.util.Set<NetworkImpact> getNetworkImpacts() {
        return java.util.Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    protected final void status(String value) {
        this.status = value;
    }
}

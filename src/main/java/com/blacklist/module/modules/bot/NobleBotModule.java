package com.blacklist.module.modules.bot;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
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

    /**
     * Item that represents this bot, drawn beside its name in the list.
     *
     * <p>Subclasses return the tool or block the bot actually works with, matching
     * the Cillops bot page. An empty stack means "no icon", so a bot keeps working
     * if the item is ever missing from the game version.
     */
    public net.minecraft.item.ItemStack botIcon() {
        return net.minecraft.item.ItemStack.EMPTY;
    }

    /** Short identifier shown next to {@link #botIcon()}, for example {@code CPX-01}. */
    public String botCode() {
        return "";
    }

    protected final boolean claimEngine() {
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

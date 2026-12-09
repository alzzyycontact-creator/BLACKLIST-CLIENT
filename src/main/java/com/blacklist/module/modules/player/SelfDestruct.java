package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.RenderServices;
import java.util.List;

/** Emergency shutdown of active modules; it never deletes files or unloads the mod. */
public final class SelfDestruct extends Module {
    private int stopped;

    public SelfDestruct() {
        super("Self Destruct", "Disable all enabled modules immediately (does not delete files or unload the client)", Category.PLAYER, -1);
    }

    @Override
    public void onEnable() {
        stopped = 0;
        // Snapshot protects the iteration from module lifecycle side effects.
        for (Module module : List.copyOf(RenderServices.modules())) {
            if (module != this && module.isEnabled()) {
                module.disable();
                stopped++;
            }
        }
        disable();
    }

    /** Number of modules that were disabled by the last run. */
    public int stoppedModules() {
        return stopped;
    }

    @Override
    public String getStatus() {
        return stopped == 0 ? "Never run" : stopped + " modules stopped";
    }
}

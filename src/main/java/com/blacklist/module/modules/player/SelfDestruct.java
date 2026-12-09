package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.RenderServices;
import java.util.List;

/** Emergency shutdown of active modules; it never deletes files or unloads the mod. */
public final class SelfDestruct extends Module {
    public SelfDestruct() {
        super("Self Destruct", "Disable all enabled modules immediately (does not delete files or unload the client)", Category.PLAYER, -1);
    }

    @Override
    public void onEnable() {
        // Snapshot protects the iteration from module lifecycle side effects.
        for (Module module : List.copyOf(RenderServices.modules())) {
            if (module != this && module.isEnabled()) {
                module.disable();
            }
        }
        disable();
    }
}

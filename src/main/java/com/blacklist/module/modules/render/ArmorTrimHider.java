package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import java.util.List;
import java.util.Set;

/** Changes only worn equipment rendering; item data is never modified. */
public final class ArmorTrimHider extends Module {
    private static ArmorTrimHider instance;
    public ArmorTrimHider() {
        super("Armor Trim Hider", "Hide worn armor trims locally without modifying items", Category.VISUALS, -1);
        instance = this;
    }
    public static boolean hides() { return instance != null && instance.isRuntimeActive(); }
    @Override public List<String> getSearchAliases() { return List.of("ArmorTrimHider", "Armour Trim Hider"); }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
}

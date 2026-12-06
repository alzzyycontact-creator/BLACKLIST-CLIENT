package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import java.util.Set;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

/** Visual-only: never changes connection state or suppresses disconnect errors. */
public final class CleanJoinScreen extends Module {
    private static CleanJoinScreen instance;
    private static final Set<String> OTHER_STATUS = Set.of("connect.connecting", "connect.authorizing", "connect.encrypting", "connect.negotiating", "connect.transferring", "connect.reconfiguring", "multiplayer.downloadingTerrain");
    private final BooleanSetting otherStatus = addSetting(new BooleanSetting("Hide Other Status Text", "Also hide other connection and terrain status labels, not errors", false));

    public CleanJoinScreen() {
        super("Clean Join Screen", "Hide selected vanilla joining status labels", Category.VISUALS, -1);
        instance = this;
    }

    public static Text display(Text text) {
        CleanJoinScreen self = instance;
        if (self == null || !self.isOperational() || text == null || !(text.getContent() instanceof TranslatableTextContent translatable)) return text;
        String key = translatable.getKey();
        if (key.equals("connect.joining") || self.otherStatus.getValue() && OTHER_STATUS.contains(key)) return Text.empty();
        return text;
    }

    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
}

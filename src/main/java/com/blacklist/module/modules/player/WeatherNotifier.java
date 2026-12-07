package com.blacklist.module.modules.player;

import com.blacklist.gui.NotificationManager;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

/** Displays a clean HUD notification whenever world weather transitions. */
public final class WeatherNotifier extends Module {
    private ClientWorld trackedWorld;
    private String lastWeather = "";

    public WeatherNotifier() {
        super("Weather Notifier", "Notifies you whenever world weather changes between clear, rain, and thunder", Category.PLAYER, -1);
    }

    static String classify(boolean raining, boolean thundering) {
        if (thundering) return "Thunderstorm";
        if (raining) return "Rain";
        return "Clear";
    }

    @Override
    public void onDisable() {
        trackedWorld = null;
        lastWeather = "";
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        if (client.world == null) {
            trackedWorld = null;
            lastWeather = "";
            return;
        }
        String current = classify(client.world.isRaining(), client.world.isThundering());
        if (trackedWorld != client.world) {
            trackedWorld = client.world;
            lastWeather = current;
            return;
        }
        if (!current.equals(lastWeather)) {
            lastWeather = current;
            NotificationManager.getInstance().push("Weather", "Weather changed to " + current, NotificationManager.NotifType.INFO);
        }
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}

package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** Plays subtle mechanical switch feedback on keyboard presses. */
public final class CreamyKeys extends Module {
    private static CreamyKeys instance;

    private final ModeSetting switchStyle = addSetting(new ModeSetting(
            "Switch", "Acoustic switch profile",
            "Creamy", "Creamy", "Thocky", "Tactile"));
    private final NumberSetting volume = addSetting(new NumberSetting(
            "Volume", "Key click loudness in percent", 35.0, 5.0, 100.0, 5.0));
    private final BooleanSetting inScreens = addSetting(new BooleanSetting(
            "In Menus", "Also play key sounds while typing in menus and chat", true));

    private long lastSoundNs;

    public CreamyKeys() {
        super("Creamy Keys", "Plays satisfying mechanical switch sounds when pressing keys", Category.VISUALS, -1);
        instance = this;
    }

    public static CreamyKeys getInstance() {
        return instance;
    }

    public static void onPhysicalKeyPress(int keyCode) {
        CreamyKeys self = instance;
        if (self == null || !self.isOperational() || keyCode < 32) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        if (!self.inScreens.getValue() && client.currentScreen != null) return;

        long now = System.nanoTime();
        if (now - self.lastSoundNs < 18_000_000L) return;
        self.lastSoundNs = now;

        SoundEvent event = switch (self.switchStyle.getValue()) {
            case "Thocky" -> SoundEvents.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON;
            case "Tactile" -> SoundEvents.UI_BUTTON_CLICK.value();
            default -> SoundEvents.BLOCK_CHERRY_WOOD_BUTTON_CLICK_ON;
        };
        float basePitch = switch (self.switchStyle.getValue()) {
            case "Thocky" -> 0.78f;
            case "Tactile" -> 1.35f;
            default -> 1.08f;
        };
        float jitter = (float) ThreadLocalRandom.current().nextDouble(-0.04, 0.04);
        float gain = (float) Math.clamp(self.volume.getValue() / 100.0 * 0.55, 0.02, 0.65);
        client.getSoundManager().play(PositionedSoundInstance.ui(event, basePitch + jitter, gain));
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.PositionedSoundInstance
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundInstance$AttenuationType
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundCategory
 */
package com.blacklist.gui;

import com.blacklist.gui.UiServices;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;

public final class GuiSounds {
    private static long V;
    private static boolean Z;

    private GuiSounds() {
    }

    public static PositionedSoundInstance instance(Cue cue) {
        return new PositionedSoundInstance(cue.id(), SoundCategory.field_15250, cue.volume, 1.0f, SoundInstance.createRandom(), false, 0, SoundInstance$AttenuationType.field_5478, 0.0, 0.0, 0.0, true);
    }

    public static void play(Cue cue) {
        block6: {
            if (cue == null) {
                return;
            }
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (!UiServices.soundsActive()) {
                return;
            }
            if (cue == Cue.SLIDER) {
                long l = System.nanoTime();
                if (l - V < 40000000L) {
                    return;
                }
                V = l;
            }
            try {
                minecraftClient.getSoundManager().play((SoundInstance)GuiSounds.instance(cue));
            }
            catch (RuntimeException runtimeException) {
                if (Z) break block6;
                Z = true;
                BlacklistLog.error("GUI", "GUI sample playback failed; controls remain available", runtimeException);
            }
        }
    }

    public static enum Cue {

        OPEN("open-gui", 0.8f),
        CLOSE("close-gui", 0.8f),
        CLICK("buttonclick", 0.8f),
        SLIDER("slider", 0.8f),
        TYPING("searchtyping", 0.7f),
        CATEGORY("switchcategory", 0.8f),
        OFF("switch-left", 0.8f),
        ON("switch-right", 0.8f),
        SETTINGS_OPEN("settings-open", 0.8f),
        SETTINGS_CLOSE("settings-close", 0.8f);
        public final String sample;
        public final float volume;

        private Cue(String string2, float f) {
            this.sample = string2;
            this.volume = f;
        }

        public Identifier id() {
            return Identifier.of((String)"blacklist-client", (String)("gui." + this.name().toLowerCase(Locale.ROOT)));
        }

    }
}


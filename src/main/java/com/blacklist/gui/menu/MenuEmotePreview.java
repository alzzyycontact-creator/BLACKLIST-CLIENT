package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.EmotePose;
import net.minecraft.client.render.entity.model.BipedEntityModel;

/** Menu-only playback: never starts a world emote or changes player state. */
public final class MenuEmotePreview {
    private static int selected = -1;
    private static long started;
    private static final float[] sample = new float[EmoteAnimation.VALUES];
    private MenuEmotePreview() {}

    public static String label() {
        return selected < 0 ? "None" : EmoteCatalog.ENTRIES.get(selected).label();
    }

    public static void next() {
        selected++;
        if (selected >= EmoteCatalog.ENTRIES.size()) selected = -1;
        started = System.nanoTime();
    }

    public static void apply(BipedEntityModel<?> model) {
        if (selected < 0) return;
        EmoteAnimation animation = EmoteCatalog.load(EmoteCatalog.ENTRIES.get(selected));
        if (animation == null) return;
        double ticks = (System.nanoTime() - started) / 50_000_000.0;
        int tick = (int)(ticks % Math.max(1, animation.endTick + 1));
        animation.sample(tick, (float)(ticks - Math.floor(ticks)), sample);
        EmotePose.apply(model, sample, 1.0f);
    }
}

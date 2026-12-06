package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.EmotePose;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** Menu-only playback: never starts a world emote or changes player state. */
public final class MenuEmotePreview {
    private static int selected = -1;
    private static long started;
    private static int smokeTick = -1;
    private static int cloudVariant = -1;
    private static final float[] sample = new float[EmoteAnimation.VALUES];
    private MenuEmotePreview() {}

    public static String label() {
        return selected < 0 ? "None" : MenuEmoteCatalog.ENTRIES.get(selected).label();
    }

    public static EmoteCatalog.Entry selected() {
        return selected < 0 ? null : MenuEmoteCatalog.ENTRIES.get(selected);
    }

    public static void select(EmoteCatalog.Entry entry) {
        selected = entry == null ? -1 : MenuEmoteCatalog.ENTRIES.indexOf(entry);
        started = System.nanoTime();
        smokeTick = -1;
    }

    /** Deterministic CI screenshots of real model, pose and prop together. */
    public static void selectForSmoke(EmoteCatalog.Entry entry, int tick) {
        if (!Boolean.getBoolean("blacklist.smoke.mainMenu")) throw new IllegalStateException("Smoke only");
        select(entry);
        smokeTick = tick;
    }

    public static void setCloudVariant(int variant) { cloudVariant = variant; }
    public static float[] sample() { return sample; }
    public static float cycle() {
        EmoteCatalog.Entry entry = selected();
        if (entry == null) return 0;
        EmoteAnimation animation = EmoteCatalog.load(entry);
        if (animation == null) return 0;
        double ticks = smokeTick >= 0 ? smokeTick : Math.max(0, (System.nanoTime() - started) / 50_000_000.0);
        return animation.loop ? animation.cycle((int)ticks, (float)(ticks % 1)) : (float)((ticks % Math.max(1, animation.endTick + 1)) / Math.max(1, animation.endTick + 1));
    }

    public static void next() {
        selected++;
        if (selected >= MenuEmoteCatalog.ENTRIES.size()) selected = -1;
        started = System.nanoTime();
        smokeTick = -1;
    }

    public static boolean apply(BipedEntityModel<?> model) {
        if (selected < 0) return false;
        EmoteAnimation animation = EmoteCatalog.load(MenuEmoteCatalog.ENTRIES.get(selected));
        if (animation == null) return false;
        double ticks = smokeTick >= 0 ? smokeTick : (System.nanoTime() - started) / 50_000_000.0;
        int tick = animation.loop ? (int)ticks : (int)(ticks % Math.max(1, animation.endTick + 1));
        animation.sample(tick, (float)(ticks - Math.floor(ticks)), sample);
        if (Boolean.getBoolean("blacklist.smoke.mainMenu") && cloudVariant >= 0 && "cloud_sleep".equals(selected().prop())) {
            int b = EmoteAnimation.Part.BODY.ordinal() * 10;
            sample[b] = (cloudVariant % 3 - 1) * 1.0f;
            sample[b + 1] = (cloudVariant / 3 - 1) * .7f;
        }
        EmotePose.apply(model, sample, 1.0f);
        return true;
    }

    public static void body(MatrixStack matrices) {
        EmotePose.body(matrices, sample, 1.0f);
    }
}

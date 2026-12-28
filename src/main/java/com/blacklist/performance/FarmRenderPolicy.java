package com.blacklist.performance;

import java.util.Arrays;

/**
 * Allocation-free farm render budgets. Owned by the client thread, never by a
 * server/world tick. No block state, light, entity tick or network modifications.
 * Auto mode needs two noisy samples to enter and five calm samples to leave.
 */
public final class FarmRenderPolicy {
    private static final String[] MACHINE_SOUNDS = {
        "block.piston.extend", "block.piston.contract", "block.dispenser.dispense",
        "block.dispenser.fail", "block.dispenser.launch", "block.crafter.craft",
        "block.crafter.fail"
    };
    private final int[] repeats = new int[MACHINE_SOUNDS.length];
    private int particles;
    private int machineSounds;
    private int hotSamples;
    private int calmSamples;
    private boolean automaticActive;

    /** Only vanilla, non-looping BLOCKS sounds should be passed by the adapter. */
    public static int machineSoundIndex(String path) {
        for (int i = 0; i < MACHINE_SOUNDS.length; i++) {
            if (MACHINE_SOUNDS[i].equals(path)) return i;
        }
        return -1;
    }

    /** Called once per client player tick, including while the policy is idle. */
    public void beginTick() {
        particles = 0;
        Arrays.fill(repeats, 0);
    }

    /** One sample per 20 client ticks; both inputs count observed, not admitted events. */
    public void sample(int nearbyItems, int itemThreshold, int soundThreshold) {
        boolean busy = nearbyItems >= Math.max(1, itemThreshold)
                || machineSounds >= Math.max(1, soundThreshold);
        machineSounds = 0;
        if (busy) {
            hotSamples = Math.min(2, hotSamples + 1);
            calmSamples = 0;
            if (hotSamples == 2) automaticActive = true;
        } else {
            hotSamples = 0;
            calmSamples = Math.min(5, calmSamples + 1);
            if (calmSamples == 5) automaticActive = false;
        }
    }

    public boolean active(boolean always) {
        return always || automaticActive;
    }

    /** True means suppress one *cosmetic* particle, never a gameplay cue. */
    public boolean dropParticle(boolean active, int budget) {
        if (!active) return false;
        int limit = Math.max(0, budget);
        if (particles >= limit) return true;
        particles++;
        return false;
    }

    /**
     * Observe pressure even while Auto is idle. Near/looping sounds are protected
     * by the adapter. Fixed buckets avoid maps, unbounded keys and per-call garbage.
     */
    public boolean dropSound(int index, boolean active, boolean reduce, boolean protectedSound, int limit) {
        if (index < 0 || index >= repeats.length) return false;
        machineSounds = Math.min(1_000_000, machineSounds + 1);
        if (!active || !reduce || protectedSound) return false;
        if (repeats[index] >= Math.max(1, limit)) return true;
        repeats[index]++;
        return false;
    }

    public static int renderedItemCopies(int vanillaAmount, boolean simplify) {
        // Preserve zero/negative sentinels; never change ItemStack counts.
        return simplify ? Math.min(vanillaAmount, 1) : vanillaAmount;
    }

    public void reset() {
        beginTick();
        machineSounds = 0;
        hotSamples = 0;
        calmSamples = 0;
        automaticActive = false;
    }
}

package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;

/**
 * Plays an inspect trick on the sword you are holding.
 *
 * <p>This is the behaviour side of the knife system and nothing more: the models and their
 * finishes are drawn by {@code SwordModels}, so this module never touches a vertex. What it
 * owns is the clip — which trick plays, for how long, how many spins it makes, and the
 * timing hooks the renderer reads back.
 *
 * <p>The trick table is the reference client's, kept verbatim because the numbers were tuned
 * against those meshes: each entry is a total duration, a spin count, and the anticipation,
 * overshoot and settle angles that make the movement read as a wrist rather than a rotation.
 * Changing them without re-tuning the mesh makes the blade clip through the hand.
 */
public final class SwordInspect extends Module {

    /** The tricks, in the reference order. */
    private static final String[] TRICKS = {
            "Random", "Spin", "Flip", "Barrel Roll", "Twirl", "Toss",
            "Butterfly", "M9 Bayonet", "Stiletto"
    };

    /** Knife models a trick can be played on. */
    private static final String[] KNIVES = {
            "Auto", "Butterfly", "M9 Bayonet", "Stiletto", "Vanilla"
    };

    /**
     * One trick's timing.
     *
     * <p>Durations are milliseconds; the angles are degrees applied around the hand. Spins
     * is how many full turns the blade makes before it settles, which is what separates a
     * twirl from a toss.
     */
    public record Clip(int durationMs, int spins, float lift, float push,
                       float drop, float pitch, float yaw, float roll,
                       float anticipation, float overshoot, float settle,
                       float spread, float hold) {
    }

    /**
     * The reference clips.
     *
     * <p>Butterfly and M9 are the slow, showy ones; Spin and Flip are the quick everyday
     * moves. Any trick not listed falls back to {@link #DEFAULT}.
     */
    public static final java.util.Map<String, Clip> CLIPS = java.util.Map.of(
            "Spin", new Clip(900, 2, 0.38f, 0.20f, -0.02f, -20f, 12f, -6f, 28f, 44f, 34f, 20f, 74f),
            "Flip", new Clip(2450, 5, 0.10f, 0.00f, -0.37f, -25f, 34f, -6f, 28f, 44f, 26f, 20f, 74f),
            "Toss", new Clip(1750, 5, 0.18f, 0.10f, -0.33f, -33f, 32f, -31f, 69f, 75f, 5f, 20f, 60f),
            "Butterfly", new Clip(3800, 1, 0.12f, 0.06f, -0.30f, -22f, 28f, -6f, 24f, 14f, 30f, 14f, 86f),
            "M9 Bayonet", new Clip(3400, 1, 0.10f, 0.06f, -0.30f, -24f, 30f, -6f, 22f, 16f, 28f, 18f, 84f),
            "Stiletto", new Clip(3200, 2, 0.10f, 0.06f, -0.30f, -24f, 30f, -6f, 26f, 18f, 30f, 14f, 86f),
            "Barrel Roll", new Clip(2100, 3, 0.14f, 0.08f, -0.28f, -18f, 20f, -10f, 30f, 40f, 26f, 18f, 70f),
            "Twirl", new Clip(1600, 2, 0.20f, 0.12f, -0.22f, -26f, 16f, -4f, 32f, 48f, 30f, 22f, 78f)
    );

    /** Used for any name not in the table, so a stale config still plays something. */
    public static final Clip DEFAULT = CLIPS.get("Spin");

    private final ModeSetting animation = addSetting(new ModeSetting(
            "Animation", "Which inspect trick to play. Random rolls a fresh one each press",
            "Random", TRICKS));
    private final ModeSetting model = addSetting(new ModeSetting(
            "Knife Model", "Which knife the trick is played on; Auto follows the animation",
            "Auto", KNIVES));
    private final BooleanSetting holdToLoop = addSetting(new BooleanSetting(
            "Hold To Loop", "Keep looping while the key is held; release to let it settle", true));
    private final BooleanSetting swordsOnly = addSetting(new BooleanSetting(
            "Swords Only", "Only inspect melee weapons; off inspects any held item", true));
    private final BooleanSetting autoInspect = addSetting(new BooleanSetting(
            "Auto Inspect", "Occasionally play a random trick on its own while standing still", false));
    private final NumberSetting autoEvery = addSetting(new NumberSetting(
            "Auto Every", "Seconds between automatic inspects", 25.0, 5.0, 180.0, 5.0));
    private final NumberSetting volume = addSetting(new NumberSetting(
            "Knife Volume", "How loud the draw and slash cues are", 0.8, 0.0, 1.0, 0.05));

    /** The clip currently playing, or null when the hand is at rest. */
    private String active;
    private long startedAt;
    private int spinsLeft;
    private long lastAuto;

    public SwordInspect() {
        super("Sword Inspect", "Plays a knife trick on your held sword when you press the inspect key",
                Category.RENDER, -1);
        ClientTickEvents.END_CLIENT_TICK.register(client -> this.tick());
    }

    /** Whether a clip is playing right now, and how far through it is. */
    public boolean playing() {
        return this.active != null && this.progress() < 1.0f;
    }

    /**
     * How far through the current clip the hand is, from 0 to 1.
     *
     * <p>The renderer asks for this every frame, so it is computed rather than stored: a
     * stored value would have to be updated on a tick, which is 20 Hz and visibly steppy at
     * the speeds these tricks move.
     */
    public float progress() {
        if (this.active == null) {
            return 1.0f;
        }
        Clip clip = clip(this.active);
        long elapsed = System.currentTimeMillis() - this.startedAt;
        return Math.min(1.0f, (float) elapsed / Math.max(1, clip.durationMs()));
    }

    /** The clip being played, or null. */
    public Clip current() {
        return this.active == null ? null : clip(this.active);
    }

    /** The trick's name, for the HUD and for the log. */
    public String currentName() {
        return this.active;
    }

    /** Starts a trick by name. */
    public void play(String trick) {
        String resolved = "Random".equals(trick) ? randomTrick() : trick;
        Clip clip = clip(resolved);
        this.active = resolved;
        this.startedAt = System.currentTimeMillis();
        this.spinsLeft = clip.spins();
    }

    /** Starts a random trick, avoiding the one just played so two presses look different. */
    public void playRandom() {
        this.play(randomTrick());
    }

    /**
     * A random name from the table, never "Random" itself and never the current one.
     *
     * <p>Repeating the same trick on two consecutive presses is what makes a random pick
     * feel broken, so the previous name is excluded.
     */
    private String randomTrick() {
        java.util.List<String> names = new java.util.ArrayList<>(CLIPS.keySet());
        names.sort(String::compareTo);
        String previous = this.active;
        names.remove(previous);
        if (names.isEmpty()) {
            return DEFAULT == CLIPS.get("Spin") ? "Spin" : names.get(0);
        }
        return names.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(names.size()));
    }

    private static Clip clip(String name) {
        Clip clip = CLIPS.get(name);
        return clip == null ? DEFAULT : clip;
    }

    /**
     * Starts an inspect for whatever is held, if it qualifies.
     *
     * <p>The key press is routed here rather than being polled, so holding the key with
     * {@code Hold To Loop} on restarts the clip the moment the previous one ends instead of
     * stacking new ones on top.
     */
    public void trigger() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = this.getMc();
        if (client.player == null) {
            return;
        }
        if (!this.eligible(client.player.getMainHandStack())) {
            return;
        }
        if (this.playing()) {
            return;
        }
        this.play(this.animation.getValue());
    }

    /** Called every tick to advance the clip and run the idle timer. */
    private void tick() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = this.getMc();
        if (client.player == null || client.currentScreen != null) {
            this.active = null;
            return;
        }
        // A clip that has run its course clears itself, so {@link #playing()} does not have
        // to keep a stale trick alive and the hand returns to its rest pose.
        if (this.active != null && this.progress() >= 1.0f) {
            this.active = null;
        }
        boolean held = inspectKeyDown(client);
        if (held && this.holdToLoop.getValue() && this.active == null && this.eligible(client.player.getMainHandStack())) {
            this.play(this.animation.getValue());
        }
        if (this.autoInspect.getValue() && this.active == null
                && client.player.getVelocity().horizontalLengthSquared() < 1.0E-4) {
            long now = System.currentTimeMillis();
            if (now - this.lastAuto >= (long) (this.autoEvery.getValue() * 1000)) {
                this.lastAuto = now;
                this.trigger();
            }
        }
    }

    /**
     * Whether the held stack should play a trick.
     *
     * <p>The tag check covers every sword an item pack can add, without listing them; axes,
     * tridents and maces are included because they are held the same way.
     */
    private boolean eligible(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (!this.swordsOnly.getValue()) {
            return true;
        }
        // Reuse the sword model's own eligibility test so an item pack that adds a blade is
        // covered without a second tag list to keep in sync.
        return SwordModels.eligible(stack);
    }

    /**
     * The inspect key binding.
     *
     * <p>Registered lazily on the first tick rather than in the constructor, because key
     * bindings must be created after the client's options exist. A null value simply means
     * "not pressed this frame", which is why every read null-checks it.
     */
    public static KeyBinding INSPECT_KEY;

    /** Registers the key once, on the first tick, and reports whether it is held. */
    private static boolean inspectKeyDown(MinecraftClient client) {
        if (INSPECT_KEY == null) {
            try {
                INSPECT_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                        "key.blacklist-client.inspect",
                        InputUtil.Type.KEYSYM,
                        InputUtil.GLFW_KEY_F,   // matches the reference client's default
                        KeyBinding.Category.create(Identifier.of("blacklist-client", "main"))));
            } catch (RuntimeException ignored) {
                // Too early in startup; the next tick tries again.
                return false;
            }
        }
        return INSPECT_KEY.isPressed();
    }

    /** How many spins the current trick still has to make. */
    public int spinsLeft() {
        return this.spinsLeft;
    }

    /** Volume the cues are played at, from the module's own setting. */
    public float volume() {
        return this.volume.getValue().floatValue();
    }
}

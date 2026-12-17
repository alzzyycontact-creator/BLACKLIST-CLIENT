package com.blacklist.basefinding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;

/**
 * Shared shape for the ported base-finding modules.
 *
 * <p>They were written against one small contract: a name, a category, a settings list, the
 * lifecycle hooks and an {@code onWorld} that draws into the world. Everything except the
 * draw already exists on {@link Module} with the same meaning, so this class adds the draw
 * and nothing else.
 *
 * <p>The draw is deliberately not per-module. The render layer batches geometry into a
 * buffer and flushes it once at the end of the frame; opening and closing that buffer for
 * every module would flush once per module and be far slower than drawing all of them
 * together. So every enabled module is collected first and the whole set is wrapped in one
 * begin/end pair.
 *
 * <p>The per-instance flag guards against double registration: the module list is rebuilt
 * on some config loads, and a module that registered twice would draw its marks twice at
 * twice the cost.
 */
public abstract class BaseModule extends Module {
    /** Every module that has asked to draw, in construction order. */
    private static final List<BaseModule> RENDERERS = new ArrayList<>();
    private static boolean hooked;
    /** The world the render list was last built against. */
    private static Object lastWorld;

    protected BaseModule(String name, String description, Category category) {
        super(name, description, category, -1);
        RENDERERS.add(this);
        hook();
    }

    /**
     * Registers a ported setting and returns it.
     *
     * <p>Named differently from {@link Module#addSetting} on purpose: the two have the same
     * erasure, so Java would reject the second one as a duplicate method. The wrapper is
     * what the module reads; the delegate is what the settings screen draws.
     */
    protected BaseSetting.Bool setting(BaseSetting.Bool setting) {
        super.addSetting(setting.delegate());
        return setting;
    }

    protected BaseSetting.Num setting(BaseSetting.Num setting) {
        super.addSetting(setting.delegate());
        return setting;
    }

    protected BaseSetting.Hue setting(BaseSetting.Hue setting) {
        super.addSetting(setting.delegate());
        return setting;
    }

    /** A button carries no value, so it is not registered with the settings screen. */
    protected BaseSetting.Button setting(BaseSetting.Button setting) {
        return setting;
    }

    protected BaseSetting.Text setting(BaseSetting.Text setting) {
        super.addSetting(setting.delegate());
        return setting;
    }

    /**
     * Draws this module's marks.
     *
     * <p>Only called while the module is enabled and inside a world, and only between the
     * shared begin and end, so an implementation may assume the buffer is open.
     */
    public void onWorld() {
    }

    /**
     * Draws this module's screen-space marks.
     *
     * <p>Separate from {@link #onWorld} because the two happen in different passes: world
     * marks go into the shared 3D batch, screen marks go onto the HUD. A tracer belongs
     * here; a box belongs there.
     */
    public void onHud(net.minecraft.client.gui.DrawContext context) {
    }

    /** Whether this module wants the HUD pass at all. */
    public boolean hasHud() {
        return this instanceof HudElement;
    }

    /**
     * Every module that shows a HUD panel, in construction order.
     *
     * <p>Built from the same registry the world pass walks, so a panel cannot disappear
     * because a second list fell out of step with the first.
     */
    public static List<HudElement> activeHudElements() {
        List<HudElement> out = new ArrayList<>();
        for (BaseModule module : RENDERERS) {
            if (module.isEnabled() && module instanceof HudElement element) {
                out.add(element);
            }
        }
        return out;
    }

    /**
     * Draws every enabled module's HUD panel.
     *
     * <p>One pass over the registry rather than one call site per module: a finder added
     * tomorrow shows up here with no change to the HUD, and a finder that is off draws
     * nothing at all. Each module is given its own try because a single misbehaving panel
     * should cost its own frame, not the whole HUD.
     */
    public static void drawHudElements(net.minecraft.client.gui.DrawContext context) {
        if (context == null) {
            return;
        }
        for (BaseModule module : List.copyOf(RENDERERS)) {
            if (!module.isRuntimeActive()) {
                continue;
            }
            try {
                module.onHud(context);
            } catch (RuntimeException ignored) {
                // Skipped for this frame; the next one gets a clean chance.
            }
        }
    }

    /** Whether the module has anything to draw; lets the batch skip the begin/end entirely. */
    protected boolean hasMarks() {
        return true;
    }

    /**
     * Installs the single shared world-render pass.
     *
     * <p>Idempotent: a rebuild of the module list must not add a second listener, or every
     * mark would be drawn once per rebuild.
     */
    private static void hook() {
        if (hooked) {
            return;
        }
        hooked = true;
        WorldRenderEvents.END_MAIN.register(context -> com.blacklist.render.streamproof.StreamProofRuntime.worldEffects(context, () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) {
                return;
            }
            if (client.world != lastWorld) {
                // A new world invalidates every module's stored scan; clearing here rather
                // than in each module keeps that rule in one place.
                lastWorld = client.world;
                for (BaseModule module : RENDERERS) {
                    if (module.isEnabled()) {
                        module.onWorldReset();
                    }
                }
            }
            List<BaseModule> drawing = new ArrayList<>();
            for (BaseModule module : RENDERERS) {
                if (module.isRuntimeActive() && module.hasMarks()) {
                    drawing.add(module);
                }
            }
            if (drawing.isEmpty()) {
                return;
            }
            if (!Projector.begin(client)) {
                return;
            }
            WorldGfx.begin(client, context.matrices(), Projector.camPos);
            try {
                for (BaseModule module : drawing) {
                    try {
                        module.onWorld();
                    } catch (RuntimeException failure) {
                        // One module throwing must not stop the rest of the frame from
                        // drawing, and it must not be silently swallowed either.
                        com.blacklist.render.BlacklistLog.error("BaseFind", "World draw failed: "
                                + module.getName(), failure);
                    }
                }
            } finally {
                // The buffer has to close even if a module throws, or the next frame starts
                // with a half-open batch and draws garbage.
                WorldGfx.end(client);
            }
        }));
    }

    /** Called when the player changes worlds, so a module can drop scans of the old one. */
    protected void onWorldReset() {
    }
}

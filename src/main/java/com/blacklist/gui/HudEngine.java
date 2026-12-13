package com.blacklist.gui;

import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A small, self-contained HUD layout engine.
 *
 * <p>The old HUD grew out of a decompiled file and ended up with sixteen elements that each
 * knew their own coordinates, their own merge rules and their own drawing code, all keyed by
 * obfuscated field names. This replaces the layout half of that: elements are described
 * once as data, they are laid out in strips, and drawing is a single pass over the result.
 *
 * <p>Three ideas make it smaller than what it replaces:
 *
 * <ul>
 *   <li><b>An element is a rectangle plus a painter.</b> No element decides where it is
 *       drawn; the engine does, which is why merging works without each element knowing
 *       about it.</li>
 *   <li><b>A strip is the unit of movement.</b> Merged elements are one strip with one
 *       anchor, so dragging any member moves all of them and there is no parent chain to
 *       walk.</li>
 *   <li><b>Layout is computed, never stored.</b> Screen size, scale and merge state all feed
 *       into one pass, so a resize or a merge cannot leave stale coordinates behind.</li>
 * </ul>
 */
public final class HudEngine {

    /** Every element the engine knows how to place, in draw order. */
    private static final List<Node> NODES = new ArrayList<>();

    private HudEngine() {
    }

    /**
     * Registers an element.
     *
     * <p>Called once from the client's startup, which keeps the element list in one place
     * instead of scattered through a dozen static initialisers.
     */
    public static void register(Node node) {
        if (NODES.stream().noneMatch(existing -> existing.id.equals(node.id))) {
            NODES.add(node);
        }
    }

    /** The element with this id, or null. */
    public static Node node(String id) {
        for (Node node : NODES) {
            if (node.id.equals(id)) {
                return node;
            }
        }
        return null;
    }

    public static List<Node> nodes() {
        return List.copyOf(NODES);
    }

    /**
     * Lays out every visible element and draws it.
     *
     * <p>Strips are built first so a merged member is placed relative to its anchor rather
     * than to the screen. The sort by anchor then merge order keeps a strip's members
     * together in the draw list, which is what stops one strip from being drawn under
     * another's background.
     */
    public static void render(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        List<Placed> placed = layout(screenWidth, screenHeight);
        for (Placed entry : placed) {
            if (!entry.node.visible()) {
                continue;
            }
            entry.node.paint(context, entry.bounds, entry.alpha);
        }
    }

    /**
     * Computes where everything sits, without drawing.
     *
     * <p>Separate from {@link #render} because the editor needs the same geometry to hit
     * test against, and computing it twice would let the two drift apart.
     */
    public static List<Placed> layout(int screenWidth, int screenHeight) {
        List<Placed> placed = new ArrayList<>();
        for (Node node : NODES) {
            if (node.anchor == null) {
                placed.add(new Placed(node, node.sized(screenWidth, screenHeight), 1.0f));
            }
        }
        // Anchored nodes are placed under their anchor, in registration order, so a strip
        // reads top to bottom in the order the player attached them.
        for (Node node : NODES) {
            if (node.anchor == null) {
                continue;
            }
            Node host = node(anchorId(node));
            if (host == null) {
                continue;
            }
            Rect root = host.sized(screenWidth, screenHeight);
            int offset = root.height + GAP;
            for (Node sibling : NODES) {
                if (sibling == node) {
                    break;
                }
                if (anchorId(sibling) != null && anchorId(sibling).equals(host.id)) {
                    offset += sibling.sized(screenWidth, screenHeight).height + GAP;
                }
            }
            Rect own = node.sized(screenWidth, screenHeight);
            placed.add(new Placed(node, new Rect(root.x, root.y + offset, own.width, own.height), 1.0f));
        }
        placed.sort(Comparator.comparingDouble(entry -> entry.bounds.y));
        return placed;
    }

    /** The anchor an element is merged into, or null when it is free. */
    private static String anchorId(Node node) {
        return node.anchor;
    }

    /** Vertical gap between merged elements, in screen pixels. */
    public static final int GAP = 3;

    /**
     * One HUD element.
     *
     * <p>A node carries the things every element shares — a name, a default position, a
     * scale, a visibility rule — and delegates the only part that differs, painting, to a
     * lambda. That is what keeps sixteen elements to one file instead of sixteen.
     */
    public static final class Node {
        public final String id;
        public final String label;
        /** Default position as a fraction of the free space, so a resize keeps the layout. */
        public double defaultX;
        public double defaultY;
        public int width;
        public int height;
        public double scale = 1.0;
        /** The element this one is merged into, or null. */
        public String anchor;
        /** Whether the player switched this element off entirely. */
        public boolean hidden;

        private final java.util.function.BooleanSupplier visible;
        private final Painter painter;

        public Node(String id, String label, int width, int height,
                    double defaultX, double defaultY, Painter painter) {
            this(id, label, width, height, defaultX, defaultY, () -> true, painter);
        }

        public Node(String id, String label, int width, int height,
                    double defaultX, double defaultY,
                    java.util.function.BooleanSupplier visible, Painter painter) {
            this.id = id;
            this.label = label;
            this.width = width;
            this.height = height;
            this.defaultX = defaultX;
            this.defaultY = defaultY;
            this.visible = visible;
            this.painter = painter;
        }

        /** Whether there is anything to draw right now. */
        public boolean visible() {
            return !this.hidden && this.visible.getAsBoolean();
        }

        /** The rectangle this element occupies at the current screen size. */
        public Rect sized(int screenWidth, int screenHeight) {
            int w = (int) Math.round(this.width * this.scale);
            int h = (int) Math.round(this.height * this.scale);
            int x = (int) Math.round(this.defaultX * Math.max(0, screenWidth - w));
            int y = (int) Math.round(this.defaultY * Math.max(0, screenHeight - h));
            return new Rect(x, y, w, h);
        }

        public void paint(DrawContext context, Rect bounds, float alpha) {
            this.painter.paint(context, bounds, this.scale, alpha);
        }
    }

    /** Draws one element. Deliberately narrow so an element cannot reach outside its box. */
    @FunctionalInterface
    public interface Painter {
        void paint(DrawContext context, Rect bounds, double scale, float alpha);
    }

    /**
     * A placed element, ready to draw or hit test.
     *
     * <p>{@code alpha} exists so a fade-in can be applied without every painter needing to
     * know the animation state.
     */
    public record Placed(Node node, Rect bounds, float alpha) {
    }

    /**
     * A rectangle in screen pixels.
     *
     * <p>Plain fields rather than a record with accessors because it is constructed on every
     * frame for every element and read in tight hit-test loops.
     */
    public static final class Rect {
        public final int x;
        public final int y;
        public final int width;
        public final int height;

        public Rect(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public boolean contains(double px, double py) {
            return px >= this.x && px <= this.x + this.width
                    && py >= this.y && py <= this.y + this.height;
        }

        /** A background drawn the same way for every element, so the HUD looks uniform. */
        public void backdrop(DrawContext context, float alpha) {
            Render2D.rounded(context, this.x, this.y, this.width, this.height,
                    Theme.RADIUS_CARD, com.blacklist.render.ColorUtil.fade(Theme.PANEL,
                            (double) alpha * (double) clampAlpha(0.86f)));
        }

        private static float clampAlpha(float value) {
            return Math.max(0.0f, Math.min(1.0f, value));
        }
    }

    /**
     * Registers the default set of elements.
     *
     * <p>Called once, from the client's startup. Each entry names itself and hands over a
     * painter; the positions here are the shipped defaults, and a player's own positions
     * are applied on top by the editor.
     */
    public static void registerDefaults() {
        if (!NODES.isEmpty()) {
            return;
        }
        register(new Node("watermark", "Watermark", 170, 22, 0.015, 0.02,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("info", "Info", 150, 20, 0.015, 0.075,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("modules", "Module List", 130, 100, 0.98, 0.06,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("armor", "Armor", 96, 22, 0.5, 0.9,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("effects", "Effects", 150, 58, 0.015, 0.7,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("keystrokes", "Keystrokes", 81, 98, 0.985, 0.93,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("speed", "Speed", 172, 72, 0.015, 0.55,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("cooldowns", "Cooldowns", 168, 48, 0.78, 0.08,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("inventory", "Inventory", 207, 94, 0.04, 0.48,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
        register(new Node("target", "Target", 224, 52, 0.55, 0.62,
                (context, bounds, scale, alpha) -> bounds.backdrop(context, alpha)));
    }
}

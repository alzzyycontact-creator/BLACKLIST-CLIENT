/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ChatScreen
 */
package com.blacklist.gui;

import com.blacklist.bot.AnchorHunter;
import com.blacklist.bot.AreaMiner;
import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.BotPanel;
import com.blacklist.bot.ElytraPilot;
import com.blacklist.config.UiState;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudRenderFeature;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.ModuleListCard;
import com.blacklist.gui.TargetCard;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.VisualRuntime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;

public final class HudOverlay {
    private static Supplier<HudRenderFeature> Q;
    private static final Map<Element, List<HudPlacement.Bounds>> F;
    private static Object w;
    private static Object L;
    private static int W;
    private static int r;
    private static long q;
    private static List<Rendered> f;
    private static long C;
    public static final int DOCK_REACH = 8;
    public static final int DOCK_MORPH_MS = 220;
    private static Element M;
    private static boolean h;
    private static final int B = 21;
    private static final int m = 17;
    private static final int k = 224;
    private static final int I = 52;
    private static final int x = 36;
    private static final int G = 12;
    private static final int R = 79;
    private static final List<BotCard> s;
    public static final List<Element> ELEMENTS;
    private static final UiState.HudStyle S;
    private static final EquipmentSlot[] l;
    private static final Set<String> y;
    private static final List<Element> D;
    private static final Set<String> j;

    public static void useRenderer(Supplier<HudRenderFeature> supplier) {
        Q = Objects.requireNonNull(supplier);
    }

    private static HudRenderFeature d() {
        return Q == null ? null : Q.get();
    }

    public static void submitPreview(List<Rendered> list) {
        f = List.copyOf(list);
        C = UiState.hudRevision;
    }

    public static void markDockHostDrawn(boolean bl) {
        h = bl;
    }

    public static boolean chatPreviews() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && minecraftClient.world != null && minecraftClient.isWindowFocused() && minecraftClient.currentScreen != null && minecraftClient.currentScreen.getClass() == ChatScreen.class;
    }

    public static void clearTarget() {
        TargetCard.clear();
    }

    public static void clearRendered() {
        f = List.of();
        F.clear();
        w = null;
        L = null;
        BlacklistHud.clear();
        ModuleListCard.clear();
    }

    public static void beginFrame(DrawContext drawContext) {
        if (w != drawContext) {
            F.clear();
            w = drawContext;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            L = minecraftClient.world;
            W = drawContext.getScaledWindowWidth();
            r = drawContext.getScaledWindowHeight();
            q = UiState.hudRevision;
        }
    }

    public static void recordRendered(Element element2, HudPlacement.Bounds bounds) {
        if (bounds.width() > 0 && bounds.height() > 0) {
            F.computeIfAbsent(element2, element -> new ArrayList()).add(bounds);
        }
    }

    /**
     * Elements that may be attached to another element.
     *
     * <p>The reference interface only let the info readout sit under the watermark, which
     * made one merged pair possible and left everything else floating separately. Every
     * readout that is a plain text or bar card can be attached to any other, so a player
     * can build one strip of the readouts they actually watch.
     *
     * <p>The two radial elements and the tile widgets stay out: their content is drawn
     * from their own centre, so they cannot be laid out inside another card.
     */
    private static final java.util.Set<String> DOCKABLE = java.util.Set.of(
            "watermark", "info", "modules", "effects", "keybinds", "armor",
            "speed", "cooldowns", "staffs", "inventory", "island",
            "miner", "builder", "pilot", "hunter");

    /** Whether this element can be attached to another. */
    public static boolean dockable(String id) {
        return DOCKABLE.contains(id);
    }

    /**
     * The element this one is currently attached to, from the saved style, or null.
     *
     * <p>This used to be a lookup that only ever answered "watermark" for "info". It now
     * reads whatever host the player chose, so the editor can offer every combination.
     */
    public static String dockHost(String string) {
        if (!DOCKABLE.contains(string)) {
            return null;
        }
        UiState.HudStyle style = UiState.hudStyles.get(string);
        if (style == null) {
            return null;
        }
        String host = style.dock();
        if (host == null || host.equals(string) || !DOCKABLE.contains(host)) {
            return null;
        }
        return host;
    }

    /**
     * Every element attached to the given host, in a stable order.
     *
     * <p>Stable because the order decides the stacking: an element keeps its place in the
     * strip as long as it is attached, so a readout does not jump under another when the
     * list is rebuilt.
     */
    public static java.util.List<Element> dockedTo(String host) {
        java.util.List<Element> attached = new java.util.ArrayList<>();
        for (Element element : ELEMENTS) {
            if (host.equals(dockHost(element.id))) {
                attached.add(element);
            }
        }
        attached.sort(java.util.Comparator.comparingInt(element ->
                ELEMENTS.indexOf(element)));
        return attached;
    }

    /**
     * How far down the strip an attached element sits, in screen pixels.
     *
     * <p>Attached cards stack vertically under their host: the host keeps its own size and
     * each attached card is placed directly beneath the previous one with a small gap.
     * That is the layout the reference interface used for its single merged pair, applied
     * to as many cards as the player has attached.
     */
    public static int dockOffset(Element element, int screenWidth, int screenHeight) {
        String host = dockHost(element.id);
        if (host == null) {
            return 0;
        }
        Element hostElement = element(host);
        int offset = hostElement.layoutBounds(screenWidth, screenHeight).height() + DOCK_GAP;
        for (Element sibling : dockedTo(host)) {
            if (sibling == element) {
                break;
            }
            offset += sibling.layoutBounds(screenWidth, screenHeight).height() + DOCK_GAP;
        }
        return offset;
    }

    /** The merged block's total height, so the editor can outline it as one card. */
    public static int dockStripHeight(Element host, int screenWidth, int screenHeight) {
        int height = host.layoutBounds(screenWidth, screenHeight).height();
        for (Element attached : dockedTo(host.id)) {
            height += attached.layoutBounds(screenWidth, screenHeight).height() + DOCK_GAP;
        }
        return height;
    }

    /**
     * The chain of hosts above an element, nearest first.
     *
     * <p>Only used to prevent a cycle when the player tries to attach a host underneath
     * its own child. The chain is short by construction, so no visited set is needed.
     */
    public static java.util.List<String> hostChain(Element element) {
        java.util.List<String> chain = new java.util.ArrayList<>();
        String current = element.id;
        for (int guard = 0; guard < 32; guard++) {
            String next = dockHost(current);
            if (next == null || chain.contains(next)) {
                break;
            }
            chain.add(next);
            current = next;
        }
        return chain;
    }

    /** Gap between stacked cards inside a merged block. */
    public static final int DOCK_GAP = 3;

    public static boolean docked(Element element) {
        String string = HudOverlay.dockHost(element.id);
        return string != null && string.equals(element.dock());
    }

    public static void dockCandidate(Element element) {
        M = element;
    }

    public static Element dockCandidate() {
        return M;
    }

    /**
     * Whether the element is over another element it could attach to.
     *
     * <p>Previously this only ever tested the one hard-coded host, so dropping anything
     * other than the info readout did nothing. The candidate is now whichever dockable
     * element the pointer is closest to, which is what makes any pair possible.
     */
    public static boolean dockZone(Element element, int n, int n2) {
        if (!h || !DOCKABLE.contains(element.id)) {
            return false;
        }
        Element host = HudOverlay.dockTarget(element, n, n2);
        if (host == null) {
            return false;
        }
        HudPlacement.Bounds bounds = host.bounds(n, n2);
        HudPlacement.Bounds bounds2 = element.layoutBounds(n, n2);
        return HudOverlay.dockZone(bounds, (double)bounds2.x() + (double)bounds2.width() / 2.0, (double)bounds2.y() + (double)bounds2.height() / 2.0);
    }

    /**
     * The element the dragged one would attach to at this position.
     *
     * <p>Only free elements are candidates, so two already attached cards cannot chain.
     * The nearest match wins, because a strip of readouts makes several overlaps likely
     * and picking the first would feel arbitrary.
     */
    public static Element dockTarget(Element element, int n, int n2) {
        HudPlacement.Bounds dragged = element.layoutBounds(n, n2);
        double cx = dragged.x() + dragged.width() / 2.0;
        double cy = dragged.y() + dragged.height() / 2.0;
        Element best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Element candidate : ELEMENTS) {
            if (candidate == element || !DOCKABLE.contains(candidate.id)
                    || HudOverlay.docked(candidate)) {
                continue;
            }
            // Refuse to attach to something that already hangs off this element, which
            // would make the layout circular and the strip height infinite.
            if (HudOverlay.hostChain(candidate).contains(element.id)) {
                continue;
            }
            HudPlacement.Bounds bounds = candidate.bounds(n, n2);
            if (!HudOverlay.dockZone(bounds, cx, cy)) {
                continue;
            }
            double bx = bounds.x() + bounds.width() / 2.0;
            double by = bounds.y() + bounds.height() / 2.0;
            double distance = Math.hypot(bx - cx, by - cy);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    public static boolean dockZone(HudPlacement.Bounds bounds, double d, double d2) {
        return d >= (double)(bounds.x() - 8) && d <= (double)(bounds.x() + bounds.width() + 8) && d2 >= (double)(bounds.y() - 8) && d2 <= (double)(bounds.y() + bounds.height() + 8);
    }

    private static boolean p(Element element, boolean bl, boolean bl2, Element element2) {
        boolean bl3 = HudOverlay.gameplayVisible(element);
        return bl ? HudPlacement.previewEligible(bl3, bl2, element2 == element) : bl3;
    }

    public static List<Rendered> rendered() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (L != minecraftClient.world || q != UiState.hudRevision || minecraftClient.player == null || W != minecraftClient.getWindow().getScaledWidth() || r != minecraftClient.getWindow().getScaledHeight() || minecraftClient.options.hudHidden) {
            return List.of();
        }
        ArrayList arrayList = new ArrayList();
        F.forEach((element, list) -> {
            if (HudOverlay.gameplayVisible(element)) {
                for (HudPlacement.Bounds bounds : list) {
                    arrayList.add(new Rendered((Element)element, bounds));
                }
            }
        });
        return List.copyOf(arrayList);
    }

    public static Optional<HudPlacement.Bounds> selectionBounds(List<Rendered> list, Element element) {
        return list.stream().filter(rendered -> rendered.element() == element).map(Rendered::bounds).reduce((bounds, bounds2) -> new HudPlacement.Bounds(Math.min(bounds.x(), bounds2.x()), Math.min(bounds.y(), bounds2.y()), Math.max(bounds.x() + bounds.width(), bounds2.x() + bounds2.width()) - Math.min(bounds.x(), bounds2.x()), Math.max(bounds.y() + bounds.height(), bounds2.y() + bounds2.height()) - Math.min(bounds.y(), bounds2.y())));
    }

    public static List<Setting<?>> appearance(Element element) {
        return HudServices.appearance(element.id);
    }

    public static boolean armorHasContent(List<ItemStack> list) {
        return list.stream().anyMatch(itemStack -> !itemStack.isEmpty());
    }

    private static boolean S(HudModule hudModule, PlayerEntity playerEntity) {
        return hudModule != null && (Boolean)hudModule.armorLowHealth.getValue() != false && playerEntity != null && playerEntity.isAlive() && (double)(playerEntity.getHealth() + Math.max(0.0f, playerEntity.getAbsorptionAmount())) <= (Double)hudModule.armorLowHealthHearts.getValue() * 2.0;
    }

    public static String status(Element element) {
        if (element.hidden()) {
            return "Hidden";
        }
        if (!HudOverlay.gameplayVisible(element)) {
            return "Disabled";
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return "Waiting for world";
        }
        boolean bl = switch (element.id) {
            case "target" -> {
                if (VisualRuntime.target() != null || !TargetCard.waiting()) {
                    yield true;
                }
                yield false;
            }
            case "effects" -> {
                if (!minecraftClient.player.getStatusEffects().isEmpty()) {
                    yield true;
                }
                yield false;
            }
            case "modules" -> HudServices.registry().getModules().stream().anyMatch(module -> module.isOperational());
            case "armor" -> {
                HudModule var5_4 = HudModule.getInstance();
                if (var5_4 != null && (HudOverlay.S(var5_4, (PlayerEntity)minecraftClient.player) || Arrays.stream(l).filter(equipmentSlot -> (Boolean)var5_4.armorHands.getValue() != false || equipmentSlot != EquipmentSlot.MAINHAND && equipmentSlot != EquipmentSlot.OFFHAND).anyMatch(equipmentSlot -> !minecraftClient.player.getEquippedStack(equipmentSlot).isEmpty()))) {
                    yield true;
                }
                yield false;
            }
            default -> true;
        };
        return bl ? "Visible" : "Waiting for content";
    }

    public static List<BotCard> botCards() {
        return s;
    }

    public static BotCard botCard(String string) {
        return s.stream().filter(botCard -> botCard.id.equals(string)).findFirst().orElseThrow();
    }

    private static List<Element> D(List<Element> list) {
        ArrayList<Element> arrayList = new ArrayList<Element>(list);
        for (BotCard botCard : s) {
            arrayList.add(new Element(botCard.id, 196, 80, 0.5, 0.1));
        }
        return List.copyOf(arrayList);
    }

    public static List<Element> editable() {
        List<Element> list = LegitMode.active() ? D : ELEMENTS;
        return list.stream().filter(element -> HudServices.available(element.id)).toList();
    }

    public static List<Element> toggleable() {
        return HudOverlay.editable().stream().filter(element -> !j.contains(element.id)).toList();
    }

    public static Element element(String string) {
        return ELEMENTS.stream().filter(element -> element.id.equals(string)).findFirst().orElseThrow();
    }

    public static String label(String string) {
        return switch (string) {
            case "watermark" -> "Watermark / server / FPS";
            case "speed" -> "Speed graph";
            case "info" -> "Coordinates";
            case "modules" -> "Active modules";
            case "target" -> "TargetHUD";
            case "effects" -> "Potions";
            case "keybinds" -> "Keybinds";
            case "casino" -> "Casino game";
            case "armor" -> "Armor";
            case "notifications" -> "Notifications";
            case "crosshair" -> "Custom crosshair";
            case "cooldowns" -> "Cooldowns";
            case "staffs" -> "Staff List";
            case "inventory" -> "Inventory";
            case "keystrokes" -> "Keystrokes";
            case "miner" -> "Auto Area Miner";
            case "builder" -> "Auto Builder";
            case "island" -> "Island Lyrics";
            case "pilot" -> "Auto Elytra Pilot";
            case "hunter" -> "Anchor Hunter";
            default -> string;
        };
    }

    public static boolean gameplayVisible(Element element) {
        if (element.id.equals("island") && WyvernHud.obsidian()) {
            return HudServices.available(element.id);
        }
        return !element.hidden() && HudServices.visible(element.id);
    }

    public static void resetLayout() {
        HudOverlay.resetLayout(element -> true);
    }

    public static void resetLayout(Predicate<Element> predicate) {
        for (Element element : ELEMENTS) {
            if (!predicate.test(element)) continue;
            UiState.positions.remove(element.id);
            UiState.HudStyle hudStyle = UiState.hudStyles.get(element.id);
            if (hudStyle == null) continue;
            UiState.hudStyles.put(element.id, new UiState.HudStyle(element.defaultScale(), hudStyle.hidden()));
        }
    }

    public static void setVisible(Element element, boolean bl) {
        HudOverlay.setVisible(element, bl, string -> HudServices.registry().getModule((String)string));
    }

    /*
     * WARNING - void declaration
     */
    public static void setVisible(Element element, boolean bl, Function<String, Module> function) {
        element.hide(!bl);
        if (!bl || element.id.equals("notifications")) {
            return;
        }
        Module module = function.apply(element.id.equals("crosshair") ? "CustomCrosshair" : (element.id.equals("target") ? "TargetHUD" : (element.id.equals("staffs") ? "Staff List" : (element.id.equals("island") ? "Island Lyrics" : "HUD"))));
        if (module != null) {
            int var6_16;
            String string = element.id;
            var6_16 = -1;
            switch (string.hashCode()) {
                case -213424028: {
                    if (!string.equals("watermark")) break;
                    var6_16 = 0;
                    break;
                }
                case 3237038: {
                    if (!string.equals("info")) break;
                    var6_16 = 1;
                    break;
                }
                case 1227433863: {
                    if (!string.equals("modules")) break;
                    var6_16 = 2;
                    break;
                }
                case 93086015: {
                    if (!string.equals("armor")) break;
                    var6_16 = 3;
                    break;
                }
                case 503572695: {
                    if (!string.equals("keybinds")) break;
                    var6_16 = 4;
                    break;
                }
                case -1833928446: {
                    if (!string.equals("effects")) break;
                    var6_16 = 5;
                    break;
                }
                case 109641799: {
                    if (!string.equals("speed")) break;
                    var6_16 = 6;
                    break;
                }
                case 250472040: {
                    if (!string.equals("cooldowns")) break;
                    var6_16 = 7;
                    break;
                }
                case -2020599460: {
                    if (!string.equals("inventory")) break;
                    var6_16 = 8;
                    break;
                }
                case 1123654140: {
                    if (!string.equals("keystrokes")) break;
                    var6_16 = 9;
                }
            }
            String string2 = switch (var6_16) {
                case 0 -> "Watermark";
                case 1 -> "Info Panel";
                case 2 -> "Module List";
                case 3 -> "Armor";
                case 4 -> "Keybinds";
                case 5 -> "Potions";
                case 6 -> "Speed";
                case 7 -> "Cooldowns";
                case 8 -> "Inventory";
                case 9 -> "Keystrokes";
                default -> "";
            };
            for (Setting setting : module.getSettings()) {
                if (!setting.getName().equals(string2) || !(setting instanceof BooleanSetting)) continue;
                BooleanSetting booleanSetting = (BooleanSetting)setting;
                booleanSetting.setValue(true);
            }
            module.setEnabled(true);
        }
    }

    public void init() {
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"hudoverlay"), (drawContext, renderTickCounter) -> {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (minecraftClient.player == null || minecraftClient.options.hudHidden || HudServices.interfaceOpen() || minecraftClient.currentScreen instanceof HudEditorScreen) {
                return;
            }
            DrawContext drawContext2 = HudServices.route(drawContext);
            if (drawContext2 == null) {
                return;
            }
            HudOverlay.beginFrame(drawContext2);
            HudOverlay.render(drawContext2, false);
        });
        BlacklistLog.info("HUD", "Registered {} Blacklist-styled movable elements; native fonts, saved placement and chat controls retained", ELEMENTS.size());
    }

    public static void tickMetrics(MinecraftClient minecraftClient) {
        HudRenderFeature hudRenderFeature = HudOverlay.d();
        if (hudRenderFeature != null) {
            hudRenderFeature.tick(minecraftClient);
        }
    }

    public static void render(DrawContext drawContext, boolean bl) {
        HudOverlay.k(drawContext, bl, null, false);
        // The finders' panels are drawn after the client's own widgets so a panel placed
        // near an edge cannot end up underneath one, and so a failure there never takes the
        // rest of the HUD down with it.
        try {
            com.blacklist.basefinding.BaseModule.drawHudElements(drawContext);
        } catch (RuntimeException ignored) {
            // A panel that throws is skipped until the next frame rather than breaking the HUD.
        }
    }

    public static void renderEditor(DrawContext drawContext, Element element, boolean bl) {
        HudOverlay.k(drawContext, true, element, bl);
    }

    public static List<Rendered> previewRendered() {
        return C == UiState.hudRevision ? f : List.of();
    }

    public static void clearWorkspacePreview() {
        f = List.of();
    }

    public static void renderWorkspace(DrawContext drawContext, Element element, boolean bl, boolean bl2) {
        if (bl2) {
            HudOverlay.beginFrame(drawContext);
            HudOverlay.render(drawContext, false);
            f = HudOverlay.rendered();
            C = UiState.hudRevision;
        } else {
            HudOverlay.renderEditor(drawContext, element, bl);
        }
    }

    private static void k(DrawContext drawContext, boolean bl, Element element, boolean bl2) {
        HudRenderFeature hudRenderFeature = HudOverlay.d();
        if (hudRenderFeature != null) {
            hudRenderFeature.render(drawContext, bl, element, bl2);
        } else if (bl) {
            HudOverlay.clearWorkspacePreview();
        }
    }

    static {
        F = new LinkedHashMap<Element, List<HudPlacement.Bounds>>();
        f = List.of();
        s = List.of(new BotCard("miner", "Auto Area Miner", AreaMiner::getInstance, new BotPanel.HudCard("Layer 2 of 3, about 6m left", "64%", "Mining toward 120 64 -45", "4m 12s", 0.64)), new BotCard("builder", "Auto Builder", AutoBuilder::getInstance, new BotPanel.HudCard("house", "64%", "Walking to 120 64 -45", "412 placed, 230 missing", 0.64)), new BotCard("pilot", "Auto Elytra Pilot", ElytraPilot::getInstance, new BotPanel.HudCard("12,340 blocks left, about 3m 10s", "64%", "Flying to 1000, -2500", "32 rockets, elytra 412/432", 0.64)), new BotCard("hunter", "Anchor Hunter", AnchorHunter::getInstance, new BotPanel.HudCard("4 anchors, 24/h", "4 of 10", "Going to an anchor", "/rtp in 42s", 0.4)));
        ELEMENTS = HudOverlay.D(List.of(new Element("watermark", 170, 22, 0.015, 0.02), new Element("info", 178, 27, 0.015, 0.85), new Element("modules", 130, 100, 0.98, 0.06), new Element("target", 224, 52, 0.55, 0.62), new Element("effects", 150, 58, 0.015, 0.7), new Element("keybinds", 120, 58, 0.015, 0.35), new Element("casino", 168, 94, 0.35, 0.45), new Element("armor", 84, 22, 0.5, 0.9), new Element("notifications", 260, 178, 0.98, 0.35), new Element("crosshair", 84, 84, 0.5, 0.5), new Element("speed", 172, 72, 0.015, 0.55), new Element("cooldowns", 168, 48, 0.78, 0.08), new Element("staffs", 168, 48, 0.35, 0.65), new Element("inventory", 207, 94, 0.04, 0.48), new Element("keystrokes", 81, 98, 0.985, 0.93), new Element("island", 288, 42, 0.5, 0.015)));
        S = new UiState.HudStyle(1.0, false);
        l = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
        y = Set.of("target", "staffs", "miner", "builder", "pilot", "hunter");
        D = ELEMENTS.stream().filter(element -> !y.contains(element.id)).toList();
        j = Set.of("miner", "builder", "pilot", "hunter");
    }

    public static final class Element {
        public final String id;
        public int width;
        public int height;
        private double U = 4.0;
        private final UiState.Position n;

        Element(String string, int n, int n2, double d, double d2) {
            this.id = string;
            this.width = n;
            this.height = n2;
            this.n = new UiState.Position(d, d2);
        }

        public double defaultScale() {
            return switch (this.id) {
                case "watermark" -> 0.55;
                case "keybinds", "modules", "info" -> 0.7;
                case "miner", "builder", "pilot", "hunter" -> 0.8;
                case "inventory" -> 0.7;
                default -> 1.0;
            };
        }

        public double requestedScale() {
            UiState.HudStyle hudStyle = UiState.hudStyles.get(this.id);
            return hudStyle == null ? this.defaultScale() : hudStyle.scale();
        }

        public void limitFitScale(double d) {
            this.U = d;
        }

        public double scale() {
            return Math.min(this.U, this.requestedScale());
        }

        public void fit(int n, int n2) {
            this.U = Math.max(0.1, Math.min(4.0, Math.min((double)Math.max(1, n) / (double)this.width, (double)Math.max(1, n2) / (double)this.height)));
        }

        public HudPlacement.Bounds bounds(int n, int n2) {
            if (this.id.equals("crosshair")) {
                int n3 = HudServices.crosshairRadius();
                return new HudPlacement.Bounds(this.x(n) + (int)Math.round(((double)this.width / 2.0 - (double)n3) * this.scale()), this.y(n2) + (int)Math.round(((double)this.height / 2.0 - (double)n3) * this.scale()), (int)Math.ceil((double)(n3 * 2) * this.scale()), (int)Math.ceil((double)(n3 * 2) * this.scale()));
            }
            return new HudPlacement.Bounds(this.layoutX(n, n2), this.layoutY(n, n2), this.scaledWidth(),
                    this.id.equals("notifications") ? (int)Math.round(30.0 * this.scale()) : this.scaledHeight());
        }

        /**
         * Left edge of this element once merged strips are accounted for.
         *
         * <p>An attached card sits directly under its host, so only the vertical position
         * moves; the horizontal one stays where the player put it.
         */
        public int layoutX(int n, int n2) {
            return this.x(n);
        }

        /** Top edge of this element, pushed down by everything above it in its strip. */
        public int layoutY(int n, int n2) {
            return this.y(n2) + HudOverlay.dockOffset(this, n, n2);
        }

        public HudPlacement.Bounds layoutBounds(int n, int n2) {
            return new HudPlacement.Bounds(this.layoutX(n, n2), this.layoutY(n, n2),
                    this.scaledWidth(), this.scaledHeight());
        }

        public void resetPlacement() {
            UiState.positions.remove(this.id);
            UiState.hudStyles.put(this.id, new UiState.HudStyle(this.defaultScale(), this.hidden()));
        }

        public void reset() {
            UiState.positions.remove(this.id);
            UiState.hudStyles.remove(this.id);
        }

        public void center() {
            UiState.positions.put(this.id, new UiState.Position(0.5, 0.5));
        }

        public boolean hidden() {
            return UiState.hudStyles.getOrDefault(this.id, S).hidden();
        }

        public int scaledWidth() {
            return (int)Math.round((double)this.width * this.scale());
        }

        public int scaledHeight() {
            return (int)Math.round((double)this.height * this.scale());
        }

        public void hide(boolean bl) {
            UiState.hudStyles.put(this.id, new UiState.HudStyle(this.requestedScale(), bl, this.dock()));
        }

        public void resize(double d) {
            UiState.hudStyles.put(this.id, new UiState.HudStyle(d, this.hidden(), this.dock()));
        }

        public String dock() {
            UiState.HudStyle hudStyle = UiState.hudStyles.get(this.id);
            return hudStyle == null ? null : hudStyle.dock();
        }

        public void dock(String string) {
            UiState.hudStyles.put(this.id, new UiState.HudStyle(this.requestedScale(), this.hidden(), string));
        }

        public void begin(DrawContext drawContext, int n, int n2) {
            drawContext.getMatrices().pushMatrix();
            drawContext.getMatrices().translate((float)n, (float)n2).scale((float)this.scale()).translate((float)(-n), (float)(-n2));
        }

        public void end(DrawContext drawContext) {
            drawContext.getMatrices().popMatrix();
        }

        public int x(int n) {
            if (this.id.equals("crosshair") && !UiState.positions.containsKey(this.id)) {
                return Math.max(0, n / 2 - this.scaledWidth() / 2);
            }
            return (int)Math.round(UiState.positions.getOrDefault(this.id, this.n).x() * (double)Math.max(0, n - this.scaledWidth()));
        }

        public int y(int n) {
            if (this.id.equals("crosshair") && !UiState.positions.containsKey(this.id)) {
                return Math.max(0, n / 2 - this.scaledHeight() / 2);
            }
            return (int)Math.round(UiState.positions.getOrDefault(this.id, this.n).y() * (double)Math.max(0, n - this.scaledHeight()));
        }

        public void move(int n, int n2, int n3, int n4) {
            UiState.positions.put(this.id, new UiState.Position((double)n / (double)Math.max(1, n3 - this.scaledWidth()), (double)n2 / (double)Math.max(1, n4 - this.scaledHeight())));
        }
    }

    public static final class BotCard {
        public final String id;
        public final String title;
        final Supplier<? extends BotPanel> owner;
        final BotPanel.HudCard sample;
        final Animation fill = new Animation(0.0);
        boolean shown;
        public BotPanel.HudCard card;
        public double bar;

        BotCard(String string, String string2, Supplier<? extends BotPanel> supplier, BotPanel.HudCard hudCard) {
            this.id = string;
            this.title = string2;
            this.owner = supplier;
            this.sample = hudCard;
        }

        BotPanel.HudCard live() {
            BotPanel botPanel = this.owner.get();
            return botPanel == null ? null : botPanel.hudCard();
        }

        public void update(boolean bl) {
            BotPanel.HudCard hudCard = this.live();
            this.card = hudCard != null ? hudCard : (bl ? this.sample : null);
            double d = this.bar = this.card == null ? 0.0 : this.card.progress();
            if (hudCard != null && !bl) {
                if (!this.shown) {
                    this.fill.reset(Math.max(0.0, this.bar));
                }
                this.bar = this.fill.to(Math.max(0.0, this.bar), 450);
            }
            if (!bl) {
                boolean bl2 = this.shown = hudCard != null;
            }
            if (this.card != null) {
                HudOverlay.element((String)this.id).width = BlacklistHud.progressWidth(this.title, this.card.headline(), this.card.value(), this.card.action(), this.card.time());
            }
        }
    }

    public record Rendered(Element element, HudPlacement.Bounds bounds) {
    }
}


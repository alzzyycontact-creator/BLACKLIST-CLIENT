/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.render.RenderTickCounter
 */
package com.blacklist.gui;

import com.blacklist.gui.ClickGui;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.cosmetic.Pets;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderTickCounter;

public class NotificationManager
implements HudElement {
    private static final NotificationManager G = new NotificationManager();
    private final List<Notification> U = new ArrayList<Notification>();
    private static final int r = 5;
    private static final int h = 7;
    private static final int k = 260;
    private static final int A = 10;
    /** Height of one notification card. */
    public static final int CARD_HEIGHT = 34;
    private static final int B = 10;
    private static final int v = 52;
    private static final int j = 14;
    private static final int e = 5;
    private static final int O = 16;
    private static final int l = 12;
    private static final int w = 7;
    private static final int Q = 20;
    private static final int m = 30;
    private static final int S = 5;
    private static final double i = 12.0;
    private static final double o = HudText.centered(0.0, (double)CARD_HEIGHT, 12.0);
    private static final int E = 330;
    private static final int C = 280;
    private static final int F = 240;
    private static final int c = 8;
    private static final int n = 14;
    private static final int b = -603321844;
    private static final int X = -1;
    private static final int p = -6908266;
    private static final int x = -5592406;
    private static final double q = 0.58;
    public static final String ENABLED = "Enabled";
    public static final String DISABLED = "Disabled";
    private static final long I = 2000L;

    public static NotificationManager getInstance() {
        return G;
    }

    public void init() {
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"notificationmanager"), (HudElement)this);
    }

    public void push(String string, String string2, NotifType notifType, long l) {
        Pets pets = Pets.getInstance();
        if (pets != null && pets.acceptNotification(string, string2, notifType.name(), l)) {
            return;
        }
        this.pushStandard(string, string2, notifType, l);
    }

    public void pushStandard(String string, String string2, NotifType notifType, long l) {
        this.r(new Notification(string, string2, notifType, Math.max(0L, l)));
    }

    public void push(String string, String string2, NotifType notifType) {
        this.push(string, string2, notifType, 4000L);
    }

    public void toggle(String string, boolean bl) {
        this.pushStandard(bl ? ENABLED : DISABLED, string, NotifType.INFO, 2000L);
    }

    private void r(Notification notification) {
        this.U.add(notification);
        int n = this.U.size() - 5;
        for (int i = 0; i < n; ++i) {
            this.U.get(i).expire();
        }
        while (this.U.size() > 10) {
            this.U.removeFirst();
        }
    }

    public void clear() {
        this.U.clear();
    }

    private static String N() {
        return HudServices.legit() ? "Zoom" : "Kill Aura";
    }

    public void dismiss(String string) {
        this.U.removeIf(notification -> notification.title.equals(string));
        Pets pets = Pets.getInstance();
        if (pets != null) {
            pets.dismissNotification(string);
        }
    }

    public void render(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        HudEditorScreen hudEditorScreen;
        Screen screen;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        drawContext = StreamProofRuntime.route(drawContext, false, true);
        HudOverlay.beginFrame(drawContext);
        if (minecraftClient.player == null || minecraftClient.options.hudHidden || minecraftClient.currentScreen instanceof ClickGui || (screen = minecraftClient.currentScreen) instanceof HudEditorScreen && !(hudEditorScreen = (HudEditorScreen)screen).livePreview()) {
            return;
        }
        VisualRuntime.renderPetHud(drawContext);
        int n = minecraftClient.getWindow().getScaledWidth();
        int n2 = minecraftClient.getWindow().getScaledHeight();
        HudOverlay.Element element = HudOverlay.element("notifications");
        element.width = 260;
        element.height = 178;
        element.fit(n, n2);
        Iterator<Notification> iterator = this.U.iterator();
        int n3 = 0;
        int stackOffset = 0;
        while (iterator.hasNext()) {
            Notification notification = iterator.next();
            notification.enter.to(1.0, 330, Animation.Ease.BACK_OUT);
            if (notification.ageMs() > notification.durationMs) {
                notification.exit.to(1.0, 280, Animation.Ease.SINE_OUT);
            }
            if (notification.exit.value() >= 0.95) {
                iterator.remove();
                continue;
            }
            double d = Math.clamp(1.0 - notification.exit.value(), 0.0, 1.0);
            if (element.hidden() || d <= 0.01) continue;
            int n4 = NotificationManager.e(notification.title, notification.message);
            int n5 = NotificationManager.c(element.x(n), n, n4);
            int n6 = stackOffset;
            if (!notification.placed) {
                notification.placed = true;
                notification.slide.reset(n6 - 14);
            }
            int n7 = element.y(n2) + (int)Math.round(notification.slide.to(n6, 240, Animation.Ease.QUAD_OUT) - (1.0 - notification.enter.value()) * 8.0);
            NotificationManager.Z(drawContext, element, n, n2, n5, n7, n4, notification.title, notification.message, notification.type, d);
            stackOffset += cardHeight(notification.title, notification.message, notification.type) + 7;
            ++n3;
        }
        if (n3 == 0 && !element.hidden() && HudOverlay.chatPreviews()) {
            int n8 = NotificationManager.e(ENABLED, NotificationManager.N());
            NotificationManager.Z(drawContext, element, n, n2, NotificationManager.c(element.x(n), n, n8), element.y(n2), n8, ENABLED, NotificationManager.N(), NotifType.INFO, 1.0);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void Z(DrawContext drawContext, HudOverlay.Element element, int n, int n2, int n3, int n4, int n5, String string, String string2, NotifType notifType, double d) {
        element.begin(drawContext, element.x(n), element.y(n2));
        try {
            NotificationManager.I(drawContext, n3, n4, n5, string, string2, notifType, d);
        }
        finally {
            element.end(drawContext);
        }
        HudOverlay.recordRendered(element, new HudPlacement.Bounds(element.x(n) + (int)Math.floor((double)(n3 - element.x(n)) * element.scale()), element.y(n2) + (int)Math.floor((double)(n4 - element.y(n2)) * element.scale()), (int)Math.ceil((double)n5 * element.scale()), (int)Math.ceil((double)cardHeight(string, string2, notifType) * element.scale())));
    }

    public boolean hasContent() {
        return this.U.stream().anyMatch(notification -> notification.ageMs() < notification.durationMs + 280L);
    }

    private static int c(int n, int n2, int n3) {
        return n + (n + 130 > n2 / 2 ? 260 - n3 : 0);
    }

    private static int t(String string, String string2) {
        if (string.isBlank()) {
            return BlacklistHud.textWidth(string2, 12.0);
        }
        int n = BlacklistHud.textWidth(string, 12.0);
        return string2.isBlank() ? n : n + 6 + BlacklistHud.textWidth(string2, 12.0);
    }

    /**
     * Card width for one line: icon gutter, both text runs, and the status dot gutter.
     * The old card reserved a fixed 52 pixels of left gutter plus 14 on the right and
     * clamped at 260, which is why long module names were cut short.
     */
    private static int e(String string, String string2) {
        return Math.min(300, 40 + NotificationManager.t(string, string2) + 26);
    }

    private static Toggle G(String string) {
        return ENABLED.equals(string) ? Toggle.ON : (DISABLED.equals(string) ? Toggle.OFF : Toggle.NONE);
    }

    private static String V(String string, NotifType notifType) {
        if (NotificationManager.G(string) != Toggle.NONE) {
            return "power";
        }
        return switch (notifType.ordinal()) {
            default -> throw new MatchException(null, null);
            case 3 -> "badge-check";
            case 2 -> "x";
            case 0, 1 -> "bell";
        };
    }

    private static int I(String string, NotifType notifType) {
        Toggle toggle = NotificationManager.G(string);
        if (toggle != Toggle.NONE) {
            return toggle == Toggle.ON ? Theme.accent : -6908266;
        }
        return switch (notifType.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0, 3 -> Theme.accent;
            case 1 -> -996986;
            case 2 -> -6908266;
        };
    }

    public static void preview(DrawContext drawContext, int n, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n3 = NotificationManager.e(ENABLED, NotificationManager.N());
        NotificationManager.I(drawContext, NotificationManager.c(n, minecraftClient.getWindow().getScaledWidth(), n3), n2, n3, ENABLED, NotificationManager.N(), NotifType.INFO, 1.0);
    }

    /**
     * Draws one notification.
     *
     * <p>Layout, left to right: a rounded card, an accent bar down its left edge whose
     * colour carries the state, the state icon, the module name in full white, a small
     * separator, and the state word in the accent colour. The old version put a chevron
     * between icon and text, ran the two strings together with five pixels between them,
     * and drew both in the same weight, which read as one cramped line.
     *
     * <p>Toggling a module says the module name first, because that is what the player is
     * looking for, and the state word second.
     */
    private static int cardHeight(String title, String message, NotifType type) {
        return G(title) == Toggle.NONE && !message.isBlank()
                && (type == NotifType.WARNING || type == NotifType.DANGER) ? 52 : CARD_HEIGHT;
    }

    private static void I(DrawContext drawContext, int n, int n2, int n3, String string, String string2, NotifType notifType, double d) {
        int height = cardHeight(string, string2, notifType);
        boolean state = NotificationManager.G(string) != Toggle.NONE;
        boolean on = state && NotificationManager.G(string) == Toggle.ON;
        int accent = ColorUtil.fade(NotificationManager.I(string, notifType), d);

        // Card: dark glass, slightly taller than before so the 12px text has room.
        Render2D.rounded(drawContext, n, n2, n3, (float)height, 10.0f, ColorUtil.fade(b, d));

        // Accent bar down the left edge, inset from the rounded corners.
        Render2D.rounded(drawContext, n + 3, n2 + 7, 3.0f, (float)(height - 14), 1.5f, accent);

        // State icon in the gutter after the bar.
        int iconX = n + 13;
        BlacklistHud.vectorIcon(drawContext, NotificationManager.V(string, notifType), iconX, n2 + (height - 16) / 2, 16, accent);

        int textX = iconX + 16 + 7;
        int available = n3 - (textX - n) - 24;

        if (height > CARD_HEIGHT) {
            BlacklistHud.text(drawContext, BlacklistHud.ellipsis(string, available, 12), textX, n2 + 8, 12, ColorUtil.fade(X, d));
            BlacklistHud.text(drawContext, BlacklistHud.ellipsis(string2, available, 10), textX, n2 + 30, 10, ColorUtil.fade(0xFFBBC6D7, d));
            return;
        }

        // A toggle reads "Module   Enabled"; anything else keeps its own wording.
        String primary = state ? string2 : string;
        String secondary = state ? string : string2;
        if (primary.isBlank()) {
            primary = secondary;
            secondary = "";
        }
        String shownPrimary = BlacklistHud.ellipsis(primary, available, 12.0);
        BlacklistHud.text(drawContext, shownPrimary, textX, (double)n2 + o, 12.0, ColorUtil.fade(X, d));

        int used = BlacklistHud.textWidth(shownPrimary, 12.0);
        if (!secondary.isBlank() && used + 8 < available) {
            int secondaryX = textX + used + 8;
            String shownSecondary = BlacklistHud.ellipsis(secondary, available - used - 8, 12.0);
            BlacklistHud.text(drawContext, shownSecondary, secondaryX, (double)n2 + o, 12.0,
                    state ? accent : ColorUtil.fade(Theme.accent, d));
            used = secondaryX - textX + BlacklistHud.textWidth(shownSecondary, 12.0);
        }

        // A small status dot at the right shows at a glance whether this turned on or off.
        if (state) {
            int dotX = n + n3 - 16;
            int dotY = n2 + CARD_HEIGHT / 2 - 2;
            Render2D.rounded(drawContext, dotX, dotY, 4.0f, 4.0f, 2.0f,
                    ColorUtil.fade(on ? Theme.accent : p, d));
        }
    }

    public static enum NotifType {

        INFO,
        WARNING,
        DANGER,
        SUCCESS;

    }

    private static final class Notification {
        final String title;
        final String message;
        final NotifType type;
        final long durationMs;
        long createdAt = System.nanoTime();
        boolean placed;
        final Animation enter = new Animation(0.0);
        final Animation exit = new Animation(0.0);
        final Animation slide = new Animation(0.0);

        Notification(String string, String string2, NotifType notifType, long l) {
            this.title = string == null ? "" : string;
            this.message = string2 == null ? "" : string2;
            this.type = notifType;
            this.durationMs = l;
        }

        long ageMs() {
            return (System.nanoTime() - this.createdAt) / 1000000L;
        }

        void expire() {
            this.createdAt = Math.min(this.createdAt, System.nanoTime() - this.durationMs * 1000000L);
        }
    }

    private static enum Toggle {

        NONE,
        ON,
        OFF;

    }
}


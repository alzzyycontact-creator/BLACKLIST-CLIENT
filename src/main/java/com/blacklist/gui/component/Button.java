/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.UiServices;
import com.blacklist.gui.component.Component;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;

public final class Button
extends Component {
    public String label;
    public boolean selected;
    public boolean moduleFixed;
    public boolean quiet;
    public boolean primary;
    public boolean danger;
    public boolean navigationMarker;
    public Boolean moduleActive;
    public Runnable toggleAction;
    public GuiSounds.Cue sound = GuiSounds.Cue.CLICK;
    public String subtitle = "";
    public String icon = "";
    public String badge = "";
    public boolean moduleRow;
    public boolean favoriteSpace;
    public boolean menuStyle;
    public boolean sidebarStyle;
    /**
     * Small count drawn in a disc at the far right of a sidebar row.
     *
     * <p>The owner wanted the number of switched-on modules readable from the rail
     * itself ("Visuals 〔2〕") instead of opening every page to find out. Negative
     * means "nothing to show" so the ordinary rows stay clean.
     */
    public int badgeCount = -1;
    /**
     * Real Minecraft item drawn in place of the glyph icon.
     *
     * <p>The owner asked for the Bots page to look like the Noble bot list, where
     * each bot carries the item it actually fights with rather than an abstract
     * outline. Null keeps the existing glyph behaviour.
     */
    public net.minecraft.item.ItemStack itemIcon;
    public boolean lineRow;
    public boolean configCard;
    public boolean configAction;
    public boolean outlined;
    public Object rowKey;
    public double menuOpacity = 1.0;
    public double labelOpacity = 1.0;
    public boolean revealLabel;
    private final Runnable C;
    private final Animation E = new Animation(0.0);
    private final Animation N = new Animation(0.0);
    private final Animation P = new Animation(0.0);
    private final Animation F = new Animation(0.0);
    private boolean K;
    private ModuleRowStyle L = ModuleRowStyle.at(0.0, 0.0, Theme.controlAccent(this.x));
    private long r;
    private long S;
    private float B;
    private float h;
    private float e;
    private static final int p = 8;
    private static final int R = 29;

    public ModuleRowStyle rowStyle() {
        return this.L;
    }

    public float lift() {
        return this.e;
    }

    public double hoverAmount(int n, int n2) {
        return UiServices.animateControl(this.E, this.contains(n, n2) || this.focused && this.keyboardFocus ? 1.0 : 0.0, 160);
    }

    public Button(String string, Runnable runnable) {
        this.label = string;
        this.C = runnable;
    }

    public static int configCardInset(int n) {
        return (n < 144 ? 18 : 34) + 14;
    }

    public int moduleTextWidth() {
        return Math.max(1, this.width - (this.favoriteSpace ? 82 : 54));
    }

    public int moduleToggleY() {
        return this.y + (this.height - 13) / 2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        if (!this.visible) {
            return;
        }
        double d = this.hoverAmount(n, n2);
        double d2 = UiServices.animateControl(this.N, this.selected && !this.navigationMarker ? 1.0 : 0.0, 180);
        double d3 = UiServices.animateControl(this.F, System.nanoTime() < this.r ? 1.0 : 0.0, 100);
        if (this.configAction) {
            int n3 = 0;
            int n4 = 0;
            int n5 = this.primary ? (this.danger ? -24915 : ModuleRowStyle.readableAccent(Theme.controlAccent(this.x), Theme.SOLID)) : (n4 = Theme.INPUT);
            if (!this.enabled) {
                d = 0.0;
            }
            int n6 = Theme.RADIUS_CONTROL;
            if (this.primary && Theme.workspaceStyle()) {
                GlassUi.glow(drawContext, this.x, this.y, this.width, this.height, n6, 5.0f, ColorUtil.alpha(n4, 0.18 + 0.14 * d));
            }
            if (this.primary || !Theme.workspaceStyle()) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n6, ColorUtil.mix(n4, Theme.HOVER, d * 0.15));
            } else {
                if (d > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n6, ColorUtil.alpha(Theme.TEXT, d * 0.045));
                }
                RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, n6, ColorUtil.fade(Theme.EDGE, 1.3 + d * 0.7), ColorUtil.fade(Theme.EDGE_LOW, 1.6 + d * 0.9));
            }
            int n7 = !this.enabled ? Theme.QUIET : (this.primary ? ModuleRowStyle.controlInk(n4) : (this.danger ? -24915 : (n3 = ColorUtil.mix(Theme.MUTED, Theme.TEXT, this.rowKey != null ? 0.7 + 0.3 * d : d))));
            if (!this.icon.isEmpty()) {
                UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + (this.width - 10) / 2, this.y + (this.height - 10) / 2, 10, n3);
            } else {
                FontManager.Role role = this.rowKey != null ? FontManager.Role.BODY : FontManager.Role.HELP;
                String string = FontManager.uiEllipsis(this.label, this.width - 8, role);
                int n8 = Theme.workspaceStyle() ? this.x + (this.width - FontManager.uiWidth(string, role)) / 2 : this.x + 4;
                FontManager.uiDraw(drawContext, string, n8, this.y + (this.height - role.height()) / 2, n3, role);
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n6);
            }
            return;
        }
        if (this.configCard) {
            int n9;
            int n10 = n9 = Theme.workspaceStyle() ? Theme.RADIUS_MODULE : 6;
            if (Theme.workspaceStyle()) {
                GlassUi.card(drawContext, this.x, this.y, this.width, this.height, n9, GlassUi.wash(ColorUtil.mix(Theme.PANEL, Theme.HOVER, d), 0.075 + 0.03 * d), 0.4 + 0.6 * d);
            } else {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n9, ColorUtil.mix(Theme.SOLID, Theme.HOVER, d * 0.35));
            }
            int n11 = Button.configCardInset(this.width);
            int n12 = n11 - 14;
            GlassUi.round(drawContext, this.x + 7, this.y + 7, n12, n12, 6, Theme.ELEVATED);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of((String)"minecraft", (String)"textures/misc/unknown_server.png"), this.x + 7, this.y + 7, 0.0f, 0.0f, n12, n12, 64, 64, 64, 64, UiOpacity.color(-1));
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, this.width - n11 - 7, FontManager.Role.MODULE), this.x + n11, this.y + 6, Theme.TEXT, FontManager.Role.MODULE);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.subtitle, this.width - n11 - 7, FontManager.Role.HELP), this.x + n11, this.y + 19, Theme.MUTED, FontManager.Role.HELP);
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n9);
            }
            return;
        }
        if (this.menuStyle) {
            this.m(drawContext, d, d3);
            return;
        }
        if (this.sidebarStyle) {
            this.z(drawContext, d, d2, d3);
            return;
        }
        if (this.moduleRow && this.lineRow) {
            this.p(drawContext, d, d2, d3);
            return;
        }
        if (!this.K && this.moduleActive != null) {
            this.P.reset(this.moduleActive != false ? 1.0 : 0.0);
            this.K = true;
        }
        double d4 = UiServices.animateControl(this.P, Boolean.TRUE.equals(this.moduleActive) ? 1.0 : 0.0, 180);
        drawContext.getMatrices().pushMatrix();
        try {
            int n13;
            if (this.moduleRow && Theme.workspaceStyle()) {
                int n14;
                this.L = ModuleRowStyle.at(d4, d, Theme.controlAccent(this.x));
                Theme.Look look = Theme.look();
                int n15 = this.L.accent();
                boolean bl = look.enabled().equals("Glow");
                boolean bl2 = bl || look.enabled().equals("Tint");
                int n16 = Theme.RADIUS_MODULE;
                this.e = look.hoverLift() ? (float)d : 0.0f;
                drawContext.getMatrices().translate(0.0f, -this.e);
                if (this.e > 0.01f && !look.card().equals("Flat")) {
                    RoundedUi.glow(drawContext, this.x, this.y, this.width, this.height, n16, 5.0f, ColorUtil.fade(Theme.SHADOW, 0.25 * (double)this.e), ColorUtil.fade(Theme.SHADOW, 0.6 * (double)this.e));
                }
                if (bl && d4 > 0.01) {
                    GlassUi.glow(drawContext, this.x, this.y, this.width, this.height, n16, 9.0f, ColorUtil.alpha(n15, 0.14 * d4));
                }
                switch (look.card()) {
                    case "Outline": {
                        if (!(d > 0.001)) break;
                        GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n16, ColorUtil.alpha(Theme.TEXT, 0.035 * d));
                        break;
                    }
                    case "Flat": {
                        GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n16, ColorUtil.fade(this.L.background(), 0.75));
                        break;
                    }
                    default: {
                        GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n16, this.L.background());
                    }
                }
                if (bl2 && d4 > 0.01) {
                    RoundedUi.horizontalGradient(drawContext, this.x, this.y, (float)this.width * 0.7f, this.height, n16, ColorUtil.alpha(n15, (bl ? 0.15 : 0.22) * d4), ColorUtil.alpha(n15, 0.0));
                }
                if (!look.card().equals("Flat")) {
                    double d5 = (look.card().equals("Outline") ? 0.85 : 0.55) + 0.25 * d;
                    n14 = ColorUtil.mix(ColorUtil.alpha(Theme.BORDER, d5), ColorUtil.alpha(n15, 0.55), bl2 ? 0.8 * d4 : 0.0);
                    RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, n16, n14, n14);
                }
                double d6 = (double)(System.nanoTime() - this.S) / 6.5E8;
                if (UiServices.controlMotion() && look.ripple() && d6 < 1.0) {
                    float f = 10.0f + (float)Animation.Ease.CUBIC_OUT.apply(d6) * (float)this.width * 0.9f;
                    RoundedUi.ripple(drawContext, this.x, this.y, this.width, this.height, n16, this.B, this.h, f, ColorUtil.alpha(n15, 0.22 * (1.0 - d6)));
                }
                if (d2 > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.alpha(Theme.TEXT, 0.045 * d2));
                    RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.alpha(this.L.accent(), 0.28 * d2), ColorUtil.alpha(this.L.accent(), 0.18 * d2));
                    GlassUi.contourLight(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.alpha(this.L.accent(), d2));
                }
                n14 = ColorUtil.mix(ColorUtil.mix(this.L.subtitle(), this.L.title(), 0.75 + 0.25 * d), this.L.title(), d4);
                if (look.enabled().equals("Text")) {
                    n14 = ColorUtil.mix(n14, n15, d4);
                }
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, this.moduleTextWidth(), FontManager.Role.MODULE), this.x + 12, this.y + this.height / 2 - 12, n14, FontManager.Role.MODULE);
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.subtitle, this.moduleTextWidth(), FontManager.Role.BODY), this.x + 12, this.y + this.height / 2 + 2, this.L.subtitle(), FontManager.Role.BODY);
                GlassUi.toggle(drawContext, this.x + this.width - 32, this.moduleToggleY(), d4, this.L.accent(), this.L.light());
            } else if (this.moduleRow) {
                this.L = ModuleRowStyle.at(d4, d, Theme.controlAccent(this.x));
                GlassUi.material(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.mix(this.L.background(), Theme.SELECTED, d2), 0.9 + d * 0.6);
                if (d2 > 0.001) {
                    RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.alpha(Theme.TEXT, 0.34 * d2), ColorUtil.alpha(Theme.TEXT, 0.26 * d2));
                }
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, this.moduleTextWidth(), FontManager.Role.MODULE), this.x + 12, this.y + this.height / 2 - 12, this.L.title(), FontManager.Role.MODULE);
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.subtitle, this.moduleTextWidth(), FontManager.Role.BODY), this.x + 12, this.y + this.height / 2 + 2, this.L.subtitle(), FontManager.Role.BODY);
                if (this.moduleFixed) {
                    UiIcons.draw(drawContext, UiIcons.named("star"), this.x + this.width - 27, this.y + (this.height - 11) / 2, 11, this.L.accent());
                } else {
                    GlassUi.toggle(drawContext, this.x + this.width - 32, this.moduleToggleY(), d4, this.L.accent(), this.L.light());
                }
            } else if (this.outlined) {
                if (d > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL, ColorUtil.alpha(Theme.TEXT, d * 0.045));
                }
                RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL, ColorUtil.fade(Theme.EDGE, 1.3 + d * 0.7), ColorUtil.fade(Theme.EDGE_LOW, 1.6 + d * 0.9));
                String string = FontManager.uiEllipsis(this.label, Math.max(1, this.width - 12));
                FontManager.uiDraw(drawContext, string, this.x + (this.width - FontManager.uiWidth(string)) / 2, this.y + (this.height - 9) / 2, this.enabled ? ColorUtil.mix(Theme.MUTED, Theme.TEXT, d) : Theme.QUIET);
            } else {
                int n17;
                if (this.quiet) {
                    double d7 = Math.max(d2, d * 0.6);
                    if (d7 > 0.001) {
                        GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL, ColorUtil.alpha(Theme.TEXT, 0.065 * d7));
                    }
                } else {
                    GlassUi.material(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CARD, ColorUtil.mix(Theme.PANEL, Theme.HOVER, Math.max(d2 * 0.65, d)), 0.9 + d * 0.6);
                }
                boolean hasItem = this.itemIcon != null && !this.itemIcon.isEmpty();
                int n18 = this.icon.isEmpty() && !hasItem ? 8 : 27;
                int n19 = Math.min(13, Math.max(1, this.height - 2));
                if (hasItem) {
                    int iconAt = this.label.isEmpty() ? this.x + (this.width - 16) / 2 : this.x + 7;
                    drawContext.drawItem(this.itemIcon, iconAt, this.y + (this.height - 16) / 2);
                } else if (!this.icon.isEmpty()) {
                    UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + (this.label.isEmpty() ? (this.width - n19) / 2 : 8), this.y + (this.height - n19) / 2, n19, this.selected ? Theme.TEXT : ColorUtil.mix(Theme.MUTED, Theme.TEXT, d));
                }
                if ((n17 = this.width - n18 - (this.moduleActive == null ? 8 : 34)) > 4 && this.labelOpacity > 0.001) {
                    if (this.revealLabel) {
                        drawContext.enableScissor(this.x + n18, this.y, this.x + this.width - 8, this.y + this.height);
                    }
                    try (UiOpacity uiOpacity = UiOpacity.push(this.labelOpacity);){
                        FontManager.uiDraw(drawContext, this.revealLabel ? this.label : FontManager.uiEllipsis(this.label, n17), this.x + n18, this.y + (this.subtitle.isEmpty() ? (this.height - 9) / 2 : 4), this.enabled ? (this.danger ? -24915 : (this.primary ? Theme.controlAccent(this.x) : (this.navigationMarker && !this.selected ? ColorUtil.mix(Theme.MUTED, Theme.TEXT, d) : Theme.TEXT))) : Theme.MUTED);
                    }
                    finally {
                        if (this.revealLabel) {
                            drawContext.disableScissor();
                        }
                    }
                }
                if (!this.subtitle.isEmpty()) {
                    // keep the subtitle under the label, clear of an item icon on the left
                    int subtitleAt = hasItem ? this.x + 27 : this.x + 8;
                    FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.subtitle, this.width - 42), subtitleAt, this.y + 16, Theme.MUTED);
                }
                if (this.moduleActive != null) {
                    GlassUi.toggle(drawContext, this.x + this.width - 32, this.y + (this.height - 12) / 2, d4);
                }
            }
            int n20 = n13 = this.moduleRow ? Theme.RADIUS_MODULE : Theme.RADIUS_CONTROL;
            if (d3 > 0.001) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n13, ColorUtil.alpha(Theme.TEXT, d3 * 0.07));
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n13);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public static int sidebarLabelRoom(int n) {
        return Math.max(1, n - 29 - 6);
    }

    /**
     * Disc with the active-module count, drawn at the right edge of a sidebar row.
     *
     * <p>A filled accent disc rather than a plain number: the rail is dense, and a
     * shaped mark separates the count from the label at a glance.
     */
    private void drawBadge(DrawContext drawContext, int accent, double hover, double selected) {
        String text = String.valueOf(this.badgeCount);
        FontManager.Role role = FontManager.Role.HELP;
        int textWidth = FontManager.uiWidth(text, role);
        int diameter = Math.max(13, textWidth + 8);
        int cx = this.x + this.width - diameter - 7;
        int cy = this.y + (this.height - diameter) / 2;
        double lit = Math.max(Math.max(hover, selected), 0.0);
        int fill = ColorUtil.mix(ColorUtil.alpha(accent, 0.18 + 0.22 * lit), ColorUtil.alpha(accent, 0.42 + 0.30 * lit), lit);
        if (diameter % 2 == 0) {
            ++diameter;
        }
        GlassUi.round(drawContext, cx, cy, diameter, diameter, diameter / 2, fill);
        int ink = ColorUtil.mix(ColorUtil.mix(Theme.MUTED, accent, 0.55 + 0.35 * lit), Theme.TEXT, 0.25 * lit);
        FontManager.uiDraw(drawContext, text, cx + (diameter - textWidth) / 2, cy + (diameter - role.height()) / 2, ink, role);
    }

    private void z(DrawContext drawContext, double d, double d2, double d3) {
        int n = Theme.RADIUS_PANEL;
        double d4 = Math.max(d, d3) * (1.0 - d2);
        if (d4 > 0.001) {
            Render2D.rounded(drawContext, this.x, this.y, this.width, this.height, n, ColorUtil.alpha(Theme.TEXT, 0.045 * d4));
        }
        int n2 = ColorUtil.mix(Theme.MUTED, Theme.TEXT, 0.45);
        int n3 = ColorUtil.mix(ColorUtil.mix(n2, Theme.TEXT, d * 0.85), Theme.TEXT, d2);
        int n4 = Math.min(12, this.height - 2);
        int n5 = Theme.focusAccent(this.x, Theme.SOLID);
        if (ModuleRowStyle.controlInk(Theme.SOLID) == -1) {
            n5 = ColorUtil.mix(n5, -1, 0.12);
        }
        if (!this.icon.isEmpty()) {
            UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + 8, this.y + (this.height - n4) / 2, n4, ColorUtil.mix(ColorUtil.mix(Theme.MUTED, Theme.TEXT, d * 0.7), n5, d2));
        }
        FontManager.Role role = FontManager.Role.NAVIGATION;
        int room = Button.sidebarLabelRoom(this.width);
        if (this.badgeCount > 0) {
            String count = String.valueOf(this.badgeCount);
            int digits = FontManager.uiWidth(count, FontManager.Role.HELP);
            // keep clear of the disc: a little padding plus its diameter
            room -= digits + 16;
        }
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, room), this.x + 29, this.y + (this.height - role.height()) / 2, n3, role);
        if (this.badgeCount > 0) {
            drawBadge(drawContext, n5, d, d2);
        }
        if (this.focused && this.keyboardFocus) {
            GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void p(DrawContext drawContext, double d, double d2, double d3) {
        if (!this.K && this.moduleActive != null) {
            this.P.reset(this.moduleActive != false ? 1.0 : 0.0);
            this.K = true;
        }
        double d4 = UiServices.animateControl(this.P, Boolean.TRUE.equals(this.moduleActive) ? 1.0 : 0.0, 180);
        this.L = ModuleRowStyle.at(d4, d, Theme.controlAccent(this.x));
        Theme.Look look = Theme.look();
        int n = Theme.RADIUS_MODULE;
        boolean bl = look.enabled().equals("None");
        double d5 = bl ? 0.0 : d4;
        drawContext.getMatrices().pushMatrix();
        try {
            int n2;
            int n3;
            this.e = look.hoverLift() ? (float)(d * 0.8) : 0.0f;
            drawContext.getMatrices().translate(0.0f, -this.e);
            double d6 = Math.max(d5, d * 0.55);
            if (d6 > 0.001) {
                switch (look.card()) {
                    case "Outline": {
                        if (d > 0.001) {
                            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n, GlassUi.cardFill(0.35 * d));
                        }
                        RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, n, ColorUtil.alpha(Theme.TEXT, 0.16 * d6), ColorUtil.alpha(Theme.TEXT, 0.2 * d6));
                        break;
                    }
                    case "Flat": {
                        GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n, GlassUi.cardFill(d6));
                        break;
                    }
                    default: {
                        GlassUi.raisedCard(drawContext, this.x, this.y, this.width, this.height, n, GlassUi.cardFill(d6), d5 + 0.5 * (double)this.e);
                    }
                }
            }
            int n4 = Theme.onColor(this.x, Theme.PANEL);
            if (look.enabled().equals("Tint") && d4 > 0.01) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n, ColorUtil.alpha(n4, 0.09 * d4));
            }
            if (look.enabled().equals("Glow") && d4 > 0.01 && Theme.accentPresence() > 0.6) {
                GlassUi.glow(drawContext, this.x, this.y, this.width, this.height, n, 6.0f, ColorUtil.alpha(n4, 0.12 * d4));
            }
            double d7 = (double)(System.nanoTime() - this.S) / 6.5E8;
            if (UiServices.controlMotion() && look.ripple() && d7 < 1.0) {
                float f = 10.0f + (float)Animation.Ease.CUBIC_OUT.apply(d7) * (float)this.width * 0.9f;
                RoundedUi.ripple(drawContext, this.x, this.y, this.width, this.height, n, this.B, this.h, f, ColorUtil.alpha(Theme.TEXT, 0.08 * (1.0 - d7)));
            }
            int n5 = ColorUtil.mix(ColorUtil.mix(Theme.MUTED, Theme.TEXT, 0.72 + 0.28 * d), Theme.TEXT, d4);
            if (look.enabled().equals("Text")) {
                n5 = ColorUtil.mix(n5, n4, d4);
            }
            FontManager.Role role = FontManager.Role.MODULE;
            int n6 = this.favoriteSpace ? this.x + 26 : this.x + 12;
            int n7 = this.y + (this.height - role.height()) / 2 + 1;
            int n8 = Math.max(1, this.x + this.width - 54 - n6);
            String string = FontManager.uiEllipsis(this.label, n8, role);
            FontManager.uiDraw(drawContext, string, n6, n7, n5, role);
            if (!this.subtitle.isEmpty() && (n3 = this.x + this.width - 54 - (n2 = n6 + FontManager.uiWidth(string, role) + 6)) > 24) {
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.subtitle, n3, FontManager.Role.HELP), n2, this.y + (this.height - FontManager.Role.HELP.height()) / 2 + 1, Theme.QUIET, FontManager.Role.HELP);
            }
            n2 = this.x + this.width - 47;
            n3 = this.y + (this.height - 9) / 2;
            if (d2 > 0.001) {
                RoundedUi.round(drawContext, n2 - 4, (float)this.y + (float)(this.height - 17) / 2.0f, 17.0f, 17.0f, 8.5f, GlassUi.darkGlass() ? ColorUtil.alpha(Theme.TEXT, (0.07 + 0.03 * d) * d2) : ColorUtil.fade(GlassUi.restFill(Theme.PANEL, d), d2));
            }
            UiIcons.draw(drawContext, UiIcons.named("chevron-right"), n2, n3, 9, ColorUtil.mix(ColorUtil.mix(Theme.QUIET, Theme.TEXT, d * 0.6), Theme.TEXT, d2));
            if (this.moduleFixed) {
                UiIcons.draw(drawContext, UiIcons.named("star"), this.x + this.width - 27, this.y + (this.height - 11) / 2, 11, this.L.accent());
            } else {
                GlassUi.pillToggle(drawContext, this.x + this.width - 32, this.moduleToggleY(), d4, Theme.PANEL);
            }
            if (d3 > 0.001) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n, ColorUtil.alpha(Theme.TEXT, d3 * 0.05));
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void m(DrawContext drawContext, double d, double d2) {
        drawContext.getMatrices().pushMatrix();
        try {
            int n;
            drawContext.getMatrices().translate((float)this.x + (float)this.width / 2.0f, (float)this.y + (float)this.height / 2.0f);
            float f = (float)(1.0 + 0.018 * d - 0.025 * d2);
            drawContext.getMatrices().scale(f, f);
            drawContext.getMatrices().translate((float)(-this.x) - (float)this.width / 2.0f, (float)(-this.y) - (float)this.height / 2.0f);
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, 2, ColorUtil.fade(ColorUtil.mix(-2144326101, -1337177788, d), this.menuOpacity));
            int n2 = ColorUtil.fade(this.enabled ? -1711656 : -6711922, this.menuOpacity);
            int n3 = n = this.icon.isEmpty() ? 7 : 22;
            if (!this.icon.isEmpty()) {
                UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + 6, this.y + (this.height - 10) / 2, 10, n2);
            }
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, this.width - n - 6), this.x + n + (int)Math.round(d * 2.0), this.y + (this.height - 9) / 2, n2);
            if (this.focused && this.keyboardFocus) {
                GlassUi.border(drawContext, this.x, this.y, this.width, this.height, ColorUtil.fade(-1711656, this.menuOpacity));
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (this.enabled && n == 0 && this.contains(d, d2)) {
            this.r = System.nanoTime() + 110000000L;
            if (this.moduleRow) {
                this.S = System.nanoTime();
                this.B = (float)d;
                this.h = (float)d2;
            }
            GuiSounds.play(this.sound);
            if (this.toggleAction != null && d >= (double)(this.x + this.width - 38)) {
                this.toggleAction.run();
            } else {
                this.C.run();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean key(int n) {
        if (this.visible && this.focused && this.enabled && (n == 257 || n == 32)) {
            this.r = System.nanoTime() + 110000000L;
            GuiSounds.play(this.sound);
            if (this.moduleRow && n == 32 && this.toggleAction != null) {
                this.toggleAction.run();
            } else {
                this.C.run();
            }
            return true;
        }
        return false;
    }
}


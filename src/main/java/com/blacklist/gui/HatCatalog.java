/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.HatCatalogSlot;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.WorkspaceView;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.menu.PlayerAvatar;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

final class HatCatalog {
    static final String HINT = "Click a hat to wear it. You can wear several at once.";
    private static final int Q = 104;
    private static final int W = 156;
    private static final int F = 236;
    private static final float M = -24.0f;
    private static final float N = 0.9f;
    final Host host;
    final Module module;
    final Preview preview = new Preview();
    private final List<Card> g = new ArrayList<Card>();
    private static final PlayerAvatar S = new PlayerAvatar();
    private final Runnable w;
    private String j;

    /** Wearable-host adapter: the China Hat module (many toggles) or Player Model (one hat at a time). */
    interface Host {
        Module hostModule();
        List<String> styles();
        String displayName(String name);
        String description(String name);
        boolean worn(String name);
        void toggle(String name);
        ChinaHat.Preview preview(String name);
        List<ChinaHat.Preview> selection();
        List<Setting<?>> focusSettings(String name);
        List<Setting<?>> wearerSettings();
        boolean enabled();
        String hint();
        String offHint();
    }

    static final class ChinaHatHost implements Host {
        private final ChinaHat chinaHat;
        ChinaHatHost(ChinaHat chinaHat) { this.chinaHat = chinaHat; }
        public Module hostModule() { return this.chinaHat; }
        public List<String> styles() { return this.chinaHat.styleSettings().stream().map(Setting::getName).toList(); }
        private Setting<?> byName(String name) {
            return this.chinaHat.styleSettings().stream().filter(s -> s.getName().equals(name)).findFirst().orElse(null);
        }
        public String displayName(String name) { Setting<?> s = this.byName(name); return s == null ? name : s.getDisplayName(); }
        public String description(String name) { Setting<?> s = this.byName(name); return s == null ? name : s.getDescription(); }
        public boolean worn(String name) { Setting<?> s = this.byName(name); return s != null && Boolean.TRUE.equals(s.getValue()); }
        public void toggle(String name) { Setting<?> s = this.byName(name); if (s instanceof BooleanSetting b) b.toggle(); }
        public ChinaHat.Preview preview(String name) { Setting<?> s = this.byName(name); return s == null ? null : this.chinaHat.preview(s); }
        public List<ChinaHat.Preview> selection() { return this.chinaHat.selection(); }
        public List<Setting<?>> focusSettings(String name) { Setting<?> s = this.byName(name); return s == null ? List.of() : this.chinaHat.settingsOf(s); }
        public List<Setting<?>> wearerSettings() { return this.chinaHat.wearerSettings(); }
        public boolean enabled() { return this.chinaHat.isEnabled(); }
        public String hint() { return HINT; }
        public String offHint() { return "Hats is off. Turn it on to wear your hats in game."; }
    }

    static final class PlayerModelHost implements Host {
        private final PlayerModel playerModel;
        PlayerModelHost(PlayerModel playerModel) { this.playerModel = playerModel; }
        public Module hostModule() { return this.playerModel; }
        public List<String> styles() {
            return List.of("Cone", "Crown", "Halo", "Horns", "Poisoned Horns", "Frozen Horns", "Headband", "Ninja Headband", "Flame Headband", "Rainbow Headband");
        }
        public String displayName(String name) { return name; }
        public String description(String name) { return "Wear the " + name.toLowerCase(java.util.Locale.ROOT) + " on your character"; }
        public boolean worn(String name) { return name.equals(this.playerModel.selectedHat()); }
        public void toggle(String name) {
            if (this.worn(name)) {
                this.playerModel.setHat("None");
            } else {
                this.playerModel.setHat(name);
                if (!this.playerModel.isEnabled()) {
                    this.playerModel.setEnabled(true);
                }
            }
        }
        public ChinaHat.Preview preview(String name) { return this.playerModel.previewForHat(name); }
        public List<ChinaHat.Preview> selection() {
            ChinaHat.Preview p = this.playerModel.hatPreview();
            return p == null ? List.of() : List.of(p);
        }
        public List<Setting<?>> focusSettings(String name) { return List.of(); }
        public List<Setting<?>> wearerSettings() { return List.of(); }
        public boolean enabled() { return this.playerModel.isEnabled(); }
        public String hint() { return "Click a hat to put it on your character."; }
        public String offHint() { return "Player Model is off. Click a hat to turn it on."; }
    }

    static boolean supports(Module module) {
        return module instanceof ChinaHat || module instanceof PlayerModel;
    }

    static HatCatalog create(Module module, Runnable runnable) {
        if (module instanceof ChinaHat chinaHat) {
            return new HatCatalog(new ChinaHatHost(chinaHat), runnable);
        }
        if (module instanceof PlayerModel playerModel) {
            return new HatCatalog(new PlayerModelHost(playerModel), runnable);
        }
        return null;
    }
    private float R = -24.0f;
    private boolean h;
    private int X = -1;
    private boolean Z;

    HatCatalog(Host host, Runnable runnable) {
        this.host = host;
        this.module = host.hostModule();
        this.w = runnable;
        for (String name : host.styles()) {
            this.g.add(new Card(name));
        }
        this.j = host.styles().stream().filter(host::worn).findFirst().orElse(host.styles().getFirst());
    }

    List<Card> cards() {
        return this.g;
    }

    String focus() {
        return this.j;
    }

    static int paneWidth(int n) {
        int n2 = Math.clamp((long)Math.round((float)n * 0.3f), 104, 156);
        return n - n2 - 10 >= 236 ? n2 : 0;
    }

    private void X(String name) {
        if (name.equals(this.j)) {
            return;
        }
        this.j = name;
        BlacklistLog.debug("Hats", "Catalog shows {}", name);
        this.w.run();
    }

    private void O(String name) {
        this.host.toggle(name);
        boolean worn = this.host.worn(name);
        GuiSounds.play(worn ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
        BlacklistLog.debug("Hats", "{} {} from the catalog", name, worn ? "worn" : "taken off");
    }

    void renderPicture(DrawContext drawContext, int n, int n2, int n3, int n4) {
        int n5;
        if (UiOpacity.current() < 0.6) {
            return;
        }
        ArrayList<HatCatalogSlot> arrayList = new ArrayList<HatCatalogSlot>(this.g.size());
        for (n5 = 0; n5 < this.g.size(); ++n5) {
            Card card = this.g.get(n5);
            if (!card.visible || card.y + card.height <= n2 || card.y >= n4) continue;
            arrayList.add(new HatCatalogSlot(n5, card.x + 4, card.y + 4, card.width - 8, card.thumbnailHeight(), card.lift(), this.host.preview(card.style)));
        }
        n5 = MenuServices.drawHatCatalog(drawContext, n, n2, n3, n4, this.preview.x, this.preview.y, this.preview.width, this.preview.height, this.R, this.preview.visible ? this.host.selection() : List.of(), arrayList) ? 1 : 0;
        if (n5 == 0 && !this.h) {
            this.h = true;
            BlacklistLog.warn("Hats", "Catalog picture unavailable; showing the account face and hat names", new Object[0]);
        }
        if (n5 == 0 && this.preview.visible) {
            int n6 = Math.min(48, this.preview.width / 2);
            S.draw(drawContext, this.preview.x + (this.preview.width - n6) / 2, this.preview.y + this.preview.height / 3, n6);
        }
    }

    private boolean B(int n) {
        if (n != this.X) {
            this.X = n;
            this.Z = this.g.stream().allMatch(card -> FontManager.uiWidth(this.host.displayName(card.style), FontManager.Role.MODULE) <= n);
        }
        return this.Z;
    }

    final class Preview
    extends Component {
        private double U;
        private boolean B;

        Preview() {
            this.height = 0;
        }

        void place(int n, int n2, int n3, int n4) {
            this.bounds(n, n2, n3);
            this.height = n4;
            this.visible = n3 > 0 && n4 > 0;
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            if (!this.visible) {
                return;
            }
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ModuleRowStyle.at(0.0, 0.0, Theme.controlAccent(this.x)).background());
            RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE, ColorUtil.alpha(Theme.BORDER, 0.55), ColorUtil.alpha(Theme.BORDER, 0.55));
            FontManager.Role role = FontManager.Role.HELP;
            String string = FontManager.uiEllipsis("Drag to turn", Math.max(1, this.width - 12), role);
            FontManager.uiDraw(drawContext, string, this.x + (this.width - FontManager.uiWidth(string, role)) / 2, this.y + this.height - 8 - role.height(), Theme.QUIET, role);
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_MODULE);
            }
        }

        @Override
        public boolean click(double d, double d2, int n) {
            if (n != 0 || !this.contains(d, d2)) {
                return false;
            }
            this.B = true;
            this.U = d;
            return true;
        }

        @Override
        public void drag(double d, double d2) {
            if (!this.B) {
                return;
            }
            HatCatalog.this.R = (float)(((double)HatCatalog.this.R + (d - this.U) * (double)0.9f) % 360.0);
            this.U = d;
        }

        @Override
        public void release() {
            this.B = false;
        }

        @Override
        public boolean key(int n) {
            if (!this.focused || n != 262 && n != 263) {
                return false;
            }
            HatCatalog.this.R = (HatCatalog.this.R + (float)(n == 262 ? 15 : -15)) % 360.0f;
            return true;
        }
    }

    final class Card
    extends Component
    implements WorkspaceView.Tile {
        private static final int u = 24;
        private static final int s = 80;
        private static final int F = 3;
        final String style;
        private final Animation n = new Animation(0.0);
        private final Animation e = new Animation(0.0);
        private final Animation j = new Animation(0.0);
        private final Animation o = new Animation(0.0);
        private boolean d;
        private long Z;
        private float H;

        Card(String name) {
            this.style = name;
            this.height = 90;
        }

        float lift() {
            return this.H;
        }

        int thumbnailHeight() {
            return Math.max(1, this.height - 24 - 4);
        }

        @Override
        public int tileColumns(int n) {
            return Math.clamp((long)((n + 6) / 86), 1, 3);
        }

        @Override
        public int tileHeight(int n) {
            return Math.round((float)n * 0.66f) + 24;
        }

        private boolean k(double d, double d2) {
            return d >= (double)(this.x + this.width - 36) && d2 >= (double)(this.y + this.height - 24);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            if (!this.visible) {
                return;
            }
            if (!this.d) {
                this.e.reset(HatCatalog.this.host.worn(this.style) ? 1.0 : 0.0);
                this.j.reset(this.style.equals(HatCatalog.this.j) ? 1.0 : 0.0);
                this.d = true;
            }
            double d = this.n.to(this.contains(n, n2) || this.focused && this.keyboardFocus ? 1.0 : 0.0, 160);
            double d2 = this.e.to(HatCatalog.this.host.worn(this.style) ? 1.0 : 0.0, 180);
            double d3 = this.j.to(this.style == HatCatalog.this.j ? 1.0 : 0.0, 180);
            double d4 = this.o.to(System.nanoTime() < this.Z ? 1.0 : 0.0, 100);
            Theme.Look look = Theme.look();
            ModuleRowStyle moduleRowStyle = ModuleRowStyle.at(d2, d, Theme.controlAccent(this.x));
            int n3 = moduleRowStyle.accent();
            int n4 = Theme.RADIUS_MODULE;
            boolean bl = look.enabled().equals("Glow");
            boolean bl2 = bl || look.enabled().equals("Tint");
            this.H = look.hoverLift() ? (float)d : 0.0f;
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate(0.0f, -this.H);
                if (bl && d2 > 0.01) {
                    GlassUi.glow(drawContext, this.x, this.y, this.width, this.height, n4, 9.0f, ColorUtil.alpha(n3, 0.14 * d2));
                }
                if (d > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n4, ColorUtil.alpha(Theme.TEXT, 0.035 * d));
                }
                if (bl2 && d2 > 0.01) {
                    RoundedUi.horizontalGradient(drawContext, this.x, this.y, (float)this.width * 0.7f, this.height, n4, ColorUtil.alpha(n3, (bl ? 0.15 : 0.22) * d2), ColorUtil.alpha(n3, 0.0));
                }
                if (!look.card().equals("Flat")) {
                    double d5 = (look.card().equals("Outline") ? 0.85 : 0.55) + 0.25 * d;
                    int n5 = ColorUtil.mix(ColorUtil.alpha(Theme.BORDER, d5), ColorUtil.alpha(n3, 0.55), bl2 ? 0.8 * d2 : 0.0);
                    RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, n4, n5, n5);
                }
                if (d3 > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n4, ColorUtil.alpha(Theme.TEXT, 0.045 * d3));
                    RoundedUi.rim(drawContext, this.x, this.y, this.width, this.height, n4, ColorUtil.alpha(n3, 0.28 * d3), ColorUtil.alpha(n3, 0.18 * d3));
                    GlassUi.contourLight(drawContext, this.x, this.y, this.width, this.height, n4, ColorUtil.alpha(n3, d3));
                }
                int n6 = this.y + this.height - 24;
                int n7 = ColorUtil.mix(ColorUtil.mix(moduleRowStyle.subtitle(), moduleRowStyle.title(), 0.75 + 0.25 * d), moduleRowStyle.title(), d2);
                if (look.enabled().equals("Text")) {
                    n7 = ColorUtil.mix(n7, n3, d2);
                }
                Card.z(drawContext, HatCatalog.this.host.displayName(this.style), this.x + 8, n6, Math.max(1, this.width - 8 - 34), n7, HatCatalog.this.B(Math.max(1, this.width - 8 - 34)));
                GlassUi.toggle(drawContext, this.x + this.width - 30, n6 + 5, d2, n3, moduleRowStyle.light());
                if (d4 > 0.001) {
                    GlassUi.round(drawContext, this.x, this.y, this.width, this.height, n4, ColorUtil.alpha(Theme.TEXT, d4 * 0.07));
                }
                if (this.focused && this.keyboardFocus) {
                    GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, n4);
                }
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }

        private static void z(DrawContext drawContext, String string2, int n, int n2, int n3, int n4, boolean bl) {
            FontManager.Role role = FontManager.Role.MODULE;
            if (bl) {
                FontManager.uiDraw(drawContext, string2, n, n2 + (24 - role.height()) / 2, n4, role);
                return;
            }
            FontManager.Role role2 = FontManager.Role.BODY;
            ArrayList<String> arrayList = new ArrayList<String>();
            for (String string3 : WorkspaceView.wrap(string2, n3, string -> FontManager.uiWidth(string.strip(), role2))) {
                arrayList.add(string3.strip());
            }
            if (arrayList.size() > 2) {
                arrayList = new ArrayList<String>(List.of((String)arrayList.get(0), String.join((CharSequence)" ", arrayList.subList(1, arrayList.size()))));
            }
            int n5 = role2.height() + 1;
            int n6 = n2 + (24 - arrayList.size() * n5) / 2 + 1;
            for (String string4 : arrayList) {
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string4, n3, role2), n, n6, n4, role2);
                n6 += n5;
            }
        }

        @Override
        public boolean click(double d, double d2, int n) {
            if (n != 0 || !this.contains(d, d2)) {
                return false;
            }
            this.Z = System.nanoTime() + 110000000L;
            if (this.k(d, d2)) {
                HatCatalog.this.O(this.style);
            } else {
                this.O();
            }
            return true;
        }

        @Override
        public boolean key(int n) {
            if (!this.focused || !this.visible) {
                return false;
            }
            if (n == 32) {
                this.Z = System.nanoTime() + 110000000L;
                HatCatalog.this.O(this.style);
                return true;
            }
            if (n == 257) {
                this.Z = System.nanoTime() + 110000000L;
                this.O();
                return true;
            }
            return false;
        }

        private void O() {
            if (!HatCatalog.this.host.worn(this.style)) {
                HatCatalog.this.O(this.style);
            } else {
                GuiSounds.play(GuiSounds.Cue.CLICK);
            }
            HatCatalog.this.X(this.style);
        }
    }
}


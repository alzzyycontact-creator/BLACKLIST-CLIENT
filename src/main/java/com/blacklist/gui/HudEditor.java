/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.config.UiState;
import com.blacklist.gui.HudChatPanel;
import com.blacklist.gui.HudMoveMotion;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.HudText;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudEditor {
    private final BooleanSupplier h;
    private final Consumer<HudOverlay.Element> X;
    private final Runnable F;
    private HudOverlay.Element s;
    private HudOverlay.Element H;
    private HudPlacement.Grab V;
    private HudPlacement.Resize r;
    private UiState.Position l;
    private UiState.HudStyle S;
    private HudPlacement.Bounds K;
    private int R = -1;
    private int d = -1;
    private long y = UiState.hudRevision;
    private boolean j;
    private boolean m;
    private double u;
    private double W;
    private String z = "";
    private boolean G;
    private final HudChatPanel q = new HudChatPanel(() -> {
        this.j = true;
    }, this::R);
    private final HudMoveMotion L = new HudMoveMotion();
    private double M;
    private double x;
    private boolean C;
    private long U;
    private boolean f;
    private Predicate<HudOverlay.Element> P = element -> false;
    private int A;
    private int Z;
    private int T = -1;

    public HudEditor() {
        this(HudServices::saveProfile, HudServices::openAppearance, () -> MinecraftClient.getInstance().inGameHud.getChatHud().addMessage((Text)Text.literal((String)"HUD save failed. Right-click an overlay and choose Retry save. See the client log.")));
        this.G = true;
        this.P = element -> HudServices.locked(element.id);
    }

    public HudEditor(BooleanSupplier booleanSupplier, Consumer<HudOverlay.Element> consumer, Runnable runnable) {
        this.h = booleanSupplier;
        this.X = consumer;
        this.F = runnable;
    }

    public void workspace(Predicate<HudOverlay.Element> predicate) {
        this.f = true;
        this.P = Objects.requireNonNull(predicate);
    }

    public void select(HudOverlay.Element element) {
        if (this.gesturing()) {
            this.t();
        }
        this.s = element;
        this.K = null;
    }

    public int guideX() {
        return this.R;
    }

    public int guideY() {
        return this.d;
    }

    public HudOverlay.Element selected() {
        return this.s;
    }

    public void dismissMenu() {
        this.K = null;
        this.q.close();
    }

    public boolean gesturing() {
        return this.H != null;
    }

    public boolean claims(double d, double d2, int n, int n2, List<HudOverlay.Rendered> list) {
        if (this.gesturing() || this.K != null && this.K.contains(d, d2, 0)) {
            return true;
        }
        if (this.G && this.q.open() && this.q.bounds().contains(d, d2, 0)) {
            return true;
        }
        List<HudOverlay.Rendered> list2 = list.stream().filter(rendered -> this.f || !rendered.element().hidden()).toList();
        if (list2.stream().anyMatch(rendered -> rendered.bounds().contains(d, d2, 0))) {
            return true;
        }
        return this.G && HudOverlay.editable().stream().filter(element -> !this.P.test((HudOverlay.Element)element) && !HudOverlay.docked(element)).anyMatch(element -> HudOverlay.selectionBounds(list2, element).map(bounds -> HudPlacement.handle(bounds, n, n2).contains(d, d2, 0)).orElse(false));
    }

    public boolean click(double d, double d2, int n, int n2, int n3, List<HudOverlay.Rendered> list, boolean bl) {
        HudOverlay.Element element3;
        if (this.gesturing()) {
            return true;
        }
        if (bl) {
            this.K = null;
            return false;
        }
        if (this.G && this.q.click(d, d2, n, n2, n3)) {
            return true;
        }
        if (this.K != null && this.K.contains(d, d2, 0) && n == 0) {
            int n4 = (int)(d2 - (double)this.K.y()) / 20;
            this.K = null;
            switch (n4) {
                case 0: {
                    this.s.hide(true);
                    this.j = true;
                    this.R();
                    this.s = null;
                    break;
                }
                case 1: {
                    this.R();
                    this.X.accept(this.s);
                    break;
                }
                case 2: {
                    this.s.resetPlacement();
                    this.j = true;
                    this.R();
                    break;
                }
                case 3: {
                    this.R();
                }
            }
            return true;
        }
        this.K = null;
        if (n != 0 && n != 1) {
            return false;
        }
        List<HudOverlay.Rendered> list2 = list.stream().filter(rendered -> this.f || !rendered.element().hidden()).toList();
        Optional<HudPlacement.Bounds> optional = HudOverlay.selectionBounds(list2, this.s);
        HudOverlay.Element element4 = element3 = this.G && n == 0 ? (HudOverlay.Element)HudOverlay.editable().stream().filter(element -> !this.P.test((HudOverlay.Element)element) && !HudOverlay.docked(element)).filter(element -> HudOverlay.selectionBounds(list2, element).map(bounds -> HudPlacement.handle(bounds, n2, n3).contains(d, d2, 0)).orElse(false)).reduce((element, element2) -> element2).orElse(null) : null;
        if (element3 != null) {
            this.s = element3;
            optional = HudOverlay.selectionBounds(list2, this.s);
        }
        if (n == 0 && this.s != null && !this.P.test(this.s) && !HudOverlay.docked(this.s) && optional.isPresent() && HudPlacement.handle(optional.get(), n2, n3).contains(d, d2, 0)) {
            this.B(this.s);
            this.A = this.s.x(n2);
            this.Z = this.s.y(n3);
            HudPlacement.Bounds bounds = optional.get();
            this.r = new HudPlacement.Resize(bounds, d, d2, this.s.scale());
            this.u = (double)(bounds.x() - this.s.x(n2)) / this.s.scale();
            this.W = (double)(bounds.y() - this.s.y(n3)) / this.s.scale();
            return true;
        }
        HudOverlay.Rendered rendered2 = HudPlacement.topmost(list2, rendered -> true, HudOverlay.Rendered::bounds, d, d2);
        if (rendered2 == null) {
            this.s = null;
            if (this.G && n == 1) {
                this.q.elements((int)d, (int)d2, n2, n3);
                return true;
            }
            return false;
        }
        this.s = rendered2.element();
        BlacklistLog.debug("HUD editor", "Selected {} in {}", this.s.id, this.f ? "workspace" : "chat");
        if (n == 1) {
            if (this.G) {
                this.q.settings(this.s, (int)d, (int)d2, n2, n3);
                return true;
            }
            int n5 = this.z.isEmpty() ? 60 : 80;
            this.K = new HudPlacement.Bounds(HudPlacement.clamp((int)d, 142, n2), HudPlacement.clamp((int)d2, n5, n3), Math.min(142, n2), Math.min(n5, n3));
        } else {
            if (this.P.test(this.s)) {
                return true;
            }
            this.B(this.s);
            if (HudOverlay.docked(this.s)) {
                this.s.move(rendered2.bounds().x(), rendered2.bounds().y(), n2, n3);
                this.s.dock(null);
                HudOverlay.dockCandidate(this.s);
                BlacklistLog.debug("HUD editor", "Lifted {} out of {}", this.s.id, HudOverlay.dockHost(this.s.id));
            }
            this.A = this.s.x(n2);
            this.Z = this.s.y(n3);
            this.V = new HudPlacement.Grab(d - (double)this.s.x(n2), d2 - (double)this.s.y(n3));
            this.L.begin(this.s.x(n2), this.s.y(n3));
            this.M = d;
            this.x = d2;
            this.C = false;
            this.U = System.nanoTime();
        }
        return true;
    }

    private void B(HudOverlay.Element element) {
        this.H = element;
        this.T = -1;
        this.l = UiState.positions.get(element.id);
        this.S = UiState.hudStyles.get(element.id);
    }

    public boolean drag(double d, double d2, int n, int n2, int n3, boolean bl) {
        return this.drag(d, d2, n, n2, n3, bl, false);
    }

    public boolean drag(double d, double d2, int n, int n2, int n3, boolean bl, boolean bl2) {
        if (this.G && n == 0 && this.q.drag(d, d2, n2, n3)) {
            return true;
        }
        if (!this.gesturing() || n != 0) {
            return false;
        }
        if (this.r != null) {
            this.H.resize(this.G ? HudMoveMotion.resize(this.r, d, d2) : this.r.scale(d, d2));
            this.H.move((int)Math.round((double)this.r.bounds().x() - this.u * this.H.scale()), (int)Math.round((double)this.r.bounds().y() - this.W * this.H.scale()), n2, n3);
        } else {
            if (this.G) {
                this.M = d;
                this.x = d2;
                this.C = bl;
                return true;
            }
            HudPlacement.Placement placement = this.V.move(d, d2, this.H.layoutBounds(n2, n3), n2, n3, UiState.hudEditor.snapping(), UiState.hudEditor.grid(), bl, this.R, this.d);
            int n4 = placement.x();
            int n5 = placement.y();
            if (this.f && bl2) {
                int n6 = n4 - this.A;
                int n7 = n5 - this.Z;
                if (this.T < 0 && Math.max(Math.abs(n6), Math.abs(n7)) >= 3) {
                    int n8 = this.T = Math.abs(n6) >= Math.abs(n7) ? 0 : 1;
                }
                if (this.T == 0) {
                    n5 = this.Z;
                } else if (this.T == 1) {
                    n4 = this.A;
                }
            } else {
                this.T = -1;
            }
            this.H.move(n4, n5, n2, n3);
            this.R = bl2 && this.T == 1 ? -1 : placement.guideX();
            this.d = bl2 && this.T == 0 ? -1 : placement.guideY();
            this.C(n2, n3, bl);
        }
        return true;
    }

    /**
     * Tracks whether the card under the pointer can be merged into another one.
     *
     * <p>This used to bail out unless the element had a hard-coded host, so only the info
     * readout could ever merge. Now any dockable element qualifies and the target is
     * whichever free element the pointer rests on.
     */
    private void C(int n, int n2, boolean bl) {
        if (this.H == null || !HudOverlay.dockable(this.H.id)) {
            return;
        }
        boolean bl2 = this.r == null && !bl && HudOverlay.dockZone(this.H, n, n2);
        HudOverlay.dockCandidate(bl2 ? this.H : null);
        this.dockMarker = bl2 ? HudOverlay.dockTarget(this.H, n, n2) : null;
        if (bl2) {
            this.d = -1;
            this.R = -1;
        }
    }

    /** The element the held card will merge into, for the highlight. */
    private HudOverlay.Element dockMarker;

    /** The merge target currently under the pointer, or null when there is none. */
    public HudOverlay.Element dockMarker() {
        return this.dockMarker;
    }

    public boolean release(int n) {
        if (this.G && n == 0 && this.q.release()) {
            return true;
        }
        if (!this.gesturing() || n != 0) {
            return false;
        }
        this.t();
        return true;
    }

    private void t() {
        if (this.H != null && HudOverlay.dockCandidate() == this.H && this.dockMarker != null) {
            // Remember the host the pointer actually rested on, rather than re-deriving it
            // from a saved style that does not exist yet.
            this.H.dock(this.dockMarker.id);
            BlacklistLog.info("HUD editor", "Merged {} into {}", this.H.id, this.dockMarker.id);
        }
        this.dockMarker = null;
        HudOverlay.dockCandidate(null);
        if (this.H != null) {
            this.j |= !Objects.equals(this.l, UiState.positions.get(this.H.id)) || !Objects.equals(this.S, UiState.hudStyles.get(this.H.id));
            BlacklistLog.debug("HUD editor", "Released {} gesture for {}", this.r == null ? "move" : "scale", this.H.id);
        }
        this.H = null;
        this.V = null;
        this.r = null;
        this.l = null;
        this.S = null;
        this.d = -1;
        this.R = -1;
        this.R();
    }

    private void R() {
        if (!this.j) {
            return;
        }
        if (this.h.getAsBoolean()) {
            this.j = false;
            this.z = "";
            BlacklistLog.debug("HUD editor", "Committed {} edit to active profile", this.f ? "workspace" : "chat");
        } else {
            if (this.z.isEmpty()) {
                this.F.run();
            }
            this.z = "HUD save failed. Retry save in the menu.";
            BlacklistLog.warn("HUD editor", "HUD save failed; pending changes retained for retry/close", new Object[0]);
        }
    }

    public void lifecycle(boolean bl, boolean bl2) {
        if (this.y != UiState.hudRevision) {
            this.q.discard();
            this.H = null;
            this.V = null;
            this.r = null;
            this.j = false;
            this.z = "";
            HudOverlay.dockCandidate(null);
            this.d = -1;
            this.R = -1;
            this.s = null;
            this.K = null;
            this.y = UiState.hudRevision;
            BlacklistLog.debug("HUD editor", "Released chat editing after profile replacement", new Object[0]);
        }
        if (!bl || !bl2) {
            if (!this.m) {
                this.close();
            }
            this.m = true;
        } else {
            this.m = false;
        }
    }

    public void close() {
        this.q.close();
        this.t();
        this.s = null;
        this.K = null;
    }

    public boolean panelKey(int n) {
        return this.G && this.q.key(n);
    }

    public boolean panelCharacter(int n) {
        return this.G && this.q.character(n);
    }

    public boolean scroll(double d, double d2, double d3, boolean bl) {
        return this.G && !bl && this.q.scroll(d, d2, d3);
    }

    static void grid(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8;
        int n9 = n / 2;
        int n10 = n2 / 2;
        int n11 = n4 * n5;
        for (n8 = HudPlacement.gridOrigin(n, n4); n8 < n; n8 += n4) {
            if (n8 == n9) continue;
            Render2D.rect(drawContext, n8, 0, 1, n2, (n8 - n9) % n11 == 0 ? n7 : n6);
        }
        for (n8 = HudPlacement.gridOrigin(n2, n4); n8 < n3; n8 += n4) {
            if (n8 == n10) continue;
            Render2D.rect(drawContext, 0, n8, n, 1, (n8 - n10) % n11 == 0 ? n7 : n6);
        }
    }

    static void guides(DrawContext drawContext, int n, int n2, int n3, int n4) {
        int n5 = n / 2;
        int n6 = n2 / 2;
        int n7 = ColorUtil.alpha(Theme.accent, 0.9);
        int n8 = 0x48FFFFFF;
        Render2D.rect(drawContext, n5, 0, 1, n2, n3 == n5 ? n7 : n8);
        Render2D.rect(drawContext, 0, n6, n, 1, n4 == n6 ? n7 : n8);
        if (n3 >= 0 && n3 != n5) {
            Render2D.rect(drawContext, Math.min(n - 1, n3), 0, 1, n2, n7);
        }
        if (n4 >= 0 && n4 != n6) {
            Render2D.rect(drawContext, 0, Math.min(n2 - 1, n4), n, 1, n7);
        }
    }

    /*
     * WARNING - void declaration
     */
    public void render(DrawContext drawContext, int n, int n2, int n3, int n4, boolean bl) {
        String[] stringArray;
        Record record;
        if (this.G && this.H != null && this.V != null) {
            long l = System.nanoTime();
            record = this.V.move(this.M, this.x, this.H.layoutBounds(n3, n4), n3, n4, UiState.hudEditor.snapping(), UiState.hudEditor.grid(), this.C, this.R, this.d);
            HudPlacement.Placement movement = this.L.advance(((HudPlacement.Placement)record).x(), ((HudPlacement.Placement)record).y(), MinecraftClient.getInstance().isShiftPressed(), (double)(l - this.U) / 1.0E9);
            this.U = l;
            this.H.move(movement.x(), movement.y(), n3, n4);
            this.R = ((HudPlacement.Placement)record).guideX();
            this.d = ((HudPlacement.Placement)record).guideY();
            this.C(n3, n4, this.C);
        }
        List<HudOverlay.Rendered> list = HudOverlay.rendered();
        Optional<HudPlacement.Bounds> optional = HudOverlay.selectionBounds(list, this.s);
        if (this.s != null && optional.isEmpty() && !this.gesturing()) {
            this.s = null;
            this.K = null;
        }
        Record record2 = record = bl ? null : HudPlacement.topmost(list, rendered -> true, HudOverlay.Rendered::bounds, n, n2);
        if (record != null && ((HudOverlay.Rendered)record).element() != this.s) {
            HudEditor.J(drawContext, ((HudOverlay.Rendered)record).bounds(), 1620481696);
        }
        if (optional.isPresent()) {
            HudPlacement.Bounds bounds = optional.get();
            HudEditor.J(drawContext, bounds, ColorUtil.alpha(Theme.accent, 0.8));
            if (!this.P.test(this.s) && !HudOverlay.docked(this.s)) {
                HudPlacement.Bounds object = HudPlacement.handle(bounds, n3, n4);
                Render2D.rounded(drawContext, object.x(), object.y(), object.width(), object.height(), 2.0f, Theme.accent);
            }
        }
        if (this.gesturing()) {
            if (this.G) {
                HudEditor.grid(drawContext, n3, n4, n4 - 14, 20, 4, 0xFFFFFFF, 0x22FFFFFF);
            }
            HudEditor.guides(drawContext, n3, n4, this.R, this.d);
        }
        if (this.G) {
            for (HudOverlay.Element element : HudOverlay.editable()) {
                if (this.P.test(element) || HudOverlay.docked(element)) continue;
                HudOverlay.selectionBounds(list, element).ifPresent(bounds -> {
                    HudPlacement.Bounds bounds2 = HudPlacement.handle(bounds, n3, n4);
                    Render2D.rounded(drawContext, bounds2.x(), bounds2.y(), bounds2.width(), bounds2.height(), 2.0f, ColorUtil.alpha(Theme.accent, bounds2.contains(n, n2, 0) ? 0.6 : 0.35));
                    Render2D.rect(drawContext, bounds2.x() + 2, bounds2.y() + bounds2.height() - 2, bounds2.width() - 4, 1, -1073741825);
                    Render2D.rect(drawContext, bounds2.x() + bounds2.width() - 2, bounds2.y() + 2, 1, bounds2.height() - 4, -1073741825);
                });
            }
            this.q.render(drawContext, n, n2);
        }
        if (this.K != null) {
            int var11_16 = 0;
            Render2D.rounded(drawContext, this.K.x(), this.K.y(), this.K.width(), this.K.height(), 6.0f, -267645934);
            stringArray = new String[]{"Hide", "Settings", "Reset placement", "Retry save"};
            boolean bl2 = false;
            while (var11_16 < this.K.height() / 20) {
                if (!bl && this.K.contains(n, n2, 0) && (n2 - this.K.y()) / 20 == var11_16) {
                    Render2D.rounded(drawContext, this.K.x() + 2, this.K.y() + var11_16 * 20, this.K.width() - 4, 20.0f, 4.0f, 0x35FFFFFF);
                }
                UiIcons.draw(drawContext, UiIcons.named((new String[]{"eye", "settings", "rotate-ccw", "badge-check"})[var11_16]), this.K.x() + 7, this.K.y() + var11_16 * 20 + 4, 12, Theme.accent);
                BlacklistHud.text(drawContext, stringArray[var11_16], this.K.x() + 25, HudText.centered(this.K.y() + var11_16 * 20, 20.0, 11.0), 11.0, -1);
                ++var11_16;
            }
        }
    }

    private static void J(DrawContext drawContext, HudPlacement.Bounds bounds, int n) {
        Render2D.outline(drawContext, bounds.x() - 1, bounds.y() - 1, bounds.width() + 2, bounds.height() + 2, n);
    }
}


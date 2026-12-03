/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.render.HandOutlineRenderer;
import com.blacklist.render.HandPlacement;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.util.Hand;
import net.minecraft.client.gui.DrawContext;

public final class HandEditor {
    private static final long J = 750000000L;
    private final BooleanSupplier d;
    private Hand C;
    private Hand X;
    private HandPlacement.Bounds K;
    private double H;
    private double V;
    private double o;
    private double O;
    private double p;
    private boolean Y;
    private long a;

    public HandEditor() {
        this(HudServices::saveProfile);
    }

    public HandEditor(BooleanSupplier booleanSupplier) {
        this.d = booleanSupplier;
    }

    private static ViewModel v() {
        ViewModel viewModel = ViewModel.getInstance();
        return viewModel != null && viewModel.isRuntimeActive() ? viewModel : null;
    }

    public boolean gesturing() {
        return this.X != null;
    }

    public Hand selected() {
        return this.C;
    }

    private Hand n(double d, double d2) {
        if (this.C != null && HandEditor.O(this.C, d, d2)) {
            return this.C;
        }
        for (Hand hand2 : Hand.values()) {
            if (!HandEditor.O(hand2, d, d2)) continue;
            return hand2;
        }
        return null;
    }

    private static boolean O(Hand hand2, double d, double d2) {
        HandPlacement.Bounds bounds = HandPlacement.bounds(hand2);
        return bounds != null && bounds.contains(d, d2);
    }

    public boolean click(double d, double d2, int n) {
        Hand hand2;
        ViewModel viewModel = HandEditor.v();
        if (this.gesturing()) {
            return true;
        }
        Hand hand3 = hand2 = viewModel == null ? null : this.n(d, d2);
        if (hand2 == null) {
            this.deselect();
            return false;
        }
        if (n == 0) {
            this.K = HandPlacement.bounds(hand2);
            this.C = this.X = hand2;
            this.H = d;
            this.V = d2;
            this.o = viewModel.offsetX(hand2);
            this.O = viewModel.offsetY(hand2);
            BlacklistLog.debug("ViewModel", "Dragging {} in chat", HandEditor.D(hand2));
            return true;
        }
        if (n == 1) {
            this.C = hand2;
            viewModel.resetPlacement(hand2);
            this.L();
            this.I();
            BlacklistLog.debug("ViewModel", "Reset {} size and position from chat", HandEditor.D(hand2));
            return true;
        }
        return false;
    }

    public boolean drag(double d, double d2, int n) {
        if (!this.gesturing() || n != 0) {
            return false;
        }
        ViewModel viewModel = HandEditor.v();
        if (viewModel == null) {
            this.E();
            return true;
        }
        if (this.K == null) {
            return true;
        }
        double d3 = (d - this.H) * this.K.unitsPerPixelX() * (double)(this.K.left() ? -1 : 1);
        double d4 = -(d2 - this.V) * this.K.unitsPerPixelY();
        viewModel.place(this.X, this.o + d3, this.O + d4);
        this.L();
        return true;
    }

    public boolean release(int n) {
        if (!this.gesturing() || n != 0) {
            return false;
        }
        this.E();
        return true;
    }

    public boolean scroll(double d, double d2, double d3) {
        ViewModel viewModel = HandEditor.v();
        if (viewModel == null || this.C == null || !HandEditor.O(this.C, d, d2)) {
            return false;
        }
        this.p += d3;
        int n = (int)this.p;
        if (n != 0) {
            this.p -= (double)n;
            viewModel.resize(this.C, n);
            this.L();
        }
        return true;
    }

    public void deselect() {
        if (this.gesturing()) {
            this.E();
        }
        this.C = null;
        this.p = 0.0;
    }

    public void lifecycle(boolean bl) {
        if (!bl && this.gesturing()) {
            this.E();
        }
    }

    public void close() {
        this.deselect();
        this.I();
    }

    private void E() {
        this.X = null;
        this.K = null;
        this.I();
    }

    private void L() {
        this.Y = true;
        this.a = System.nanoTime();
    }

    private void I() {
        if (!this.Y) {
            return;
        }
        if (this.d.getAsBoolean()) {
            this.Y = false;
            BlacklistLog.debug("ViewModel", "Saved chat hand placement to the active profile", new Object[0]);
        } else {
            BlacklistLog.warn("ViewModel", "Hand placement save failed; retrying on the next edit or when chat closes", new Object[0]);
        }
    }

    public void render(DrawContext drawContext, int n, int n2, boolean bl) {
        ViewModel viewModel = HandEditor.v();
        if (viewModel == null) {
            if (this.C != null || this.gesturing()) {
                this.deselect();
            }
            return;
        }
        if (this.Y && !this.gesturing() && System.nanoTime() - this.a > 750000000L) {
            this.I();
        }
        Hand hand2 = bl || this.gesturing() ? null : this.n(n, n2);
        HandOutlineRenderer.highlight(this.C, hand2);
        for (Hand hand3 : Hand.values()) {
            HandPlacement.Bounds bounds = HandPlacement.bounds(hand3);
            if (bounds == null || hand3 != this.C && hand3 != hand2) continue;
            String string = HandEditor.D(hand3) + " " + String.format(Locale.ROOT, "%.2fx", viewModel.scale(hand3));
            int n3 = bounds.y() > 16 ? bounds.y() - 13 : bounds.y() + bounds.height() + 3;
            BlacklistHud.text(drawContext, string, Math.max(2, bounds.x()), n3, 10.0, hand3 == this.C ? -1 : -1325400065);
            if (hand3 != this.C || this.gesturing()) continue;
            BlacklistHud.text(drawContext, "Drag to move, scroll to resize, right-click to reset", Math.max(2, bounds.x()), bounds.y() > 16 ? (double)(n3 - 11) : (double)(n3 + 11), 9.0, -1694498817);
        }
    }

    private static String D(Hand hand2) {
        return hand2 == Hand.field_5810 ? "Offhand" : "Main hand";
    }
}


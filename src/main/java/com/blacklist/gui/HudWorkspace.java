/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.config.UiState;
import com.blacklist.config.HudScenes;
import com.google.gson.JsonObject;
import com.blacklist.gui.HudEditor;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class HudWorkspace {
    public static final int HISTORY_LIMIT = 64;
    private static long K = -1L;
    private final BooleanSupplier E;
    private final Predicate<HudOverlay.Element> V;
    private final List<Module> a;
    private final HudEditor u;
    private final ArrayDeque<Snapshot> C = new ArrayDeque();
    private final ArrayDeque<Snapshot> Q = new ArrayDeque();
    private Snapshot I;
    private long i = UiState.hudRevision;
    private long Y;
    private boolean A;
    private boolean G;
    private String S = "Saved";

    public HudWorkspace(BooleanSupplier booleanSupplier, Predicate<HudOverlay.Element> predicate) {
        this(booleanSupplier, predicate, List.of());
    }

    public HudWorkspace(BooleanSupplier booleanSupplier, Predicate<HudOverlay.Element> predicate, List<Module> list) {
        this.a = List.copyOf(list);
        this.E = booleanSupplier;
        this.V = predicate;
        boolean bl = this.A = K == UiState.hudRevision;
        if (this.A) {
            this.S = "Save failed. Retry";
        }
        this.u = new HudEditor(this::completeEdit, element -> {}, () -> {});
        this.u.workspace(predicate);
    }

    public HudEditor editor() {
        return this.u;
    }

    public HudOverlay.Element selected() {
        return this.u.selected();
    }

    public boolean canUndo() {
        return !this.C.isEmpty();
    }

    public boolean canRedo() {
        return !this.Q.isEmpty();
    }

    public int undoSize() {
        return this.C.size();
    }

    public boolean dirty() {
        return this.A;
    }

    public String feedback() {
        return this.S;
    }

    public void select(HudOverlay.Element element) {
        this.u.select(element);
        this.completeEdit();
    }

    public void beginEdit() {
        this.synchronizeProfile();
        if (this.I == null) {
            this.I = Snapshot.capture(this.a);
        }
    }

    public void settingsChanged() {
        this.G = true;
    }

    public void edit(Runnable runnable) {
        this.beginEdit();
        runnable.run();
        this.completeEdit();
    }

    public boolean completeEdit() {
        if (this.i != UiState.hudRevision) {
            this.synchronizeProfile();
            return true;
        }
        boolean bl = this.G;
        if (this.I != null) {
            if (!this.I.equals(Snapshot.capture(this.a))) {
                HudWorkspace.J(this.C, this.I);
                this.Q.clear();
                bl = true;
            }
            this.I = null;
        }
        this.A |= bl;
        this.G = false;
        return bl ? this.retrySave() : !this.A;
    }

    public boolean retrySave() {
        if (!this.A) {
            return true;
        }
        ++this.Y;
        if (this.E.getAsBoolean()) {
            this.A = false;
            K = -1L;
            this.S = "Saved";
            BlacklistLog.debug("HUD editor", "Saved completed workspace edit", new Object[0]);
            return true;
        }
        K = this.i;
        this.S = "Save failed. Retry";
        BlacklistLog.warn("HUD editor", "Workspace save failed; pending edits retained for retry", new Object[0]);
        return false;
    }

    public boolean undo() {
        return this.u(this.C, this.Q);
    }

    public boolean redo() {
        return this.u(this.Q, this.C);
    }

    private boolean u(ArrayDeque<Snapshot> arrayDeque, ArrayDeque<Snapshot> arrayDeque2) {
        this.u.release(0);
        this.completeEdit();
        if (arrayDeque.isEmpty()) {
            return false;
        }
        HudWorkspace.J(arrayDeque2, Snapshot.capture(this.a));
        arrayDeque.removeLast().restore();
        this.A = true;
        this.retrySave();
        return true;
    }

    private static void J(ArrayDeque<Snapshot> arrayDeque, Snapshot snapshot) {
        if (arrayDeque.size() == 64) {
            arrayDeque.removeFirst();
        }
        arrayDeque.addLast(snapshot);
    }

    public void nudge(int n, int n2, int n3, int n4) {
        HudOverlay.Element element = this.selected();
        if (element == null || this.V.test(element)) {
            return;
        }
        this.edit(() -> element.move(HudPlacement.clamp(element.x(n3) + n, element.scaledWidth(), n3), HudPlacement.clamp(element.y(n4) + n2, element.scaledHeight(), n4), n3, n4));
    }

    public void resetLayout() {
        this.edit(() -> HudOverlay.resetLayout(element -> !this.V.test((HudOverlay.Element)element)));
    }

    public void guides(boolean bl, boolean bl2) {
        UiState.HudEditorView hudEditorView = UiState.hudEditor;
        if (hudEditorView.snapping() == bl && hudEditorView.grid() == bl2) {
            return;
        }
        UiState.hudEditor = new UiState.HudEditorView(hudEditorView.panel(), hudEditorView.collapsed(), bl, bl2);
        this.A = true;
        this.retrySave();
    }

    public boolean synchronizeProfile() {
        if (this.i == UiState.hudRevision) {
            return false;
        }
        this.u.lifecycle(true, true);
        this.C.clear();
        this.Q.clear();
        this.I = null;
        this.G = false;
        this.A = false;
        this.S = "Saved";
        this.i = UiState.hudRevision;
        return true;
    }

    public void suspend() {
        this.u.release(0);
        this.completeEdit();
    }

    public void close() {
        long l = this.Y;
        this.u.close();
        this.completeEdit();
        if (this.Y == l) {
            this.retrySave();
        }
    }

    public record Snapshot(Map<String, UiState.Position> positions, Map<String, UiState.HudStyle> styles, Map<Setting<?>, Object> settings, Map<Module, Boolean> owners, JsonObject scenes) {
        public Snapshot {
            positions = Map.copyOf(positions);
            styles = Map.copyOf(styles);
            settings = Map.copyOf(settings);
            owners = Map.copyOf(owners);
            scenes = scenes.deepCopy();
        }

        public static Snapshot capture() {
            return Snapshot.capture(List.of());
        }

        public static Snapshot capture(List<Module> list) {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            LinkedHashMap<Module, Boolean> linkedHashMap2 = new LinkedHashMap<Module, Boolean>();
            for (Module module : list) {
                linkedHashMap2.put(module, module.isEnabled());
                for (Setting<?> setting : module.getSettings()) {
                    linkedHashMap.put(setting, setting.getValue());
                }
            }
            return new Snapshot(UiState.positions, UiState.hudStyles, linkedHashMap, linkedHashMap2, HudScenes.save());
        }

        private static void restoreSetting(Setting<?> setting, Object object) {
            if (!Objects.equals(setting.getValue(), object)) {
                ((Setting)setting).setValue(object);
            }
        }

        public void restore() {
            HudScenes.load(this.scenes);
            UiState.positions.clear();
            UiState.positions.putAll(this.positions);
            UiState.hudStyles.clear();
            UiState.hudStyles.putAll(this.styles);
            this.settings.forEach(Snapshot::restoreSetting);
            this.owners.forEach((module, bl) -> {
                if (module.isEnabled() != bl.booleanValue()) {
                    module.setEnabled((boolean)bl);
                }
            });
        }
    }

    public record Layout(HudPlacement.Bounds dock, HudPlacement.Bounds panel, HudPlacement.Bounds body, HudPlacement.Bounds retry, List<HudPlacement.Bounds> tools, int width, int height) {
        public Layout {
            tools = List.copyOf(tools);
        }

        public static Layout calculate(int n, int n2, Panel panel, int n3, int n4, int n5, boolean bl, boolean bl2) {
            HudPlacement.Bounds bounds;
            int n6;
            int n722d;
            if (!bl) {
                return new Layout(null, null, null, null, List.of(), n, n2);
            }
            int n8 = Math.min(12, Math.max(0, n / 4));
            int n9 = Math.max(1, Math.min(340, n - n8 * 2));
            HudPlacement.Bounds bounds2 = new HudPlacement.Bounds((n - n9) / 2, Math.max(0, n2 - n8 - 42), n9, Math.min(42, n2));
            ArrayList<HudPlacement.Bounds> arrayList = new ArrayList<HudPlacement.Bounds>();
            int n10 = Math.max(2, n9 - 172);
            int[] nArray = new int[]{n10 / 2 + 4, 28, 28, 28, n10 - n10 / 2 - 4, 56};
            double d = Math.min(1.0, (double)Math.max(1, n9 - 32) / (double)Arrays.stream(nArray).sum());
            int n11 = bounds2.x() + 6;
            for (int width : nArray) {
                n6 = Math.max(1, (int)Math.floor((double)width * d));
                arrayList.add(new HudPlacement.Bounds(n11, bounds2.y() + 6, n6, Math.min(30, bounds2.height())));
                n11 += n6 + 4;
            }
            HudPlacement.Bounds bounds3 = bounds = bl2 ? new HudPlacement.Bounds((n - Math.min(208, n9)) / 2, Math.max(0, bounds2.y() - 29), Math.min(208, n9), 22) : null;
            if (panel == Panel.NONE) {
                return new Layout(bounds2, null, null, bounds, arrayList, n, n2);
            }
            int n12 = Math.max(1, Math.min(panel == Panel.WIDGETS ? 268 : 260, n - n8 * 2));
            int n13 = Layout.header(panel);
            n722d = Math.max(1, bounds2.y() - (bl2 ? 40 : 12) - n8);
            n6 = Math.min(n13 + Math.min(Math.max(0, n3), 280) + 10, n722d);
            int n14 = Math.clamp(n4 < 0 ? (long)bounds2.x() : (long)n4, n8, Math.max(n8, n - n8 - n12));
            int n15 = Math.clamp(n5 < 0 ? (long)(bounds2.y() - n6 - 12) : (long)n5, n8, Math.max(n8, bounds2.y() - (bl2 ? 40 : 12) - n6));
            HudPlacement.Bounds bounds4 = new HudPlacement.Bounds(n14, n15, n12, n6);
            HudPlacement.Bounds bounds5 = new HudPlacement.Bounds(n14 + 10, n15 + Math.min(n13, n6), Math.max(1, n12 - 20), Math.max(0, n6 - n13 - 10));
            return new Layout(bounds2, bounds4, bounds5, bounds, arrayList, n, n2);
        }

        public static int header(Panel panel) {
            return panel == Panel.WIDGETS ? 78 : (panel == Panel.STYLE || panel == Panel.POSITION ? 76 : 45);
        }

        public boolean panelContains(double d, double d2) {
            return this.panel != null && this.panel.contains(d, d2, 0);
        }

        public boolean canvasContains(double d, double d2) {
            return d >= 0.0 && d < (double)this.width && d2 >= 0.0 && d2 < (double)this.height && !this.panelContains(d, d2) && (this.dock == null || !this.dock.contains(d, d2, 0)) && (this.retry == null || !this.retry.contains(d, d2, 0));
        }

        public boolean controlContains(HudPlacement.Bounds bounds, double d, double d2) {
            return this.body != null && this.body.contains(d, d2, 0) && bounds.contains(d, d2, 0);
        }
    }

    public static enum Panel {

        NONE,
        WIDGETS,
        STYLE,
        POSITION,
        OPTIONS;

    }
}


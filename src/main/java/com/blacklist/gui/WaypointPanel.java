/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.gui.ModuleInspector;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.waypoint.Waypoint;
import com.blacklist.waypoint.WaypointCoords;
import com.blacklist.waypoint.Waypoints;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

final class WaypointPanel {
    final Waypoints module;
    private final ModuleInspector V;
    private final Map<Button, Waypoint> p = new IdentityHashMap<Button, Waypoint>();
    private String H;
    private String a = "";
    private String K = "";
    private String X = "";
    private ColorSetting t;
    private String B;
    private String T = "";
    private String M = "";
    private String w = "";
    private ColorSetting e;
    private boolean N;

    WaypointPanel(Waypoints waypoints, ModuleInspector moduleInspector) {
        this.module = waypoints;
        this.V = moduleInspector;
        this.t = WaypointPanel.E(waypoints.nextColor());
    }

    private static ColorSetting E(int n) {
        return new ColorSetting("Color", "Color of this waypoint's beam and label", n);
    }

    void build() {
        this.p.clear();
        this.H = this.module.worldKey();
        if (this.H == null) {
            this.V.text("Join a world or server to set waypoints. Each one keeps its own list.");
            return;
        }
        this.M();
        this.V.add(new SectionHeading(this.module.multiplayer() ? "Saved on this server" : "Saved in this world"));
        List<Waypoint> list = this.module.waypoints();
        if (list.isEmpty()) {
            this.V.text("Nothing saved yet.");
        }
        for (Waypoint waypoint : list) {
            Button button = new Button(waypoint.name(), () -> this.f(waypoint));
            button.subtitle = this.module.describe(waypoint);
            button.moduleRow = true;
            button.height = 34;
            button.selected = waypoint.id().equals(this.B);
            button.moduleActive = waypoint.visible();
            button.toggleAction = () -> {
                this.module.setVisible(waypoint.id(), !waypoint.visible());
                this.L();
            };
            this.p.put(button, waypoint);
            this.V.add(button);
            if (!waypoint.id().equals(this.B)) continue;
            this.o(waypoint);
        }
        String string = this.module.saveFailure();
        if (!string.isEmpty()) {
            this.V.text(string);
        }
    }

    private void M() {
        this.V.add(new SectionHeading("New waypoint"));
        this.Y("Name (optional)", this.a, string -> {
            this.a = string;
        }, 32, this::V);
        this.Y("X Y Z (blank uses your position)", this.K, string -> {
            this.K = string;
        }, 40, this::V);
        this.V.add(new SettingControl(this.t));
        Button button = this.V.command("Add waypoint", this::V);
        button.primary = true;
        boolean bl = button.enabled = !this.module.full();
        if (!this.X.isEmpty()) {
            this.V.text(this.X);
        }
    }

    private void o(Waypoint waypoint) {
        this.Y("Name", this.T, string -> {
            this.T = string;
        }, 32, () -> this.p(waypoint));
        this.Y("X Y Z", this.M, string -> {
            this.M = string;
        }, 40, () -> this.p(waypoint));
        this.V.add(new SettingControl(this.e));
        Object object = new Object();
        Button button = this.P("Save", object, () -> this.p(waypoint));
        button.primary = true;
        this.P("Use my position", object, () -> {
            this.M = this.module.playerCoordinates();
            this.w = "";
            this.L();
        });
        Button button2 = this.P(this.N ? "Confirm delete" : "Delete", object, () -> this.g(waypoint));
        button2.danger = true;
        button2.primary = this.N;
        if (!this.w.isEmpty()) {
            this.V.text(this.w);
        }
    }

    private void Y(String string, String string2, Consumer<String> consumer, int n, Runnable runnable) {
        TextField textField = new TextField(string, consumer, n);
        textField.value = string2;
        textField.onSubmit(runnable);
        this.V.add(textField);
    }

    private Button P(String string, Object object, Runnable runnable) {
        Button button = new Button(string, runnable);
        button.configAction = true;
        button.rowKey = object;
        button.height = 24;
        this.V.add(button);
        return button;
    }

    private void V() {
        String string = this.module.add(this.a, this.K, (Integer)this.t.getValue());
        if (string.isEmpty()) {
            this.K = "";
            this.a = "";
            this.t = WaypointPanel.E(this.module.nextColor());
            this.X = this.module.isEnabled() ? "Waypoint added." : "Waypoint added. Turn the module on to see it.";
        } else {
            this.X = string;
        }
        this.L();
    }

    private void f(Waypoint waypoint) {
        this.N = false;
        this.w = "";
        if (waypoint.id().equals(this.B)) {
            this.B = null;
        } else {
            this.B = waypoint.id();
            this.T = waypoint.name();
            this.M = WaypointCoords.format(waypoint.position());
            this.e = WaypointPanel.E(waypoint.color());
        }
        this.L();
    }

    private void p(Waypoint waypoint) {
        this.N = false;
        this.w = this.module.update(waypoint.id(), this.T, this.M, (Integer)this.e.getValue());
        if (this.w.isEmpty()) {
            this.B = null;
        }
        this.L();
    }

    private void g(Waypoint waypoint) {
        if (!this.N) {
            this.N = true;
            this.L();
            return;
        }
        this.N = false;
        this.B = null;
        this.module.delete(waypoint.id());
        this.L();
    }

    private void L() {
        this.V.refreshSettings();
    }

    void tick() {
        if (!Objects.equals(this.H, this.module.worldKey())) {
            this.B = null;
            this.L();
            return;
        }
        this.p.forEach((button, waypoint) -> {
            button.subtitle = this.module.describe((Waypoint)waypoint);
        });
    }
}


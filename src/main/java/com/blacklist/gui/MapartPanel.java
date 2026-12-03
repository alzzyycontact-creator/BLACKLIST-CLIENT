/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.gui.ModuleInspector;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.TextField;
import com.blacklist.mapart.BlacklistMaparts;
import com.blacklist.mapart.Mapart;
import com.blacklist.mapart.MapartDraft;
import com.blacklist.render.BlacklistLog;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

final class MapartPanel {
    final BlacklistMaparts module;
    private final ModuleInspector P;
    private final Map<Button, Mapart> z = new IdentityHashMap<Button, Mapart>();
    private String h;
    private boolean U;
    private String n = "";
    private String R = "";
    private boolean j;

    MapartPanel(BlacklistMaparts blacklistMaparts, ModuleInspector moduleInspector) {
        this.module = blacklistMaparts;
        this.P = moduleInspector;
        if (blacklistMaparts.worldKey() != null && !blacklistMaparts.draft().isEmpty()) {
            BlacklistLog.debug("Maparts", "Restored the unsaved mapart form on the Blacklist Maparts page", new Object[0]);
        }
    }

    void build() {
        this.z.clear();
        this.h = this.module.worldKey();
        this.U = this.module.browsing();
        if (this.h == null) {
            this.P.text("Join a world or server to set maparts. Each one keeps its own list, since map IDs differ between servers.");
            return;
        }
        MapartDraft mapartDraft = this.module.draft();
        this.P(mapartDraft);
        this.P.add(new SectionHeading(this.module.multiplayer() ? "Maparts on this server" : "Maparts in this world"));
        List<Mapart> list = this.module.maparts();
        if (list.isEmpty()) {
            this.P.text("Nothing saved yet.");
        }
        for (Mapart mapart : list) {
            Button button = new Button("Map #" + mapart.mapId(), () -> this.V(mapart));
            button.subtitle = this.module.describe(mapart);
            button.moduleRow = true;
            button.height = 34;
            button.selected = Objects.equals(mapartDraft.editing, mapart.mapId());
            button.moduleActive = mapart.visible();
            button.toggleAction = () -> {
                this.module.setVisible(mapart.mapId(), !mapart.visible());
                this.l();
            };
            this.z.put(button, mapart);
            this.P.add(button);
            if (!Objects.equals(mapartDraft.editing, mapart.mapId())) continue;
            this.V(mapartDraft, mapart);
        }
        String string = this.module.saveFailure();
        if (!string.isEmpty()) {
            this.P.text(string);
        }
    }

    private void P(MapartDraft mapartDraft) {
        this.P.add(new SectionHeading("New mapart"));
        this.z("Map ID (blank uses the map you hold or look at)", mapartDraft.newId, string -> {
            mapartDraft.newId = string;
        }, 16, this::h);
        this.z("Image file path", mapartDraft.newImage, string -> {
            mapartDraft.newImage = string;
        }, 1024, this::h);
        Object object = new Object();
        Button button = this.M(this.module.browsing() ? "Choosing..." : "Browse", object, () -> this.module.browse(mapartDraft.newImage, string -> {
            mapartDraft.newImage = string;
            this.n = "";
            this.l();
        }));
        button.enabled = !this.module.browsing();
        Button button2 = this.M("Use held or aimed map", object, () -> {
            String string;
            mapartDraft.newId = string = this.module.targetMapId();
            this.n = string.isEmpty() ? "Hold a map, or look at one in an item frame." : "";
            this.l();
        });
        button2.outlined = true;
        this.P.add(new SettingControl(mapartDraft.newFit));
        Button button3 = this.P.command("Add mapart", this::h);
        button3.primary = true;
        if (!this.n.isEmpty()) {
            this.P.text(this.n);
        }
    }

    private void V(MapartDraft mapartDraft, Mapart mapart) {
        this.z("Map ID", mapartDraft.editId, string -> {
            mapartDraft.editId = string;
        }, 16, () -> this.t(mapart));
        this.z("Image file path", mapartDraft.editImage, string -> {
            mapartDraft.editImage = string;
        }, 1024, () -> this.t(mapart));
        this.P.add(new SettingControl(mapartDraft.editFit));
        Object object = new Object();
        Button button = this.M("Save", object, () -> this.t(mapart));
        button.primary = true;
        Button button2 = this.M(this.module.browsing() ? "Choosing..." : "Browse", object, () -> this.module.browse(mapartDraft.editImage, string -> {
            mapartDraft.editImage = string;
            this.R = "";
            this.l();
        }));
        button2.enabled = !this.module.browsing();
        Button button3 = this.M(this.j ? "Confirm delete" : "Delete", object, () -> this.q(mapart));
        button3.danger = true;
        button3.primary = this.j;
        if (!this.R.isEmpty()) {
            this.P.text(this.R);
        }
    }

    private void z(String string, String string2, Consumer<String> consumer, int n, Runnable runnable) {
        TextField textField = new TextField(string, consumer, n);
        textField.value = string2;
        textField.onSubmit(runnable);
        this.P.add(textField);
    }

    private Button M(String string, Object object, Runnable runnable) {
        Button button = new Button(string, runnable);
        button.configAction = true;
        button.rowKey = object;
        button.height = 24;
        this.P.add(button);
        return button;
    }

    private void h() {
        String string;
        MapartDraft mapartDraft = this.module.draft();
        String string2 = string = mapartDraft.newId.isBlank() ? this.module.targetMapId() : mapartDraft.newId;
        if (string.isBlank()) {
            this.n = "Type a map ID, or hold or look at the map.";
            this.l();
            return;
        }
        String string3 = this.module.put(string, mapartDraft.newImage, (String)mapartDraft.newFit.getValue(), null);
        if (string3.isEmpty()) {
            mapartDraft.clearNew();
            this.n = this.module.isEnabled() ? "Mapart added." : "Mapart added. Turn the module on to see it.";
        } else {
            this.n = string3;
        }
        this.l();
    }

    private void V(Mapart mapart) {
        MapartDraft mapartDraft = this.module.draft();
        this.j = false;
        this.R = "";
        if (Objects.equals(mapartDraft.editing, mapart.mapId())) {
            mapartDraft.closeEditor();
        } else {
            mapartDraft.openEditor(mapart);
        }
        this.l();
    }

    private void t(Mapart mapart) {
        MapartDraft mapartDraft = this.module.draft();
        this.j = false;
        this.R = this.module.put(mapartDraft.editId, mapartDraft.editImage, (String)mapartDraft.editFit.getValue(), mapart.mapId());
        if (this.R.isEmpty()) {
            mapartDraft.closeEditor();
        }
        this.l();
    }

    private void q(Mapart mapart) {
        if (!this.j) {
            this.j = true;
            this.l();
            return;
        }
        this.j = false;
        this.module.draft().closeEditor();
        this.module.delete(mapart.mapId());
        this.l();
    }

    private void l() {
        this.P.refreshSettings();
    }

    void tick() {
        if (!Objects.equals(this.h, this.module.worldKey()) || this.U != this.module.browsing()) {
            this.l();
            return;
        }
        this.z.forEach((button, mapart) -> {
            button.subtitle = this.module.describe((Mapart)mapart);
        });
    }
}


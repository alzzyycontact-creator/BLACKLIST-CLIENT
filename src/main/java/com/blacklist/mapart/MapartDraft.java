/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.mapart;

import com.blacklist.mapart.Mapart;
import com.blacklist.mapart.MapartImage;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;

public final class MapartDraft {
    private String e;
    public String newId = "";
    public String newImage = "";
    public ModeSetting newFit;
    public Integer editing;
    public String editId;
    public String editImage;
    public ModeSetting editFit;

    public MapartDraft() {
        this.newFit = MapartDraft.fitControl(MapartImage.Fit.FILL.label);
        this.editId = "";
        this.editImage = "";
    }

    public static ModeSetting fitControl(String string) {
        return new ModeSetting("Fit", "Fill crops the picture to a square, Fit shows all of it with clear bars, Stretch ignores its shape", string, MapartImage.Fit.FILL.label, MapartImage.Fit.FIT.label, MapartImage.Fit.STRETCH.label);
    }

    void follow(String string) {
        if (Objects.equals(this.e, string)) {
            return;
        }
        if (this.e != null && !this.isEmpty()) {
            BlacklistLog.debug("Maparts", "Cleared the unsaved mapart draft after changing server or world", new Object[0]);
        }
        this.e = string;
        this.clearNew();
        this.closeEditor();
    }

    public void clearNew() {
        this.newImage = "";
        this.newId = "";
        this.newFit = MapartDraft.fitControl(MapartImage.Fit.FILL.label);
    }

    public void openEditor(Mapart mapart) {
        this.editing = mapart.mapId();
        this.editId = Integer.toString(mapart.mapId());
        this.editImage = mapart.image();
        this.editFit = MapartDraft.fitControl(mapart.fit());
    }

    public void closeEditor() {
        this.editing = null;
        this.editImage = "";
        this.editId = "";
        this.editFit = null;
    }

    public boolean isEmpty() {
        return this.newId.isBlank() && this.newImage.isBlank() && this.editing == null;
    }
}


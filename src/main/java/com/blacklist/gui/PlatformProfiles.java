/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.gui;

import com.google.gson.JsonObject;
import com.blacklist.gui.PlatformScreen;
import com.blacklist.gui.component.TextField;
import com.blacklist.platform.Diagnostics;
import com.blacklist.platform.PlatformException;
import com.blacklist.platform.PlatformModels;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.lang.invoke.LambdaMetafactory;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

final class PlatformProfiles {
    private final PlatformScreen Z;
    String selectedLocal;
    String localName = "";
    String code = "";
    List<JsonObject> items = List.of();
    JsonObject selected;
    Profiles.Preview preview;
    boolean experimental;
    boolean exporting;
    String filePath = "";
    String exportProfile = "";

    PlatformProfiles(PlatformScreen platformScreen) {
        this.Z = platformScreen;
        this.selectedLocal = null;
    }

    void clearSelection() {
        this.selected = null;
        this.preview = null;
    }

    void denied() {
        this.selected = null;
        this.items = List.of();
    }

    TextField buildImport() {
        return this.Z.field("Path to a .json config file", this.filePath, 1024, string -> this.filePath = string);
    }

    void buildPreview() {
        this.Z.heading("Import preview", this.preview.name());
        this.Z.text("Blacklist " + this.preview.blacklistVersion() + " \u00b7 Minecraft " + this.preview.minecraftVersion() + "\n" + this.preview.modules() + " modules, " + this.preview.enabled() + " enabled");
        this.Z.text("Supported settings load. Unavailable settings stay saved. Saving does not change your active config. Loading may enable modules and keybinds.");
        var enabled = this.preview.config().getAsJsonObject("modules").entrySet().stream()
                .filter(e -> e.getValue().getAsJsonObject().has("enabled") && e.getValue().getAsJsonObject().get("enabled").getAsBoolean())
                .map(java.util.Map.Entry::getKey).limit(12).toList();
        if (!enabled.isEmpty()) this.Z.text("Enabled: " + String.join(", ", enabled) + (this.preview.enabled() > 12 ? " ..." : ""));
        this.Z.field("Local config name", this.localName, 32, string -> {
            this.localName = string;
        });
        this.Z.footerButton("Cancel", () -> {
            this.preview = null;
            this.Z.importing = false;
            this.Z.build();
        });
        this.Z.footerButton((String)"Save locally", (Runnable)this::a).primary = true;
    }

    void buildEntries() {
        String string = this.Z.filter.toLowerCase(Locale.ROOT);
        for (String string2 : this.Z.configs.listProfiles()) {
            if (!string2.toLowerCase(Locale.ROOT).contains(string)) continue;
            this.Z.entry(string2, string2.equals(this.Z.configs.getActiveProfile()) ? "Active" : "Local", this.selected == null && string2.equals(this.selectedLocal), () -> {
                this.selected = null;
                this.selectedLocal = string2;
                this.Z.scroll = 0;
                this.Z.build();
            });
            boolean bl = string2.equals(this.Z.configs.getActiveProfile());
            this.Z.cardAction(bl ? "Update" : "Load", () -> {
                if (bl) {
                    this.w(string2);
                } else {
                    this.J(string2);
                }
            });
            this.Z.cardAction("Export", () -> this.export(string2));
            if (bl) continue;
            this.Z.cardAction("Delete", () -> this.x(string2));
        }
        for (JsonObject jsonObject : this.items) {
            String string2 = Profiles.text(jsonObject, "name", 32);
            if (!string2.toLowerCase(Locale.ROOT).contains(string)) continue;
            this.Z.entry(string2, (String)(this.experimental ? "Experimental storage" : "Shared \u00b7 " + PlatformModels.state(jsonObject)), this.selected == jsonObject, () -> {
                this.selected = jsonObject;
                this.Z.scroll = 0;
                this.Z.build();
            });
        }
    }

    void buildDetail() {
        Object object;
        if (this.selected != null) {
            this.buildCloud();
            return;
        }
        if (this.selectedLocal == null) {
            return;
        }
        String string = this.selectedLocal;
        boolean bl = string.equals(this.Z.configs.getActiveProfile());
        Optional<JsonObject> optional = this.items.stream().filter(jsonObject -> Profiles.text(jsonObject, "name", 32).equals(string)).findFirst();
        Object object2 = object = bl ? "Active config" : "Saved config";
        if (optional.isPresent()) {
            object = (String)object + (String)(this.experimental ? " \u00b7 Experimental copy" : " \u00b7 Shared, " + PlatformModels.state(optional.get()).toLowerCase(Locale.ROOT));
        }
        this.Z.heading(string, (String)object);
        if (!this.Z.copied.isEmpty()) {
            this.Z.option("Copy share code", this.Z.copied, () -> {
                this.Z.client().keyboard.setClipboard(this.Z.copied);
                this.Z.status = "Share code copied to clipboard.";
            });
        }
        this.Z.option("Load", "Replace your live settings with this config", () -> this.J(string));
        this.Z.option("Save changes", "Overwrite it with your current settings", () -> this.w(string));
        if (this.Z.platform.profilesAllowed() && this.experimental) {
            this.Z.option("Upload experimental copy", "Send the saved file to experimental storage", () -> this.Z.confirm("Upload an experimental copy?\nSaved \u201c" + string + "\u201d goes to experimental storage.", "Upload", () -> this.m(string, true)));
        }
        this.Z.option("Export file", "Save a copy to share without uploading", () -> this.export(string));
        this.Z.option("Duplicate", "Save a copy under a new name", () -> this.Z.named("Duplicate", string + " copy"));
        this.Z.option("Rename", "Change its name", () -> this.Z.named("Rename", string));
        if (!bl) {
            this.Z.divider();
            this.Z.option("Delete", "Remove it from this computer", () -> this.x(string));
        }
    }

    private void J(String string) {
        this.Z.confirm("Load \u201c" + string + "\u201d?\nYour live settings are replaced with this config.", "Load", () -> {
            this.Z.status = this.Z.configs.loadProfile(string) ? "Loaded " + string : "Load failed. Existing profile retained.";
            this.Z.build();
        });
    }

    private void w(String string) {
        this.Z.confirm("Save changes to \u201c" + string + "\u201d?\nThe saved config is replaced with your current settings.", "Save", () -> {
            this.Z.host.rememberView();
            try {
                this.Z.configs.saveCurrentAs(string, true);
                this.Z.status = "Saved " + string;
            }
            catch (IOException iOException) {
                BlacklistLog.warn("Config", "Save failed: {}", iOException.toString());
                this.Z.status = "Save failed: " + iOException.getMessage();
            }
            this.Z.build();
        });
    }

    void confirmReset() {
        String string = this.Z.configs.getActiveProfile();
        this.Z.confirmDelete("Reset \u201c" + string + "\u201d to defaults?\nEvery module, setting, keybind, HUD position and theme color in your active config goes back to how a fresh install starts. Other saved configs stay. This cannot be undone.", "Reset", () -> {
            try {
                this.Z.configs.resetActiveProfile();
                this.Z.status = "Reset " + string + " to defaults";
            }
            catch (IOException iOException) {
                BlacklistLog.warn("Config", "Reset of {} applied but not saved: {}", string, iOException.toString());
                this.Z.status = "Settings reset, but saving failed: " + iOException.getMessage();
            }
            this.Z.build();
        });
    }

    private void x(String string) {
        this.Z.confirmDelete("Delete \u201c" + string + "\u201d?\nThe saved file is removed from this computer. This cannot be undone.", "Delete", () -> {
            try {
                this.Z.configs.deleteSavedProfile(string);
                this.selectedLocal = null;
                this.Z.status = "Deleted";
            }
            catch (IOException iOException) {
                BlacklistLog.warn("Config", "Delete failed: {}", iOException.toString());
                this.Z.status = "Delete failed: " + iOException.getMessage();
            }
            this.Z.build();
        });
    }

    private void z(String string) {
        this.Z.copied = "";
        this.Z.confirm("Share \u201c" + string + "\u201d\nIt gets uploaded to blacklist.com and the code is copied to your clipboard. Only people with the code can open it.", "Share", () -> this.m(string, false));
    }

    private void m(String string, boolean bl) {
        try {
            JsonObject jsonObject2 = Profiles.upload(string, this.Z.configs.readSavedProfile(string), this.Z.registry());
            this.Z.copied = "";
            this.Z.run("Uploading to blacklist.com...", bl ? this.Z.platform.experimental("POST", "/api/profiles", jsonObject2, null) : this.Z.platform.api.request("POST", "/api/configs", jsonObject2, true, null), jsonObject -> {
                PlatformModels.identifier(jsonObject, "id");
                PlatformModels.identifier(jsonObject, "revision");
                if (bl) {
                    this.Z.status = "Experimental profile uploaded";
                } else {
                    this.Z.copied = PlatformModels.shareCode(jsonObject);
                    try {
                        this.Z.client().keyboard.setClipboard(this.Z.copied);
                        this.Z.status = "Uploaded successfully. Share code copied to clipboard.";
                        BlacklistLog.info("Config", "Saved config uploaded; share code copied to clipboard", new Object[0]);
                    }
                    catch (RuntimeException runtimeException) {
                        this.Z.status = "Uploaded successfully. Clipboard copy failed. Use Copy share code to retry.";
                        BlacklistLog.warn("Config", "Upload succeeded but clipboard copy failed: {}", runtimeException.toString());
                    }
                }
            });
        }
        catch (IOException iOException) {
            BlacklistLog.warn("Config", "Config operation failed: {}", iOException.toString());
            this.Z.status = "Could not read the saved profile. Save it locally first.";
            this.Z.build();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            BlacklistLog.warn("Config", "Upload of {} refused before sending: {}", string, illegalArgumentException.getMessage());
            this.Z.status = illegalArgumentException.getMessage() == null ? "This profile cannot be shared as it is." : illegalArgumentException.getMessage();
            this.Z.build();
        }
    }

    void buildCloud() {
        if (this.experimental && !this.Z.platform.profilesAllowed()) {
            this.Z.heading("Experimental storage", "");
            this.Z.text("Experimental access is unavailable for this session.");
            return;
        }
        if (this.selected == null) {
            return;
        }
        String string = Profiles.text(this.selected, "name", 32);
        String string2 = "Updated " + Profiles.text(this.selected, "updatedAt", 40);
        if (!this.experimental) {
            this.Z.heading(string, PlatformModels.state(this.selected) + " \u00b7 " + string2);
            String string3 = Profiles.text(this.selected, "rejectionReason", 500);
            if (!string3.isBlank()) {
                this.Z.text("Review reason: " + string3);
            }
            this.Z.option("Copy share code", PlatformModels.shareCode(this.selected), () -> {
                this.Z.client().keyboard.setClipboard(PlatformModels.shareCode(this.selected));
                this.Z.status = "Copied";
            });
            this.Z.option("Import / download", "Preview it before saving locally", () -> this.fetchImport(PlatformModels.shareCode(this.selected)));
            this.Z.option("Regenerate share code", "Replace the code; the old one stops working", () -> this.D("regenerate", "Regenerate the share code?\nThe old code stops working immediately.", "Regenerate"));
            String string4 = this.selected.get("marketplaceState").getAsString();
            if (Set.of("private", "rejected").contains(string4)) {
                this.Z.option("Submit to Discover", "Send this revision for public review", () -> this.D("submit", "Submit to Discover?\nThis revision goes to public Marketplace review.", "Submit"));
            }
            if (Set.of("submitted", "approved", "rejected").contains(string4)) {
                this.Z.option("Withdraw Discover submission", "Take it out of the public Marketplace", () -> this.D("withdraw", "Withdraw this Discover submission?\nIt leaves the public Marketplace. Your share code keeps working.", "Withdraw"));
            }
            this.Z.divider();
            this.Z.option("Delete cloud config", "Remove it and revoke its share code", () -> this.D("delete", "Delete \u201c" + string + "\u201d from the cloud?\nIts share code is revoked. This cannot be undone.", "Delete"));
        } else {
            this.Z.heading(string, "Experimental storage \u00b7 " + string2);
            this.Z.option("Download preview", "Review the server copy before saving it", () -> this.Z.run("Downloading...", this.Z.platform.experimental("GET", this.f(), null, null), this::X));
            this.Z.option("Check revision", "Compare with the server's latest revision", () -> {
                String string2d = PlatformModels.identifier(this.selected, "revision");
                this.Z.run("Checking revision...", this.Z.platform.experimental("GET", this.f() + "/revision", null, null), jsonObject -> {
                    if (!string2d.equals(PlatformModels.identifier(jsonObject, "revision"))) {
                        this.Z.status = "Server revision changed. Review the refreshed item.";
                        this.refresh(true);
                    } else {
                        this.Z.status = "Server revision is unchanged.";
                    }
                });
            });
            if (this.selectedLocal == null) {
                this.selectedLocal = this.Z.configs.getActiveProfile();
            }
            this.Z.option("Replace server copy", "From saved \u201c" + this.selectedLocal + "\u201d (choose it in My Configs)", () -> this.Z.confirm("Replace the server copy?\nThe experimental copy is replaced with saved local config \u201c" + this.selectedLocal + "\u201d.", "Replace", this::M));
            this.Z.divider();
            this.Z.option("Delete experimental profile", "Remove the server copy", () -> this.Z.confirmDelete("Delete this experimental profile?\nThe server copy is removed. This cannot be undone.", "Delete", () -> this.Z.run("Deleting...", this.Z.platform.experimental("DELETE", this.f(), null, PlatformModels.identifier(this.selected, "revision")), jsonObject -> {
                PlatformProfiles.j(jsonObject);
                this.refresh(false);
            })));
        }
    }

    private String f() {
        return "/api/profiles/" + PlatformModels.identifier(this.selected, "id");
    }

    private void M() {
        try {
            JsonObject jsonObject2 = Profiles.upload(this.selectedLocal, this.Z.configs.readSavedProfile(this.selectedLocal), this.Z.registry());
            jsonObject2.addProperty("revision", PlatformModels.identifier(this.selected, "revision"));
            this.Z.run("Replacing server copy...", this.Z.platform.experimental("PUT", this.f(), jsonObject2, null), jsonObject -> {
                PlatformModels.identifier(jsonObject, "revision");
                this.refresh(false);
            });
        }
        catch (IOException iOException) {
            BlacklistLog.warn("Config", "Config operation failed: {}", iOException.toString());
            this.Z.status = "Could not read local profile.";
            this.Z.build();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            BlacklistLog.warn("Config", "Replacement of {} refused before sending: {}", this.selectedLocal, illegalArgumentException.getMessage());
            this.Z.status = illegalArgumentException.getMessage() == null ? "This profile cannot be shared as it is." : illegalArgumentException.getMessage();
            this.Z.build();
        }
    }

    private CompletableFuture<JsonObject> g(JsonObject jsonObject, String string) {
        if (!Set.of("regenerate", "submit", "withdraw", "delete").contains(string)) {
            throw new IllegalArgumentException("Unsupported config action");
        }
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("action", string);
        jsonObject2.addProperty("revision", PlatformModels.identifier(jsonObject, "revision"));
        return this.Z.platform.api.request("POST", "/api/configs/" + PlatformModels.identifier(jsonObject, "id") + "/actions", jsonObject2, true, null);
    }

    private void D(String string, String string2, String string3) {
        Runnable runnable = () -> this.Z.run("Updating cloud config...", this.g(this.selected, string), jsonObject -> {
            if (string.equals("delete")) {
                PlatformProfiles.j(jsonObject);
            } else {
                PlatformModels.shareCode(jsonObject);
                PlatformModels.state(jsonObject);
                PlatformModels.identifier(jsonObject, "revision");
            }
            if (string.equals("regenerate")) {
                this.Z.copied = PlatformModels.shareCode(jsonObject);
            }
            this.refresh(false);
        });
        if (string.equals("delete")) {
            this.Z.confirmDelete(string2, string3, runnable);
        } else {
            this.Z.confirm(string2, string3, runnable);
        }
    }

    private static void j(JsonObject jsonObject) {
        if (!Profiles.bool(jsonObject.get("deleted"))) {
            throw PlatformException.invalid();
        }
    }

    void refresh(boolean bl) {
        String string = this.Z.status;
        String string2 = this.selected == null ? "" : PlatformModels.identifier(this.selected, "id");
        this.Z.run("Loading cloud items...", this.experimental ? this.Z.platform.profiles() : this.Z.platform.api.get("/api/configs/mine?limit=100", true), jsonObject2 -> {
            this.items = PlatformModels.items(jsonObject2, this.experimental);
            this.selected = this.items.stream().filter(jsonObject -> PlatformModels.identifier(jsonObject, "id").equals(string2)).findFirst().orElse(null);
            this.Z.status = bl ? string : "Cloud items refreshed";
        });
    }

    void fetchImport(String string) {
        this.Z.run("Importing...", this.Z.platform.api.get("/api/configs/import/" + string, false), this::X);
    }

    private void X(JsonObject jsonObject) {
        try {
            this.preview = Profiles.preview(jsonObject, this.Z.registry());
            this.localName = this.preview.name();
            this.Z.scroll = 0;
            Diagnostics.event("Config", Diagnostics.Event.IMPORT_VALIDATED);
            this.Z.status = "Review before saving locally";
        }
        catch (IllegalArgumentException illegalArgumentException) {
            Diagnostics.event("Config", Diagnostics.Event.IMPORT_REJECTED);
            BlacklistLog.warn("Config", "Import rejected: {}", illegalArgumentException.getMessage());
            this.Z.status = illegalArgumentException.getMessage();
        }
    }

    void saveImport(boolean bl) {
        Profiles.safeName(this.localName);
        if (this.Z.configs.profileExists(this.localName) && !bl) {
            this.Z.confirm("Replace local \u201c" + this.localName + "\u201d?\nYour live settings stay unchanged until you load it.", "Replace", () -> this.saveImport(true));
            return;
        }
        try {
            this.Z.configs.importProfile(this.localName, this.preview.config(), bl, this.Z.registry());
            String string = this.localName;
            this.preview = null;
            this.Z.importing = false;
            this.selectedLocal = string;
            this.Z.offer("Saved as \u201c" + string + "\u201d\nLoad it now and replace your live settings?", "Load", () -> {
                this.Z.status = this.Z.configs.loadProfile(string) ? "Loaded local profile" : "Load failed. Config remains saved locally.";
                this.Z.build();
            }, "Not now");
        }
        catch (IOException iOException) {
            BlacklistLog.warn("Config", "Config operation failed: {}", iOException.toString());
            this.Z.status = "Could not save locally. Choose a different profile name and retry.";
            this.Z.build();
        }
    }

    private /* synthetic */ void a() {
        this.saveImport(false);
    }
    void export(String profile) {
        this.Z.confirm("Export saved config?\nThe file can contain keybinds, server names or other personal text. Review it before sharing.", "Continue", () -> {
            this.exportProfile = profile;
            this.filePath = "";
            this.exporting = true;
            this.Z.build();
        });
    }

    void browse(boolean save) {
        this.Z.fileTask("Opening file picker...", () -> {
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                var filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.json")).flip();
                String suggested = save ? exportProfile + ".json" : "";
                return save ? org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_saveFileDialog("Export config", suggested, filters, "JSON config")
                        : org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_openFileDialog("Import config", "", filters, "JSON config", false);
            } catch (LinkageError | RuntimeException unavailable) {
                throw new IllegalStateException("File picker unavailable; type or paste a path instead", unavailable);
            }
        }, result -> {
            if (result instanceof String selectedPath && !selectedPath.isBlank()) this.filePath = selectedPath;
            this.Z.status = result == null ? "File selection cancelled" : "Path selected";
        });
    }

    void previewFile() {
        if (filePath.isBlank()) throw new IllegalArgumentException("Choose a config file first");
        java.nio.file.Path path = java.nio.file.Path.of(filePath);
        var modules = this.Z.registry();
        this.Z.fileTask("Reading file...", () -> com.blacklist.config.ProfileFile.readFile(path, modules), result -> {
            this.preview = (Profiles.Preview) result;
            this.localName = this.preview.name();
            this.Z.importing = false;
            this.Z.status = "Review before saving locally";
        });
    }

    void exportFile() {
        if (filePath.isBlank()) throw new IllegalArgumentException("Choose an export destination first");
        java.nio.file.Path path = java.nio.file.Path.of(filePath);
        String profile = exportProfile;
        JsonObject config;
        try { config = this.Z.configs.readSavedProfile(profile); }
        catch (IOException ex) { throw new IllegalStateException("Could not read saved config", ex); }
        this.Z.fileTask("Exporting file...", () -> { com.blacklist.config.ProfileFile.exportFile(path, profile, config); return path; }, result -> {
            this.exporting = false;
            this.Z.status = "Exported to " + result;
        });
    }

}


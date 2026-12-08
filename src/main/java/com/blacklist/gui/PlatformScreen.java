/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.google.gson.JsonObject;
import com.blacklist.config.ProfileStore;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ConfigGrid;
import com.blacklist.gui.PlatformMarketplace;
import com.blacklist.gui.PlatformProfiles;
import com.blacklist.gui.ProfileServices;
import com.blacklist.gui.ScreenRequest;
import com.blacklist.gui.WorkspaceHost;
import com.blacklist.gui.WorkspaceView;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingChipLayout;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.Module;
import com.blacklist.platform.Diagnostics;
import com.blacklist.platform.Platform;
import com.blacklist.platform.PlatformException;
import com.blacklist.platform.PlatformModels;
import com.blacklist.platform.Profiles;
import com.blacklist.render.Animation;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.io.IOException;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class PlatformScreen
extends WorkspaceView {
    final Platform platform = Platform.INSTANCE;
    final ProfileStore configs = ProfileServices.store();
    final PlatformProfiles profiles = new PlatformProfiles(this);
    private final PlatformMarketplace L = new PlatformMarketplace(this);
    String status = "";
    String copied = "";
    String filter = "";
    boolean busy;
    boolean importing;
    private boolean G;
    private boolean d;
    private String V = "";
    private String b = "";
    private Runnable h;
    private Runnable s;
    private String I = "";
    private String B = "Confirm";
    private String C = "";
    private String E = "Cancel";
    private boolean H;
    private final List<Button> N = new ArrayList<Button>();
    private final List<Button> y = new ArrayList<Button>();
    private final Map<Button, List<Button>> Z = new LinkedHashMap<Button, List<Button>>();
    private TextField J;
    private TextField Y;
    private TextField T;
    private int Q;
    private int P;
    private int v = 62;
    private final Animation M = new Animation(0.0);
    private final ScreenRequest<Object> fileRequest = new ScreenRequest<>(runnable -> this.client().execute(runnable), this::e);
    private final ScreenRequest<JsonObject> g = new ScreenRequest(runnable -> this.client().execute(runnable), this::e);

    PlatformScreen(WorkspaceHost workspaceHost) {
        super("Configs");
        this.host = workspaceHost;
    }

    private boolean e() {
        return this.client().currentScreen == this.host.screen() && this.host.embeds(this);
    }

    List<Module> registry() {
        return ProfileServices.registry();
    }

    MinecraftClient client() {
        return this.host.client();
    }

    void addControl(Component component) {
        this.controls.add(component);
    }

    @Override
    protected void text(String string) {
        super.text(string);
    }

    Button button(String string, Runnable runnable) {
        return this.command(string, () -> {
            if (!this.busy) {
                this.K(runnable);
            }
        });
    }

    @Override
    protected Button option(String string, String string2, Runnable runnable) {
        return super.option(string, string2, () -> {
            if (!this.busy) {
                this.K(runnable);
            }
        });
    }

    Button footerButton(String string, Runnable runnable) {
        return this.footer(string, () -> {
            if (!this.busy) {
                this.K(runnable);
            }
        });
    }

    void heading(String string, String string2) {
        this.dialogTitle = string;
        this.dialogSubtitle = string2;
    }

    TextField field(String string, String string2, int n, Consumer<String> consumer) {
        TextField textField = new TextField(string, consumer, n);
        textField.value = string2;
        this.add(textField);
        return textField;
    }

    void entry(String string, String string2, boolean bl, Runnable runnable) {
        Button button = new Button(string, () -> {
            if (!this.busy) {
                this.copied = "";
                this.reveal();
                this.K(runnable);
            }
        });
        button.quiet = true;
        button.configCard = true;
        button.subtitle = string2;
        button.selected = string2.equals("Active");
        this.N.add(button);
        this.controls.add(button);
    }

    void cardAction(String string, Runnable runnable) {
        if (this.N.isEmpty()) {
            return;
        }
        Button button2 = this.N.getLast();
        Button button3 = new Button(string, () -> {
            if (!this.busy) {
                this.K(runnable);
            }
        });
        button3.primary = string.equals("Load") || string.equals("Update");
        button3.danger = string.equals("Delete");
        button3.configAction = true;
        this.Z.computeIfAbsent(button2, button -> new ArrayList()).add(button3);
        this.controls.add(button3);
    }

    private void H(String string, Runnable runnable) {
        Button button = new Button(string, () -> {
            if (!this.busy) {
                this.K(runnable);
            }
        });
        button.quiet = true;
        this.y.add(button);
        this.controls.add(button);
    }

    private void K(Runnable runnable) {
        try {
            runnable.run();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            this.status = illegalArgumentException.getMessage();
            BlacklistLog.warn("Config", "Config action rejected: {}", this.status);
            this.build();
        }
        catch (RuntimeException runtimeException) {
            this.status = "The operation could not be completed. Try again.";
            BlacklistLog.error("Config", "Config action failed", runtimeException);
            this.build();
        }
    }

    @Override
    protected void build() {
        this.clear();
        this.N.clear();
        this.y.clear();
        this.Z.clear();
        this.T = null;
        this.Y = null;
        this.dialog = this.G || this.importing || this.profiles.exporting || this.profiles.preview != null || this.h != null || !this.V.isEmpty() || this.h();
        this.tab("My Configs", !this.d, () -> this.switchPage("My Configs"));
        this.J = new TextField(this.d ? "Search this page of configs..." : "Search configs...", string -> {
            if (this.d) {
                this.L.marketplaceQuery = string;
                this.L.filterAt = System.currentTimeMillis() + 180L;
            } else {
                this.filter = string;
                this.a();
            }
        }, 80);
        this.J.value = this.d ? this.L.marketplaceQuery : this.filter;
        this.controls.add(this.J);
        if (!this.d) {
            this.H("Save as new config", () -> this.named("New", ""));
            this.H("Import config", () -> {
                this.importing = true;
                this.scroll = 0;
                this.build();
                if (this.T != null) {
                    this.focus(this.T);
                }
            });
            this.H("Reset config", this.profiles::confirmReset);
        } else {
            this.H("Refresh", this.L::refresh);
            this.H("Previous", () -> {
                if (this.L.marketOffset > 0) {
                    this.L.marketOffset = Math.max(0, this.L.marketOffset - 30);
                    this.L.refresh();
                }
            });
            this.H("Next", () -> {
                if (this.L.marketOffset + 30 < this.L.marketTotal) {
                    this.L.marketOffset += 30;
                    this.L.refresh();
                }
            });
            this.y.get((int)1).enabled = this.L.marketOffset > 0;
            boolean bl = this.y.get((int)2).enabled = this.L.marketOffset + 30 < this.L.marketTotal;
        }
        if (this.d) {
            this.L.buildEntries();
        } else {
            this.profiles.buildEntries();
        }
        if (this.G) {
            this.heading("Shared configs", "");
            this.option("Refresh shared", "Add your uploaded configs to this list", () -> {
                this.G = false;
                this.profiles.refresh(false);
            });
            if (this.platform.profilesAllowed()) {
                this.option(this.profiles.experimental ? "Regular storage" : "Experimental storage", this.profiles.experimental ? "Show your regular shared configs" : "Show configs in experimental storage", () -> {
                    this.G = false;
                    this.R();
                });
            }
        } else if (this.h != null) {
            int n = this.I.indexOf(10);
            this.heading(n < 0 ? this.I : this.I.substring(0, n), "");
            if (n >= 0) {
                this.text(this.I.substring(n + 1));
            }
            this.footerButton(this.E, () -> {
                this.s = null;
                this.h = null;
                this.build();
            });
            if (this.s != null) {
                this.footerButton(this.C, () -> this.T(this.s));
            }
            Component component = this.footerButton(this.B, () -> this.T(this.h));
            ((Button)component).primary = true;
            ((Button)component).danger = this.H;
        } else if (this.profiles.preview != null) {
            this.profiles.buildPreview();
        } else if (this.importing || this.profiles.exporting) {
            boolean export = this.profiles.exporting;
            this.heading(export ? "Export config" : "Import config", export ? "Choose a new file. Existing files are never overwritten." : "Choose a JSON file. Nothing loads until you confirm.");
            this.T = this.profiles.buildImport();
            this.option("Browse...", "Or paste a file path above", () -> this.profiles.browse(export));
            this.footerButton("Cancel", () -> {
                this.importing = false;
                this.profiles.exporting = false;
                this.build();
            });
            this.footerButton(export ? "Export" : "Preview", export ? this.profiles::exportFile : this.profiles::previewFile).primary = true;
        } else if (!this.V.isEmpty()) {
            switch (this.V) {
                case "New": {
                    this.heading("Save as new config", "Saves your current settings. Nothing is loaded.");
                    break;
                }
                case "Duplicate": {
                    this.heading("Duplicate \u201c" + this.profiles.selectedLocal + "\u201d", "Name the copy.");
                    break;
                }
                default: {
                    this.heading(this.V + " \u201c" + this.profiles.selectedLocal + "\u201d", "");
                }
            }
            this.Y = this.field("Config name", this.b, 32, string -> {
                this.b = string;
            });
            this.footerButton("Cancel", () -> {
                this.V = "";
                this.build();
            });
            this.footerButton((String)(this.V.equals((Object)"Rename") ? "Rename" : "Save"), (Runnable)this::o).primary = true;
        } else if (this.d) {
            this.L.buildDetail();
        } else {
            this.profiles.buildDetail();
        }
        this.title = this.d ? "Discover" : "My Configs";
        for (Component component : this.controls) {
            if (component instanceof SectionHeading) continue;
            component.enabled = component.enabled & !this.busy;
        }
        if (this.frame != null) {
            this.layout();
        }
    }

    private void R() {
        this.profiles.experimental = !this.profiles.experimental;
        this.profiles.clearSelection();
        this.profiles.items = List.of();
        this.profiles.refresh(false);
    }

    void refreshSearch() {
        this.a();
    }

    private void a() {
        boolean bl = this.J != null && this.J.focused;
        this.Q = 0;
        this.build();
        if (bl) {
            this.focus(this.J);
        }
    }

    void named(String string, String string2) {
        this.V = string;
        this.b = string2;
        this.scroll = 0;
        this.build();
        if (this.Y != null) {
            this.focus(this.Y);
        }
    }

    private void o() {
        this.host.rememberView();
        String string = Profiles.safeName(this.b);
        try {
            if (this.V.equals("Rename")) {
                this.configs.renameProfile(this.profiles.selectedLocal, string);
            } else if (this.V.equals("Duplicate")) {
                this.configs.duplicateProfile(this.profiles.selectedLocal, string);
            } else {
                this.configs.saveCurrentAs(string, false);
            }
            this.profiles.selectedLocal = string;
            this.V = "";
            this.status = "Saved " + string;
            this.build();
        }
        catch (IOException iOException) {
            this.status = iOException.getMessage();
            BlacklistLog.warn("Config", "Config {} failed: {}", this.V, iOException.toString());
            this.build();
        }
    }

    void switchPage(String string) {
        if (this.busy) {
            return;
        }
        this.reveal();
        this.d = false;
        this.profiles.preview = null;
        this.importing = false;
        this.G = false;
        this.V = "";
        this.h = null;
        this.L.clearSelection();
        this.Q = 0;
        this.scroll = 0;
        this.copied = "";
        this.status = "";
        BlacklistLog.info("GUI", "Configs switched to {}", this.d ? "Discover" : "My Configs");
        if (this.d && !this.L.marketLoaded) {
            this.L.refresh();
        } else {
            this.build();
        }
    }

    boolean marketplaceGrid() {
        return this.d && !this.dialog;
    }

    void confirm(String string, String string2, Runnable runnable) {
        this.choose(string, string2, runnable, "", null);
    }

    void confirmDelete(String string, String string2, Runnable runnable) {
        this.choose(string, string2, runnable, "", null);
        this.H = true;
        this.build();
    }

    void choose(String string, String string2, Runnable runnable, String string3, Runnable runnable2) {
        this.I = string;
        this.B = string2;
        this.h = runnable;
        this.H = false;
        this.E = "Cancel";
        this.C = string3;
        this.s = runnable2;
        this.scroll = 0;
        this.build();
    }

    void offer(String string, String string2, Runnable runnable, String string3) {
        this.choose(string, string2, runnable, "", null);
        this.E = string3;
        this.build();
    }

    private void T(Runnable runnable) {
        this.s = null;
        this.h = null;
        this.importing = false;
        runnable.run();
    }

    void run(String string, CompletableFuture<JsonObject> completableFuture, Consumer<JsonObject> consumer) {
        if (this.busy) {
            completableFuture.cancel(true);
            return;
        }
        this.busy = true;
        this.status = string;
        this.build();
        Diagnostics.event("API", Diagnostics.Event.REQUEST_STARTED);
        this.g.start(completableFuture, (jsonObject, throwable) -> {
            this.busy = false;
            if (throwable != null) {
                Diagnostics.event("API", Diagnostics.Event.REQUEST_FAILED);
                this.status = this.platform.message((Throwable)throwable);
                BlacklistLog.warn("API", "Config request failed: {}", this.status);
                PlatformException platformException = Platform.error(throwable);
                if (platformException.code().equals("REVISION_CONFLICT") && !string.equals("Loading cloud items...")) {
                    this.profiles.refresh(true);
                    return;
                }
                if (platformException.status() == 403 && this.profiles.experimental) {
                    this.profiles.denied();
                }
                if (platformException.status() == 401 || platformException.status() == 503 || platformException.code().equals("NETWORK")) {
                    this.platform.refreshStatus();
                }
            } else {
                try {
                    consumer.accept((JsonObject)jsonObject);
                    Diagnostics.event("API", Diagnostics.Event.REQUEST_SUCCEEDED);
                }
                catch (RuntimeException runtimeException) {
                    this.status = "Invalid server response. Nothing was loaded locally.";
                    BlacklistLog.warn("API", "Invalid config response: {}", runtimeException.toString());
                }
            }
            this.build();
        });
    }

    void fileTask(String message, java.util.concurrent.Callable<?> work, java.util.function.Consumer<Object> success) {
        if (this.busy) return;
        this.busy = true;
        this.status = message;
        this.build();
        CompletableFuture<Object> future = CompletableFuture.supplyAsync(() -> {
            try { return work.call(); }
            catch (Exception ex) { throw new java.util.concurrent.CompletionException(ex); }
        });
        this.fileRequest.start(future, (result, failure) -> {
            this.busy = false;
            if (failure != null) {
                Throwable cause = failure instanceof java.util.concurrent.CompletionException && failure.getCause() != null ? failure.getCause() : failure;
                this.status = cause instanceof java.nio.file.FileAlreadyExistsException ? "File already exists. Choose a new name." : "File operation failed: " + cause.getMessage();
                BlacklistLog.warn("Config", "Offline file operation failed: {}", cause.toString());
            } else success.accept(result);
            this.build();
        });
    }

    @Override
    protected boolean showTitle() {
        return false;
    }

    @Override
    protected boolean contentShown() {
        return this.dialog;
    }

    @Override
    protected int bodyTop() {
        return this.frame.bodyTop() + this.v;
    }

    private int i() {
        return this.frame.right();
    }

    private boolean h() {
        return this.d ? this.L.selected != null : this.profiles.selected != null || this.profiles.selectedLocal != null;
    }

    @Override
    protected void layout() {
        int n = this.frame.contentX();
        int n2 = this.frame.right() - n;
        int n3 = Math.min(68, Math.max(1, n2 - 60));
        int n4 = Math.min(180, Math.max(1, n2 - n3));
        this.J.bounds(n + n3, this.frame.bodyTop(), n4);
        this.J.height = 20;
        SettingChipLayout.Layout layout = SettingChipLayout.pack(n2, this.y.stream().map(button -> FontManager.uiWidth(button.label, FontManager.Role.HELP) + 12).toList());
        this.v = 27 + layout.height() + 8;
        for (int i = 0; i < this.y.size(); ++i) {
            Button button2 = this.y.get(i);
            SettingChipLayout.Cell cell = layout.cells().get(i);
            button2.configAction = true;
            button2.bounds(n + cell.x(), this.frame.bodyTop() + 27 + cell.y(), cell.width());
            button2.height = 24;
        }
        super.layout();
        ConfigGrid configGrid = ConfigGrid.calculate(n2, this.N.size());
        int n5 = Math.max(1, this.frame.bottom() - this.bodyTop());
        this.P = configGrid.height();
        this.Q = Math.clamp((long)this.Q, 0, Math.max(0, this.P - n5));
        int n6 = (int)Math.round(this.M.to(this.Q, 150));
        for (int i = 0; i < this.N.size(); ++i) {
            Button button3 = this.N.get(i);
            button3.bounds(n + configGrid.x(i), this.bodyTop() + configGrid.y(i) - n6, configGrid.cardWidth());
            button3.height = 48;
            List<Button> list = this.Z.getOrDefault(button3, List.of());
            PlatformScreen.layoutCardActions(button3, list);
        }
    }

    static void layoutCardActions(Button button2, List<Button> list) {
        int n = list.stream().mapToInt(button -> button.danger ? 36 : 46).sum();
        int n2 = Math.max(0, list.size() - 1) * 4;
        int n3 = button2.width - Button.configCardInset(button2.width) - 6 - n2;
        double d = Math.min(1.0, (double)Math.max(1, n3) / (double)Math.max(1, n));
        int n4 = list.stream().mapToInt(button -> Math.max(1, (int)((double)(button.danger ? 36 : 46) * d))).sum() + n2;
        int n5 = button2.x + button2.width - 6 - n4;
        for (Button button3 : list) {
            int n6 = Math.max(1, (int)((double)(button3.danger ? 36 : 46) * d));
            button3.bounds(n5, button2.y + 31, n6);
            button3.height = 14;
            button3.visible = button2.visible;
            n5 += n6 + 4;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    protected void renderExtra(DrawContext drawContext, int n, int n2) {
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis("Configs", Math.max(1, this.J.x - this.frame.contentX() - 6), FontManager.Role.TITLE), this.frame.contentX(), this.frame.bodyTop() + 3, Theme.TEXT, FontManager.Role.TITLE);
        this.J.render(drawContext, n, n2);
        for (Button object : this.y) {
            object.render(drawContext, n, n2);
        }
        drawContext.enableScissor(this.frame.contentX(), this.bodyTop(), this.i(), this.frame.bottom());
        try {
            int n3 = n2 >= this.bodyTop() && n2 < this.frame.bottom() ? n : -1;
            for (Button button : this.N) {
                if (button.y + button.height <= this.bodyTop() || button.y >= this.frame.bottom()) continue;
                button.render(drawContext, n3, n2);
                for (Button button2 : this.Z.getOrDefault(button, List.of())) {
                    button2.render(drawContext, n3, n2);
                }
            }
        }
        finally {
            drawContext.disableScissor();
        }
        GlassUi.scrollbar(drawContext, this.i() - 3, this.bodyTop(), Math.max(1, this.frame.bottom() - this.bodyTop()), this.P, (int)Math.round(this.M.value()));
        if (this.N.isEmpty()) {
            FontManager.uiDraw(drawContext, this.busy ? "Loading..." : "No configs found", this.frame.contentX() + 8, this.bodyTop() + 8, Theme.MUTED);
        }
    }

    @Override
    protected boolean accepts(Component component, double d, double d2) {
        if (this.N.contains(component) && this.Z.getOrDefault(component, List.of()).stream().anyMatch(button -> button.contains(d, d2))) {
            return false;
        }
        if (this.N.contains(component) || this.Z.values().stream().anyMatch(list -> list.contains(component))) {
            return !this.dialog && component.contains(d, d2) && d2 >= (double)this.bodyTop() && d2 < (double)this.frame.bottom() && d < (double)this.i();
        }
        return super.accepts(component, d, d2);
    }

    @Override
    protected void focusChanged(Component component) {
        if (this.N.contains(component) || this.Z.values().stream().anyMatch(list -> list.contains(component))) {
            if (component.y < this.bodyTop()) {
                this.Q -= this.bodyTop() - component.y;
            } else if (component.y + component.height > this.frame.bottom()) {
                this.Q += component.y + component.height - this.frame.bottom();
            }
            this.M.reset(this.Q);
            this.layout();
        } else {
            super.focusChanged(component);
        }
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (!this.modal() && (this.frame.columns() || !this.h()) && d >= (double)this.frame.contentX() && d < (double)this.i() && d2 >= (double)this.bodyTop() && d2 < (double)this.frame.bottom()) {
            this.Q -= (int)(d4 * 27.0);
            this.layout();
            return true;
        }
        return super.mouseScrolled(d, d2, d3, d4);
    }

    @Override
    protected void dismissDialog() {
        if (!this.dialog || this.busy) {
            return;
        }
        if (this.h() && !this.G && this.h == null && this.profiles.preview == null && !this.importing && this.V.isEmpty()) {
            this.profiles.selected = null;
            this.profiles.selectedLocal = null;
            this.L.clearSelection();
        } else if (this.G) {
            this.G = false;
        } else if (this.h != null) {
            this.s = null;
            this.h = null;
        } else if (this.profiles.preview != null) {
            this.profiles.preview = null;
        } else {
            this.importing = false;
            this.V = "";
        }
        this.build();
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == 256 && this.dialog && !this.busy) {
            this.dismissDialog();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    public void tick() {
        this.L.tick();
    }

    @Override
    void suspend() {
        this.busy = false;
        this.g.cancel();
        this.fileRequest.cancel();
        this.profiles.exporting = false;
        super.suspend();
    }

    private /* synthetic */ void V() {
        this.profiles.fetchImport(PlatformModels.code(this.profiles.code));
    }
}


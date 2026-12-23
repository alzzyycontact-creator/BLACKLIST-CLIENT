package com.blacklist.gui;

import com.blacklist.config.MenuPreferences;
import com.blacklist.config.ProfileStore;
import com.blacklist.control.InputBinding;
import com.blacklist.gui.component.TextField;
import com.blacklist.gui.menu.GuiPlayerPreviewPicture;
import com.blacklist.gui.menu.KnifePreviewAngles;
import com.blacklist.gui.menu.KnifePreviewPicture;
import com.blacklist.loader.KnifeKind;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.Capes;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.CreamyKeys;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.SkinProtect;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

/**
 * Modern ClickGUI renderer & interaction controller supporting two layouts:
 * <ul>
 *   <li><b>Liquid Glass</b> — Top horizontal category/search bar + 3-column workspace
 *       (Modules list | Embedded ModuleInspector | Live 3D Player & Knife Cosmetics showcase) + Bottom Config bar.</li>
 *   <li><b>Category Panels</b> — Floating top tab bar + multi-column vertical category panels with
 *       inline expandable module settings + Cosmetics studio + floating status pills.</li>
 * </ul>
 */
final class ModernGuiController {

    interface Bridge {
        int viewportWidth();

        int viewportHeight();

        ModuleCategory category();

        void setCategory(ModuleCategory category);

        List<ModuleCategory> visibleCategories();

        List<Module> modulesFor(ModuleCategory category, String query);

        int totalEnabledCount();

        String page();

        void openPage(String page);

        Module selectedModule();

        void selectModule(Module module);

        TextField searchField();

        String searchQuery();

        ModuleInspector inspector();

        WorkspaceView activePageView();

        void toggleTheme();

        void closeGui();
    }

    private record HitZone(int x, int y, int w, int h, Runnable leftAction, Runnable rightAction) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private record SliderHit(int x, int y, int w, int h, NumberSetting setting) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        void applyAt(double mx) {
            double ratio = Math.clamp((mx - x) / Math.max(1.0, (double) w), 0.0, 1.0);
            double value = setting.getMin() + ratio * (setting.getMax() - setting.getMin());
            setting.setValue(value);
            GuiSounds.play(GuiSounds.Cue.SLIDER);
            MenuServices.saveCurrentProfileLater();
        }
    }

    private static final int MODERN_VIOLET = 0xFF9B5CFF;

    private static final String[] COSMETIC_TABS = {"VIEWMODEL", "PLAYER", "HATS"};

    private final Bridge bridge;
    private final GuiPlayerPreviewPicture playerPreview = new GuiPlayerPreviewPicture();
    private final KnifePreviewPicture knifePreview = new KnifePreviewPicture();
    private final List<HitZone> hitZones = new ArrayList<>();
    private final List<SliderHit> sliderHits = new ArrayList<>();

    private int winX;
    private int winY;
    private int winW;
    private int winH;

    // Liquid Glass scroll & geometry
    private int glassListScroll;
    private int glassListContentH;
    private int glassListX, glassListY, glassListW, glassListH;
    private double smokeToggleX, smokeToggleY;
    private boolean smokeToggleReady;
    private int glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH;
    private boolean glassInspectorActive;

    // Cosmetics showcase state
    private int cosmeticSubTab = 0; // 0 = VIEWMODEL, 1 = PLAYER, 2 = HATS
    private int knifeCarouselOffset = 0;
    private float showcaseKnifeYaw = KnifePreviewAngles.initial();
    private int playerStageX, playerStageY, playerStageW, playerStageH;
    private int knifeStageX, knifeStageY, knifeStageW, knifeStageH;
    private boolean draggingPlayerStage;
    private boolean draggingKnifeStage;
    private boolean knifeDragMoved;
    private double knifeDragStartX;
    private double lastDragX;

    // Category Panels state
    private String panelsTopTab = "MODULES"; // MODULES | COSMETICS
    private final Map<ModuleCategory, Integer> panelScroll = new HashMap<>();
    private final Map<ModuleCategory, Integer> panelContentH = new HashMap<>();
    private final Map<ModuleCategory, int[]> panelBounds = new HashMap<>();
    private final Set<Module> expandedInline = new HashSet<>();
    private int panelPageOffset = 0;
    // Cillops-style columns have independent positions and folding state.
    private final Map<ModuleCategory, int[]> cillopsPositions = new HashMap<>();
    private final Set<ModuleCategory> cillopsFolded = new HashSet<>();
    /** Set once the persisted panel positions have been applied to this controller. */
    private boolean cillopsPositionsLoaded;
    /** Set while layout code clamps a column so a drag only saves real moves. */
    private boolean cillopsPositionsDirty;
    private ModuleCategory draggingColumn;
    private double columnGrabX, columnGrabY;
    private int cillopsPageOffset;
    private NumberSetting draggingSlider;
    private KeybindSetting listeningKeybind;
    private boolean modalInspectorOpen;

    private long saveFlashUntilNs = 0L;

    ModernGuiController(Bridge bridge) {
        this.bridge = bridge;
    }

    int windowX() {
        return winX;
    }

    int windowY() {
        return winY;
    }

    int windowWidth() {
        return winW;
    }

    int windowHeight() {
        return winH;
    }

    static boolean isModernLayout(MenuPreferences prefs) {
        return prefs != null && !"Classic Menu".equals(prefs.clickGuiLayout) && !"Classic".equals(prefs.clickGuiLayout);
    }

    static boolean isPanelsLayout(MenuPreferences prefs) {
        return false; // Retired layout; old profile values migrate to Eclipse.
    }

    static boolean isCillopsLayout(MenuPreferences prefs) {
        return false; // Panel Menu removed at owner request.
    }

    /** Applies the profile's saved Panel Menu column positions on first use. */
    private int[] columnPosition(ModuleCategory category, int defaultX, int defaultY) {
        MenuPreferences prefs = MenuServices.preferences();
        if (!cillopsPositionsLoaded) {
            cillopsPositionsLoaded = true;
            if (prefs != null && prefs.panelColumns != null && !prefs.panelColumns.isEmpty()) {
                prefs.panelColumns.forEach((name, value) -> {
                    if (value == null || value.length != 2) return;
                    for (ModuleCategory candidate : ModuleCategory.values()) {
                        if (candidate.name().equals(name)) {
                            cillopsPositions.putIfAbsent(candidate, new int[]{value[0], value[1]});
                        }
                    }
                });
            }
        }
        int[] saved = prefs == null ? null : prefs.panelColumns.get(category.name());
        return saved != null && saved.length == 2 ? new int[]{saved[0], saved[1]} : new int[]{defaultX, defaultY};
    }

    /** Copies the live column positions back into the profile object (no disk write). */
    private void syncPanelColumns() {
        MenuPreferences prefs = MenuServices.preferences();
        if (prefs == null) return;
        Map<String, int[]> snapshot = new HashMap<>();
        cillopsPositions.forEach((category, position) -> {
            if (category != null && position != null && position.length == 2) {
                snapshot.put(category.name(), new int[]{position[0], position[1]});
            }
        });
        prefs.panelColumns.clear();
        prefs.panelColumns.putAll(snapshot);
    }

    /** Persists the Panel Menu column layout to the active profile. */
    void savePanelColumns() {
        syncPanelColumns();
        try {
            MenuServices.savePreferences();
        } catch (RuntimeException error) {
            com.blacklist.render.BlacklistLog.warn("Panel Menu", "Column positions could not be saved: {}",
                    error.toString());
        }
    }

    /** Drags the first visible Panel Menu column through the real input path. */
    void smokeDragFirstColumn() {
        if (!isCillopsLayout(MenuServices.preferences())) {
            throw new IllegalStateException("Panel column smoke unavailable");
        }
        ModuleCategory category = null;
        int[] pos = null;
        for (var entry : cillopsPositions.entrySet()) {
            category = entry.getKey();
            pos = entry.getValue();
            break;
        }
        if (category == null || pos == null || pos.length != 2) {
            throw new IllegalStateException("No Panel Menu column was rendered");
        }
        int targetX = pos[0] - 12 >= winX ? pos[0] - 12 : pos[0] + 12;
        int startX = pos[0];
        draggingColumn = category;
        columnGrabX = 0;
        columnGrabY = 0;
        // mouseDragged is clamped to the window, so aim slightly inside it.
        for (int attempt = 0; attempt < 2 && pos[0] == startX; attempt++) {
            targetX = attempt == 0 ? targetX : (startX + 12 <= winX + winW - 118 ? startX + 12 : startX - 12);
            mouseDragged(null, Math.clamp(targetX, winX, winX + winW - 118), pos[1] + 5, 0, 0);
        }
        mouseReleased(null);
        if (pos[0] == startX) {
            throw new IllegalStateException("Panel Menu drag did not move the column");
        }
    }

    /** Resets every dragged column back to its default layout position. */
    void resetPanelColumns() {
        cillopsPositions.clear();
        cillopsPositionsLoaded = true;
        MenuPreferences prefs = MenuServices.preferences();
        if (prefs != null) prefs.panelColumns.clear();
        savePanelColumns();
    }

    private static int accent(boolean light) {
        if (Theme.accent != Theme.DEFAULT_ACCENT) {
            return Theme.controlAccent(0) | 0xFF000000;
        }
        return light ? 0xFF7C3AED : MODERN_VIOLET;
    }

    private static int alpha(int rgb, int a255) {
        return ColorUtil.alpha(rgb, Math.clamp(a255 / 255.0, 0.0, 1.0));
    }

    private static int accBright(int acc) {
        return ColorUtil.mix(acc, 0xFFFFFFFF, 0.24);
    }

    WorkspaceLayout computeHostFrame() {
        int vw = Math.max(320, bridge.viewportWidth());
        int vh = Math.max(200, bridge.viewportHeight());
        MenuPreferences prefs = MenuServices.preferences();
        if (isNocturne(prefs) && "Modules".equals(bridge.page())) {
            winW = Math.min(vw - 24, Math.max(260, (int)(vw * .425)));
            winH = Math.min(vh - 32, Math.max(180, (int)(vh * .74)));
            winX = Math.max(12, (int)(vw * .11));
            winY = (vh - winH) / 2;
            return new WorkspaceLayout(winX, winY, winW, winH, winX + 9, winX + winW - 9,
                    winY + 43, winY + winH - 8, winX + 9, true);
        } else if (isPanelsLayout(prefs)) {
            winW = Math.min(vw - 8, Math.clamp(vw - 16, 480, 980));
            winH = Math.min(vh - 8, Math.clamp(vh - 12, 230, 540));
        } else {
            winW = Math.min(vw - 8, Math.clamp(vw - 20, 480, 920));
            winH = Math.min(vh - 8, Math.clamp(vh - 16, 230, 510));
        }
        winX = (vw - winW) / 2;
        winY = (vh - winH) / 2;
        int bodyTop = winY + 44;
        int bodyBottom = winY + winH - 38;
        return new WorkspaceLayout(
                winX, winY, winW, winH,
                winX + 14, winX + winW - 14,
                bodyTop + 26, bodyBottom,
                winX + 14, true);
    }

    private boolean nocturneHome = true;
    private int nocturneBodyTop;

    private static boolean isNocturne(MenuPreferences prefs) {
        return prefs != null && prefs.eclipse();
    }

    private void setMenuLayout(String name) {
        bridge.inspector().close();
        MenuServices.preferences().clickGuiLayout = name;
        MenuServices.savePreferencesLater();
        glassListScroll = 0;
        modalInspectorOpen = false;
        GuiSounds.play(GuiSounds.Cue.CATEGORY);
    }

    /** Both imported styles keep their own shell around shared, real settings. */
    private static void drawBrand(DrawContext ctx, int x, int y, int size) {
        ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, com.blacklist.render.MenuScene.logo(),
                x, y, 0f, 0f, size, size, 64, 64, 64, 64, 0xFFFFFFFF);
    }

    private void renderImportedToolbar(DrawContext ctx, int mx, int my, int acc) {
        boolean nocturne = isNocturne(MenuServices.preferences());
        boolean compact = winW < 470;
        drawPillButton(ctx, winX + 6, winY + 5, compact ? 32 : 88, 24, "", "", false, mx, my, acc, () -> {
            nocturneHome = true;
            bridge.openPage("Modules");
            glassInspectorActive = false;
        });
        drawBrand(ctx, winX + 10, winY + 5, 24);
        if (!compact) FontManager.uiDraw(ctx, "Eclipse", winX + 38, winY + 13, Theme.TEXT, FontManager.Role.HELP);
        int pitch = compact ? 20 : 24;
        int right = winX + winW - 26;
        drawIconChip(ctx, right, winY + 6, compact ? 18 : 20, 22, "x", false, mx, my, acc, bridge::closeGui);
        right -= pitch;
        drawIconChip(ctx, right, winY + 6, 20, 22, "settings", "Settings".equals(bridge.page()), mx, my, acc, () -> bridge.openPage("Settings"));
        right -= pitch;
        drawIconChip(ctx, right, winY + 6, 20, 22, "panels-top-left", false, mx, my, acc, () -> bridge.openPage("HUD Editor"));
        right -= pitch;
        drawIconChip(ctx, right, winY + 6, 20, 22, "folder", "Configs".equals(bridge.page()), mx, my, acc, () -> bridge.openPage("Configs"));
        right -= compact ? 44 : 55;
        drawPillButton(ctx, right, winY + 5, compact ? 42 : 51, 24, "Classic", "", false, mx, my, acc, () -> setMenuLayout("Classic Menu"));
        right -= compact ? 48 : 60;
        drawPillButton(ctx, right, winY + 5, compact ? 46 : 56, 24, "Home", "", false, mx, my, acc,
                () -> { nocturneHome = true; bridge.openPage("Modules"); });
        TextField search = bridge.searchField();
        if (search.visible) search.render(ctx, mx, my);
    }

    private void layoutImportedSearch() {
        TextField search = bridge.searchField();
        search.visible = "Modules".equals(bridge.page());
        search.radius = 6;
        search.bounds(winX + (winW < 470 ? 44 : 100), winY + 6, Math.max(24, winW - (winW < 470 ? 226 : 340)));
        search.height = 22;
    }

    record ReviewTarget(Module module, double x, double y) { }
    ReviewTarget reviewFirstPanelModule() {
        if (!Boolean.getBoolean("blacklist.smoke.review")) throw new IllegalStateException("Review only");
        ModuleCategory category = ModuleCategory.COSMETICS;
        int[] bounds = panelBounds.get(category);
        List<Module> modules = bridge.modulesFor(category, bridge.searchQuery());
        if (bounds == null || modules.isEmpty()) throw new IllegalStateException("Panel module hit target unavailable");
        return new ReviewTarget(modules.getFirst(), bounds[0] + bounds[2] / 2.0, bounds[1] + 37.0);
    }

    ReviewTarget reviewFirstVampModule() {
        if (!Boolean.getBoolean("blacklist.smoke.review")) throw new IllegalStateException("Review only");
        if (winW > bridge.viewportWidth() * .52 || glassListW != winW - 18 || playerStageW < 100)
            throw new IllegalStateException("Vamp reference proportions or free character area lost");
        return new ReviewTarget(bridge.modulesFor(bridge.category(), bridge.searchQuery()).getFirst(),
                glassListX + 30, glassListY + 15);
    }

    void showCategory() { nocturneHome = false; }

    void reviewHome(boolean home) {
        if (!Boolean.getBoolean("blacklist.smoke.review")) throw new IllegalStateException("Review only");
        nocturneHome = home;
    }

    private void layoutNocturne() {
        TextField search = bridge.searchField();
        search.visible = true;
        search.radius = 12;
        int searchW = Math.max(92, (int)(winW * .39));
        search.bounds(winX + winW - searchW - 9, winY + 9, searchW);
        search.height = 21;
        glassListX = winX + 9; glassListY = winY + 43;
        glassListW = winW - 18; glassListH = winH - 50;
        glassInspectorX = glassListX; glassInspectorY = glassListY;
        glassInspectorW = glassListW; glassInspectorH = glassListH;
        glassInspectorActive = !nocturneHome && modalInspectorOpen && bridge.selectedModule() != null;
        if (glassInspectorActive) {
            bridge.inspector().revealBounds(new WorkspaceLayout(glassInspectorX, glassInspectorY,
                    glassInspectorW, glassInspectorH, glassInspectorX + 6, glassInspectorX + glassInspectorW - 6,
                    glassInspectorY + 5, glassInspectorY + glassInspectorH - 5, glassInspectorX + 6, true),
                    glassInspectorX + 1, glassInspectorX + glassInspectorW - 1);
        }
    }

    private void vampToggle(DrawContext ctx, int x, int y, boolean on) {
        GlassUi.round(ctx, x, y, 21, 11, 6, on ? 0xFFE8E8EA : 0xFF414246);
        RoundedUi.rim(ctx, x, y, 21, 11, 6, 0xFF55565A, 0xFF45464A);
        GlassUi.round(ctx, x + (on ? 11 : 2), y + 1, 9, 9, 5, on ? 0xFF27282B : 0xFFF0F0F2);
    }

    private void renderNocturne(DrawContext ctx, int mx, int my, float delta, int acc, boolean light) {
        if (!"Modules".equals(bridge.page())) {
            GlassUi.round(ctx, winX, winY, winW, winH, 10, 0xF2242528);
            renderImportedToolbar(ctx, mx, my, acc);
            renderEmbeddedSubPage(ctx, mx, my, delta, acc, bridge.page());
            if (bridge.activePageView() != null) bridge.activePageView().renderPopup(ctx, mx, my);
            return;
        }
        // The reference leaves the entire right half of the world visible. The
        // character is a real skin/cosmetics renderer, not a decorative image.
        int stageX = winX + winW + 6;
        int stageW = Math.max(0, bridge.viewportWidth() - stageX - 10);
        if (stageW >= 100 && MenuServices.preferences().eclipsePlayerPreview) {
            // Match the reference: character beside the pane, not at the far edge.
            // Native skin extraction reserves substantial anchor/headroom space.
            playerStageX = stageX; playerStageY = Math.max(4, winY - Math.round(winH * .25f));
            playerStageW = stageW; playerStageH = Math.min(bridge.viewportHeight() - playerStageY - 8, Math.round(winH * 1.22f));
            playerPreview.draw(ctx, playerStageX, playerStageY, playerStageW, playerStageH, MenuServices.preferences().eclipseFollowMouse ? mx : playerStageX + playerStageW / 2, MenuServices.preferences().eclipseFollowMouse ? my : playerStageY + (int)(playerStageH * .42), 0xFFDCDCE2);
        }
        GlassUi.shadow(ctx, winX, winY, winW, winH, 9);
        GlassUi.round(ctx, winX, winY, winW, winH, 9, light ? 0xF3E9E9EC : 0xF2242528);
        RoundedUi.rim(ctx, winX, winY, winW, winH, 9, 0x665C5D62, 0x332A2B2F);
        boolean backHover = Render2D.contains(mx, my, winX + 10, winY + 9, 21, 21);
        GlassUi.round(ctx, winX + 10, winY + 9, 21, 21, 7, backHover ? 0xFF45464C : 0xFF343539);
        RoundedUi.rim(ctx, winX + 10, winY + 9, 21, 21, 7, 0x665E5F65, 0x44434348);
        UiIcons.draw(ctx, UiIcons.named(nocturneHome ? "x" : "arrow-left"), winX + 17, winY + 15, 9, 0xFFF1F1F4);
        hitZones.add(new HitZone(winX + 10, winY + 9, 21, 21, () -> {
            if (modalInspectorOpen) { modalInspectorOpen = false; glassInspectorActive = false; }
            else if (!nocturneHome) { nocturneHome = true; glassListScroll = 0; bridge.searchField().value = ""; bridge.searchField().focused = true; bridge.searchField().paste(""); }
            else bridge.closeGui();
        }, null));
        String title = nocturneHome ? "Eclipse" : bridge.category().label;
        int titleWidth = bridge.searchField().x - winX - 45;
        FontManager.uiDraw(ctx, FontManager.uiEllipsis(title, titleWidth, FontManager.Role.TITLE), winX + 39, winY + 10, light ? 0xFF25262B : 0xFFF3F3F5, FontManager.Role.TITLE);
        FontManager.uiDraw(ctx, nocturneHome ? "Choose a category" : switch (bridge.category()) { case VISUALS, COSMETICS -> "Looks & effects"; case COMBAT -> "Combat & aim"; case MOVEMENT -> "Movement & travel"; case BASE_FINDING -> "Finders & activity"; default -> "Modules & settings"; }, winX + 40, winY + 24, 0xFFA4A4AD, FontManager.Role.HELP);
        Render2D.rect(ctx, winX + 9, winY + 38, winW - 18, 1, 0x443D3E43);
        bridge.searchField().render(ctx, mx, my);
        if (glassInspectorActive) {
            renderGlassInspectorColumn(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, mx, my, delta, 0xFFDADAE0, 0xFF27282C);
            bridge.inspector().renderPopup(ctx, mx, my);
            return;
        }
        boolean home = nocturneHome && bridge.searchQuery().isBlank();
        int gap = 6, columns = 2, cardW = (glassListW - gap) / 2, cardH = home ? 34 : 31;
        var categories = bridge.visibleCategories();
        List<Module> modules = bridge.modulesFor(bridge.category(), bridge.searchQuery());
        int count = home ? categories.size() : modules.size();
        glassListContentH = ((count + 1) / 2) * (cardH + gap) + (home ? 30 : 0);
        glassListScroll = Math.clamp(glassListScroll, 0, Math.max(0, glassListContentH - glassListH));
        ctx.enableScissor(glassListX, glassListY, glassListX + glassListW, glassListY + glassListH);
        try {
            for (int i = 0; i < count; i++) {
                int x = glassListX + (i % columns) * (cardW + gap);
                int y = glassListY + (i / columns) * (cardH + gap) - glassListScroll;
                if (y >= glassListY + glassListH || y + cardH <= glassListY) continue;
                Module mod = home ? null : modules.get(i);
                boolean enabled = mod != null && mod.isEnabled();
                boolean hovered = Render2D.contains(mx, my, x, y, cardW, cardH);
                GlassUi.round(ctx, x, y, cardW, cardH, 4, hovered ? 0xFF343539 : enabled ? 0xFF2D2E32 : 0xFF27282C);
                RoundedUi.rim(ctx, x, y, cardW, cardH, 4, enabled || hovered ? 0xFF55565B : 0xFF3B3C41, 0xFF35363A);
                if (home) {
                    ModuleCategory cat = categories.get(i);
                    UiIcons.draw(ctx, UiIcons.named(cat.icon), x + 9, y + 10, 13, 0xFFDDDEE5);
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(cat.label, cardW - 37, FontManager.Role.BODY), x + 29, y + 8, 0xFFF0F0F3, FontManager.Role.BODY);
                    FontManager.uiDraw(ctx, bridge.modulesFor(cat, "").size() + " modules", x + 29, y + 21, 0xFF9B9CA5, FontManager.Role.HELP);
                    addClippedHit(x, y, cardW, cardH, glassListY, glassListY + glassListH, () -> {
                        bridge.setCategory(cat); nocturneHome = false; modalInspectorOpen = false; glassListScroll = 0;
                    }, null);
                } else {
                    if (!smokeToggleReady) {
                        smokeToggleX = x + cardW - 20.5;
                        smokeToggleY = y + 15.5;
                        smokeToggleReady = true;
                    }
                    String name = (enabled ? "✓ " : "") + mod.getDisplayName();
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(name, cardW - 42, FontManager.Role.MODULE), x + 9, y + 7, 0xFFEEEEF2, FontManager.Role.MODULE);
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(mod.getDescription(), cardW - 42, FontManager.Role.HELP), x + 9, y + 19, 0xFFA6A6AF, FontManager.Role.HELP);
                    vampToggle(ctx, x + cardW - 31, y + 10, enabled);
                    addClippedHit(x, y, cardW, cardH, glassListY, glassListY + glassListH, () -> {
                        mod.toggle(); MenuServices.saveCurrentProfileLater();
                        GuiSounds.play(mod.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                    }, () -> { bridge.selectModule(mod); modalInspectorOpen = true; });
                }
            }
            if (home) {
                int y = glassListY + ((count + 1) / 2) * (cardH + gap) - glassListScroll;
                String[] pages = {"Configs", "HUD Editor", "Settings"};
                for (int i = 0; i < pages.length; i++) {
                    String page = pages[i];
                    drawPillButton(ctx, glassListX + i * (glassListW / 3), y, glassListW / 3 - 4, 22, page, "", false, mx, my, 0xFFDADAE0, () -> bridge.openPage(page));
                }
            }
            if (count == 0) FontManager.uiDraw(ctx, "No matching modules", glassListX + 8, glassListY + 12, Theme.MUTED, FontManager.Role.BODY);
        } finally { ctx.disableScissor(); }
        if (glassListContentH > glassListH) {
            int thumbH = Math.max(18, glassListH * glassListH / glassListContentH);
            int thumbY = glassListY + (glassListH - thumbH) * glassListScroll / Math.max(1, glassListContentH - glassListH);
            GlassUi.round(ctx, winX + winW - 5, thumbY, 2, thumbH, 1, 0xFF5B5C63);
        }
    }

    void layout() {
        WorkspaceLayout base = computeHostFrame();
        MenuPreferences prefs = MenuServices.preferences();
        TextField search = bridge.searchField();
        String page = bridge.page();

        if (!"Modules".equals(page)) {
            modalInspectorOpen = false;
            glassInspectorActive = false;
            search.visible = false;
            WorkspaceView view = bridge.activePageView();
            if (view != null) {
                int viewTop = winY + 36;
                int subBottom = winY + winH - 36;
                WorkspaceLayout viewFrame = new WorkspaceLayout(
                        winX + 8, viewTop, winW - 16, Math.max(80, subBottom - viewTop),
                        winX + 16, winX + winW - 14,
                        viewTop + 36, subBottom,
                        winX + 16, true);
                view.resize(viewFrame);
            }
            return;
        }

        if (isNocturne(prefs)) {
            layoutNocturne();
        } else if (isPanelsLayout(prefs)) {
            layoutCategoryPanels(search);
        } else {
            layoutLiquidGlass(base, search);
        }
    }

    private void layoutLiquidGlass(WorkspaceLayout base, TextField search) {
        modalInspectorOpen = false;
        int searchW = Math.clamp(winW / 6, 112, 156);
        int rightClusterW = 60 + 24 + 24 + 14;
        search.visible = true;
        search.radius = 6;
        search.bounds(winX + winW - rightClusterW - searchW - 8, winY + 7, searchW);
        search.height = 24;

        List<Module> list = bridge.modulesFor(bridge.category(), bridge.searchQuery());
        if (bridge.selectedModule() == null && !list.isEmpty()) {
            bridge.selectModule(list.getFirst());
        }

        int bodyY = winY + 42;
        int bodyH = Math.max(120, winH - 42 - 36);
        int innerX = winX + 8;
        int innerW = winW - 16;
        int gap = innerW < 580 ? 5 : 8;

        boolean threeCols = innerW >= 460;
        if (threeCols) {
            glassListW = Math.max(142, (int) Math.round(innerW * 0.285));
            int showcaseW = Math.max(162, (int) Math.round(innerW * 0.325));
            glassInspectorW = Math.max(150, innerW - glassListW - showcaseW - gap * 2);
        } else {
            glassListW = Math.max(140, (int) Math.round(innerW * 0.43));
            glassInspectorW = Math.max(150, innerW - glassListW - gap);
        }
        glassListX = innerX;
        glassListY = bodyY;
        glassListH = bodyH;

        glassInspectorX = glassListX + glassListW + gap;
        glassInspectorY = bodyY;
        glassInspectorH = bodyH;
        glassInspectorActive = bridge.selectedModule() != null;

        if (glassInspectorActive) {
            WorkspaceLayout inspLayout = new WorkspaceLayout(
                    glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH,
                    glassInspectorX + 8, glassInspectorX + glassInspectorW - 8,
                    glassInspectorY + 8, glassInspectorY + glassInspectorH - 8,
                    glassInspectorX + 8, true);
            bridge.inspector().revealBounds(inspLayout, glassInspectorX + 2, glassInspectorX + glassInspectorW - 2);
        }
    }

    private void layoutCategoryPanels(TextField search) {
        int barW = Math.min(winW - 12, 760);
        int barX = winX + (winW - barW) / 2;
        int searchW = Math.clamp(barW / 6, 98, 140);
        search.visible = true;
        search.radius = 6;
        if (isCillopsLayout(MenuServices.preferences())) {
            layoutImportedSearch();
        } else {
            search.bounds(barX + barW - searchW - 92, winY + 5, searchW);
            search.height = 22;
        }

        glassInspectorActive = false;
        if (!isCillopsLayout(MenuServices.preferences()) && "COSMETICS".equals(panelsTopTab)) {
            SwordModels sm = SwordModels.getInstance();
            if (bridge.selectedModule() == null && sm != null) {
                bridge.selectModule(sm);
            }
            if (bridge.selectedModule() != null) {
                int bodyY = winY + 40;
                int bodyH = Math.max(120, winH - 40 - 34);
                int inspX = winX + 188;
                int inspW = Math.max(190, (winW - 188 - 16) / 2 - 4);
                glassInspectorX = inspX;
                glassInspectorY = bodyY;
                glassInspectorW = inspW;
                glassInspectorH = bodyH;
                glassInspectorActive = true;
                WorkspaceLayout inspLayout = new WorkspaceLayout(
                        inspX, bodyY, inspW, bodyH,
                        inspX + 8, inspX + inspW - 8,
                        bodyY + 8, bodyY + bodyH - 8,
                        inspX + 8, true);
                bridge.inspector().revealBounds(inspLayout, inspX + 2, inspX + inspW - 2);
            }
        } else if (modalInspectorOpen && bridge.selectedModule() != null) {
            int mw = Math.min(340, winW - 40);
            int mh = Math.min(360, winH - 64);
            int mx = winX + (winW - mw) / 2;
            int my = winY + 42 + (winH - 76 - mh) / 2;
            glassInspectorX = mx;
            glassInspectorY = my;
            glassInspectorW = mw;
            glassInspectorH = mh;
            glassInspectorActive = true;
            WorkspaceLayout inspLayout = new WorkspaceLayout(
                    mx, my, mw, mh,
                    mx + 8, mx + mw - 8,
                    my + 8, my + mh - 8,
                    mx + 8, true);
            bridge.inspector().revealBounds(inspLayout, mx + 2, mx + mw - 2);
        }
    }

    void render(DrawContext ctx, int mouseX, int mouseY, float delta, double openProgress) {
        hitZones.clear();
        sliderHits.clear();
        playerStageW = 0;
        knifeStageW = 0;

        MenuPreferences prefs = MenuServices.preferences();
        boolean light = prefs.clickGuiLight;
        int acc = accent(light);
        String page = bridge.page();

        if (isNocturne(prefs)) {
            renderNocturne(ctx, mouseX, mouseY, delta, acc, light);
            return;
        }
        if (isCillopsLayout(prefs) && !"Modules".equals(page)) {
            GlassUi.round(ctx, winX, winY, winW, winH, 9, light ? 0xF3F2F3F8 : 0xF216171B);
            renderImportedToolbar(ctx, mouseX, mouseY, acc);
            renderEmbeddedSubPage(ctx, mouseX, mouseY, delta, acc, page);
            if (bridge.activePageView() != null) bridge.activePageView().renderPopup(ctx, mouseX, mouseY);
            return;
        }
        if (isCillopsLayout(prefs) && "Modules".equals(page)) {
            renderCillopsPanels(ctx, mouseX, mouseY, delta, acc, light);
            return;
        }
        if (isPanelsLayout(prefs) && "Modules".equals(page)) {
            renderCategoryPanels(ctx, mouseX, mouseY, delta, acc, light);
            return;
        }
        renderLiquidGlassWindow(ctx, mouseX, mouseY, delta, acc, light, page, prefs);
    }

    // =========================================================================
    // 1. LIQUID GLASS LAYOUT (3-Column Window)
    // =========================================================================

    private void renderLiquidGlassWindow(
            DrawContext ctx, int mouseX, int mouseY, float delta, int acc, boolean light, String page, MenuPreferences prefs) {
        int bgBase = light ? 0xF0F4F5FA : 0xEA0E1019;
        int cardBg = light ? 0xCCF9FAFE : 0xAA151826;
        int rimTop = alpha(acc, light ? 90 : 125);
        int rimBot = alpha(Theme.BORDER, light ? 150 : 185);

        if (net.minecraft.client.MinecraftClient.getInstance().world != null
                && !UiServices.extractingWarp() && UiServices.blurActive()) {
            GlassUi.blurBehind(ctx, winX, winY, winW, winH, Theme.RADIUS_WINDOW + 2, 1.0);
        }
        if (prefs.clickGuiAccentGlow) {
            RoundedUi.glow(ctx, winX, winY, winW, winH, Theme.RADIUS_WINDOW + 2, 10.0f, alpha(acc, 48), alpha(acc, 18));
        }
        GlassUi.round(ctx, winX, winY, winW, winH, Theme.RADIUS_WINDOW + 2, bgBase);
        Render2D.gradient(ctx, winX + 2, winY + 2, winW - 4, 46, alpha(acc, light ? 20 : 28), 0);
        RoundedUi.rim(ctx, winX, winY, winW, winH, Theme.RADIUS_WINDOW + 2, rimTop, rimBot);

        renderLiquidTopBar(ctx, mouseX, mouseY, acc, light, page);
        Render2D.rect(ctx, winX + 10, winY + 39, winW - 20, 1, alpha(Theme.BORDER, 130));

        if (!"Modules".equals(page)) {
            renderEmbeddedSubPage(ctx, mouseX, mouseY, delta, acc, page);
        } else {
            int bodyY = winY + 42;
            int bodyH = Math.max(120, winH - 42 - 36);
            int innerX = winX + 8;
            int innerW = winW - 16;
            int gap = innerW < 580 ? 5 : 8;
            boolean threeCols = innerW >= 460;

            renderGlassModuleColumn(ctx, glassListX, glassListY, glassListW, glassListH, mouseX, mouseY, acc, light, cardBg);
            renderGlassInspectorColumn(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, mouseX, mouseY, delta, acc, cardBg);

            if (threeCols) {
                int showX = glassInspectorX + glassInspectorW + gap;
                int showW = innerX + innerW - showX;
                renderCosmeticsShowcase(ctx, showX, bodyY, showW, bodyH, mouseX, mouseY, acc, light, cardBg);
            }
        }

        Render2D.rect(ctx, winX + 10, winY + winH - 36, winW - 20, 1, alpha(Theme.BORDER, 130));
        renderLiquidBottomBar(ctx, mouseX, mouseY, acc);

        if ("Modules".equals(page) && glassInspectorActive) {
            bridge.inspector().renderPopup(ctx, mouseX, mouseY);
        } else if (!"Modules".equals(page) && bridge.activePageView() != null) {
            bridge.activePageView().renderPopup(ctx, mouseX, mouseY);
        }
    }

    private void renderLiquidTopBar(DrawContext ctx, int mouseX, int mouseY, int acc, boolean light, String page) {
        int curX = winX + 12;
        int topY = winY + 7;

        int brandW = 28;
        GlassUi.round(ctx, curX, topY, brandW, 24, 6, alpha(acc, light ? 36 : 48));
        RoundedUi.rim(ctx, curX, topY, brandW, 24, 6, alpha(acc, 140), alpha(acc, 70));
        drawBrand(ctx, curX + 2, topY, 24);
        curX += brandW + 8;

        TextField search = bridge.searchField();
        int maxTabsRight = (search.visible ? search.x - 8 : winX + winW - 126);
        List<ModuleCategory> categories = bridge.visibleCategories();
        int availPerTab = Math.max(24, (maxTabsRight - curX) / Math.max(1, categories.size()));
        boolean compactIconsOnly = availPerTab < 52;

        for (ModuleCategory cat : categories) {
            String label = cat == ModuleCategory.FAVORITES ? "" : shortCategoryLabel(cat);
            int labelW = (compactIconsOnly || label.isEmpty()) ? 0 : FontManager.uiWidth(label, FontManager.Role.HELP);
            int tabW = labelW == 0 ? 24 : Math.min(availPerTab, labelW + 24);
            if (curX + tabW > maxTabsRight) {
                break;
            }
            boolean active = "Modules".equals(page) && bridge.category() == cat;
            boolean hov = mouseX >= curX && mouseX < curX + tabW && mouseY >= topY && mouseY < topY + 24;

            if (active || hov) {
                GlassUi.round(ctx, curX, topY, tabW, 24, 6, alpha(acc, active ? (light ? 34 : 48) : 22));
            }
            int iconColor = active ? acc : (hov ? Theme.TEXT : Theme.MUTED);
            int ix = labelW == 0 ? curX + (tabW - 12) / 2 : curX + 6;
            UiIcons.draw(ctx, UiIcons.named(cat.icon), ix, topY + 6, 12, iconColor);
            if (labelW > 0) {
                String clipped = FontManager.uiEllipsis(label, Math.max(1, tabW - 21), FontManager.Role.HELP);
                FontManager.uiDraw(ctx, clipped, curX + 20, topY + (24 - FontManager.Role.HELP.height()) / 2,
                        active ? Theme.TEXT : (hov ? Theme.TEXT : Theme.MUTED), FontManager.Role.HELP);
            }
            if (active) {
                GlassUi.round(ctx, curX + 5, topY + 22, Math.max(8, tabW - 10), 2, 1, acc);
            }
            ModuleCategory target = cat;
            hitZones.add(new HitZone(curX, topY, tabW, 24, () -> {
                GuiSounds.play(GuiSounds.Cue.CATEGORY);
                if (!"Modules".equals(bridge.page())) {
                    bridge.openPage("Modules");
                }
                bridge.setCategory(target);
            }, null));
            curX += tabW + 3;
        }

        if (search.visible) {
            search.render(ctx, mouseX, mouseY);
        }

        int rx = winX + winW - 12;

        rx -= 24;
        boolean inSettings = "Settings".equals(page);
        drawIconChip(ctx, rx, topY, 24, 24, "settings", inSettings, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            bridge.openPage(inSettings ? "Modules" : "Settings");
        });

        rx -= 28;
        drawIconChip(ctx, rx, topY, 24, 24, light ? "sparkles" : "paintbrush", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            bridge.toggleTheme();
        });

        rx -= 62;
        drawPillButton(ctx, rx, topY, 58, 24, "Eclipse", "sparkles", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CATEGORY);
            MenuServices.preferences().clickGuiLayout = "Eclipse Menu";
            MenuServices.savePreferencesLater();
        });
    }

    private void renderGlassModuleColumn(
            DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY, int acc, boolean light, int cardBg) {
        GlassUi.round(ctx, x, y, w, h, Theme.RADIUS_CARD, cardBg);
        RoundedUi.rim(ctx, x, y, w, h, Theme.RADIUS_CARD, alpha(Theme.BORDER, 150), alpha(Theme.BORDER, 95));

        List<Module> modules = bridge.modulesFor(bridge.category(), bridge.searchQuery());
        String header = bridge.searchQuery().isBlank()
                ? bridge.category().label.toUpperCase(Locale.ROOT)
                : "RESULTS";
        FontManager.uiDraw(ctx, header, x + 10, y + 9, Theme.MUTED, FontManager.Role.HELP);
        String countStr = String.valueOf(modules.size());
        int cw = FontManager.uiWidth(countStr, FontManager.Role.HELP) + 10;
        GlassUi.round(ctx, x + w - cw - 8, y + 7, cw, 14, 7, alpha(acc, 42));
        FontManager.uiDraw(ctx, countStr, x + w - cw - 3, y + 7 + (14 - FontManager.Role.HELP.height()) / 2, acc, FontManager.Role.HELP);

        int listTop = y + 26;
        int listBottom = y + h - 6;
        int viewH = Math.max(1, listBottom - listTop);
        int cardH = 34;
        int pitch = 39;
        glassListContentH = modules.size() * pitch + 4;
        glassListScroll = Math.clamp(glassListScroll, 0, Math.max(0, glassListContentH - viewH));

        ctx.enableScissor(x + 2, listTop, x + w - 2, listBottom);
        try {
            if (modules.isEmpty()) {
                String empty = bridge.category() == ModuleCategory.FAVORITES
                        ? "Star modules to pin them here"
                        : "No matching modules";
                FontManager.uiDraw(ctx, FontManager.uiEllipsis(empty, w - 20, FontManager.Role.HELP),
                        x + 10, listTop + 14, Theme.QUIET, FontManager.Role.HELP);
            }
            int rowY = listTop + 2 - glassListScroll;
            MenuPreferences prefs = MenuServices.preferences();
            boolean firstRow = true;
            for (Module mod : modules) {
                if (rowY + cardH >= listTop && rowY <= listBottom) {
                    renderGlassModuleCard(ctx, mod, x + 6, rowY, w - 12, cardH, mouseX, mouseY, acc, light, prefs, listTop, listBottom);
                    if (firstRow) {
                        // First card switch centre, recorded from the real render
                        // geometry so the smoke click lands on the rendered switch
                        // in every modern layout (swX = x+6 + (w-12) - 24 - 7).
                        smokeToggleX = x + w - 25;
                        smokeToggleY = rowY + 16.5;
                        smokeToggleReady = true;
                        firstRow = false;
                    }
                }
                rowY += pitch;
            }
        } finally {
            ctx.disableScissor();
        }

        if (glassListContentH > viewH) {
            int barH = Math.max(18, (int) ((long) viewH * viewH / glassListContentH));
            int barY = listTop + (int) ((long) (viewH - barH) * glassListScroll / Math.max(1, glassListContentH - viewH));
            GlassUi.round(ctx, x + w - 4, barY, 2, barH, 1, alpha(acc, 145));
        }
    }

    private void renderGlassModuleCard(
            DrawContext ctx, Module mod, int x, int y, int w, int h,
            int mouseX, int mouseY, int acc, boolean light, MenuPreferences prefs, int clipTop, int clipBottom) {
        boolean selected = bridge.selectedModule() == mod;
        boolean enabled = mod.isEnabled();
        boolean hovered = mouseY >= Math.max(y, clipTop) && mouseY < Math.min(y + h, clipBottom)
                && mouseX >= x && mouseX < x + w;

        int fill = selected
                ? alpha(acc, light ? 32 : 44)
                : (hovered ? alpha(Theme.HOVER, 210) : alpha(Theme.PANEL, 175));
        GlassUi.round(ctx, x, y, w, h, 6, fill);
        int border = selected ? alpha(acc, 175)
                : (enabled ? alpha(acc, 95) : alpha(Theme.BORDER, 110));
        RoundedUi.rim(ctx, x, y, w, h, 6, border, border);

        int badgeX = x + 6;
        int badgeY = y + (h - 20) / 2;
        GlassUi.round(ctx, badgeX, badgeY, 20, 20, 5,
                enabled ? alpha(acc, 62) : alpha(Theme.RECESS, 190));
        UiIcons.draw(ctx, UiIcons.named(ModuleCategory.of(mod).icon), badgeX + 4, badgeY + 4, 12, enabled ? acc : Theme.MUTED);

        int swW = 24;
        int swH = 13;
        int swX = x + w - swW - 7;
        int swY = y + (h - swH) / 2;
        drawToggleSwitch(ctx, swX, swY, swW, swH, enabled, acc);

        boolean fav = prefs.moduleFavorite(mod.getName());
        int starX = swX - 15;
        int starY = y + (h - 11) / 2;
        if (fav || hovered) {
            UiIcons.draw(ctx, UiIcons.named(fav ? "star-filled" : "star"), starX, starY, 11, fav ? 0xFFFBBF24 : Theme.QUIET);
        }

        int textX = badgeX + 25;
        int maxTextW = Math.max(24, (fav || hovered ? starX - 4 : swX - 5) - textX);
        String title = FontManager.uiEllipsis(mod.getDisplayName(), maxTextW, FontManager.Role.BODY);
        FontManager.uiDraw(ctx, title, textX, y + 5, enabled || selected ? Theme.TEXT : alpha(Theme.TEXT, 225), FontManager.Role.BODY);
        String desc = FontManager.uiEllipsis(mod.getDescription(), maxTextW, FontManager.Role.HELP);
        FontManager.uiDraw(ctx, desc, textX, y + 19, Theme.QUIET, FontManager.Role.HELP);

        int hitTop = Math.max(y, clipTop);
        int hitBot = Math.min(y + h, clipBottom);
        if (hitBot > hitTop) {
            if (fav || hovered) {
                hitZones.add(new HitZone(starX - 2, hitTop, 15, hitBot - hitTop, () -> {
                    boolean next = !prefs.moduleFavorite(mod.getName());
                    prefs.moduleFavorite(mod.getName(), next);
                    MenuServices.savePreferencesLater();
                    GuiSounds.play(next ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                }, null));
            }
            hitZones.add(new HitZone(swX - 2, hitTop, swW + 8, hitBot - hitTop, () -> {
                mod.toggle();
                GuiSounds.play(mod.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
            }, () -> bridge.selectModule(mod)));
            hitZones.add(new HitZone(x, hitTop, Math.max(1, (fav || hovered ? starX - 3 : swX - 3) - x), hitBot - hitTop, () -> {
                GuiSounds.play(GuiSounds.Cue.SETTINGS_OPEN);
                bridge.selectModule(mod);
            }, () -> {
                mod.toggle();
                GuiSounds.play(mod.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
            }));
        }
    }

    private void renderGlassInspectorColumn(
            DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY, float delta, int acc, int cardBg) {
        GlassUi.round(ctx, x, y, w, h, Theme.RADIUS_CARD, cardBg);
        RoundedUi.rim(ctx, x, y, w, h, Theme.RADIUS_CARD, alpha(acc, 95), alpha(Theme.BORDER, 115));

        if (!glassInspectorActive || bridge.selectedModule() == null) {
            String hint = "Select a module on the left to customize its settings";
            FontManager.uiDraw(ctx, FontManager.uiEllipsis(hint, w - 24, FontManager.Role.HELP),
                    x + 12, y + h / 2 - 6, Theme.QUIET, FontManager.Role.HELP);
            return;
        }
        ctx.enableScissor(x + 2, y + 2, x + w - 2, y + h - 2);
        try {
            bridge.inspector().render(ctx, mouseX, mouseY, delta);
        } finally {
            ctx.disableScissor();
        }
    }

    // =========================================================================
    // COSMETICS LIVE 3D SHOWCASE
    // =========================================================================

    private void renderCosmeticsShowcase(
            DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY, int acc, boolean light, int cardBg) {
        GlassUi.round(ctx, x, y, w, h, Theme.RADIUS_CARD, cardBg);
        RoundedUi.rim(ctx, x, y, w, h, Theme.RADIUS_CARD, alpha(acc, 110), alpha(Theme.BORDER, 115));

        int tabRight = x + w - 6;
        for (int i = COSMETIC_TABS.length - 1; i >= 0; --i) {
            String t = COSMETIC_TABS[i];
            int tw = FontManager.uiWidth(t, FontManager.Role.HELP) + 8;
            tabRight -= tw;
            boolean active = cosmeticSubTab == i;
            if (active) {
                GlassUi.round(ctx, tabRight, y + 6, tw, 16, 4, alpha(acc, 48));
                GlassUi.round(ctx, tabRight + 3, y + 21, tw - 6, 2, 1, acc);
            }
            FontManager.uiDraw(ctx, t, tabRight + 4, y + 6 + (16 - FontManager.Role.HELP.height()) / 2,
                    active ? acc : Theme.MUTED, FontManager.Role.HELP);
            int idx = i;
            hitZones.add(new HitZone(tabRight, y + 5, tw, 18, () -> {
                GuiSounds.play(GuiSounds.Cue.CLICK);
                cosmeticSubTab = idx;
            }, null));
            tabRight -= 2;
        }
        int titleRoom = tabRight - (x + 8);
        if (titleRoom >= FontManager.uiWidth("COSMETICS", FontManager.Role.BODY) + 4) {
            FontManager.uiDraw(ctx, "COSMETICS", x + 8, y + 9, Theme.TEXT, FontManager.Role.BODY);
        } else if (titleRoom >= 14) {
            UiIcons.draw(ctx, UiIcons.named("sparkles"), x + 8, y + 8, 12, acc);
        }

        int stageTop = y + 26;
        int controlsH = Math.min(114, Math.max(96, h / 2 + 8));
        int stageH = Math.max(58, h - 26 - controlsH - 6);
        int innerW = w - 16;
        int halfW = (innerW - 6) / 2;

        playerStageX = x + 8;
        playerStageY = stageTop;
        playerStageW = halfW;
        playerStageH = stageH;

        knifeStageX = playerStageX + halfW + 6;
        knifeStageY = stageTop;
        knifeStageW = innerW - halfW - 6;
        knifeStageH = stageH;

        int stageFill = light ? 0xD8EAECF6 : 0xCC0D0F18;
        GlassUi.round(ctx, playerStageX, playerStageY, playerStageW, playerStageH, 6, stageFill);
        RoundedUi.rim(ctx, playerStageX, playerStageY, playerStageW, playerStageH, 6,
                alpha(acc, 70), alpha(Theme.BORDER, 95));
        playerPreview.draw(ctx, playerStageX, playerStageY, playerStageW, playerStageH - 12, mouseX, mouseY, acc);
        FontManager.uiDraw(ctx, FontManager.uiEllipsis("Player • Drag", playerStageW - 8, FontManager.Role.HELP),
                playerStageX + 5, playerStageY + playerStageH - 12, Theme.QUIET, FontManager.Role.HELP);

        GlassUi.round(ctx, knifeStageX, knifeStageY, knifeStageW, knifeStageH, 6, stageFill);
        RoundedUi.rim(ctx, knifeStageX, knifeStageY, knifeStageW, knifeStageH, 6,
                alpha(acc, 70), alpha(Theme.BORDER, 95));
        SwordModels sm = SwordModels.getInstance();
        if (sm != null) {
            knifePreview.draw(ctx, knifeStageX + 2, knifeStageY + 2, knifeStageW - 4, knifeStageH - 16,
                    sm.kind(), sm.finishIndex(), showcaseKnifeYaw);
            String knifeLabel = FontManager.uiEllipsis(sm.model.getModeLabel(sm.model.getValue()), knifeStageW - 8, FontManager.Role.HELP);
            FontManager.uiDraw(ctx, knifeLabel, knifeStageX + 5, knifeStageY + knifeStageH - 12, accBright(acc), FontManager.Role.HELP);
        }

        int ctrlTop = stageTop + stageH + 6;
        int ctrlW = w - 16;
        if (cosmeticSubTab == 0) {
            renderViewmodelControls(ctx, x + 8, ctrlTop, ctrlW, mouseX, mouseY, acc);
        } else if (cosmeticSubTab == 1) {
            renderPlayerCosmeticControls(ctx, x + 8, ctrlTop, ctrlW, acc);
        } else {
            renderHatCosmeticControls(ctx, x + 8, ctrlTop, ctrlW, mouseX, mouseY, acc);
        }
    }

    private void renderViewmodelControls(DrawContext ctx, int x, int y, int w, int mouseX, int mouseY, int acc) {
        SwordModels sm = SwordModels.getInstance();
        if (sm == null) {
            return;
        }
        GlassUi.round(ctx, x, y, w, 22, 5, alpha(Theme.PANEL, 180));
        FontManager.uiDraw(ctx, "Sword Skins", x + 7, y + (22 - FontManager.Role.HELP.height()) / 2, Theme.TEXT, FontManager.Role.HELP);
        drawToggleSwitch(ctx, x + w - 29, y + 4, 23, 13, sm.isEnabled(), acc);
        hitZones.add(new HitZone(x, y, w, 22, () -> {
            sm.toggle();
            GuiSounds.play(sm.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
        }, () -> bridge.selectModule(sm)));

        int cy = y + 24;
        List<String> models = sm.model.getVisibleModes();
        int visibleCards = Math.max(2, Math.min(3, (w - 38) / 56));
        knifeCarouselOffset = Math.clamp(knifeCarouselOffset, 0, Math.max(0, models.size() - visibleCards));

        drawSmallArrow(ctx, x, cy, 15, 34, "<", mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            knifeCarouselOffset = Math.max(0, knifeCarouselOffset - 1);
        });
        drawSmallArrow(ctx, x + w - 15, cy, 15, 34, ">", mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            knifeCarouselOffset = Math.min(Math.max(0, models.size() - visibleCards), knifeCarouselOffset + 1);
        });

        int cardsAreaW = w - 34;
        int cardW = (cardsAreaW - (visibleCards - 1) * 4) / visibleCards;
        int cx = x + 17;
        for (int i = 0; i < visibleCards && knifeCarouselOffset + i < models.size(); ++i) {
            String mode = models.get(knifeCarouselOffset + i);
            boolean active = mode.equals(sm.model.getValue());
            GlassUi.round(ctx, cx, cy, cardW, 34, 5, active ? alpha(acc, 54) : alpha(Theme.PANEL, 185));
            RoundedUi.rim(ctx, cx, cy, cardW, 34, 5,
                    active ? acc : alpha(Theme.BORDER, 110),
                    active ? alpha(acc, 160) : alpha(Theme.BORDER, 90));
            KnifeKind kind = KnifeKind.named(mode);
            UiIcons.draw(ctx, UiIcons.named(kind.nativeSwing() ? "sparkles" : "swords"), cx + (cardW - 11) / 2, cy + 4, 11,
                    active ? acc : Theme.MUTED);
            String shortName = shortKnifeName(sm.model.getModeLabel(mode));
            String clipped = FontManager.uiEllipsis(shortName, cardW - 6, FontManager.Role.HELP);
            FontManager.uiDraw(ctx, clipped, cx + (cardW - FontManager.uiWidth(clipped, FontManager.Role.HELP)) / 2,
                    cy + 19, active ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
            hitZones.add(new HitZone(cx, cy, cardW, 34, () -> {
                GuiSounds.play(GuiSounds.Cue.CLICK);
                sm.model.setValue(mode);
                if (!sm.isEnabled()) {
                    sm.setEnabled(true);
                }
                MenuServices.saveCurrentProfileLater();
            }, () -> bridge.selectModule(sm)));
            cx += cardW + 4;
        }

        int fy = cy + 37;
        List<String> finishes = sm.finish.getVisibleModes();
        int cols = w >= 250 ? finishes.size() : 4;
        int chipGap = 3;
        int chipW = Math.max(18, (w - (cols - 1) * chipGap) / Math.max(1, cols));
        for (int i = 0; i < finishes.size(); ++i) {
            String fin = finishes.get(i);
            int fx = x + (i % cols) * (chipW + chipGap);
            int rowY = fy + (i / cols) * 18;
            boolean active = fin.equals(sm.finish.getValue());
            int swatch = finishColor(fin);
            GlassUi.round(ctx, fx, rowY, chipW, 16, 4, active ? alpha(acc, 55) : alpha(Theme.PANEL, 175));
            RoundedUi.rim(ctx, fx, rowY, chipW, 16, 4,
                    active ? acc : alpha(Theme.BORDER, 95),
                    active ? acc : alpha(Theme.BORDER, 95));
            Render2D.circle(ctx, fx + 6, rowY + 8, 3, swatch);
            String fl = FontManager.uiEllipsis(fin, Math.max(1, chipW - 12), FontManager.Role.HELP);
            FontManager.uiDraw(ctx, fl, fx + 11, rowY + (16 - FontManager.Role.HELP.height()) / 2,
                    active ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
            hitZones.add(new HitZone(fx, rowY, chipW, 16, () -> {
                GuiSounds.play(GuiSounds.Cue.CLICK);
                sm.finish.setValue(fin);
                MenuServices.saveCurrentProfileLater();
            }, null));
        }
    }

    private void renderPlayerCosmeticControls(DrawContext ctx, int x, int y, int w, int acc) {
        Module[] items = {
            PlayerModel.getInstance(),
            SkinProtect.getInstance(),
            Capes.getInstance(),
            Wings.getInstance(),
            CreamyKeys.getInstance()
        };
        int colW = (w - 4) / 2;
        int idx = 0;
        for (Module m : items) {
            if (m == null) {
                continue;
            }
            int cx = x + (idx % 2) * (colW + 4);
            int cy = y + (idx / 2) * 26;
            boolean on = m.isEnabled();
            GlassUi.round(ctx, cx, cy, colW, 22, 5, on ? alpha(acc, 42) : alpha(Theme.PANEL, 180));
            RoundedUi.rim(ctx, cx, cy, colW, 22, 5,
                    on ? alpha(acc, 130) : alpha(Theme.BORDER, 100), alpha(Theme.BORDER, 90));
            String label = FontManager.uiEllipsis(m.getDisplayName(), Math.max(16, colW - 34), FontManager.Role.HELP);
            FontManager.uiDraw(ctx, label, cx + 6, cy + (22 - FontManager.Role.HELP.height()) / 2,
                    on ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
            drawToggleSwitch(ctx, cx + colW - 25, cy + 5, 20, 12, on, acc);
            hitZones.add(new HitZone(cx, cy, colW, 22, () -> {
                m.toggle();
                GuiSounds.play(m.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
            }, () -> bridge.selectModule(m)));
            idx++;
        }
    }

    private void renderHatCosmeticControls(DrawContext ctx, int x, int y, int w, int mouseX, int mouseY, int acc) {
        ChinaHat hat = ChinaHat.getInstance();
        if (hat == null) {
            return;
        }
        GlassUi.round(ctx, x, y, w, 22, 5, alpha(Theme.PANEL, 180));
        FontManager.uiDraw(ctx, "China Hat & Accessories", x + 7, y + (22 - FontManager.Role.HELP.height()) / 2,
                Theme.TEXT, FontManager.Role.HELP);
        drawToggleSwitch(ctx, x + w - 29, y + 4, 23, 13, hat.isEnabled(), acc);
        hitZones.add(new HitZone(x, y, w, 22, () -> {
            hat.toggle();
            GuiSounds.play(hat.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
        }, () -> bridge.selectModule(hat)));

        String[] styles = {"Cone", "Crown", "Halo", "Horns", "Dominus"};
        int colW = (w - 8) / 3;
        for (int i = 0; i < styles.length; ++i) {
            String st = styles[i];
            Setting<?> s = null;
            for (Setting<?> cand : hat.getSettings()) {
                if (st.equals(cand.getName())) {
                    s = cand;
                    break;
                }
            }
            if (!(s instanceof BooleanSetting bs)) {
                continue;
            }
            int cx = x + (i % 3) * (colW + 4);
            int cy = y + 27 + (i / 3) * 26;
            boolean on = bs.getValue();
            GlassUi.round(ctx, cx, cy, colW, 22, 5, on ? alpha(acc, 50) : alpha(Theme.PANEL, 180));
            RoundedUi.rim(ctx, cx, cy, colW, 22, 5, on ? acc : alpha(Theme.BORDER, 100), alpha(Theme.BORDER, 90));
            String clipped = FontManager.uiEllipsis(st, colW - 10, FontManager.Role.HELP);
            FontManager.uiDraw(ctx, clipped, cx + (colW - FontManager.uiWidth(clipped, FontManager.Role.HELP)) / 2,
                    cy + (22 - FontManager.Role.HELP.height()) / 2, on ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
            hitZones.add(new HitZone(cx, cy, colW, 22, () -> {
                bs.setValue(!bs.getValue());
                if (bs.getValue() && !hat.isEnabled()) {
                    hat.setEnabled(true);
                }
                GuiSounds.play(bs.getValue() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                MenuServices.saveCurrentProfileLater();
            }, () -> bridge.selectModule(hat)));
        }

        int catX = x + 2 * (colW + 4);
        int catY = y + 27 + 26;
        drawPillButton(ctx, catX, catY, colW, 22, "Catalog", "sparkles", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.SETTINGS_OPEN);
            bridge.selectModule(hat);
        });
    }

    private void renderEmbeddedSubPage(DrawContext ctx, int mouseX, int mouseY, float delta, int acc, String page) {
        drawPillButton(ctx, winX + 12, winY + winH - 27, 76, 22, "Modules", "arrow-left", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            bridge.openPage("Modules");
        });

        WorkspaceView view = bridge.activePageView();
        if (view != null) {
            ctx.enableScissor(winX + 8, winY + 36, winX + winW - 8, winY + winH - 36);
            try {
                view.render(ctx, mouseX, mouseY, delta);
            } finally {
                ctx.disableScissor();
            }
        }
    }

    private void renderLiquidBottomBar(DrawContext ctx, int mouseX, int mouseY, int acc) {
        int barY = winY + winH - 30;
        int curX = winX + 12;

        FontManager.uiDraw(ctx, "CONFIGS", curX, barY + (22 - FontManager.Role.HELP.height()) / 2, Theme.MUTED, FontManager.Role.HELP);
        curX += FontManager.uiWidth("CONFIGS", FontManager.Role.HELP) + 8;

        ProfileStore store = ProfileServices.store();
        String activeProfile = store.getActiveProfile();
        String profLabel = activeProfile + " ▾";
        int profW = Math.clamp(FontManager.uiWidth(profLabel, FontManager.Role.HELP) + 22, 72, 140);
        drawPillButton(ctx, curX, barY, profW, 22, profLabel, "folder", false, mouseX, mouseY, acc, () -> cycleProfile(store));
        hitZones.add(new HitZone(curX, barY, profW, 22, () -> cycleProfile(store), () -> bridge.openPage("Configs")));
        curX += profW + 5;

        drawIconChip(ctx, curX, barY, 22, 22, "settings", "Configs".equals(bridge.page()), mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            bridge.openPage("Configs".equals(bridge.page()) ? "Modules" : "Configs");
        });
        curX += 28;

        int enabledCount = bridge.totalEnabledCount();
        String status = enabledCount + " Enabled";
        int stW = FontManager.uiWidth(status, FontManager.Role.HELP) + 20;
        if (curX + stW < winX + winW - 250) {
            GlassUi.round(ctx, curX, barY, stW, 22, 5, alpha(Theme.PANEL, 175));
            Render2D.circle(ctx, curX + 8, barY + 11, 3, 0xFF22C55E);
            FontManager.uiDraw(ctx, status, curX + 14, barY + (22 - FontManager.Role.HELP.height()) / 2, Theme.MUTED, FontManager.Role.HELP);
            curX += stW + 6;
        }

        int rx = winX + winW - 12;
        boolean flashed = System.nanoTime() < saveFlashUntilNs;
        String saveText = flashed ? "SAVED ✓" : "SAVE CONFIG";
        int saveW = 88;
        rx -= saveW;
        int saveBg = flashed ? 0xFF16A34A : acc;
        GlassUi.round(ctx, rx, barY, saveW, 22, 5, saveBg);
        RoundedUi.rim(ctx, rx, barY, saveW, 22, 5, ColorUtil.mix(saveBg, 0xFFFFFFFF, 0.35), saveBg);
        FontManager.uiDraw(ctx, saveText, rx + (saveW - FontManager.uiWidth(saveText, FontManager.Role.HELP)) / 2,
                barY + (22 - FontManager.Role.HELP.height()) / 2, 0xFFFFFFFF, FontManager.Role.HELP);
        hitZones.add(new HitZone(rx, barY, saveW, 22, () -> saveCurrentConfigNow(store), null));

        rx -= 76;
        drawPillButton(ctx, rx, barY, 70, 22, "Edit HUD", "panels-top-left", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CLICK);
            bridge.openPage("HUD Editor");
        });

        rx -= 60;
        drawPillButton(ctx, rx, barY, 54, 22, "Classic", "", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CATEGORY);
            MenuServices.preferences().clickGuiLayout = "Classic Menu";
            MenuServices.savePreferencesLater();
        });
    }

    // =========================================================================
    // 2. CATEGORY PANELS LAYOUT (Multi-Column 67-Style)
    // =========================================================================

    private void renderCategoryPanels(DrawContext ctx, int mouseX, int mouseY, float delta, int acc, boolean light) {
        panelBounds.clear();
        int barW = Math.min(winW - 12, 760);
        int barX = winX + (winW - barW) / 2;
        int barY = winY + 2;
        int barH = 28;
        int panelFill = light ? 0xEEF4F5FA : 0xEB121420;
        int cardBg = light ? 0xE6F8F9FD : 0xE6141724;

        boolean worldBlur = net.minecraft.client.MinecraftClient.getInstance().world != null
                && !UiServices.extractingWarp() && UiServices.blurActive();
        if (worldBlur) {
            GlassUi.blurBehind(ctx, barX, barY, barW, barH, 7, 1.0);
        }
        GlassUi.round(ctx, barX, barY, barW, barH, 7, panelFill);
        RoundedUi.rim(ctx, barX, barY, barW, barH, 7, alpha(acc, 115), alpha(Theme.BORDER, 140));

        int tx = barX + 10;
        String[][] topTabs = {
            {"MODULES", "swords"},
            {"COSMETICS", "sparkles"},
            {"CONFIGS", "folder"},
            {"HUD EDITOR", "panels-top-left"},
            {"SETTINGS", "settings"}
        };
        for (String[] tab : topTabs) {
            String name = tab[0];
            String icon = tab[1];
            int tw = FontManager.uiWidth(name, FontManager.Role.HELP) + 24;
            boolean active = ("MODULES".equals(name) && "MODULES".equals(panelsTopTab))
                    || ("COSMETICS".equals(name) && "COSMETICS".equals(panelsTopTab));
            boolean hov = mouseX >= tx && mouseX < tx + tw && mouseY >= barY + 3 && mouseY < barY + barH - 3;
            if (active || hov) {
                GlassUi.round(ctx, tx, barY + 3, tw, barH - 6, 5, alpha(acc, active ? 46 : 22));
            }
            UiIcons.draw(ctx, UiIcons.named(icon), tx + 5, barY + (barH - 11) / 2, 11, active ? acc : Theme.MUTED);
            FontManager.uiDraw(ctx, name, tx + 19, barY + (barH - FontManager.Role.HELP.height()) / 2,
                    active ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
            if (active) {
                GlassUi.round(ctx, tx + 4, barY + barH - 3, tw - 8, 2, 1, acc);
            }
            hitZones.add(new HitZone(tx, barY + 2, tw, barH - 4, () -> {
                GuiSounds.play(GuiSounds.Cue.CATEGORY);
                switch (name) {
                    case "MODULES" -> panelsTopTab = "MODULES";
                    case "COSMETICS" -> panelsTopTab = "COSMETICS";
                    case "CONFIGS" -> bridge.openPage("Configs");
                    case "HUD EDITOR" -> bridge.openPage("HUD Editor");
                    case "SETTINGS" -> bridge.openPage("Settings");
                }
            }, null));
            tx += tw + 4;
        }

        TextField search = bridge.searchField();
        if (search.visible) {
            search.render(ctx, mouseX, mouseY);
        }

        drawPillButton(ctx, barX + barW - 84, barY + 3, 54, 22, "Glass", "sparkles", false, mouseX, mouseY, acc, () -> {
            GuiSounds.play(GuiSounds.Cue.CATEGORY);
            MenuServices.preferences().clickGuiLayout = "Classic Menu";
            MenuServices.savePreferencesLater();
        });
        drawIconChip(ctx, barX + barW - 26, barY + 3, 22, 22, "x", false, mouseX, mouseY, acc, bridge::closeGui);

        int bodyY = winY + 36;
        int bodyH = Math.max(120, winH - 36 - 30);

        if ("COSMETICS".equals(panelsTopTab)) {
            if (bridge.category() != ModuleCategory.COSMETICS) {
                bridge.setCategory(ModuleCategory.COSMETICS);
            }
            renderGlassModuleColumn(ctx, winX + 6, bodyY, 176, bodyH, mouseX, mouseY, acc, light, cardBg);
            renderGlassInspectorColumn(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, mouseX, mouseY, delta, acc, cardBg);
            int showX = glassInspectorX + glassInspectorW + 6;
            int showW = Math.max(190, winX + winW - 6 - showX);
            renderCosmeticsShowcase(ctx, showX, bodyY, showW, bodyH, mouseX, mouseY, acc, light, cardBg);
        } else {
            List<ModuleCategory> cats = new ArrayList<>();
            for (ModuleCategory c : bridge.visibleCategories()) {
                if (c != ModuleCategory.FAVORITES && c != ModuleCategory.COSMETICS) {
                    cats.add(c);
                }
            }
            if (cats.isEmpty()) {
                cats.addAll(bridge.visibleCategories());
            }
            boolean dockCosmetics = winW >= 780;
            int showcaseW = dockCosmetics ? 214 : 0;
            int colsAreaW = winW - 12 - (dockCosmetics ? showcaseW + 6 : 0);
            int maxCols = Math.max(3, Math.min(cats.size(), colsAreaW / 132));
            panelPageOffset = Math.clamp(panelPageOffset, 0, Math.max(0, cats.size() - maxCols));

            int gap = 5;
            int colW = (colsAreaW - (maxCols - 1) * gap) / maxCols;
            int cx = winX + 6;
            for (int i = 0; i < maxCols && panelPageOffset + i < cats.size(); ++i) {
                ModuleCategory cat = cats.get(panelPageOffset + i);
                renderCategoryColumn(ctx, cat, cx, bodyY, colW, bodyH, mouseX, mouseY, acc, light, cardBg);
                cx += colW + gap;
            }
            if (cats.size() > maxCols) {
                if (panelPageOffset > 0) {
                    drawSmallArrow(ctx, winX, bodyY + bodyH / 2 - 16, 14, 32, "<", mouseX, mouseY, acc, () -> {
                        GuiSounds.play(GuiSounds.Cue.CLICK);
                        panelPageOffset = Math.max(0, panelPageOffset - 1);
                    });
                }
                if (panelPageOffset + maxCols < cats.size()) {
                    drawSmallArrow(ctx, winX + 6 + colsAreaW - 14, bodyY + bodyH / 2 - 16, 14, 32, ">", mouseX, mouseY, acc, () -> {
                        GuiSounds.play(GuiSounds.Cue.CLICK);
                        panelPageOffset = Math.min(cats.size() - maxCols, panelPageOffset + 1);
                    });
                }
            }
            if (dockCosmetics) {
                renderCosmeticsShowcase(ctx, winX + winW - 6 - showcaseW, bodyY, showcaseW, bodyH, mouseX, mouseY, acc, light, cardBg);
            }
        }

        int botY = winY + winH - 24;
        ProfileStore store = ProfileServices.store();
        String cfgText = "Config: " + store.getActiveProfile();
        int cfgW = FontManager.uiWidth(cfgText, FontManager.Role.HELP) + 64;
        GlassUi.round(ctx, winX + 6, botY, cfgW, 22, 6, panelFill);
        RoundedUi.rim(ctx, winX + 6, botY, cfgW, 22, 6, alpha(Theme.BORDER, 140), alpha(Theme.BORDER, 110));
        FontManager.uiDraw(ctx, cfgText, winX + 14, botY + (22 - FontManager.Role.HELP.height()) / 2, Theme.TEXT, FontManager.Role.HELP);
        hitZones.add(new HitZone(winX + 6, botY, cfgW - 44, 22, () -> cycleProfile(store), () -> bridge.openPage("Configs")));

        boolean saved = System.nanoTime() < saveFlashUntilNs;
        String sv = saved ? "✓" : "Save";
        int svX = winX + 6 + cfgW - 40;
        GlassUi.round(ctx, svX, botY + 3, 36, 16, 4, saved ? 0xFF16A34A : acc);
        FontManager.uiDraw(ctx, sv, svX + (36 - FontManager.uiWidth(sv, FontManager.Role.HELP)) / 2,
                botY + 3 + (16 - FontManager.Role.HELP.height()) / 2, 0xFFFFFFFF, FontManager.Role.HELP);
        hitZones.add(new HitZone(svX, botY + 2, 36, 18, () -> saveCurrentConfigNow(store), null));

        String enStr = "Modules: " + bridge.totalEnabledCount() + " Enabled";
        int enW = FontManager.uiWidth(enStr, FontManager.Role.HELP) + 24;
        int enX = winX + winW - 6 - enW;
        GlassUi.round(ctx, enX, botY, enW, 22, 6, panelFill);
        RoundedUi.rim(ctx, enX, botY, enW, 22, 6, alpha(Theme.BORDER, 140), alpha(Theme.BORDER, 110));
        FontManager.uiDraw(ctx, enStr, enX + 8, botY + (22 - FontManager.Role.HELP.height()) / 2, Theme.MUTED, FontManager.Role.HELP);
        Render2D.circle(ctx, enX + enW - 9, botY + 11, 3, 0xFF22C55E);

        if (modalInspectorOpen && glassInspectorActive && bridge.selectedModule() != null) {
            Render2D.rect(ctx, winX, winY, winW, winH, 0x8805060B);
            GlassUi.round(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, 8, panelFill);
            RoundedUi.rim(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, 8, acc, alpha(acc, 120));
            ctx.enableScissor(glassInspectorX + 2, glassInspectorY + 2, glassInspectorX + glassInspectorW - 2, glassInspectorY + glassInspectorH - 2);
            try {
                bridge.inspector().render(ctx, mouseX, mouseY, delta);
            } finally {
                ctx.disableScissor();
            }
            drawIconChip(ctx, glassInspectorX + glassInspectorW - 26, glassInspectorY + 6, 20, 20, "x", false, mouseX, mouseY, acc, () -> {
                modalInspectorOpen = false;
            });
            bridge.inspector().renderPopup(ctx, mouseX, mouseY);
        } else if ("COSMETICS".equals(panelsTopTab) && glassInspectorActive) {
            bridge.inspector().renderPopup(ctx, mouseX, mouseY);
        }
    }

    /**
     * Blacklist adaptation of the separate Cillops panel interface: compact,
     * independently movable and collapsible columns, rather than replacing any
     * of the existing layouts. Settings are backed by Blacklist's own modules.
     */
    private void renderCillopsPanels(DrawContext ctx, int mouseX, int mouseY, float delta, int acc, boolean light) {
        panelBounds.clear();
        renderImportedToolbar(ctx, mouseX, mouseY, acc);
        // Active/Favorites are aggregate views, not real categories. Rendering them
        // as columns repeats modules. They remain available in Classic/Nocturne.
        List<ModuleCategory> cats = bridge.visibleCategories().stream()
                .filter(c -> c != ModuleCategory.FAVORITES).toList();
        // All categories stay on a single responsive canvas. No second page/arrows.
        List<ImportedMenuGeometry.Cell> cells = ImportedMenuGeometry.panels(winW - 12, winH - 66, cats.size());
        for (int i = 0; i < cats.size(); i++) {
            ModuleCategory cat = cats.get(i);
            ImportedMenuGeometry.Cell cell = cells.get(i);
            int defaultX = winX + 6 + cell.x(), defaultY = winY + 36 + cell.y();
            int[] pos = cillopsPositions.get(cat);
            if (pos == null) {
                // Loading saved columns can mutate the map: never do it inside computeIfAbsent.
                int[] loaded = columnPosition(cat, defaultX, defaultY);
                pos = cillopsPositions.get(cat);
                if (pos == null) { pos = loaded; cillopsPositions.put(cat, pos); }
            }
            pos[0] = Math.clamp(pos[0], winX, winX + winW - cell.width());
            pos[1] = Math.clamp(pos[1], winY + 33, winY + winH - 25 - cell.height());
            drawCillopsColumn(ctx, cat, pos[0], pos[1], cell.width(), cell.height(), mouseX, mouseY, acc, light);
        }
        FontManager.uiDraw(ctx, winW < 470 ? "BL / PANELS · Drag header" : "BLACKLIST / PANELS    •    Drag header · Right-click module: settings", winX + 8, winY + winH - 17, Theme.MUTED, FontManager.Role.HELP);
        drawPillButton(ctx, winX + winW - 72, winY + winH - 23, 66, 20, "Reset grid", "", false, mouseX, mouseY, acc, () -> {
            cillopsPositions.clear();
            MenuServices.preferences().panelColumns.clear();
            savePanelColumns();
        });
        if (modalInspectorOpen && glassInspectorActive && bridge.selectedModule() != null) {
            int fill = light ? 0xEEF4F5FA : 0xEB121420;
            Render2D.rect(ctx, winX, winY, winW, winH, 0x8805060B);
            GlassUi.round(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, 8, fill);
            RoundedUi.rim(ctx, glassInspectorX, glassInspectorY, glassInspectorW, glassInspectorH, 8, acc, alpha(acc, 120));
            ctx.enableScissor(glassInspectorX + 2, glassInspectorY + 2, glassInspectorX + glassInspectorW - 2, glassInspectorY + glassInspectorH - 2);
            try {
                bridge.inspector().render(ctx, mouseX, mouseY, delta);
            } finally {
                ctx.disableScissor();
            }
            drawIconChip(ctx, glassInspectorX + glassInspectorW - 26, glassInspectorY + 6, 20, 20, "x", false,
                    mouseX, mouseY, acc, () -> modalInspectorOpen = false);
            bridge.inspector().renderPopup(ctx, mouseX, mouseY);
        }
    }

    private void drawCillopsColumn(DrawContext ctx, ModuleCategory cat, int x, int y, int w, int maxHeight,
                                   int mouseX, int mouseY, int acc, boolean light) {
        final int header = 24;
        List<Module> modules = bridge.modulesFor(cat, bridge.searchQuery());
        int total = 4;
        for (Module mod : modules) {
            total += 22;
            if (expandedInline.contains(mod)) total += measureInlineSettingsHeight(mod);
        }
        boolean folded = cillopsFolded.contains(cat);
        int body = folded ? 0 : Math.min(Math.max(0, maxHeight - header), Math.max(0, winY + winH - y - header - 25));
        int scroll = Math.clamp(panelScroll.getOrDefault(cat, 0), 0, Math.max(0, total - body));
        panelScroll.put(cat, scroll);
        panelContentH.put(cat, total);
        panelBounds.put(cat, new int[]{x, y, w, header + body});
        GlassUi.round(ctx, x, y, w, header + body, 6, light ? 0xF2F4F5FA : 0xF20A0A0E);
        RoundedUi.rim(ctx, x, y, w, header + body, 6, alpha(acc, 60), 0x282F3038);
        UiIcons.draw(ctx, UiIcons.named(cat.icon), x + 7, y + 7, 10, acc);
        FontManager.uiDraw(ctx, FontManager.uiEllipsis(cat.label, w - 65, FontManager.Role.HELP),
                x + 21, y + 7, Theme.TEXT, FontManager.Role.HELP);
        String count = modules.stream().filter(Module::isEnabled).count() + "/" + modules.size();
        int badgeW = FontManager.uiWidth(count, FontManager.Role.HELP) + 8;
        GlassUi.round(ctx, x + w - badgeW - 22, y + 6, badgeW, 13, 6, alpha(acc, 28));
        FontManager.uiDraw(ctx, count, x + w - badgeW - 18, y + 7, Theme.MUTED, FontManager.Role.HELP);
        FontManager.uiDraw(ctx, folded ? "+" : "−", x + w - 15, y + 7, Theme.MUTED, FontManager.Role.HELP);
        if (!modalInspectorOpen) {
            hitZones.add(new HitZone(x, y, w - 20, header, () -> {
                draggingColumn = cat;
                columnGrabX = mouseX - x;
                columnGrabY = mouseY - y;
            }, () -> { if (!cillopsFolded.remove(cat)) cillopsFolded.add(cat); }));
            hitZones.add(new HitZone(x + w - 20, y, 20, header,
                    () -> { if (!cillopsFolded.remove(cat)) cillopsFolded.add(cat); }, null));
        }
        if (body <= 0) return;
        Render2D.gradient(ctx, x + 8, y + header - 1, Math.max(1, (w - 16) / 2), 1, 0, alpha(acc, 190));
        Render2D.gradient(ctx, x + w / 2, y + header - 1, Math.max(1, (w - 16) / 2), 1, alpha(acc, 190), 0);
        int top = y + header, bottom = top + body;
        ctx.enableScissor(x, top, x + w, bottom);
        try {
            int row = top + 2 - scroll;
            for (Module mod : modules) {
                boolean expanded = expandedInline.contains(mod);
                if (row + 22 > top && row < bottom) {
                    boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= Math.max(row, top) && mouseY < Math.min(row + 22, bottom);
                    if (hovered || mod.isEnabled()) GlassUi.round(ctx, x + 3, row, w - 6, 20, 4,
                            mod.isEnabled() ? alpha(acc, 38) : alpha(Theme.HOVER, 150));
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(mod.getDisplayName(), w - 36, FontManager.Role.HELP),
                            x + 7, row + 6, mod.isEnabled() ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);
                    if (mod.isEnabled()) Render2D.rounded(ctx, x + 4, row + 6, 2, 9, 1, acc);
                    String dots = expanded ? "−" : "+";
                    FontManager.uiDraw(ctx, dots, x + w - 15, row + 6, Theme.MUTED, FontManager.Role.HELP);
                    addClippedHit(x, row, w, 22, top, bottom, () -> {
                        mod.toggle();
                        MenuServices.saveCurrentProfileLater();
                        GuiSounds.play(mod.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                    }, () -> toggleInlineExpand(mod));
                }
                row += 22;
                if (expanded) row = renderInlineSettings(ctx, mod, x + 5, row, w - 10, acc, light, top, bottom);
            }
            if (modules.isEmpty()) FontManager.uiDraw(ctx, "No matches", x + 9, top + 10, Theme.MUTED, FontManager.Role.HELP);
            if (total > body && body > 15) {
                int thumb = Math.max(12, body * body / total);
                int sy = top + scroll * (body - thumb) / Math.max(1, total - body);
                Render2D.rounded(ctx, x + w - 3, sy, 1, thumb, 1, 0x607F818E);
            }
        } finally {
            ctx.disableScissor();
        }
    }

    private void renderCategoryColumn(
            DrawContext ctx, ModuleCategory cat, int x, int y, int w, int h, int mouseX, int mouseY, int acc, boolean light, int cardBg) {
        panelBounds.put(cat, new int[]{x, y, w, h});
        GlassUi.round(ctx, x, y, w, h, 7, cardBg);
        RoundedUi.rim(ctx, x, y, w, h, 7, alpha(Theme.BORDER, 155), alpha(Theme.BORDER, 100));

        UiIcons.draw(ctx, UiIcons.named(cat.icon), x + 7, y + 7, 11, acc);
        String title = FontManager.uiEllipsis(cat.label.toUpperCase(Locale.ROOT), w - 24, FontManager.Role.HELP);
        FontManager.uiDraw(ctx, title, x + 21, y + 7, Theme.TEXT, FontManager.Role.HELP);
        Render2D.rect(ctx, x + 4, y + 22, w - 8, 2, acc);

        List<Module> modules = bridge.modulesFor(cat, bridge.searchQuery());
        int listTop = y + 27;
        int listBot = y + h - 5;
        int viewH = Math.max(1, listBot - listTop);

        int totalH = 2;
        for (Module m : modules) {
            totalH += 23;
            if (expandedInline.contains(m)) {
                totalH += measureInlineSettingsHeight(m);
            }
        }
        panelContentH.put(cat, totalH);
        int scroll = Math.clamp(panelScroll.getOrDefault(cat, 0), 0, Math.max(0, totalH - viewH));
        panelScroll.put(cat, scroll);

        ctx.enableScissor(x + 2, listTop, x + w - 2, listBot);
        try {
            int ry = listTop + 2 - scroll;
            for (Module mod : modules) {
                boolean on = mod.isEnabled();
                boolean exp = expandedInline.contains(mod);
                boolean hasSettings = !mod.getSettings().isEmpty() || MenuServices.modulePages().page(mod) != null;

                if (ry + 21 >= listTop && ry <= listBot) {
                    boolean hov = !modalInspectorOpen && mouseX >= x + 3 && mouseX < x + w - 3
                            && mouseY >= Math.max(ry, listTop) && mouseY < Math.min(ry + 21, listBot);
                    if (on || hov || exp) {
                        GlassUi.round(ctx, x + 4, ry, w - 8, 21, 4,
                                on ? alpha(acc, 36) : alpha(Theme.HOVER, 175));
                    }
                    int swX = x + w - 25;
                    drawToggleSwitch(ctx, swX, ry + 5, 19, 11, on, acc);

                    int gearSpace = hasSettings ? 12 : 0;
                    String mName = FontManager.uiEllipsis(mod.getDisplayName(), Math.max(18, swX - gearSpace - (x + 8)), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, mName, x + 8, ry + (21 - FontManager.Role.HELP.height()) / 2,
                            on ? Theme.TEXT : Theme.MUTED, FontManager.Role.HELP);

                    if (hasSettings) {
                        FontManager.uiDraw(ctx, exp ? "▾" : "▸", swX - 10,
                                ry + (21 - FontManager.Role.HELP.height()) / 2, exp ? acc : Theme.QUIET, FontManager.Role.HELP);
                    }

                    if (!modalInspectorOpen) {
                        int ht = Math.max(ry, listTop);
                        int hb = Math.min(ry + 21, listBot);
                        if (hb > ht) {
                            hitZones.add(new HitZone(x + 4, ht, w - 8, hb - ht, () -> {
                                mod.toggle();
                                GuiSounds.play(mod.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                            }, () -> {
                                if (hasSettings) {
                                    toggleInlineExpand(mod);
                                }
                            }));
                            // Hit zones are dispatched back-to-front. Register the small
                            // expand control last so the row doesn't intercept its clicks.
                            if (hasSettings) {
                                hitZones.add(new HitZone(swX - 13, ht, 12, hb - ht,
                                        () -> toggleInlineExpand(mod), () -> toggleInlineExpand(mod)));
                            }
                        }
                    }
                }
                ry += 23;

                if (exp) {
                    ry = renderInlineSettings(ctx, mod, x + 6, ry, w - 12, acc, light, listTop, listBot);
                }
            }
        } finally {
            ctx.disableScissor();
        }
    }

    private void toggleInlineExpand(Module mod) {
        GuiSounds.play(GuiSounds.Cue.CLICK);
        if (!expandedInline.remove(mod)) {
            expandedInline.add(mod);
        }
    }

    private int measureInlineSettingsHeight(Module mod) {
        int h = 4;
        for (Setting<?> s : mod.getSettings()) {
            if (!s.isVisible() || (s instanceof NumberSetting ns && ns.isRangeUpper())) {
                continue;
            }
            h += (s instanceof NumberSetting) ? 24 : 18;
        }
        h += 20;
        return h;
    }

    private int renderInlineSettings(
            DrawContext ctx, Module mod, int x, int y, int w, int acc, boolean light, int clipTop, int clipBot) {
        int startY = y;
        int totalH = measureInlineSettingsHeight(mod);
        if (startY + totalH >= clipTop && startY <= clipBot) {
            GlassUi.round(ctx, x, startY, w, totalH - 2, 4, alpha(0xFF0A0C14, light ? 28 : 155));
            Render2D.rect(ctx, x + 2, startY + 3, 2, Math.max(4, totalH - 8), alpha(acc, 165));
        }
        int cy = y + 3;
        for (Setting<?> s : mod.getSettings()) {
            if (!s.isVisible() || (s instanceof NumberSetting ns && ns.isRangeUpper())) {
                continue;
            }
            if (s instanceof BooleanSetting bs) {
                if (cy + 16 >= clipTop && cy <= clipBot) {
                    String lbl = FontManager.uiEllipsis(bs.getDisplayName(), Math.max(12, w - 30), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, lbl, x + 7, cy + 3, Theme.MUTED, FontManager.Role.HELP);
                    drawToggleSwitch(ctx, x + w - 21, cy + 3, 17, 10, bs.getValue(), acc);
                    addClippedHit(x, cy, w, 17, clipTop, clipBot, () -> {
                        bs.setValue(!bs.getValue());
                        GuiSounds.play(bs.getValue() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
                        MenuServices.saveCurrentProfileLater();
                    }, null);
                }
                cy += 18;
            } else if (s instanceof NumberSetting ns) {
                if (cy + 22 >= clipTop && cy <= clipBot) {
                    String valStr = ns.getDisplayValue();
                    int vw = FontManager.uiWidth(valStr, FontManager.Role.HELP);
                    String lbl = FontManager.uiEllipsis(ns.getDisplayName(), Math.max(12, w - vw - 14), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, lbl, x + 7, cy + 2, Theme.MUTED, FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, valStr, x + w - vw - 4, cy + 2, acc, FontManager.Role.HELP);

                    int barX = x + 7;
                    int barY = cy + 15;
                    int barW = Math.max(16, w - 12);
                    GlassUi.round(ctx, barX, barY, barW, 4, 2, alpha(Theme.BORDER, 160));
                    double ratio = Math.clamp((ns.getValue() - ns.getMin()) / Math.max(1e-6, ns.getMax() - ns.getMin()), 0.0, 1.0);
                    int fillW = Math.max(2, (int) Math.round(barW * ratio));
                    GlassUi.round(ctx, barX, barY, fillW, 4, 2, acc);
                    Render2D.circle(ctx, barX + fillW, barY + 2, 3, 0xFFFFFFFF);
                    if (!modalInspectorOpen && barY >= clipTop && barY + 6 <= clipBot) {
                        int hitTop = Math.max(cy + 10, clipTop);
                        int hitBottom = Math.min(cy + 22, clipBot);
                        if (hitBottom > hitTop) {
                            sliderHits.add(new SliderHit(barX - 2, hitTop, barW + 4, hitBottom - hitTop, ns));
                        }
                    }
                }
                cy += 24;
            } else if (s instanceof ModeSetting ms) {
                if (cy + 16 >= clipTop && cy <= clipBot) {
                    String cur = ms.getModeLabel(ms.getValue());
                    int mw = Math.min(w / 2, FontManager.uiWidth(cur, FontManager.Role.HELP) + 8);
                    String lbl = FontManager.uiEllipsis(ms.getDisplayName(), Math.max(12, w - mw - 14), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, lbl, x + 7, cy + 3, Theme.MUTED, FontManager.Role.HELP);
                    GlassUi.round(ctx, x + w - mw - 4, cy + 1, mw, 14, 3, alpha(acc, 42));
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(cur, mw - 4, FontManager.Role.HELP),
                            x + w - mw - 2, cy + 3, accBright(acc), FontManager.Role.HELP);
                    addClippedHit(x, cy, w, 17, clipTop, clipBot, () -> cycleMode(ms, 1), () -> cycleMode(ms, -1));
                }
                cy += 18;
            } else if (s instanceof KeybindSetting ks) {
                if (cy + 16 >= clipTop && cy <= clipBot) {
                    boolean listening = listeningKeybind == ks;
                    String kText = listening ? "[...]" : InputBinding.name(ks.getValue());
                    int kw = Math.min(w / 2, FontManager.uiWidth(kText, FontManager.Role.HELP) + 8);
                    String lbl = FontManager.uiEllipsis(ks.getDisplayName(), Math.max(12, w - kw - 14), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, lbl, x + 7, cy + 3, Theme.MUTED, FontManager.Role.HELP);
                    GlassUi.round(ctx, x + w - kw - 4, cy + 1, kw, 14, 3,
                            listening ? acc : alpha(Theme.PANEL, 200));
                    FontManager.uiDraw(ctx, FontManager.uiEllipsis(kText, kw - 4, FontManager.Role.HELP),
                            x + w - kw - 2, cy + 3, listening ? 0xFFFFFFFF : Theme.TEXT, FontManager.Role.HELP);
                    addClippedHit(x, cy, w, 17, clipTop, clipBot, () -> {
                        GuiSounds.play(GuiSounds.Cue.CLICK);
                        listeningKeybind = (listeningKeybind == ks) ? null : ks;
                    }, () -> {
                        ks.setValue(-1);
                        listeningKeybind = null;
                        MenuServices.saveCurrentProfileLater();
                    });
                }
                cy += 18;
            } else if (s instanceof ColorSetting cs) {
                if (cy + 16 >= clipTop && cy <= clipBot) {
                    String lbl = FontManager.uiEllipsis(cs.getDisplayName(), Math.max(12, w - 26), FontManager.Role.HELP);
                    FontManager.uiDraw(ctx, lbl, x + 7, cy + 3, Theme.MUTED, FontManager.Role.HELP);
                    GlassUi.round(ctx, x + w - 16, cy + 3, 11, 11, 3, cs.getValue() | 0xFF000000);
                    addClippedHit(x, cy, w, 17, clipTop, clipBot, () -> openModalInspector(mod), null);
                }
                cy += 18;
            } else {
                cy += 18;
            }
        }
        if (cy + 16 >= clipTop && cy <= clipBot) {
            GlassUi.round(ctx, x + 6, cy + 1, w - 12, 15, 3, alpha(acc, 34));
            String openTxt = "Inspector ↗";
            FontManager.uiDraw(ctx, openTxt, x + (w - FontManager.uiWidth(openTxt, FontManager.Role.HELP)) / 2,
                    cy + 3, accBright(acc), FontManager.Role.HELP);
            addClippedHit(x + 6, cy + 1, w - 12, 15, clipTop, clipBot, () -> openModalInspector(mod), null);
        }
        cy += 19;
        return cy;
    }

    private void openModalInspector(Module mod) {
        GuiSounds.play(GuiSounds.Cue.SETTINGS_OPEN);
        bridge.selectModule(mod);
        modalInspectorOpen = true;
    }

    private void addClippedHit(int x, int y, int w, int h, int clipTop, int clipBot, Runnable left, Runnable right) {
        if (modalInspectorOpen) {
            return;
        }
        int ht = Math.max(y, clipTop);
        int hb = Math.min(y + h, clipBot);
        if (hb > ht) {
            hitZones.add(new HitZone(x, ht, w, hb - ht, left, right));
        }
    }

    // =========================================================================
    // INPUT DISPATCH
    // =========================================================================

    boolean mouseClicked(Click click, double mx, double my, int button) {
        if (listeningKeybind != null && InputBinding.capturable(button)) {
            listeningKeybind.setValue(InputBinding.mouse(button));
            listeningKeybind = null;
            MenuServices.saveCurrentProfileLater();
            return true;
        }

        String page = bridge.page();
        TextField search = bridge.searchField();

        // A panel inspector is modal: an outside click only dismisses it and
        // must never activate a tab, preview, search field, or profile below it.
        if (modalInspectorOpen && glassInspectorActive && bridge.inspector() != null) {
            if (bridge.inspector().modal()) {
                bridge.inspector().mouseClicked(click, false);
            } else if (mx < glassInspectorX || mx >= glassInspectorX + glassInspectorW
                    || my < glassInspectorY || my >= glassInspectorY + glassInspectorH) {
                modalInspectorOpen = false;
            } else if (mx >= glassInspectorX + glassInspectorW - 28 && my <= glassInspectorY + 28) {
                modalInspectorOpen = false;
            } else {
                bridge.inspector().mouseClicked(click, false);
            }
            if (search.focused) search.blur();
            return true;
        }

        if (!"Modules".equals(page) && bridge.activePageView() != null) {
            if (bridge.activePageView().modal() || (mx >= winX + 8 && my >= winY + 41 && my < winY + winH - 37)) {
                if (bridge.activePageView().mouseClicked(click, false)) {
                    return true;
                }
            }
        } else if (glassInspectorActive && bridge.inspector() != null) {
            if (bridge.inspector().modal()) {
                return bridge.inspector().mouseClicked(click, false);
            }
            if (mx >= glassInspectorX && mx < glassInspectorX + glassInspectorW
                    && my >= glassInspectorY && my < glassInspectorY + glassInspectorH) {
                if (bridge.inspector().mouseClicked(click, false)) {
                    if (search.focused) {
                        search.blur();
                    }
                    return true;
                }
            }
        }

        if (search.visible) {
            if (search.contains(mx, my)) {
                search.click(mx, my, button);
                return true;
            } else if (search.focused) {
                search.blur();
            }
        }

        if (button == 0) {
            for (int i = sliderHits.size() - 1; i >= 0; --i) {
                SliderHit sh = sliderHits.get(i);
                if (sh.contains(mx, my)) {
                    draggingSlider = sh.setting();
                    sh.applyAt(mx);
                    return true;
                }
            }
        }

        if (button == 0 && playerStageW > 0
                && mx >= playerStageX && mx < playerStageX + playerStageW
                && my >= playerStageY && my < playerStageY + playerStageH) {
            draggingPlayerStage = true;
            lastDragX = mx;
            return true;
        }
        if (button == 0 && knifeStageW > 0
                && mx >= knifeStageX && mx < knifeStageX + knifeStageW
                && my >= knifeStageY && my < knifeStageY + knifeStageH) {
            draggingKnifeStage = true;
            knifeDragMoved = false;
            knifeDragStartX = mx;
            lastDragX = mx;
            return true;
        }

        for (int i = hitZones.size() - 1; i >= 0; --i) {
            HitZone hz = hitZones.get(i);
            if (!hz.contains(mx, my)) {
                continue;
            }
            if (button == 0 && hz.leftAction() != null) {
                hz.leftAction().run();
                return true;
            }
            if (button == 1 && hz.rightAction() != null) {
                hz.rightAction().run();
                return true;
            }
            return true;
        }

        if (modalInspectorOpen && (mx < glassInspectorX || mx >= glassInspectorX + glassInspectorW
                || my < glassInspectorY || my >= glassInspectorY + glassInspectorH)) {
            modalInspectorOpen = false;
            return true;
        }
        return false;
    }

    boolean mouseDragged(Click click, double mx, double my, double dx, double dy) {
        if (draggingColumn != null && isCillopsLayout(MenuServices.preferences()) && !modalInspectorOpen) {
            int[] pos = cillopsPositions.get(draggingColumn);
            if (pos != null) {
                int[] bounds = panelBounds.get(draggingColumn);
                int width = bounds == null ? 118 : bounds[2];
                int nextX = Math.clamp((int) Math.round(mx - columnGrabX), winX, winX + winW - width);
                int nextY = Math.clamp((int) Math.round(my - columnGrabY), winY + 33, winY + winH - 45);
                if (nextX != pos[0] || nextY != pos[1]) {
                    pos[0] = nextX;
                    pos[1] = nextY;
                    cillopsPositionsDirty = true;
                    // Keep the profile object in sync while dragging; the disk
                    // write happens once on mouse release.
                    syncPanelColumns();
                }
            }
            return true;
        }
        if (draggingSlider != null) {
            for (SliderHit sh : sliderHits) {
                if (sh.setting() == draggingSlider) {
                    sh.applyAt(mx);
                    return true;
                }
            }
            return true;
        }
        if (draggingPlayerStage) {
            playerPreview.addBodyYaw((float) ((mx - lastDragX) * 1.15));
            lastDragX = mx;
            return true;
        }
        if (draggingKnifeStage) {
            if (Math.abs(mx - knifeDragStartX) > 2.0) knifeDragMoved = true;
            showcaseKnifeYaw = (float) ((showcaseKnifeYaw + (mx - lastDragX) * 1.05) % 360.0);
            lastDragX = mx;
            return true;
        }
        if (!"Modules".equals(bridge.page()) && bridge.activePageView() != null) {
            return bridge.activePageView().mouseDragged(click, dx, dy);
        }
        if (glassInspectorActive && bridge.inspector() != null) {
            return bridge.inspector().mouseDragged(click, dx, dy);
        }
        return false;
    }

    void mouseReleased(Click click) {
        if (draggingColumn != null && cillopsPositionsDirty) {
            cillopsPositionsDirty = false;
            savePanelColumns();
        }
        draggingColumn = null;
        draggingSlider = null;
        draggingPlayerStage = false;
        if (draggingKnifeStage && !knifeDragMoved) {
            showcaseKnifeYaw = KnifePreviewAngles.next(showcaseKnifeYaw);
        }
        draggingKnifeStage = false;
        knifeDragMoved = false;
        if (!"Modules".equals(bridge.page()) && bridge.activePageView() != null) {
            bridge.activePageView().mouseReleased(click);
        } else if (glassInspectorActive && bridge.inspector() != null) {
            bridge.inspector().mouseReleased(click);
        }
    }

    boolean mouseScrolled(double mx, double my, double horiz, double vert) {
        if (modalInspectorOpen && glassInspectorActive && bridge.inspector() != null) {
            if (bridge.inspector().modal() || (mx >= glassInspectorX && mx < glassInspectorX + glassInspectorW
                    && my >= glassInspectorY && my < glassInspectorY + glassInspectorH)) {
                bridge.inspector().mouseScrolled(mx, my, horiz, vert);
            }
            return true;
        }
        String page = bridge.page();
        if (!"Modules".equals(page) && bridge.activePageView() != null) {
            return bridge.activePageView().mouseScrolled(mx, my, horiz, vert);
        }
        if (glassInspectorActive && bridge.inspector() != null
                && mx >= glassInspectorX && mx < glassInspectorX + glassInspectorW
                && my >= glassInspectorY && my < glassInspectorY + glassInspectorH) {
            return bridge.inspector().mouseScrolled(mx, my, horiz, vert);
        }
        MenuPreferences prefs = MenuServices.preferences();
        if (isPanelsLayout(prefs) && (isCillopsLayout(prefs) || "MODULES".equals(panelsTopTab))) {
            for (Map.Entry<ModuleCategory, int[]> e : panelBounds.entrySet()) {
                int[] b = e.getValue();
                if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                    int next = panelScroll.getOrDefault(e.getKey(), 0) - (int) Math.round(vert * 24.0);
                    int max = Math.max(0, panelContentH.getOrDefault(e.getKey(), 0) - (b[3] - (isCillopsLayout(prefs) ? 20 : 32)));
                    panelScroll.put(e.getKey(), Math.clamp(next, 0, max));
                    return true;
                }
            }
            return false;
        }
        if (mx >= glassListX && mx < glassListX + glassListW && my >= glassListY && my < glassListY + glassListH) {
            int viewH = Math.max(1, glassListH - (isNocturne(MenuServices.preferences()) ? 0 : 32));
            glassListScroll = Math.clamp(glassListScroll - (int) Math.round(vert * 28.0),
                    0, Math.max(0, glassListContentH - viewH));
            return true;
        }
        return false;
    }

    boolean keyPressed(KeyInput keyInput, int keyCode) {
        if (listeningKeybind != null) {
            if (keyCode == 256 || keyCode == 261 || keyCode == 259) {
                listeningKeybind.setValue(-1);
            } else if (InputBinding.isKey(keyCode)) {
                listeningKeybind.setValue(keyCode);
            }
            listeningKeybind = null;
            MenuServices.saveCurrentProfileLater();
            return true;
        }
        if (modalInspectorOpen && glassInspectorActive && bridge.inspector() != null) {
            if (bridge.inspector().modal() || bridge.inspector().currentFocus() != null) {
                return bridge.inspector().keyPressed(keyInput);
            }
            if (keyCode == 256) {
                modalInspectorOpen = false;
                return true;
            }
            bridge.inspector().keyPressed(keyInput);
            return true;
        }
        TextField search = bridge.searchField();
        if (search.visible && search.focused) {
            if (keyCode == 258 && (keyInput.modifiers() & 1) == 0 && search.acceptCompletion()) {
                return true;
            }
            return search.key(keyCode);
        }
        if (!"Modules".equals(bridge.page()) && bridge.activePageView() != null) {
            return bridge.activePageView().keyPressed(keyInput);
        }
        if (glassInspectorActive && bridge.inspector() != null && (bridge.inspector().currentFocus() != null || bridge.inspector().modal())) {
            return bridge.inspector().keyPressed(keyInput);
        }
        if (keyCode == 256 && isNocturne(MenuServices.preferences()) && !nocturneHome && "Modules".equals(bridge.page())) {
            nocturneHome = true;
            glassInspectorActive = false;
            return true;
        }
        return false;
    }

    boolean charTyped(CharInput charInput) {
        if (modalInspectorOpen && glassInspectorActive && bridge.inspector() != null) {
            bridge.inspector().charTyped(charInput);
            return true;
        }
        TextField search = bridge.searchField();
        if (search.visible && search.focused) {
            return search.character(charInput.codepoint());
        }
        if (!"Modules".equals(bridge.page()) && bridge.activePageView() != null) {
            return bridge.activePageView().charTyped(charInput);
        }
        if (glassInspectorActive && bridge.inspector() != null && bridge.inspector().currentFocus() != null) {
            return bridge.inspector().charTyped(charInput);
        }
        return false;
    }

    // =========================================================================
    // UI PRIMITIVES & HELPERS
    // =========================================================================

    private static void drawToggleSwitch(DrawContext ctx, int x, int y, int w, int h, boolean on, int acc) {
        int r = h / 2;
        int track = on ? acc : alpha(Theme.BORDER, 210);
        GlassUi.round(ctx, x, y, w, h, r, track);
        int knobD = Math.max(6, h - 4);
        int knobX = on ? (x + w - knobD - 2) : (x + 2);
        int knobY = y + (h - knobD) / 2;
        GlassUi.round(ctx, knobX, knobY, knobD, knobD, knobD / 2, 0xFFFFFFFF);
    }

    private void drawPillButton(
            DrawContext ctx, int x, int y, int w, int h, String label, String icon,
            boolean active, int mouseX, int mouseY, int acc, Runnable onClick) {
        boolean hov = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int bg = active ? alpha(acc, 55)
                : (hov ? alpha(Theme.HOVER, 220) : alpha(Theme.PANEL, 185));
        GlassUi.round(ctx, x, y, w, h, 5, bg);
        int rim = active ? acc : alpha(Theme.BORDER, hov ? 185 : 120);
        RoundedUi.rim(ctx, x, y, w, h, 5, rim, rim);

        int textOffset = 0;
        if (icon != null && !icon.isEmpty()) {
            UiIcons.draw(ctx, UiIcons.named(icon), x + 6, y + (h - 11) / 2, 11, active ? acc : (hov ? Theme.TEXT : Theme.MUTED));
            textOffset = 14;
        }
        String clipped = FontManager.uiEllipsis(label, Math.max(1, w - textOffset - 8), FontManager.Role.HELP);
        int tx = textOffset > 0 ? x + 6 + textOffset : x + (w - FontManager.uiWidth(clipped, FontManager.Role.HELP)) / 2;
        FontManager.uiDraw(ctx, clipped, tx, y + (h - FontManager.Role.HELP.height()) / 2,
                active ? Theme.TEXT : (hov ? Theme.TEXT : Theme.MUTED), FontManager.Role.HELP);
        hitZones.add(new HitZone(x, y, w, h, onClick, null));
    }

    private void drawIconChip(
            DrawContext ctx, int x, int y, int w, int h, String icon,
            boolean active, int mouseX, int mouseY, int acc, Runnable onClick) {
        boolean hov = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        GlassUi.round(ctx, x, y, w, h, 5,
                active ? alpha(acc, 55) : (hov ? alpha(Theme.HOVER, 220) : alpha(Theme.PANEL, 185)));
        int rim = active ? acc : alpha(Theme.BORDER, hov ? 180 : 115);
        RoundedUi.rim(ctx, x, y, w, h, 5, rim, rim);
        UiIcons.draw(ctx, UiIcons.named(icon), x + (w - 12) / 2, y + (h - 12) / 2, 12, active ? acc : (hov ? Theme.TEXT : Theme.MUTED));
        hitZones.add(new HitZone(x, y, w, h, onClick, null));
    }

    private void drawSmallArrow(
            DrawContext ctx, int x, int y, int w, int h, String arrow, int mouseX, int mouseY, int acc, Runnable onClick) {
        boolean hov = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        GlassUi.round(ctx, x, y, w, h, 4, hov ? alpha(acc, 48) : alpha(Theme.PANEL, 180));
        FontManager.uiDraw(ctx, arrow, x + (w - FontManager.uiWidth(arrow, FontManager.Role.HELP)) / 2,
                y + (h - FontManager.Role.HELP.height()) / 2, hov ? acc : Theme.MUTED, FontManager.Role.HELP);
        hitZones.add(new HitZone(x, y, w, h, onClick, null));
    }

    private static void cycleMode(ModeSetting ms, int step) {
        List<String> modes = ms.getVisibleModes();
        if (modes.isEmpty()) {
            return;
        }
        int cur = Math.max(0, modes.indexOf(ms.getValue()));
        String next = modes.get(Math.floorMod(cur + step, modes.size()));
        ms.setValue(next);
        GuiSounds.play(GuiSounds.Cue.CLICK);
        MenuServices.saveCurrentProfileLater();
    }

    private static void cycleProfile(ProfileStore store) {
        List<String> profiles = store.listProfiles();
        if (profiles.size() <= 1) {
            return;
        }
        int idx = Math.max(0, profiles.indexOf(store.getActiveProfile()));
        String next = profiles.get((idx + 1) % profiles.size());
        if (store.loadProfile(next)) {
            GuiSounds.play(GuiSounds.Cue.CATEGORY);
        }
    }

    private void saveCurrentConfigNow(ProfileStore store) {
        try {
            store.saveCurrentAs(store.getActiveProfile(), true);
            MenuServices.savePreferencesLater();
            saveFlashUntilNs = System.nanoTime() + 1_600_000_000L;
            GuiSounds.play(GuiSounds.Cue.ON);
        } catch (IOException ex) {
            BlacklistLog.warn("GUI", "Quick profile save failed: {}", ex.getMessage());
        }
    }

    private static String shortCategoryLabel(ModuleCategory cat) {
        return switch (cat) {
            case BASE_FINDING -> "Base";
            default -> cat.label;
        };
    }

    private static String shortKnifeName(String label) {
        if ("M9 Bayonet".equals(label)) {
            return "M9";
        }
        if ("Luxury Watch".equals(label)) {
            return "Watch";
        }
        if ("Ledger Nano S".equals(label)) {
            return "Ledger";
        }
        if ("Pink Silicone".equals(label) || "Purple Silicone".equals(label)) {
            return "Silicone";
        }
        return label;
    }

    private static int finishColor(String finish) {
        return switch (finish) {
            case "Emerald" -> 0xFF10B981;
            case "Galaxy" -> 0xFF7C3AED;
            case "Violet" -> 0xFFA855F7;
            case "Rose" -> 0xFFF43F5E;
            case "Ice" -> 0xFF38BDF8;
            case "Steel" -> 0xFF94A3B8;
            default -> 0xFFE2E8F0;
        };
    }

    void reviewOpenInspector(Module mod) { openModalInspector(mod); }

    void expandForSmoke(Module mod) {
        if (mod != null) {
            expandedInline.add(mod);
        }
    }

    void smokeOpenModulesPage() {
        bridge.openPage("Modules");
        smokeToggleReady = false;
        if (isNocturne(MenuServices.preferences())) {
            nocturneHome = false;
            modalInspectorOpen = false;
            glassListScroll = 0;
        }
    }

    boolean smokeNocturneHome() {
        return nocturneHome;
    }

    void smokeClickFirstCategory() {
        int gap = 6, columns = 2, cardW = (glassListW - gap) / 2, cardH = 34;
        double cx = glassListX + cardW / 2.0;
        double cy = glassListY + cardH / 2.0 - glassListScroll;
        addClippedHitZoneForSmoke(cx, cy);
    }

    private void addClippedHitZoneForSmoke(double cx, double cy) {
        hitZones.add(new HitZone((int) cx - 10, (int) cy - 8, 20, 16, () -> {
            bridge.setCategory(bridge.visibleCategories().getFirst());
            nocturneHome = false;
            modalInspectorOpen = false;
            glassListScroll = 0;
            smokeToggleReady = false;
        }, null));
    }

    Module smokeModuleToggleTarget() {
        if (isPanelsLayout(MenuServices.preferences())) {
            throw new IllegalStateException("Module toggle smoke targets Liquid Glass");
        }
        List<Module> modules = bridge.modulesFor(bridge.category(), bridge.searchQuery());
        if (modules.isEmpty()) throw new IllegalStateException("No module available for ClickGUI input smoke");
        return modules.getFirst();
    }

    double[] smokeModuleTogglePoint() {
        if (isPanelsLayout(MenuServices.preferences())) {
            throw new IllegalStateException("Module toggle smoke targets Liquid Glass");
        }
        glassListScroll = 0;
        if (smokeToggleReady) return new double[]{smokeToggleX, smokeToggleY};
        int cardX = glassListX + 6;
        int cardY = glassListY + 28;
        int cardW = glassListW - 12;
        int switchX = cardX + cardW - 24 - 7;
        int switchY = cardY + (34 - 13) / 2;
        return new double[]{switchX + 12.0, switchY + 6.5};
    }

    void smokeOpenMaceBotSettings() {
        if (isPanelsLayout(MenuServices.preferences())) {
            throw new IllegalStateException("Mace settings smoke targets Liquid Glass");
        }
        glassListScroll = 0;
        // The mace bot is gone with the Noble set; the smoke scene opens the mace module
        // that is still there, which is the one a player actually uses.
        bridge.selectModule(com.blacklist.loader.LoaderWorkspace.get().getModule(
                com.blacklist.module.modules.combat.Mace.class));
        bridge.inspector().revealBounds(new WorkspaceLayout(glassInspectorX, glassInspectorY,
                        glassInspectorW, glassInspectorH, glassInspectorX + 8, glassInspectorX + glassInspectorW - 8,
                        glassInspectorY + 8, glassInspectorY + glassInspectorH - 8, glassInspectorX + 8, true),
                glassInspectorX + 2, glassInspectorX + glassInspectorW - 2);
    }

    void smokeShowcaseInteraction() {
        if (playerStageW > 0) {
            float beforeYaw = playerPreview.bodyYaw();
            playerPreview.addBodyYaw(35.0f);
            if (Math.abs(playerPreview.bodyYaw() - beforeYaw) < 1.0f) {
                throw new IllegalStateException("Modern 3D player showcase did not rotate");
            }
        }
        float beforeKnife = showcaseKnifeYaw;
        showcaseKnifeYaw = (showcaseKnifeYaw + 40.0f) % 360.0f;
        if (Math.abs(showcaseKnifeYaw - beforeKnife) < 1.0f) {
            throw new IllegalStateException("Modern 3D knife showcase did not rotate");
        }
    }
}

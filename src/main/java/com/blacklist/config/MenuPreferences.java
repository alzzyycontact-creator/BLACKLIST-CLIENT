/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.config.BlacklistPreset;
import com.blacklist.config.SettingBinds;
import com.blacklist.gui.ClickGuiMotion;
import com.blacklist.gui.menu.CinematicSettings;
import com.blacklist.gui.menu.MenuAtmosphere;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Theme;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public final class MenuPreferences {
    public static final int DEFAULT_LEGIT_MODE_KEY = 47;
    public MenuAtmosphere background = MenuAtmosphere.NEBULA;
    public boolean motion = true;
    public boolean updateAutoCheck = true;
    public String updateSkippedRelease = "";
    public String updateSeenReceipt = "";
    public boolean discordPresence = true;
    public boolean legitMode;
    public int legitModeKey = 47;
    public CinematicSettings.Season menuSeason = CinematicSettings.Season.SUMMER;
    public CinematicSettings.Quality menuQuality = CinematicSettings.Quality.HIGH;
    public double menuTime = 0.33;
    public boolean cinematicMenu = true;
    public double mainMenuDonutX = .94;
    public double mainMenuDonutY = .72;
    public boolean customMenu = true;
    public boolean clickGuiLight;
    public boolean clickGuiGradient;
    /** Classic stays the default; imported visual layouts reuse the same modules/settings. */
    public static final List<String> CLICK_GUI_LAYOUTS = List.of("Classic Menu", "Eclipse Menu");
    public String clickGuiLayout = "Classic Menu";
    public boolean eclipsePlayerPreview = true;
    public boolean eclipseFollowMouse = true;
    public static final List<String> ECLIPSE_OPEN_ANIMATIONS = List.of("Eclipse", "Fade", "Tilt", "Slide", "Pop", "Zoom", "CRT");
    public String eclipseAnimation = "Eclipse";
    public int eclipseDuration = 320;
    public String eclipseCloseAnimation = "Reverse";
    public boolean homeFollowMouse = true;
    public boolean homePlatform = true;
    public static String normalizeLayout(String name) {
        if (List.of("Eclipse Menu", "Nocturne Menu", "Panel Menu", "Cillops Panels", "Category Panels").contains(name == null ? "" : name)) return "Eclipse Menu";
        return "Classic Menu";
    }
    public boolean eclipse() { return "Eclipse Menu".equals(normalizeLayout(clickGuiLayout)); }
    public String openingAnimation() { return eclipse() ? eclipseAnimation : clickGuiAnimation; }
    public int animationDuration() { return eclipse() ? eclipseDuration : clickGuiDuration; }
    static final int CLICK_GUI_LAYOUT_REVISION = 2;
    /** At most 32 persisted panel positions; old single-row packing resets on revision change. */
    public final Map<String, int[]> panelColumns = new java.util.HashMap<>();
    static final int PANEL_COLUMNS_REVISION = 3;
    static final int PANEL_COLUMN_LIMIT = 10000;
    public String clickGuiAnimation = "Fade";
    public static final List<String> CLICK_GUI_CLOSE_ANIMATIONS = List.of("Reverse", "Shatter", "Crumble", "Slice", "Implode", "CRT");
    public String clickGuiCloseAnimation = "Reverse";
    public int clickGuiDuration = 280;
    public static final double CLICK_GUI_OPACITY = 0.88;
    public static final double LEGACY_CLICK_GUI_OPACITY = 0.67;
    public double clickGuiOpacity = 0.88;
    public static final double CLICK_GUI_SCALE_MIN = 0.5;
    public static final double CLICK_GUI_SCALE_MAX = 2.0;
    public static final double DEFAULT_CLICK_GUI_SCALE = 0.8;
    public double clickGuiScale = 0.8;
    public static final List<String> CLICK_GUI_BACKDROPS = List.of("Aurora", "Nebula", "Waves", "Gradient", "Dim", "None");
    public String clickGuiBackdrop = "None";
    public static final double CLICK_GUI_DIM_MAX = 0.9;
    public double clickGuiDim = 0.42;
    public static final int CLICK_GUI_BLUR_MAX = 4;
    public int clickGuiBlur = 2;
    public static final List<String> CLICK_GUI_BLUR_AREAS = List.of("Window", "Everywhere");
    public String clickGuiBlurArea = "Window";
    public static final List<String> CLICK_GUI_CARD_STYLES = List.of("Filled", "Outline", "Flat");
    public static final List<String> CLICK_GUI_ENABLED_STYLES = List.of("Glow", "Tint", "Text", "None");
    public static final List<String> CLICK_GUI_SWITCH_STYLES = List.of("Pill", "Square", "Minimal");
    public static final List<String> CLICK_GUI_SLIDER_STYLES = List.of("Pill", "Minimal", "Classic");
    public static final double CLICK_GUI_ROUNDING_MAX = 2.0;
    public String clickGuiCardStyle = "Filled";
    public String clickGuiEnabledStyle = "Glow";
    public String clickGuiSwitchStyle = "Pill";
    public String clickGuiSliderStyle = "Pill";
    public double clickGuiRounding = 1.0;
    public boolean clickGuiAccentGlow = true;
    public boolean clickGuiRipple = true;
    public boolean clickGuiHoverLift = true;
    private static final int u = 2;
    static final int CLICK_GUI_GLASS_REVISION = 1;
    public boolean softParticles = true;
    public PostEffects.Quality effectsQuality = PostEffects.Quality.Medium;
    public String skySource = "World";
    public BlacklistPreset blacklistPreset = new BlacklistPreset();
    public SettingBinds settingBinds = new SettingBinds();
    private final Set<String> Q = new LinkedHashSet<String>();
    private final Set<String> j = new LinkedHashSet<String>();
    private final Set<String> Y = new LinkedHashSet<String>();
    public boolean moduleFavoritesOpen;
    private final Map<String, Long> a = new LinkedHashMap<String, Long>();

    public Theme.Look clickGuiLook() {
        return new Theme.Look(this.clickGuiCardStyle, this.clickGuiEnabledStyle, this.clickGuiSwitchStyle, this.clickGuiSliderStyle, this.clickGuiRounding, this.clickGuiAccentGlow, this.clickGuiRipple, this.clickGuiHoverLift);
    }

    public boolean hudLocked(String string) {
        return this.Y.contains(string);
    }

    public void hudLocked(String string, boolean bl) {
        if (string == null || !string.matches("[a-z][a-z0-9_-]{0,63}")) {
            throw new IllegalArgumentException("Invalid HUD identifier");
        }
        if (bl && this.Y.size() < 128) {
            this.Y.add(string);
        } else if (!bl) {
            this.Y.remove(string);
        }
    }

    public boolean moduleFavorite(String string) {
        return this.j.contains(string) || "CustomSky".equals(string) && this.j.contains("Sky Shader");
    }

    public void moduleFavorite(String string, boolean bl) {
        if (string == null || !string.matches("[A-Za-z0-9 _-]{1,128}") || string.isBlank()) {
            throw new IllegalArgumentException("Invalid module identifier");
        }
        if (bl) {
            if (this.j.size() >= 1000 && !this.j.contains(string)) {
                return;
            }
            this.j.add(string);
        } else {
            this.j.remove(string);
            if (string.equals("CustomSky")) {
                this.j.remove("Sky Shader");
            }
        }
    }

    public boolean favorite(String string) {
        return this.Q.contains(string);
    }

    public void favorite(String string, boolean bl) {
        Profiles.safeName(string);
        if (bl) {
            this.Q.add(string);
        } else {
            this.Q.remove(string);
        }
    }

    public long usedAt(String string) {
        return this.a.getOrDefault(string, 0L);
    }

    public void used(String string, long l) {
        Profiles.safeName(string);
        if (l > 0L) {
            this.a.put(string, l);
        }
    }

    public void remove(String string) {
        this.Q.remove(string);
        this.a.remove(string);
    }

    public void rename(String string, String string2) {
        Long l;
        Profiles.safeName(string2);
        this.blacklistPreset.profileChanged(string, string2);
        if (this.Q.remove(string)) {
            this.Q.add(string2);
        }
        if ((l = this.a.remove(string)) != null) {
            this.a.put(string2, l);
        }
    }

    public List<String> filter(List<String> list, String string3, String string4) {
        Stream<String> stream = list.stream().filter(string2 -> string2.toLowerCase(Locale.ROOT).contains(string3.toLowerCase(Locale.ROOT)));
        if (string4.equals("Favorites")) {
            stream = stream.filter(this::favorite);
        }
        if (string4.equals("Recent")) {
            stream = stream.filter(string -> this.usedAt((String)string) > 0L).sorted(Comparator.comparingLong(this::usedAt).reversed().thenComparing(Comparator.naturalOrder()));
        }
        return stream.toList();
    }

    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("background", this.background.id);
        jsonObject.addProperty("motion", Boolean.valueOf(this.motion));
        jsonObject.addProperty("updateAutoCheck", Boolean.valueOf(this.updateAutoCheck));
        jsonObject.addProperty("updateSkippedRelease", this.updateSkippedRelease);
        jsonObject.addProperty("updateSeenReceipt", this.updateSeenReceipt);
        jsonObject.addProperty("menuSeason", this.menuSeason.name());
        jsonObject.addProperty("menuQuality", this.menuQuality.name());
        jsonObject.addProperty("menuTime", (Number)this.menuTime);
        jsonObject.addProperty("cinematicMenu", Boolean.valueOf(this.cinematicMenu));
        jsonObject.addProperty("mainMenuDonutX", this.mainMenuDonutX);
        jsonObject.addProperty("mainMenuDonutY", this.mainMenuDonutY);
        jsonObject.addProperty("customMenu", Boolean.valueOf(this.customMenu));
        jsonObject.addProperty("discordPresence", Boolean.valueOf(this.discordPresence));
        jsonObject.addProperty("legitMode", Boolean.valueOf(this.legitMode));
        jsonObject.addProperty("legitModeKey", (Number)this.legitModeKey);
        jsonObject.addProperty("softParticles", Boolean.valueOf(this.softParticles));
        jsonObject.addProperty("effectsQuality", this.effectsQuality.name());
        jsonObject.addProperty("skySource", this.skySource);
        jsonObject.addProperty("clickGuiLight", Boolean.valueOf(this.clickGuiLight));
        jsonObject.addProperty("clickGuiGradient", Boolean.valueOf(this.clickGuiGradient));
        jsonObject.addProperty("clickGuiLayout", normalizeLayout(this.clickGuiLayout));
        jsonObject.addProperty("eclipsePlayerPreview", this.eclipsePlayerPreview);
        jsonObject.addProperty("eclipseFollowMouse", this.eclipseFollowMouse);
        jsonObject.addProperty("eclipseAnimation", this.eclipseAnimation);
        jsonObject.addProperty("eclipseDuration", this.eclipseDuration);
        jsonObject.addProperty("eclipseCloseAnimation", this.eclipseCloseAnimation);
        jsonObject.addProperty("homeFollowMouse", this.homeFollowMouse);
        jsonObject.addProperty("homePlatform", this.homePlatform);
        jsonObject.addProperty("clickGuiLayoutRevision", (Number)CLICK_GUI_LAYOUT_REVISION);
        JsonObject panelColumns = new JsonObject();
        this.panelColumns.forEach((category, position) -> {
            if (category == null || position == null || position.length != 2) return;
            JsonArray pair = new JsonArray();
            pair.add(position[0]);
            pair.add(position[1]);
            panelColumns.add(category, pair);
        });
        jsonObject.add("panelColumns", panelColumns);
        jsonObject.addProperty("panelColumnsRevision", (Number)PANEL_COLUMNS_REVISION);
        jsonObject.addProperty("clickGuiAnimation", this.clickGuiAnimation);
        jsonObject.addProperty("clickGuiCloseAnimation", this.clickGuiCloseAnimation);
        jsonObject.addProperty("clickGuiDuration", (Number)this.clickGuiDuration);
        jsonObject.addProperty("clickGuiOpacity", (Number)this.clickGuiOpacity);
        jsonObject.addProperty("clickGuiGlassRevision", (Number)1);
        jsonObject.addProperty("clickGuiScale", (Number)this.clickGuiScale);
        jsonObject.addProperty("clickGuiBackdrop", this.clickGuiBackdrop);
        jsonObject.addProperty("clickGuiBackdropRevision", (Number)2);
        jsonObject.addProperty("clickGuiDim", (Number)this.clickGuiDim);
        jsonObject.addProperty("clickGuiBlur", (Number)this.clickGuiBlur);
        jsonObject.addProperty("clickGuiBlurArea", this.clickGuiBlurArea);
        jsonObject.addProperty("clickGuiCardStyle", this.clickGuiCardStyle);
        jsonObject.addProperty("clickGuiEnabledStyle", this.clickGuiEnabledStyle);
        jsonObject.addProperty("clickGuiSwitchStyle", this.clickGuiSwitchStyle);
        jsonObject.addProperty("clickGuiSliderStyle", this.clickGuiSliderStyle);
        jsonObject.addProperty("clickGuiRounding", (Number)this.clickGuiRounding);
        jsonObject.addProperty("clickGuiAccentGlow", Boolean.valueOf(this.clickGuiAccentGlow));
        jsonObject.addProperty("clickGuiRipple", Boolean.valueOf(this.clickGuiRipple));
        jsonObject.addProperty("clickGuiHoverLift", Boolean.valueOf(this.clickGuiHoverLift));
        JsonArray jsonArray = new JsonArray();
        this.Q.forEach(arg_0 -> ((JsonArray)jsonArray).add(arg_0));
        jsonObject.add("favorites", (JsonElement)jsonArray);
        JsonObject jsonObject2 = new JsonObject();
        this.a.forEach((arg_0, arg_1) -> ((JsonObject)jsonObject2).addProperty(arg_0, arg_1));
        jsonObject.add("recent", (JsonElement)jsonObject2);
        JsonArray jsonArray2 = new JsonArray();
        this.j.forEach(arg_0 -> ((JsonArray)jsonArray2).add(arg_0));
        jsonObject.add("moduleFavorites", (JsonElement)jsonArray2);
        jsonObject.addProperty("moduleFavoritesOpen", Boolean.valueOf(this.moduleFavoritesOpen));
        JsonArray jsonArray3 = new JsonArray();
        this.Y.forEach(arg_0 -> ((JsonArray)jsonArray3).add(arg_0));
        jsonObject.add("hudLocks", (JsonElement)jsonArray3);
        jsonObject.add("blacklistPreset", (JsonElement)this.blacklistPreset.save());
        jsonObject.add("settingBinds", (JsonElement)this.settingBinds.save());
        return jsonObject;
    }

    public static MenuPreferences load(JsonObject jsonObject) {
        String string;
        String string2;
        MenuPreferences menuPreferences = new MenuPreferences();
        try {
            if (jsonObject.has("updateAutoCheck")) {
                menuPreferences.updateAutoCheck = Profiles.bool(jsonObject.get("updateAutoCheck"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string2 = Profiles.text(jsonObject, "updateSkippedRelease", 128);
            if (string2.isEmpty() || string2.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
                menuPreferences.updateSkippedRelease = string2;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string2 = Profiles.text(jsonObject, "updateSeenReceipt", 257);
            if (string2.isEmpty() || string2.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}:[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
                menuPreferences.updateSeenReceipt = string2;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("discordPresence")) {
                menuPreferences.discordPresence = Profiles.bool(jsonObject.get("discordPresence"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("legitMode")) {
                menuPreferences.legitMode = Profiles.bool(jsonObject.get("legitMode"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("legitModeKey")) {
                Profiles.number(jsonObject.get("legitModeKey"), 32.0, 348.0, true);
                menuPreferences.legitModeKey = jsonObject.get("legitModeKey").getAsInt();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string2 = Profiles.text(jsonObject, "skySource", 16);
            if (Set.of("World", "Shader", "Vamp").contains(string2)) {
                menuPreferences.skySource = string2;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.menuSeason = CinematicSettings.Season.valueOf(Profiles.text(jsonObject, "menuSeason", 16));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.menuQuality = CinematicSettings.Quality.valueOf(Profiles.text(jsonObject, "menuQuality", 16));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            Profiles.number(jsonObject.get("menuTime"), 0.0, 1.0, false);
            menuPreferences.menuTime = jsonObject.get("menuTime").getAsDouble();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            double x = jsonObject.has("mainMenuDonutX") ? jsonObject.get("mainMenuDonutX").getAsDouble() : .94;
            double y = jsonObject.has("mainMenuDonutY") ? jsonObject.get("mainMenuDonutY").getAsDouble() : .72;
            if (Double.isFinite(x) && Double.isFinite(y)) {
                menuPreferences.mainMenuDonutX = Math.clamp(x, 0, 1);
                menuPreferences.mainMenuDonutY = Math.clamp(y, 0, 1);
            }
        } catch (RuntimeException ignored) { }
        try {
            if (jsonObject.has("cinematicMenu")) {
                menuPreferences.cinematicMenu = Profiles.bool(jsonObject.get("cinematicMenu"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("customMenu")) {
                menuPreferences.customMenu = Profiles.bool(jsonObject.get("customMenu"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiGradient")) {
                menuPreferences.clickGuiGradient = Profiles.bool(jsonObject.get("clickGuiGradient"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiLight")) {
                menuPreferences.clickGuiLight = Profiles.bool(jsonObject.get("clickGuiLight"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            int layoutRev = 0;
            try {
                layoutRev = jsonObject.get("clickGuiLayoutRevision").getAsInt();
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (jsonObject.has("clickGuiLayout") && layoutRev >= 1) {
                string2 = Profiles.text(jsonObject, "clickGuiLayout", 24);
                menuPreferences.clickGuiLayout = normalizeLayout(string2);
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try { menuPreferences.eclipsePlayerPreview = jsonObject.get("eclipsePlayerPreview").getAsBoolean(); } catch (RuntimeException ignored) { }
        try { menuPreferences.eclipseFollowMouse = jsonObject.get("eclipseFollowMouse").getAsBoolean(); } catch (RuntimeException ignored) { }
        try { menuPreferences.homeFollowMouse = jsonObject.get("homeFollowMouse").getAsBoolean(); } catch (RuntimeException ignored) { }
        try { menuPreferences.homePlatform = jsonObject.get("homePlatform").getAsBoolean(); } catch (RuntimeException ignored) { }
        try {
            String motion = jsonObject.get("eclipseAnimation").getAsString();
            if (ECLIPSE_OPEN_ANIMATIONS.contains(motion)) menuPreferences.eclipseAnimation = motion;
        } catch (RuntimeException ignored) { }
        try { String close=jsonObject.get("eclipseCloseAnimation").getAsString();
            if(CLICK_GUI_CLOSE_ANIMATIONS.contains(close)) menuPreferences.eclipseCloseAnimation=close;
        } catch(RuntimeException ignored) { }
        try { menuPreferences.eclipseDuration = Math.clamp(jsonObject.get("eclipseDuration").getAsInt(), 100, 1000); } catch (RuntimeException ignored) { }
        try {
            JsonObject panelColumns = jsonObject.has("panelColumns") ? jsonObject.getAsJsonObject("panelColumns") : null;
            int revision = 0;
            try {
                revision = jsonObject.get("panelColumnsRevision").getAsInt();
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (panelColumns != null && revision >= PANEL_COLUMNS_REVISION
                    && panelColumns.size() <= 32) {
                for (Map.Entry<String, JsonElement> entry : panelColumns.entrySet()) {
                    String category = entry.getKey();
                    if (category == null || category.isEmpty() || category.length() > 32) continue;
                    boolean known = false;
                    for (com.blacklist.gui.ModuleCategory candidate : com.blacklist.gui.ModuleCategory.values()) {
                        if (candidate.name().equals(category)) { known = true; break; }
                    }
                    if (!known) continue;
                    JsonArray pair = entry.getValue().getAsJsonArray();
                    if (pair.size() != 2) continue;
                    int x = pair.get(0).getAsInt(), y = pair.get(1).getAsInt();
                    if (Math.abs(x) > PANEL_COLUMN_LIMIT || Math.abs(y) > PANEL_COLUMN_LIMIT) continue;
                    menuPreferences.panelColumns.put(category, new int[]{x, y});
                }
            }
        }
        catch (RuntimeException runtimeException) {
            menuPreferences.panelColumns.clear();
        }
        try {
            string2 = Profiles.text(jsonObject, "clickGuiAnimation", 16);
            if (ClickGuiMotion.OPEN.contains(string2)) {
                menuPreferences.clickGuiAnimation = string2;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string2 = Profiles.text(jsonObject, "clickGuiCloseAnimation", 16);
            if (CLICK_GUI_CLOSE_ANIMATIONS.contains(string2)) {
                menuPreferences.clickGuiCloseAnimation = string2;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            Profiles.number(jsonObject.get("clickGuiDuration"), 100.0, 1000.0, true);
            menuPreferences.clickGuiDuration = jsonObject.get("clickGuiDuration").getAsInt();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            Profiles.number(jsonObject.get("clickGuiOpacity"), 0.0, 1.0, false);
            double d = jsonObject.get("clickGuiOpacity").getAsDouble();
            boolean bl = false;
            try {
                bl = jsonObject.get("clickGuiGlassRevision").getAsInt() >= 1;
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (!bl && !menuPreferences.clickGuiLight && d == 0.67) {
                BlacklistLog.debug("GUI", "Moved the former default ClickGUI opacity {} to {}", d, 0.88);
            } else {
                menuPreferences.clickGuiOpacity = d;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiScale")) {
                Profiles.number(jsonObject.get("clickGuiScale"), 0.5, 2.0, false);
                menuPreferences.clickGuiScale = jsonObject.get("clickGuiScale").getAsDouble();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiBackdrop", 16);
            boolean bl = false;
            try {
                bl = jsonObject.get("clickGuiBackdropRevision").getAsInt() >= 2;
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (string.equals("Aurora") && !bl) {
                BlacklistLog.debug("GUI", "Moved the former default Aurora backdrop to None", new Object[0]);
            } else if (CLICK_GUI_BACKDROPS.contains(string)) {
                menuPreferences.clickGuiBackdrop = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiDim")) {
                Profiles.number(jsonObject.get("clickGuiDim"), 0.0, 0.9, false);
                menuPreferences.clickGuiDim = jsonObject.get("clickGuiDim").getAsDouble();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiBlur")) {
                Profiles.number(jsonObject.get("clickGuiBlur"), 0.0, 4.0, true);
                menuPreferences.clickGuiBlur = jsonObject.get("clickGuiBlur").getAsInt();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiBlurArea", 16);
            if (CLICK_GUI_BLUR_AREAS.contains(string)) {
                menuPreferences.clickGuiBlurArea = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiCardStyle", 16);
            if (CLICK_GUI_CARD_STYLES.contains(string)) {
                menuPreferences.clickGuiCardStyle = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiEnabledStyle", 16);
            if (CLICK_GUI_ENABLED_STYLES.contains(string)) {
                menuPreferences.clickGuiEnabledStyle = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiSwitchStyle", 16);
            if (CLICK_GUI_SWITCH_STYLES.contains(string)) {
                menuPreferences.clickGuiSwitchStyle = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            string = Profiles.text(jsonObject, "clickGuiSliderStyle", 16);
            if (CLICK_GUI_SLIDER_STYLES.contains(string)) {
                menuPreferences.clickGuiSliderStyle = string;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiRounding")) {
                Profiles.number(jsonObject.get("clickGuiRounding"), 0.0, 2.0, false);
                menuPreferences.clickGuiRounding = jsonObject.get("clickGuiRounding").getAsDouble();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiAccentGlow")) {
                menuPreferences.clickGuiAccentGlow = Profiles.bool(jsonObject.get("clickGuiAccentGlow"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiRipple")) {
                menuPreferences.clickGuiRipple = Profiles.bool(jsonObject.get("clickGuiRipple"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("clickGuiHoverLift")) {
                menuPreferences.clickGuiHoverLift = Profiles.bool(jsonObject.get("clickGuiHoverLift"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.background = MenuAtmosphere.fromId(Profiles.text(jsonObject, "background", 32));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("softParticles")) {
                menuPreferences.softParticles = Profiles.bool(jsonObject.get("softParticles"));
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.effectsQuality = PostEffects.Quality.valueOf(Profiles.text(jsonObject, "effectsQuality", 16));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.motion = Profiles.bool(jsonObject.get("motion"));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            JsonArray favStr = jsonObject.getAsJsonArray("favorites");
            if (favStr.size() <= 1000) {
                Iterator<JsonElement> iterator = favStr.iterator();
                while (iterator.hasNext()) {
                    JsonElement jsonElement = (JsonElement)iterator.next();
                    try {
                        menuPreferences.favorite(Profiles.safeName(jsonElement.getAsString()), true);
                    }
                    catch (RuntimeException runtimeException) {}
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            JsonObject recentObj = jsonObject.getAsJsonObject("recent");
            if (recentObj.size() <= 1000) {
                for (Map.Entry<String, JsonElement> entry : recentObj.entrySet()) {
                    try {
                        Profiles.number((JsonElement)entry.getValue(), 1.0, 9.223372036854776E18, true);
                        menuPreferences.used((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsLong());
                    }
                    catch (RuntimeException runtimeException) {}
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            menuPreferences.moduleFavoritesOpen = Profiles.bool(jsonObject.get("moduleFavoritesOpen"));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            JsonArray hudStr = jsonObject.getAsJsonArray("hudLocks");
            if (hudStr.size() <= 128) {
                Iterator<JsonElement> iterator = hudStr.iterator();
                while (iterator.hasNext()) {
                    JsonElement jsonElement = (JsonElement)iterator.next();
                    try {
                        if (!jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) continue;
                        menuPreferences.hudLocked(jsonElement.getAsString(), true);
                    }
                    catch (RuntimeException runtimeException) {}
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            JsonArray modFavStr = jsonObject.getAsJsonArray("moduleFavorites");
            if (modFavStr.size() <= 1000) {
                Iterator<JsonElement> iterator = modFavStr.iterator();
                while (iterator.hasNext()) {
                    JsonElement jsonElement = (JsonElement)iterator.next();
                    try {
                        if (!jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) continue;
                        menuPreferences.moduleFavorite(jsonElement.getAsString(), true);
                    }
                    catch (RuntimeException runtimeException) {}
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            if (jsonObject.has("settingBinds")) {
                menuPreferences.settingBinds = SettingBinds.load(jsonObject.get("settingBinds"));
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Input", "Invalid setting shortcuts ignored: {}", runtimeException.toString());
        }
        // Any signature-mode journal in an older file is simply not read any more.
        string = jsonObject.has("blacklistPreset") ? "blacklistPreset" : "moonMode";
        try {
            if (jsonObject.has(string)) {
                menuPreferences.blacklistPreset = BlacklistPreset.load(jsonObject.getAsJsonObject(string));
                if (!jsonObject.has("blacklistPreset")) {
                    BlacklistLog.debug("Blacklist Preset", "Loaded legacy cosmetic preset journal; next preference save uses blacklistPreset", new Object[0]);
                }
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Blacklist Preset", "Invalid local preference ignored: {}", runtimeException.toString());
        }
        return menuPreferences;
    }
}


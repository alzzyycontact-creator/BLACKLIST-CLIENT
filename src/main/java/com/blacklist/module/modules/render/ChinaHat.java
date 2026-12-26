/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.render.ChinaHatFactory
 *  org.joml.Matrix4f
 */
package com.blacklist.module.modules.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.loader.Headwear;
import com.blacklist.loader.MenuPicture;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.Theme;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.joml.Matrix4f;

public final class ChinaHat
extends Module {
    private static final boolean Q7 = ChinaHat.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<Headwear> j;
    private static Supplier<Headwear> Y;
    private static ChinaHat r;
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Cone", "Wear the cone hat", true));
    private final ModeSetting conePreset = this.addSetting(new ModeSetting("Cone Preset",
            "Original settings, translucent source-reference cone, or opaque aurora cone. Each preset remains editable.",
            "Original", "Original", "Prism", "Aurora"));
    private final BooleanSetting QM = new BooleanSetting("Cap", "Removed", false);
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Crown", "Wear the crown", false));
    private final BooleanSetting O = this.addSetting(new BooleanSetting("Halo", "Wear the halo", false));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Horns", "Wear the fiery horns", false));
    private final BooleanSetting Qh = new BooleanSetting("Dominus", "Wear the Dominus hood", false);
    private final ColorSetting QI = new ColorSetting("Cap Color", "Removed", -15258800);
    private final ColorSetting QP = new ColorSetting("BL Color", "Removed", -7517);
    private final NumberSetting P = ChinaHat.p("Cap Size", "Removed", 0.22, 0.15, 0.3, 0.01);
    private final NumberSetting R = ChinaHat.p("Cap Height", "Removed", 0.08, 0.03, 0.14, 0.01);
    private final NumberSetting d = new NumberSetting(this, "Cap Offset", "Removed", 0.005, 0.0, 0.1, 0.005){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
        }
    };
    private final NumberSetting N = ChinaHat.p("Cap Opacity", "Removed", 1.0, 0.1, 1.0, 0.05);
    private final NumberSetting Q = this.addSetting(ChinaHat.p("Accessory Size", "Scale for the crown, halo, horns and textured hats", 1.0, 0.6, 1.4, 0.05));
    private final NumberSetting Qw = this.addSetting(ChinaHat.p("Accessory Opacity", "Crown or halo transparency", 1.0, 0.1, 1.0, 0.05));
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Self", "Show your hat in third person", true));
    private final BooleanSetting c = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; never advertises their hats", false));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme gradient", true));
    private final ColorSetting Qb = this.addSetting(new ColorSetting("Top Color", "Cone tip color", -3429889));
    private final ColorSetting l = this.addSetting(new ColorSetting("Rim Color", "Brim color", -8890948));
    private final NumberSetting x = this.addSetting(new NumberSetting("Radius", "Brim radius in blocks", 0.6, 0.25, 1.0, 0.05));
    private final NumberSetting W = this.addSetting(new NumberSetting("Height", "Cone height in blocks", 0.3, 0.1, 0.7, 0.05));
    private final NumberSetting k = this.addSetting(new NumberSetting("Offset", "Height above the head", 0.04, 0.0, 0.5, 0.01));
    private final NumberSetting C = this.addSetting(new NumberSetting("Opacity", "Cone transparency", 0.65, 0.1, 1.0, 0.05));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Outline", "Fine outline on the cone brim and cap hem", true));
    private final ColorSetting Qg = this.addSetting(new ColorSetting("Horn Color", "Horn and thorn color", -61184));
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Horn Theme", "Horns use the theme's second color", false));
    private final ColorSetting t = this.addSetting(new ColorSetting("Fire Color", "Outer flames and the horn tips", -42752));
    private final ColorSetting Qn = this.addSetting(new ColorSetting("Fire Core Color", "Bright inner flames and the hottest tip points", -2304));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Fire Theme", "Fire uses the theme accent", false));
    private final NumberSetting QE = this.addSetting(ChinaHat.p("Fire Size", "Width and height of the fire between the horns", 1.0, 0.5, 2.0, 0.05));
    private final NumberSetting Qt = this.addSetting(ChinaHat.p("Fire Heat", "How fast and high the flames rise", 1.0, 0.5, 2.0, 0.05));
    private final ColorSetting G = new ColorSetting("Retired Tint", "Unused compatibility value", -1);
    private final BooleanSetting n = new BooleanSetting("Black Valkyrie", "Wear the Black Valkyrie helm", false);
    private final BooleanSetting QN = new BooleanSetting("Blue Valkyrie", "Wear the Blue Valkyrie helm", false);
    private final BooleanSetting g = new BooleanSetting("Black Sparkle Time Fedora", "Wear the Black Sparkle Time Fedora", false);
    private final BooleanSetting Qj = new BooleanSetting("Purple Sparkle Time Fedora", "Wear the Purple Sparkle Time Fedora", false);
    private final BooleanSetting Qv = this.addSetting(new BooleanSetting("Headband", "Wear the karate headband", false));
    private final BooleanSetting QK = this.addSetting(new BooleanSetting("Headband Theme", "The cloth uses the theme accent", false));
    private final ColorSetting K = this.addSetting(new ColorSetting("Headband Color", "Cloth color", -856090));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Headband Emblem", "A sun on the forehead", true));
    private final ColorSetting Qc = this.addSetting(new ColorSetting("Emblem Color", "Forehead sun color", -3005654));
    private final NumberSetting o = this.addSetting(ChinaHat.p("Tail Length", "Length of the headband's tails in blocks", 0.42, 0.2, 0.6, 0.01));
    private final BooleanSetting QS = this.addSetting(new BooleanSetting("Ninja Headband", "Wear the ninja headband", false));
    private final ColorSetting z = this.addSetting(new ColorSetting("Ninja Cloth Color", "Cloth color", -14934490));
    private final ColorSetting w = this.addSetting(new ColorSetting("Plate Color", "Forehead plate color", -4669754));
    private final BooleanSetting Q8 = this.addSetting(new BooleanSetting("Flame Headband", "Wear the flame headband", false));
    private final ColorSetting S = this.addSetting(new ColorSetting("Flame Cloth Color", "Cloth color", -15329770));
    private final ColorSetting p = this.addSetting(new ColorSetting("Flame Color", "Outer flame color", -46574));
    private final ColorSetting B = this.addSetting(new ColorSetting("Flame Tip Color", "Hot inner flames", -11716));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Rainbow Headband", "Wear the rainbow headband", false));
    private final BooleanSetting Q5 = this.addSetting(new BooleanSetting("Rainbow Shift", "The stripes slowly cycle through the colors", false));
    private final BooleanSetting m = new BooleanSetting("Void Star", "Wear The Void Star", false);
    private final BooleanSetting QG = this.addSetting(new BooleanSetting("Shakespeare", "Wear a sculpted Shakespeare bust", false));
    private final BooleanSetting h = this.addSetting(new BooleanSetting("Poisoned Horns", "Wear the toxic green horns", false));
    private final ColorSetting D;
    private final ColorSetting QY;
    private final ColorSetting Qk;
    private final BooleanSetting Q9;
    private final ColorSetting Qf;
    private final ColorSetting Qs;
    private final ColorSetting f;
    private final List<BooleanSetting> Q0;
    private final Map<Setting<?>, Headwear.HornStyle> QC;
    private final Map<Setting<?>, Headwear.Design> F;
    private final Map<Setting<?>, Headwear.Model> L;
    private final List<Setting<?>> Q3;
    private final Headwear H;

    public ChinaHat() {
        super("China Hat", "Combine headbands, crowns, halos and the original Shakespeare bust", Category.VISUALS, -1);
        int n;
        this.D = this.addSetting(new ColorSetting("Poisoned Horn Color", "Horn and thorn color", Headwear.HornStyle.POISONED.horn));
        this.QY = this.addSetting(new ColorSetting("Poisoned Fire Color", "Outer flames and the horn tips", Headwear.HornStyle.POISONED.fire));
        this.Qk = this.addSetting(new ColorSetting("Poisoned Fire Core Color", "Bright inner flames and the hottest tip points", Headwear.HornStyle.POISONED.core));
        this.Q9 = this.addSetting(new BooleanSetting("Frozen Horns", "Wear the icy blue horns", false));
        this.Qf = this.addSetting(new ColorSetting("Frozen Horn Color", "Horn and thorn color", Headwear.HornStyle.FROZEN.horn));
        this.Qs = this.addSetting(new ColorSetting("Frozen Fire Color", "Outer flames and the horn tips", Headwear.HornStyle.FROZEN.fire));
        this.f = this.addSetting(new ColorSetting("Frozen Fire Core Color", "Bright inner flames and the hottest tip points", Headwear.HornStyle.FROZEN.core));
        this.Q0 = this.N();
        this.QC = new LinkedHashMap();
        this.F = new LinkedHashMap();
        this.L = new LinkedHashMap();
        this.H = Q7 ? null : new com.blacklist.loader.features.render.bp();
        r = this;
        conePreset.visibleWhen(v::getValue);
        conePreset.onChange(value -> {
            if (value.equals("Original")) return; // Do not overwrite a saved custom look on load.
            v.setValue(true); b.setValue(true);
            x.setValue(value.equals("Prism") ? .60 : .55);
            W.setValue(value.equals("Prism") ? .35 : .30);
            C.setValue(value.equals("Prism") ? .60 : .80);
            i.setValue(value.equals("Aurora"));
        });
        this.L.put(this.QG, Headwear.Model.SHAKESPEARE);
        Iterator iterator = Arrays.stream(Headwear.Model.values()).filter(model -> model.hood).iterator();
        for (BooleanSetting object2 : this.Q0) {
            this.L.put(object2, (Headwear.Model)((Object)iterator.next()));
        }
        ArrayList<BooleanSetting> arrayList = new ArrayList<BooleanSetting>(List.of(this.v, this.s, this.O, this.J, this.h, this.Q9, this.Qh));
        arrayList.addAll(this.Q0);
        arrayList.addAll(List.of(this.QG, this.Qv, this.QS, this.Q8, this.M));
        arrayList.removeAll(List.of(this.J, this.h, this.Q9));
        arrayList.remove(this.Qh);
        this.Q3 = List.copyOf(arrayList);
        Setting[] settingArray = new Setting[]{this.QI, this.QP, this.P, this.R, this.d, this.N};
        int n2 = settingArray.length;
        for (n = 0; n < n2; ++n) {
            Setting setting = settingArray[n];
            setting.visibleWhen(this.QM::getValue);
        }
        Setting[] settingArray2 = new Setting[]{this.b, this.x, this.W, this.k};
        int n3 = settingArray2.length;
        for (n = 0; n < n3; ++n) {
            Setting setting = settingArray2[n];
            setting.visibleWhen(this.v::getValue);
        }
        this.b.label("Cone Theme");
        this.x.label("Cone Radius");
        this.W.label("Cone Height");
        this.k.label("Cone Offset");
        this.QC.put(this.J, Headwear.HornStyle.FIERY);
        this.QC.put(this.h, Headwear.HornStyle.POISONED);
        this.QC.put(this.Q9, Headwear.HornStyle.FROZEN);
        for (Setting<?> setting : this.QC.keySet()) {
            setting.onChange(object -> {
                if (!Boolean.TRUE.equals(object)) {
                    return;
                }
                for (Setting<?> setting2 : this.QC.keySet()) {
                    if (setting2 == setting || !Boolean.TRUE.equals(setting2.getValue())) continue;
                    ((BooleanSetting)setting2).setValue(false);
                }
            });
        }
        this.J.label("Fiery Horns");
        Setting[] settingArray3 = new Setting[]{this.D, this.Qf};
        int n4 = settingArray3.length;
        for (n = 0; n < n4; ++n) {
            Setting setting = settingArray3[n];
            setting.label("Horn Color");
        }
        Setting[] settingArray4 = new Setting[]{this.QY, this.Qs};
        int n5 = settingArray4.length;
        for (n = 0; n < n5; ++n) {
            Setting setting = settingArray4[n];
            setting.label("Fire Color");
        }
        Setting[] settingArray5 = new Setting[]{this.Qk, this.f};
        int n6 = settingArray5.length;
        for (n = 0; n < n6; ++n) {
            Setting setting = settingArray5[n];
            setting.label("Fire Core Color");
        }
        Setting[] settingArray6 = new Setting[]{this.D, this.QY, this.Qk};
        int n7 = settingArray6.length;
        for (n = 0; n < n7; ++n) {
            Setting setting = settingArray6[n];
            setting.visibleWhen(this.h::getValue);
        }
        Setting[] settingArray7 = new Setting[]{this.Qf, this.Qs, this.f};
        int n8 = settingArray7.length;
        for (n = 0; n < n8; ++n) {
            Setting setting = settingArray7[n];
            setting.visibleWhen(this.Q9::getValue);
        }
        this.Q.visibleWhen(() -> (Boolean)this.s.getValue() != false || (Boolean)this.O.getValue() != false || this.m() != null || (Boolean)this.Qh.getValue() != false || this.D());
        this.G.visibleWhen(this.Qh::getValue);
        this.Qw.visibleWhen(() -> (Boolean)this.s.getValue() != false || (Boolean)this.O.getValue() != false);
        this.C.visibleWhen(this.v::getValue);
        this.i.visibleWhen(() -> (Boolean)this.v.getValue() != false || (Boolean)this.QM.getValue() != false);
        Setting[] settingArray8 = new Setting[]{this.u, this.A};
        int n9 = settingArray8.length;
        for (n = 0; n < n9; ++n) {
            Setting setting = settingArray8[n];
            setting.visibleWhen(this.J::getValue);
        }
        Setting[] settingArray9 = new Setting[]{this.QE, this.Qt};
        int n10 = settingArray9.length;
        for (n = 0; n < n10; ++n) {
            Setting setting = settingArray9[n];
            setting.visibleWhen(() -> this.m() != null);
        }
        this.Qg.visibleWhen(() -> (Boolean)this.J.getValue() != false && (Boolean)this.u.getValue() == false);
        Setting[] settingArray10 = new Setting[]{this.t, this.Qn};
        int n11 = settingArray10.length;
        for (n = 0; n < n11; ++n) {
            Setting setting = settingArray10[n];
            setting.visibleWhen(() -> (Boolean)this.J.getValue() != false && (Boolean)this.A.getValue() == false);
        }
        this.Qb.visibleWhen(() -> (Boolean)this.v.getValue() != false && (Boolean)this.b.getValue() == false);
        this.l.visibleWhen(() -> (Boolean)this.v.getValue() != false && (Boolean)this.b.getValue() == false);
        this.F.put(this.Qv, Headwear.Design.KARATE);
        this.F.put(this.QS, Headwear.Design.NINJA);
        this.F.put(this.Q8, Headwear.Design.FLAME);
        this.F.put(this.M, Headwear.Design.RAINBOW);
        for (Setting<?> setting : this.F.keySet()) {
            setting.onChange(object -> {
                if (!Boolean.TRUE.equals(object)) {
                    return;
                }
                for (Setting<?> setting2 : this.F.keySet()) {
                    if (setting2 == setting || !Boolean.TRUE.equals(setting2.getValue())) continue;
                    ((BooleanSetting)setting2).setValue(false);
                }
            });
        }
        this.Qv.label("Karate Headband");
        Setting[] settingArray11 = new Setting[]{this.QK, this.U};
        int n12 = settingArray11.length;
        for (n = 0; n < n12; ++n) {
            Setting setting = settingArray11[n];
            setting.visibleWhen(this.Qv::getValue);
        }
        this.K.visibleWhen(() -> (Boolean)this.Qv.getValue() != false && (Boolean)this.QK.getValue() == false);
        this.Qc.visibleWhen(() -> (Boolean)this.Qv.getValue() != false && (Boolean)this.U.getValue() != false);
        this.U.label("Emblem");
        this.o.visibleWhen(() -> this.b() != null);
        Setting[] settingArray12 = new Setting[]{this.z, this.w};
        int n13 = settingArray12.length;
        for (n = 0; n < n13; ++n) {
            Setting setting = settingArray12[n];
            setting.visibleWhen(this.QS::getValue);
        }
        for (Setting setting : new Setting[]{this.S, this.p, this.B}) {
            setting.visibleWhen(this.Q8::getValue);
        }
        this.Q5.visibleWhen(this.M::getValue);
        this.z.label("Cloth Color");
        this.S.label("Cloth Color");
        // Roblox assets are retired, not just hidden: profiles cannot turn them back on.
        this.getSettings().removeAll(List.of(this.Qh, this.G, this.J, this.h, this.Q9,
                this.Qg, this.u, this.t, this.Qn, this.A, this.QE, this.Qt,
                this.D, this.QY, this.Qk, this.Qf, this.Qs, this.f));
        this.QC.clear();
    }

    @Override
    public String getDisplayName() {
        return "Hats";
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("China Hat", "Halo", "Headband");
    }

    public static void migrate(JsonObject jsonObject) {
        jsonObject.remove("Star Color");
        for (String suffix : List.of("", " Color", " Size", " Height", " Offset", " Opacity")) {
            jsonObject.remove("Kippah" + suffix);
            jsonObject.remove("Cap" + suffix);
        }
        jsonObject.remove("BL Color");
        if (jsonObject.has("Mode") && jsonObject.get("Mode").isJsonPrimitive()
                && jsonObject.get("Mode").getAsJsonPrimitive().isString()
                && List.of("Kippah", "Cap").contains(jsonObject.get("Mode").getAsString())) {
            jsonObject.remove("Mode");
        }
        String string;
        List<String> list;
        block6: {
            block5: {
                JsonElement jsonElement = jsonObject.remove("Mode");
                if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) {
                    return;
                }
                list = List.of("Cone", "Crown", "Halo", "Horns");
                if (!list.contains(string = jsonElement.getAsString())) break block5;
                if (!list.stream().anyMatch(arg_0 -> ((JsonObject)jsonObject).has(arg_0))) break block6;
            }
            return;
        }
        for (String string2 : list) {
            jsonObject.addProperty(string2, Boolean.valueOf(string2.equals(string)));
        }
    }

    public static void addMissingHats(JsonObject jsonObject) {
        ArrayList<String> arrayList = new ArrayList<String>(List.of("Cone", "Crown", "Halo", "Horns"));
        for (Headwear.Model enum_ : Headwear.Model.values()) {
            arrayList.add(enum_.label);
        }
        for (Enum enum_ : Headwear.Design.values()) {
            arrayList.add(((Headwear.Design)enum_).key);
        }
        for (Enum enum_ : Headwear.HornStyle.values()) {
            if (arrayList.contains(((Headwear.HornStyle)enum_).key)) continue;
            arrayList.add(((Headwear.HornStyle)enum_).key);
        }
        if (arrayList.stream().noneMatch(arg_0 -> ((JsonObject)jsonObject).has(arg_0))) {
            return;
        }
        for (String string : arrayList) {
            if (jsonObject.has(string)) continue;
            jsonObject.addProperty(string, Boolean.valueOf(false));
        }
    }

    private static NumberSetting p(String string, String string2, double d, double d2, double d3, double d4) {
        return new NumberSetting(string, string2, d, d2, d3, d4){

            @Override
            public String getValueAsString() {
                return String.format(Locale.ROOT, "%.2f", this.getValue());
            }
        };
    }

    private List<BooleanSetting> N() {
        ArrayList<BooleanSetting> arrayList = new ArrayList<BooleanSetting>();
        for (Headwear.Model model : Headwear.Model.values()) {
            if (!model.hood) continue;
            arrayList.add(this.addSetting(new BooleanSetting(model.label, "Retired " + model.label, false)));
        }
        return List.copyOf(arrayList);
    }

    private boolean D() {
        for (Setting<?> setting : this.L.keySet()) {
            if (!Boolean.TRUE.equals(setting.getValue())) continue;
            return true;
        }
        return false;
    }

    private List<Headwear.Accessory> M() {
        if (((Boolean)this.s.getValue()).booleanValue()) {
            return (Boolean)this.O.getValue() != false ? List.of(Headwear.Accessory.CROWN, Headwear.Accessory.HALO) : List.of(Headwear.Accessory.CROWN);
        }
        return (Boolean)this.O.getValue() != false ? List.of(Headwear.Accessory.HALO) : List.of();
    }

    private HornLook q(Setting<?> setting) {
        if (setting == this.h) {
            return new HornLook((Integer)this.D.getValue(), (Integer)this.QY.getValue(), (Integer)this.Qk.getValue(), (Double)this.QE.getValue(), (Double)this.Qt.getValue(), Headwear.HornStyle.POISONED);
        }
        if (setting == this.Q9) {
            return new HornLook((Integer)this.Qf.getValue(), (Integer)this.Qs.getValue(), (Integer)this.f.getValue(), (Double)this.QE.getValue(), (Double)this.Qt.getValue(), Headwear.HornStyle.FROZEN);
        }
        int n = (Boolean)this.A.getValue() != false ? Theme.accent : (Integer)this.t.getValue();
        return new HornLook((Boolean)this.u.getValue() != false ? Theme.secondary : (Integer)this.Qg.getValue(), n, (Boolean)this.A.getValue() != false ? Headwear.themeCore(Theme.accent) : (Integer)this.Qn.getValue(), (Double)this.QE.getValue(), (Double)this.Qt.getValue(), Headwear.HornStyle.FIERY);
    }

    private Setting<?> m() {
        for (Setting<?> setting : this.QC.keySet()) {
            if (!Boolean.TRUE.equals(setting.getValue())) continue;
            return setting;
        }
        return null;
    }

    private Setting<?> b() {
        for (Setting<?> setting : this.F.keySet()) {
            if (!Boolean.TRUE.equals(setting.getValue())) continue;
            return setting;
        }
        return null;
    }

    private Headwear.Band G(Setting<?> setting) {
        Headwear.Design design = this.F.get(setting);
        double d = (Double)this.o.getValue();
        if (design == Headwear.Design.NINJA) {
            return new Headwear.Band(design, (Integer)this.z.getValue(), (Integer)this.w.getValue(), 0, false, false, d);
        }
        if (design == Headwear.Design.FLAME) {
            return new Headwear.Band(design, (Integer)this.S.getValue(), (Integer)this.p.getValue(), (Integer)this.B.getValue(), false, false, d);
        }
        if (design == Headwear.Design.RAINBOW) {
            return new Headwear.Band(design, -1, 0, 0, false, (Boolean)this.Q5.getValue(), d);
        }
        return new Headwear.Band(Headwear.Design.KARATE, (Boolean)this.QK.getValue() != false ? Theme.accent : (Integer)this.K.getValue(), (Integer)this.Qc.getValue(), 0, (Boolean)this.U.getValue(), false, d);
    }

    public List<Setting<?>> styleSettings() {
        return this.Q3;
    }

    public Setting<?> selfSetting() {
        return this.T;
    }

    public static ChinaHat getInstance() {
        return r;
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("ChinaHat", "Cosmetic enabled; hats={}, cached geometry, depth tested; Cap, Crown, Halo, horns, Dominus and headbands follow vanilla head pose", this.styleSettings().stream().filter(setting -> Boolean.TRUE.equals(setting.getValue())).map(Setting::getName).toList());
    }

    public List<Preview> previews() {
        if (!this.isOperational() || !((Boolean)this.T.getValue()).booleanValue()) {
            return List.of();
        }
        return this.selection();
    }

    public List<Preview> selection() {
        ArrayList<Preview> arrayList = new ArrayList<Preview>(6);
        ArrayList<Setting<?>> arrayList2 = new ArrayList<>(this.QC.keySet());
        arrayList2.add(this.Qh);
        arrayList2.addAll(this.L.keySet());
        arrayList2.addAll(this.F.keySet());
        arrayList2.addAll(List.of(this.s, this.O, this.v));
        for (Setting<?> setting : arrayList2) {
            if (!Boolean.TRUE.equals(setting.getValue())) continue;
            arrayList.add(this.preview(setting));
        }
        return arrayList;
    }

    public Preview preview(Setting<?> setting) {
        Headwear headwear = this.C();
        if (this.QC.containsKey(setting)) {
            double d = (Double)this.Q.getValue();
            return new Preview(false, d, headwear == null ? 0.0 : headwear.hornsRise(d, (Double)this.QE.getValue(), (Double)this.Qt.getValue()), 0.0, -1, 0, false, null, this.q(setting));
        }
        if (setting == this.Qh) {
            return new Preview(false, (Double)this.Q.getValue(), headwear == null ? 0.0 : headwear.hoodRise((Double)this.Q.getValue()), 0.0, (int)((Integer)this.G.getValue() | 0xFF000000), 0, false, null, null, true);
        }
        Headwear.Model model = this.L.get(setting);
        if (model != null) {
            return new Preview(false, (Double)this.Q.getValue(), headwear == null ? 0.0 : headwear.modelRise(model, (Double)this.Q.getValue()), 0.0, -1, 0, false, null, null, false, model);
        }
        if (this.F.containsKey(setting)) {
            return new Preview(false, headwear == null ? 0.0 : headwear.bandReach(), 0.0, 0.0, -1, 0, false, null, null, false, null, this.G(setting));
        }
        if (setting == this.s || setting == this.O) {
            Headwear.Accessory accessory = setting == this.s ? Headwear.Accessory.CROWN : Headwear.Accessory.HALO;
            return new Preview(false, (Double)this.Q.getValue(), headwear == null ? 0.0 : headwear.accessoryRise(accessory, (Double)this.Q.getValue()), 0.0, ColorUtil.alpha(0xFFFFFF, (Double)this.Qw.getValue()), 0, false, accessory);
        }
        if (setting == this.QM) {
            return new Preview(true, (Double)this.P.getValue(), (Double)this.R.getValue(), (Double)this.d.getValue(), ColorUtil.alpha((Integer)this.QI.getValue(), (Double)this.N.getValue()), ColorUtil.alpha((Integer)this.QP.getValue(), (Double)this.N.getValue()), (Boolean)this.i.getValue());
        }
        if (setting != this.v) {
            throw new IllegalArgumentException("Not a hat toggle: " + setting.getName());
        }
        double d = (Double)this.C.getValue();
        return new Preview(false, (Double)this.x.getValue(), (Double)this.W.getValue(), (Double)this.k.getValue(), ColorUtil.alpha((Boolean)this.b.getValue() != false ? Theme.accent : (Integer)this.Qb.getValue(), d), ColorUtil.alpha((Boolean)this.b.getValue() != false ? Theme.secondary : (Integer)this.l.getValue(), d), (Boolean)this.i.getValue());
    }

    public List<Setting<?>> settingsOf(Setting<?> setting) {
        if (setting == this.v) {
            return List.of(this.conePreset, this.b, this.Qb, this.l, this.x, this.W, this.k, this.C, this.i);
        }
        if (setting == this.QM) {
            return List.of(this.QI, this.QP, this.P, this.R, this.d, this.N, this.i);
        }
        if (setting == this.s || setting == this.O) {
            return List.of(this.Q, this.Qw);
        }
        if (setting == this.J) {
            return List.of(this.Q, this.u, this.Qg, this.A, this.t, this.Qn, this.QE, this.Qt);
        }
        if (setting == this.h) {
            return List.of(this.Q, this.D, this.QY, this.Qk, this.QE, this.Qt);
        }
        if (setting == this.Q9) {
            return List.of(this.Q, this.Qf, this.Qs, this.f, this.QE, this.Qt);
        }
        if (setting == this.Qh) {
            return List.of(this.Q, this.G);
        }
        if (this.L.containsKey(setting)) {
            return List.of(this.Q);
        }
        if (setting == this.Qv) {
            return List.of(this.QK, this.K, this.U, this.Qc, this.o);
        }
        if (setting == this.QS) {
            return List.of(this.z, this.w, this.o);
        }
        if (setting == this.Q8) {
            return List.of(this.S, this.p, this.B, this.o);
        }
        if (setting == this.M) {
            return List.of(this.Q5, this.o);
        }
        throw new IllegalArgumentException("Not a hat toggle: " + setting.getName());
    }

    public List<Setting<?>> wearerSettings() {
        return List.of(this.T, this.c);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.b, this.Qb, this.l, this.u, this.Qg, this.A, this.t, this.Qn, this.D, this.QY, this.Qk, this.Qf, this.Qs, this.f, this.G, this.QK, this.K, this.U, this.Qc, this.z, this.w, this.S, this.p, this.B, this.Q5, this.C, this.Qw, this.i, this.QE, this.Qt);
    }

    public List<Setting<?>> geometrySettings() {
        return List.of(this.x, this.W, this.k, this.Q, this.o);
    }

    @Override
    public void onDisable() {
        Headwear headwear = this.C();
        if (headwear != null) {
            headwear.clear();
        }
    }

    public boolean hidesHead(int n) {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this))return false;
        if (!this.isOperational()) {
            return false;
        }
        Headwear headwear = this.C();
        return headwear != null && headwear.hooded(n);
    }

    public void prepare(float f) {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this))return;
        Headwear headwear;
        if (!this.isInGame()) {
            Headwear headwear2 = this.C();
            if (headwear2 != null) {
                headwear2.prepare(null, f);
            }
            return;
        }
        Headwear headwear3 = headwear = this.isOperational() ? this.B() : this.C();
        if (headwear != null) {
            headwear.prepare(this.V(), f);
        }
    }

    private Headwear.Wardrobe V() {
        ArrayList arrayList = new ArrayList(this.L.size());
        this.L.forEach((setting, model) -> {
            if (Boolean.TRUE.equals(setting.getValue())) {
                arrayList.add(model);
            }
        });
        Setting<?> setting2 = this.b();
        Setting<?> setting3 = this.m();
        double d = (Double)this.N.getValue();
        return new Headwear.Wardrobe(this.isOperational(), this.isEnabled(), (Boolean)this.T.getValue(), (Boolean)this.c.getValue(), (Boolean)this.v.getValue(), (Boolean)this.b.getValue() != false ? Theme.accent : (Integer)this.Qb.getValue(), (Boolean)this.b.getValue() != false ? Theme.secondary : (Integer)this.l.getValue(), (Double)this.x.getValue(), (Double)this.W.getValue(), (Double)this.k.getValue(), (Double)this.C.getValue(), (Boolean)this.i.getValue(), false, ColorUtil.alpha((Integer)this.QI.getValue(), d), ColorUtil.alpha((Integer)this.QP.getValue(), d), (Double)this.P.getValue(), (Double)this.R.getValue(), (Double)this.d.getValue(), this.M(), (Double)this.Q.getValue(), ColorUtil.alpha(0xFFFFFF, (Double)this.Qw.getValue()), setting3 == null ? null : this.q(setting3), (Boolean)this.Qh.getValue(), (int)((Integer)this.G.getValue() | 0xFF000000), List.copyOf(arrayList), setting2 == null ? null : this.G(setting2));
    }

    /** Draw a foreign wardrobe (Player Model hat) through the same Headwear instance and lifecycle as this module's own hats. */
    public void prepareExternal(Headwear.Wardrobe wardrobe, float tickDelta) {
        Headwear headwear = this.isOperational() ? this.B() : this.C();
        if (headwear != null) {
            headwear.prepare(wardrobe, tickDelta);
        }
    }

    public void renderExternal(Render3D render3D, Object world) {
        Headwear headwear = this.C();
        if (headwear != null) {
            headwear.render(render3D, world);
        }
    }

    public void clearExternal() {
        Headwear headwear = this.C();
        if (headwear != null) {
            headwear.clear();
        }
    }

    public void render(Render3D render3D, float f) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        Headwear headwear = this.C();
        if (headwear != null) {
            headwear.render(render3D, ChinaHat.mc.world);
        }
    }

    public boolean glowing() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this))return false;
        if (!this.isOperational()) {
            return false;
        }
        Headwear headwear = this.C();
        return headwear != null && headwear.glowing(ChinaHat.mc.world);
    }

    public void renderGlow(Render3D render3D, RenderBatch renderBatch) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.glowing()) {
            return;
        }
        Headwear headwear = this.C();
        if (headwear != null) {
            headwear.renderGlow(render3D);
        }
        renderBatch.draw();
    }

    public List<Preview> menuPreviews() {
        return this.r() == null ? List.of() : this.previews();
    }

    public Headwear.MenuWearer menuWearer(Headwear.MenuWearer menuWearer, int n) {
        Headwear headwear = this.r();
        return headwear == null ? null : headwear.menuWearer(menuWearer, n);
    }

    public void drawMenu(MenuPicture menuPicture, Matrix4f matrix4f, Matrix4f matrix4f2, List<Preview> list, double d, Headwear.MenuWearer menuWearer) {
        Headwear headwear = this.r();
        if (headwear != null && menuWearer != null) {
            headwear.drawMenu(menuPicture, matrix4f, matrix4f2, list, d, menuWearer);
        }
    }

    public double menuHornsRise(double d, double d2, double d3) {
        Headwear headwear = this.r();
        return headwear == null ? 0.0 : headwear.hornsRise(d, d2, d3);
    }

    public double menuHalfWidth(Preview preview) {
        Headwear headwear = this.r();
        return headwear == null ? preview.radius() : headwear.menuHalfWidth(preview);
    }

    private Headwear r() {
        return this.isOperational() ? this.B() : this.C();
    }

    private Headwear B() {
        return Q7 ? (j == null ? null : j.get()) : this.H;
    }

    private Headwear C() {
        return Q7 ? (Y == null ? null : Y.get()) : this.H;
    }

    public static void useStreamedHats(Supplier<Headwear> supplier, Supplier<Headwear> supplier2) {
        if (!Q7) {
            throw new IllegalStateException("The streamed China Hat host requires its bootstrap marker");
        }
        j = Objects.requireNonNull(supplier);
        Y = Objects.requireNonNull(supplier2);
    }

    public record HornLook(int horn, int fire, int core, double size, double heat, Headwear.HornStyle style) {
        public HornLook {
            Objects.requireNonNull(style);
        }

        public HornLook(int n, int n2, int n3, double d, double d2) {
            this(n, n2, n3, d, d2, Headwear.HornStyle.FIERY);
        }
    }

    public record Preview(boolean cap, double radius, double height, double offset, int top, int rim, boolean outline, Headwear.Accessory accessory, HornLook horns, boolean dominus, Headwear.Model model, Headwear.Band headband) {
        public Preview(boolean bl, double d, double d2, double d3, int n, int n2, boolean bl2, Headwear.Accessory accessory, HornLook hornLook, boolean bl3, Headwear.Model model) {
            this(bl, d, d2, d3, n, n2, bl2, accessory, hornLook, bl3, model, null);
        }

        public Preview(boolean bl, double d, double d2, double d3, int n, int n2, boolean bl2, Headwear.Accessory accessory, HornLook hornLook, boolean bl3) {
            this(bl, d, d2, d3, n, n2, bl2, accessory, hornLook, bl3, null);
        }

        public Preview(boolean bl, double d, double d2, double d3, int n, int n2, boolean bl2) {
            this(bl, d, d2, d3, n, n2, bl2, null, null, false);
        }

        public Preview(boolean bl, double d, double d2, double d3, int n, int n2, boolean bl2, Headwear.Accessory accessory) {
            this(bl, d, d2, d3, n, n2, bl2, accessory, null, false);
        }

        public Preview(boolean bl, double d, double d2, double d3, int n, int n2, boolean bl2, Headwear.Accessory accessory, HornLook hornLook) {
            this(bl, d, d2, d3, n, n2, bl2, accessory, hornLook, false);
        }

        public double rise() {
            return this.offset + this.height;
        }

        public boolean hidesHead() {
            return this.dominus || this.model != null && this.model.hood;
        }

        public String label() {
            return this.headband != null ? this.headband.design().key : (this.model != null ? this.model.label : (this.dominus ? "Dominus" : (this.horns != null ? this.horns.style().key : (this.accessory != null ? this.accessory.label : (this.cap ? "Cap" : "Cone")))));
        }
    }
}


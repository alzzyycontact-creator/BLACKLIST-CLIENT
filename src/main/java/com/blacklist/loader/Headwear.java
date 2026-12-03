/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 */
package com.blacklist.loader;

import com.blacklist.loader.MenuPicture;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import java.util.List;
import org.joml.Matrix4f;

public interface Headwear
extends AutoCloseable {
    public static final int HORN = -61184;
    public static final int FIRE = -42752;
    public static final int CORE = -2304;

    public static int themeCore(int n) {
        return ColorUtil.mix(n, -1, 0.45);
    }

    public void clear();

    public void prepare(Wardrobe var1, float var2);

    public void render(Render3D var1, Object var2);

    public boolean glowing(Object var1);

    public void renderGlow(Render3D var1);

    public boolean hooded(int var1);

    public double hornsRise(double var1, double var3, double var5);

    public double hoodRise(double var1);

    public double modelRise(Model var1, double var2);

    public double accessoryRise(Accessory var1, double var2);

    public double bandReach();

    default public MenuWearer menuWearer(MenuWearer menuWearer, int n) {
        return null;
    }

    default public void drawMenu(MenuPicture menuPicture, Matrix4f matrix4f, Matrix4f matrix4f2, List<ChinaHat.Preview> list, double d, MenuWearer menuWearer) {
    }

    default public double menuHalfWidth(ChinaHat.Preview preview) {
        return preview.radius();
    }

    @Override
    default public void close() {
        this.clear();
    }

    public static interface MenuWearer {
    }

    public record Wardrobe(boolean operational, boolean enabled, boolean self, boolean others, boolean cone, int coneTop, int coneRim, double coneRadius, double coneHeight, double coneOffset, double coneOpacity, boolean outline, boolean kippah, int capColor, int capStar, double capRadius, double capHeight, double capOffset, List<Accessory> accessories, double accessorySize, int accessoryColor, ChinaHat.HornLook horns, boolean dominus, int dominusTint, List<Model> models, Band headband) {
    }

    public record Band(Design design, int cloth, int accent, int tip, boolean emblem, boolean shift, double tails) {
    }

    public static enum Design {

        KARATE("Headband"),
        NINJA("Ninja Headband"),
        FLAME("Flame Headband"),
        RAINBOW("Rainbow Headband");
        public final String key;

        private Design(String string2) {
            this.key = string2;
        }

    }

    public static enum Model {

        BLACK_VALKYRIE("black_valkyrie", "Black Valkyrie"),
        BLUE_VALKYRIE("blue_valkyrie", "Blue Valkyrie"),
        EMERALD_VALKYRIE("emerald_valkyrie", "Emerald Valkyrie"),
        BLACK_SPARKLE_FEDORA("black_sparkle_fedora", "Black Sparkle Time Fedora"),
        PURPLE_SPARKLE_FEDORA("purple_sparkle_fedora", "Purple Sparkle Time Fedora"),
        VOID_STAR("void_star", "Void Star"),
        SHAKESPEARE("shakespeare", "Shakespeare"),
        DOMINUS_EMPYREUS("dominus_empyreus", "Dominus Empyreus", "dominus_empyreus", true),
        DOMINUS_FRIGIDUS("dominus_frigidus", "Dominus Frigidus", "dominus_empyreus", true),
        DOMINUS_INFERNUS("dominus_infernus", "Dominus Infernus", "dominus_empyreus", true),
        DOMINUS_MESSOR("dominus_messor", "Dominus Messor", "dominus_empyreus", true),
        DOMINUS_VESPERTILIO("dominus_vespertilio", "Dominus Vespertilio", "dominus_vespertilio", true),
        DOMINUS_AUREUS("dominus_aureus", "Dominus Aureus", "dominus_aureus", true),
        DOMINUS_ASTRA("dominus_astra", "Dominus Astra", "dominus_astra", true),
        DOMINUS_REX("dominus_rex", "Dominus Rex", "dominus_empyreus", true),
        DOMINUS_PITTACIUM("dominus_pittacium", "Dominus Pittacium", "dominus_pittacium", true),
        DOMINUS_PRAEFECTUS("dominus_praefectus", "Dominus Praefectus", "dominus_praefectus", true),
        DOMINUS_FORMIDULOSUS("dominus_formidulosus", "Dominus Formidulosus", "dominus_formidulosus", true),
        DOMINUS_DESPERATIONIS("dominus_desperationis", "Dominus Desperationis", "dominus_desperationis", true),
        DEADLY_DARK_DOMINUS("deadly_dark_dominus", "Deadly Dark Dominus", "deadly_dark_dominus", true),
        DIY_DOMINUS_EMPYREUS("diy_dominus_empyreus", "DIY Dominus Empyreus", "diy_dominus_empyreus", true),
        DIY_DEADLY_DARK_DOMINUS("diy_deadly_dark_dominus", "DIY Deadly Dark Dominus", "diy_dominus_empyreus", true);
        public final String id;
        public final String label;
        public final String mesh;
        public final boolean hood;

        private Model(String string2, String string3) {
            this(string2, string3, string2, false);
        }

        private Model(String string2, String string3, String string4, boolean bl) {
            this.id = string2;
            this.label = string3;
            this.mesh = string4;
            this.hood = bl;
        }

    }

    public static enum Accessory {

        CROWN("Crown"),
        HALO("Halo");
        public final String label;

        private Accessory(String string2) {
            this.label = string2;
        }

    }

    public static enum HornStyle {

        FIERY("Horns", "Fiery Horns", -61184, -42752, -2304, -12582912),
        POISONED("Poisoned Horns", "Poisoned Horns", -14692070, -8585441, -1507492, -15977728),
        FROZEN("Frozen Horns", "Frozen Horns", -13988609, -10893057, -1639425, -16111012);
        public final String key;
        public final String label;
        public final int horn;
        public final int fire;
        public final int core;
        public final int ember;

        private HornStyle(String string2, String string3, int n2, int n3, int n4, int n5) {
            this.key = string2;
            this.label = string3;
            this.horn = n2;
            this.fire = n3;
            this.core = n4;
            this.ember = n5;
        }

    }
}


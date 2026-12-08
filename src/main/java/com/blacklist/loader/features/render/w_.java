/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.player.AutoGG
 *  org.apache.commons.lang3.StringUtils
 */
package com.blacklist.loader.features.render;

import com.blacklist.module.modules.player.AutoGG;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.StringHelper;
import org.apache.commons.lang3.StringUtils;

public final class w_ {
    private static final Pattern k = Pattern.compile("\\{player}", 2);
    private n G;
    private double b;
    private double Q = Double.NEGATIVE_INFINITY;

    public static boolean M(String string) {
        return AutoGG.pays((String)string);
    }

    public static n f(String string, String string2) {
        boolean bl = string.strip().startsWith("/");
        String string3 = k.matcher(string).replaceAll(Matcher.quoteReplacement(string2));
        String string4 = StringHelper.truncateChat(StringUtils.normalizeSpace((String)StringHelper.stripInvalidChars(string3).strip()));
        if (w_.M(string) || w_.M(string4)) {
            return null;
        }
        if (bl) {
            string4 = string4.substring(1).strip();
        }
        return string4.isEmpty() ? null : new n(string4, bl);
    }

    public static int r(int n2, int n3, boolean bl, IntUnaryOperator intUnaryOperator) {
        if (n2 <= 1) {
            return 0;
        }
        if (!bl) {
            return (n3 + 1) % n2;
        }
        if (n3 < 0 || n3 >= n2) {
            return intUnaryOperator.applyAsInt(n2);
        }
        int n4 = intUnaryOperator.applyAsInt(n2 - 1);
        return n4 >= n3 ? n4 + 1 : n4;
    }

    public boolean i(double d2) {
        return this.G == null && d2 >= this.Q;
    }

    public void E(n n2, double d2) {
        this.G = n2;
        this.b = d2;
    }

    public n T(double d2, double d3) {
        if (this.G == null || d2 < this.b) {
            return null;
        }
        n n2 = this.G;
        this.G = null;
        this.Q = d2 + d3;
        return n2;
    }

    public void H() {
        this.G = null;
    }

    public static final class n {
        private final String n;
        private final boolean A;

        public n(String string, boolean bl) {
            this.n = string;
            this.A = bl;
        }




        public String A() {
            return this.n;
        }

        public boolean d() {
            return this.A;
        }
    }
}


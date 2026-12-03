/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.rd;
import com.blacklist.loader.features.render.wp;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;

public final class wl {
    private final String c;
    private final String b;
    private final int A;
    private final int x;
    private final int a;
    public static final int v = Integer.MIN_VALUE;
    private static final int G = 0x555555;
    private static final int t = 0xFF55FF;
    private static final int P = 0xFFFFFF;
    private static final int K = 0xAAAAAA;
    private static final String g = " \u00b7 ";

    public wl(String string, String string2, int n2, int n3, int n4) {
        this.c = string;
        this.b = string2;
        this.A = n2;
        this.x = n3;
        this.a = n4;
    }

    public static wl T(String string, String string2, int n2, int n3) {
        return new wl(string, string2, n2 + 8, Integer.MIN_VALUE, n3 + 8);
    }

    public static wl H(int n2, int n3, rd.b b3) {
        List<rd.z> list = b3.h();
        if (list.isEmpty()) {
            return new wl(wl.D("Spawner", b3), "", n2 + 8, b3.m(), n3 + 8);
        }
        rd.z z2 = list.getFirst();
        return new wl(wl.D(z2.Q(), b3), "", n2 + z2.S(), z2.U(), n3 + z2.p());
    }

    private static String D(String string, rd.b b3) {
        int n2 = b3.T();
        if (n2 <= 1) {
            return string;
        }
        boolean bl = b3.h().isEmpty() || b3.h().size() == n2;
        for (rd.z z2 : b3.h()) {
            bl &= z2.Q().equals(string);
        }
        return bl ? string + " x" + n2 : string + " +" + (n2 - 1) + " more";
    }

    public static wl V(int n2, int n3, wp wp2) {
        String string;
        String string2 = string = wp2.T() > 0 ? wp2.J() : "Possible build";
        if (wp2.e() == null) {
            return new wl(string, wp2.n(), n2 + 8, wp2.k(), n3 + 8);
        }
        Vec3d vec3d = wp2.e().getCenter();
        return new wl(string, wp2.n(), n2 + (int)Math.floor(vec3d.x), (int)Math.floor(vec3d.y), n3 + (int)Math.floor(vec3d.z));
    }

    public wl r(int n2, int n3, int n4) {
        return new wl(this.c, n4 + " chunks" + (String)(this.b.isEmpty() ? "" : g + this.b), n2, Integer.MIN_VALUE, n3);
    }

    public String M() {
        return this.x == Integer.MIN_VALUE ? this.A + ", " + this.a : this.A + ", " + this.x + ", " + this.a;
    }

    public String e() {
        return this.M().replace(",", "");
    }

    public String Y(double d2) {
        return this.c + g + this.M() + g + Math.round(d2) + "m";
    }

    public MutableText v(String string, int n2, int n3, int n4, double d2) {
        MutableText mutableText = Text.literal(string + "\nChunk " + n2 + ", " + n3 + "\nClick to copy coordinates");
        MutableText mutableText2 = Text.empty().styled(style -> style.withClickEvent(new ClickEvent$CopyToClipboard(this.e())).withHoverEvent(new HoverEvent$ShowText(mutableText)));
        mutableText2.append(wl.B("[", 0x555555)).append(Text.literal("Blacklist").styled(style -> style.withColor(0xFF55FF).withBold(true))).append(wl.B("] ", 0x555555));
        mutableText2.append(wl.B(this.c, n4 & 0xFFFFFF)).append(wl.B(g, 0x555555)).append(wl.B(this.M(), 0xFFFFFF));
        mutableText2.append(wl.B(g, 0x555555)).append(wl.B(Math.round(d2) + "m", 0xAAAAAA));
        if (!this.b.isEmpty()) {
            mutableText2.append(wl.B(g, 0x555555)).append(wl.B(this.b, 0xAAAAAA));
        }
        return mutableText2;
    }

    private static MutableText B(String string, int n2) {
        return Text.literal(string).styled(style -> style.withColor(n2));
    }




    public String o() {
        return this.c;
    }

    public String u() {
        return this.b;
    }

    public int g() {
        return this.A;
    }

    public int F() {
        return this.x;
    }

    public int C() {
        return this.a;
    }
}


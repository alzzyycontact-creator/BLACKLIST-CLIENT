/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.RankStyleFactory
 *  net.minecraft.util.Formatting
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ServerInfo
 */
package com.blacklist.module.modules.player;

import com.blacklist.appearance.RankTag;
import com.blacklist.loader.RankStyle;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public final class FakeRank
extends Module {
    private static final boolean C = FakeRank.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<RankStyle> b;
    private static Supplier<RankStyle> g;
    private static FakeRank c;
    private static final Map<String, Formatting> o;
    private static final String[] T;
    private static final String[] z;
    private static final Map<String, String> R;
    private static final Map<String, String> W;
    private final ModeSetting w = this.addSetting(new ModeSetting("Server", "Which server's ranks to show. Custom takes any text you type", "Hypixel", "Hypixel", "DonutSMP", "Custom"));
    private final ModeSetting u = this.addSetting(new Labeled("Hypixel Rank", "The Hypixel rank shown before your name, with Hypixel's colors", "MVP Plus Plus", R));
    private final ModeSetting B = this.addSetting(new ModeSetting("Plus Color", "Color of the plus signs on MVP+ and MVP++", "Red", z));
    private final ModeSetting t = this.addSetting(new ModeSetting("MVP Tag Color", "MVP++ shows in gold, or in aqua when its owner picks that", "Gold", "Gold", "Aqua"));
    private final ModeSetting P = this.addSetting(new Labeled("DonutSMP Rank", "The DonutSMP rank symbol shown before your name: the media camera, the staff star or Donut+", "Media", W));
    private final ModeSetting O = this.addSetting(new ModeSetting("Symbol Color", "Color of the DonutSMP staff star or Donut+ plus", "White", T));
    private final StringSetting M = this.addSetting(new StringSetting("Prefix", "Text shown before your name. Use & color codes, such as &c for red and &l for bold", "&c[ADMIN]"));
    private final ModeSetting F = this.addSetting(new ModeSetting("Name Color", "Your name's color after a custom prefix. Keep uses the server's color", "Keep", FakeRank.A()));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Only On Server", "Show Hypixel ranks only on Hypixel and DonutSMP ranks only on DonutSMP", true));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Tab Order", "Move you up the tab list where the rank would sit on Hypixel", true));
    private final RankStyle v = C ? null : null;
    public static final Identifier RANK_FONT;

    public FakeRank() {
        super("Fake Rank", "Shows a fake server rank before your name, like Hypixel MVP++ or DonutSMP media. Only you can see it", Category.PLAYER, -1);
        c = this;
        this.u.visibleWhen(this::W);
        this.B.visibleWhen(() -> this.W() && this.Q());
        this.t.visibleWhen(() -> this.W() && ((String)this.u.getValue()).equals("MVP Plus Plus"));
        this.t.label("MVP++ Tag");
        this.P.visibleWhen(() -> ((String)this.w.getValue()).equals("DonutSMP"));
        this.O.visibleWhen(() -> ((String)this.w.getValue()).equals("DonutSMP") && !((String)this.P.getValue()).equals("Media"));
        this.M.visibleWhen(this::B);
        this.M.placeholder("&c[ADMIN]");
        this.F.visibleWhen(this::B);
        this.m.visibleWhen(() -> !this.B());
        this.G.visibleWhen(this::W);
    }

    public static FakeRank getInstance() {
        return c;
    }

    private boolean W() {
        return ((String)this.w.getValue()).equals("Hypixel");
    }

    private boolean B() {
        return ((String)this.w.getValue()).equals("Custom");
    }

    private boolean Q() {
        return ((String)this.u.getValue()).startsWith("MVP Plus");
    }

    public RankTag tag() {
        if (!this.isOperational()) {
            return null;
        }
        RankStyle rankStyle = this.S();
        if (rankStyle == null) {
            return null;
        }
        if (!this.B() && ((Boolean)this.m.getValue()).booleanValue() && !rankStyle.onServer((String)this.w.getValue(), FakeRank.currentHost())) {
            return null;
        }
        RankTag rankTag = rankStyle.build(this.C());
        return rankTag.plain().isBlank() ? null : rankTag;
    }

    private RankStyle.Choice C() {
        return new RankStyle.Choice((String)this.w.getValue(), (String)this.u.getValue(), o.get(this.B.getValue()), ((String)this.t.getValue()).equals("Gold"), (String)this.P.getValue(), o.get(this.O.getValue()), (String)this.M.getValue(), ((String)this.F.getValue()).equals("Keep") ? null : o.get(this.F.getValue()));
    }

    static String currentHost() {
        ServerInfo serverInfo;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ServerInfo serverInfo2 = serverInfo = minecraftClient == null ? null : minecraftClient.getCurrentServerEntry();
        if (serverInfo == null || serverInfo.address == null || minecraftClient.isInSingleplayer()) {
            return null;
        }
        return FakeRank.host(serverInfo.address);
    }

    public static String host(String string) {
        String string2 = string.strip().toLowerCase(Locale.ROOT);
        if (string2.startsWith("[")) {
            return string2;
        }
        int n = string2.indexOf(58);
        if (n >= 0) {
            string2 = string2.substring(0, n);
        }
        while (string2.endsWith(".")) {
            string2 = string2.substring(0, string2.length() - 1);
        }
        return string2;
    }

    public <T> List<T> tabOrder(List<T> list, Predicate<T> predicate, Function<T, String> function) {
        if (!((Boolean)this.G.getValue()).booleanValue() || !this.W()) {
            return list;
        }
        RankTag rankTag = this.tag();
        if (rankTag == null) {
            return list;
        }
        int n = -1;
        for (int i = 0; i < list.size(); ++i) {
            if (!predicate.test(list.get(i))) continue;
            n = i;
            break;
        }
        if (n < 0) {
            return list;
        }
        return this.S().placeInTab(list, n, rankTag, function);
    }

    @Override
    public String getStatus() {
        RankStyle rankStyle = this.G();
        if (rankStyle == null) {
            return "";
        }
        RankTag rankTag = rankStyle.build(this.C());
        if (rankTag.plain().isBlank()) {
            return "Type a prefix to show";
        }
        if (!this.B() && ((Boolean)this.m.getValue()).booleanValue() && !rankStyle.onServer((String)this.w.getValue(), FakeRank.currentHost())) {
            return "Shows " + rankTag.plain().strip() + " on " + (String)this.w.getValue();
        }
        return "Showing " + rankTag.plain().strip();
    }

    private RankStyle S() {
        return C ? (b == null ? null : b.get()) : this.v;
    }

    private RankStyle G() {
        return C ? (g == null ? null : g.get()) : this.v;
    }

    public static void useStreamedStyle(Supplier<RankStyle> supplier, Supplier<RankStyle> supplier2) {
        if (!C) {
            throw new IllegalStateException("The streamed Fake Rank host requires its bootstrap marker");
        }
        b = Objects.requireNonNull(supplier);
        g = Objects.requireNonNull(supplier2);
    }

    private static Map<String, Formatting> p() {
        LinkedHashMap<String, Formatting> linkedHashMap = new LinkedHashMap<String, Formatting>();
        linkedHashMap.put("Red", Formatting.field_1061);
        linkedHashMap.put("Gold", Formatting.field_1065);
        linkedHashMap.put("Green", Formatting.field_1060);
        linkedHashMap.put("Yellow", Formatting.field_1054);
        linkedHashMap.put("Light Purple", Formatting.field_1076);
        linkedHashMap.put("White", Formatting.field_1068);
        linkedHashMap.put("Blue", Formatting.field_1078);
        linkedHashMap.put("Dark Green", Formatting.field_1077);
        linkedHashMap.put("Dark Red", Formatting.field_1079);
        linkedHashMap.put("Dark Aqua", Formatting.field_1062);
        linkedHashMap.put("Dark Purple", Formatting.field_1064);
        linkedHashMap.put("Dark Gray", Formatting.field_1063);
        linkedHashMap.put("Black", Formatting.field_1074);
        linkedHashMap.put("Dark Blue", Formatting.field_1058);
        linkedHashMap.put("Aqua", Formatting.field_1075);
        linkedHashMap.put("Gray", Formatting.field_1080);
        return Collections.unmodifiableMap(linkedHashMap);
    }

    private static String[] A() {
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("Keep");
        arrayList.addAll(o.keySet());
        return (String[])arrayList.toArray(String[]::new);
    }

    private static Map<String, String> d(String ... stringArray) {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        for (int i = 0; i < stringArray.length; i += 2) {
            linkedHashMap.put(stringArray[i], stringArray[i + 1]);
        }
        return Collections.unmodifiableMap(linkedHashMap);
    }

    static {
        o = FakeRank.p();
        T = (String[])o.keySet().toArray(String[]::new);
        z = Arrays.copyOf(T, 14);
        R = FakeRank.d("VIP", "VIP", "VIP Plus", "VIP+", "MVP", "MVP", "MVP Plus", "MVP+", "MVP Plus Plus", "MVP++", "YouTube", "YOUTUBE", "Pig", "PIG+++", "Helper", "HELPER", "Mod", "MOD", "GM", "GM", "Admin", "ADMIN", "Owner", "OWNER", "Mojang", "MOJANG", "Events", "EVENTS", "MCP", "MCP");
        W = FakeRank.d("Media", "Media", "Staff", "Staff", "Donut Plus", "Donut+");
        RANK_FONT = Identifier.of((String)"blacklist-client", (String)"rank");
    }

    private static final class Labeled
    extends ModeSetting {
        private final Map<String, String> m;

        Labeled(String string, String string2, String string3, Map<String, String> map) {
            super(string, string2, string3, (String[])map.keySet().toArray(String[]::new));
            this.m = map;
        }

        @Override
        public String getModeLabel(String string) {
            return this.m.getOrDefault(string, string);
        }
    }
}


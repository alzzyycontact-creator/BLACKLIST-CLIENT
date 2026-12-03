/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class e {
    public static final List<m> lV = List.of(new m(com.blacklist.loader.features.automation.e.l.F, List.of("duel queue", "rtp queue", "rtpqueue", "opponent", "1v1", " duel", "party"), List.of(), List.of()), e.w(com.blacklist.loader.features.automation.e.l.P, List.of("before your next message", "do not repeat the same", "don't repeat the same", "sending messages too fast", "sending commands too fast", "please slow down your chat", "you are being rate limited")), e.w(com.blacklist.loader.features.automation.e.l.d, List.of("unknown command", "this command does not exist", "unknown or incomplete command", "no permission", "don't have permission", "do not have permission")), e.w(com.blacklist.loader.features.automation.e.l.K, List.of("already rtping", "already rtp'ing", "already teleporting", "already being teleported")), e.w(com.blacklist.loader.features.automation.e.l.O, List.of("area in maintenance", "in maintenance", "servers are updating", "server is restarting")), new m(com.blacklist.loader.features.automation.e.l.p, List.of("unsafe", "no safe location", "could not find a safe", "couldn't find a safe"), List.of(List.of("teleport", "tp", "location", "rtp")), List.of()), e.w(com.blacklist.loader.features.automation.e.l.r, List.of("in combat", "combat tag", "combat-tag", "combat logged", "while fighting")), new m(com.blacklist.loader.features.automation.e.l.v, List.of("cannot do this on this area", "can't do this on this area", "cannot do this in this area", "can't do this in this area", "this area is protected", "you cannot break this", "you can't break this", "you cannot break blocks", "you can't break blocks", "not allowed to break", "cannot break blocks here", "you cannot build here", "you can't build here", "can't break that block here", "cannot break that block here"), List.of(), List.of("without")), e.w(com.blacklist.loader.features.automation.e.l.u, List.of("finding random location", "finding a random location", "finding a safe location", "searching for a safe", "searching for a location", "looking for a safe", "finding a location")), e.w(com.blacklist.loader.features.automation.e.l.L, List.of("teleported to a random location", "you have been teleported", "teleported you to", "you were teleported", "you teleported", "teleported randomly")), new m(com.blacklist.loader.features.automation.e.l.a, List.of("cancelled", "canceled", "you moved"), List.of(List.of("teleport", "rtp", "moved")), List.of("request")), new m(com.blacklist.loader.features.automation.e.l.Q, List.of("teleporting in", "teleport in", "teleportation in", "teleportation will commence", "will be teleported in", "don't move", "do not move", "stand still"), List.of(), List.of("request", "cancel")), new m(com.blacklist.loader.features.automation.e.l.j, List.of("cooldown", "cool down", "please wait", "you must wait", "wait before", "try again in", "too fast", "slow down", "you need to wait", "can use this again", "can rtp again"), List.of(), List.of("refreshing")));
    private static final Pattern B = Pattern.compile("(?<![0-9])(\\d{1,2}):(\\d{2})(?![0-9])");
    private static final Pattern u = Pattern.compile("(\\d{1,5})\\s*(hours|hour|hrs|hr|h|minutes|minute|mins|min|m|seconds|second|secs|sec|s)(?![a-z])");
    private static final Pattern r = Pattern.compile("\u00a7.");
    private static final Pattern G = Pattern.compile("^(\\[[^\\]]{0,24}\\]\\s*)*<[^>]{1,40}>\\s");
    private static final Pattern p = Pattern.compile("^(?:\\[[^\\]]{0,32}\\]\\s*|[^\\w\\s.]{1,3}\\s*)*([.\\w]{2,17})\\s*(?:\u25b7|\u00bb|>>|\u27a5|\u2192|:)\\s");
    private static final String S = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21\u028f\u1d22";
    private static final String E = "abcdefghijklmnopqrstuvwyz";

    private static m w(l l5, List<String> list) {
        return new m(l5, list, List.of(), List.of());
    }

    public static d K(String string, Predicate<String> predicate) {
        long l5;
        if (string == null || string.isBlank() || string.length() > 240) {
            return d.n;
        }
        String string2 = e.n(string);
        if (string2.isEmpty() || string2.startsWith("blacklist ") || e.D(string2, predicate)) {
            return d.n;
        }
        for (m m10 : lV) {
            if (!m10.V(string2)) continue;
            if (m10.M() == com.blacklist.loader.features.automation.e.l.j) {
                return new d(com.blacklist.loader.features.automation.e.l.j, e.l(string2));
            }
            return new d(m10.M(), -1L);
        }
        if (string2.matches(".*\\b(wait|again in)\\b.*") && (l5 = e.l(string2)) >= 0L) {
            return new d(com.blacklist.loader.features.automation.e.l.j, l5);
        }
        return d.n;
    }

    public static boolean D(String string, Predicate<String> predicate) {
        if (G.matcher(string).find()) {
            return true;
        }
        if (predicate == null) {
            return false;
        }
        Matcher matcher = p.matcher(string);
        return matcher.find() && predicate.test(matcher.group(1));
    }

    public static String n(String string) {
        String string2 = r.matcher(string).replaceAll("").replace('\u2019', '\'').trim().toLowerCase(Locale.ROOT);
        StringBuilder stringBuilder = new StringBuilder(string2.length());
        for (int i2 = 0; i2 < string2.length(); ++i2) {
            char c2 = string2.charAt(i2);
            int n2 = S.indexOf(c2);
            stringBuilder.append(n2 >= 0 ? E.charAt(n2) : c2);
        }
        return stringBuilder.toString();
    }

    public static long l(String string) {
        long l5;
        if (string == null) {
            return -1L;
        }
        Matcher matcher = B.matcher(string);
        if (matcher.find()) {
            l5 = Long.parseLong(matcher.group(1));
            long l9 = Long.parseLong(matcher.group(2));
            if (l9 < 60L) {
                return (l5 * 60L + l9) * 1000L;
            }
        }
        l5 = 0L;
        boolean bl = false;
        Matcher matcher2 = u.matcher(string);
        while (matcher2.find()) {
            long l10 = Long.parseLong(matcher2.group(1));
            String string2 = matcher2.group(2);
            l5 += string2.startsWith("h") ? l10 * 3600000L : (string2.startsWith("m") ? l10 * 60000L : l10 * 1000L);
            bl = true;
        }
        return bl ? l5 : -1L;
    }

    private e() {
    }

    public static final class m {
        private final l q;
        private final List<String> p;
        private final List<List<String>> S;
        private final List<String> U;

        public m(l l5, List<String> list, List<List<String>> list2, List<String> list3) {
            this.q = l5;
            this.p = list;
            this.S = list2;
            this.U = list3;
        }

        public boolean V(String string) {
            if (this.p.stream().noneMatch(string::contains)) {
                return false;
            }
            for (List<String> list : this.S) {
                if (!list.stream().noneMatch(string::contains)) continue;
                return false;
            }
            return this.U.stream().noneMatch(string::contains);
        }




        public l M() {
            return this.q;
        }

        public List<String> Q() {
            return this.p;
        }

        public List<List<String>> c() {
            return this.S;
        }

        public List<String> U() {
            return this.U;
        }
    }

    public static enum l {

        F,
        u,
        K,
        L,
        Q,
        a,
        p,
        O,
        j,
        P,
        r,
        d,
        v;

    }

    public static final class d {
        private final l c;
        private final long Q;
        public static final d n = new d(com.blacklist.loader.features.automation.e.l.F, -1L);

        public d(l l5, long l9) {
            this.c = l5;
            this.Q = l9;
        }




        public l u() {
            return this.c;
        }

        public long K() {
            return this.Q;
        }
    }
}


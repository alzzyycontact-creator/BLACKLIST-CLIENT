/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.gui.SkyControls;
import com.blacklist.module.Module;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ModuleSearch {
    private ModuleSearch() {
    }

    private static String N(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        string.toLowerCase(Locale.ROOT).codePoints().filter(Character::isLetterOrDigit).forEach(stringBuilder::appendCodePoint);
        return stringBuilder.toString();
    }

    private static String C(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = true;
        for (int n : string.codePoints().toArray()) {
            if (!Character.isLetterOrDigit(n)) {
                bl = true;
                continue;
            }
            if (bl || Character.isUpperCase(n)) {
                stringBuilder.appendCodePoint(Character.toLowerCase(n));
            }
            bl = false;
        }
        return stringBuilder.toString();
    }

    public static int rank(Module module, String string) {
        if (module instanceof SkyControls) {
            return Math.min(ModuleSearch.B("Sky Shader", string), Math.min(ModuleSearch.B("CustomSky", string), ModuleSearch.B("Sky", string)));
        }
        int n = Math.min(ModuleSearch.B(module.getDisplayName(), string), ModuleSearch.B(module.getName(), string));
        for (String string2 : module.getSearchAliases()) {
            n = Math.min(n, ModuleSearch.B(string2, string));
        }
        return n;
    }

    private static int B(String string, String string2) {
        String string3 = ModuleSearch.N(string2);
        String string4 = ModuleSearch.N(string);
        if (string3.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        if (string4.startsWith(string3)) {
            return 0;
        }
        if (string3.length() >= 2 && ModuleSearch.C(string).equals(string3)) {
            return 2;
        }
        if (string4.contains(string3)) {
            return 3;
        }
        if (string3.length() < 3 || string3.length() > 64) {
            return Integer.MAX_VALUE;
        }
        int n = string3.length() >= 7 ? 2 : 1;
        int n2 = n + 1;
        for (int i = Math.max(1, string3.length() - n); i <= Math.min(string4.length(), string3.length() + n); ++i) {
            n2 = Math.min(n2, ModuleSearch.O(string3, string4.substring(0, i)));
        }
        return n2 <= n ? 10 + n2 : Integer.MAX_VALUE;
    }

    private static int O(String string, String string2) {
        int n;
        int[][] nArray = new int[string.length() + 1][string2.length() + 1];
        for (n = 0; n <= string.length(); ++n) {
            nArray[n][0] = n;
        }
        for (n = 0; n <= string2.length(); ++n) {
            nArray[0][n] = n;
        }
        for (n = 1; n <= string.length(); ++n) {
            for (int i = 1; i <= string2.length(); ++i) {
                nArray[n][i] = Math.min(Math.min(nArray[n - 1][i] + 1, nArray[n][i - 1] + 1), nArray[n - 1][i - 1] + (string.charAt(n - 1) == string2.charAt(i - 1) ? 0 : 1));
                if (n <= 1 || i <= 1 || string.charAt(n - 1) != string2.charAt(i - 2) || string.charAt(n - 2) != string2.charAt(i - 1)) continue;
                nArray[n][i] = Math.min(nArray[n][i], nArray[n - 2][i - 2] + 1);
            }
        }
        return nArray[string.length()][string2.length()];
    }

    public static List<String> suggestions(List<Module> list, String string) {
        if (string.isBlank() || list.stream().anyMatch(module -> module.getDisplayName().equalsIgnoreCase(string.trim()))) {
            return List.of();
        }
        record Match(Module module, int rank) {
        }
        return list.stream().map(module -> new Match((Module)module, ModuleSearch.rank(module, string))).filter(match -> match.rank() != Integer.MAX_VALUE).sorted(Comparator.comparingInt(Match::rank).thenComparing(match -> match.module().getDisplayName(), String.CASE_INSENSITIVE_ORDER).thenComparing(match -> match.module().getName())).map(match -> match.module().getDisplayName()).distinct().limit(6L).toList();
    }
}


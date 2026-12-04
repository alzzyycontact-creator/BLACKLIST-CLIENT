/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.terminal;

import com.blacklist.terminal.TerminalLine;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Fastfetch {
    public static final int LOGO_ROWS = 15;
    public static final int LOGO_WIDTH = 30;
    public static final int GAP = 3;
    private static final int[] t = new int[]{-14144460, -2069387, -6765703, -1720197, -10375185, -3770147, -11094334, -5524801, -10722448, -34171, -4855664, -997772, -8207105, -2188304, -8399136, -1};
    private static final String[][] K = new String[][]{{"OS", "BlacklistOS (Arch btw) x86_64"}, {"Host", "DonutSMP Gaming Chair"}, {"Kernel", "Linux 6.17-bl1"}, {"Uptime", "69 days, 4 hours, 20 mins"}, {"Packages", "1337 (pacman), 1 (blacklist)"}, {"Shell", "bash (i use arch btw)"}, {"Display", "grass not detected"}, {"WM", "Hyprland (riced at 3 am)"}, {"Terminal", "Blacklist Linux Terminal"}, {"CPU", "Blacklist Core i9 (16) @ 420 GHz"}, {"GPU", "Totem Pop RTX 9090 Ti"}, {"Memory", "63.9 GiB / 64 GiB (Chams)"}, {"Disk (/)", "2 TiB of maparts"}, {"Ping", "0 ms (trust)"}, {"K/D", "420.69"}, {"Locale", "en_BLACKLIST.UTF-8"}};

    private Fastfetch() {
    }

    public static List<String> logo() {
        int n = 15;
        ArrayList<String> arrayList = new ArrayList<String>(15);
        for (int i = 0; i < 15; ++i) {
            int n2;
            int n3 = n - 1 - i;
            int n4 = n + i;
            char[] cArray = new char[n4 + 1];
            Arrays.fill(cArray, ' ');
            for (n2 = n3 + 1; n2 < n4; ++n2) {
                cArray[n2] = 43;
            }
            cArray[n3] = 47;
            cArray[n4] = 92;
            if (i >= 4 && i <= 8) {
                char n5 = cArray[7 + i] = i < 8 ? '\\' : '.';
            }
            if (i == 10) {
                for (n2 = n - 2; n2 < n + 2; ++n2) {
                    cArray[n2] = 45;
                }
                cArray[n - 3] = 46;
                cArray[n + 2] = 46;
            }
            int n6 = n2 = i >= 11 ? i - 8 : 0;
            if (n2 > 0) {
                for (int j = n - n2; j < n + n2; ++j) {
                    cArray[j] = 32;
                }
                cArray[n - n2 - 1] = 47;
                cArray[n + n2] = 92;
            }
            arrayList.add(new String(cArray));
        }
        return arrayList;
    }

    public static List<TerminalLine> summary(String string, String string2) {
        ArrayList<TerminalLine> arrayList = new ArrayList<TerminalLine>();
        arrayList.add(new TerminalLine().add(string, 1).add("@", -2893858).add(string2, 1));
        arrayList.add(TerminalLine.of("-".repeat(string.length() + 1 + string2.length()), -2893858));
        for (String[] stringArray : K) {
            arrayList.add(new TerminalLine().add(stringArray[0], 1).add(": " + stringArray[1], -2893858));
        }
        arrayList.add(TerminalLine.blank());
        arrayList.add(Fastfetch.V(0));
        arrayList.add(Fastfetch.V(8));
        return arrayList;
    }

    public static List<TerminalLine> output(String string, String string2) {
        List<String> list = Fastfetch.logo();
        List<TerminalLine> list2 = Fastfetch.summary(string, string2);
        ArrayList<TerminalLine> arrayList = new ArrayList<TerminalLine>();
        for (int i = 0; i < Math.max(list.size(), list2.size()); ++i) {
            TerminalLine terminalLine = new TerminalLine();
            if (i < list.size()) {
                terminalLine.add(list.get(i), 1);
            }
            if (i < list2.size()) {
                terminalLine.pad(33, -2893858).append(list2.get(i));
            }
            arrayList.add(terminalLine);
        }
        arrayList.add(TerminalLine.blank());
        return arrayList;
    }

    private static TerminalLine V(int n) {
        TerminalLine terminalLine = new TerminalLine();
        for (int i = n; i < n + 8; ++i) {
            terminalLine.add("   ", -2893858, t[i]);
        }
        return terminalLine;
    }
}


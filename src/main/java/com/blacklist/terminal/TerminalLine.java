/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.terminal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TerminalLine {
    private final StringBuilder c = new StringBuilder();
    private int[] a = new int[16];
    private int[] F = new int[16];

    public static TerminalLine of(String string, int n) {
        return new TerminalLine().add(string, n);
    }

    public static TerminalLine blank() {
        return new TerminalLine();
    }

    public TerminalLine add(String string, int n) {
        return this.add(string, n, 0);
    }

    public TerminalLine add(String string, int n, int n2) {
        if (string == null) {
            return this;
        }
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '\t') {
                do {
                    this.g(' ', n, n2);
                } while (this.c.length() % 8 != 0);
                continue;
            }
            if (c < ' ' || c == '\u007f') continue;
            this.g(c, n, n2);
        }
        return this;
    }

    public TerminalLine append(TerminalLine terminalLine) {
        for (int i = 0; i < terminalLine.length(); ++i) {
            this.g(terminalLine.charAt(i), terminalLine.fg(i), terminalLine.bg(i));
        }
        return this;
    }

    public TerminalLine pad(int n, int n2) {
        while (this.c.length() < n) {
            this.g(' ', n2, 0);
        }
        return this;
    }

    public TerminalLine copy() {
        return new TerminalLine().append(this);
    }

    private void g(char c, int n, int n2) {
        int n3 = this.c.length();
        if (n3 == this.a.length) {
            this.a = Arrays.copyOf(this.a, n3 * 2);
            this.F = Arrays.copyOf(this.F, n3 * 2);
        }
        this.c.append(c);
        this.a[n3] = n;
        this.F[n3] = n2;
    }

    public int length() {
        return this.c.length();
    }

    public char charAt(int n) {
        return this.c.charAt(n);
    }

    public int fg(int n) {
        return this.a[n];
    }

    public int bg(int n) {
        return this.F[n];
    }

    public String text() {
        return this.c.toString();
    }

    public int rows(int n) {
        return Math.max(1, (this.length() + n - 1) / n);
    }

    public List<TerminalLine> wrap(int n) {
        ArrayList<TerminalLine> arrayList = new ArrayList<TerminalLine>(this.rows(n));
        if (this.length() <= n) {
            arrayList.add(this);
            return arrayList;
        }
        for (int i = 0; i < this.length(); i += n) {
            TerminalLine terminalLine = new TerminalLine();
            for (int j = i; j < Math.min(this.length(), i + n); ++j) {
                terminalLine.g(this.c.charAt(j), this.a[j], this.F[j]);
            }
            arrayList.add(terminalLine);
        }
        return arrayList;
    }

    public String toString() {
        return this.c.toString();
    }
}


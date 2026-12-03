/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.terminal;

import com.blacklist.terminal.ConsoleGlyphs;
import com.blacklist.terminal.TerminalLine;
import com.blacklist.terminal.TerminalSession;
import java.util.List;

public final class TerminalCanvas {
    public static final int SCALE = 2;
    public static final int TEXELS_PER_UNIT = 4;
    public static final int CELL = 8;
    public static final int LINE = 18;
    public static final int PAD = 8;
    public static final int TITLE = 20;
    public static final int RADIUS = 10;
    public static final int BACKGROUND = -15855338;
    public static final int TITLE_RULE = -14999769;
    public static final int WIDTH = 1248;
    public static final int HEIGHT = 1008;
    private final int[][] w;
    private final int[] E;
    private final int[] j;
    private final int[] J = new int[1257984];

    public TerminalCanvas() {
        TerminalCanvas.x(this.J);
        int n = TerminalCanvas.levels(1248, 1008);
        this.w = new int[n][];
        this.E = new int[n];
        this.j = new int[n];
        for (int i = 0; i < n; ++i) {
            this.E[i] = 1248 >> i;
            this.j[i] = 1008 >> i;
            this.w[i] = new int[this.E[i] * this.j[i]];
        }
    }

    public static int levels(int n, int n2) {
        return 32 - Integer.numberOfLeadingZeros(Math.max(1, Math.min(n, n2)));
    }

    public int levelCount() {
        return this.w.length;
    }

    public int width(int n) {
        return this.E[n];
    }

    public int height(int n) {
        return this.j[n];
    }

    public int[] texels(int n) {
        return this.w[n];
    }

    public static int cellX(int n) {
        return 2 * (8 + n * 8);
    }

    public static int rowTop(int n) {
        return 2 * (28 + n * 18) - 2;
    }

    public void paint(TerminalSession.Frame frame, String string, String string2, int n, ConsoleGlyphs consoleGlyphs) {
        int n2;
        int n3;
        int[] nArray = this.w[0];
        System.arraycopy(this.J, 0, nArray, 0, nArray.length);
        for (n3 = 20; n3 < 1228; ++n3) {
            for (int i = 38; i < 40; ++i) {
                nArray[i * 1248 + n3] = -14999769;
            }
        }
        n3 = 4;
        TerminalCanvas.i(nArray, consoleGlyphs, TerminalLine.of(string, -8616812), (1248 - string.length() * 8 * 2) / 2, n3, n);
        if (string2 != null) {
            TerminalCanvas.i(nArray, consoleGlyphs, TerminalLine.of(string2, -8616812), 1232 - string2.length() * 8 * 2, n3, n);
        }
        List<TerminalLine> list = frame.rows();
        for (n2 = 0; n2 < list.size(); ++n2) {
            TerminalLine terminalLine = list.get(n2);
            int n4 = TerminalCanvas.rowTop(n2);
            for (int i = 0; i < Math.min(terminalLine.length(), 76); ++i) {
                if (terminalLine.bg(i) >>> 24 == 0) continue;
                TerminalCanvas.M(nArray, TerminalCanvas.cellX(i), n4, 16, 36, terminalLine.bg(i));
            }
            TerminalCanvas.i(nArray, consoleGlyphs, terminalLine, TerminalCanvas.cellX(0), n4 + 2, n);
        }
        for (n2 = 1; n2 < this.w.length; ++n2) {
            TerminalCanvas.half(this.w[n2 - 1], this.E[n2 - 1], this.j[n2 - 1], this.w[n2], this.E[n2], this.j[n2]);
        }
    }

    private static void x(int[] nArray) {
        double d = 20.0;
        for (int i = 0; i < 1008; ++i) {
            double d2 = (double)i + 0.5;
            double d3 = d2 < d ? d - d2 : (d2 > 1008.0 - d ? d2 - (1008.0 - d) : 0.0);
            for (int j = 0; j < 1248; ++j) {
                double d4 = (double)j + 0.5;
                double d5 = d4 < d ? d - d4 : (d4 > 1248.0 - d ? d4 - (1248.0 - d) : 0.0);
                double d6 = d5 == 0.0 && d3 == 0.0 ? 1.0 : Math.clamp(d - Math.hypot(d5, d3) + 0.5, 0.0, 1.0);
                nArray[i * 1248 + j] = (int)Math.round(d6 * 255.0) << 24 | 0xE1116;
            }
        }
    }

    private static void M(int[] nArray, int n, int n2, int n3, int n4, int n5) {
        for (int i = Math.max(0, n2); i < Math.min(1008, n2 + n4); ++i) {
            for (int j = Math.max(0, n); j < Math.min(1248, n + n3); ++j) {
                nArray[i * 1248 + j] = n5;
            }
        }
    }

    private static void i(int[] nArray, ConsoleGlyphs consoleGlyphs, TerminalLine terminalLine, int n, int n2, int n3) {
        for (int i = 0; i < terminalLine.length(); ++i) {
            char c = terminalLine.charAt(i);
            if (c == ' ') continue;
            if (!consoleGlyphs.has(c)) {
                c = '?';
            }
            int n4 = terminalLine.fg(i) == 1 ? n3 | 0xFF000000 : terminalLine.fg(i);
            int n5 = n + i * 8 * 2;
            for (int j = 0; j < 16; ++j) {
                for (int k = 0; k < 8; ++k) {
                    if (!consoleGlyphs.pixel(c, k, j)) continue;
                    TerminalCanvas.M(nArray, n5 + k * 2, n2 + j * 2, 2, 2, n4);
                }
            }
        }
    }

    static void half(int[] nArray, int n, int n2, int[] nArray2, int n3, int n4) {
        for (int i = 0; i < n4; ++i) {
            for (int j = 0; j < n3; ++j) {
                int n5;
                int n6;
                int n7;
                long l = 0L;
                long l2 = 0L;
                long l3 = 0L;
                long l4 = 0L;
                long l5 = 0L;
                long l6 = 0L;
                long l7 = 0L;
                for (n7 = 0; n7 < 2; ++n7) {
                    for (n6 = 0; n6 < 2; ++n6) {
                        n5 = nArray[Math.min(n2 - 1, i * 2 + n7) * n + Math.min(n - 1, j * 2 + n6)];
                        int n8 = n5 >>> 24;
                        int n9 = n5 >> 16 & 0xFF;
                        int n10 = n5 >> 8 & 0xFF;
                        int n11 = n5 & 0xFF;
                        l += (long)n8;
                        l2 += (long)n9 * (long)n8;
                        l3 += (long)n10 * (long)n8;
                        l4 += (long)n11 * (long)n8;
                        l5 += (long)n9;
                        l6 += (long)n10;
                        l7 += (long)n11;
                    }
                }
                n7 = (int)(l == 0L ? (l5 + 2L) / 4L : (l2 + l / 2L) / l);
                n6 = (int)(l == 0L ? (l6 + 2L) / 4L : (l3 + l / 2L) / l);
                n5 = (int)(l == 0L ? (l7 + 2L) / 4L : (l4 + l / 2L) / l);
                nArray2[i * n3 + j] = (int)((l + 2L) / 4L) << 24 | n7 << 16 | n6 << 8 | n5;
            }
        }
    }
}


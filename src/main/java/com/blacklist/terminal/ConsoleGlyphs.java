/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.terminal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class ConsoleGlyphs {
    public static final int WIDTH = 8;
    public static final int HEIGHT = 16;
    public static final int FIRST = 32;
    public static final int LAST = 126;
    private final byte[][] t = new byte[95][];

    private ConsoleGlyphs() {
    }

    public static ConsoleGlyphs fromZip(InputStream inputStream) throws IOException {
        ZipInputStream zipInputStream = new ZipInputStream(inputStream);
        ZipEntry zipEntry = zipInputStream.getNextEntry();
        while (zipEntry != null) {
            if (!zipEntry.isDirectory() && zipEntry.getName().endsWith(".hex")) {
                return ConsoleGlyphs.fromHex(zipInputStream);
            }
            zipEntry = zipInputStream.getNextEntry();
        }
        throw new IOException("No .hex file in the Unifont archive");
    }

    public static ConsoleGlyphs fromHex(InputStream inputStream) throws IOException {
        String string;
        ConsoleGlyphs consoleGlyphs = new ConsoleGlyphs();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.US_ASCII));
        while ((string = bufferedReader.readLine()) != null) {
            int n;
            int n2 = string.indexOf(58);
            if (n2 <= 0 || n2 > 6) continue;
            try {
                n = Integer.parseInt(string, 0, n2, 16);
            }
            catch (NumberFormatException numberFormatException) {
                continue;
            }
            if (n > 126) break;
            String string2 = string.substring(n2 + 1).strip();
            if (n < 32 || string2.length() != 32) continue;
            byte[] byArray = new byte[16];
            try {
                for (int i = 0; i < 16; ++i) {
                    byArray[i] = (byte)Integer.parseInt(string2, i * 2, i * 2 + 2, 16);
                }
            }
            catch (NumberFormatException numberFormatException) {
                continue;
            }
            consoleGlyphs.t[n - 32] = byArray;
        }
        if (!(consoleGlyphs.has('A') && consoleGlyphs.has('a') && consoleGlyphs.has('0'))) {
            throw new IOException("Unifont archive lacks ASCII glyphs");
        }
        return consoleGlyphs;
    }

    public boolean has(char c) {
        return c >= ' ' && c <= '~' && this.t[c - 32] != null;
    }

    public boolean pixel(char c, int n, int n2) {
        if (!this.has(c)) {
            return false;
        }
        return (this.t[c - 32][n2] & 128 >>> n) != 0;
    }
}


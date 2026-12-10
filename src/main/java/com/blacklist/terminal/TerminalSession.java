/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.terminal;

import com.blacklist.terminal.Fastfetch;
import com.blacklist.terminal.TerminalLine;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class TerminalSession {
    public static final int COLUMNS = 76;
    public static final int ROWS = 26;
    public static final int SCROLLBACK = 300;
    public static final int MAX_INPUT = 200;
    public static final int ACCENT = 1;
    public static final int FG = -2893858;
    public static final int DIM = -8616812;
    private final ArrayDeque<TerminalLine> x = new ArrayDeque();
    private final StringBuilder g = new StringBuilder();
    private String S = "blacklist";
    private String V = "blacklist";
    private String d = "";
    private int a;
    private int t;
    private Frame O;
    private int v = -1;

    public void identity(String string, String string2) {
        String string3 = TerminalSession.name(string, "blacklist");
        String string4 = TerminalSession.name(string2, "blacklist");
        if (string3.equals(this.S) && string4.equals(this.V)) {
            return;
        }
        this.S = string3;
        this.V = string4;
        ++this.t;
    }

    public static String name(String string, String string2) {
        if (string == null) {
            return string2;
        }
        StringBuilder stringBuilder = new StringBuilder();
        string.strip().toLowerCase(Locale.ROOT).codePoints().filter(n -> n < 128 && (Character.isLetterOrDigit(n) || n == 46 || n == 45 || n == 95)).limit(24L).forEach(stringBuilder::appendCodePoint);
        return stringBuilder.isEmpty() ? string2 : stringBuilder.toString();
    }

    public String user() {
        return this.S;
    }

    public String host() {
        return this.V;
    }

    public void reset() {
        this.x.clear();
        this.g.setLength(0);
        this.a = 0;
        ++this.t;
    }

    public TerminalLine prompt() {
        return new TerminalLine().add("[", -2893858).add(this.S + "@" + this.V, 1).add(" ~]$ ", -2893858);
    }

    public void type(String string) {
        if (string == null) {
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        string.codePoints().filter(n -> n >= 32 && n < 65536 && n != 127 && !Character.isISOControl(n) && !Character.isSurrogate((char)n)).forEach(stringBuilder::appendCodePoint);
        int n2 = 200 - this.g.length();
        if (stringBuilder.isEmpty() || n2 <= 0) {
            return;
        }
        String string2 = stringBuilder.length() > n2 ? stringBuilder.substring(0, n2) : stringBuilder.toString();
        this.g.insert(this.a, string2);
        this.a += string2.length();
        ++this.t;
    }

    public void backspace() {
        if (this.a > 0) {
            this.g.deleteCharAt(--this.a);
            ++this.t;
        }
    }

    public void delete() {
        if (this.a < this.g.length()) {
            this.g.deleteCharAt(this.a);
            ++this.t;
        }
    }

    public void left() {
        if (this.a > 0) {
            --this.a;
            ++this.t;
        }
    }

    public void right() {
        if (this.a < this.g.length()) {
            ++this.a;
            ++this.t;
        }
    }

    public void home() {
        this.a = 0;
        ++this.t;
    }

    public void end() {
        this.a = this.g.length();
        ++this.t;
    }

    public void recall() {
        if (this.d.isEmpty()) {
            return;
        }
        this.g.setLength(0);
        this.g.append(this.d);
        this.a = this.g.length();
        ++this.t;
    }

    public void cancel() {
        this.P(this.prompt().add(this.g.toString(), -2893858).add("^C", -2893858));
        this.g.setLength(0);
        this.a = 0;
    }

    public void clearLine() {
        this.g.delete(0, this.a);
        this.a = 0;
        ++this.t;
    }

    public void clearScreen() {
        this.x.clear();
        ++this.t;
    }

    public void enter() {
        String string = this.g.toString();
        this.P(this.prompt().add(string, -2893858));
        this.g.setLength(0);
        this.a = 0;
        String string2 = string.strip();
        if (string2.isEmpty()) {
            return;
        }
        this.d = string2;
        String string3 = string2.split("\\s+", 2)[0];
        if (string3.equals("fastfetch")) {
            for (TerminalLine terminalLine : Fastfetch.output(this.S, this.V)) {
                this.P(terminalLine);
            }
        } else {
            String string4 = string3.length() > 40 ? string3.substring(0, 40) : string3;
            this.P(TerminalLine.of("bash: " + string4 + ": command not found", -2893858));
        }
    }

    public String input() {
        return this.g.toString();
    }

    public int cursor() {
        return this.a;
    }

    public Frame frame() {
        int n;
        int n2;
        if (this.O != null && this.v == this.t) {
            return this.O;
        }
        TerminalLine terminalLine = this.prompt();
        int n3 = terminalLine.length() + this.a;
        terminalLine.add(this.g.toString(), -2893858);
        List<TerminalLine> list = terminalLine.wrap(76);
        if (n3 / 76 >= list.size()) {
            list.add(TerminalLine.blank());
        }
        ArrayList<TerminalLine> arrayList = new ArrayList<TerminalLine>(26);
        int n4 = 26 - list.size();
        Iterator<TerminalLine> iterator = this.x.descendingIterator();
        ArrayList<TerminalLine> arrayList2 = new ArrayList<TerminalLine>();
        while (n4 > 0 && iterator.hasNext()) {
            List<TerminalLine> list2 = iterator.next().wrap(76);
            for (n2 = list2.size() - 1; n2 >= 0 && n4 > 0; --n2, --n4) {
                arrayList2.add(list2.get(n2));
            }
        }
        for (n = arrayList2.size() - 1; n >= 0; --n) {
            arrayList.add((TerminalLine)arrayList2.get(n));
        }
        n = Math.max(0, list.size() - 26);
        n2 = arrayList.size() + n3 / 76 - n;
        for (int i = n; i < list.size(); ++i) {
            arrayList.add(list.get(i));
        }
        this.O = new Frame(List.copyOf(arrayList), n2, n3 % 76);
        this.v = this.t;
        return this.O;
    }

    private void P(TerminalLine terminalLine) {
        this.x.addLast(terminalLine);
        while (this.x.size() > 300) {
            this.x.removeFirst();
        }
        ++this.t;
    }

    public record Frame(List<TerminalLine> rows, int cursorRow, int cursorColumn) {
    }
}


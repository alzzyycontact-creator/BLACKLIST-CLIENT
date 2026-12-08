/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.TimedLyrics;
import java.util.ArrayList;
import java.util.List;

public final class LyricWords {
    static final double LETTER = 0.075;
    static final double GAP = 0.06;

    private LyricWords() {
    }

    public static List<Word> of(TimedLyrics.Cue cue, double d) {
        String string = cue.text().strip();
        if (string.isEmpty()) {
            return List.of();
        }
        String[] stringArray = string.split("\\s+");
        ArrayList<Word> arrayList = new ArrayList<Word>(stringArray.length);
        if (cue.words().size() == stringArray.length) {
            for (int i = 0; i < stringArray.length; ++i) {
                arrayList.add(new Word(stringArray[i], cue.words().get(i)));
            }
            return arrayList;
        }
        double d2 = 0.0;
        for (String string2 : stringArray) {
            d2 += (double)(string2.codePointCount(0, string2.length()) + 1);
        }
        double d3 = Math.max(0.2, d - cue.seconds());
        double d4 = Math.min(d3 * 0.92, Math.max(0.35, d2 * 0.075 + (double)stringArray.length * 0.06));
        double d5 = 0.0;
        for (String string3 : stringArray) {
            arrayList.add(new Word(string3, cue.seconds() + d4 * d5 / d2));
            d5 += (double)(string3.codePointCount(0, string3.length()) + 1);
        }
        return arrayList;
    }

    public static int indexAt(List<Word> list, double d) {
        int n = 0;
        for (int i = 0; i < list.size(); ++i) {
            if (!(list.get(i).start() <= d)) continue;
            n = i;
        }
        return list.isEmpty() ? -1 : n;
    }

    public record Word(String text, double start) {
    }
}


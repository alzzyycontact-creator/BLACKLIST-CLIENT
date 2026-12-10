/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimedLyrics {
    private static final Pattern W = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern q = Pattern.compile("<(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?>");
    private static final Pattern Z = Pattern.compile("(?im)^\\[offset:([+-]?\\d+)]\\s*$");
    private final List<Cue> B;

    private TimedLyrics(List<Cue> list) {
        this.B = List.copyOf(list);
    }

    public List<Cue> cues() {
        return this.B;
    }

    public static TimedLyrics parse(String string) {
        Object object = null;
        if (string == null || string.length() > 262144) {
            throw new IllegalArgumentException("Invalid timed lyrics size");
        }
        double d = 0.0;
        Matcher matcher = Z.matcher(string);
        if (matcher.find()) {
            d = Math.clamp(Double.parseDouble(matcher.group(1)) / 1000.0, -60.0, 60.0);
        }
        ArrayList<Cue> arrayList = new ArrayList<Cue>();
        for (String object2 : string.split("\\R")) {
            object = W.matcher(object2);
            ArrayList<Double> arrayList2 = new ArrayList<Double>();
            int n = 0;
            while (((Matcher)object).find()) {
                if (Integer.parseInt(((Matcher)object).group(2)) >= 60) continue;
                double d2 = ((Matcher)object).group(3) == null ? 0.0 : Double.parseDouble("0." + ((Matcher)object).group(3));
                arrayList2.add((double)(Integer.parseInt(((Matcher)object).group(1)) * 60 + Integer.parseInt(((Matcher)object).group(2))) + d2);
                n = ((Matcher)object).end();
            }
            String string2 = object2.substring(n).replaceAll("<\\d{1,3}:\\d{2}(?:\\.\\d+)?>", "").replaceAll("[\\p{Cntrl}\u00a7]", "").strip();
            if (string2.codePointCount(0, string2.length()) > 240) {
                string2 = string2.substring(0, string2.offsetByCodePoints(0, 240));
            }
            List<Double> list = arrayList2.size() == 1 ? TimedLyrics.words(object2.substring(n), string2, d) : List.of();
            Iterator iterator = arrayList2.iterator();
            while (iterator.hasNext()) {
                double d3 = (Double)iterator.next();
                if (arrayList.size() >= 4096) {
                    throw new IllegalArgumentException("Too many timed lyric cues");
                }
                arrayList.add(new Cue(Math.max(0.0, d3 - d), string2, list));
            }
        }
        arrayList.sort(Comparator.comparingDouble(Cue::seconds));
        ArrayList arrayList3 = new ArrayList();
        for (Cue cue : arrayList) {
            if (!arrayList3.isEmpty() && ((Cue)arrayList3.getLast()).seconds == cue.seconds) {
                Cue cue2 = (Cue)arrayList3.removeLast();
                Object object2 = cue2.text.isEmpty() ? cue.text : (object = cue.text.isEmpty() ? cue2.text : cue2.text + " / " + cue.text);
                if (((String)object).codePointCount(0, ((String)object).length()) > 240) {
                    object = ((String)object).substring(0, ((String)object).offsetByCodePoints(0, 240));
                }
                arrayList3.add(new Cue(cue.seconds, (String)object));
                continue;
            }
            arrayList3.add(cue);
        }
        return new TimedLyrics(arrayList3);
    }

    static List<Double> words(String string, String string2, double d) {
        if (string2.isBlank() || string.indexOf(60) < 0) {
            return List.of();
        }
        ArrayList<Double> arrayList = new ArrayList<Double>();
        Matcher matcher = q.matcher(string);
        double d2 = Double.NaN;
        boolean bl = false;
        int n = 0;
        while (n < string.length()) {
            boolean bl2;
            if (string.charAt(n) == '<' && matcher.find(n) && matcher.start() == n) {
                if (Integer.parseInt(matcher.group(2)) >= 60) {
                    return List.of();
                }
                d2 = (double)(Integer.parseInt(matcher.group(1)) * 60 + Integer.parseInt(matcher.group(2))) + (matcher.group(3) == null ? 0.0 : Double.parseDouble("0." + matcher.group(3)));
                n = matcher.end();
                continue;
            }
            int n2 = string.codePointAt(n);
            boolean bl3 = bl2 = Character.isWhitespace(n2) || Character.isISOControl(n2) || n2 == 167;
            if (!bl2 && !bl) {
                if (Double.isNaN(d2) || arrayList.size() >= 256) {
                    return List.of();
                }
                arrayList.add(Math.max(0.0, d2 - d));
                d2 = Double.NaN;
            }
            bl = !bl2;
            n += Character.charCount(n2);
        }
        return arrayList.size() == string2.strip().split("\\s+").length ? arrayList : List.of();
    }

    public int indexAt(double d) {
        int n = 0;
        int n2 = this.B.size() - 1;
        int n3 = -1;
        while (n <= n2) {
            int n4 = n + n2 >>> 1;
            if (this.B.get((int)n4).seconds <= d) {
                n3 = n4;
                n = n4 + 1;
                continue;
            }
            n2 = n4 - 1;
        }
        return n3;
    }

    public String textAt(int n, double d) {
        if (n < 0 || n >= this.B.size()) {
            return "";
        }
        return d - this.B.get((int)n).seconds > 18.0 ? "" : this.B.get((int)n).text;
    }

    public record Cue(double seconds, String text, List<Double> words) {
        public Cue {
            words = List.copyOf(words);
        }

        public Cue(double d, String string) {
            this(d, string, List.of());
        }
    }
}


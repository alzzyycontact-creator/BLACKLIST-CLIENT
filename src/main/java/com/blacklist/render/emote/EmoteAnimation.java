/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.render.emote;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class EmoteAnimation {
    public static final int X = 0;
    public static final int Y = 1;
    public static final int Z = 2;
    public static final int PITCH = 3;
    public static final int YAW = 4;
    public static final int ROLL = 5;
    public static final int BEND = 6;
    public static final int SCALE = 7;
    public static final int SPREAD = 8;
    public static final int HOLD = 9;
    public static final int AXES = 10;
    public static final int VALUES = Part.values().length * 10;
    private static final String[] M = new String[]{"x", "y", "z", "pitch", "yaw", "roll", "bend", "scale", "spread", "hold"};
    private static final float[][] e = new float[][]{{0.0f, 0.0f, 0.0f}, {0.0f, 0.0f, 0.0f}, {-5.0f, 2.0f, 0.0f}, {5.0f, 2.0f, 0.0f}, {-1.9f, 12.0f, 0.1f}, {1.9f, 12.0f, 0.1f}, {0.0f, 0.0f, 0.0f}, {0.0f, 0.0f, 0.0f}, {0.0f, 0.0f, 0.0f}};
    public final String name;
    public final String author;
    public final int beginTick;
    public final int endTick;
    public final int stopTick;
    public final int returnTick;
    public final boolean loop;
    private final boolean s;
    private final Track[] u = new Track[VALUES];
    private final Set<String> O = new TreeSet<String>();

    private EmoteAnimation(String string, String string2, int n, int n2, int n3, boolean bl, int n4, boolean bl2) {
        this.name = string;
        this.author = string2;
        this.beginTick = n;
        this.endTick = n2;
        this.stopTick = n3;
        this.loop = bl;
        this.returnTick = n4;
        this.s = bl2;
    }

    public static EmoteAnimation parse(Reader reader, Loop loop) {
        int n;
        int n2;
        JsonObject jsonObject = JsonParser.parseReader((Reader)reader).getAsJsonObject();
        if (!jsonObject.has("emote")) {
            throw new IllegalArgumentException("Only Emotecraft JSON emotes are supported");
        }
        int n3 = n2 = jsonObject.has("version") ? jsonObject.get("version").getAsInt() : 1;
        if (n2 > 3) {
            throw new IllegalArgumentException("Unsupported emote version " + n2);
        }
        JsonObject jsonObject2 = jsonObject.getAsJsonObject("emote");
        int n4 = jsonObject2.has("beginTick") ? jsonObject2.get("beginTick").getAsInt() : 0;
        int n5 = jsonObject2.get("endTick").getAsInt();
        if (n5 <= 0) {
            throw new IllegalArgumentException("endTick must be positive");
        }
        boolean bl = jsonObject2.has("isLoop") && jsonObject2.has("returnTick") && jsonObject2.get("isLoop").getAsBoolean();
        int n6 = bl ? jsonObject2.get("returnTick").getAsInt() : 0;
        int n7 = n = jsonObject2.has("stopTick") ? jsonObject2.get("stopTick").getAsInt() : n5;
        if (loop != null) {
            bl = true;
            n6 = loop.returnTick();
            n5 = loop.endTick();
            n = n5 + 1;
        }
        if (bl && (n6 < 0 || n6 > n5)) {
            throw new IllegalArgumentException("returnTick must be within 0..endTick");
        }
        boolean bl2 = !jsonObject2.has("degrees") || jsonObject2.get("degrees").getAsBoolean();
        boolean bl3 = jsonObject2.has("easeBeforeKeyframe") && jsonObject2.get("easeBeforeKeyframe").getAsBoolean();
        EmoteAnimation emoteAnimation = new EmoteAnimation(EmoteAnimation.d(jsonObject, "name"), EmoteAnimation.d(jsonObject, "author"), n4, n5, n, bl, n6, bl3);
        for (JsonElement jsonElement : jsonObject2.getAsJsonArray("moves")) {
            JsonObject jsonObject3 = jsonElement.getAsJsonObject();
            int n8 = jsonObject3.get("tick").getAsInt();
            Ease ease = Ease.parse(jsonObject3.has("easing") ? jsonObject3.get("easing").getAsString() : "linear");
            if (ease == null) {
                emoteAnimation.O.add("easing " + jsonObject3.get("easing").getAsString());
                ease = Ease.LINEAR;
            }
            int n9 = jsonObject3.has("turn") ? jsonObject3.get("turn").getAsInt() : 0;
            for (Map.Entry entry : jsonObject3.entrySet()) {
                if (!((JsonElement)entry.getValue()).isJsonObject()) continue;
                Part part = EmoteAnimation.k((String)entry.getKey(), n2);
                if (part == null) {
                    emoteAnimation.O.add((String)entry.getKey());
                    continue;
                }
                for (Map.Entry entry2 : ((JsonElement)entry.getValue()).getAsJsonObject().entrySet()) {
                    boolean bl4;
                    int n10 = Arrays.asList(M).indexOf(entry2.getKey());
                    if (n10 < 0 || n10 == 6 && !EmoteAnimation.limb(part) || n10 >= 7 && part != Part.PROP && (n10 != 7 || part != Part.TOOL)) {
                        emoteAnimation.O.add((String)entry.getKey() + "." + (String)entry2.getKey());
                        continue;
                    }
                    float f = ((JsonElement)entry2.getValue()).getAsFloat();
                    if (Float.isNaN(f)) {
                        throw new IllegalArgumentException("Keyframe value is NaN");
                    }
                    boolean bl5 = bl4 = n10 >= 3 && n10 <= 6 || n10 == 8;
                    if (bl4 && bl2) {
                        f *= (float)Math.PI / 180;
                    }
                    float f2 = bl4 && n9 != 0 ? f + (float)(Math.PI * 2 * (double)n9) : f;
                    emoteAnimation.W(part, n10).add(n8, f, f2, ease);
                }
            }
        }
        return emoteAnimation;
    }

    private static String d(JsonObject jsonObject, String string) {
        return jsonObject.has(string) && jsonObject.get(string).isJsonPrimitive() ? jsonObject.get(string).getAsString() : "";
    }

    private static Part k(String string, int n) {
        return switch (string) {
            case "head" -> Part.HEAD;
            case "torso" -> {
                if (n < 3) {
                    yield Part.BODY;
                }
                yield Part.TORSO;
            }
            case "body" -> Part.BODY;
            case "rightArm" -> Part.RIGHT_ARM;
            case "leftArm" -> Part.LEFT_ARM;
            case "rightLeg" -> Part.RIGHT_LEG;
            case "leftLeg" -> Part.LEFT_LEG;
            case "prop" -> Part.PROP;
            case "tool" -> Part.TOOL;
            default -> null;
        };
    }

    public static boolean limb(Part part) {
        return part == Part.RIGHT_ARM || part == Part.LEFT_ARM || part == Part.RIGHT_LEG || part == Part.LEFT_LEG;
    }

    private Track W(Part part, int n) {
        int n2 = part.ordinal() * 10 + n;
        if (this.u[n2] == null) {
            this.u[n2] = new Track(n < 3 ? e[part.ordinal()][n] : (n == 7 ? 1.0f : 0.0f));
        }
        return this.u[n2];
    }

    public Set<String> ignored() {
        return Set.copyOf(this.O);
    }

    public boolean animates(Part part, int n) {
        return this.u[part.ordinal() * 10 + n] != null;
    }

    public int tickAt(int n) {
        if (!this.loop || n <= this.endTick) {
            return n;
        }
        return this.returnTick + (n - this.endTick - 1) % (this.endTick - this.returnTick + 1);
    }

    public boolean loopStarted(int n) {
        return this.loop && n > this.endTick;
    }

    public float cycle(int n, float f) {
        if (!this.loop) {
            return 0.0f;
        }
        return ((float)this.tickAt(n) + f - (float)this.returnTick) / (float)(this.endTick - this.returnTick + 1);
    }

    public boolean finished(int n) {
        return !this.loop && n >= this.stopTick;
    }

    public void sample(int n, float f, float[] fArray) {
        int n2 = this.tickAt(n);
        boolean bl = this.loopStarted(n);
        for (int i = 0; i < VALUES; ++i) {
            fArray[i] = this.u[i] == null ? Float.NaN : this.H(this.u[i], n2, f, bl);
        }
    }

    private float H(Track track, int n, float f, boolean bl) {
        List<Frame> list = track.frames;
        int n2 = this.endTick - this.returnTick + 1;
        Frame frame = null;
        Frame frame2 = null;
        int n3 = 0;
        int n4 = 0;
        for (int i = list.size() - 1; i >= 0; --i) {
            Frame frame3 = list.get(i);
            if (frame3.tick > n || this.loop && frame3.tick > this.endTick || bl && frame3.tick < this.returnTick) continue;
            frame = frame3;
            n3 = frame3.tick;
            break;
        }
        for (Frame frame3 : list) {
            if (frame3.tick <= n || this.loop && frame3.tick > this.endTick) continue;
            frame2 = frame3;
            n4 = frame3.tick;
            break;
        }
        if (this.loop && frame == null && bl && (frame = this.w(list)) != null) {
            n3 = frame.tick - n2;
        }
        if (this.loop && frame2 == null && (frame2 = this.v(list)) != null) {
            n4 = frame2.tick + n2;
        }
        if (frame == null) {
            frame = new Frame(this.beginTick, track.rest, track.rest, Ease.LINEAR);
            n3 = this.beginTick;
        }
        if (frame2 == null) {
            return frame.depart;
        }
        if (n4 <= n3) {
            return frame.depart;
        }
        float f2 = Math.clamp(((float)n + f - (float)n3) / (float)(n4 - n3), 0.0f, 1.0f);
        float f3 = (this.s ? frame2.ease : frame.ease).apply(f2);
        return frame.depart + (frame2.arrive - frame.depart) * f3;
    }

    private Frame v(List<Frame> list) {
        for (Frame frame : list) {
            if (frame.tick < this.returnTick || frame.tick > this.endTick) continue;
            return frame;
        }
        return null;
    }

    private Frame w(List<Frame> list) {
        for (int i = list.size() - 1; i >= 0; --i) {
            Frame frame = list.get(i);
            if (frame.tick < this.returnTick || frame.tick > this.endTick) continue;
            return frame;
        }
        return null;
    }

    private static final class Track {
        final float rest;
        final List<Frame> frames = new ArrayList<Frame>();

        Track(float f) {
            this.rest = f;
        }

        void add(int n, float f, float f2, Ease ease) {
            int n2;
            for (n2 = 0; n2 < this.frames.size() && this.frames.get((int)n2).tick < n; ++n2) {
            }
            if (n2 < this.frames.size() && this.frames.get((int)n2).tick == n) {
                this.frames.set(n2, new Frame(n, this.frames.get((int)n2).arrive, f2, ease));
            } else {
                this.frames.add(n2, new Frame(n, f, f2, ease));
            }
        }
    }

    public record Loop(int returnTick, int endTick) {
    }

    public static enum Ease {

        LINEAR,
        CONSTANT,
        EASEINSINE,
        EASEOUTSINE,
        EASEINOUTSINE,
        EASEINQUAD,
        EASEOUTQUAD,
        EASEINOUTQUAD,
        EASEINCUBIC,
        EASEOUTCUBIC,
        EASEINOUTCUBIC,
        EASEINQUART,
        EASEOUTQUART,
        EASEINOUTQUART,
        EASEINQUINT,
        EASEOUTQUINT,
        EASEINOUTQUINT,
        EASEINEXPO,
        EASEOUTEXPO,
        EASEINOUTEXPO,
        EASEINCIRC,
        EASEOUTCIRC,
        EASEINOUTCIRC,
        EASEINBACK,
        EASEOUTBACK,
        EASEINOUTBACK,
        EASEINELASTIC,
        EASEOUTELASTIC,
        EASEINOUTELASTIC,
        EASEINBOUNCE,
        EASEOUTBOUNCE,
        EASEINOUTBOUNCE;

        static Ease parse(String string) {
            String string2 = string.toUpperCase(Locale.ROOT).replace("_", "");
            if (string2.equals("STEP")) {
                return CONSTANT;
            }
            for (Ease ease : Ease.values()) {
                if (!ease.name().equals(string2)) continue;
                return ease;
            }
            return null;
        }

        public float apply(float f) {
            double d = f;
            double d2 = 1.70158;
            double d3 = d2 * 1.525;
            double d4 = d2 + 1.0;
            double d5 = 2.0943951023931953;
            double d6 = 1.3962634015954636;
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> (float)d;
                case 1 -> 0.0f;
                case 2 -> (float)(1.0 - Math.cos(d * Math.PI / 2.0));
                case 3 -> (float)Math.sin(d * Math.PI / 2.0);
                case 4 -> (float)(-(Math.cos(Math.PI * d) - 1.0) / 2.0);
                case 5 -> (float)(d * d);
                case 6 -> (float)(1.0 - (1.0 - d) * (1.0 - d));
                case 7 -> {
                    if (d < 0.5) {
                        yield (float)(2.0 * d * d);
                    }
                    yield (float)(1.0 - Math.pow(-2.0 * d + 2.0, 2.0) / 2.0);
                }
                case 8 -> (float)(d * d * d);
                case 9 -> (float)(1.0 - Math.pow(1.0 - d, 3.0));
                case 10 -> {
                    if (d < 0.5) {
                        yield (float)(4.0 * d * d * d);
                    }
                    yield (float)(1.0 - Math.pow(-2.0 * d + 2.0, 3.0) / 2.0);
                }
                case 11 -> (float)Math.pow(d, 4.0);
                case 12 -> (float)(1.0 - Math.pow(1.0 - d, 4.0));
                case 13 -> {
                    if (d < 0.5) {
                        yield (float)(8.0 * Math.pow(d, 4.0));
                    }
                    yield (float)(1.0 - Math.pow(-2.0 * d + 2.0, 4.0) / 2.0);
                }
                case 14 -> (float)Math.pow(d, 5.0);
                case 15 -> (float)(1.0 - Math.pow(1.0 - d, 5.0));
                case 16 -> {
                    if (d < 0.5) {
                        yield (float)(16.0 * Math.pow(d, 5.0));
                    }
                    yield (float)(1.0 - Math.pow(-2.0 * d + 2.0, 5.0) / 2.0);
                }
                case 17 -> {
                    if (d == 0.0) {
                        yield 0.0f;
                    }
                    yield (float)Math.pow(2.0, 10.0 * d - 10.0);
                }
                case 18 -> {
                    if (d == 1.0) {
                        yield 1.0f;
                    }
                    yield (float)(1.0 - Math.pow(2.0, -10.0 * d));
                }
                case 19 -> {
                    if (d == 0.0 || d == 1.0) {
                        yield (float)d;
                    }
                    if (d < 0.5) {
                        yield (float)(Math.pow(2.0, 20.0 * d - 10.0) / 2.0);
                    }
                    yield (float)((2.0 - Math.pow(2.0, -20.0 * d + 10.0)) / 2.0);
                }
                case 20 -> (float)(1.0 - Math.sqrt(1.0 - d * d));
                case 21 -> (float)Math.sqrt(1.0 - Math.pow(d - 1.0, 2.0));
                case 22 -> {
                    if (d < 0.5) {
                        yield (float)((1.0 - Math.sqrt(1.0 - Math.pow(2.0 * d, 2.0))) / 2.0);
                    }
                    yield (float)((Math.sqrt(1.0 - Math.pow(-2.0 * d + 2.0, 2.0)) + 1.0) / 2.0);
                }
                case 23 -> (float)(d4 * d * d * d - d2 * d * d);
                case 24 -> (float)(1.0 + d4 * Math.pow(d - 1.0, 3.0) + d2 * Math.pow(d - 1.0, 2.0));
                case 25 -> {
                    if (d < 0.5) {
                        yield (float)(Math.pow(2.0 * d, 2.0) * ((d3 + 1.0) * 2.0 * d - d3) / 2.0);
                    }
                    yield (float)((Math.pow(2.0 * d - 2.0, 2.0) * ((d3 + 1.0) * (d * 2.0 - 2.0) + d3) + 2.0) / 2.0);
                }
                case 26 -> {
                    if (d == 0.0 || d == 1.0) {
                        yield (float)d;
                    }
                    yield (float)(-Math.pow(2.0, 10.0 * d - 10.0) * Math.sin((d * 10.0 - 10.75) * d5));
                }
                case 27 -> {
                    if (d == 0.0 || d == 1.0) {
                        yield (float)d;
                    }
                    yield (float)(Math.pow(2.0, -10.0 * d) * Math.sin((d * 10.0 - 0.75) * d5) + 1.0);
                }
                case 28 -> {
                    if (d == 0.0 || d == 1.0) {
                        yield (float)d;
                    }
                    if (d < 0.5) {
                        yield (float)(-(Math.pow(2.0, 20.0 * d - 10.0) * Math.sin((20.0 * d - 11.125) * d6)) / 2.0);
                    }
                    yield (float)(Math.pow(2.0, -20.0 * d + 10.0) * Math.sin((20.0 * d - 11.125) * d6) / 2.0 + 1.0);
                }
                case 29 -> (float)(1.0 - Ease.y(1.0 - d));
                case 30 -> (float)Ease.y(d);
                case 31 -> d < 0.5 ? (float)((1.0 - Ease.y(1.0 - 2.0 * d)) / 2.0) : (float)((1.0 + Ease.y(2.0 * d - 1.0)) / 2.0);
            };
        }

        private static double y(double d) {
            double d2 = 7.5625;
            double d3 = 2.75;
            if (d < 1.0 / d3) {
                return d2 * d * d;
            }
            if (d < 2.0 / d3) {
                return d2 * (d -= 1.5 / d3) * d + 0.75;
            }
            if (d < 2.5 / d3) {
                return d2 * (d -= 2.25 / d3) * d + 0.9375;
            }
            return d2 * (d -= 2.625 / d3) * d + 0.984375;
        }

    }

    public static enum Part {

        HEAD,
        TORSO,
        RIGHT_ARM,
        LEFT_ARM,
        RIGHT_LEG,
        LEFT_LEG,
        BODY,
        PROP,
        TOOL;

    }

    private record Frame(int tick, float arrive, float depart, Ease ease) {
    }
}


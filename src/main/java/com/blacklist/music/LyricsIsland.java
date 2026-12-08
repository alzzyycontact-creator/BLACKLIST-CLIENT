/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.music;

import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.ReferenceHud;
import com.blacklist.music.LyricWords;
import com.blacklist.music.SpotifyLyricsService;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.music.TimedLyrics;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import java.util.List;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;

public final class LyricsIsland {
    public static final int MAX_WIDTH = 300;
    public static final int HEIGHT = 20;
    static final int IDLE_WIDTH = 44;
    static final int TEXT = 10;
    static final int LOGO = 13;
    static final long SWITCH_NANOS = 380000000L;
    static final long LETTER_NANOS = 520000000L;
    static final long WORD_SWITCH_NANOS = 150000000L;
    static final long WORD_LETTER_NANOS = 200000000L;
    static final double SPIN = 1.6;
    private static final int x = -4671294;
    private static final int I = 0x30000000;
    private static final Identifier q = Identifier.of((String)"blacklist-client", (String)"textures/gui/logo.png");
    private static final Content E = new Content(Kind.LYRIC, "Island Lyrics preview line", "sample", true, 0.0);
    private final Spring i = new Spring(44.0f, 170.0f, 19.0f);
    private final Spring u = new Spring(14.0f, 170.0f, 19.0f);
    private final Spring w = new Spring(0.0f, 90.0f, 18.0f);
    private final Spring z = new Spring(0.0f, 120.0f, 20.0f);
    private Content e = Content.IDLE;
    private Content f = Content.IDLE;
    private Options R = Options.DEFAULT;
    private long o;
    private long D;
    private double P;

    static Content content(SpotifyLyricsService.State state, long l) {
        return LyricsIsland.content(state, l, Options.DEFAULT);
    }

    static Content content(SpotifyLyricsService.State state, long l, Options options) {
        int n;
        String string;
        SpotifyPlayback spotifyPlayback;
        SpotifyPlayback spotifyPlayback2 = spotifyPlayback = state == null ? null : state.playback();
        if (spotifyPlayback == null || l - spotifyPlayback.observedAt() > 4000000000L) {
            return Content.IDLE;
        }
        String string2 = spotifyPlayback.key();
        TimedLyrics timedLyrics = state.lyrics() == null ? null : state.lyrics().timed();
        double d = Math.max(0.0, spotifyPlayback.positionAt(l) + options.offset());
        if (timedLyrics != null && spotifyPlayback.playing() && !(string = timedLyrics.textAt(n = timedLyrics.indexAt(d), d)).isBlank()) {
            double d2 = timedLyrics.cues().get(n).seconds();
            double d3 = n + 1 < timedLyrics.cues().size() ? timedLyrics.cues().get(n + 1).seconds() : spotifyPlayback.duration();
            double d4 = Math.clamp((d - d2) / Math.clamp(d3 - d2, 0.2, 18.0), 0.0, 1.0);
            String string3 = "l" + string2 + "\u001f" + n;
            if (options.display() == Display.LINE) {
                return new Content(Kind.LYRIC, string, string3, true, d4);
            }
            List<LyricWords.Word> list = LyricWords.of(timedLyrics.cues().get(n), Math.min(d3, d2 + 18.0));
            int n2 = LyricWords.indexAt(list, d);
            List<String> list2 = list.stream().map(LyricWords.Word::text).toList();
            if (options.display() == Display.KARAOKE) {
                return new Content(Kind.LYRIC, string, string3, true, d4, list2, n2, string);
            }
            return new Content(Kind.LYRIC, list2.get(n2), string3 + "\u001f" + n2, true, 0.0, list2, n2, null);
        }
        if (!options.song()) {
            return Content.IDLE;
        }
        String string4 = spotifyPlayback.artist().isBlank() ? spotifyPlayback.title() : spotifyPlayback.title() + "  \u00b7  " + spotifyPlayback.artist();
        return new Content(Kind.SONG, string4, "s" + string2, spotifyPlayback.playing(), 0.0);
    }

    public void options(Options options) {
        this.R = options;
    }

    public boolean visible(SpotifyLyricsService.State state, long l) {
        return LyricsIsland.content((SpotifyLyricsService.State)state, (long)l, (Options)this.R).kind != Kind.IDLE || this.z.x >= 0.02f;
    }

    public void clear() {
        this.e = this.f = Content.IDLE;
        this.i.snap(44.0f);
        this.u.snap(14.0f);
        this.w.snap(0.0f);
        this.z.snap(0.0f);
        this.D = 0L;
        this.o = 0L;
        this.P = 0.0;
    }

    public void render(DrawContext drawContext, int n, int n2, int n3, SpotifyLyricsService.State state, long l) {
        float f;
        float f2 = this.D == 0L ? 0.0f : Math.min(0.05f, (float)(l - this.D) / 1.0E9f);
        this.D = l;
        Content content = LyricsIsland.content(state, l, this.R);
        if (!content.key.equals(this.e.key)) {
            this.f = this.e;
            this.e = content;
            this.o = l;
            if (content.kind == Kind.LYRIC) {
                this.w.snap(0.0f);
            }
        } else {
            this.e = content;
        }
        if (this.e.playing) {
            this.P = (this.P + (double)f2 * 1.6 * Math.PI * 2.0) % (Math.PI * 2);
        }
        float f3 = this.e.kind == Kind.IDLE ? 44.0f : this.K(this.e, n3);
        float f4 = this.z.update(this.e.kind == Kind.IDLE ? 0.0f : 1.0f, f2);
        float f5 = this.i.update(f3, f2);
        float f6 = this.u.update(this.e.kind == Kind.IDLE ? 14.0f : 20.0f, f2);
        if (f4 < 0.02f) {
            return;
        }
        boolean bl = this.R.display() == Display.WORD && this.e.kind == Kind.LYRIC;
        float f7 = LyricsIsland.outCubic(Math.clamp((float)(l - this.o) / (float)(bl ? 150000000L : 380000000L), 0.0f, 1.0f));
        float f8 = 0.0f;
        if (this.e.kind == Kind.LYRIC) {
            f = HudText.width(this.e.text, 10.0) - (float)(Math.round(f5) - 50);
            f8 = this.w.update(f <= 0.0f ? 0.0f : (float)Math.clamp(this.e.progress * (double)(f + 30.0f) - 15.0, 0.0, (double)f), f2);
        }
        f = Math.clamp((float)(l - this.o) / (float)(bl ? 200000000L : 520000000L), 0.0f, 1.0f);
        this.N(drawContext, n, n2, n3, Math.max(12, Math.round(f5)), Math.max(8, Math.round(f6)), f4, f7, f, f8, l);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderSample(DrawContext drawContext, int n, int n2, int n3, long l) {
        Content content = this.e;
        this.e = E;
        try {
            this.N(drawContext, n, n2, n3, Math.round(this.K(E, n3)), 20, 1.0f, 1.0f, 1.0f, 0.0f, l);
        }
        finally {
            this.e = content;
        }
    }

    private float K(Content content, int n) {
        int n2 = 62 - (this.R.logo() ? 0 : 11) - (this.R.equalizer() ? 0 : 14);
        float f = this.R.display() == Display.WORD && content.kind == Kind.LYRIC ? 70.0f : 110.0f;
        float f2 = 0.0f;
        if (content.measure != null) {
            f2 = HudText.width(content.measure, 10.0);
        } else {
            for (String string : content.words) {
                f2 = Math.max(f2, HudText.width(string, 10.0));
            }
        }
        return Math.clamp(f2 + (float)n2, f, Math.max(f, (float)n));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void N(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, float f, float f2, float f3, float f4, long l) {
        int n6 = n + (n3 - n4) / 2;
        int n7 = n2 + (20 - n5) / 2;
        int n8 = n5 / 2;
        try (UiOpacity uiOpacity = UiOpacity.push(Math.clamp(f, 0.0f, 1.0f));){
            RoundedUi.glow(drawContext, n6, n7, n4, n5, n8, 3.0f, 0x30000000, 0x30000000);
            GlassUi.hudBlurBehind(drawContext, n6, n7, n4, n5, n8);
            RoundedUi.round(drawContext, n6, n7, n4, n5, n8, ReferenceHud.moduleBackground());
            drawContext.enableScissor(n6 + 2, n7, n6 + n4 - 2, n7 + n5);
            try {
                UiOpacity uiOpacity2;
                if (f2 < 1.0f && this.f.kind != Kind.IDLE) {
                    uiOpacity2 = UiOpacity.push((double)(1.0f - f2) * 0.5);
                    try {
                        int n9 = Math.round(f2 * 3.0f);
                        this.g(drawContext, this.f, n6 - n9, n7, n4, n5, l, 0.0f, 1.0f);
                        this.g(drawContext, this.f, n6 + n9, n7, n4, n5, l, 0.0f, 1.0f);
                    }
                    finally {
                        if (uiOpacity2 != null) {
                            uiOpacity2.close();
                        }
                    }
                }
                uiOpacity2 = UiOpacity.push(f2);
                try {
                    if (this.e.kind == Kind.IDLE) {
                        double d = 0.5 + 0.5 * Math.sin((double)l / 9.0E8);
                        LyricsIsland.z(drawContext, (float)n6 + (float)n4 / 2.0f, (float)n7 + (float)n5 / 2.0f, 2.2f, ColorUtil.fade(Theme.accent, 0.55 + 0.35 * d));
                    } else {
                        this.g(drawContext, this.e, n6, n7, n4, n5, l, f4, f3);
                    }
                }
                finally {
                    if (uiOpacity2 != null) {
                        uiOpacity2.close();
                    }
                }
            }
            finally {
                drawContext.disableScissor();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void g(DrawContext drawContext, Content content, int n, int n2, int n3, int n4, long l, float f, float f2) {
        float f3 = (float)n2 + (float)n4 / 2.0f;
        if (this.R.logo()) {
            this.C(drawContext, n + 12, f3);
        }
        if (this.R.equalizer()) {
            LyricsIsland.l(drawContext, n + n3 - 22, f3, content.playing, l);
        }
        int n5 = n + (this.R.logo() ? 23 : 12);
        int n6 = n3 - (this.R.logo() ? 23 : 12) - (this.R.equalizer() ? 27 : 13);
        double d = HudText.centered(n2, n4, 10.0);
        int n7 = this.R.color() | 0xFF000000;
        if (content.kind == Kind.LYRIC) {
            drawContext.enableScissor(n5 - 1, n2, n5 + n6 + 1, n2 + n4);
            try {
                double d2;
                if (content.sung >= 0 && this.R.display() == Display.KARAOKE) {
                    LyricsIsland.s(drawContext, content, (float)n5 - f, d, n7);
                }
                double d3 = d2 = content.sung >= 0 ? (double)n5 + (double)((float)n6 - HudText.width(content.text, 10.0)) / 2.0 : (double)((float)n5 - f);
                if (f2 < 1.0f) {
                    LyricsIsland.T(drawContext, content.text, d2, d, f2, n7);
                }
                BlacklistHud.text(drawContext, content.text, d2, d, 10.0, n7);
            }
            finally {
                drawContext.disableScissor();
            }
        } else {
            BlacklistHud.text(drawContext, HudText.ellipsis(content.text, n6, 10.0), n5, d, 10.0, -4671294);
        }
    }

    private static void s(DrawContext drawContext, Content content, double d, double d2, int n) {
        float f = HudText.width(" ", 10.0);
        float f2 = 0.0f;
        for (int i = 0; i < content.words.size(); ++i) {
            String string = content.words.get(i);
            BlacklistHud.text(drawContext, string, d + (double)f2, d2, 10.0, i <= content.sung ? n : ColorUtil.fade(n, 0.38));
            f2 += HudText.width(string, 10.0) + f;
        }
    }

    private static void T(DrawContext drawContext, String string, double d, double d2, float f, int n) {
        int n2;
        float f2 = Math.max(1.0f, HudText.width(string, 10.0));
        float f3 = 0.0f;
        for (int i = 0; i < string.length(); i += Character.charCount(n2)) {
            n2 = string.codePointAt(i);
            String string2 = new String(Character.toChars(n2));
            float f4 = HudText.width(string2, 10.0);
            float f5 = Math.clamp((f - (f3 + f4 / 2.0f) / f2 * 0.5f) / 0.5f, 0.0f, 1.0f);
            if (f5 > 0.0f && !Character.isWhitespace(n2)) {
                try (UiOpacity uiOpacity = UiOpacity.push(f5);){
                    BlacklistHud.text(drawContext, string2, d + (double)f3, d2 + (double)(4.0f * (1.0f - LyricsIsland.outCubic(f5))), 10.0, n);
                }
            }
            f3 += f4;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void C(DrawContext drawContext, float f, float f2) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2).rotate((float)this.P);
            if (!HudText.icon(drawContext, "logo", -6.5, -6.5, 13.0, -1)) {
                Render2D.texture(drawContext, q, -6, -6, 13, 13, 64, 64);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void l(DrawContext drawContext, int n, float f, boolean bl, long l) {
        double d = (double)l / 1.0E9;
        for (int i = 0; i < 4; ++i) {
            float f2 = bl ? (float)(3.0 + 5.0 * Math.abs(Math.sin(d * (2.6 + (double)i * 1.1) + (double)i * 1.7))) : 2.5f;
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate((float)n + (float)i * 3.5f, f - f2 / 2.0f);
                RoundedUi.round(drawContext, 0.0f, 0.0f, 2.0f, Math.max(2, Math.round(f2)), 1.0f, ColorUtil.fade(Theme.accent, 0.95));
                continue;
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void z(DrawContext drawContext, float f, float f2, float f3, int n) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2).scale(f3 / 8.0f, f3 / 8.0f);
            RoundedUi.round(drawContext, -8.0f, -8.0f, 16.0f, 16.0f, 8.0f, n);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    static float outCubic(float f) {
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2;
    }

    static final class Spring {
        float x;
        float v;
        final float k;
        final float d;

        Spring(float f, float f2, float f3) {
            this.x = f;
            this.k = f2;
            this.d = f3;
        }

        float update(float f, float f2) {
            int n = Math.max(1, (int)Math.ceil(f2 / 0.008f));
            float f3 = f2 / (float)n;
            for (int i = 0; i < n; ++i) {
                float f4 = this.k * (f - this.x) - this.d * this.v;
                this.v += f4 * f3;
                this.x += this.v * f3;
            }
            return this.x;
        }

        void snap(float f) {
            this.x = f;
            this.v = 0.0f;
        }
    }

    record Content(Kind kind, String text, String key, boolean playing, double progress, List<String> words, int sung, String measure) {
        static final Content IDLE = new Content(Kind.IDLE, "", "i", false, 0.0);

        Content(Kind kind, String string, String string2, boolean bl, double d) {
            this(kind, string, string2, bl, d, List.of(), -1, string);
        }
    }

    public record Options(Display display, double offset, boolean song, boolean logo, boolean equalizer, int color) {
        public static final Options DEFAULT = new Options(Display.LINE, 0.0, true, true, true, -1250068);
    }

    public static enum Display {

        LINE("Line"),
        WORD("Word"),
        KARAOKE("Karaoke");
        public final String label;

        private Display(String string2) {
            this.label = string2;
        }

        public static Display of(String string) {
            for (Display display : Display.values()) {
                if (!display.label.equals(string)) continue;
                return display;
            }
            return LINE;
        }

    }

    static enum Kind {

        IDLE,
        SONG,
        LYRIC;

    }
}


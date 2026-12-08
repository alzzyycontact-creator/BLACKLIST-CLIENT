/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.music.LyricsIsland;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyLyricsService;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public final class IslandLyrics
extends Module {
    private static IslandLyrics N;
    private final LyricsIsland n = new LyricsIsland();
    private final ModeSetting R;
    private final ModeSetting i;
    private final NumberSetting r;
    private final ColorSetting g;
    private final BooleanSetting k;
    private final BooleanSetting f;
    private final BooleanSetting H;
    private SpotifyLyricsService Q;

    public IslandLyrics() {
        super("Island Lyrics", "Shows the current lyric from Spotify, YouTube Music, Riff or Sonora in a pill you can move. The song title, artist, album and length get sent to LRCLIB to find the lyrics", Category.RENDER, -1);
        this.R = this.addSetting(new ModeSetting("Player", "Desktop app whose song is shown", MediaPlayers.Player.SPOTIFY.label, MediaPlayers.LABELS));
        this.i = this.addSetting(new ModeSetting("Display", "Whole line, one word at a time, or the line with sung words lit", LyricsIsland.Display.LINE.label, LyricsIsland.Display.LINE.label, LyricsIsland.Display.WORD.label, LyricsIsland.Display.KARAOKE.label));
        this.r = this.addSetting(new NumberSetting("Timing Offset", "Positive shows lyrics earlier, negative later", 0.0, -3.0, 3.0, 0.05).decimalUnit("s"));
        this.g = this.addSetting(new ColorSetting("Lyric Color", "Lyric text color", -1250068));
        this.k = this.addSetting(new BooleanSetting("Show Song", "Show the song and artist between lyric lines", true));
        this.f = this.addSetting(new BooleanSetting("Logo", "Spinning client logo on the left", true));
        this.H = this.addSetting(new BooleanSetting("Equalizer", "Moving bars on the right", true));
        N = this;
        this.R.onChange(string -> {
            if (this.Q != null) {
                this.Q.choose(this, MediaPlayers.Player.of(string));
            }
        });
        Runnable runnable = this::Q;
        for (Setting setting : List.of(this.i, this.r, this.g, this.k, this.f, this.H)) {
            setting.onChange(serializable -> runnable.run());
        }
        this.Q();
    }

    private void Q() {
        this.n.options(new LyricsIsland.Options(LyricsIsland.Display.of((String)this.i.getValue()), (Double)this.r.getValue(), (Boolean)this.k.getValue(), (Boolean)this.f.getValue(), (Boolean)this.H.getValue(), (Integer)this.g.getValue()));
    }

    public static IslandLyrics getInstance() {
        return N;
    }

    public static boolean active() {
        return N != null && N.isOperational();
    }

    public static boolean content() {
        return N != null && N.hasContent();
    }

    @Override
    public String getStatus() {
        return this.Q == null ? "Play a song in " + (String)this.R.getValue() : this.Q.state().status();
    }

    @Override
    public void onEnable() {
        this.q();
        this.Q = SpotifyLyricsService.acquire(this, MediaPlayers.Player.of((String)this.R.getValue()));
        this.Q();
        BlacklistLog.info("IslandLyrics", "Island Lyrics enabled; player={}, display={}, offset={}s, shared lyrics worker", this.R.getValue(), this.i.getValue(), this.r.getValue());
    }

    @Override
    public void onDisable() {
        this.q();
        BlacklistLog.debug("IslandLyrics", "Released the shared lyrics worker and reset the pill", new Object[0]);
    }

    private void q() {
        if (this.Q != null) {
            SpotifyLyricsService.release(this);
            this.Q = null;
        }
        this.n.clear();
    }

    public boolean hasContent() {
        return this.isRuntimeActive() && this.Q != null && this.n.visible(this.Q.state(), System.nanoTime());
    }

    public void draw(DrawContext drawContext, int n, int n2, int n3, boolean bl) {
        long l = System.nanoTime();
        if (bl) {
            this.n.renderSample(drawContext, n, n2, n3, l);
        } else if (this.isRuntimeActive() && this.Q != null) {
            this.n.render(drawContext, n, n2, n3, this.Q.state(), l);
        }
    }
}


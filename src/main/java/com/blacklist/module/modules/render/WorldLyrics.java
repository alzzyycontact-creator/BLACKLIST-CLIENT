/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.LyricPlaneFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.LyricPlanes;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyLyricsService;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class WorldLyrics
extends Module {
    private static final boolean b = WorldLyrics.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<LyricPlanes> Y;
    private static Supplier<LyricPlanes> k;
    private static WorldLyrics c;
    private final ModeSetting l = this.addSetting(new ModeSetting("Style", "Fixed plane tilt for new lyric lines", "Calm", "Calm", "Floating", "Dreamy"));
    private final ModeSetting J = this.addSetting(new ModeSetting("Motion", "How letters enter, move while sung and leave", "Pop", "Pop", "Wave", "Fade"));
    private final NumberSetting Q = this.addSetting(new NumberSetting("Density", "Length and amount of fading lyric trail", 16.0, 4.0, 32.0, 1.0));
    private final NumberSetting A = this.addSetting(new NumberSetting("Size", "World text size", 1.0, 0.5, 2.0, 0.1));
    private final ColorSetting U = this.addSetting(new ColorSetting("Color", "Lyric tint", -724993));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Gradient", "Flow the lyric tint into the client accent color", true));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Glow", "Soft text bloom", true));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Through Walls", "Keep lyrics visible behind blocks and entities", true));
    private final ModeSetting H;
    private final ModeSetting i;
    private final NumberSetting F;
    private final LyricPlanes g;
    private SpotifyLyricsService s;

    public WorldLyrics() {
        super("WorldLyrics", "Shows lyrics from Spotify, YouTube Music, Riff or Sonora near your crosshair. They follow you and type out letter by letter. The song title, artist, album and length get sent to LRCLIB to find the lyrics", Category.VISUALS, -1);
        this.H = this.addSetting(new ModeSetting("Player", "Desktop app whose song is shown", MediaPlayers.Player.SPOTIFY.label, MediaPlayers.LABELS));
        this.i = this.addSetting(new ModeSetting("Display", "Whole lines, or one word at a time near the crosshair", "Line", "Line", "Word"));
        this.F = this.addSetting(new NumberSetting("Timing Offset", "Positive shows lyrics earlier, negative later", 0.0, -3.0, 3.0, 0.05).decimalUnit("s"));
        this.g = b ? null : new com.blacklist.loader.features.render.g1();
        c = this;
        this.H.onChange(string -> {
            if (this.s != null) {
                this.s.choose(this, MediaPlayers.Player.of(string));
            }
        });
    }

    public static WorldLyrics getInstance() {
        return c;
    }

    @Override
    public String getDisplayName() {
        return "Spotify World Lyrics";
    }

    @Override
    public String getStatus() {
        return this.s == null ? "Play a song in " + (String)this.H.getValue() : this.s.state().status();
    }

    @Override
    public void onEnable() {
        this.clear();
        this.s = SpotifyLyricsService.acquire(this, MediaPlayers.Player.of((String)this.H.getValue()));
        BlacklistLog.info("WorldLyrics", "Spotify World Lyrics enabled; player=" + (String)this.H.getValue() + ", display=" + (String)this.i.getValue() + ", motion=" + (String)this.J.getValue() + ", throughWalls=" + String.valueOf(this.K.getValue()) + ", lines follow the player with fixed birth orientation", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        if (this.s != null) {
            SpotifyLyricsService.release(this);
            this.s = null;
        }
        this.clearVisuals();
        BlacklistLog.debug("WorldLyrics", "Stopped playback worker and released world text resources", new Object[0]);
    }

    public void clearVisuals() {
        LyricPlanes lyricPlanes = this.v();
        if (lyricPlanes != null) {
            lyricPlanes.clear();
        }
    }

    public void prepare(CameraRenderState cameraRenderState) {
        LyricPlanes lyricPlanes = this.v();
        if (lyricPlanes != null) {
            lyricPlanes.hide();
        }
        MinecraftClient minecraftClient = WorldLyrics.getMc();
        if (!(this.isRuntimeActive() && this.isInGame() && this.getPlayer().isAlive())) {
            return;
        }
        LyricPlanes lyricPlanes2 = this.i();
        if (lyricPlanes2 == null) {
            return;
        }
        boolean bl = minecraftClient.isPaused();
        lyricPlanes2.prepare(cameraRenderState, minecraftClient.world, minecraftClient.player, bl, !bl && this.s != null ? this.s.state() : null, new LyricPlanes.Options((String)this.l.getValue(), (String)this.J.getValue(), ((Double)this.Q.getValue()).intValue(), (Double)this.A.getValue(), (Integer)this.U.getValue(), (Boolean)this.r.getValue(), (Boolean)this.B.getValue(), (Boolean)this.K.getValue(), this.i.is("Word"), (Double)this.F.getValue()));
    }

    public boolean glowing() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        LyricPlanes lyricPlanes = this.i();
        return lyricPlanes != null && lyricPlanes.glowing();
    }

    public void render(MatrixStack matrixStack, CameraRenderState cameraRenderState, boolean bl) {
        if (!this.isRuntimeActive()) {
            return;
        }
        LyricPlanes lyricPlanes = this.i();
        if (lyricPlanes != null) {
            lyricPlanes.render(matrixStack, cameraRenderState, WorldLyrics.getMc().world, bl, (Boolean)this.K.getValue());
        }
    }

    public void endFrame() {
        LyricPlanes lyricPlanes = this.v();
        if (lyricPlanes != null) {
            lyricPlanes.endFrame();
        }
    }

    private LyricPlanes i() {
        return b ? (Y == null ? null : Y.get()) : this.g;
    }

    private LyricPlanes v() {
        return b ? (k == null ? null : k.get()) : this.g;
    }

    public static void useStreamedPlanes(Supplier<LyricPlanes> supplier, Supplier<LyricPlanes> supplier2) {
        if (!b) {
            throw new IllegalStateException("The streamed World Lyrics host requires its bootstrap marker");
        }
        Y = Objects.requireNonNull(supplier);
        k = Objects.requireNonNull(supplier2);
    }
}


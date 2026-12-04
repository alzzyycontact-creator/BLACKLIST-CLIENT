/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.music.SpotifyLyricsService;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

public interface LyricPlanes
extends AutoCloseable {
    public void clear();

    public void hide();

    public void prepare(CameraRenderState var1, ClientWorld var2, Object var3, boolean var4, SpotifyLyricsService.State var5, Options var6);

    public boolean glowing();

    public void render(MatrixStack var1, CameraRenderState var2, Object var3, boolean var4, boolean var5);

    public void endFrame();

    @Override
    default public void close() {
        this.clear();
    }

    public record Options(String style, String motion, int density, double size, int color, boolean gradient, boolean glow, boolean throughWalls, boolean words, double offset) {
    }
}


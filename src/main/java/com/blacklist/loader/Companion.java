/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 */
package com.blacklist.loader;

import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render3D;
import net.minecraft.client.render.state.CameraRenderState;

public interface Companion
extends AutoCloseable {
    public void clear();

    public boolean prepare(Look var1, float var2, CameraRenderState var3);

    public boolean glowing();

    public void render(Render3D var1, boolean var2);

    public ProjectedBox.Label label();

    public long visibleAt();

    public void react(double var1, boolean var3);

    @Override
    default public void close() {
        this.clear();
    }

    public record Look(String style, boolean realism, boolean still, double scale, String position, boolean trail, boolean firstPerson, String finish, int body, int glow, double glowStrength) {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.Render3D;
import com.blacklist.render.StagedVertexBuffer;
import java.util.List;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface JumpEffects
extends AutoCloseable {
    public static final double MAX_RADIUS = 8.0;
    public static final List<String> CLARITY_MODES = List.of("Ripple", "Shockwave", "Rune", "Bloom", "Corona", "Vortex", "Spectrum", "Cloud", "End Rod", "Crit", "Flame", "Soul Flame", "Happy Villager");

    public static int circleStyle(String string) {
        int n = CLARITY_MODES.indexOf(string);
        return n >= 0 && n < 7 ? n : -1;
    }

    public static boolean isParticle(String string) {
        return CLARITY_MODES.indexOf(string) >= 7;
    }

    public static boolean reference(String string) {
        return CLARITY_MODES.contains(string);
    }

    public void clear();

    public void clearEffects();

    public void prepare(Options var1, boolean var2);

    public void groundJump(Options var1, ClientWorld var2, ClientPlayerEntity var3, boolean var4);

    public void afterMovement(Options var1, ClientWorld var2, ClientPlayerEntity var3, boolean var4);

    public boolean glowing();

    public void render(Render3D var1, boolean var2);

    public RenderLayer circleType(int var1, boolean var2);

    public boolean drawCircle(PreparedRenderType var1, StagedVertexBuffer.ExecuteInfo var2);

    @Override
    default public void close() {
        this.clear();
    }

    public record Options(String mode, String trigger, double radius, double duration, double wave, double thickness, String theme, int color, double opacity, double glow, int circleColor, int circleColor2, double circleSize, double circleDuration, boolean circleWalls, double particleRadius, int points, boolean sprinting) {
    }
}


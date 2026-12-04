/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.util.DefaultSkinHelper
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.PlayerSkinDrawer
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.gui.menu;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.UiOpacity;
import com.mojang.authlib.GameProfile;
import java.util.function.Supplier;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.entity.player.SkinTextures;

public final class PlayerAvatar {
    private static final long X = 10000000000L;
    private Supplier<SkinTextures> p;
    private GameProfile k;
    private int u = -1;
    private SkinTextures o;
    private long a = -1L;

    public SkinTextures skin() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n = PostEffects.resourceGeneration;
        GameProfile gameProfile = minecraftClient.getGameProfile();
        if (this.p == null || !gameProfile.equals((Object)this.k) || this.u != n) {
            if (this.k != null && !this.k.id().equals(gameProfile.id())) {
                this.o = DefaultSkinHelper.getSkinTextures((GameProfile)gameProfile);
                this.a = System.nanoTime();
                BlacklistLog.info("Accounts", "Game account changed; menu skin lookup restarted, native fallback shown until the texture loads", new Object[0]);
            }
            this.k = gameProfile;
            this.u = n;
            this.p = minecraftClient.getSkinProvider().supplySkinTextures(this.k, false);
        }
        SkinTextures skinTextures = this.p.get();
        if (this.a >= 0L) {
            this.k(skinTextures);
        }
        return skinTextures;
    }

    private void k(SkinTextures skinTextures) {
        long l = System.nanoTime() - this.a;
        if (!skinTextures.equals((Object)this.o)) {
            BlacklistLog.info("Accounts", "Switched account skin ready after {} ms", l / 1000000L);
            this.a = -1L;
        } else if (l > 10000000000L) {
            BlacklistLog.warn("Accounts", "Switched account still shows the default skin after {} s; it has no custom skin or the skin service is unavailable", l / 1000000000L);
            this.a = -1L;
        }
    }

    public void draw(DrawContext drawContext, int n, int n2, int n3) {
        PlayerSkinDrawer.draw((DrawContext)drawContext, (SkinTextures)this.skin(), (int)n, (int)n2, (int)n3, (int)UiOpacity.color(-1));
    }
}


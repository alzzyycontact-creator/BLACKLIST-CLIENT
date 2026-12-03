/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.Swings
 *  com.blacklist.module.modules.combat.aura.AuraRotation
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.Swings;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class j {
    private static final long h = 350L;
    private int u;
    private int w = 40;
    private int Z = 35;
    private boolean F;
    private long I;
    private int V;
    private float P;
    private float R;

    public void o() {
        ++this.u;
    }

    public void h(int n2) {
        this.w = Math.max(10, n2);
        if (this.Z == 35 || this.Z < 10) {
            this.t();
        }
    }

    private void t() {
        int n2 = Math.max(2, this.w / 5);
        this.Z = this.w + (int)((Math.random() - 0.5) * 2.0 * (double)n2);
    }

    public void tick() {
        if (!this.F && this.u >= this.Z) {
            this.F = true;
            this.I = System.currentTimeMillis();
            this.u = 0;
            this.V = 0;
            this.t();
            float f2 = Math.random() < 0.5 ? -1.0f : 1.0f;
            float f3 = Math.random() < 0.5 ? -1.0f : 1.0f;
            this.P = f2 * (2.2f + (float)(Math.random() * 2.3));
            this.R = f3 * (1.2f + (float)(Math.random() * 1.8));
        }
        if (this.F) {
            ClientPlayerEntity clientPlayerEntity;
            long l5 = System.currentTimeMillis() - this.I;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            ClientPlayerEntity clientPlayerEntity2 = clientPlayerEntity = minecraftClient == null ? null : minecraftClient.player;
            if (clientPlayerEntity != null && this.V == 0 && l5 >= 60L) {
                Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
                ++this.V;
            }
            if (l5 >= 350L) {
                this.F = false;
                this.P = 0.0f;
                this.R = 0.0f;
            }
        }
    }

    public AuraRotation z(AuraRotation auraRotation) {
        if (auraRotation == null || !this.F) {
            return auraRotation;
        }
        long l5 = System.currentTimeMillis() - this.I;
        float f2 = Math.min(1.0f, (float)l5 / 350.0f);
        float f3 = (float)Math.sin((double)f2 * Math.PI);
        return new AuraRotation(auraRotation.yaw + this.P * f3, MathHelper.clamp(auraRotation.pitch + this.R * f3, -90.0f, 90.0f));
    }

    public void reset() {
        this.u = 0;
        this.F = false;
        this.V = 0;
        this.P = 0.0f;
        this.R = 0.0f;
        this.t();
    }

    public boolean active() {
        return this.F;
    }
}


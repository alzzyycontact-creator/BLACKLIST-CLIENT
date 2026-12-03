/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.emote.EmoteCatalog$Entry
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.emote.EmoteCatalog;
import java.util.function.DoubleSupplier;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;

public final class y
extends MovingSoundInstance {
    private final DoubleSupplier s;
    private final int n;
    private int H = -1;

    public y(EmoteCatalog.Entry entry, DoubleSupplier doubleSupplier, int n2) {
        super(SoundEvent.of(entry.music()), SoundCategory.field_15248, SoundInstance.createRandom());
        this.s = doubleSupplier;
        this.n = Math.max(1, n2);
        this.repeat = true;
        this.relative = true;
        this.attenuationType = SoundInstance$AttenuationType.field_5478;
        this.volume = (float)doubleSupplier.getAsDouble();
    }

    public void l() {
        if (this.H < 0) {
            this.H = this.n;
        }
    }

    public void F() {
        this.setDone();
    }

    @Override
    public void tick() {
        float f2 = (float)Math.clamp(this.s.getAsDouble(), 0.0, 1.0);
        if (this.H >= 0) {
            if (this.H-- <= 0) {
                this.setDone();
                return;
            }
            f2 *= (float)(this.H + 1) / (float)(this.n + 1);
        }
        this.volume = f2;
    }

    @Override
    public boolean shouldAlwaysPlay() {
        return true;
    }
}


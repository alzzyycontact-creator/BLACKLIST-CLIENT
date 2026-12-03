/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.client.sound.Source
 *  net.minecraft.client.sound.Channel$SourceManager
 *  org.lwjgl.openal.AL
 *  org.lwjgl.openal.AL10
 *  org.lwjgl.openal.AL11
 *  org.lwjgl.openal.ALC10
 *  org.lwjgl.openal.ALCapabilities
 *  org.lwjgl.openal.EXTEfx
 */
package com.blacklist.audio;

import com.blacklist.mixin.audio.ChannelSourceAccessor;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.sound.Source;
import net.minecraft.client.sound.Channel;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.openal.EXTEfx;

public final class BassBoostAudio {
    static final float LOW_GAIN = 7.943f;
    private static volatile boolean Z;
    private static volatile boolean u;
    private static volatile int P;
    private static int i;
    private static int Y;
    private static int m;
    private static int k;
    private static final Set<Integer> Q;
    private static volatile Tuning S;
    private static boolean n;

    private BassBoostAudio() {
    }

    public static boolean unsupported() {
        return u;
    }

    public static double maxBoostDb() {
        return BassBoostAudio.maxBoostDb(P);
    }

    static double wetGain(int n) {
        return Math.pow(7.943f, n);
    }

    static float slotGain(double d, int n) {
        if (!(d > 0.0)) {
            return 0.0f;
        }
        double d2 = Math.pow(10.0, d / 20.0) - 1.0;
        return (float)Math.clamp(d2 / BassBoostAudio.wetGain(n), 0.0, 1.0);
    }

    static double maxBoostDb(int n) {
        return 20.0 * Math.log10(1.0 + BassBoostAudio.wetGain(n));
    }

    static float mid1Center(double d) {
        return (float)Math.clamp(d * 4.0, 200.0, 3000.0);
    }

    public static void contextCreated(long l) {
        Z = false;
        u = false;
        Q.clear();
        S = null;
        try {
            ALCapabilities aLCapabilities = AL.getCapabilities();
            int n = ALC10.alcGetInteger((long)l, (int)131075);
            if (!aLCapabilities.ALC_EXT_EFX || n < 1) {
                u = true;
                BlacklistLog.warn("BassBooster", "Audio device has no EFX auxiliary sends (EFX {}, sends {}); Bass Booster stays silent", aLCapabilities.ALC_EXT_EFX, n);
                return;
            }
            AL10.alGetError();
            i = EXTEfx.alGenEffects();
            EXTEfx.alEffecti((int)i, (int)32769, (int)12);
            k = EXTEfx.alGenFilters();
            EXTEfx.alFilteri((int)k, (int)32769, (int)1);
            EXTEfx.alFilterf((int)k, (int)1, (float)1.0f);
            EXTEfx.alFilterf((int)k, (int)2, (float)0.0f);
            m = Y = EXTEfx.alGenAuxiliaryEffectSlots();
            P = 1;
            if (aLCapabilities.AL_SOFT_effect_target) {
                m = EXTEfx.alGenAuxiliaryEffectSlots();
                EXTEfx.alAuxiliaryEffectSloti((int)Y, (int)6556, (int)m);
                P = 2;
            }
            EXTEfx.alAuxiliaryEffectSlotf((int)m, (int)2, (float)0.0f);
            int n2 = AL10.alGetError();
            if (n2 != 0) {
                u = true;
                BlacklistLog.warn("BassBooster", "Creating the equalizer failed with OpenAL error {}; Bass Booster stays silent", n2);
                BassBoostAudio.E();
                return;
            }
            Z = true;
            BlacklistLog.info("BassBooster", "Equalizer ready ({} auxiliary sends, {} stages, up to {} dB)", n, P, String.format(Locale.ROOT, "%.1f", BassBoostAudio.maxBoostDb(P)));
            if (P < 2) {
                BlacklistLog.warn("BassBooster", "OpenAL cannot chain effect slots here; one stage limits the boost", new Object[0]);
            }
        }
        catch (LinkageError | RuntimeException throwable) {
            u = true;
            BlacklistLog.error("BassBooster", "Equalizer setup failed; Bass Booster stays silent", throwable);
        }
    }

    public static void contextDestroying() {
        boolean bl = Z;
        Z = false;
        Q.clear();
        S = null;
        if (bl) {
            BassBoostAudio.E();
            BlacklistLog.debug("BassBooster", "Equalizer released with the OpenAL context", new Object[0]);
        }
    }

    private static void E() {
        try {
            if (Y != 0) {
                EXTEfx.alDeleteAuxiliaryEffectSlots((int)Y);
            }
            if (m != 0 && m != Y) {
                EXTEfx.alDeleteAuxiliaryEffectSlots((int)m);
            }
            if (i != 0) {
                EXTEfx.alDeleteEffects((int)i);
            }
            if (k != 0) {
                EXTEfx.alDeleteFilters((int)k);
            }
            AL10.alGetError();
        }
        catch (LinkageError | RuntimeException throwable) {
            BlacklistLog.once("BassBooster", "Equalizer cleanup failed", throwable);
        }
        k = 0;
        i = 0;
        m = 0;
        Y = 0;
    }

    public static void sync(Tuning tuning, Executor executor, Map<SoundInstance, Channel.SourceManager> map) {
        if (!Z || Objects.equals(tuning, S)) {
            return;
        }
        Tuning tuning2 = S;
        S = tuning;
        executor.execute(() -> BassBoostAudio.G(tuning));
        if (tuning2 == null || tuning == null || tuning2.music != tuning.music || tuning2.game != tuning.game || tuning2.menu != tuning.menu) {
            for (Map.Entry<SoundInstance, Channel.SourceManager> entry : map.entrySet()) {
                boolean bl = tuning != null && tuning.covers(entry.getKey().getCategory());
                entry.getValue().run(source2 -> BassBoostAudio.y(source2, bl));
            }
        }
        if (tuning == null) {
            BlacklistLog.info("BassBooster", "Bass boost off", new Object[0]);
        } else if (tuning2 == null) {
            BlacklistLog.info("BassBooster", "Bass boost on: {} dB below {} Hz", tuning.boostDb, tuning.frequency);
        }
    }

    public static void started(SoundInstance soundInstance, Channel.SourceManager sourceManager) {
        boolean bl;
        if (!Z) {
            return;
        }
        Tuning tuning = S;
        boolean bl2 = bl = tuning != null && tuning.covers(soundInstance.getCategory());
        if (bl || !Q.isEmpty()) {
            sourceManager.run(source2 -> BassBoostAudio.y(source2, bl));
        }
    }

    private static void G(Tuning tuning) {
        if (!Z) {
            return;
        }
        if (tuning != null) {
            float f = (float)Math.clamp(tuning.frequency, 50.0, 800.0);
            EXTEfx.alEffectf((int)i, (int)1, (float)7.943f);
            EXTEfx.alEffectf((int)i, (int)2, (float)f);
            EXTEfx.alEffectf((int)i, (int)3, (float)0.126f);
            EXTEfx.alEffectf((int)i, (int)4, (float)BassBoostAudio.mid1Center(tuning.frequency));
            EXTEfx.alEffectf((int)i, (int)5, (float)1.0f);
            EXTEfx.alEffectf((int)i, (int)6, (float)0.126f);
            EXTEfx.alEffectf((int)i, (int)7, (float)3000.0f);
            EXTEfx.alEffectf((int)i, (int)8, (float)1.0f);
            EXTEfx.alEffectf((int)i, (int)9, (float)0.126f);
            EXTEfx.alEffectf((int)i, (int)10, (float)4000.0f);
            EXTEfx.alAuxiliaryEffectSloti((int)Y, (int)1, (int)i);
            if (m != Y) {
                EXTEfx.alAuxiliaryEffectSloti((int)m, (int)1, (int)i);
            }
        }
        EXTEfx.alAuxiliaryEffectSlotf((int)m, (int)2, (float)(tuning == null ? 0.0f : BassBoostAudio.slotGain(tuning.boostDb, P)));
        BassBoostAudio.A("retune");
    }

    private static void y(Source source2, boolean bl) {
        if (!Z) {
            return;
        }
        int n = ((ChannelSourceAccessor)source2).blacklist$source();
        if (bl) {
            Q.add(n);
            AL11.alSource3i((int)n, (int)131078, (int)Y, (int)0, (int)k);
            AL10.alSourcef((int)n, (int)131080, (float)AL10.alGetSourcef((int)n, (int)4129));
        } else if (Q.remove(n)) {
            AL11.alSource3i((int)n, (int)131078, (int)0, (int)0, (int)0);
            AL10.alSourcef((int)n, (int)131080, (float)0.0f);
        } else {
            return;
        }
        BassBoostAudio.A("source send");
    }

    private static void A(String string) {
        int n = AL10.alGetError();
        if (n != 0 && !BassBoostAudio.n) {
            BassBoostAudio.n = true;
            BlacklistLog.warn("BassBooster", "OpenAL error {} during {}; later errors are not logged", n, string);
        }
    }

    static {
        P = 2;
        Q = ConcurrentHashMap.newKeySet();
    }

    public record Tuning(double boostDb, double frequency, boolean music, boolean game, boolean menu) {
        public boolean covers(SoundCategory soundCategory) {
            return switch (soundCategory) {
                case field_15253, field_15247 -> this.music;
                case field_61058 -> this.menu;
                default -> this.game;
            };
        }
    }
}


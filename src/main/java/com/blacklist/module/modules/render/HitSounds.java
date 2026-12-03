/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.PositionedSoundInstance
 *  net.minecraft.client.sound.Sound
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundInstance$AttenuationType
 *  net.minecraft.client.sound.SoundSystem$PlayResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HitSounds
extends Module {
    private static HitSounds d;
    public static final String[] REFERENCE_SOUNDS;
    private static final String L = "Impact";
    private final ModeSetting c = this.addSetting(HitSounds.G("Sound", "Choose the hit sound", "Attack Crit", HitSounds.c(false)));
    private final NumberSetting P = this.addSetting(new NumberSetting(this, "Volume", "Custom hit sound loudness; 0% is silent, 100% is original volume, 200% boosts playback. Players and Master sliders also apply", 1.0, 0.0, 2.0, 0.05){

        @Override
        public String getEditValueAsString() {
            return Long.toString(Math.round((Double)this.getValue() * 100.0));
        }

        @Override
        public String getValueAsString() {
            return this.getEditValueAsString() + "%";
        }

        @Override
        public void setFromEditString(String string) {
            this.setValue(Double.parseDouble(string.trim().replace("%", "")) / 100.0);
        }
    });
    private final NumberSetting D = this.addSetting(new NumberSetting("Pitch", "1 is the original sound; lower is deeper and higher is brighter", 1.0, 0.5, 2.0, 0.05));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("Mob Sounds", "Also play hit sounds for mobs and other non-player entities", true));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Mute normal hit sounds", "Mute vanilla attack impacts, critical hits and sweeps locally; other sounds stay audible", true));
    private static final Set<Identifier> N;
    private final NumberSetting u = this.addSetting(new NumberSetting("Pitch Random", "Random pitch variation around the chosen pitch", 0.0, 0.0, 1.0, 0.05));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Only Players", "Play feedback only for player targets", false));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Only Crit", "Play feedback only for critical attacks", false));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Random Sound", "Choose a random sound on each hit", false));
    private final ModeSetting o = this.addSetting(HitSounds.G("Second Sound", "Layer an additional hit sound", "None", HitSounds.c(true)));
    private PositionedSoundInstance z;
    private long O;
    private PositionedSoundInstance A;
    private ClientWorld l;
    private ClientPlayerEntity x;
    private int W = Integer.MIN_VALUE;
    private boolean p;
    private boolean S;

    private static String[] c(boolean bl) {
        ArrayList<String> arrayList = new ArrayList<String>(List.of(REFERENCE_SOUNDS));
        if (bl) {
            arrayList.addFirst("None");
        } else {
            arrayList.addAll(List.of("Glass", "Round Hit", "Crisp Tick"));
        }
        return (String[])arrayList.toArray(String[]::new);
    }

    private static ModeSetting G(String string, String string2, String string3, String[] stringArray) {
        return new ModeSetting(string, string2, string3, stringArray){

            @Override
            public boolean acceptsValue(String string) {
                return HitSounds.L.equals(string) || super.acceptsValue(string);
            }

            @Override
            public void setValue(String string) {
                super.setValue(HitSounds.L.equals(string) ? "Rust Headshot" : string);
            }
        };
    }

    public HitSounds() {
        super("Hit Sounds", "Plays your own sounds when you hit something", Category.VISUALS, -1);
        d = this;
        this.Q.visibleWhen(() -> (Boolean)this.Y.getValue() == false);
        this.c.visibleWhen(() -> (Boolean)this.K.getValue() == false);
        this.J.onChange(bl -> BlacklistLog.info("HitSounds", "Vanilla attack sounds muted: {}", bl));
        this.c.onChange(string -> BlacklistLog.info("HitSounds", "Sound selected: {}", string));
    }

    public static HitSounds getInstance() {
        return d;
    }

    public List<Setting<?>> soundSettings() {
        return List.of(this.P, this.c, this.D, this.u, this.K, this.o);
    }

    public List<Setting<?>> behaviorSettings() {
        return List.of(this.Y, this.j, this.J, this.Q);
    }

    public boolean shouldMuteVanillaHit(SoundInstance soundInstance) {
        return this.isRuntimeActive() && (Boolean)this.J.getValue() != false && soundInstance != null && soundInstance != this.A && soundInstance != this.z && (this.S || System.nanoTime() <= this.O) && N.contains(soundInstance.getId());
    }

    public Identifier selectedSound() {
        return HitSounds.soundId((String)this.c.getValue());
    }

    public static Identifier soundId(String string) {
        String string2;
        switch (string) {
            case "Attack Crit": {
                String string3 = "entity.player.attack.crit";
                break;
            }
            case "Attack Strong": {
                String string3 = "entity.player.attack.strong";
                break;
            }
            case "Attack Weak": {
                String string3 = "entity.player.attack.weak";
                break;
            }
            case "Attack Sweep": {
                String string3 = "entity.player.attack.sweep";
                break;
            }
            case "Attack Knockback": {
                String string3 = "entity.player.attack.knockback";
                break;
            }
            case "Orb Pickup": {
                String string3 = "entity.experience_orb.pickup";
                break;
            }
            case "Level Up": {
                String string3 = "entity.player.levelup";
                break;
            }
            case "Totem Use": {
                String string3 = "item.totem.use";
                break;
            }
            case "Anvil Land": {
                String string3 = "block.anvil.land";
                break;
            }
            case "Bell": {
                String string3 = "block.bell.use";
                break;
            }
            default: {
                String string3 = string2 = null;
            }
        }
        if (string2 != null) {
            return Identifier.ofVanilla((String)string2);
        }
        String string4 = switch (string) {
            case "Glass" -> "glass";
            case "Round Hit" -> "round_hit";
            case "Crisp Tick" -> "crisp_tick";
            case "Rust Headshot" -> "impact";
            default -> "clarity_" + string.toLowerCase(Locale.ROOT).replace(" ", "");
        };
        return Identifier.of((String)"blacklist-client", (String)("hit." + string4));
    }

    public PositionedSoundInstance createSound() {
        return this.H((String)this.c.getValue());
    }

    private PositionedSoundInstance H(String string) {
        float f = (float)Math.clamp((Double)this.D.getValue() + ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * (Double)this.u.getValue(), 0.5, 2.0);
        return new PositionedSoundInstance(HitSounds.soundId(string), SoundCategory.field_15248, ((Double)this.P.getValue()).floatValue(), f, SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.field_5478, 0.0, 0.0, 0.0, true);
    }

    public void onAttack(Entity entity2) {
        if (!this.isRuntimeActive() || !this.isInGame() || entity2 == null || entity2 == this.getPlayer() || !entity2.isAlive() || entity2.isRemoved()) {
            return;
        }
        if (!(!((Boolean)this.Y.getValue()).booleanValue() && ((Boolean)this.Q.getValue()).booleanValue() || entity2 instanceof PlayerEntity)) {
            return;
        }
        if (((Boolean)this.j.getValue()).booleanValue() && !CriticalHitEligibility.eligible((PlayerEntity)this.getPlayer(), entity2)) {
            return;
        }
        MinecraftClient minecraftClient = HitSounds.getMc();
        this.O();
        int n = minecraftClient.player.age;
        if (this.W == n) {
            return;
        }
        this.W = n;
        this.O = System.nanoTime() + 800000000L;
        if ((Double)this.P.getValue() <= 0.0) {
            this.C("Muted by Hit Sounds Volume=0");
            return;
        }
        try {
            this.X(false);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("HitSounds", "Local sound playback failed; disabling Hit Sounds", runtimeException);
            this.setEnabled(false);
        }
    }

    public void preview() {
        MinecraftClient minecraftClient = HitSounds.getMc();
        if (minecraftClient == null) {
            return;
        }
        try {
            this.O();
            this.X(true);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("HitSounds", "Sound preview failed; reload resources and retry", runtimeException);
        }
    }

    public void stopPreview() {
        if (this.S) {
            this.s();
        }
    }

    private void X(boolean bl) {
        MinecraftClient minecraftClient = HitSounds.getMc();
        if (this.A != null) {
            minecraftClient.getSoundManager().stop((SoundInstance)this.A);
        }
        if (this.z != null) {
            minecraftClient.getSoundManager().stop((SoundInstance)this.z);
        }
        String string = (Boolean)this.K.getValue() != false ? REFERENCE_SOUNDS[ThreadLocalRandom.current().nextInt(REFERENCE_SOUNDS.length)] : (String)this.c.getValue();
        this.A = this.H(string);
        this.S = bl;
        SoundSystem.PlayResult playResult = minecraftClient.getSoundManager().play((SoundInstance)this.A);
        PositionedSoundInstance positionedSoundInstance = this.z = this.o.is("None") ? null : this.H((String)this.o.getValue());
        if (this.z != null) {
            minecraftClient.getSoundManager().play((SoundInstance)this.z);
        }
        Sound sound2 = this.A.getSound();
        String string2 = (bl ? "Preview" : "Attack received") + "; sound=" + String.valueOf(this.selectedSound()) + ", playback=" + String.valueOf(playResult) + ", moduleVolume=" + String.valueOf(this.P.getValue()) + ", Players/Master gain=" + minecraftClient.options.getSoundVolume(SoundCategory.field_15248) + ", resolved sample=" + String.valueOf(sound2 == null ? "unresolved" : sound2.getIdentifier()) + ", resolved volume=" + (sound2 == null ? 0.0f : this.A.getVolume()) + ", resolved pitch=" + (sound2 == null ? 0.0f : this.A.getPitch());
        if (bl) {
            BlacklistLog.info("HitSounds", string2, new Object[0]);
        } else {
            this.C(string2);
        }
    }

    private void C(String string) {
        if (this.p) {
            return;
        }
        this.p = true;
        BlacklistLog.info("HitSounds", string, new Object[0]);
    }

    @Override
    public void onEnable() {
        this.s();
        this.p = false;
        BlacklistLog.info("HitSounds", "Local attack feedback enabled: sound={}, reference sample gain, paired local voices, Minecraft Players volume", this.c.getValue());
    }

    @Override
    public void onTick() {
        this.O();
    }

    @Override
    public void onDisable() {
        this.s();
    }

    private void O() {
        MinecraftClient minecraftClient = HitSounds.getMc();
        if (this.l != minecraftClient.world || this.x != minecraftClient.player) {
            this.s();
            this.l = minecraftClient.world;
            this.x = minecraftClient.player;
        }
    }

    private void s() {
        MinecraftClient minecraftClient = HitSounds.getMc();
        PositionedSoundInstance positionedSoundInstance = this.A;
        if (this.z != null && minecraftClient != null) {
            minecraftClient.getSoundManager().stop((SoundInstance)this.z);
        }
        this.z = null;
        this.O = 0L;
        this.A = null;
        this.S = false;
        this.l = null;
        this.x = null;
        this.W = Integer.MIN_VALUE;
        if (positionedSoundInstance != null && minecraftClient != null) {
            minecraftClient.getSoundManager().stop((SoundInstance)positionedSoundInstance);
        }
    }

    static {
        REFERENCE_SOUNDS = new String[]{"Attack Crit", "Attack Strong", "Attack Weak", "Attack Sweep", "Attack Knockback", "Orb Pickup", "Level Up", "Totem Use", "Anvil Land", "Bell", "Anime", "Blade Ball", "Chink", "Click", "Copper Bell", "Crystal", "Glass 1", "Glass 2", "Metal Bat", "Neverlose", "Punch", "Slice", "Tap", "Water", "Rust Headshot"};
        N = Set.of(Identifier.ofVanilla((String)"entity.player.attack.strong"), Identifier.ofVanilla((String)"entity.player.attack.weak"), Identifier.ofVanilla((String)"entity.player.attack.crit"), Identifier.ofVanilla((String)"entity.player.attack.sweep"), Identifier.ofVanilla((String)"entity.player.attack.knockback"), Identifier.ofVanilla((String)"entity.player.attack.nodamage"));
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Reader;
import java.lang.Appendable;
import java.lang.Exception;
import java.lang.MatchException;
import java.lang.Object;
import java.lang.String;
import java.lang.Throwable;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.nobleclient.port.upstream.SmpBotModule;

public final class Config {
    public Mode mode = Mode.UNBEATABLE;
    public Reaction reaction = Reaction.PRO;
    public Targeting targeting = Targeting.LOCK_FIRST;
    public Hotbar hotbar = Hotbar.KEEP;
    public boolean customTuning = false;
    public Tuning custom = Config.preset(Mode.UNBEATABLE, Reaction.PRO);
    public boolean hud = true;
    public boolean crits = true;
    public boolean wtap = true;
    public boolean jumpReset = true;
    public boolean shield = true;
    public boolean axe = true;
    public boolean webs = true;
    public boolean lava = true;
    public boolean water = true;
    public boolean pearls = true;
    public boolean chasePearls = true;
    public boolean gapples = true;
    public boolean potions = true;
    public boolean refill = true;
    public boolean spins = true;
    public boolean noRisingHits = true;
    private static final String FILE = "nobleclient-smp-bot.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public void apply(Loadout l) {
        this.mode = l.mode;
        this.reaction = l.reaction;
        this.spins = l.spins;
        this.customTuning = false;
    }

    public boolean is(Loadout l) {
        return this.mode == l.mode && this.reaction == l.reaction && this.spins == l.spins && !this.customTuning;
    }

    public static Tuning preset(Mode mode, Reaction reaction) {
        return switch (mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> new Tuning(9.0f, 12.0f, 2.7f, 0.5f, 4.0f, reaction.aimSpeed, 14.0f, 3.0f);
            case 1 -> new Tuning(10.0f, 14.0f, 3.1f, 0.95f, 5.0f, reaction.aimSpeed, 16.0f, 5.0f);
            case 2 -> new Tuning(10.0f, 13.0f, 2.9f, 0.55f, 6.0f, reaction.aimSpeed, 15.0f, 4.0f);
            case 3 -> new Tuning(9.0f, 14.0f, 3.2f, 0.95f, 4.0f, Reaction.INSTANT.aimSpeed, 16.0f, 4.0f);
        };
    }

    public Reaction speed() {
        return this.mode == Mode.UNBEATABLE ? Reaction.INSTANT : this.reaction;
    }

    public Tuning tuning() {
        return this.customTuning ? this.custom : Config.preset(this.mode, this.reaction);
    }

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static Config load() {
        Config c = null;
        try (BufferedReader r = Files.newBufferedReader((Path)Config.dir().resolve(FILE));){
            c = (Config)GSON.fromJson((Reader)r, Config.class);
            if (c != null && (c.custom == null || c.custom.reengageHp <= 0.0f)) {
                c.custom = Config.preset(c.mode, c.reaction);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return c == null ? new Config() : c;
    }

    public void save() {
        try (BufferedWriter w = Files.newBufferedWriter((Path)Config.dir().resolve(FILE), (OpenOption[])new OpenOption[0]);){
            GSON.toJson((Object)this, (Appendable)w);
        }
        catch (Exception e) {
            SmpBotModule.LOG.warn("Could not save nobleclient-smp-bot.json", (Throwable)e);
        }
    }

    public static enum Mode {
        AGGRESSIVE("Aggressive"),
        PASSIVE("Passive"),
        COMBO("Combo"),
        UNBEATABLE("Unbeatable");

        public final String label;

        private Mode(String label) {
            this.label = label;
        }
    }

    public static enum Reaction {
        AVERAGE("Average", 5, 2, 560.0f),
        PRO("Pro", 2, 1, 950.0f),
        INSTANT("Instant", 0, 0, 1700.0f);

        public final String label;
        public final int reactTicks;
        public final int switchTicks;
        public final float aimSpeed;

        private Reaction(String label, int reactTicks, int switchTicks, float aimSpeed) {
            this.label = label;
            this.reactTicks = reactTicks;
            this.switchTicks = switchTicks;
            this.aimSpeed = aimSpeed;
        }
    }

    public static enum Targeting {
        LOCK_FIRST("Lock first"),
        NEAREST("Nearest");

        public final String label;

        private Targeting(String label) {
            this.label = label;
        }
    }

    public static enum Hotbar {
        KEEP("Keep mine"),
        SORT("Auto-sort");

        public final String label;

        private Hotbar(String label) {
            this.label = label;
        }
    }

    public static final class Tuning {
        public float pearlHp;
        public float gappleHp;
        public float spacing;
        public float shieldUse;
        public float webEvery;
        public float aimSpeed;
        public float reengageHp;
        public float healWait;

        Tuning(float pearlHp, float gappleHp, float spacing, float shieldUse, float webEvery, float aimSpeed, float reengageHp, float healWait) {
            this.pearlHp = pearlHp;
            this.gappleHp = gappleHp;
            this.spacing = spacing;
            this.shieldUse = shieldUse;
            this.webEvery = webEvery;
            this.aimSpeed = aimSpeed;
            this.reengageHp = reengageHp;
            this.healWait = healWait;
        }
    }

    public static enum Loadout {
        FULL("Full", Mode.UNBEATABLE, Reaction.INSTANT, false),
        MID("Mid", Mode.PASSIVE, Reaction.INSTANT, false),
        LOW("Low", Mode.COMBO, Reaction.AVERAGE, true);

        public final String label;
        final Mode mode;
        final Reaction reaction;
        final boolean spins;

        private Loadout(String label, Mode mode, Reaction reaction, boolean spins) {
            this.label = label;
            this.mode = mode;
            this.reaction = reaction;
            this.spins = spins;
        }
    }
}

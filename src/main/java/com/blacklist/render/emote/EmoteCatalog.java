/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 */
package com.blacklist.render.emote;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.EmoteAnimation;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Identifier;

public final class EmoteCatalog {
    public static final String EMPTY = "Empty";
    private static final String E = "/assets/blacklist-client/emotes/";
    public static final int ICON_SIZE = 192;
    public static final String CASH_FANS = "cash_fans";
    public static final String RIFLE = "ak47";
    public static final List<Entry> ENTRIES = List.of(new Entry("Take the L", "take_the_l.json", null), new Entry("Floss", "floss.json", null), new Entry("Maybach Bounce", "maybach_bounce.json", null, "maybach"), new Entry("Money Spread", "money_spread.json", null, "cash_fans"), new Entry("AK Spray", "ak_spray.json", null, "ak47"), new Entry("Crypto Mining", "crypto_mining.json", null, "crypto_rock"), new Entry("Vape Hit", "vape_hit.json", null, "vape"), new Entry("Yart Hit", "yart_hit.json", null, "yart"), new Entry("Sad", "sad.json", null),
        // Clips converted from the supplied Cillops jar (dc/lukepro989, written permission).
        new Entry("BL Flying", "cillops_charizard_flying.json.gz", null),
        new Entry("BL Acrobatic", "cillops_dancing_banana_acrobatic_superhero.json.gz", null),
        new Entry("BL AfroHouse", "cillops_dancing_banana_afrohouse.json.gz", null),
        new Entry("BL Boogie", "cillops_dancing_banana_boogie_down.json.gz", null),
        new Entry("BL Idle", "cillops_bonnie_idle.json.gz", null),
        // Ten routines re-authored from the Cillops emotes. Upstream computes these
        // in Java every frame, so there is no keyframe file to copy; see
        // tools/build_cillops_emotes.py for the choreography and the beats.
        new Entry("BL Take the L", "bl_take_the_l.json.gz", null),
        new Entry("BL Hoppin Dih", "bl_hoppin_dih.json.gz", null),
        new Entry("BL Wizox Ban", "bl_wizox_ban.json.gz", null),
        new Entry("BL Farex Pearl", "bl_farex_pearl.json.gz", null),
        new Entry("BL Twerking", "bl_twerking.json.gz", null),
        new Entry("BL Orange Justice", "bl_orange_justice.json.gz", null),
        new Entry("BL Passinho", "bl_passinho.json.gz", null),
        new Entry("BL Lush Life", "bl_lush_life.json.gz", null),
        new Entry("BL Neon Shuffle", "bl_neon_shuffle.json.gz", null),
        new Entry("BL Sidewave", "bl_sidewave.json.gz", null));
    private static final Map<String, EmoteAnimation> m = new ConcurrentHashMap<String, EmoteAnimation>();

    private EmoteCatalog() {
    }

    public static String[] choices() {
        String[] stringArray = new String[ENTRIES.size() + 1];
        stringArray[0] = EMPTY;
        for (int i = 0; i < ENTRIES.size(); ++i) {
            stringArray[i + 1] = ENTRIES.get(i).label();
        }
        return stringArray;
    }

    public static Entry find(String string) {
        for (Entry entry : ENTRIES) {
            if (!entry.label().equals(string)) continue;
            return entry;
        }
        return null;
    }

    public static EmoteAnimation load(Entry entry) {
        EmoteAnimation cached = m.get(entry.label());
        if (cached != null) return cached;
        try (InputStream input = EmoteCatalog.class.getResourceAsStream(E + entry.file())) {
            if (input == null) throw new IllegalStateException("missing /assets/blacklist-client/emotes/" + entry.file());
            // Large converted clips are stored gzipped; the two-byte magic keeps the
            // plain JSON files readable without renaming them.
            InputStream body = input;
            java.io.BufferedInputStream buffered = new java.io.BufferedInputStream(input);
            buffered.mark(2);
            if (buffered.read() == 0x1f && buffered.read() == 0x8b) {
                buffered.reset();
                body = new java.util.zip.GZIPInputStream(buffered);
            } else {
                buffered.reset();
                body = buffered;
            }
            EmoteAnimation animation = EmoteAnimation.parse(new InputStreamReader(body, StandardCharsets.UTF_8), entry.loop());
            BlacklistLog.debug("Emotes", "Loaded {} by {}: ticks {}..{}, loop={} from {}, ignored={}", entry.label(), animation.author, animation.beginTick, animation.endTick, animation.loop, animation.returnTick, animation.ignored());
            m.put(entry.label(), animation);
            return animation;
        } catch (Exception e) {
            BlacklistLog.error("Emotes", "Could not load bundled emote " + entry.label() + "; slot stays unavailable", e);
            return null;
        }
    }

    public record Entry(String label, String file, EmoteAnimation.Loop loop, String prop) {
        public Entry(String string, String string2, EmoteAnimation.Loop loop) {
            this(string, string2, loop, null);
        }

        public boolean handProp() {
            return EmoteCatalog.CASH_FANS.equals(this.prop) || EmoteCatalog.RIFLE.equals(this.prop)
                    || "vape".equals(this.prop) || "yart".equals(this.prop);
        }

        public Identifier icon() {
            // Converted clips ship as "<name>.json.gz". Strip the compressed suffix
            // first, otherwise the path becomes "<name>.json.png" and the wheel draws
            // the missing-texture square.
            String base = this.file.replace(".json.gz", "").replace(".json", "");
            return Identifier.of("blacklist-client", "textures/gui/emotes/" + base + ".png");
        }

        public Identifier music() {
            String base = this.file.replace(".json.gz", "").replace(".json", "");
            return Identifier.of("blacklist-client", "emote." + base);
        }
    }
}


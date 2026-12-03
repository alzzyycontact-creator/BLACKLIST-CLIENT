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
    public static final List<Entry> ENTRIES = List.of(new Entry("Take the L", "take_the_l.json", null), new Entry("Floss", "floss.json", null), new Entry("Maybach Bounce", "maybach_bounce.json", null, "maybach"), new Entry("Money Spread", "money_spread.json", null, "cash_fans"), new Entry("AK Spray", "ak_spray.json", null, "ak47"), new Entry("Crypto Mining", "crypto_mining.json", null, "crypto_rock"), new Entry("Sad", "sad.json", null));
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
        EmoteAnimation emoteAnimation;
        block10: {
            EmoteAnimation emoteAnimation2 = m.get(entry.label());
            if (emoteAnimation2 != null) {
                return emoteAnimation2;
            }
            InputStream inputStream = EmoteCatalog.class.getResourceAsStream(E + entry.file());
            try {
                if (inputStream == null) {
                    throw new IllegalStateException("missing /assets/blacklist-client/emotes/" + entry.file());
                }
                EmoteAnimation emoteAnimation3 = EmoteAnimation.parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8), entry.loop());
                BlacklistLog.debug("Emotes", "Loaded {} by {}: ticks {}..{}, loop={} from {}, ignored={}", entry.label(), emoteAnimation3.author, emoteAnimation3.beginTick, emoteAnimation3.endTick, emoteAnimation3.loop, emoteAnimation3.returnTick, emoteAnimation3.ignored());
                m.put(entry.label(), emoteAnimation3);
                emoteAnimation = emoteAnimation3;
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception exception) {
                    BlacklistLog.error("Emotes", "Could not load bundled emote " + entry.label() + "; slot stays unavailable", exception);
                    return null;
                }
            }
            inputStream.close();
        }
        return emoteAnimation;
    }

    public record Entry(String label, String file, EmoteAnimation.Loop loop, String prop) {
        public Entry(String string, String string2, EmoteAnimation.Loop loop) {
            this(string, string2, loop, null);
        }

        public boolean handProp() {
            return EmoteCatalog.CASH_FANS.equals(this.prop) || EmoteCatalog.RIFLE.equals(this.prop);
        }

        public Identifier icon() {
            return Identifier.of((String)"blacklist-client", (String)("textures/gui/emotes/" + this.file.replace(".json", ".png")));
        }

        public Identifier music() {
            return Identifier.of((String)"blacklist-client", (String)("emote." + this.file.replace(".json", "")));
        }
    }
}


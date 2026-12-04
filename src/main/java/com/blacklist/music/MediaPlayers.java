/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class MediaPlayers {
    public static final String[] LABELS = new String[]{Player.SPOTIFY.label, Player.YOUTUBE_MUSIC.label, Player.RIFF.label, Player.SONORA.label, Player.ANY.label};
    private final Map<Object, Player> g = new IdentityHashMap<Object, Player>();
    private volatile Set<Player> K = EnumSet.of(Player.SPOTIFY);

    public synchronized void choose(Object object, Player player) {
        this.g.put(object, player);
        this.w();
    }

    public synchronized void release(Object object) {
        this.g.remove(object);
        this.w();
    }

    private void w() {
        EnumSet<Player> enumSet = EnumSet.noneOf(Player.class);
        enumSet.addAll(this.g.values());
        this.K = enumSet.isEmpty() ? EnumSet.of(Player.SPOTIFY) : enumSet;
    }

    public boolean accepts(String ... stringArray) {
        for (Player player : this.K) {
            for (String string : stringArray) {
                if (string == null || string.isBlank() || !player.matches(string)) continue;
                return true;
            }
        }
        return false;
    }

    boolean namesSuffice() {
        Set<Player> set = this.K;
        if (set.contains((Object)Player.ANY)) {
            return true;
        }
        for (Player player : set) {
            if (player.namedBus()) continue;
            return false;
        }
        return true;
    }

    boolean spotifyOnly() {
        return this.K.equals(EnumSet.of(Player.SPOTIFY));
    }

    public String describe() {
        Set<Player> set = this.K;
        if (set.contains((Object)Player.ANY)) {
            return "a media player";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Player player : set) {
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append(" or ");
            }
            stringBuilder.append(player.label);
        }
        return stringBuilder.toString();
    }

    public static MediaPlayers spotify() {
        return new MediaPlayers();
    }

    public static enum Player {

        SPOTIFY("Spotify"),
        YOUTUBE_MUSIC("YouTube Music"),
        RIFF("Riff"),
        SONORA("Sonora"),
        ANY("Any Player");
        public final String label;

        private Player(String string2) {
            this.label = string2;
        }

        public static Player of(String string) {
            for (Player player : Player.values()) {
                if (!player.label.equals(string)) continue;
                return player;
            }
            return SPOTIFY;
        }

        boolean matches(String string) {
            String string2 = string.toLowerCase(Locale.ROOT);
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> string2.contains("spotify");
                case 1 -> {
                    if (string2.contains("youtube") || string2.contains("ytmd") || string2.contains("ytmusic") || string2.contains("pear-desktop") || string2.contains("pear desktop")) {
                        yield true;
                    }
                    yield false;
                }
                case 2 -> string2.contains("riff");
                case 3 -> string2.contains("sonora");
                case 4 -> true;
            };
        }

        boolean namedBus() {
            return this == SPOTIFY || this == SONORA || this == ANY;
        }

    }
}


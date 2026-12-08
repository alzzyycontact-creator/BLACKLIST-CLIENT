/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.discord;

import com.blacklist.discord.DiscordAccount;

public record DiscordLink(State state, DiscordAccount account) {
    private static volatile DiscordLink current = new DiscordLink(State.OFF, null);

    public static DiscordLink current() {
        return current;
    }

    static void publish(State state, DiscordAccount discordAccount) {
        current = new DiscordLink(state, state == State.ONLINE ? discordAccount : null);
    }

    public static enum State {

        OFF("Discord activity off", -8354674),
        WAITING("Discord offline", -8354674),
        ONLINE("Online", -14441126);
        private final String x;
        private final int w;

        private State(String string2, int n2) {
            this.x = string2;
            this.w = n2;
        }

        public String label() {
            return this.x;
        }

        public int dot() {
            return this.w;
        }

    }
}


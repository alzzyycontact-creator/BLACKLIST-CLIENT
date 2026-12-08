/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.discord;

import com.google.gson.JsonObject;
import com.blacklist.discord.DiscordPresence;

public record DiscordAccount(String id, String name, String avatar, int fallbackAvatar) {
    private static final int FALLBACKS = 6;
    private static final int LEGACY_FALLBACKS = 5;
    private static final int MAX_NAME = 40;
    private static final int MAX_ID = 24;
    private static final int MAX_HASH = 40;

    public String avatarUrl(int n) {
        return this.avatar.isEmpty() ? "https://cdn.discordapp.com/embed/avatars/" + this.fallbackAvatar + ".png" : "https://cdn.discordapp.com/avatars/" + this.id + "/" + this.avatar + ".png?size=" + n;
    }

    static DiscordAccount read(JsonObject jsonObject) {
        if (jsonObject == null) {
            return null;
        }
        String string = DiscordPresence.text(jsonObject, "id");
        if (string.isEmpty() || string.length() > 24 || !string.chars().allMatch(Character::isDigit)) {
            return null;
        }
        String string2 = DiscordAccount.clean(DiscordPresence.text(jsonObject, "global_name"));
        if (string2.isEmpty()) {
            string2 = DiscordAccount.clean(DiscordPresence.text(jsonObject, "username"));
        }
        if (string2.isEmpty()) {
            return null;
        }
        String string3 = DiscordPresence.text(jsonObject, "avatar");
        if (string3.length() > 40 || !string3.chars().allMatch(n -> n == 95 || n >= 48 && n <= 57 || n >= 97 && n <= 102)) {
            string3 = "";
        }
        return new DiscordAccount(string, string2, string3, DiscordAccount.fallbackAvatar(string, DiscordPresence.text(jsonObject, "discriminator")));
    }

    private static String clean(String string) {
        StringBuilder stringBuilder = new StringBuilder(Math.min(string.length(), 40));
        string.codePoints().filter(n -> n == 32 || Character.getType(n) != 15).limit(40L).forEach(stringBuilder::appendCodePoint);
        return stringBuilder.toString().strip();
    }

    private static int fallbackAvatar(String string, String string2) {
        try {
            if (!string2.isEmpty() && !string2.equals("0")) {
                return Integer.parseInt(string2) % 5;
            }
            return (int)((Long.parseUnsignedLong(string) >>> 22) % 6L);
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig;

public enum RigTable {

        PAPER_HOST("paper_host", "Paper host"),
        PAPER_VIEWER("paper_viewer", "Paper viewer"),
        FORTY_FIVE_TEN("forty_five_ten", "45/45/10"),
        FIFTY_FIFTY("fifty_fifty", "50/50"),
        BLACKJACK("blackjack", "Blackjack"),
        BLACKJACK_FO("blackjack_fo", "Blackjack Force Only"),
        ODD_EVEN("odd_even", "Even or Odd"),
        HIGHER_LOWER("higher_lower", "Higher or Lower"),
        BACCARAT_PLAYER("baccarat_player", "Baccarat Player"),
        BACCARAT_BANKER("baccarat_banker", "Baccarat Banker"),
        MEXICAN_JACK("mexican_jack", "Mexican Jack"),
        RUSSIAN("russian", "Russian Roulette"),
        HORSE_RACING("horse_racing", "Horse Racing"),
        ARMOR_GAME("armor_game", "Armor Game"),
        ARROW("arrow", "Arrow Game");
    public final String id;
    public final String label;

    private RigTable(String string2, String string3) {
        this.id = string2;
        this.label = string3;
    }

    public static RigTable fromId(String string) {
        if (string == null) {
            return null;
        }
        String string2 = string.trim();
        if ("paper".equalsIgnoreCase(string2)) {
            return PAPER_HOST;
        }
        if ("baccarat".equalsIgnoreCase(string2)) {
            return BACCARAT_PLAYER;
        }
        if ("blackjack_force".equalsIgnoreCase(string2) || "blackjack_normal".equalsIgnoreCase(string2)) {
            return BLACKJACK;
        }
        for (RigTable rigTable : RigTable.values()) {
            if (!rigTable.id.equalsIgnoreCase(string2)) continue;
            return rigTable;
        }
        return null;
    }
    }


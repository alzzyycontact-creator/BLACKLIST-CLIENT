/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig;

public enum RigMode {

        PAPER("Paper"),
        FORTY_FIVE_TEN("45/45/10"),
        FIFTY_FIFTY("50/50"),
        BLACKJACK("Blackjack"),
        BLACKJACK_FO("Blackjack Force Only"),
        ODD_EVEN("Even or Odd"),
        HIGHER_LOWER("Higher or Lower"),
        BACCARAT("Baccarat"),
        MEXICAN_JACK("Mexican Jack"),
        RUSSIAN("Russian Roulette"),
        ARROW("Arrow Game"),
        HORSE_RACING("Horse Racing"),
        ARMOR_GAME("Armor Game"),
        OFF("Off");
    public final String label;

    private RigMode(String string2) {
        this.label = string2;
    }
    }


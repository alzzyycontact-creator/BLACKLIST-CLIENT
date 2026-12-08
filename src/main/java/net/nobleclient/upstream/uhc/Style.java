/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.IllegalArgumentException;
import java.lang.Math;
import java.lang.Object;
import java.lang.String;
import java.util.Locale;
import net.nobleclient.upstream.uhc.HeuristicPolicy;

public enum Style {
    BALANCED,
    AGGRESSIVE,
    DEFENSIVE,
    ARCHER,
    TRAPPER;


    public static Style parse(String name) {
        try {
            return Style.valueOf(name.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e) {
            return BALANCED;
        }
    }

    public Style next() {
        Style[] all = Style.values();
        return all[(this.ordinal() + 1) % all.length];
    }

    public String label() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public void apply(HeuristicPolicy.Params p) {
        switch (this.ordinal()) {
            case 1: {
                p.cooldownSpacing = false;
                p.engageDist = 3.8;
                p.bowMinDist = Math.max((double)p.bowMinDist, (double)18.0);
                p.healAt = Math.max((double)5.0, (double)(p.healAt - 3.0));
                p.fastHealAt = Math.max((double)4.0, (double)(p.fastHealAt - 2.0));
                p.critChance = Math.min((double)1.0, (double)(p.critChance + 0.1));
                p.strafeSwitch = 0.03;
                p.utilHits = 3.0;
                break;
            }
            case 2: {
                p.cooldownSpacing = true;
                p.retreatUntil = 4.0;
                p.spacing = 2.8;
                p.healAt += 3.0;
                p.fastHealAt += 2.0;
                p.bowMinDist = Math.min((double)p.bowMinDist, (double)8.0);
                p.strafeSwitch = 0.08;
                break;
            }
            case 3: {
                p.bowMinDist = 6.0;
                p.bowMaxClosing = 0.3;
                p.bowPoke = true;
                p.crossbowLoadDist = 9.0;
                p.retreatUntil = 4.0;
                break;
            }
            case 4: {
                p.webMaxDist = 4.4;
                p.lavaMaxDist = 4.4;
                p.lavaAnytime = true;
                p.utilHits = 1.0;
                p.utilGap = 60.0;
                break;
            }
        }
    }
}

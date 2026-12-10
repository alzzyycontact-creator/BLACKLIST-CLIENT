/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.Object;
import net.nobleclient.upstream.uhc.Action;
import net.nobleclient.upstream.uhc.HumanAim;
import net.nobleclient.upstream.uhc.Obs;

public interface Policy {
    public Action decide(Obs var1);

    default public boolean closeAimBoost() {
        return true;
    }

    default public boolean jumpReset() {
        return false;
    }

    default public boolean secondWeb(Obs o) {
        return false;
    }

    default public void configureAim(HumanAim aim) {
    }
}

/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.EchoHand;

public interface HandEcho
extends AutoCloseable {
    public void validateContext();

    public boolean beforeHand(EchoHand var1);

    public void afterHand(EchoHand var1);

    public void abortHand();

    @Override
    public void close();
}


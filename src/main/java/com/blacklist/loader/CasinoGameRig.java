package com.blacklist.loader;


public interface CasinoGameRig
extends AutoCloseable {
    public CasinoRig engine();

    @Override
    public void close();
}


package com.blacklist.loader;


public interface FishingRig
extends CasinoGameRig {
    public void setRigOn(boolean var1);

    public boolean rigOn();

    public boolean rodHidden();

    public void toggleRodHidden();

    public int rodSlot();
}


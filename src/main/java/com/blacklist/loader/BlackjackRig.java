package com.blacklist.loader;


public interface BlackjackRig
extends CasinoGameRig {
    public String handText(int var1);

    public int countTemplates();

    public void setHandCount(int var1);

    public void selectHand(int var1);

    public int selectedHand();

    public String planText();
}


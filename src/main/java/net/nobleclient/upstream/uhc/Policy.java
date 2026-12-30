package net.nobleclient.upstream.uhc;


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

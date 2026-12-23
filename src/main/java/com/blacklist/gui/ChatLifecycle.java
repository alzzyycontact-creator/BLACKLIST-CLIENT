package com.blacklist.gui;

/**
 * ChatScreenMixin'in ScreenTickMixin tarafindan cagrilabilmesi icin kopru
 * arayuzu. ChatScreen 1.21.11'de tick()'i Screen'den miras alir; dogrudan
 * override baska modlarla (NoChatReports) cakir, ChatScreen'e @Inject ise
 * hedef bulamaz (metot ChatScreen'de tanimli degil). Bu yuzden tick akisi
 * ScreenTickMixin (Screen.tick TAIL) -> bu arayuz -> ChatScreenMixin
 * uzerinden yurur. NOT: Bu arayuz bilerek mixin paketi DISINDA durur;
 * mixin paketindeki siniflar dogrudan referans edilemez.
 */
public interface ChatLifecycle {
    void blacklist$tickLifecycle();
}

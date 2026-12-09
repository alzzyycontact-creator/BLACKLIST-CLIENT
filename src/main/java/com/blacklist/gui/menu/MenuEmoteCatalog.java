package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;

/**
 * Menu-specific emotes. The procedural Blacklist "scene" poses that shipped in the
 * recovery snapshot (BL Throne, BL Wings, Cloud Sleep, Hover and friends) were
 * removed at the owner's request: they were display-only props the agent invented,
 * not client content. Converted Cillops clips replace them.
 */
public final class MenuEmoteCatalog {
    private MenuEmoteCatalog() {}
    public static final List<EmoteCatalog.Entry> ENTRIES = List.of(
        EmoteCatalog.find("Cillops Flying"),
        EmoteCatalog.find("Cillops Acrobatic"),
        EmoteCatalog.find("Cillops AfroHouse"),
        EmoteCatalog.find("Cillops Boogie"),
        EmoteCatalog.find("Cillops Idle")
    );
}

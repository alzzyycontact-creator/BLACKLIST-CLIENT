package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;

/**
 * Emotes shown on the main menu character preview.
 *
 * The procedural Blacklist "scene" poses that shipped in the recovery snapshot
 * (BL Throne, BL Wings, Cloud Sleep, Hover and friends) were removed at the owner's
 * request: they were display-only props the agent invented, not client content.
 *
 * Everything here is either a clip converted from the supplied Cillops archive or
 * one of the ten routines re-authored from that client's emotes
 * (tools/build_cillops_emotes.py). All of them are prefixed "BL" for the owner's
 * rebrand, and lookups go through EmoteCatalog.find so a typo fails loudly at
 * first use instead of silently rendering nothing.
 */
public final class MenuEmoteCatalog {
    private MenuEmoteCatalog() {}

    public static final List<EmoteCatalog.Entry> ENTRIES = List.of(
            EmoteCatalog.find("BL Flying"),
            EmoteCatalog.find("BL Acrobatic"),
            EmoteCatalog.find("BL AfroHouse"),
            EmoteCatalog.find("BL Boogie"),
            EmoteCatalog.find("BL Idle"),
            EmoteCatalog.find("BL Take the L"),
            EmoteCatalog.find("BL Orange Justice"),
            EmoteCatalog.find("BL Twerking"),
            EmoteCatalog.find("BL Neon Shuffle"),
            EmoteCatalog.find("BL Sidewave"));
}

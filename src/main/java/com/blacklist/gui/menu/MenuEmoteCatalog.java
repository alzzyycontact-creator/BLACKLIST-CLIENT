package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteCatalog;
import java.util.List;

/** Menu-specific scenes; world-only emotes such as Maybach never appear here. */
public final class MenuEmoteCatalog {
    private MenuEmoteCatalog() {}
    private static EmoteCatalog.Entry scene(String label, String id) {
        return new EmoteCatalog.Entry(label, id + ".json", null, id);
    }
    public static final List<EmoteCatalog.Entry> ENTRIES = List.of(
        scene("BL Throne", "bl_throne"), scene("Cloud Sleep", "cloud_sleep"),
        scene("Hover", "hover"), scene("Chill Bench", "chill_bench"),
        scene("BL Wings", "bl_wings"), scene("Moon Seat", "moon_seat"),
        scene("Desk Vibe", "desk_vibe"), scene("Portal Lean", "portal_lean"),
        scene("Floating Crown", "floating_crown"), scene("Campfire Rest", "campfire_rest")
    );
}

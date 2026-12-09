package com.blacklist.render;

import java.util.ArrayList;
import java.util.List;

/** Names correspond to the character meshes in the user-supplied Cillops archive. */
public enum CillopsCharacter {
    BATMAN("Batman", "batman"), BONNIE("Bonnie", "bonnie"), BRECKIE_HILL("Breckie Hill", "breckie_hill"),
    CHARIZARD("Charizard", "charizard"), CHARLIE_KIRK("Charlie Kirk", "charlie_kirk"),
    DANCING_BANANA("Dancing Banana", "dancing_banana"), GHOST_AZRAEL("Ghost Azrael", "ghost_azrael"),
    HITLER("Hitler", "hitler"), JURI_HAN("Juri Han", "juri_han"), MEME_DUO("Meme Duo", "meme_duo"),
    MEME_KID("Meme Kid", "meme_kid"), RICO("Rico", "rico"), SKIBIDI_TOILET("Skibidi Toilet", "skibidi_toilet"),
    SPONGEBOB("SpongeBob", "spongebob"), TUNG_TUNG_SAHUR("Cillops Tung Tung Sahur", "tung_tung_sahur"),
    VERITY("Verity", "verity");

    public final String label, id;
    CillopsCharacter(String label, String id) { this.label = label; this.id = id; }

    public static CillopsCharacter named(String name) {
        for (CillopsCharacter model : values()) if (model.label.equals(name)) return model;
        return null;
    }

    public static String[] choices(boolean legacyBanana) {
        List<String> result = new ArrayList<>();
        result.add("Tung Tung Tung Sahur");
        if (legacyBanana) result.add("Banana");
        for (CillopsCharacter model : values()) result.add(model.label);
        return result.toArray(String[]::new);
    }
}

package com.irondominion.core;

import java.util.List;

public final class LoreRegistry {
    public record LoreFragment(String id, String volume, String title, String text, boolean publicEntry) {}

    private static final List<LoreFragment> FRAGMENTS = List.of(
        new LoreFragment("first_dawn","PRIMORDIAL FRAGMENT","Before the First Dawn",
            "Before there was a sky to hold a star, or darkness to hide one, the oldest fragments describe a stillness that was not empty. Within it, a thought moved. Then another answered. The first word is disputed: Remember, Become, or a name deliberately scraped away.",true),
        new LoreFragment("the_shaper","SEALED NAME · FIRST CREATOR","The Hand That Gave Shape",
            "The Shaper drew boundaries where none existed: distance, weight, height, and the laws by which stone could endure. Mountains are called its unfinished thoughts. Yet one margin asks: if the Shaper made the laws, what made the Shaper obey them? The maker was not the beginning.",false),
        new LoreFragment("ember_crowned","ASHEN TESTAMENT","The Ember-Crowned",
            "Its fire did not merely burn. It altered. Ore became metal; seed became forest; fear became courage—or cruelty. The Ashen scripture says nothing is forged without something being spent. The final repetition was written in a different ink.",true),
        new LoreFragment("veiled_witness","CELESTIAL PALIMPSEST","The Veiled Witness",
            "The Witness kept measure, memory and consequence. A promise, once spoken, could not become entirely unspoken. A life, once lived, could not be made to have never mattered. Its symbol is a closed eye surrounded by seven open stars.",false),
        new LoreFragment("unmaking","VOID TABLETS","The Silence Between Names",
            "The Void tablets name a presence the translators refuse to pronounce. They call it the Unmaking, though one damaged inscription suggests it did not destroy the world; it removed the certainty that the world had ever been whole. Do not mistake the locked door for an enemy.",false),
        new LoreFragment("last_lantern","WRAITHLAND RECORD","The Keeper of What Remains",
            "The Last Lantern gathered the names of the dead so no soul would vanish merely because no living voice remained to speak it. It promised remembrance, not resurrection. Travelers followed its light and found memorials to people who had not yet been born.",true),
        new LoreFragment("fourfold_sundering","FRACTURE CHRONICLE","The Fourfold Sundering",
            "Ashen chose change through trial. Void chose freedom from fixed meaning. Celestial chose order and remembrance. Wraith chose continuity for all that would otherwise be forgotten. Their borders fractured during an event no surviving history can fully describe.",true),
        new LoreFragment("empty_throne","BLACK ARCHIVE","The Empty Throne",
            "Beneath the first citadel stands a throne facing a wall. No statue, inscription or crown remains. The floor before it is worn smooth by generations of kneeling, though the throne itself has never been sat upon. Some archivists believe the Creators feared worship.",false),
        new LoreFragment("iron_oath","DOMINION CHRONICLE","The Iron Oath",
            "The first Dominion was not an empire. It was an agreement between smiths, wanderers, healers and keepers of memory. Its oath survives: We do not inherit the world finished. We inherit the work.",true),
        new LoreFragment("saint_ledger","SAINT LEDGER","The Mortal Ascension",
            "A Saint is not proof of divine favor. It is a mortal whose mastery crossed a threshold so rare that the world itself records the achievement. Five seats are preserved in the public tradition. A sixth appears only in a cipher shared by all four realms.",true),
        new LoreFragment("unwritten_boundary","UNDATED SCRAP · HAND UNKNOWN","The Unwritten Boundary",
            "A scrap found behind the empty throne claims the Creators were not the only ones to leave a mark upon the world. It describes a presence outside the fourfold design, neither maker nor destroyer, watching the first dawn from the other side of a boundary not yet drawn.",false),
        new LoreFragment("makers_fear","FORBIDDEN LEAF","What the Makers Feared",
            "They made a world to hide from what made them. No archive has established who they are. No archive has established what the final word means. The ink does not fade; it retreats from the reader's gaze.",false)
    );

    private LoreRegistry() {}
    public static List<LoreFragment> all() { return FRAGMENTS; }
    public static List<LoreFragment> publicFragments() { return FRAGMENTS.stream().filter(LoreFragment::publicEntry).toList(); }
    public static LoreFragment get(String id) { return FRAGMENTS.stream().filter(f -> f.id().equalsIgnoreCase(id)).findFirst().orElse(null); }
}

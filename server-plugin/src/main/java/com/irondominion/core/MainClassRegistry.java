package com.irondominion.core;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Original core-role catalog. Players may choose exactly one Main Class. */
public final class MainClassRegistry {
    private static final List<String> CLASSES = List.of(
        "Vanguard","Spellblade","Arcanist","Warden","Ranger","Assassin",
        "Cleric","Berserker","Artificer","Rogue","Beastkeeper","Chronist"
    );
    private static final Map<String,String> LOOKUP = CLASSES.stream()
        .collect(Collectors.toUnmodifiableMap(MainClassRegistry::key, value -> value));
    private MainClassRegistry() {}
    public static List<String> all() { return CLASSES; }
    public static String canonical(String value) { return value == null ? null : LOOKUP.get(key(value)); }
    private static String key(String value) { return value.trim().toLowerCase(Locale.ROOT).replace(' ', '_'); }
}

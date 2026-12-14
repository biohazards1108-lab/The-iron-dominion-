package com.irondominion.core;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Canonical catalogue of the one hundred independently tracked disciplines. */
public final class DisciplineRegistry {
    private static final List<String> DISCIPLINES = List.of(
        "Swordsmanship","Greatsword Mastery","Dagger Arts","Spear Mastery","Polearm Arts",
        "Axe Mastery","Dual Wielding","Shieldcraft","Archery","Crossbow Mastery",
        "Marksmanship","Unarmed Combat","Martial Arts","Wrestling","Assassination",
        "Berserking","Weapon Smithing","Armor Smithing","Artificing","Enchanting",
        "Alchemy","Potion Brewing","Runecrafting","Gemcutting","Jewelcraft",
        "Mining","Quarrying","Prospecting","Smelting","Metallurgy",
        "Blacksmithing","Carpentry","Masonry","Leatherworking","Tailoring",
        "Cooking","Fishing","Farming","Herbalism","Animal Husbandry",
        "Forestry","Hunting","Trapping","Taming","Riding",
        "Fire Magic","Water Magic","Earth Magic","Wind Magic","Lightning Magic",
        "Ice Magic","Nature Magic","Light Magic","Shadow Magic","Void Magic",
        "Arcane Magic","Blood Magic","Spirit Magic","Summoning","Illusion",
        "Healing","Warding","Barrier Arts","Dispel Arts","Ritualism",
        "Necromancy","Astral Studies","Divination","Chronomancy","Spatial Magic",
        "Engineering","Siegecraft","Mechanics","Automation","Golemancy",
        "Cartography","Navigation","Exploration","Survival","Stealth",
        "Lockpicking","Thievery","Diplomacy","Leadership","Tactics",
        "Monster Lore","Dragon Studies","Dungeoneering","Relic Research","Archaeology",
        "Scholarship","Linguistics","Bardic Arts","Performance","Tradecraft",
        "Merchantile Arts","Medicine","First Aid","Fishing Lore","Portal Theory"
    );

    private static final Map<String, String> LOOKUP = DISCIPLINES.stream()
        .collect(Collectors.toUnmodifiableMap(DisciplineRegistry::key, value -> value));

    private DisciplineRegistry() {}

    public static List<String> all() { return DISCIPLINES; }
    public static boolean contains(String name) { return name != null && LOOKUP.containsKey(key(name)); }
    public static String canonical(String name) { return name == null ? null : LOOKUP.get(key(name)); }
    public static String key(String name) { return name.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_'); }
}

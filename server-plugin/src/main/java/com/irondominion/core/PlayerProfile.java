package com.irondominion.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerProfile {
    private final UUID uuid;
    private String username;
    private String mainClass = "Unchosen";
    private int level = 1;
    private long experience = 0;
    private int unspentAttributePoints = 0;
    private int mana = 100;
    private String hiddenClass = "";
    private final Set<String> discoveredSpells = new HashSet<>();
    private String apexDiscipline = "";
    private final Map<String, Integer> attributes = new LinkedHashMap<>();
    private final Map<String, DisciplineProgress> disciplines = new LinkedHashMap<>();
    private final Map<String, Integer> questProgress = new LinkedHashMap<>();
    private final Set<String> completedQuests = new HashSet<>();
    private final Set<String> discoveredLore = new HashSet<>();

    public PlayerProfile(UUID uuid, String username) {
        this.uuid = uuid;
        this.username = username;
        for (String attribute : new String[]{"Strength","Agility","Vitality","Intelligence","Wisdom","Dexterity","Endurance","Luck"}) {
            attributes.put(attribute, 1);
        }
    }

    public UUID uuid() { return uuid; }
    public String username() { return username; }
    public void username(String value) { username = value; }
    public String mainClass() { return mainClass; }
    public void mainClass(String value) { mainClass = value; }
    public int level() { return level; }
    public void level(int value) { level = Math.max(1, value); }
    public long experience() { return experience; }
    public void experience(long value) { experience = Math.max(0, value); }
    public int unspentAttributePoints() { return unspentAttributePoints; }
    public String hiddenClass() { return hiddenClass; }
    public void hiddenClass(String value) { hiddenClass = value == null ? "" : value; }
    public int mana() { return mana; }
    public void mana(int value) { mana = Math.max(0, Math.min(100, value)); }
    public void restoreMana(int amount) { if (amount > 0) mana(Math.min(100, mana + amount)); }
    public boolean spendMana(int amount) { if (amount < 0 || mana < amount) return false; mana -= amount; return true; }
    public Set<String> discoveredSpells() { return discoveredSpells; }
    public void unspentAttributePoints(int value) { unspentAttributePoints = Math.max(0, value); }
    public boolean trainAttribute(String name) {
        Integer current = attributes.get(name);
        if (current == null || unspentAttributePoints < 1 || current >= 100) return false;
        attributes.put(name, current + 1);
        unspentAttributePoints--;
        return true;
    }
    public String apexDiscipline() { return apexDiscipline; }
    public void apexDiscipline(String value) { apexDiscipline = value == null ? "" : value; }
    public Map<String, Integer> attributes() { return attributes; }
    public Map<String, DisciplineProgress> disciplines() { return disciplines; }
    public Map<String, Integer> questProgress() { return questProgress; }
    public Set<String> completedQuests() { return completedQuests; }
    public Set<String> discoveredLore() { return discoveredLore; }

    public void addExperience(long amount) {
        if (amount <= 0) return;
        experience = Math.min(Long.MAX_VALUE - amount, experience) + amount;
        while (experience >= experienceRequired(level) && level < 1000) {
            experience -= experienceRequired(level);
            level++;
            unspentAttributePoints++;
        }
    }

    public static long experienceRequired(int level) {
        return 100L + (long) Math.max(0, level - 1) * 35L;
    }

    public static final class DisciplineProgress {
        private long experience;
        private int level = 1;
        private int rank = 1;
        public long experience() { return experience; }
        public void experience(long value) { experience = Math.max(0, value); }
        public void addExperience(long amount) {
            if (amount <= 0) return;
            experience = Math.min(Long.MAX_VALUE - amount, experience) + amount;
            while (level < 1000 && experience >= experienceRequired(level)) {
                experience -= experienceRequired(level);
                level++;
            }
        }
        public static long experienceRequired(int level) {
            return 150L + (long) Math.max(0, level - 1) * 60L;
        }
        public int level() { return level; }
        public void level(int value) { level = Math.max(1, value); }
        public int rank() { return rank; }
        public void rank(int value) { rank = Math.max(1, Math.min(10, value)); }
    }
}

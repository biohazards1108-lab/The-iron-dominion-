package com.irondominion.core;

import java.util.ArrayList;
import java.util.List;

public final class QuestRegistry {
    public enum Objective { MOB_KILLS, BLOCKS_MINED, ORES_MINED, ITEMS_CRAFTED, FISH_CAUGHT, LORE_STUDIED, BOSS_KILLS, WORLD_CHANGING_EVENT }
    public record QuestDefinition(String id, String title, String description, Objective objective,
                                  int target, long rewardXp, String rewardDiscipline,
                                  String prerequisite, boolean hidden) {}

    private static final List<QuestDefinition> QUESTS = build();

    private static List<QuestDefinition> build() {
        List<QuestDefinition> quests = new ArrayList<>();
        quests.add(q("first_steps","A Footing in the Dominion","Defeat hostile creatures and prove you can survive.",Objective.MOB_KILLS,10,120,"Swordsmanship",null,false));
        quests.add(q("stone_and_steel","Stone Remembers","Mine stone and begin gathering the realm's resources.",Objective.BLOCKS_MINED,64,100,"Mining","first_steps",false));
        quests.add(q("veins_beneath","Veins Beneath","Find and mine ore veins.",Objective.ORES_MINED,12,180,"Prospecting","stone_and_steel",false));
        quests.add(q("workshop_wake","The Workshop Wakes","Craft useful equipment and tools.",Objective.ITEMS_CRAFTED,16,160,"Artificing","stone_and_steel",false));
        quests.add(q("angler_oath","The Patient Current","Catch fish and learn the quiet routes of the water.",Objective.FISH_CAUGHT,8,100,"Fishing",null,false));
        quests.add(q("red_in_the_teeth","Red in the Teeth","Defeat a greater threat.",Objective.MOB_KILLS,40,300,"Swordsmanship","first_steps",false));
        quests.add(q("lost_words","Words Left Behind","Study a discovered chronicle or lore fragment.",Objective.LORE_STUDIED,3,220,"Scholarship","first_steps",false));
        quests.add(q("first_bloodline","A Name Worth Remembering","Defeat a named dungeon or world boss.",Objective.BOSS_KILLS,1,500,"Dungeoneering","red_in_the_teeth",false));
        quests.add(q("ore_savant","The Deep Survey","Mine rare ore deposits across the known realms.",Objective.ORES_MINED,75,650,"Mining","veins_beneath",false));
        quests.add(q("masterwork","A Work of Renown","Craft a collection of high-grade equipment.",Objective.ITEMS_CRAFTED,80,800,"Blacksmithing","workshop_wake",false));
        quests.add(q("warden_of_the_gate","Gate Warden","Defeat three major bosses and protect the crossing.",Objective.BOSS_KILLS,3,1200,"Warding","first_bloodline",false));
        quests.add(q("rift_pioneer","Beyond the Threshold","Activate a stable rift and return alive.",Objective.WORLD_CHANGING_EVENT,1,1500,"Portal Theory","warden_of_the_gate",false));
        quests.add(q("the_long_road","The Long Road","Complete a broad range of work across combat, craft and exploration.",Objective.MOB_KILLS,250,2000,"Leadership","rift_pioneer",false));

        String[] chapters = {
            "The Ashen March","Cinders of the Old Crown","The Drowned Archive","Oaths Beneath Stone","The Thornbound Wilds",
            "The Hollow Observatory","The Wraith King's Wake","The Celestial Accord","The Void Cartographers","The Iron Testament",
            "The Broken Constellation","The Furnace of Names","The Last Dragon Road","The Shattered Meridian","Dominion's Reckoning"
        };
        String[] stages = {
            "A New Trail","The First Sign","A Gathering Storm","Proof of Resolve","The Hidden Cache",
            "A Dangerous Crossing","The Watcher's Challenge","Echoes of Battle","The Relic's Price","The Road Beyond"
        };
        Objective[] objectives = {
            Objective.MOB_KILLS,Objective.BLOCKS_MINED,Objective.ORES_MINED,Objective.ITEMS_CRAFTED,
            Objective.FISH_CAUGHT,Objective.LORE_STUDIED,Objective.BOSS_KILLS
        };
        String[] disciplines = {
            "Swordsmanship","Mining","Prospecting","Artificing","Fishing","Scholarship","Dungeoneering"
        };
        String previous = "the_long_road";
        for (int i = 0; i < 137; i++) {
            int chapter = i / 10;
            int stage = i % 10;
            Objective objective = objectives[i % objectives.length];
            int target = switch (objective) {
                case MOB_KILLS -> 30 + chapter * 8 + stage * 5;
                case BLOCKS_MINED -> 80 + chapter * 20 + stage * 12;
                case ORES_MINED -> 15 + chapter * 4 + stage * 2;
                case ITEMS_CRAFTED -> 20 + chapter * 5 + stage * 3;
                case FISH_CAUGHT -> 10 + chapter * 2 + stage;
                case LORE_STUDIED -> 2 + chapter / 3 + stage / 4;
                case BOSS_KILLS -> 1 + chapter / 4 + (stage == 9 ? 1 : 0);
                default -> 1;
            };
            String id = String.format(java.util.Locale.ROOT, "dominion_path_%03d", i + 1);
            String title = chapters[chapter] + ": " + stages[stage];
            String description = "Advance the " + chapters[chapter] + " chapter. " + objectiveDescription(objective);
            long reward = 250L + chapter * 90L + stage * 35L;
            quests.add(q(id,title,description,objective,target,reward,disciplines[i % disciplines.length],previous,false));
            previous = id;
        }
        quests.add(q("five_exception","The World Remembers",
            "Hidden: complete the extraordinary world-changing act that can open the sixth Saint seat.",
            Objective.WORLD_CHANGING_EVENT,5,0,"",previous,true));
        return List.copyOf(quests);
    }

    private static String objectiveDescription(Objective objective) {
        return switch (objective) {
            case MOB_KILLS -> "Defeat hostile creatures and survive the dangers of the frontier.";
            case BLOCKS_MINED -> "Gather materials and uncover the history buried beneath the world.";
            case ORES_MINED -> "Survey and mine ore veins in dangerous places.";
            case ITEMS_CRAFTED -> "Create useful equipment and prove your craft.";
            case FISH_CAUGHT -> "Gather from the waters and follow the old fishing routes.";
            case LORE_STUDIED -> "Study chronicles, manuscripts and fragments of forgotten knowledge.";
            case BOSS_KILLS -> "Defeat a major guardian or boss.";
            case WORLD_CHANGING_EVENT -> "Change the course of the world.";
        };
    }

    private static QuestDefinition q(String id,String title,String desc,Objective objective,int target,long xp,String discipline,String prerequisite,boolean hidden) {
        return new QuestDefinition(id,title,desc,objective,target,xp,discipline,prerequisite,hidden);
    }
    private QuestRegistry() {}
    public static List<QuestDefinition> all() { return QUESTS; }
    public static List<QuestDefinition> visible() { return QUESTS.stream().filter(q -> !q.hidden()).toList(); }
    public static QuestDefinition get(String id) { return QUESTS.stream().filter(q -> q.id().equals(id)).findFirst().orElse(null); }
}

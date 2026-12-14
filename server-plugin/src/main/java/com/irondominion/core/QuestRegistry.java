package com.irondominion.core;

import java.util.List;
import java.util.Map;

public final class QuestRegistry {
    public enum Objective { MOB_KILLS, BLOCKS_MINED, ORES_MINED, ITEMS_CRAFTED, FISH_CAUGHT, LORE_STUDIED, BOSS_KILLS, WORLD_CHANGING_EVENT }
    public record QuestDefinition(String id, String title, String description, Objective objective,
                                  int target, long rewardXp, String rewardDiscipline,
                                  String prerequisite, boolean hidden) {}

    private static final List<QuestDefinition> QUESTS = List.of(
        q("first_steps","A Footing in the Dominion","Defeat hostile creatures and prove you can survive.",Objective.MOB_KILLS,10,120,"Swordsmanship",null,false),
        q("stone_and_steel","Stone Remembers","Mine stone and begin gathering the realm's resources.",Objective.BLOCKS_MINED,64,100,"Mining","first_steps",false),
        q("veins_beneath","Veins Beneath","Find and mine ore veins.",Objective.ORES_MINED,12,180,"Prospecting","stone_and_steel",false),
        q("workshop_wake","The Workshop Wakes","Craft useful equipment and tools.",Objective.ITEMS_CRAFTED,16,160,"Artificing","stone_and_steel",false),
        q("angler_oath","The Patient Current","Catch fish and learn the quiet routes of the water.",Objective.FISH_CAUGHT,8,100,"Fishing",null,false),
        q("red_in_the_teeth","Red in the Teeth","Defeat a greater threat.",Objective.MOB_KILLS,40,300,"Swordsmanship","first_steps",false),
        q("lost_words","Words Left Behind","Study a discovered chronicle or lore fragment.",Objective.LORE_STUDIED,3,220,"Scholarship","first_steps",false),
        q("first_bloodline","A Name Worth Remembering","Defeat a named dungeon or world boss.",Objective.BOSS_KILLS,1,500,"Dungeoneering","red_in_the_teeth",false),
        q("ore_savant","The Deep Survey","Mine rare ore deposits across the known realms.",Objective.ORES_MINED,75,650,"Mining","veins_beneath",false),
        q("masterwork","A Work of Renown","Craft a collection of high-grade equipment.",Objective.ITEMS_CRAFTED,80,800,"Blacksmithing","workshop_wake",false),
        q("warden_of_the_gate","Gate Warden","Defeat three major bosses and protect the crossing.",Objective.BOSS_KILLS,3,1200,"Warding","first_bloodline",false),
        q("rift_pioneer","Beyond the Threshold","Activate a stable rift and return alive.",Objective.WORLD_CHANGING_EVENT,1,1500,"Portal Theory","warden_of_the_gate",false),
        q("the_long_road","The Long Road","Complete a broad range of work across combat, craft and exploration.",Objective.MOB_KILLS,250,2000,"Leadership","rift_pioneer",false),
        q("five_exception","The World Remembers","Hidden: complete the extraordinary world-changing act that can open the sixth Saint seat.",Objective.WORLD_CHANGING_EVENT,5,0,"", "rift_pioneer",true)
    );

    private QuestRegistry() {}
    private static QuestDefinition q(String id,String title,String desc,Objective objective,int target,long xp,String discipline,String prerequisite,boolean hidden) {
        return new QuestDefinition(id,title,desc,objective,target,xp,discipline,prerequisite,hidden);
    }
    public static List<QuestDefinition> all() { return QUESTS; }
    public static QuestDefinition get(String id) { return QUESTS.stream().filter(q -> q.id().equals(id)).findFirst().orElse(null); }
    public static List<QuestDefinition> visible() { return QUESTS.stream().filter(q -> !q.hidden()).toList(); }
}

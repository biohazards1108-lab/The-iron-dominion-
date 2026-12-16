package com.irondominion.core;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class QuestService {
    private final IronDominionPlugin plugin;
    private final ProfileStore profiles;
    private final ProgressionService progression;
    private final SaintRegistry saints;

    public QuestService(IronDominionPlugin plugin, ProfileStore profiles,
                        ProgressionService progression, SaintRegistry saints) {
        this.plugin = plugin;
        this.profiles = profiles;
        this.progression = progression;
        this.saints = saints;
    }

    public List<QuestRegistry.QuestDefinition> available(PlayerProfile profile) {
        List<QuestRegistry.QuestDefinition> result = new ArrayList<>();
        for (QuestRegistry.QuestDefinition quest : QuestRegistry.all()) {
            if (profile.completedQuests().contains(quest.id())) continue;
            if (quest.hidden() && (quest.prerequisite() == null || !profile.completedQuests().contains(quest.prerequisite()))) continue;
            if (quest.prerequisite() != null && !profile.completedQuests().contains(quest.prerequisite())) continue;
            result.add(quest);
        }
        return List.copyOf(result);
    }

    public void advance(Player player, QuestRegistry.Objective objective, int amount) {
        if (amount <= 0) return;
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        for (QuestRegistry.QuestDefinition quest : available(profile)) {
            if (quest.objective() != objective) continue;
            int current = profile.questProgress().getOrDefault(quest.id(), 0);
            int next = Math.min(quest.target(), current + amount);
            profile.questProgress().put(quest.id(), next);
            if (next >= quest.target()) complete(player, profile, quest);
        }
    }

    private void complete(Player player, PlayerProfile profile, QuestRegistry.QuestDefinition quest) {
        if (!profile.completedQuests().add(quest.id())) return;
        profile.addExperience(quest.rewardXp());
        if (!quest.rewardDiscipline().isBlank() && quest.rewardXp() > 0) {
            progression.awardDisciplineXp(profile, quest.rewardDiscipline(), Math.max(1, quest.rewardXp() / 2));
        }
        player.sendMessage("§6Quest completed: §e" + quest.title() + " §7(+" + quest.rewardXp() + " Dominion XP)");
        if (quest.id().equals("five_exception")) {
            String apex = profile.apexDiscipline();
            PlayerProfile.DisciplineProgress apexProgress = profile.disciplines().get(apex);
            boolean eligible = !apex.isBlank() && apexProgress != null && apexProgress.rank() >= 9;
            if (eligible && saints.claimException(player.getUniqueId(), apex, true)) {
                apexProgress.rank(10);
                player.sendMessage("§d§lTHE SIXTH SAINT SEAT HAS AWAKENED. §7The world will remember your deed.");
            } else {
                player.sendMessage("§7The hidden trial is complete, but the sixth seat remains sealed. Your Apex path must reach Transcendent rank and the five ordinary seats must be filled.");
            }
        }
    }

    public int progress(PlayerProfile profile, String questId) {
        return profile.questProgress().getOrDefault(questId, 0);
    }

    public boolean completed(PlayerProfile profile, String questId) {
        return profile.completedQuests().contains(questId);
    }
}

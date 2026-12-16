package com.irondominion.core;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerFishEvent;

import java.util.HashMap;
import java.util.Map;

/** Awards progression for real play while reducing repetitive-action farming. */
public final class ActivityProgressListener implements Listener {
    private static final long WINDOW_MILLIS = 60_000L;
    private final ProgressionService progression;
    private final ProfileStore profiles;
    private final QuestService quests;
    private final Map<String, ActionWindow> windows = new HashMap<>();

    public ActivityProgressListener(ProgressionService progression, ProfileStore profiles, QuestService quests) {
        this.progression = progression;
        this.profiles = profiles;
        this.quests = quests;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobDefeat(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null || player.getGameMode() != GameMode.SURVIVAL) return;
        EntityType type = event.getEntity().getType();
        boolean boss = type == EntityType.WITHER || type == EntityType.ENDER_DRAGON || type == EntityType.WARDEN;
        if (event.getEntity() instanceof Monster) quests.advance(player, QuestRegistry.Objective.MOB_KILLS, 1);
        if (boss) quests.advance(player, QuestRegistry.Objective.BOSS_KILLS, 1);
        Material held = player.getInventory().getItemInMainHand().getType();
        if (held.name().endsWith("_SWORD")) award(player, "Swordsmanship", 12);
        else if (held.name().endsWith("_AXE")) award(player, "Axe Mastery", 12);
        else award(player, "Unarmed Combat", 8);
    }

    @EventHandler(ignoreCancelled = true)
    public void onMine(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL) return;
        Material tool = player.getInventory().getItemInMainHand().getType();
        if (!tool.name().endsWith("_PICKAXE")) return;
        award(player, "Mining", 6);
        quests.advance(player, QuestRegistry.Objective.BLOCKS_MINED, 1);
        if (event.getBlock().getType().name().contains("ORE")) {
            award(player, "Prospecting", 3);
            quests.advance(player, QuestRegistry.Objective.ORES_MINED, 1);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH
                && event.getPlayer().getGameMode() == GameMode.SURVIVAL) {
            award(event.getPlayer(), "Fishing", 10);
            quests.advance(event.getPlayer(), QuestRegistry.Objective.FISH_CAUGHT, 1);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (player.getGameMode() != GameMode.SURVIVAL) return;
        Material result = event.getRecipe().getResult().getType();
        if (result.name().contains("SWORD") || result.name().contains("AXE") || result.name().contains("PICKAXE"))
            award(player, "Weapon Smithing", 7);
        else award(player, "Artificing", 5);
        quests.advance(player, QuestRegistry.Objective.ITEMS_CRAFTED, Math.max(1, event.getRecipe().getResult().getAmount()));
    }

    private void award(Player player, String discipline, long baseXp) {
        long now = System.currentTimeMillis();
        String key = player.getUniqueId() + ":" + discipline;
        if (windows.size() > 10_000) windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt > 600_000L);
        ActionWindow window = windows.computeIfAbsent(key, ignored -> new ActionWindow(now));
        if (now - window.startedAt >= WINDOW_MILLIS) {
            window.startedAt = now;
            window.actions = 0;
        }
        window.actions++;
        long adjusted = window.actions <= 12 ? baseXp : window.actions <= 24 ? Math.max(2, baseXp / 3) : 1;
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        progression.awardDisciplineXp(profile, discipline, adjusted);
        profile.addExperience(Math.max(1, adjusted / 2));
    }

    private static final class ActionWindow {
        private long startedAt;
        private int actions;
        private ActionWindow(long startedAt) { this.startedAt = startedAt; }
    }
}

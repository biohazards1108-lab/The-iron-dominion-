package com.irondominion.core;

import org.bukkit.GameMode;
import org.bukkit.Material;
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
import java.util.UUID;

/** Awards progression for real play while reducing repetitive-action farming. */
public final class ActivityProgressListener implements Listener {
    private static final long WINDOW_MILLIS = 60_000L;
    private final ProgressionService progression;
    private final ProfileStore profiles;
    private final Map<String, ActionWindow> windows = new HashMap<>();

    public ActivityProgressListener(ProgressionService progression, ProfileStore profiles) {
        this.progression = progression;
        this.profiles = profiles;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobDefeat(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Monster)) return;
        Player player = event.getEntity().getKiller();
        if (player == null) return;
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
        if (event.getBlock().getType().name().contains("ORE")) award(player, "Prospecting", 3);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) award(event.getPlayer(), "Fishing", 10);
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (player.getGameMode() != GameMode.SURVIVAL) return;
        Material result = event.getRecipe().getResult().getType();
        if (result.name().contains("SWORD") || result.name().contains("AXE") || result.name().contains("PICKAXE"))
            award(player, "Weapon Smithing", 7);
        else award(player, "Artificing", 5);
    }

    private void award(Player player, String discipline, long baseXp) {
        long now = System.currentTimeMillis();
        String key = player.getUniqueId() + ":" + discipline;
        ActionWindow window = windows.computeIfAbsent(key, ignored -> new ActionWindow(now));
        if (now - window.startedAt >= WINDOW_MILLIS) {
            window.startedAt = now;
            window.actions = 0;
        }
        window.actions++;
        long adjusted = window.actions <= 12 ? baseXp : window.actions <= 24 ? Math.max(2, baseXp / 3) : 1;
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        progression.awardDisciplineXp(profile, discipline, adjusted);
    }

    private static final class ActionWindow {
        private long startedAt;
        private int actions;
        private ActionWindow(long startedAt) { this.startedAt = startedAt; }
    }
}

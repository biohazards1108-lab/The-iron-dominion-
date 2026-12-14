package com.irondominion.core;

import org.bukkit.GameMode;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.Map;

/** Rewards first-time spell discoveries for meaningful world boss victories. */
public final class SpellDiscoveryListener implements Listener {
    private final ProfileStore profiles;

    public SpellDiscoveryListener(ProfileStore profiles) { this.profiles = profiles; }

    private static final Map<EntityType, String> BOSS_SPELLS = Map.of(
        EntityType.ENDER_DRAGON, "night_veil",
        EntityType.WITHER, "menders_light",
        EntityType.WARDEN, "iron_ward",
        EntityType.ELDER_GUARDIAN, "gale_step",
        EntityType.EVOKER, "artificers_focus",
        EntityType.BLAZE, "emberheart"
    );

    @EventHandler(ignoreCancelled = true)
    public void onBossDefeat(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || killer.getGameMode() != GameMode.SURVIVAL) return;
        String spellId = BOSS_SPELLS.get(event.getEntityType());
        if (spellId == null) return;
        PlayerProfile profile = profiles.getOrCreate(killer.getUniqueId(), killer.getName());
        if (!profile.discoveredSpells().add(spellId)) return;
        SpellRegistry.SpellDefinition spell = SpellRegistry.get(spellId);
        if (spell == null) return;
        killer.sendMessage("§5✧ §dA forgotten spell has answered your victory: §f" + spell.name());
        killer.sendMessage("§7Open your Arcane Soul Book to study the new entry.");
        killer.getWorld().strikeLightningEffect(killer.getLocation());
    }
}

package com.irondominion.core;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SpellService {
    private final JavaPlugin plugin;
    private final ProfileStore profiles;
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    public SpellService(JavaPlugin plugin, ProfileStore profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
    }

    public CastResult cast(Player player, String spellId) {
        SpellRegistry.SpellDefinition spell = SpellRegistry.get(spellId);
        if (spell == null) return CastResult.UNKNOWN_SPELL;
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        if (!profile.discoveredSpells().contains(spell.id())) return CastResult.NOT_DISCOVERED;

        String key = player.getUniqueId() + ":" + spell.id();
        long now = System.currentTimeMillis();
        long readyAt = cooldowns.getOrDefault(key, 0L);
        if (readyAt > now) return CastResult.COOLDOWN;
        if (profile.mana() < spell.manaCost()) return CastResult.NOT_ENOUGH_MANA;

        if (!apply(player, spell)) return CastResult.FAILED;
        profile.spendMana(spell.manaCost());
        cooldowns.put(key, now + spell.cooldownSeconds() * 1000L);
        player.sendMessage("§d✦ " + spell.name() + " §7cast. §b-" + spell.manaCost() + " mana.");
        return CastResult.SUCCESS;
    }

    private boolean apply(Player player, SpellRegistry.SpellDefinition spell) {
        int duration = spell.durationSeconds() * 20;
        PotionEffectType type = switch (spell.effect()) {
            case STRENGTH -> PotionEffectType.STRENGTH;
            case RESISTANCE -> PotionEffectType.RESISTANCE;
            case SPEED -> PotionEffectType.SPEED;
            case INVISIBILITY -> PotionEffectType.INVISIBILITY;
            case HASTE -> PotionEffectType.HASTE;
            case HEAL -> null;
        };
        if (spell.effect() == SpellRegistry.Effect.HEAL) {
            double maximum = player.getMaxHealth();
            player.setHealth(Math.min(maximum, player.getHealth() + 8.0));
            player.getWorld().spawnParticle(org.bukkit.Particle.HEART, player.getLocation().add(0, 1, 0), 8, .5, .5, .5, .02);
            return true;
        }
        if (type == null) return false;
        player.addPotionEffect(new PotionEffect(type, duration, spell.amplifier(), true, true));
        switch (spell.effect()) {
            case STRENGTH -> player.getWorld().spawnParticle(org.bukkit.Particle.FLAME, player.getLocation().add(0, 1, 0), 14, .45, .5, .45, .01);
            case RESISTANCE -> player.getWorld().spawnParticle(org.bukkit.Particle.WAX_ON, player.getLocation().add(0, 1, 0), 18, .55, .65, .55, .01);
            case SPEED -> player.getWorld().spawnParticle(org.bukkit.Particle.CLOUD, player.getLocation(), 16, .4, .15, .4, .02);
            case INVISIBILITY -> player.getWorld().spawnParticle(org.bukkit.Particle.REVERSE_PORTAL, player.getLocation().add(0, 1, 0), 18, .4, .6, .4, .02);
            case HASTE -> player.getWorld().spawnParticle(org.bukkit.Particle.ELECTRIC_SPARK, player.getLocation().add(0, 1, 0), 12, .4, .5, .4, .02);
            case HEAL -> { }
        }
        return true;
    }

    public void regenerateOnline() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
            profile.restoreMana(4);
        }
    }

    public long cooldownRemainingMillis(UUID player, String spellId) {
        return Math.max(0, cooldowns.getOrDefault(player + ":" + spellId, 0L) - System.currentTimeMillis());
    }

    public enum CastResult { SUCCESS, UNKNOWN_SPELL, NOT_DISCOVERED, COOLDOWN, NOT_ENOUGH_MANA, FAILED }
}

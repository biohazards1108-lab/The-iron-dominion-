package com.irondominion.core;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Server-wide Saint ledger. The sixth seat requires the verified hidden world-changing quest. */
public final class SaintRegistry {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, String> seats = new LinkedHashMap<>();
    private boolean exceptionSeatClaimed = false;

    public SaintRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/saints.yml");
    }

    public synchronized void load() {
        seats.clear();
        exceptionSeatClaimed = false;
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        exceptionSeatClaimed = yaml.getBoolean("exception-seat-claimed", false);
        ConfigurationSection section = yaml.getConfigurationSection("seats");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try { seats.put(UUID.fromString(key), section.getString(key, "Unknown")); }
            catch (IllegalArgumentException ex) { plugin.getLogger().warning("Ignoring malformed Saint UUID: " + key); }
        }
    }

    public synchronized boolean claim(UUID player, String discipline) {
        String existing = seats.get(player);
        if (existing != null) return existing.equalsIgnoreCase(discipline);
        int limit = plugin.getConfig().getInt("progression.saint-seat-limit", 5);
        if (seats.size() >= limit) return false;
        seats.put(player, discipline);
        save();
        return true;
    }

    public synchronized boolean claimException(UUID player, String discipline, boolean verifiedWorldChangingQuest) {
        if (!verifiedWorldChangingQuest || exceptionSeatClaimed || seats.containsKey(player)) return false;
        int ordinaryLimit = plugin.getConfig().getInt("progression.saint-seat-limit", 5);
        if (seats.size() != ordinaryLimit) return false;
        seats.put(player, discipline + " (Sixth Seat — World-Changing Exception)");
        exceptionSeatClaimed = true;
        save();
        return true;
    }

    public synchronized int occupied() { return Math.max(0, seats.size() - (exceptionSeatClaimed ? 1 : 0)); }
    public synchronized boolean exceptionSeatClaimed() { return exceptionSeatClaimed; }
    public synchronized Map<UUID, String> seats() { return Map.copyOf(seats); }

    public synchronized void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("exception-seat-claimed", exceptionSeatClaimed);
        seats.forEach((uuid, discipline) -> yaml.set("seats." + uuid, discipline));
        File parent = file.getParentFile();
        try {
            if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create data directory");
            File temp = new File(parent, "saints.yml.tmp");
            yaml.save(temp);
            if (file.exists()) Files.copy(file.toPath(), new File(parent, "saints.yml.bak").toPath(), StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicUnsupported) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not safely save Saint registry: " + ex.getMessage());
        }
    }
}

package com.irondominion.core;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Server-wide Saint seat ledger. A normal sixth seat is never granted. */
public final class SaintRegistry {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, String> seats = new LinkedHashMap<>();

    public SaintRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/saints.yml");
    }

    public synchronized void load() {
        seats.clear();
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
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

    public synchronized int occupied() { return seats.size(); }
    public synchronized Map<UUID, String> seats() { return Map.copyOf(seats); }

    public synchronized void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        seats.forEach((uuid, discipline) -> yaml.set("seats." + uuid, discipline));
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create data directory");
            File temp = new File(file.getParentFile(), "saints.yml.tmp");
            yaml.save(temp);
            if (file.exists() && !file.delete()) throw new IOException("Could not replace Saint registry");
            if (!temp.renameTo(file)) throw new IOException("Could not commit Saint registry");
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not save Saint registry: " + ex.getMessage());
        }
    }
}

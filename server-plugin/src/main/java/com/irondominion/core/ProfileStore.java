package com.irondominion.core;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileStore {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();

    public ProfileStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/profiles.yml");
    }

    public void load() {
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("players");
        if (root == null) return;
        for (String key : root.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection section = root.getConfigurationSection(key);
                if (section == null) continue;
                PlayerProfile profile = new PlayerProfile(uuid, section.getString("username", "Unknown"));
                profile.mainClass(section.getString("main-class", "Unchosen"));
                profile.level(section.getInt("level", 1));
                profile.experience(section.getLong("experience", 0));
                profile.apexDiscipline(section.getString("apex-discipline", ""));
                ConfigurationSection attrs = section.getConfigurationSection("attributes");
                if (attrs != null) for (String name : attrs.getKeys(false)) profile.attributes().put(name, attrs.getInt(name, 1));
                ConfigurationSection skills = section.getConfigurationSection("disciplines");
                if (skills != null) for (String name : skills.getKeys(false)) {
                    ConfigurationSection skill = skills.getConfigurationSection(name);
                    if (skill == null) continue;
                    PlayerProfile.DisciplineProgress progress = new PlayerProfile.DisciplineProgress();
                    progress.level(skill.getInt("level", 1));
                    progress.experience(skill.getLong("experience", 0));
                    progress.rank(skill.getInt("rank", 1));
                    profile.disciplines().put(name, progress);
                }
                profiles.put(uuid, profile);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Skipped malformed player profile key: " + key);
            }
        }
    }

    public PlayerProfile getOrCreate(UUID uuid, String username) {
        PlayerProfile profile = profiles.computeIfAbsent(uuid, id -> new PlayerProfile(id, username));
        profile.username(username);
        return profile;
    }

    public PlayerProfile get(UUID uuid) { return profiles.get(uuid); }
    public int size() { return profiles.size(); }
    public Collection<PlayerProfile> all() { return profiles.values(); }

    public synchronized void saveAll() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (PlayerProfile profile : profiles.values()) {
            String path = "players." + profile.uuid();
            yaml.set(path + ".username", profile.username());
            yaml.set(path + ".main-class", profile.mainClass());
            yaml.set(path + ".level", profile.level());
            yaml.set(path + ".experience", profile.experience());
            yaml.set(path + ".apex-discipline", profile.apexDiscipline());
            for (Map.Entry<String, Integer> attr : profile.attributes().entrySet()) yaml.set(path + ".attributes." + attr.getKey(), attr.getValue());
            for (Map.Entry<String, PlayerProfile.DisciplineProgress> skill : profile.disciplines().entrySet()) {
                String skillPath = path + ".disciplines." + skill.getKey();
                yaml.set(skillPath + ".level", skill.getValue().level());
                yaml.set(skillPath + ".experience", skill.getValue().experience());
                yaml.set(skillPath + ".rank", skill.getValue().rank());
            }
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create data directory");
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not save player profiles: " + ex.getMessage());
        }
    }
}

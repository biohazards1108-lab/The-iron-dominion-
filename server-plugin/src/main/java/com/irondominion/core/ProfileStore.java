package com.irondominion.core;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileStore {
    private static final int CURRENT_SCHEMA = 1;
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private boolean safeToSave = true;

    public ProfileStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/profiles.yml");
    }

    public synchronized void load() {
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        int schema = yaml.getInt("schema-version", 0);
        if (schema > CURRENT_SCHEMA) {
            safeToSave = false;
            plugin.getLogger().severe("Profile data schema " + schema + " is newer than this plugin supports (" + CURRENT_SCHEMA + "). Saving is disabled to prevent data loss.");
            return;
        }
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
                profile.unspentAttributePoints(section.getInt("unspent-attribute-points", 0));
                profile.mana(section.getInt("mana", 100));
                profile.hiddenClass(section.getString("hidden-class", ""));
                profile.discoveredSpells().addAll(section.getStringList("discovered-spells"));
                profile.apexDiscipline(section.getString("apex-discipline", ""));
                ConfigurationSection attrs = section.getConfigurationSection("attributes");
                if (attrs != null) for (String name : attrs.getKeys(false))
                    profile.attributes().put(name, Math.max(1, attrs.getInt(name, 1)));
                ConfigurationSection questProgress = section.getConfigurationSection("quest-progress");
                if (questProgress != null) for (String questId : questProgress.getKeys(false))
                    profile.questProgress().put(questId, Math.max(0, questProgress.getInt(questId, 0)));
                profile.completedQuests().addAll(section.getStringList("completed-quests"));
                profile.discoveredLore().addAll(section.getStringList("discovered-lore"));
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
        plugin.getLogger().info("Loaded " + profiles.size() + " player profiles (schema " + schema + ").");
    }

    public PlayerProfile getOrCreate(UUID uuid, String username) {
        PlayerProfile profile = profiles.computeIfAbsent(uuid, id -> new PlayerProfile(id, username));
        profile.username(username);
        return profile;
    }

    public PlayerProfile get(UUID uuid) { return profiles.get(uuid); }
    public int size() { return profiles.size(); }
    public boolean isSafeToSave() { return safeToSave; }
    public Collection<PlayerProfile> all() { return profiles.values(); }

    /** Call on the server thread: profile objects are mutated by Bukkit event handlers. */
    public synchronized void saveAll() {
        if (!safeToSave) {
            plugin.getLogger().severe("Profile save skipped because the data schema is newer than this plugin supports.");
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("schema-version", CURRENT_SCHEMA);
        for (PlayerProfile profile : profiles.values()) {
            String path = "players." + profile.uuid();
            yaml.set(path + ".username", profile.username());
            yaml.set(path + ".main-class", profile.mainClass());
            yaml.set(path + ".level", profile.level());
            yaml.set(path + ".experience", profile.experience());
            yaml.set(path + ".unspent-attribute-points", profile.unspentAttributePoints());
            yaml.set(path + ".mana", profile.mana());
            yaml.set(path + ".hidden-class", profile.hiddenClass());
            yaml.set(path + ".discovered-spells", profile.discoveredSpells().stream().sorted().toList());
            yaml.set(path + ".apex-discipline", profile.apexDiscipline());
            for (Map.Entry<String, Integer> attr : profile.attributes().entrySet())
                yaml.set(path + ".attributes." + attr.getKey(), attr.getValue());
            for (Map.Entry<String, Integer> quest : profile.questProgress().entrySet())
                yaml.set(path + ".quest-progress." + quest.getKey(), quest.getValue());
            yaml.set(path + ".completed-quests", profile.completedQuests().stream().sorted().toList());
            yaml.set(path + ".discovered-lore", profile.discoveredLore().stream().sorted().toList());
            for (Map.Entry<String, PlayerProfile.DisciplineProgress> skill : profile.disciplines().entrySet()) {
                String skillPath = path + ".disciplines." + skill.getKey();
                yaml.set(skillPath + ".level", skill.getValue().level());
                yaml.set(skillPath + ".experience", skill.getValue().experience());
                yaml.set(skillPath + ".rank", skill.getValue().rank());
            }
        }
        File parent = file.getParentFile();
        try {
            if (parent != null && !parent.exists() && !parent.mkdirs())
                throw new IOException("Could not create data directory");
            File temp = new File(parent, "profiles.yml.tmp");
            yaml.save(temp);
            if (file.exists()) {
                File backup = new File(parent, "profiles.yml.bak");
                Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicUnsupported) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not safely save player profiles: " + ex.getMessage());
        }
    }
}

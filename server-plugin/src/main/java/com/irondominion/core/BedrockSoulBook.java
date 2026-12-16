package com.irondominion.core;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.List;

/** Native touchscreen UI for Floodgate players. No inventory/right-click dependency. */
public final class BedrockSoulBook {
    private final JavaPlugin plugin;
    private final ProfileStore profiles;

    public BedrockSoulBook(JavaPlugin plugin, ProfileStore profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
    }

    public boolean isBedrock(Player player) {
        try {
            FloodgateApi api = FloodgateApi.getInstance();
            return api != null && api.isFloodgatePlayer(player.getUniqueId());
        } catch (RuntimeException ex) {
            plugin.getLogger().warning("Floodgate API unavailable; using Java Soul Book UI: " + ex.getMessage());
            return false;
        }
    }

    public void open(Player player) { showHome(player); }

    private void showHome(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        SimpleForm form = SimpleForm.builder()
            .title("§5§lARCANE SOUL BOOK")
            .content("§d" + profile.username() + "\n§7Level " + profile.level()
                + "  •  " + profile.mainClass() + "\n§7Choose a page:")
            .button("Soul Profile").button("Choose Main Class").button("Disciplines")
            .button("Attributes").button("Spellbook").button("Quests")
            .button("Lore Archive").button("Saint Registry")
            .validResultHandler(response -> run(player, () -> {
                switch (response.clickedButtonId()) {
                    case 0 -> showProfile(player);
                    case 1 -> showMainClasses(player);
                    case 2 -> showDisciplines(player, 0);
                    case 3 -> showAttributes(player);
                    case 4 -> showSpellbook(player);
                    case 5 -> showQuests(player);
                    case 6 -> showLoreArchive(player);
                    case 7 -> showSaints(player);
                    default -> { }
                }
            })).build();
        send(player, form);
    }

    private void showProfile(Player player) {
        PlayerProfile p = profiles.getOrCreate(player.getUniqueId(), player.getName());
        SimpleForm form = SimpleForm.builder().title("§5Soul Profile")
            .content("§fMain Class: §d" + p.mainClass()
                + "\n§fLevel: §d" + p.level()
                + "\n§fXP: §d" + p.experience() + " / " + PlayerProfile.experienceRequired(p.level())
                + "\n§fApex: §d" + (p.apexDiscipline().isBlank() ? "Not selected" : p.apexDiscipline())
                + "\n§fDisciplines awakened: §d" + p.disciplines().size())
            .button("Back")
            .validResultHandler(response -> run(player, () -> showHome(player))).build();
        send(player, form);
    }

    private void showMainClasses(Player player) {
        PlayerProfile p = profiles.getOrCreate(player.getUniqueId(), player.getName());
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Choose Main Class")
            .content(p.mainClass().equals("Unchosen")
                ? "§7Choose carefully. Your Main Class is a one-time choice."
                : "§cYour Main Class is already locked: §f" + p.mainClass());
        for (String name : MainClassRegistry.all()) builder.button(name);
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            if (id == MainClassRegistry.all().size()) { showHome(player); return; }
            if (id < 0 || id >= MainClassRegistry.all().size()) return;
            if (!p.mainClass().equals("Unchosen")) { showMainClasses(player); return; }
            String selected = MainClassRegistry.all().get(id);
            p.mainClass(selected);
            player.sendMessage(ChatColor.GREEN + "Your Main Class is now " + selected + ".");
            showHome(player);
        }));
        send(player, builder.build());
    }

    private void showDisciplines(Player player, int page) {
        List<String> all = DisciplineRegistry.all();
        int pageSize = 10;
        int start = page * pageSize;
        int end = Math.min(all.size(), start + pageSize);
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Disciplines")
            .content("§7Page " + (page + 1) + " of " + ((all.size() + pageSize - 1) / pageSize)
                + "\n§7Choose a discipline to view its progress.");
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        for (int i = start; i < end; i++) {
            String name = all.get(i);
            PlayerProfile.DisciplineProgress progress = profile.disciplines().get(name);
            builder.button(name + (progress == null ? " • Unawakened" : " • Lv." + progress.level()
                + " • " + ProgressionService.RANKS[progress.rank() - 1]));
        }
        if (page > 0) builder.button("Previous Page");
        if (end < all.size()) builder.button("Next Page");
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            int count = end - start;
            if (id >= 0 && id < count) { showDisciplineDetail(player, all.get(start + id)); return; }
            int cursor = count;
            if (page > 0 && id == cursor++) { showDisciplines(player, page - 1); return; }
            if (end < all.size() && id == cursor) { showDisciplines(player, page + 1); return; }
            showHome(player);
        }));
        send(player, builder.build());
    }

    private void showDisciplineDetail(Player player, String name) {
        PlayerProfile p = profiles.getOrCreate(player.getUniqueId(), player.getName());
        PlayerProfile.DisciplineProgress progress = p.disciplines().get(name);
        String details = progress == null ? "Not awakened yet. Earn experience through relevant gameplay."
            : "Level " + progress.level() + "\nRank " + ProgressionService.RANKS[progress.rank() - 1]
                + "\nXP " + progress.experience() + " / " + PlayerProfile.DisciplineProgress.experienceRequired(progress.level());
        SimpleForm form = SimpleForm.builder().title("§5" + name).content("§7" + details)
            .button(p.apexDiscipline().equals(name) ? "Current Apex Specialization" : "Set as Apex Specialization")
            .button("Back to Disciplines")
            .validResultHandler(response -> run(player, () -> {
                if (response.clickedButtonId() == 0 && !p.apexDiscipline().equals(name)) {
                    if (progression().selectApex(p, name))
                        player.sendMessage(ChatColor.LIGHT_PURPLE + name + " is now your Apex Specialization.");
                }
                showDisciplines(player, DisciplineRegistry.all().indexOf(name) / 10);
            })).build();
        send(player, form);
    }

    private void showQuests(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<QuestRegistry.QuestDefinition> available = ((IronDominionPlugin) plugin).quests().available(profile);
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Quest Journal")
            .content("§7Completed: §d" + profile.completedQuests().size()
                + "\n§7Available: §d" + available.size());
        for (QuestRegistry.QuestDefinition quest : available) {
            int progress = profile.questProgress().getOrDefault(quest.id(), 0);
            builder.button(quest.title() + " • " + progress + "/" + quest.target());
        }
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            if (id >= 0 && id < available.size()) {
                QuestRegistry.QuestDefinition quest = available.get(id);
                int progress = profile.questProgress().getOrDefault(quest.id(), 0);
                showReserved(player, quest.title(), quest.description() + "\\nProgress: " + progress + "/" + quest.target());
            } else showHome(player);
        }));
        send(player, builder.build());
    }

    private void showSpellbook(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<SpellRegistry.SpellDefinition> unlocked = SpellRegistry.all().stream()
            .filter(spell -> profile.discoveredSpells().contains(spell.id())).toList();
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Spellbook")
            .content("§7Mana: §b" + profile.mana() + "/100\\n§7Choose a discovered spell to cast.");
        for (SpellRegistry.SpellDefinition spell : unlocked)
            builder.button(spell.name() + " • " + spell.manaCost() + " mana");
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            if (id >= 0 && id < unlocked.size()) {
                SpellRegistry.SpellDefinition spell = unlocked.get(id);
                SpellService.CastResult result = ((IronDominionPlugin) plugin).spells().cast(player, spell.id());
                switch (result) {
                    case SUCCESS -> player.sendMessage(ChatColor.LIGHT_PURPLE + "You cast " + spell.name() + ".");
                    case NOT_ENOUGH_MANA -> player.sendMessage(ChatColor.AQUA + "Not enough mana.");
                    case COOLDOWN -> player.sendMessage(ChatColor.YELLOW + "That spell is still recovering.");
                    case NOT_DISCOVERED -> player.sendMessage(ChatColor.RED + "You have not discovered that spell.");
                    default -> player.sendMessage(ChatColor.RED + "The spell could not be cast.");
                }
                showSpellbook(player);
            } else showHome(player);
        }));
        send(player, builder.build());
    }

    private void showLoreArchive(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<LoreRegistry.LoreFragment> entries = LoreRegistry.all().stream()
            .filter(fragment -> fragment.publicEntry() || profile.discoveredLore().contains(fragment.id()))
            .toList();
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Lore Archive")
            .content("§7Public chronicles and fragments you have discovered.");
        for (LoreRegistry.LoreFragment fragment : entries) builder.button(fragment.title());
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            if (id >= 0 && id < entries.size()) showLoreDetail(player, entries.get(id));
            else showHome(player);
        }));
        send(player, builder.build());
    }

    private void showLoreDetail(Player player, LoreRegistry.LoreFragment fragment) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        if (profile.discoveredLore().add(fragment.id()))
            ((IronDominionPlugin) plugin).quests().advance(player, QuestRegistry.Objective.LORE_STUDIED, 1);
        SimpleForm form = SimpleForm.builder().title("§5" + fragment.title())
            .content("§6" + fragment.volume() + "\\n\\n§7" + fragment.text())
            .button("Back to Lore Archive")
            .validResultHandler(response -> run(player, () -> showLoreArchive(player))).build();
        send(player, form);
    }

    private void showAttributes(Player player) {
        PlayerProfile p = profiles.getOrCreate(player.getUniqueId(), player.getName());
        SimpleForm.Builder builder = SimpleForm.builder().title("§5Attributes & Training")
            .content("§7Unspent points: §d" + p.unspentAttributePoints()
                + "\\n§7Select an attribute to train. Each point adds +1; maximum 100.");
        for (java.util.Map.Entry<String, Integer> entry : p.attributes().entrySet())
            builder.button(entry.getKey() + " • " + entry.getValue());
        builder.button("Back");
        builder.validResultHandler(response -> run(player, () -> {
            int id = response.clickedButtonId();
            if (id >= 0 && id < p.attributes().size()) {
                String attribute = new java.util.ArrayList<>(p.attributes().keySet()).get(id);
                if (p.trainAttribute(attribute))
                    player.sendMessage(ChatColor.GREEN + attribute + " increased to " + p.attributes().get(attribute) + ".");
                else player.sendMessage(ChatColor.RED + "You need an unspent attribute point. Points are earned when your player level increases.");
                showAttributes(player);
            } else showHome(player);
        }));
        send(player, builder.build());
    }

    private void showSaints(Player player) {
        StringBuilder content = new StringBuilder("§7Occupied Saint seats: §d")
            .append(saints().occupied()).append(" / ")
            .append(plugin.getConfig().getInt("progression.saint-seat-limit", 5))
            .append("\\n§7The sixth seat is sealed behind a hidden world-changing quest.\\n\\n");
        if (saints().seats().isEmpty()) content.append("§8No Saints have been recorded.");
        else {
            for (java.util.Map.Entry<java.util.UUID, String> entry : saints().seats().entrySet()) {
                String name = plugin.getServer().getOfflinePlayer(entry.getKey()).getName();
                if (name == null || name.isBlank()) name = entry.getKey().toString().substring(0, 8);
                content.append("§6✦ ").append(name).append(" §7— §d").append(entry.getValue()).append("\\n");
            }
        }
        SimpleForm form = SimpleForm.builder().title("§5Saint Registry").content(content.toString())
            .button("Back").validResultHandler(response -> run(player, () -> showHome(player))).build();
        send(player, form);
    }

    private void showReserved(Player player, String title, String description) {
        SimpleForm form = SimpleForm.builder().title("§5" + title).content("§7" + description)
            .button("Back").validResultHandler(response -> run(player, () -> showHome(player))).build();
        send(player, form);
    }

    private ProgressionService progression() { return ((IronDominionPlugin) plugin).progression(); }
    private SaintRegistry saints() { return ((IronDominionPlugin) plugin).saints(); }

    private void send(Player player, SimpleForm form) {
        try { FloodgateApi.getInstance().sendForm(player.getUniqueId(), form); }
        catch (RuntimeException ex) {
            plugin.getLogger().warning("Could not open Bedrock Soul Book for " + player.getName() + ": " + ex.getMessage());
            player.sendMessage(ChatColor.RED + "Soul Book forms are unavailable. Try /soulbook again.");
        }
    }

    private void run(Player player, Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) task.run();
        });
    }
}

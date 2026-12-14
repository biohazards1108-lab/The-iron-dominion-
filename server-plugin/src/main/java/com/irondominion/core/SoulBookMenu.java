package com.irondominion.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class SoulBookMenu implements Listener {
    private final IronDominionPlugin plugin;
    private final ProfileStore profiles;

    public SoulBookMenu(IronDominionPlugin plugin, ProfileStore profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
    }

    public void open(Player player) {
        if (plugin.bedrockSoulBook().isBedrock(player)) {
            plugin.bedrockSoulBook().open(player);
            return;
        }
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        MenuHolder holder = new MenuHolder("home");
        Inventory inventory = Bukkit.createInventory(holder, 54,
                ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "ARCANE SOUL BOOK");
        holder.inventory = inventory;
        ItemStack border = item(Material.PURPLE_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < 54; slot++) inventory.setItem(slot, border);

        inventory.setItem(4, item(Material.ENCHANTED_BOOK, ChatColor.LIGHT_PURPLE + "Your Soul Record",
                List.of(ChatColor.GRAY + profile.username(), ChatColor.GRAY + "Level " + profile.level(),
                        ChatColor.GRAY + profile.mainClass())));
        inventory.setItem(10, item(Material.PLAYER_HEAD, ChatColor.GOLD + "Soul Profile",
                List.of(ChatColor.GRAY + "View your identity and progression.")));
        inventory.setItem(12, item(Material.IRON_SWORD, ChatColor.RED + "Main Class",
                List.of(ChatColor.GRAY + "Current: " + profile.mainClass(), ChatColor.YELLOW + "One main class only.")));
        inventory.setItem(14, item(Material.ENCHANTED_BOOK, ChatColor.AQUA + "Disciplines",
                List.of("" + ChatColor.GRAY + profile.disciplines().size() + " disciplines discovered.")));
        inventory.setItem(16, item(Material.ARMOR_STAND, ChatColor.GREEN + "Training & Attributes",
                List.of(ChatColor.GRAY + "Eight core attributes and training.")));
        inventory.setItem(28, item(Material.BLAZE_POWDER, ChatColor.LIGHT_PURPLE + "Spellbook",
                List.of(ChatColor.GRAY + "Discovered spells and spell research.")));
        inventory.setItem(30, item(Material.WRITABLE_BOOK, ChatColor.YELLOW + "Quests",
                List.of(ChatColor.GRAY + "Quest journal and objectives.")));
        inventory.setItem(32, item(Material.BOOKSHELF, ChatColor.BLUE + "Lore Archive",
                List.of(ChatColor.GRAY + "Chronicles, tomes and research.")));
        inventory.setItem(34, item(Material.NETHER_STAR, ChatColor.GOLD + "Saint Registry",
                List.of(ChatColor.GRAY + "Five server-wide Saint seats.")));
        inventory.setItem(49, item(Material.BARRIER, ChatColor.RED + "Close",
                List.of(ChatColor.GRAY + "Close this book.")));
        player.openInventory(inventory);
    }

    private void openMainClasses(Player player, PlayerProfile profile) {
        MenuHolder holder = new MenuHolder("main-classes");
        Inventory inventory = Bukkit.createInventory(holder, 54, ChatColor.DARK_PURPLE + "Choose Your Main Class");
        holder.inventory = inventory;
        int[] slots = {10,11,12,13,14,15,16,19,20,21,22,23};
        for (int i = 0; i < MainClassRegistry.all().size(); i++) {
            String name = MainClassRegistry.all().get(i);
            inventory.setItem(slots[i], item(Material.ENCHANTED_BOOK, ChatColor.LIGHT_PURPLE + name,
                List.of(ChatColor.GRAY + "A core role that shapes your journey.",
                    ChatColor.YELLOW + (profile.mainClass().equals("Unchosen") ? "Click to choose" :
                        (profile.mainClass().equals(name) ? "Your chosen class" : "Your Main Class is already locked.")))));
        }
        inventory.setItem(49, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openProfile(Player player, PlayerProfile profile) {
        MenuHolder holder = new MenuHolder("profile");
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + "Soul Profile");
        holder.inventory = inventory;
        inventory.setItem(10, item(Material.PLAYER_HEAD, ChatColor.GOLD + profile.username(),
                List.of(ChatColor.GRAY + "Main Class: " + profile.mainClass(),
                        ChatColor.GRAY + "Level: " + profile.level(),
                        ChatColor.GRAY + "XP: " + profile.experience() + " / " + PlayerProfile.experienceRequired(profile.level()))));
        inventory.setItem(12, item(Material.NETHER_STAR, ChatColor.LIGHT_PURPLE + "Apex Specialization",
                List.of(ChatColor.GRAY + (profile.apexDiscipline().isBlank() ? "Not selected" : profile.apexDiscipline()))));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openAttributes(Player player, PlayerProfile profile) {
        MenuHolder holder = new MenuHolder("attributes");
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + "Attributes · Points " + profile.unspentAttributePoints());
        holder.inventory = inventory;
        Material[] icons = {Material.IRON_SWORD, Material.FEATHER, Material.GOLDEN_APPLE, Material.BOOK,
                Material.ENCHANTED_BOOK, Material.CROSSBOW, Material.SHIELD, Material.EMERALD};
        int slot = 0;
        for (Map.Entry<String, Integer> entry : profile.attributes().entrySet()) {
            inventory.setItem(slot++, item(icons[Math.min(slot - 1, icons.length - 1)],
                    ChatColor.AQUA + entry.getKey(), List.of(ChatColor.GRAY + "Value: " + entry.getValue(), ChatColor.YELLOW + "Click to train (+1)", ChatColor.GRAY + "Maximum: 100")));
        }
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openDisciplines(Player player, int page) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<String> all = DisciplineRegistry.all();
        int pageSize = 45;
        int start = page * pageSize;
        int end = Math.min(all.size(), start + pageSize);
        MenuHolder holder = new MenuHolder("disciplines:" + page);
        Inventory inventory = Bukkit.createInventory(holder, 54, ChatColor.DARK_PURPLE + "Disciplines · " + (page + 1));
        holder.inventory = inventory;
        for (int i = start; i < end; i++) {
            String name = all.get(i);
            PlayerProfile.DisciplineProgress progress = profile.disciplines().get(name);
            List<String> lore = progress == null
                ? List.of(ChatColor.GRAY + "Not yet awakened.", ChatColor.YELLOW + "Earn XP through relevant gameplay.")
                : List.of(ChatColor.GRAY + "Level " + progress.level(),
                    ChatColor.GRAY + "Rank " + ProgressionService.RANKS[progress.rank() - 1],
                    ChatColor.GRAY + "XP " + progress.experience() + " / " + PlayerProfile.DisciplineProgress.experienceRequired(progress.level()),
                    ChatColor.YELLOW + "Click to inspect.");
            inventory.setItem(i - start, item(Material.ENCHANTED_BOOK, ChatColor.LIGHT_PURPLE + name, lore));
        }
        if (page > 0) inventory.setItem(45, item(Material.ARROW, ChatColor.YELLOW + "Previous Page", List.of()));
        if (end < all.size()) inventory.setItem(53, item(Material.ARROW, ChatColor.YELLOW + "Next Page", List.of()));
        inventory.setItem(49, item(Material.BARRIER, ChatColor.RED + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openDisciplineDetail(Player player, String name, int page) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        PlayerProfile.DisciplineProgress progress = profile.disciplines().get(name);
        MenuHolder holder = new MenuHolder("discipline-detail:" + page + ":" + name);
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + name);
        holder.inventory = inventory;
        inventory.setItem(11, item(Material.ENCHANTED_BOOK, ChatColor.LIGHT_PURPLE + name,
            progress == null
                ? List.of(ChatColor.GRAY + "Unawakened", ChatColor.GRAY + "Relevant gameplay begins your progress.")
                : List.of(ChatColor.GRAY + "Level " + progress.level(),
                    ChatColor.GRAY + "Rank " + ProgressionService.RANKS[progress.rank() - 1],
                    ChatColor.GRAY + "XP " + progress.experience() + " / " + PlayerProfile.DisciplineProgress.experienceRequired(progress.level()))));
        boolean selected = profile.apexDiscipline().equals(name);
        inventory.setItem(15, item(Material.NETHER_STAR,
            selected ? ChatColor.GOLD + "Your Apex Specialization" : ChatColor.LIGHT_PURPLE + "Choose as Apex",
            List.of(ChatColor.GRAY + (selected ? "This is your chosen Apex path." : "Your Apex choice is permanent."))));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back to Disciplines", List.of()));
        player.openInventory(inventory);
    }

    private void openLoreArchive(Player player, int page) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<LoreRegistry.LoreFragment> entries = LoreRegistry.all().stream()
            .filter(fragment -> fragment.publicEntry() || profile.discoveredLore().contains(fragment.id()))
            .toList();
        int pageSize = 45;
        int start = page * pageSize;
        int end = Math.min(entries.size(), start + pageSize);
        MenuHolder holder = new MenuHolder("lore:" + page);
        Inventory inventory = Bukkit.createInventory(holder, 54, ChatColor.DARK_PURPLE + "Lore Archive · " + (page + 1));
        holder.inventory = inventory;
        for (int i = start; i < end; i++) {
            LoreRegistry.LoreFragment fragment = entries.get(i);
            inventory.setItem(i - start, item(Material.WRITTEN_BOOK,
                ChatColor.LIGHT_PURPLE + fragment.title(),
                List.of(ChatColor.GOLD + fragment.volume(),
                    ChatColor.GRAY + "A fragment preserved in the archive.",
                    ChatColor.YELLOW + "Click to read.")));
        }
        if (page > 0) inventory.setItem(45, item(Material.ARROW, ChatColor.YELLOW + "Previous Page", List.of()));
        if (end < entries.size()) inventory.setItem(53, item(Material.ARROW, ChatColor.YELLOW + "Next Page", List.of()));
        inventory.setItem(49, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openLoreDetail(Player player, LoreRegistry.LoreFragment fragment, int page) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        if (profile.discoveredLore().add(fragment.id()))
            plugin.quests().advance(player, QuestRegistry.Objective.LORE_STUDIED, 1);
        MenuHolder holder = new MenuHolder("lore-detail:" + page);
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + fragment.title());
        holder.inventory = inventory;
        inventory.setItem(13, item(Material.WRITTEN_BOOK,
            ChatColor.LIGHT_PURPLE + fragment.title(),
            wrapLore(fragment.volume() + " — " + fragment.text(), 42)));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back to Archive", List.of()));
        player.openInventory(inventory);
    }

    private List<String> wrapLore(String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            if (line.length() + word.length() + 1 > width && !line.isEmpty()) {
                lines.add(ChatColor.GRAY + line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        if (!line.isEmpty()) lines.add(ChatColor.GRAY + line.toString());
        return lines;
    }

    private void openQuests(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        List<QuestRegistry.QuestDefinition> available = plugin.quests().available(profile);
        MenuHolder holder = new MenuHolder("quests");
        Inventory inventory = Bukkit.createInventory(holder, 54, ChatColor.DARK_PURPLE + "Quest Journal");
        holder.inventory = inventory;
        int slot = 0;
        for (QuestRegistry.QuestDefinition quest : available) {
            if (slot >= 45) break;
            int progress = profile.questProgress().getOrDefault(quest.id(), 0);
            inventory.setItem(slot++, item(Material.WRITABLE_BOOK, ChatColor.GOLD + quest.title(),
                List.of(ChatColor.GRAY + quest.description(),
                    ChatColor.AQUA + "Progress: " + progress + "/" + quest.target(),
                    ChatColor.GRAY + "Reward: " + quest.rewardXp() + " Dominion XP")));
        }
        if (available.isEmpty()) inventory.setItem(22, item(Material.ENCHANTED_BOOK,
            ChatColor.LIGHT_PURPLE + "No active quests", List.of(ChatColor.GRAY + "Your next chapter awaits.")));
        inventory.setItem(49, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openSpellbook(Player player) {
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        MenuHolder holder = new MenuHolder("spellbook");
        Inventory inventory = Bukkit.createInventory(holder, 27,
            ChatColor.DARK_PURPLE + "Spellbook · Mana " + profile.mana() + "/100");
        holder.inventory = inventory;
        int slot = 0;
        for (SpellRegistry.SpellDefinition spell : SpellRegistry.all()) {
            if (!profile.discoveredSpells().contains(spell.id())) continue;
            inventory.setItem(slot++, item(Material.BLAZE_POWDER, ChatColor.LIGHT_PURPLE + spell.name(),
                List.of(ChatColor.GOLD + spell.school(),
                    ChatColor.GRAY + spell.description(),
                    ChatColor.AQUA + "Mana: " + spell.manaCost(),
                    ChatColor.GRAY + "Cooldown: " + spell.cooldownSeconds() + "s",
                    ChatColor.YELLOW + "Click to cast · /cast " + spell.id())));
        }
        if (slot == 0) inventory.setItem(13, item(Material.BOOK,
            ChatColor.GRAY + "No spells discovered", List.of(ChatColor.GRAY + "Study tomes, complete quests and explore to find magic.")));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openSaintRegistry(Player player) {
        MenuHolder holder = new MenuHolder("saint-registry");
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + "Saint Registry");
        holder.inventory = inventory;
        int slot = 0;
        for (Map.Entry<java.util.UUID, String> entry : plugin.saints().seats().entrySet()) {
            if (slot >= 18) break;
            String name = plugin.getServer().getOfflinePlayer(entry.getKey()).getName();
            if (name == null || name.isBlank()) name = entry.getKey().toString().substring(0, 8);
            inventory.setItem(slot++, item(Material.NETHER_STAR, ChatColor.GOLD + name,
                List.of(ChatColor.LIGHT_PURPLE + entry.getValue(),
                    ChatColor.GRAY + "A name recorded in Dominion history.")));
        }
        if (slot == 0) inventory.setItem(13, item(Material.BOOK,
            ChatColor.GRAY + "No Saints recorded yet", List.of(ChatColor.GRAY + "The first seat remains unclaimed.")));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openComingSoon(Player player, String section) {
        MenuHolder holder = new MenuHolder("coming-soon");
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + section);
        holder.inventory = inventory;
        inventory.setItem(13, item(Material.AMETHYST_SHARD, ChatColor.LIGHT_PURPLE + "Research in progress",
                List.of(ChatColor.GRAY + "This system is reserved in the Soul Book.",
                        ChatColor.GRAY + "Its mechanics will be activated in a later module.")));
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() != event.getView().getTopInventory()) return;
        int slot = event.getRawSlot();
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());

        if (holder.page.equals("home")) {
            switch (slot) {
                case 10 -> openProfile(player, profile);
                case 12 -> openMainClasses(player, profile);
                case 14 -> openDisciplines(player, 0);
                case 16 -> openAttributes(player, profile);
                case 28 -> openSpellbook(player);
                case 30 -> openQuests(player);
                case 32 -> openLoreArchive(player, 0);
                case 34 -> openSaintRegistry(player);
                case 49 -> player.closeInventory();
                default -> { }
            }
        } else if (holder.page.equals("main-classes")) {
            int[] slots = {10,11,12,13,14,15,16,19,20,21,22,23};
            for (int i = 0; i < slots.length; i++) {
                if (slot != slots[i]) continue;
                if (!profile.mainClass().equals("Unchosen")) {
                    player.sendMessage(ChatColor.RED + "Your Main Class is already chosen: " + profile.mainClass() + ".");
                    return;
                }
                String chosen = MainClassRegistry.all().get(i);
                profile.mainClass(chosen);
                player.sendMessage(ChatColor.GREEN + "Your Main Class is now " + chosen + ".");
                open(player);
                return;
            }
            if (slot == 49) open(player);
        } else if (holder.page.equals("spellbook")) {
            if (slot == 22) { open(player); return; }
            List<SpellRegistry.SpellDefinition> unlocked = SpellRegistry.all().stream()
                .filter(spell -> profile.discoveredSpells().contains(spell.id())).toList();
            if (slot >= 0 && slot < unlocked.size()) {
                SpellRegistry.SpellDefinition spell = unlocked.get(slot);
                SpellService.CastResult result = plugin.spells().cast(player, spell.id());
                player.sendMessage(switch (result) {
                    case SUCCESS -> ChatColor.LIGHT_PURPLE + "You cast " + spell.name() + ".";
                    case NOT_ENOUGH_MANA -> ChatColor.AQUA + "Not enough mana.";
                    case COOLDOWN -> ChatColor.YELLOW + "That spell is still recovering.";
                    case NOT_DISCOVERED -> ChatColor.RED + "You have not discovered that spell.";
                    default -> ChatColor.RED + "The spell could not be cast.";
                });
                openSpellbook(player);
            }
        } else if (holder.page.equals("attributes")) {
            if (slot == 22) { open(player); return; }
            if (slot >= 0 && slot < 8) {
                String attribute = new ArrayList<>(profile.attributes().keySet()).get(slot);
                boolean trained = profile.trainAttribute(attribute);
                player.sendMessage(trained
                    ? ChatColor.GREEN + attribute + " increased. Unspent points: " + profile.unspentAttributePoints() + "."
                    : ChatColor.RED + "You need an unspent attribute point, and attributes cannot exceed 100.");
                openAttributes(player, profile);
            }
        } else if (holder.page.equals("saint-registry")) {
            if (slot == 22) open(player);
        } else if (holder.page.startsWith("lore:")) {
            int page = Integer.parseInt(holder.page.substring("lore:".length()));
            PlayerProfile loreProfile = profiles.getOrCreate(player.getUniqueId(), player.getName());
            List<LoreRegistry.LoreFragment> entries = LoreRegistry.all().stream()
                .filter(fragment -> fragment.publicEntry() || loreProfile.discoveredLore().contains(fragment.id()))
                .toList();
            int start = page * 45;
            if (slot == 49) { open(player); return; }
            if (slot == 45 && page > 0) { openLoreArchive(player, page - 1); return; }
            if (slot == 53 && start + 45 < entries.size()) { openLoreArchive(player, page + 1); return; }
            if (slot >= 0 && slot < 45 && start + slot < entries.size())
                openLoreDetail(player, entries.get(start + slot), page);
        } else if (holder.page.startsWith("lore-detail:")) {
            int page = Integer.parseInt(holder.page.substring("lore-detail:".length()));
            if (slot == 22) openLoreArchive(player, page);
        } else if (holder.page.startsWith("disciplines:")) {
            int page = Integer.parseInt(holder.page.substring("disciplines:".length()));
            if (slot == 49) { open(player); return; }
            if (slot == 45 && page > 0) { openDisciplines(player, page - 1); return; }
            if (slot == 53 && (page + 1) * 45 < DisciplineRegistry.all().size()) { openDisciplines(player, page + 1); return; }
            if (slot >= 0 && slot < 45) {
                int index = page * 45 + slot;
                if (index < DisciplineRegistry.all().size()) openDisciplineDetail(player, DisciplineRegistry.all().get(index), page);
            }
        } else if (holder.page.startsWith("discipline-detail:")) {
            String[] parts = holder.page.split(":", 3);
            int page = Integer.parseInt(parts[1]);
            String discipline = parts[2];
            if (slot == 15) {
                boolean selected = progression().selectApex(profile, discipline);
                player.sendMessage(selected
                    ? ChatColor.LIGHT_PURPLE + discipline + " is now your Apex Specialization."
                    : ChatColor.RED + "Your Apex Specialization has already been chosen and cannot be changed.");
                openDisciplineDetail(player, discipline, page);
            } else if (slot == 22) openDisciplines(player, page);
        } else if (slot == 22 || slot == 49) {
            open(player);
        }
    }

    private ProgressionService progression() { return plugin.progression(); }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(new ArrayList<>(lore));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static final class MenuHolder implements InventoryHolder {
        private final String page;
        private Inventory inventory;
        private MenuHolder(String page) { this.page = page; }
        @Override public Inventory getInventory() { return inventory; }
    }
}

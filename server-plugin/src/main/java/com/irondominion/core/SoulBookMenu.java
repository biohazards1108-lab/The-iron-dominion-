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
        Inventory inventory = Bukkit.createInventory(holder, 27, ChatColor.DARK_PURPLE + "Attributes & Training");
        holder.inventory = inventory;
        Material[] icons = {Material.IRON_SWORD, Material.FEATHER, Material.GOLDEN_APPLE, Material.BOOK,
                Material.ENCHANTED_BOOK, Material.CROSSBOW, Material.SHIELD, Material.EMERALD};
        int slot = 0;
        for (Map.Entry<String, Integer> entry : profile.attributes().entrySet()) {
            inventory.setItem(slot++, item(icons[Math.min(slot - 1, icons.length - 1)],
                    ChatColor.AQUA + entry.getKey(), List.of(ChatColor.GRAY + "Value: " + entry.getValue())));
        }
        inventory.setItem(22, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
    }

    private void openDisciplines(Player player, PlayerProfile profile) {
        MenuHolder holder = new MenuHolder("disciplines");
        Inventory inventory = Bukkit.createInventory(holder, 54, ChatColor.DARK_PURPLE + "Disciplines");
        holder.inventory = inventory;
        if (profile.disciplines().isEmpty()) {
            inventory.setItem(22, item(Material.BOOK, ChatColor.GRAY + "No disciplines awakened yet",
                    List.of(ChatColor.GRAY + "Discover disciplines through gameplay and quests.")));
        } else {
            int slot = 0;
            for (Map.Entry<String, PlayerProfile.DisciplineProgress> entry : profile.disciplines().entrySet()) {
                if (slot >= 45) break;
                PlayerProfile.DisciplineProgress progress = entry.getValue();
                inventory.setItem(slot++, item(Material.ENCHANTED_BOOK, ChatColor.LIGHT_PURPLE + entry.getKey(),
                        List.of(ChatColor.GRAY + "Level " + progress.level(), ChatColor.GRAY + "Rank " + progress.rank(),
                                ChatColor.GRAY + "XP " + progress.experience())));
            }
        }
        inventory.setItem(49, item(Material.ARROW, ChatColor.YELLOW + "Back", List.of()));
        player.openInventory(inventory);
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
                case 14 -> openDisciplines(player, profile);
                case 16 -> openAttributes(player, profile);
                case 28 -> openComingSoon(player, "Spellbook");
                case 30 -> openQuests(player);
                case 32 -> openComingSoon(player, "Lore Archive");
                case 34 -> openComingSoon(player, "Saint Registry");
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
        } else if (slot == 22 || slot == 49) {
            open(player);
        }
    }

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

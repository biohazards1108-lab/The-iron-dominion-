package com.irondominion.core;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class IronDominionPlugin extends JavaPlugin implements Listener {
    private ProfileStore profiles;
    private SoulBookMenu soulBook;
    private SaintRegistry saints;
    private ProgressionService progression;
    private BedrockSoulBook bedrockSoulBook;
    private QuestService quests;
    private SpellService spells;
    private HiddenClassService hiddenClasses;
    private NamespacedKey soulBookKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        soulBookKey = new NamespacedKey(this, "arcane_soul_book");
        profiles = new ProfileStore(this);
        profiles.load();
        if (!profiles.isSafeToSave()) {
            getLogger().severe("Iron Dominion Core is disabling itself because player data uses a newer schema. Do not downgrade or overwrite the data file.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saints = new SaintRegistry(this);
        saints.load();
        progression = new ProgressionService(profiles, saints);
        bedrockSoulBook = new BedrockSoulBook(this, profiles);
        quests = new QuestService(this, profiles, progression, saints);
        spells = new SpellService(this, profiles);
        hiddenClasses = new HiddenClassService(this, profiles);
        soulBook = new SoulBookMenu(this, profiles);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(soulBook, this);
        getServer().getPluginManager().registerEvents(hiddenClasses, this);
        getServer().getPluginManager().registerEvents(new ActivityProgressListener(progression, profiles, quests), this);
        getServer().getPluginManager().registerEvents(new SpellDiscoveryListener(profiles), this);

        if (getCommand("soulbook") != null) getCommand("soulbook").setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command is for players.");
                return true;
            }
            soulBook.open(player);
            return true;
        });
        if (getCommand("dominion") != null) getCommand("dominion").setExecutor(new DominionCommand(this, profiles, progression, saints));
        if (getCommand("cast") != null) getCommand("cast").setExecutor(new CastCommand(spells));
        if (getCommand("glitch") != null) getCommand("glitch").setExecutor(new GlitchCommand(hiddenClasses));

        long saveTicks = Math.max(20L, getConfig().getLong("storage.autosave-seconds", 60L) * 20L);
        Bukkit.getScheduler().runTaskTimer(this, () -> { profiles.saveAll(); saints.save(); }, saveTicks, saveTicks);
        Bukkit.getScheduler().runTaskTimer(this, spells::regenerateOnline, 40L, 40L);
        Bukkit.getScheduler().runTaskTimer(this, hiddenClasses::applyPersistentEffects, 100L, 100L);
        getLogger().info("Iron Dominion Core enabled. Player profiles loaded: " + profiles.size());
    }

    @Override
    public void onDisable() {
        if (profiles != null) profiles.saveAll();
        if (saints != null) saints.save();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        profiles.getOrCreate(player.getUniqueId(), player.getName());
        if (getConfig().getBoolean("soul-book.open-on-first-join", true)
                && !player.getInventory().containsAtLeast(createSoulBook(), 1)) {
            Bukkit.getScheduler().runTask(this, () -> {
                if (player.isOnline()) player.getInventory().addItem(createSoulBook());
            });
        }
    }

    @EventHandler
    public void onSoulBookUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(soulBookKey, PersistentDataType.BYTE)) return;
        event.setCancelled(true);
        soulBook.open(event.getPlayer());
    }

    public ItemStack createSoulBook() {
        ItemStack book = new ItemStack(org.bukkit.Material.WRITTEN_BOOK);
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(org.bukkit.ChatColor.DARK_PURPLE + "" + org.bukkit.ChatColor.BOLD + "Arcane Soul Book");
            meta.setLore(List.of(
                    org.bukkit.ChatColor.GRAY + "The record of your soul and its path.",
                    org.bukkit.ChatColor.LIGHT_PURPLE + "Right-click or use /soulbook"
            ));
            meta.getPersistentDataContainer().set(soulBookKey, PersistentDataType.BYTE, (byte) 1);
            book.setItemMeta(meta);
        }
        return book;
    }

    public ProfileStore profiles() { return profiles; }
    public ProgressionService progression() { return progression; }
    public SaintRegistry saints() { return saints; }
    public BedrockSoulBook bedrockSoulBook() { return bedrockSoulBook; }
    public QuestService quests() { return quests; }
    public SpellService spells() { return spells; }
    public HiddenClassService hiddenClasses() { return hiddenClasses; }
}

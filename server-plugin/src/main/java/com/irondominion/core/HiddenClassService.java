package com.irondominion.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.GameMode;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HiddenClassService implements Listener {
    public enum HiddenClass { GLITCH, HELLBRINGER, THE_VOID }

    private final JavaPlugin plugin;
    private final ProfileStore profiles;
    private final NamespacedKey hellbringerSword;
    private final NamespacedKey voidWeapon;
    private final Set<UUID> areaGuard = ConcurrentHashMap.newKeySet();

    public HiddenClassService(JavaPlugin plugin, ProfileStore profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
        this.hellbringerSword = new NamespacedKey(plugin, "hellbringer_signature");
        this.voidWeapon = new NamespacedKey(plugin, "void_aoe_weapon");
    }

    public boolean grant(Player player, String classId) {
        HiddenClass hidden;
        try { hidden = HiddenClass.valueOf(classId.toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException ex) { return false; }
        PlayerProfile profile = profiles.getOrCreate(player.getUniqueId(), player.getName());
        profile.hiddenClass(hidden.name());
        if (hidden == HiddenClass.HELLBRINGER) giveTagged(player, Material.NETHERITE_SWORD,
            hellbringerSword, "Hellbringer's Ruin", "A signature weapon bound to the hidden infernal path.");
        if (hidden == HiddenClass.THE_VOID) {
            giveTagged(player, Material.NETHERITE_SWORD, voidWeapon, "Void Rend", "A weapon that fractures nearby foes.");
            giveTagged(player, Material.NETHERITE_PICKAXE, voidWeapon, "Void Delver", "A mining tool touched by the outer dark.");
        }
        player.sendMessage(ChatColor.LIGHT_PURPLE + "A hidden path has been bound to your soul: " + hidden.name() + ".");
        player.sendMessage(ChatColor.GRAY + "This is an admin-only class assignment. Custom resource-pack armor visuals are a separate integration step.");
        return true;
    }

    public boolean is(Player player, HiddenClass hidden) {
        PlayerProfile profile = profiles.get(player.getUniqueId());
        return profile != null && profile.hiddenClass().equals(hidden.name());
    }

    public boolean activateGlitch(Player player) {
        if (!is(player, HiddenClass.GLITCH)) return false;
        player.setHealth(player.getMaxHealth());
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor == null || armor.getType().isAir()) continue;
            ItemMeta meta = armor.getItemMeta();
            if (meta instanceof Damageable damageable) {
                damageable.setDamage(0);
                armor.setItemMeta(meta);
            }
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 45 * 20, 0, true, false));
        player.sendMessage(ChatColor.LIGHT_PURPLE + "GLITCH: cloaked for 45 seconds. Health restored; equipped armor repaired.");
        return true;
    }

    public void applyPersistentEffects() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (is(player, HiddenClass.HELLBRINGER)) {
                effect(player, PotionEffectType.STRENGTH, 140, 3);
                effect(player, PotionEffectType.SPEED, 140, 1);
                effect(player, PotionEffectType.NIGHT_VISION, 260, 0);
                effect(player, PotionEffectType.REGENERATION, 140, 2);
                effect(player, PotionEffectType.HEALTH_BOOST, 140, 2);
                effect(player, PotionEffectType.JUMP_BOOST, 140, 4);
            }
        }
    }

    private void effect(Player player, PotionEffectType type, int duration, int amplifier) {
        player.addPotionEffect(new PotionEffect(type, duration, amplifier, true, false));
    }

    private void giveTagged(Player player, Material material, NamespacedKey key, String name, String lore) {
        for (ItemStack existing : player.getInventory().getContents()) {
            if (existing == null || !existing.hasItemMeta()) continue;
            if (existing.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) return;
        }
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + name);
            meta.setLore(java.util.List.of(ChatColor.GRAY + lore, ChatColor.DARK_GRAY + "Iron Dominion · Admin-only relic"));
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        player.getInventory().addItem(item);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVoidPickaxe(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL || !is(player, HiddenClass.THE_VOID)) return;
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!tool.hasItemMeta() || !tool.getItemMeta().getPersistentDataContainer().has(voidWeapon, PersistentDataType.BYTE)
                || tool.getType() != Material.NETHERITE_PICKAXE) return;
        UUID playerId = player.getUniqueId();
        if (!areaGuard.add(playerId)) return;
        try {
            Block center = event.getBlock();
            int broken = 0;
            for (int x = -4; x <= 4; x++) {
                for (int y = -4; y <= 4; y++) {
                    for (int z = -4; z <= 4; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        if (x*x + y*y + z*z > 16) continue;
                        Block block = center.getRelative(x, y, z);
                        Material type = block.getType();
                        if (type.isAir() || type == Material.BEDROCK || type == Material.BARRIER
                                || type == Material.END_PORTAL_FRAME || block.getState() instanceof Container) continue;
                        String name = type.name();
                        boolean natural = name.contains("_ORE") || name.equals("STONE") || name.equals("DEEPSLATE")
                            || name.equals("NETHERRACK") || name.equals("BLACKSTONE") || name.equals("BASALT")
                            || name.equals("TUFF") || name.equals("GRAVEL") || name.equals("SAND")
                            || name.equals("RED_SAND") || name.equals("DIRT") || name.equals("ROOTED_DIRT")
                            || name.equals("ANDESITE") || name.equals("DIORITE") || name.equals("GRANITE");
                        if (!natural) continue;
                        BlockBreakEvent extra = new BlockBreakEvent(block, player);
                        Bukkit.getPluginManager().callEvent(extra);
                        if (extra.isCancelled()) continue;
                        if (extra.isDropItems()) block.breakNaturally(tool);
                        else block.setType(Material.AIR, false);
                        broken++;
                    }
                }
            }
            if (broken > 0) player.sendMessage(ChatColor.DARK_PURPLE + "Void Delver fractured " + broken + " nearby blocks.");
        } finally {
            areaGuard.remove(playerId);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGlitchDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !is(player, HiddenClass.GLITCH)) return;
        switch (event.getCause()) {
            case FIRE, FIRE_TICK, LAVA, HOT_FLOOR, CAMPFIRE -> event.setCancelled(true);
            default -> { }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGlitchPotion(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player) || !is(player, HiddenClass.GLITCH)) return;
        PotionEffect effect = event.getNewEffect();
        if (effect != null && (effect.getType().equals(PotionEffectType.POISON)
                || effect.getType().equals(PotionEffectType.WITHER))) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSignatureStrike(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker) || !(event.getEntity() instanceof LivingEntity target)) return;
        ItemStack held = attacker.getInventory().getItemInMainHand();
        if (held.hasItemMeta() && held.getItemMeta().getPersistentDataContainer().has(hellbringerSword, PersistentDataType.BYTE)) {
            event.setDamage(240.0);
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (target.isValid() && target.getHealth() > 0)
                    target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 10 * 20, 2, true, true));
            });
            return;
        }
        if (areaGuard.contains(attacker.getUniqueId())) return;
        if (held.hasItemMeta() && held.getItemMeta().getPersistentDataContainer().has(voidWeapon, PersistentDataType.BYTE)) {
            areaGuard.add(attacker.getUniqueId());
            try {
                for (var nearby : target.getNearbyEntities(5, 5, 5)) {
                    if (!(nearby instanceof LivingEntity living) || living == target || living == attacker) continue;
                    living.damage(Math.max(1.0, event.getDamage() * .5), attacker);
                }
            } finally {
                areaGuard.remove(attacker.getUniqueId());
            }
        }
        if (event.getEntity() instanceof Player voidPlayer && is(voidPlayer, HiddenClass.THE_VOID)) {
            attacker.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0, true, true));
            attacker.damage(6.0, voidPlayer);
        }
    }
}

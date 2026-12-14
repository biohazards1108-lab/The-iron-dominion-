package com.irondominion.core;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class CastCommand implements CommandExecutor {
    private final SpellService spells;
    public CastCommand(SpellService spells) { this.spells = spells; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players.");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Usage: /cast <spell-id>");
            player.sendMessage(ChatColor.GRAY + "Open your Soul Book to view discovered spells.");
            return true;
        }
        SpellService.CastResult result = spells.cast(player, args[0]);
        switch (result) {
            case SUCCESS -> { }
            case UNKNOWN_SPELL -> player.sendMessage(ChatColor.RED + "Unknown spell. Check the spell ID in your Soul Book.");
            case NOT_DISCOVERED -> player.sendMessage(ChatColor.RED + "You have not discovered that spell.");
            case COOLDOWN -> player.sendMessage(ChatColor.YELLOW + "That spell is still recovering.");
            case NOT_ENOUGH_MANA -> player.sendMessage(ChatColor.AQUA + "Not enough mana. Mana restores gradually over time.");
            case FAILED -> player.sendMessage(ChatColor.RED + "The spell could not be cast.");
        }
        return true;
    }
}

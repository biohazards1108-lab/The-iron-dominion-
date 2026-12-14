package com.irondominion.core;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class DominionCommand implements CommandExecutor {
    private final IronDominionPlugin plugin;
    private final ProfileStore profiles;

    public DominionCommand(IronDominionPlugin plugin, ProfileStore profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("irondominion.admin")) {
            sender.sendMessage("You do not have permission.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage("Iron Dominion Core: enabled");
            sender.sendMessage("Loaded profiles: " + profiles.size());
            sender.sendMessage("Saint seat limit: " + plugin.getConfig().getInt("progression.saint-seat-limit", 5));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage("Iron Dominion configuration reloaded.");
            return true;
        }
        if (args[0].equalsIgnoreCase("grantxp")) {
            if (args.length < 3) {
                sender.sendMessage("Usage: /dominion grantxp <player> <amount>");
                return true;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("That player must be online.");
                return true;
            }
            long amount;
            try { amount = Long.parseLong(args[2]); }
            catch (NumberFormatException ex) { sender.sendMessage("Amount must be a whole number."); return true; }
            if (amount < 1 || amount > 1_000_000) {
                sender.sendMessage("Amount must be between 1 and 1000000.");
                return true;
            }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            profile.addExperience(amount);
            sender.sendMessage("Granted " + amount + " Dominion XP to " + target.getName() + ".");
            target.sendMessage("You received " + amount + " Dominion XP.");
            return true;
        }
        sender.sendMessage("Usage: /dominion <status|reload|grantxp>");
        return true;
    }
}

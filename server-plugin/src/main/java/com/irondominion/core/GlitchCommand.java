package com.irondominion.core;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GlitchCommand implements CommandExecutor {
    private final HiddenClassService hiddenClasses;
    public GlitchCommand(HiddenClassService hiddenClasses) { this.hiddenClasses = hiddenClasses; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players.");
            return true;
        }
        if (!hiddenClasses.activateGlitch(player))
            player.sendMessage(ChatColor.RED + "Only the hidden GLITCH class can use this ability.");
        return true;
    }
}

package com.irondominion.core;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class DominionCommand implements CommandExecutor {
    private final IronDominionPlugin plugin;
    private final ProfileStore profiles;
    private final ProgressionService progression;
    private final SaintRegistry saints;

    public DominionCommand(IronDominionPlugin plugin, ProfileStore profiles,
                           ProgressionService progression, SaintRegistry saints) {
        this.plugin = plugin;
        this.profiles = profiles;
        this.progression = progression;
        this.saints = saints;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "Iron Dominion Core: enabled");
            sender.sendMessage("Loaded profiles: " + profiles.size());
            sender.sendMessage("Disciplines registered: " + DisciplineRegistry.all().size());
            sender.sendMessage("Saint seats: " + saints.occupied() + "/" + plugin.getConfig().getInt("progression.saint-seat-limit", 5));
            return true;
        }

        if (!sender.hasPermission("irondominion.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission.");
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "Iron Dominion configuration reloaded.");
            return true;
        }
        if (args[0].equalsIgnoreCase("grantxp")) {
            if (args.length < 3) { sender.sendMessage("Usage: /dominion grantxp <player> <amount>"); return true; }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            long amount;
            try { amount = Long.parseLong(args[2]); }
            catch (NumberFormatException ex) { sender.sendMessage("Amount must be a whole number."); return true; }
            if (amount < 1 || amount > 1_000_000) { sender.sendMessage("Amount must be between 1 and 1000000."); return true; }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            profile.addExperience(amount);
            sender.sendMessage("Granted " + amount + " Dominion XP to " + target.getName() + ".");
            target.sendMessage("You received " + amount + " Dominion XP.");
            return true;
        }
        if (args[0].equalsIgnoreCase("grantdisciplinexp")) {
            if (args.length < 4) { sender.sendMessage("Usage: /dominion grantdisciplinexp <player> <discipline> <amount>"); return true; }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            long amount;
            try { amount = Long.parseLong(args[3]); }
            catch (NumberFormatException ex) { sender.sendMessage("Amount must be a whole number."); return true; }
            if (amount < 1 || amount > 1_000_000) { sender.sendMessage("Amount must be between 1 and 1000000."); return true; }
            String discipline = DisciplineRegistry.canonical(args[2]);
            if (discipline == null) { sender.sendMessage("Unknown discipline. Use /dominion disciplines."); return true; }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            ProgressionService.AwardResult result = progression.awardDisciplineXp(profile, discipline, amount);
            sender.sendMessage("Awarded " + amount + " XP to " + target.getName() + "'s " + discipline + ": " + result + ".");
            target.sendMessage("Your " + discipline + " discipline gained " + amount + " XP.");
            return true;
        }
        if (args[0].equalsIgnoreCase("setapex")) {
            if (args.length < 3) { sender.sendMessage("Usage: /dominion setapex <player> <discipline>"); return true; }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            if (!progression.selectApex(profile, args[2])) { sender.sendMessage("Unknown discipline."); return true; }
            sender.sendMessage("Apex specialization set to " + profile.apexDiscipline() + " for " + target.getName() + ".");
            return true;
        }
        if (args[0].equalsIgnoreCase("disciplines")) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "Registered disciplines (" + DisciplineRegistry.all().size() + "):");
            sender.sendMessage(String.join(", ", DisciplineRegistry.all()));
            return true;
        }
        if (args[0].equalsIgnoreCase("questevent")) {
            if (args.length < 4) {
                sender.sendMessage("Usage: /dominion questevent <player> <objective> <amount>");
                return true;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            QuestRegistry.Objective objective;
            try { objective = QuestRegistry.Objective.valueOf(args[2].toUpperCase(java.util.Locale.ROOT)); }
            catch (IllegalArgumentException ex) { sender.sendMessage("Unknown objective. Valid: " + java.util.Arrays.toString(QuestRegistry.Objective.values())); return true; }
            int amount;
            try { amount = Integer.parseInt(args[3]); }
            catch (NumberFormatException ex) { sender.sendMessage("Amount must be a whole number."); return true; }
            if (amount < 1 || amount > 1000) { sender.sendMessage("Amount must be between 1 and 1000."); return true; }
            plugin.quests().advance(target, objective, amount);
            sender.sendMessage("Recorded " + amount + " " + objective + " event(s) for " + target.getName() + ".");
            return true;
        }
        if (args[0].equalsIgnoreCase("grantclass")) {
            if (args.length < 3) {
                sender.sendMessage("Usage: /dominion grantclass <player> <glitch|hellbringer|the_void>");
                return true;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            if (!plugin.hiddenClasses().grant(target, args[2])) {
                sender.sendMessage("Unknown hidden class. Valid: glitch, hellbringer, the_void.");
                return true;
            }
            sender.sendMessage("Granted hidden class " + args[2] + " to " + target.getName() + ".");
            return true;
        }
        if (args[0].equalsIgnoreCase("grantspell")) {
            if (args.length < 3) {
                sender.sendMessage("Usage: /dominion grantspell <player> <spell-id>");
                return true;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            SpellRegistry.SpellDefinition spell = SpellRegistry.get(args[2]);
            if (spell == null) {
                sender.sendMessage("Unknown spell. Valid IDs: " + SpellRegistry.all().stream().map(SpellRegistry.SpellDefinition::id).toList());
                return true;
            }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            boolean unlocked = profile.discoveredSpells().add(spell.id());
            sender.sendMessage((unlocked ? "Unlocked " : "Already unlocked ") + spell.name() + " for " + target.getName() + ".");
            target.sendMessage(ChatColor.LIGHT_PURPLE + "A new spell has entered your Soul Book: " + spell.name());
            return true;
        }
        if (args[0].equalsIgnoreCase("grantlore")) {
            if (args.length < 3) {
                sender.sendMessage("Usage: /dominion grantlore <player> <fragment-id>");
                return true;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) { sender.sendMessage("That player must be online."); return true; }
            LoreRegistry.LoreFragment fragment = LoreRegistry.get(args[2]);
            if (fragment == null) {
                sender.sendMessage("Unknown lore fragment. Valid IDs: " + LoreRegistry.all().stream().map(LoreRegistry.LoreFragment::id).toList());
                return true;
            }
            PlayerProfile profile = profiles.getOrCreate(target.getUniqueId(), target.getName());
            boolean newlyDiscovered = profile.discoveredLore().add(fragment.id());
            sender.sendMessage((newlyDiscovered ? "Unlocked " : "Already unlocked ") + fragment.title() + " for " + target.getName() + ".");
            target.sendMessage(ChatColor.LIGHT_PURPLE + "A new fragment has appeared in your Arcane Soul Book: " + fragment.title());
            return true;
        }
        if (args[0].equalsIgnoreCase("save")) {
            profiles.saveAll();
            saints.save();
            sender.sendMessage(ChatColor.GREEN + "Profiles and Saint registry saved.");
            return true;
        }
        sender.sendMessage("Usage: /dominion <status|reload|grantxp|grantdisciplinexp|setapex|questevent|grantlore|grantspell|grantclass|disciplines|save>");
        return true;
    }
}

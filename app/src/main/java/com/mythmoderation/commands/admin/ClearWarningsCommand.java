package com.mythmoderation.commands.admin;

public class ClearWarningsCommand extends com.mythmoderation.commands.BaseCommand {
    public ClearWarningsCommand(com.mythmoderation.MythModeration plugin) {
        super(plugin, "mythmoderation.command.clearwarnings", false);
    }

    @Override
    protected void execute(org.bukkit.command.CommandSender sender, String[] args) {
        if (args.length != 1) {
            sendMessage(sender, "<red>Usage: /clearwarnings <player>");
            return;
        }
        org.bukkit.OfflinePlayer target = org.bukkit.Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendMessage(sender, "<red>Player not found.");
            return;
        }
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    int removed = plugin.getDatabaseManager().update(
                            "UPDATE mythmoderation_warnings SET active=FALSE, removed_by_uuid=?, removed_by_name=?, removed_at=? WHERE player_uuid=? AND active=TRUE",
                            sender instanceof org.bukkit.entity.Player p ? p.getUniqueId().toString() : null,
                            sender.getName(), System.currentTimeMillis(), target.getUniqueId().toString());
                    plugin.getServer().getScheduler().runTask(plugin,
                            () -> sendMessage(sender, "<green>Cleared " + removed + " warning(s) for " + target.getName()));
                } catch (Exception e) {
                    plugin.logError("Failed to clear warnings", e);
                }
            });
    }
}

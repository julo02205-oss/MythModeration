package com.mythmoderation.commands.moderation.punishment;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.List;

public class UnfreezeCommand extends BaseCommand {
    public UnfreezeCommand(MythModeration plugin) { super(plugin, "mythmoderation.command.freeze", false); }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (args.length != 1) {
            sendMessage(sender, "<red>Usage: /unfreeze <player>");
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        plugin.getFreezeManager().unfreeze(target.getUniqueId());
        sendMessage(sender, "<green>Unfroze <white>" + target.getName());
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        return args.length == 1 ? getOnlinePlayerNames(sender) : List.of();
    }
}

package com.mythmoderation.commands.moderation.history;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.config.lang.MessageKey;
import com.mythmoderation.util.TargetResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.List;

/**
 * Shows associated accounts and IP addresses of user/IP.
 * Console-only by default (requires mythmoderation.iphistory permission for players).
 */
public class IPHistoryCommand extends BaseCommand {

    public IPHistoryCommand(MythModeration plugin) {
        super(plugin, "mythmoderation.iphistory", false);
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("mythmoderation.iphistory")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return;
        }

        if (args.length == 0) {
            sendMessage(sender, "<red>Usage: /iphistory <user|ip>");
            return;
        }

        TargetResolver target = new TargetResolver(args[0]);

        if (!target.isValid()) {
            sendMessage(sender, MessageKey.PLAYER_NOT_FOUND, "player", args[0]);
            return;
        }

        if (target.isIp()) {
            sendMessage(sender, MessageKey.IPHISTORY_HEADER, "target", target.getIp());
            sendMessage(sender, "<gray>IP history will be implemented with full tracking system");
        } else if (target.isPlayer()) {
            sendMessage(sender, MessageKey.IPHISTORY_HEADER, "target", target.getDisplayName());
            sendMessage(sender, "<gray>IP history will be implemented with full tracking system");
        } else {
            sendMessage(sender, MessageKey.PLAYER_NOT_FOUND, "player", args[0]);
        }
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 && (sender instanceof ConsoleCommandSender || sender.hasPermission("mythmoderation.iphistory"))) {
            return filterCompletions(getOnlinePlayerNames(sender), args[0]);
        }
        return super.tabComplete(sender, args);
    }
}

package com.mythmoderation.commands.moderation.history;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.config.lang.MessageKey;
import com.mythmoderation.util.TargetResolver;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * Shows previous usernames for a player.
 */
public class NameHistoryCommand extends BaseCommand {

    public NameHistoryCommand(MythModeration plugin) {
        super(plugin, "mythmoderation.namehistory", false);
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sendMessage(sender, "<red>Usage: /namehistory <user>");
            return;
        }

        TargetResolver target = new TargetResolver(args[0]);

        if (!target.isValid() || !target.isPlayer() || target.getUuid() == null) {
            sendMessage(sender, MessageKey.PLAYER_NOT_FOUND, "player", args[0]);
            return;
        }

        sendMessage(sender, MessageKey.NAMEHISTORY_NOT_AVAILABLE);
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return filterCompletions(getOnlinePlayerNames(sender), args[0]);
        }
        return super.tabComplete(sender, args);
    }
}

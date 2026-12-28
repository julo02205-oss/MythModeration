package com.mythmoderation.commands.moderation.punishment;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FreezeCommand extends BaseCommand {
    public FreezeCommand(MythModeration plugin) { super(plugin, "mythmoderation.command.freeze", false); }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<red>Usage: /freeze <player> <reason>");
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        UUID uuid = target.getUniqueId();
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendMessage(sender, "<red>Player has not played on this server.");
            return;
        }
        String reason = joinArgs(args, 1);
        plugin.getFreezeManager().freeze(uuid, target.getName() == null ? args[0] : target.getName(),
                sender instanceof org.bukkit.entity.Player p ? p.getUniqueId() : null,
                sender.getName(), reason);
        sendMessage(sender, "<green>Frozen <white>" + target.getName() + "<green>: <gray>" + reason);
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) return getOnlinePlayerNames(sender);
        return args.length == 2 ? Arrays.asList("suspected hacking", "review evidence") : new ArrayList<>();
    }
}

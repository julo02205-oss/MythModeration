package com.mythmoderation.commands.admin;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import org.bukkit.command.CommandSender;

public class MythModerationReloadCommand extends BaseCommand {
    public MythModerationReloadCommand(MythModeration plugin) {
        super(plugin, "mythmoderation.command.reload", false);
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        plugin.getConfigManager().reload();
        sendMessage(sender, "<green>MythModeration configuration reloaded.");
    }
}

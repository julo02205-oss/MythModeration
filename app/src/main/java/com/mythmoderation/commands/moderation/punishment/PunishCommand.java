package com.mythmoderation.commands.moderation.punishment;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.moderation.base.PunishmentCommandBase;
import com.mythmoderation.commands.moderation.base.PunishmentContext;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.config.lang.MessageKey;
import com.mythmoderation.gui.punishment.PunishPlayerGui;
import com.mythmoderation.gui.punishment.PunishSelectGui;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class PunishCommand extends BaseCommand {

    public PunishCommand(MythModeration plugin) {
        super(plugin, "mythmoderation.command.punish", true);
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if (args.length == 0) {
            plugin.getGuiManager().open(player, new PunishSelectGui(plugin));
        } else {
            String targetName = args[0];

            Player target = Bukkit.getPlayer(targetName);
            @SuppressWarnings("deprecation")
            OfflinePlayer offlineTarget = Bukkit.getOfflinePlayer(targetName);

            if (target == null && !offlineTarget.hasPlayedBefore() && !offlineTarget.isOnline()) {
                plugin.getMxCommand().executeCommand(sender, args);
                return;
            }

            if (target != null) {
                plugin.getGuiManager().open(player, new PunishPlayerGui(plugin, target));
            } else if (offlineTarget.hasPlayedBefore() || offlineTarget.isOnline()) {
                plugin.getGuiManager().open(player, new PunishPlayerGui(plugin, offlineTarget));
            } else {
                sendMessage(sender, MessageKey.PLAYER_NOT_FOUND, "player", targetName);
            }
        }
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}

package com.mythmoderation.commands.utility;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.util.Msg;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * Command to toggle staff mode.
 */
public class StaffModeCommand extends BaseCommand {

    public StaffModeCommand(MythModeration plugin) {
        super(plugin, "mythmoderation.staffmode", false);
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, Component.text("This command can only be used by players.").color(NamedTextColor.RED));
            return;
        }

        if (!player.hasPermission("mythmoderation.command.staffmode")) {
            Msg.send(player, Component.text("You don't have permission to use this command.").color(NamedTextColor.RED));
            return;
        }

        if (plugin.getStaffModeManager() == null) {
            Msg.send(player, Component.text("Staff mode is not available.").color(NamedTextColor.RED));
            return;
        }

        plugin.getStaffModeManager().toggleStaffMode(player);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}

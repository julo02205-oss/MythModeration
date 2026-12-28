package com.mythmoderation.commands.moderation.punishment;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ReportCommand extends BaseCommand {
    public ReportCommand(MythModeration plugin) { super(plugin, "mythmoderation.command.report", true); }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<red>Usage: /report <player> <reason>");
            return;
        }
        Player reporter = (Player) sender;
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sendMessage(sender, "<red>That player is not online.");
            return;
        }
        if (target.getUniqueId().equals(reporter.getUniqueId())) {
            sendMessage(sender, "<red>You cannot report yourself.");
            return;
        }
        plugin.getReportManager().createReport(reporter.getUniqueId(), reporter.getName(),
                target.getUniqueId(), target.getName(), joinArgs(args, 1), "").whenComplete((report, error) -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (error != null || report == null) {
                    long remaining = plugin.getReportManager().remainingCooldown(reporter.getUniqueId());
                    sendMessage(reporter, remaining > 0
                            ? "<red>You can report again in " + remaining + " seconds."
                            : "<red>Unable to submit report.");
                } else {
                    sendMessage(reporter, "<green>Report submitted. Case <white>" + report.caseId());
                }
            });
        });
    }

    @Override
    protected List<String> tabComplete(CommandSender sender, String[] args) {
        return args.length == 1 ? getOnlinePlayerNames(sender) : List.of();
    }
}

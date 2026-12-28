package com.mythmoderation.commands.moderation.punishment;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.reports.ReportManager;
import org.bukkit.command.CommandSender;

import java.util.List;

public class ReportsCommand extends BaseCommand {
    public ReportsCommand(MythModeration plugin) { super(plugin, "mythmoderation.command.reports", false); }

    @Override
    protected void execute(CommandSender sender, String[] args) {
        plugin.getReportManager().listReports(ReportManager.Status.OPEN, ReportManager.Status.CLAIMED,
                        ReportManager.Status.UNDER_REVIEW)
                .whenComplete((reports, error) -> plugin.getServer().getScheduler().runTask(plugin, () -> {
                    if (error != null) {
                        sendMessage(sender, "<red>Unable to load reports.");
                        return;
                    }
                    if (reports.isEmpty()) {
                        sendMessage(sender, "<green>No open reports.");
                        return;
                    }
                    sendMessage(sender, "<gold>Open reports:");
                    for (ReportManager.Report report : reports) {
                        sendMessage(sender, "<yellow>" + report.caseId() + " <gray>| "
                                + report.targetName() + " | " + report.status() + " | " + report.reason());
                    }
                }));
    }
}

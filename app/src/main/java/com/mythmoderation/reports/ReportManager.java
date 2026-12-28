package com.mythmoderation.reports;

import com.mythmoderation.MythModeration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

public class ReportManager {
    public enum Status { OPEN, CLAIMED, UNDER_REVIEW, RESOLVED, DISMISSED }

    public record Report(String caseId, UUID reporterUuid, String reporterName, UUID targetUuid,
                         String targetName, String reason, String evidence, Status status,
                         long createdAt, long updatedAt, String claimedByName, String resolution) {}

    private final MythModeration plugin;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public ReportManager(MythModeration plugin) {
        this.plugin = plugin;
    }

    public long remainingCooldown(UUID uuid) {
        long seconds = plugin.getConfigManager().getSettings().getReportCooldownSeconds();
        long until = cooldowns.getOrDefault(uuid, 0L);
        return until <= System.currentTimeMillis() ? 0 : (until - System.currentTimeMillis()) / 1000 + 1;
    }

    public CompletableFuture<Report> createReport(UUID reporterUuid, String reporterName,
                                                   UUID targetUuid, String targetName,
                                                   String reason, String evidence) {
        if (remainingCooldown(reporterUuid) > 0) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.supplyAsync(() -> {
            String caseId = "R-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            long now = System.currentTimeMillis();
            try {
                plugin.getDatabaseManager().update(
                        "INSERT INTO mythmoderation_reports " +
                        "(case_id, reporter_uuid, reporter_name, target_uuid, target_name, reason, evidence, status, created_at, updated_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, 'OPEN', ?, ?)",
                        caseId, reporterUuid.toString(), reporterName, targetUuid.toString(), targetName,
                        reason, evidence == null ? "" : evidence, now, now);
                cooldowns.put(reporterUuid, now + plugin.getConfigManager().getSettings().getReportCooldownSeconds() * 1000L);
            } catch (SQLException e) {
                plugin.logError("Failed to create report", e);
                return null;
            }
            Report report = new Report(caseId, reporterUuid, reporterName, targetUuid, targetName,
                    reason, evidence == null ? "" : evidence, Status.OPEN, now, now, null, null);
            Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.getDiscordManager().send(
                        com.mythmoderation.discord.DiscordManager.Category.REPORTS,
                        "Player Report", targetName, reporterName, reason, null, caseId);
                for (Player staff : Bukkit.getOnlinePlayers()) {
                    if (staff.hasPermission("mythmoderation.notify.reports")) {
                        staff.sendMessage("§c[Report §f" + caseId + "§c] " + reporterName +
                                " reported " + targetName + ": " + reason);
                    }
                }
            });
            return report;
        });
    }

    public CompletableFuture<List<Report>> listReports(Status... statuses) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (statuses == null || statuses.length == 0) {
                    return plugin.getDatabaseManager().query(
                            "SELECT * FROM mythmoderation_reports ORDER BY created_at DESC LIMIT 100",
                            rs -> readReports(rs));
                }
                String[] marks = new String[statuses.length];
                Object[] params = new Object[statuses.length];
                for (int i = 0; i < statuses.length; i++) {
                    marks[i] = "?";
                    params[i] = statuses[i].name();
                }
                String sql = "SELECT * FROM mythmoderation_reports WHERE status IN (" +
                        String.join(",", marks) + ") ORDER BY created_at DESC LIMIT 100";
                return plugin.getDatabaseManager().query(sql, rs -> readReports(rs), params);
            } catch (SQLException e) {
                plugin.logError("Failed to list reports", e);
                return new ArrayList<>();
            }
        });
    }

    public CompletableFuture<Boolean> setStatus(String caseId, Status status, UUID staffUuid,
                                                String staffName, String resolution) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                int rows;
                if (status == Status.CLAIMED) {
                    rows = plugin.getDatabaseManager().update(
                            "UPDATE mythmoderation_reports SET status=?, claimed_by_uuid=?, claimed_by_name=?, updated_at=? WHERE case_id=?",
                            status.name(), staffUuid == null ? null : staffUuid.toString(), staffName,
                            System.currentTimeMillis(), caseId);
                } else {
                    rows = plugin.getDatabaseManager().update(
                            "UPDATE mythmoderation_reports SET status=?, resolved_by_uuid=?, resolved_by_name=?, resolution=?, updated_at=? WHERE case_id=?",
                            status.name(), staffUuid == null ? null : staffUuid.toString(), staffName,
                            resolution == null ? "" : resolution, System.currentTimeMillis(), caseId);
                }
                return rows > 0;
            } catch (SQLException e) {
                plugin.logError("Failed to update report " + caseId, e);
                return false;
            }
        });
    }

    private List<Report> readReports(java.sql.ResultSet rs) throws SQLException {
        List<Report> reports = new ArrayList<>();
        while (rs.next()) {
            UUID reporter = parseUuid(rs.getString("reporter_uuid"));
            UUID target = parseUuid(rs.getString("target_uuid"));
            Status status;
            try {
                status = Status.valueOf(rs.getString("status").toUpperCase(Locale.ROOT));
            } catch (Exception e) {
                status = Status.OPEN;
            }
            reports.add(new Report(
                    rs.getString("case_id"), reporter, rs.getString("reporter_name"),
                    target, rs.getString("target_name"), rs.getString("reason"),
                    rs.getString("evidence"), status, rs.getLong("created_at"),
                    rs.getLong("updated_at"), rs.getString("claimed_by_name"),
                    rs.getString("resolution")));
        }
        return reports;
    }

    private UUID parseUuid(String value) {
        try { return UUID.fromString(value); } catch (Exception e) { return null; }
    }
}

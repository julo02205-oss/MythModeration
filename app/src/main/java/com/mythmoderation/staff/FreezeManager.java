package com.mythmoderation.staff;

import com.mythmoderation.MythModeration;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FreezeManager {
    private final MythModeration plugin;
    private final Map<UUID, FreezeData> frozen = new ConcurrentHashMap<>();

    public FreezeManager(MythModeration plugin) {
        this.plugin = plugin;
    }

    public synchronized void freeze(UUID uuid, String name, UUID staffUuid, String staffName, String reason) {
        frozen.put(uuid, new FreezeData(uuid, name, staffUuid, staffName, reason, System.currentTimeMillis()));
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                java.sql.Connection conn = plugin.getDatabaseManager().getConnection();
                try (java.sql.PreparedStatement update = conn.prepareStatement(
                        "UPDATE mythmoderation_freeze_state SET player_name=?, staff_uuid=?, staff_name=?, reason=?, frozen_at=?, active=TRUE WHERE uuid=?")) {
                    update.setString(1, name);
                    update.setObject(2, staffUuid == null ? null : staffUuid.toString());
                    update.setString(3, staffName);
                    update.setString(4, reason);
                    update.setLong(5, System.currentTimeMillis());
                    update.setString(6, uuid.toString());
                    if (update.executeUpdate() == 0) {
                        try (java.sql.PreparedStatement insert = conn.prepareStatement(
                                "INSERT INTO mythmoderation_freeze_state (uuid, player_name, staff_uuid, staff_name, reason, frozen_at, active) VALUES (?, ?, ?, ?, ?, ?, TRUE)")) {
                            insert.setString(1, uuid.toString());
                            insert.setString(2, name);
                            insert.setObject(3, staffUuid == null ? null : staffUuid.toString());
                            insert.setString(4, staffName);
                            insert.setString(5, reason);
                            insert.setLong(6, System.currentTimeMillis());
                            insert.executeUpdate();
                        }
                    }
                } finally {
                    conn.close();
                }
            } catch (SQLException e) {
                plugin.logError("Failed to persist freeze state", e);
            }
        });
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            player.sendMessage(Component.text("§cYou have been frozen by staff. Do not log out."));
        }
    }

    public synchronized void unfreeze(UUID uuid) {
        frozen.remove(uuid);
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                plugin.getDatabaseManager().update(
                        "UPDATE mythmoderation_freeze_state SET active = FALSE WHERE uuid = ?",
                        uuid.toString());
            } catch (SQLException e) {
                plugin.logError("Failed to persist unfreeze state", e);
            }
        });
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            player.sendMessage(Component.text("§aYou have been unfrozen."));
        }
    }

    public boolean isFrozen(UUID uuid) {
        return frozen.containsKey(uuid);
    }

    public record FreezeData(UUID uuid, String playerName, UUID staffUuid, String staffName, String reason, long frozenAt) {}
}

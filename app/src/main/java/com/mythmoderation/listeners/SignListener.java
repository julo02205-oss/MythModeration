package com.mythmoderation.listeners;

import com.mythmoderation.MythModeration;
import com.mythmoderation.config.lang.MessageKey;
import com.mythmoderation.punishment.Punishment;
import com.mythmoderation.punishment.PunishmentType;
import com.mythmoderation.util.DurationParser;
import com.mythmoderation.util.Msg;
import com.mythmoderation.util.PermissionUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;

import java.util.UUID;

public class SignListener implements Listener {

    private final MythModeration plugin;

    public SignListener(MythModeration plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onSignChange(SignChangeEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // Check if muted players can write signs
        if (!plugin.getConfigManager().getSettings().isMutedPlayersCanWriteSigns()) {
            if (!PermissionUtil.hasPermission(player, "mythmoderation.bypass.mute")) {
                Punishment mute = plugin.getPunishmentManager().getActivePunishment(uuid, PunishmentType.MUTE);
                if (mute != null && !mute.isExpired()) {
                    event.setCancelled(true);
                    Msg.send(player, plugin.getLanguageManager().getPrefixed(MessageKey.MUTED_CHAT_ATTEMPT,
                            "duration", DurationParser.formatRemaining(mute.getExpiresAt()),
                            "reason", mute.getReason()));
                    return;
                }
            }
        }

        // Watchlist notification for sign placement
        if (plugin.getWatchlistManager().isWatched(uuid)) {
            String[] lines = new String[4];
            for (int i = 0; i < 4; i++) {
                lines[i] = event.getLine(i) != null ? event.getLine(i) : "";
            }
            plugin.getWatchlistManager().onSignPlace(player, lines);
        }
    }
}

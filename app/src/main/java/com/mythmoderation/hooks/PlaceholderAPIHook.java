package com.mythmoderation.hooks;

import com.mythmoderation.MythModeration;
import com.mythmoderation.punishment.Punishment;
import com.mythmoderation.punishment.PunishmentType;
import com.mythmoderation.util.DurationParser;
import com.mythmoderation.util.PermissionUtil;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlaceholderAPIHook extends PlaceholderExpansion {

    private final MythModeration plugin;

    public PlaceholderAPIHook(MythModeration plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "mythmoderation";
    }

    @Override
    public @NotNull String getAuthor() {
        return "MythModeration";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        // %mythmoderation_is_muted%
        if (params.equalsIgnoreCase("is_muted")) {
            return String.valueOf(plugin.getPunishmentManager().isMuted(player.getUniqueId()));
        }

        // %mythmoderation_is_banned%
        if (params.equalsIgnoreCase("is_banned")) {
            return String.valueOf(plugin.getPunishmentManager().isBanned(player.getUniqueId()));
        }

        // %mythmoderation_is_vanished%
        if (params.equalsIgnoreCase("is_vanished")) {
            return String.valueOf(plugin.getVanishManager().isVanished(player.getUniqueId()));
        }

        // %mythmoderation_mute_reason%
        if (params.equalsIgnoreCase("mute_reason")) {
            Punishment mute = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.MUTE);
            return mute != null ? mute.getReason() : "";
        }

        // %mythmoderation_mute_duration%
        if (params.equalsIgnoreCase("mute_duration")) {
            Punishment mute = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.MUTE);
            if (mute == null) return "";
            return DurationParser.formatRemaining(mute.getExpiresAt());
        }

        // %mythmoderation_mute_staff%
        if (params.equalsIgnoreCase("mute_staff")) {
            Punishment mute = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.MUTE);
            return mute != null ? mute.getStaffName() : "";
        }

        // %mythmoderation_ban_reason%
        if (params.equalsIgnoreCase("ban_reason")) {
            Punishment ban = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.BAN);
            return ban != null ? ban.getReason() : "";
        }

        // %mythmoderation_ban_duration%
        if (params.equalsIgnoreCase("ban_duration")) {
            Punishment ban = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.BAN);
            if (ban == null) return "";
            return DurationParser.formatRemaining(ban.getExpiresAt());
        }

        // %mythmoderation_ban_staff%
        if (params.equalsIgnoreCase("ban_staff")) {
            Punishment ban = plugin.getPunishmentManager().getActivePunishment(player.getUniqueId(), PunishmentType.BAN);
            return ban != null ? ban.getStaffName() : "";
        }

        // %mythmoderation_online_staff%
        if (params.equalsIgnoreCase("online_staff")) {
            long count = plugin.getServer().getOnlinePlayers().stream()
                    .filter(p -> PermissionUtil.hasPermission(p, "mythmoderation.command.mute"))
                    .count();
            return String.valueOf(count);
        }

        // %mythmoderation_visible_players%
        if (params.equalsIgnoreCase("visible_players")) {
            return String.valueOf(plugin.getVanishManager().getVisiblePlayerCount());
        }

        // %mythmoderation_vanished_players%
        if (params.equalsIgnoreCase("vanished_players")) {
            return String.valueOf(plugin.getVanishManager().getVanishedPlayers().size());
        }

        // %mythmoderation_prefix%
        if (params.equalsIgnoreCase("prefix")) {
            if (plugin.getHookManager().hasLuckPerms() && player.isOnline()) {
                return plugin.getHookManager().getLuckPermsHook().getPrefix(player.getPlayer());
            }
            return "";
        }

        return null;
    }
}

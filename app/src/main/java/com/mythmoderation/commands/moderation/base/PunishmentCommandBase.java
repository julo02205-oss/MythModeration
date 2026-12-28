package com.mythmoderation.commands.moderation.base;

import com.mythmoderation.MythModeration;
import com.mythmoderation.commands.BaseCommand;
import com.mythmoderation.config.lang.MessageKey;
import com.mythmoderation.util.FlagParser;
import com.mythmoderation.util.PermissionUtil;
import com.mythmoderation.util.TargetResolver;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base class for punishment commands providing common flag permission checking.
 */
public abstract class PunishmentCommandBase extends BaseCommand {

    public PunishmentCommandBase(MythModeration plugin, String permission, boolean playerOnly) {
        super(plugin, permission, playerOnly);
    }

    /**
     * Checks sender has permissions for all flags they've specified.
     * Returns true if all permissions are granted, false otherwise.
     */
    protected boolean checkFlagPermissions(CommandSender sender, FlagParser flags) {
        return checkFlagPermissions(sender, flags, true, true, true);
    }

    /**
     * Checks flag permissions with options to skip certain checks.
     * Uses mythmoderation.flag.* permissions for punishment flags.
     *
     * @param sender The command sender
     * @param flags The parsed flags
     * @param checkIp Whether to check IP-based permissions
     * @param checkModify Whether to check modify permission
     * @param checkDelete Whether to check delete permission
     * @return true if all permissions are granted
     */
    protected boolean checkFlagPermissions(CommandSender sender, FlagParser flags,
                                           boolean checkIp, boolean checkModify, boolean checkDelete) {
        if (checkDelete && flags.isDelete() && !PermissionUtil.hasPermission(sender, "mythmoderation.punish.delete")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isGlobal() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.global")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (checkIp && flags.isIpBased() && !hasIpPermission(sender)) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (checkModify && flags.isModify() && !PermissionUtil.hasPermission(sender, "mythmoderation.punish.modify")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isPublic() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.public")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isSilent() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.silent")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isExtraSilent() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.extrasilent")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isHidden() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.hidden")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.isSkip() && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.skip")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }
        if (flags.getServerOrigin() != null && !PermissionUtil.hasPermission(sender, "mythmoderation.flag.global")) {
            sendMessage(sender, MessageKey.NO_PERMISSION);
            return false;
        }

        return true;
    }

    /**
     * Get the appropriate IP permission for this command type.
     * Override in subclasses to specify different permissions (ipban, ipmute, ipwarn).
     */
    protected boolean hasIpPermission(CommandSender sender) {
        return PermissionUtil.hasPermission(sender, "mythmoderation.ipban");
    }

    /**
     * Check staff weight against a resolved target.
     * Returns false (and sends error message) if sender has lower weight than target.
     */
    protected boolean checkTargetWeight(CommandSender sender, TargetResolver target) {
        if (target == null || target.getUuid() == null) return true;
        Player onlineTarget = Bukkit.getPlayer(target.getUuid());
        if (onlineTarget != null) {
            return checkWeight(sender, onlineTarget);
        }
        return true; // Offline players - allow by default
    }
}

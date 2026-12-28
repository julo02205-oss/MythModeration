package com.mythmoderation.testing;

import java.util.*;

/**
 * Pre-built permission test profiles for the MythModeration permission testing system.
 * Each profile represents a realistic permission configuration to test against.
 */
public class PermissionTestProfiles {

    /**
     * A named test profile with a set of permissions and OP status.
     */
    public record TestProfile(String name, String description, Set<String> permissions, boolean isOp) {
        public MockPermissible createMock() {
            return new MockPermissible(name, permissions, isOp);
        }
    }

    /** All built-in profiles */
    private static final List<TestProfile> ALL_PROFILES = new ArrayList<>();

    static {
        ALL_PROFILES.add(none());
        ALL_PROFILES.add(op());
        ALL_PROFILES.add(helper());
        ALL_PROFILES.add(moderator());
        ALL_PROFILES.add(admin());
        ALL_PROFILES.add(owner());
        ALL_PROFILES.add(tempbanOnly());
        ALL_PROFILES.add(historyPartial());
        ALL_PROFILES.add(flagTester());
        ALL_PROFILES.add(webViewer());
        ALL_PROFILES.add(categoryWildcard());
        ALL_PROFILES.add(weighted());
    }

    public static List<TestProfile> getAllProfiles() {
        return Collections.unmodifiableList(ALL_PROFILES);
    }

    public static TestProfile getByName(String name) {
        for (TestProfile p : ALL_PROFILES) {
            if (p.name().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    // ========================================================================
    // Profile Definitions
    // ========================================================================

    /** No permissions at all, not OP. Everything should be denied. */
    public static TestProfile none() {
        return new TestProfile("NONE", "No permissions - baseline denial test",
                Set.of(), false);
    }

    /** OP player with no explicit permissions. Should bypass all except mythmoderation.webpanel. */
    public static TestProfile op() {
        return new TestProfile("OP", "Operator - bypasses all except protected perms",
                Set.of(), true);
    }

    /** Low-level staff with basic viewing permissions. */
    public static TestProfile helper() {
        return new TestProfile("HELPER", "Low-level staff with basic view access",
                Set.of(
                        "mythmoderation.webpanel",
                        "mythmoderation.staff",
                        "mythmoderation.check",
                        "mythmoderation.logs",
                        "mythmoderation.logs.bans",
                        "mythmoderation.logs.mutes",
                        "mythmoderation.logs.warns",
                        "mythmoderation.logs.kicks",
                        "mythmoderation.info.uuid",
                        "mythmoderation.info.nick",
                        "mythmoderation.warnings",
                        "mythmoderation.alerts.punishments",
                        "mythmoderation.command.seen"
                ), false);
    }

    /** Mid-level staff with punishment capabilities. Inherits helper perms + more. */
    public static TestProfile moderator() {
        return new TestProfile("MODERATOR", "Mid-level staff with punishment access",
                Set.of(
                        // Helper permissions
                        "mythmoderation.webpanel",
                        "mythmoderation.staff",
                        "mythmoderation.check",
                        "mythmoderation.logs",
                        "mythmoderation.warnings",
                        "mythmoderation.command.seen",
                        // Info wildcards
                        "mythmoderation.info.*",
                        // History wildcard
                        "mythmoderation.logs.*",
                        // Punishment commands
                        "mythmoderation.ban",
                        "mythmoderation.tempban",
                        "mythmoderation.mute",
                        "mythmoderation.tempmute",
                        "mythmoderation.warn",
                        "mythmoderation.kick",
                        "mythmoderation.unban",
                        "mythmoderation.unmute",
                        "mythmoderation.unwarn",
                        // Staff tools
                        "mythmoderation.staffchat",
                        "mythmoderation.command.vanish",
                        "mythmoderation.log",
                        "mythmoderation.punish",
                        "mythmoderation.command.viewpunishment",
                        // Alerts
                        "mythmoderation.alerts.punishments",
                        "mythmoderation.alerts.automod",
                        "mythmoderation.alerts.joinleave",
                        "mythmoderation.alerts.watchlist",
                        // Watchlist
                        "mythmoderation.watchlist.add",
                        "mythmoderation.watchlist.remove",
                        // Flags
                        "mythmoderation.flag.silent"
                ), false);
    }

    /** Full admin with all admin features. */
    public static TestProfile admin() {
        return new TestProfile("ADMIN", "Full admin with all management features",
                Set.of(
                        // Moderator core
                        "mythmoderation.webpanel",
                        "mythmoderation.staff",
                        "mythmoderation.admin",
                        "mythmoderation.check",
                        "mythmoderation.logs",
                        "mythmoderation.warnings",
                        "mythmoderation.command.seen",
                        "mythmoderation.info.*",
                        "mythmoderation.logs.*",
                        "mythmoderation.ban",
                        "mythmoderation.tempban",
                        "mythmoderation.ipban",
                        "mythmoderation.mute",
                        "mythmoderation.tempmute",
                        "mythmoderation.ipmute",
                        "mythmoderation.warn",
                        "mythmoderation.kick",
                        "mythmoderation.unban",
                        "mythmoderation.unmute",
                        "mythmoderation.unwarn",
                        "mythmoderation.staffchat",
                        "mythmoderation.command.vanish",
                        "mythmoderation.log",
                        "mythmoderation.punish",
                        "mythmoderation.command.viewpunishment",
                        // Admin wildcards
                        "mythmoderation.admin.*",
                        "mythmoderation.automod.*",
                        "mythmoderation.template.*",
                        "mythmoderation.alerts.*",
                        // Mass
                        "mythmoderation.massban",
                        "mythmoderation.massmute",
                        "mythmoderation.masswarn",
                        "mythmoderation.masskick",
                        // Punishment modifiers
                        "mythmoderation.punish.delete",
                        "mythmoderation.punish.modify",
                        "mythmoderation.punish.permanent",
                        // Flags
                        "mythmoderation.flag.*",
                        // Commands
                        "mythmoderation.cmdblacklist",
                        "mythmoderation.cmdunblacklist",
                        // Watchlist
                        "mythmoderation.watchlist.add",
                        "mythmoderation.watchlist.remove",
                        // Staff tools
                        "mythmoderation.command.fly",
                        "mythmoderation.command.invsee",
                        "mythmoderation.command.echest",
                        "mythmoderation.disguise",
                        "mythmoderation.staffmode",
                        "mythmoderation.lockdown",
                        // Monitoring
                        "mythmoderation.monitoring.*",
                        // Replay
                        "mythmoderation.replay.*",
                        // Status
                        "mythmoderation.status.*"
                ), false);
    }

    /** Owner with mythmoderation.* wildcard (NOT OP). Tests wildcard grants all except protected. */
    public static TestProfile owner() {
        return new TestProfile("OWNER", "Wildcard mythmoderation.* - grants all except protected",
                Set.of("mythmoderation.*"), false);
    }

    /** Edge case: can tempban but not permanent ban. */
    public static TestProfile tempbanOnly() {
        return new TestProfile("TEMPBAN_ONLY", "Edge case - tempban without permanent ban",
                Set.of("mythmoderation.tempban"), false);
    }

    /** Edge case: can see bans and mutes but not warns or kicks in history. */
    public static TestProfile historyPartial() {
        return new TestProfile("HISTORY_PARTIAL", "Edge case - partial history access",
                Set.of(
                        "mythmoderation.logs",
                        "mythmoderation.logs.bans",
                        "mythmoderation.logs.mutes"
                ), false);
    }

    /** Edge case: has some flags but not all. */
    public static TestProfile flagTester() {
        return new TestProfile("FLAG_TESTER", "Edge case - some punishment flags only",
                Set.of(
                        "mythmoderation.ban",
                        "mythmoderation.flag.silent",
                        "mythmoderation.flag.public"
                ), false);
    }

    /** Minimal web panel access - can log in and see limited data. */
    public static TestProfile webViewer() {
        return new TestProfile("WEB_VIEWER", "Minimal web panel with limited data access",
                Set.of(
                        "mythmoderation.webpanel",
                        "mythmoderation.staff",
                        "mythmoderation.logs.bans",
                        "mythmoderation.info.uuid"
                ), false);
    }

    /** Tests category wildcard resolution. mythmoderation.logs.* should grant all history sub-perms. */
    public static TestProfile categoryWildcard() {
        return new TestProfile("CATEGORY_WILDCARD", "Tests category wildcard resolution",
                Set.of("mythmoderation.logs.*"), false);
    }

    /** Tests weight system - has weight.10 which limits who they can punish. */
    public static TestProfile weighted() {
        return new TestProfile("WEIGHTED", "Weight system test - weight.10 staff member",
                Set.of(
                        "mythmoderation.ban",
                        "mythmoderation.mute",
                        "mythmoderation.kick",
                        "mythmoderation.warn",
                        "mythmoderation.weight.10"
                ), false);
    }

    // ========================================================================
    // Custom profile builder
    // ========================================================================

    /** Create a custom profile from a set of permissions. */
    public static TestProfile custom(String name, Set<String> permissions, boolean isOp) {
        return new TestProfile(name, "Custom profile", new HashSet<>(permissions), isOp);
    }

    /** Create a profile from a real player's permissions. */
    public static TestProfile fromPermissions(String playerName, Set<String> permissions, boolean isOp) {
        return new TestProfile(playerName, "Live permissions for " + playerName,
                new HashSet<>(permissions), isOp);
    }
}

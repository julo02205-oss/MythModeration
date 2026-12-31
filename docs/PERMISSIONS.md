# MythModeration Permissions Reference

Complete reference for all MythModeration permissions. This document covers command permissions, notification permissions, bypass permissions, and planned future permissions for granular web panel access.

---

## Table of Contents

- [Wildcard Permissions](#wildcard-permissions)
- [Punishment Commands](#punishment-commands)
- [Unpunishment Commands](#unpunishment-commands)
- [Punishment Flags](#punishment-flags)
- [Check & History Commands](#check--history-commands)
- [Account & IP Commands](#account--ip-commands)
- [Staff Tools](#staff-tools)
- [Vanish System](#vanish-system)
- [Disguise System](#disguise-system)
- [Administrative](#administrative)
- [Bypass Permissions](#bypass-permissions)
- [Notification Permissions](#notification-permissions)
- [Web Panel Permissions](#web-panel-permissions)
  - [Web Panel Configuration Permissions](#web-panel-configuration-permissions)
- [Planned Permissions (Future)](#planned-permissions-future)

---

## Wildcard Permissions

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.*` | Access to ALL MythModeration features | op |
| `mythmoderation.command.*` | Access to all MythModeration commands | op |
| `mythmoderation.notify.*` | Receive all staff notifications | op |
| `mythmoderation.bypass.*` | Bypass all restrictions | op |

---

## Punishment Commands

### Ban Commands

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.ban` | Ban players permanently or temporarily | `/ban <player> [duration] [reason]` | op |
| `mythmoderation.tempban` | Temporarily ban players (duration required) | `/tempban <player> <duration> [reason]` | op |
| `mythmoderation.ipban` | Ban players by IP address (affects all accounts) | `/ipban <player> [duration] [reason]` | op |

### Mute Commands

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.mute` | Mute players permanently or temporarily | `/mute <player> [duration] [reason]` | op |
| `mythmoderation.tempmute` | Temporarily mute players (duration required) | `/tempmute <player> <duration> [reason]` | op |
| `mythmoderation.ipmute` | Mute players by IP address | `/ipmute <player> [duration] [reason]` | op |

### Other Punishments

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.warn` | Issue warnings to players | `/warn <player> [duration] [reason]` | op |
| `mythmoderation.ipwarn` | Warn players by IP address | `/ipwarn <player> [duration] [reason]` | op |
| `mythmoderation.kick` | Kick players from the server | `/kick <player> [reason]` | op |
| `mythmoderation.punish` | Open the punishment GUI | `/punish [player]` | op |

---

## Unpunishment Commands

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.unban` | Remove active bans | `/unban <player\|caseId> [reason]` | op |
| `mythmoderation.unmute` | Remove active mutes | `/unmute <player\|caseId> [reason]` | op |
| `mythmoderation.unwarn` | Remove active warnings | `/unwarn <player\|caseId> [reason]` | op |
| `mythmoderation.clearwarnings` | Clear ALL warnings for a player | `/clearwarnings <player>` | op |

---

## Punishment Flags

These permissions control access to punishment command flags.

| Permission | Flag | Description | Default |
| ------------ | ------ | ------------- | --------- |
| `mythmoderation.delete` | `-d` | Delete punishments entirely (removes from history) | op |
| `mythmoderation.delete.own` | `-d` | Delete only your own punishments | op |
| `mythmoderation.modify` | `-m` | Modify existing punishments | op |
| `mythmoderation.modify.own` | `-m` | Modify only your own punishments | op |
| `mythmoderation.server.global` | `-g` | Create network-wide global punishments | op |
| `mythmoderation.public` | `-p` | Override silent defaults, make punishment public | op |
| `mythmoderation.notify.silent` | `-s` | Create silent punishments (staff-only notification) | op |
| `mythmoderation.extrasilent` | `-S` | Create extra-silent punishments (no notifications) | op |
| `mythmoderation.admin` | `--hide`, `--skip`, `--server-origin` | Administrative flags for special cases | op |

---

## Check & History Commands

### Player Checks

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.check` | View comprehensive player information panel | `/check <player>` | op |
| `mythmoderation.check.ip` | See IP addresses in `/check` output | - | op |
| `mythmoderation.checkban` | Check if a player is banned | `/checkban <player\|caseId>` | op |
| `mythmoderation.checkmute` | Check if a player is muted | `/checkmute <player\|caseId>` | op |
| `mythmoderation.checkwarn` | View active warnings for a player | `/checkwarn <player\|caseId>` | op |

### History & Lists

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.history` | View punishment history for a player | `/history <player> [type]` | op |
| `mythmoderation.staffhistory` | View punishments issued by a staff member | `/staffhistory <staff> [type]` | op |
| `mythmoderation.warnings` | View your own active warnings | `/warnings [player]` | **true** |
| `mythmoderation.banlist` | View paginated list of active bans | `/banlist [page]` | op |
| `mythmoderation.mutelist` | View paginated list of active mutes | `/mutelist [page]` | op |
| `mythmoderation.warnlist` | View paginated list of active warnings | `/warnlist [page]` | op |
| `mythmoderation.command.viewpunishment` | View detailed punishment info by case ID | `/viewpunishment <caseId>` | op |
| `mythmoderation.modlog` | View moderation activity log | `/modlog <player> [filter]` | op |

---

## Account & IP Commands

> **Sensitive Data**: These commands expose player IP addresses and account associations.

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.dupeip` | Check for alt accounts sharing IPs | `/dupeip <player\|ip>` | op |
| `mythmoderation.iphistory` | View complete IP history for a player | `/iphistory <player>` | op |
| `mythmoderation.ipreport` | Show duplicate IPs among online players | `/ipreport` | op |
| `mythmoderation.geoip` | View player's country/region from IP | `/geoip <player>` | op |
| `mythmoderation.lastuuid` | Display player's UUID | `/lastuuid <player>` | op |
| `mythmoderation.namehistory` | View previous usernames for a player | `/namehistory <player>` | op |

---

## Staff Tools

### Staff Chat

| Permission | Description | Command | Default |
|------------|-------------|---------|---------|
| `mythmoderation.staffchat` | Use staff chat | `/staffchat <message>` or `/sc` | op |
| `mythmoderation.staffhelp` | Request help from online staff | `/staffhelp` | **true** |

### Watchlist

| Permission | Description | Command | Default |
|------------|-------------|---------|---------|
| `mythmoderation.command.watchlist` | Manage watchlist of suspicious players | `/watchlist [add\|remove\|list\|note]` | op |

### Command Blacklist

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.cmdblacklist` | Blacklist commands for specific players | `/cmdblacklist <player> <command> [duration]` | op |
| `mythmoderation.cmdunblacklist` | Remove command blacklists | `/cmdunblacklist <player> <command>` | op |
| `mythmoderation.cmdhistory` | View command history for a player | `/cmdhistory <player> [page]` | op |

### Activity Logs

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.log` | View player activity logs | `/log <player> [action:type] [time:duration]` | op |
| `mythmoderation.log.view` | Alias for `mythmoderation.log` | - | op |
| `mythmoderation.log.teleport` | Teleport to locations from activity log | Click in log GUI | op |

### Player Info

| Permission | Description | Command | Default |
|------------|-------------|---------|---------|
| `mythmoderation.command.seen` | View when a player was last online | `/seen <player>` | op |
| `mythmoderation.command.seen.ip` | See IP address in `/seen` output | - | op |

### Rules

| Permission | Description | Command | Default |
|------------|-------------|---------|---------|
| `mythmoderation.rules` | View server rules | `/rules [page\|category]` | **true** |

---

## Vanish System

### Core Vanish

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.vanish` | Toggle vanish for yourself | op |
| `mythmoderation.vanish.others` | Toggle vanish for other players | op |
| `mythmoderation.command.vanish` | Use the vanish command | op |
| `mythmoderation.command.vanish.others` | Vanish/unvanish other players | op |

### Vanish Levels

Vanish levels create a hierarchy - higher levels can see lower levels.

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.vanish.level.1` | Vanish at level 1 (basic) | false |
| `mythmoderation.vanish.level.2` | Vanish at level 2 | false |
| `mythmoderation.vanish.level.3` | Vanish at level 3 | false |
| `mythmoderation.vanish.level.*` | Vanish at any level | false |
| `mythmoderation.vanish.see.level.1` | See players vanished at level 1 | false |
| `mythmoderation.vanish.see.level.2` | See players vanished at level 2 | false |
| `mythmoderation.vanish.see.level.3` | See players vanished at level 3 | false |
| `mythmoderation.vanish.see.level.*` | See all vanished players | false |

### Vanish Behaviors

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.vanish.pickup` | Pick up items while vanished | false |
| `mythmoderation.vanish.chat` | Chat while vanished | false |
| `mythmoderation.vanish.place` | Place blocks while vanished | false |
| `mythmoderation.vanish.break` | Break blocks while vanished | false |
| `mythmoderation.vanish.attack` | Attack entities while vanished | false |
| `mythmoderation.vanish.mobattack` | Be attacked by mobs while vanished | false |
| `mythmoderation.vanish.flight` | Automatically enable flight when vanishing | op |
| `mythmoderation.vanish.keepfly` | Keep flight after unvanishing | op |
| `mythmoderation.vanish.spectator` | Double-sneak to toggle spectator mode | op |

---

## Disguise System

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.disguise` | Use disguise commands | op |
| `mythmoderation.command.disguise` | Access `/disguise` command | op |
| `mythmoderation.disguise.rank.<rank>` | Disguise as a specific rank (e.g., `mythmoderation.disguise.rank.vip`) | false |
| `mythmoderation.disguise.rank.*` | Disguise as any rank | false |

---

## Administrative

### Core Admin

| Permission | Description | Command | Default |
|------------|-------------|---------|---------|
| `mythmoderation.admin` | Full administrative access | Various | op |
| `mythmoderation.command.admin` | Admin-only commands (replay, etc.) | `/replay`, `/mx` subcommands | op |

### Server Management

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.lockdown` | Enable/disable server lockdown | `/lockdown [local\|global] [end]` | op |
| `mythmoderation.lockdown.bypass` | Join during lockdown | - | op |
| `mythmoderation.prunehistory` | Remove old punishments from history | `/prunehistory <player> [duration]` | op |
| `mythmoderation.staffrollback` | Rollback all punishments by a staff member | `/staffrollback <staff> [duration]` | op |

### Configuration

| Permission | Description | Command | Default |
| ------------ | ------------- | --------- | --------- |
| `mythmoderation.reload` | Reload plugin configuration | `/myths reload` | op |
| `mythmoderation.info` | View database and plugin info | `/myths info` | op |
| `mythmoderation.servers` | View connected proxy servers | `/myths servers` | op |
| `mythmoderation.reveal` | Reveal randomized punishment IDs | `/myths reveal <id>` | op |
| `mythmoderation.broadcast` | Network-wide broadcasts | `/myths broadcast <message>` | op |
| `mythmoderation.timezone` | Manage timezone settings | `/myths timezone` | op |
| `mythmoderation.reset-templates` | Reset punishment template progression | `/myths reset-templates <player>` | op |
| `mythmoderation.allow` | Manage allowed users list | `/myths allow` | op |
| `mythmoderation.unlink` | Unlink IP associations | `/myths unlink` | op |

---

## Bypass Permissions

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.bypass.*` | Bypass all restrictions | op |
| `mythmoderation.bypass.mute` | Chat while muted | false |
| `mythmoderation.bypass.slowmode` | Bypass chat slowmode | op |
| `mythmoderation.bypass.chatdisable` | Chat when chat is globally disabled | op |
| `mythmoderation.bypass.automod` | Bypass all automod filters | op |
| `mythmoderation.bypass.automod.nickname` | Bypass nickname automod checks | op |

---

## Notification Permissions

These control which staff notifications a player receives.

| Permission | Description | Default |
| ------------ | ------------- | --------- |
| `mythmoderation.notify.*` | Receive all notifications | op |
| `mythmoderation.notify.punishments` | See punishment broadcasts | op |
| `mythmoderation.notify.automod` | See automod trigger alerts | op |
| `mythmoderation.notify.anticheat` | See anticheat violation alerts | op |
| `mythmoderation.notify.staffchat` | Access to staff chat messages | op |
| `mythmoderation.notify.broadcast` | Receive network-wide broadcasts | op |
| `mythmoderation.notify.silent` | See silent punishment notifications | op |

---

## Staff Settings & Alert Permissions

### Core Staff Permission

| Permission | Description | Default |
|------------|-------------|---------|
| `mythmoderation.staff` | Master staff permission - required for staff settings and alert configuration. Players with this permission have their alert settings stored in the database. | op |

### Alert Type Permissions

These control which alert types a staff member can see. Each alert type can be configured (Everyone, Watchlist Only, Off) in the staff settings GUI if the player has the corresponding permission.

| Permission | Description | Alert Type | Default |
| ------------ | ------------- | ------------ | --------- |
| `mythmoderation.alerts.*` | Receive all alert types | All | op |
| `mythmoderation.alerts.ban` | See ban alerts | Ban | op |
| `mythmoderation.alerts.kick` | See kick alerts | Kick | op |
| `mythmoderation.alerts.mute` | See mute alerts | Mute | op |
| `mythmoderation.alerts.warn` | See warn alerts | Warn | op |
| `mythmoderation.alerts.pardon` | See pardon/unban/unmute alerts | Pardon | op |
| `mythmoderation.alerts.anticheat` | See anticheat violation alerts | Anticheat | op |
| `mythmoderation.alerts.automod` | See automod trigger alerts | Automod | op |
| `mythmoderation.alerts.commands` | See command monitoring alerts | Command | op |
| `mythmoderation.alerts.nickname` | See inappropriate nickname alerts | Nickname | op |
| `mythmoderation.alerts.joinleave` | See join/leave alerts (in-game only) | Join/Leave | op |
| `mythmoderation.alerts.lag` | See server lag/status alerts | Lag | op |
| `mythmoderation.alerts.watchlist` | See watchlist activity alerts | Watchlist | op |
| `mythmoderation.alerts.staffchat` | See staff chat messages | Staff Chat | op |
| `mythmoderation.alerts.punishments` | Legacy punishment alerts | Punishment | op |

### Alert Level Options

Staff members can configure each alert type with these options:

| Level | Description |
| ------- | ------------- |
| **Everyone** | Receive alerts for all players (default for most alerts) |
| **Watchlist Only** | Only receive alerts for players on the watchlist |
| **Off** | Do not receive these alerts |

### Command Alert Special Options

Command alerts have additional configuration:

| Level | Description |
| ------- | ------------- |
| **Everyone** | See all player commands |
| **Watchlist Only** | Only see commands from watchlist players |
| **Blacklisted Only** | Only see blacklisted command attempts (default) |
| **Off** | No command alerts |

### GUI Behavior

- If a staff member lacks permission for an alert type, the GUI shows a barrier icon
- The alert is still visible in the GUI but cannot be configured
- Settings are synced to the database and web panel

---

## Web Panel Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `mythmoderation.webpanel` | Connect to and use the web panel | op |

### Web Panel Configuration Permissions

These permissions control which configuration sections a staff member can view and modify in the web panel Settings/Configuration page. Without the required permission, the backend will not send the config data and will reject save attempts.

| Permission | Description | Config Section | Default |
| ------------ | ------------- | ---------------- | --------- |
| `mythmoderation.admin.*` | Access to all admin configuration sections | All | op |
| `mythmoderation.admin.warnings` | View and modify warning settings (escalation, categories, tiers) | Warning Settings | op |
| `mythmoderation.admin.mutes` | View and modify mute settings (blocked channels, staff visibility) | Mute Settings | op |
| `mythmoderation.admin.lockdown` | View and modify lockdown settings (MOTD, kick message) | Server Lockdown | op |
| `mythmoderation.admin.notifications` | View and modify notification settings (join/leave visibility) | Notification Config | op |
| `mythmoderation.admin.activitylog` | View and modify activity log settings (log types, retention) | Activity Log Config | op |
| `mythmoderation.admin.evidence` | View and modify evidence settings (file size, requirements) | Evidence Config | op |
| `mythmoderation.admin.commandblacklist` | View and modify command blacklist configuration | Command Blacklist | op |
| `mythmoderation.admin.permissions` | Manage ranks and permissions from web panel | Permission System | op |
| `mythmoderation.anticheat.configure` | View and modify anticheat integration settings | Anticheat Integration | op |

**Backend Enforcement:**

- **GET_SERVER_SETTINGS**: Each config section is only included in the response if the user has the corresponding permission. Users without permission receive server info and database stats but not the restricted config data.
- **UPDATE_* handlers**: Each save handler checks the required permission before applying changes. If denied, a `PERMISSION_DENIED` error is returned.

**Frontend Enforcement:**

- The `gateConfigPermissions()` function in `app.js` disables configuration cards with a lock overlay when the user lacks the corresponding permission.

---

## Planned Permissions (Future)

The following permissions are planned for future releases to provide granular control over web panel access and sensitive data visibility.

### Web Panel Access Control

```yaml
# Page Access
mythmoderation.panel.dashboard          # View dashboard
mythmoderation.panel.players            # View players list
mythmoderation.panel.punishments        # View punishments list
mythmoderation.panel.templates          # View/manage templates
mythmoderation.panel.automod            # View/manage automod rules
mythmoderation.panel.settings           # Access settings page
mythmoderation.panel.logs               # View activity logs
mythmoderation.panel.devtools           # Access developer tools

# Player Data Visibility
mythmoderation.panel.view.ip            # See player IP addresses
mythmoderation.panel.view.alts          # See alt account associations
mythmoderation.panel.view.geoip         # See player location data
mythmoderation.panel.view.history       # See full punishment history
mythmoderation.panel.view.sessions      # See login session history

# Actions
mythmoderation.panel.action.punish      # Create punishments from panel
mythmoderation.panel.action.revoke      # Revoke punishments from panel
mythmoderation.panel.action.kick        # Kick players from panel
mythmoderation.panel.action.watchlist   # Manage watchlist from panel
mythmoderation.panel.action.staffchat   # Send staff chat from panel
mythmoderation.panel.action.clearChat   # Clear chat from panel
mythmoderation.panel.action.lockdown    # Toggle lockdown from panel
mythmoderation.panel.action.update      # Trigger plugin updates

# Template Management
mythmoderation.panel.templates.create   # Create new templates
mythmoderation.panel.templates.edit     # Edit existing templates
mythmoderation.panel.templates.delete   # Delete templates

# Automod Management
mythmoderation.panel.automod.create     # Create automod rules
mythmoderation.panel.automod.edit       # Edit automod rules
mythmoderation.panel.automod.delete     # Delete automod rules
mythmoderation.panel.automod.toggle     # Enable/disable rules

# Settings
mythmoderation.panel.settings.chat      # Modify chat settings
mythmoderation.panel.settings.mute      # Modify mute settings
mythmoderation.panel.settings.anticheat # Modify anticheat settings
```

### Sensitive Data Tiers

```yaml
# Tier 1: Basic Staff (Helper/Trial Mod)
mythmoderation.data.tier1:
  - View player names and UUIDs
  - View punishment reasons
  - View warning counts

# Tier 2: Moderator
mythmoderation.data.tier2:
  - Everything in Tier 1
  - View punishment history
  - View first/last join times
  - View session counts

# Tier 3: Senior Staff
mythmoderation.data.tier3:
  - Everything in Tier 2
  - View IP addresses
  - View alt accounts
  - View GeoIP data
  - View login sessions

# Tier 4: Administrator
mythmoderation.data.tier4:
  - Everything in Tier 3
  - View staff action history
  - View audit logs
  - Access developer tools
```

---

## Permission Setup Examples

### Helper/Trial Moderator

```yaml
permissions:
  - mythmoderation.warn
  - mythmoderation.kick
  - mythmoderation.check
  - mythmoderation.history
  - mythmoderation.staffchat
  - mythmoderation.notify.punishments
  - mythmoderation.notify.staffchat
```

### Moderator

```yaml
permissions:
  - mythmoderation.ban
  - mythmoderation.mute
  - mythmoderation.warn
  - mythmoderation.kick
  - mythmoderation.tempmute
  - mythmoderation.tempban
  - mythmoderation.unban
  - mythmoderation.unmute
  - mythmoderation.unwarn
  - mythmoderation.check
  - mythmoderation.check.ip
  - mythmoderation.history
  - mythmoderation.dupeip
  - mythmoderation.vanish
  - mythmoderation.staffchat
  - mythmoderation.command.watchlist
  - mythmoderation.notify.*
  - mythmoderation.webpanel
```

### Senior Moderator

```yaml
permissions:
  - mythmoderation.command.*
  - mythmoderation.notify.*
  - mythmoderation.vanish.*
  - mythmoderation.webpanel
  - -mythmoderation.admin  # Exclude admin
  - -mythmoderation.staffrollback  # Exclude dangerous commands
```

### Administrator

```yaml
permissions:
  - mythmoderation.*
```

---

## Notes

1. **Default Values**: `op` means operators have the permission by default. `true` means all players have it. `false` means no one has it by default.

2. **Wildcard Children**: Wildcard permissions (ending in `.*`) automatically grant all child permissions.

3. **Negative Permissions**: Use `-permission.node` in most permission plugins to explicitly deny a permission.

4. **LuckPerms Integration**: MythModeration integrates with LuckPerms for rank display and permission checks.

---

*Last updated: 2026-02-07*
*MythModeration Version: 2.0-dev (Build 265)*

# MythModeration Dev Build - Tester Guide

Welcome to the MythModeration dev build testing program! This guide covers everything you need to install, configure, and use the plugin.

**Current Version:** 2.0dev
**Requires:** Paper/Spigot 1.21+
**Java:** 21+

---

## Table of Contents

- [Installation](#installation)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [Commands](#commands)
- [Permissions](#permissions)
- [Web Panel](#web-panel)
- [Features](#features)
- [Reporting Issues](#reporting-issues)

---

## Installation

1. Drop `MythModeration-licensed-XXXXXXXX.jar` into your server's `plugins/` folder
2. Start (or restart) the server
3. MythModeration will generate its config at `plugins/MythModeration/config.yml`
4. Configure to your liking (see below), then `/myths reload`

**Dependencies (optional but recommended):**

- [LuckPerms](https://luckperms.net/) - For rank display, permission management, and web panel rank sync
- An anticheat plugin (Grim, Vulcan, Matrix, etc.) - MythModeration auto-detects and integrates

---

## Configuration

The main config is at `plugins/MythModeration/config.yml`. Key sections:

### General

```yaml
general:
  language: en_US          # en_US, es_ES, de_DE, fr_FR, pt_BR, zh_CN
  timezone: America/Chicago # Your timezone
  debug: false
```

### Web Panel

```yaml
webpanel:
  enabled: true            # Enable the staff web panel
  port: 8080               # Port for HTTP + WebSocket
  host: ''                 # Public IP (leave empty to auto-detect)
  server-name: 'My Server' # Name shown in the panel
```

### Gateway (Easy Panel Access)

```yaml
gateway:
  enabled: true            # Connects to admin.originascendants.com
  # When enabled, your panel is accessible at: admin.originascendants.com/{server-id}/
  # No port forwarding or SSL setup required!
```

### Database

```yaml
database:
  type: sqlite             # sqlite or mysql
  mysql:
    host: localhost
    port: 3306
    database: mythmoderation
    username: root
    password: ''
```

### Anticheat Integration

```yaml
anticheat:
  auto-detect: true        # Automatically hooks into installed anticheats
  provider: auto           # auto, grim, vulcan, matrix, spartan, ncp, themis, foxaddition, lightac
  rebrand-alerts: true     # Show MythModeration-styled alerts instead of native ones
  alerts:
    enabled: true
    min-vl: 5              # Minimum violation level before alerting
    cooldown: 5            # Seconds between alerts for same player
```

### Warning Escalation

```yaml
warnings:
  default-expiry: 30d
  auto-punishments:
    3:                     # After 3 warnings in 7 days...
      within: 7d
      action: mute
      duration: 1h
    5:
      within: 14d
      action: mute
      duration: 1d
    7:
      within: 30d
      action: ban
      duration: 7d
    10:                    # 10 warnings ever = permban
      within: 0
      action: ban
      duration: permanent
```

### Vanish

```yaml
vanish:
  hide-from-tablist: true
  silent-containers: true
  no-footsteps: true
  save-vanish-state: true  # Persist across restarts
  use-packet-level: true   # NMS-level hiding (most thorough)
  levels:
    enabled: true          # Level-based visibility hierarchy
```

### Replay System

```yaml
replay:
  enabled: true
  record-on-anticheat: true   # Auto-record on AC alerts
  record-watchlist: true       # Auto-record watchlisted players
  max-duration-seconds: 300
  max-stored: 1000
```

---

## Getting Started

### First-Time Setup

1. **Grant yourself permissions:** If you're OP, you already have all permissions (except `mythmoderation.webpanel` which must be explicitly granted)
2. **Set up the web panel:**
   - Run `/myths connect` for a quick 30-minute panel link
   - Or `/myths gettoken` for a permanent access token
3. **Test basic commands:** `/ban`, `/mute`, `/warn`, `/check`, `/vanish`

### Connecting to the Web Panel

**Option A: Via Gateway (Recommended)**

- Ensure `gateway.enabled: true` in config
- The panel URL will be: `admin.originascendants.com/{your-server-id}/`
- Your server ID is logged on startup: `[MythModeration] [Identity] Server ID: abc1def2`

**Option B: Direct Access**

- Ensure `webpanel.enabled: true` and port 8080 is accessible
- Visit `http://your-server-ip:8080`
- Authenticate with your token from `/myths gettoken`

---

## Commands

### Punishment Commands

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/ban <player> [duration] [reason]` | `mythmoderation.ban` | Ban a player (no duration = permanent) |
| `/tempban <player> <duration> [reason]` | `mythmoderation.tempban` | Temporary ban (duration required) |
| `/mute <player> [duration] [reason]` | `mythmoderation.mute` | Mute a player |
| `/tempmute <player> <duration> [reason]` | `mythmoderation.tempmute` | Temporary mute |
| `/warn <player> [duration] [reason]` | `mythmoderation.warn` | Warn a player |
| `/kick <player> [reason]` | `mythmoderation.kick` | Kick a player |
| `/ipban <player> [duration] [reason]` | `mythmoderation.ipban` | IP ban (affects all accounts on that IP) |
| `/ipmute <player> [duration] [reason]` | `mythmoderation.ipmute` | IP mute |
| `/punish [player]` | `mythmoderation.punish` | Open punishment GUI |

### Unpunishment Commands

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/unban <player\|caseId> [reason]` | `mythmoderation.unban` | Remove a ban |
| `/unmute <player\|caseId> [reason]` | `mythmoderation.unmute` | Remove a mute |
| `/unwarn <player\|caseId> [reason]` | `mythmoderation.unwarn` | Remove a warning |
| `/clearwarnings <player>` | `mythmoderation.clearwarnings` | Clear all warnings |

### Check & History Commands

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/check <player>` | `mythmoderation.check` | View comprehensive player info panel |
| `/checkban <player\|caseId>` | `mythmoderation.checkban` | Check if player is banned |
| `/checkmute <player\|caseId>` | `mythmoderation.checkmute` | Check if player is muted |
| `/checkwarn <player\|caseId>` | `mythmoderation.checkwarn` | Check active warnings |
| `/history <player> [type]` | `mythmoderation.history` | View punishment history |
| `/staffhistory <staff> [type]` | `mythmoderation.staffhistory` | View staff's issued punishments |
| `/viewpunishment <caseId>` | `mythmoderation.command.viewpunishment` | View punishment details by case ID |
| `/modlog <player> [filter]` | `mythmoderation.modlog` | View moderation log |

### IP & Account Commands

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/dupeip <player\|ip>` | `mythmoderation.dupeip` | Find alt accounts sharing IPs |
| `/iphistory <player>` | `mythmoderation.iphistory` | View IP history |
| `/ipreport` | `mythmoderation.ipreport` | Show duplicate IPs among online players |
| `/geoip <player>` | `mythmoderation.geoip` | View player country/region |
| `/lastuuid <player>` | `mythmoderation.lastuuid` | Display player UUID |
| `/namehistory <player>` | `mythmoderation.namehistory` | View previous usernames |

### Staff Tools

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/staffchat <message>` (or `/sc`) | `mythmoderation.staffchat` | Staff-only chat channel |
| `/vanish` (or `/v`) | `mythmoderation.vanish` | Toggle vanish mode |
| `/watchlist [add\|remove\|list\|note] [player]` | `mythmoderation.command.watchlist` | Manage suspicious players |
| `/seen <player>` | `mythmoderation.command.seen` | View when player was last online |
| `/log <player> [action:type] [time:duration]` | `mythmoderation.log` | View activity logs |
| `/cmdblacklist <player> <command> [duration]` | `mythmoderation.cmdblacklist` | Block commands for a player |
| `/disguise [name] [rank]` | `mythmoderation.disguise` | Disguise as another player |
| `/rules` | `mythmoderation.rules` | View server rules |

### Admin Commands

| Command | Permission | Description |
| --------- | ----------- | ------------- |
| `/myths reload` | `mythmoderation.reload` | Reload configuration |
| `/myths connect` | `mythmoderation.webpanel` | Get quick 30-min web panel link |
| `/myths gettoken` | `mythmoderation.webpanel` | Generate permanent panel token |
| `/myths replay [start\|stop\|play\|list]` | `mythmoderation.command.admin` | Replay system |
| `/myths chat [enable\|disable\|slowmode\|clear]` | `mythmoderation.admin` | Chat management |
| `/myths automod` | `mythmoderation.admin` | Open automod configuration GUI |
| `/myths settings` | `mythmoderation.admin` | Open staff settings GUI |
| `/myths broadcast <message>` | `mythmoderation.broadcast` | Network-wide broadcast |
| `/lockdown [local\|global] [end]` | `mythmoderation.lockdown` | Server lockdown mode |
| `/staffrollback <staff> [duration]` | `mythmoderation.staffrollback` | Rollback a staff member's punishments |
| `/prunehistory <player> [duration]` | `mythmoderation.prunehistory` | Remove old punishment history |

### Command Flags

Most punishment commands support these flags:

| Flag | Permission | Description |
| ------ | ----------- | ------------- |
| `-s` | `mythmoderation.notify.silent` | Silent (staff-only notification) |
| `-S` | `mythmoderation.extrasilent` | Extra-silent (no notifications at all) |
| `-g` | `mythmoderation.server.global` | Global (all servers on network) |
| `-p` | `mythmoderation.public` | Override silent defaults, make public |
| `-d` | `mythmoderation.delete` | Delete punishment from history entirely |
| `-m` | `mythmoderation.modify` | Modify an existing punishment |

### Duration Format

| Unit | Example | Meaning |
| ------ | --------- | --------- |
| `s` | `30s` | 30 seconds |
| `m` | `10m` | 10 minutes |
| `h` | `2h` | 2 hours |
| `d` | `7d` | 7 days |
| `w` | `2w` | 2 weeks |
| `mo` | `1mo` | 1 month |
| `y` | `1y` | 1 year |

**Combined:** `1mo3d12h` = 1 month, 3 days, 12 hours
**Permanent:** Use `perm`, `permanent`, or omit duration

---

## Permissions

### Quick Setup (LuckPerms)

**Helper/Trial Mod:**

```
/lp group helper permission set mythmoderation.warn true
/lp group helper permission set mythmoderation.kick true
/lp group helper permission set mythmoderation.check true
/lp group helper permission set mythmoderation.history true
/lp group helper permission set mythmoderation.staffchat true
/lp group helper permission set mythmoderation.notify.punishments true
/lp group helper permission set mythmoderation.notify.staffchat true
```

**Moderator:**

```
/lp group moderator permission set mythmoderation.ban true
/lp group moderator permission set mythmoderation.mute true
/lp group moderator permission set mythmoderation.warn true
/lp group moderator permission set mythmoderation.kick true
/lp group moderator permission set mythmoderation.tempmute true
/lp group moderator permission set mythmoderation.tempban true
/lp group moderator permission set mythmoderation.unban true
/lp group moderator permission set mythmoderation.unmute true
/lp group moderator permission set mythmoderation.unwarn true
/lp group moderator permission set mythmoderation.check true
/lp group moderator permission set mythmoderation.check.ip true
/lp group moderator permission set mythmoderation.history true
/lp group moderator permission set mythmoderation.dupeip true
/lp group moderator permission set mythmoderation.vanish true
/lp group moderator permission set mythmoderation.staffchat true
/lp group moderator permission set mythmoderation.command.watchlist true
/lp group moderator permission set mythmoderation.notify.* true
/lp group moderator permission set mythmoderation.webpanel true
```

**Senior Moderator:**

```
/lp group seniormod permission set mythmoderation.command.* true
/lp group seniormod permission set mythmoderation.notify.* true
/lp group seniormod permission set mythmoderation.vanish.* true
/lp group seniormod permission set mythmoderation.webpanel true
```

**Administrator:**

```
/lp group admin permission set mythmoderation.* true
```

### Wildcard Permissions

| Permission | Description |
| ------------ | ------------- |
| `mythmoderation.*` | Everything |
| `mythmoderation.command.*` | All commands |
| `mythmoderation.notify.*` | All staff notifications |
| `mythmoderation.bypass.*` | All bypass permissions |
| `mythmoderation.vanish.*` | All vanish features |
| `mythmoderation.alerts.*` | All alert types |
| `mythmoderation.admin.*` | All admin config sections |

### Important Notes

- **OP** gets all permissions **except** `mythmoderation.webpanel` (must be explicitly granted)
- **Negative permissions** work: `-mythmoderation.admin` denies admin access even with `mythmoderation.*`
- Wildcards cascade: `mythmoderation.command.*` grants `mythmoderation.ban`, `mythmoderation.mute`, etc.

### Bypass Permissions

| Permission | Description |
| ------------ | ------------- |
| `mythmoderation.bypass.mute` | Chat while muted |
| `mythmoderation.bypass.slowmode` | Bypass chat slowmode |
| `mythmoderation.bypass.chatdisable` | Chat when globally disabled |
| `mythmoderation.bypass.automod` | Bypass all automod filters |

### Notification Permissions

| Permission | Description |
| ------------ | ------------- |
| `mythmoderation.notify.punishments` | See punishment broadcasts |
| `mythmoderation.notify.automod` | See automod trigger alerts |
| `mythmoderation.notify.anticheat` | See anticheat violation alerts |
| `mythmoderation.notify.staffchat` | Access staff chat messages |
| `mythmoderation.notify.silent` | See silent punishment notifications |

### Vanish Permissions

| Permission | Description |
| ------------ | ------------- |
| `mythmoderation.vanish` | Toggle vanish |
| `mythmoderation.vanish.others` | Vanish other players |
| `mythmoderation.vanish.level.<n>` | Vanish at level N |
| `mythmoderation.vanish.see.level.<n>` | See vanished players up to level N |
| `mythmoderation.vanish.pickup` | Pick up items while vanished |
| `mythmoderation.vanish.chat` | Chat while vanished |
| `mythmoderation.vanish.place` | Place blocks while vanished |
| `mythmoderation.vanish.break` | Break blocks while vanished |
| `mythmoderation.vanish.attack` | Attack entities while vanished |
| `mythmoderation.vanish.flight` | Auto-enable flight when vanishing |
| `mythmoderation.vanish.spectator` | Double-sneak to toggle spectator mode |

### Web Panel Config Permissions

These control which config sections staff can edit in the web panel:

| Permission | Config Section |
| ------------ | --------------- |
| `mythmoderation.admin.warnings` | Warning settings |
| `mythmoderation.admin.mutes` | Mute settings |
| `mythmoderation.admin.lockdown` | Server lockdown |
| `mythmoderation.admin.notifications` | Notification config |
| `mythmoderation.admin.activitylog` | Activity log config |
| `mythmoderation.admin.evidence` | Evidence config |
| `mythmoderation.admin.commandblacklist` | Command blacklist |
| `mythmoderation.admin.permissions` | Rank & permission management |
| `mythmoderation.anticheat.configure` | Anticheat integration |

### Alert Permissions

Staff can configure each alert type (Everyone / Watchlist Only / Off) in the settings GUI:

| Permission | Alert Type |
| ------------ | ----------- |
| `mythmoderation.alerts.ban` | Ban alerts |
| `mythmoderation.alerts.kick` | Kick alerts |
| `mythmoderation.alerts.mute` | Mute alerts |
| `mythmoderation.alerts.warn` | Warning alerts |
| `mythmoderation.alerts.pardon` | Pardon/unban/unmute alerts |
| `mythmoderation.alerts.anticheat` | Anticheat violation alerts |
| `mythmoderation.alerts.automod` | Automod trigger alerts |
| `mythmoderation.alerts.commands` | Command monitoring alerts |
| `mythmoderation.alerts.joinleave` | Join/leave alerts |
| `mythmoderation.alerts.watchlist` | Watchlist activity alerts |
| `mythmoderation.alerts.staffchat` | Staff chat messages |

---

## Web Panel

The web panel is a browser-based staff interface for managing your server.

### Features

- Real-time dashboard with online players, punishments, and server stats
- Issue punishments directly from the browser
- View player profiles, history, IPs, and alt accounts
- Staff chat integration
- Activity log viewer
- Automod rule management
- Punishment templates
- Server configuration
- Evidence system (attach screenshots/files to punishments)
- Replay viewer

### Access Methods

1. **Gateway (easiest):** `admin.originascendants.com/{server-id}/` - no port forwarding needed
2. **Direct:** `http://your-ip:8080` - requires port 8080 open
3. **Quick link:** Run `/myths connect` in-game for a 30-minute auth link
4. **Permanent token:** Run `/myths gettoken` for a reusable token

### Web Panel Permission

`mythmoderation.webpanel` must be **explicitly granted** - it is NOT included with OP or `mythmoderation.*` for security.

```
/lp user <player> permission set mythmoderation.webpanel true
```

---

## Features

### Punishment Templates

Create reusable punishment presets with escalating severity. Templates auto-escalate based on how many times a player has been punished for the same category.

### Automod

Configure automatic chat filters with regex patterns, word lists, and actions. Manage via `/myths automod` GUI or the web panel.

### Replay System

Record and replay player actions (movement, block breaks, combat). Recordings can trigger automatically from anticheat alerts or watchlist status. Uses Citizens NPCs for playback.

### Vanish System

Full vanish with packet-level hiding, level-based visibility hierarchy, silent containers, spectator mode toggle, and granular action permissions.

### Disguise System

Disguise as other players with custom names, skins, and ranks. Integrates with LuckPerms for rank selection.

### Activity Logging

Comprehensive logging of chat, commands, signs, items, sessions, and more. Searchable via `/log` command with filters.

### Evidence System

Attach files, screenshots, and activity log entries to punishments as evidence. Configurable requirements and file size limits.

### Player Portal

Players can view their own punishment details at a unique URL generated by `/myths portal`. Shows punishment reason, duration, evidence, and appeal info.

### Anticheat Integration

Auto-detects and hooks into Grim, Vulcan, Matrix, Spartan, NCP, Themis, FoxAddition, and LightAC. Rebrands alerts to MythModeration format with configurable thresholds.

---

## Reporting Issues

As a dev build tester, your feedback is invaluable. When reporting issues:

1. **Describe the bug** - What happened vs. what you expected
2. **Steps to reproduce** - How to trigger the issue
3. **Server info** - Paper/Spigot version, Java version, other plugins
4. **Errors** - Check `logs/latest.log` for stack traces
5. **Screenshots** - Of the issue or web panel errors (browser console: F12)

**Debug mode:** Set `general.debug: true` in config.yml for verbose logging, then reproduce the issue and share the log.

---

*MythModeration Dev Build - Confidential. Do not redistribute.*

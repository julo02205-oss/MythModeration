# MythModeration Commands Reference

> **Note:** This is a local documentation file for development reference. All commands support flags like `-s` (silent) to hide broadcasts.

---

## Table of Contents

- [Main Command](#main-command)
- [Punishment Commands](#punishment-commands)
- [Unpunishment Commands](#unpunishment-commands)
- [Check Commands](#check-commands)
- [History Commands](#history-commands)
- [List Commands](#list-commands)
- [IP & Account Commands](#ip--account-commands)
- [Admin Commands](#admin-commands)
- [Utility Commands](#utility-commands)
- [Staff Commands](#staff-commands)
- [Replay Commands](#replay-commands)
- [Disguise Commands](#disguise-commands)
- [Shorthand Aliases](#shorthand-aliases)
- [Permissions](#permissions)

---

## Main Command

### /mythmoderation (alias: /mx)

Main administrative command with subcommands.

**Usage:** `/myths <subcommand> [args]`
**Permission:** `mythmoderation.admin`

**Subcommands:**

**Moderation:**

- `/myths ban <player> [duration] [reason]` - Ban a player
- `/myths unban <player> [reason]` - Unban a player
- `/myths mute <player> [duration] [reason]` - Mute a player
- `/myths unmute <player> [reason]` - Unmute a player
- `/myths kick <player> [reason]` - Kick a player
- `/myths warn <player> [duration] [reason]` - Warn a player
- `/myths clearwarnings <player>` - Clear all warnings
- `/myths ipban <player> [duration] [reason]` - IP ban a player
- `/myths punish [player]` - Open punishment GUI
- `/myths modlog [player]` - View moderation log (alias: `/myths history`)

**Staff:**

- `/myths staffchat [message]` - Toggle or send staff chat (alias: `/myths sc`)
- `/myths vanish` - Toggle vanish mode (alias: `/myths v`)

**Admin:**

- `/myths reload` - Reload configuration
- `/myths chat <enable|disable|slowmode|clear>` - Chat management
- `/myths automod` - Open automod GUI
- `/myths anticheat` - Configure anticheat alerts (alias: `/myths ac`)
- `/myths sendalert <player> <anticheat> <check> [vl]` - Send test anticheat alert
- `/myths settings` - Open staff settings GUI
- `/myths analytics` - View moderation analytics
- `/myths mutesettings` - Configure mute settings
- `/myths warningsettings` - Configure warning settings
- `/myths update` - Check GitHub for updates and auto-download

**Web Panel:**

- `/myths connect` - Get quick web panel link (30 minute expiry)
- `/myths gettoken` - Generate permanent web access token
- `/myths revoketoken` - Revoke your permanent token
- `/myths sessions` - View web session status

**Replay System:**

- `/myths replay` - Open replay browser GUI
- `/myths replay start <player>` - Start recording a player
- `/myths replay stop <player>` - Stop recording a player
- `/myths replay play <sessionId>` - Play back a replay
- `/myths replay list` - List saved replays
- `/myths replay search <player>` - Find replays for a player
- `/myths replay delete <sessionId>` - Delete a replay
- `/myths replay status` - Show replay system status

---

## Punishment Commands

### /ban

Ban a player from the server.

**Usage:** `/ban <player> [duration] [reason] [-s]`
**Permission:** `mythmoderation.ban`

**Examples:**

- `/ban Player123` - Permanent ban
- `/ban Player123 7d` - 7 day ban
- `/ban Player123 1mo3d Griefing -s` - Silent 1 month 3 day ban

### /tempban

Temporarily ban a player (duration required).

**Usage:** `/tempban <player> <duration> [reason] [-s]`
**Permission:** `mythmoderation.tempban`

### /mute

Mute a player, preventing them from chatting.

**Usage:** `/mute <player> [duration] [reason] [-s]`
**Permission:** `mythmoderation.mute`

### /tempmute

Temporarily mute a player (duration required).

**Usage:** `/tempmute <player> <duration> [reason] [-s]`
**Permission:** `mythmoderation.tempmute`

### /warn

Warn a player.

**Usage:** `/warn <player> [duration] [reason] [-s]`
**Permission:** `mythmoderation.warn`

### /kick

Kick a player from the server.

**Usage:** `/kick <player> [reason] [-s]`
**Permission:** `mythmoderation.kick`

### /ipban (aliases: /banip, /ban-ip)

Ban a player by IP address.

**Usage:** `/ipban <player> [duration] [reason] [-s]`
**Permission:** `mythmoderation.ipban`

### /ipmute (alias: /muteip)

Mute a player by IP address.

**Usage:** `/ipmute <player> [duration] [reason] [-s]`
**Permission:** `mythmoderation.ipmute`

### /punish

Open punishment GUI for a player.

**Usage:** `/punish [player]`
**Permission:** `mythmoderation.punish`

---

## Unpunishment Commands

### /unban

Remove an active ban. Also removes IP bans.

**Usage:** `/unban <player|caseId> [reason] [-s]`
**Permission:** `mythmoderation.unban`

**Examples:**

- `/unban Player123` - Unban by name
- `/unban MX-A1B2C3` - Unban by case ID
- `/unban Player123 Appeal accepted -s` - Silent with reason

### /unmute

Remove an active mute.

**Usage:** `/unmute <player|caseId> [reason] [-s]`
**Permission:** `mythmoderation.unmute`

### /unwarn

Remove an active warning.

**Usage:** `/unwarn <player|caseId> [reason] [-s]`
**Permission:** `mythmoderation.unwarn`

### /clearwarnings

Clear all warnings for a player.

**Usage:** `/clearwarnings <player>`
**Permission:** `mythmoderation.clearwarnings`

---

## Check Commands

### /check

Check comprehensive player information (punishments, warnings, IP, etc.).

**Usage:** `/check <player>`
**Permission:** `mythmoderation.check`

### /checkban

Check if a player is banned.

**Usage:** `/checkban <player|caseId>`
**Permission:** `mythmoderation.checkban`

### /checkmute

Check if a player is muted.

**Usage:** `/checkmute <player|caseId>`
**Permission:** `mythmoderation.checkmute`

### /checkwarn

Check active warnings for a player.

**Usage:** `/checkwarn <player|caseId>`
**Permission:** `mythmoderation.checkwarn`

### /viewpunishment (aliases: /vp, /case, /punishinfo)

View detailed information about a punishment by its case ID.

**Usage:** `/viewpunishment <caseId>`
**Permission:** `mythmoderation.command.viewpunishment`

**Examples:**

- `/viewpunishment MX-A1B2C3` - View punishment details
- `/vp MX-A1B2C3` - Shorthand alias
- `/case MX-A1B2C3` - Alternative alias

---

## History Commands

### /history (alias: /hist)

View punishment history for a player.

**Usage:** `/history <player> [type]`
**Permission:** `mythmoderation.history`

**Types:** `ban`, `mute`, `warn`, `kick`, `all`

### /staffhistory (alias: /staffhist)

View punishments executed by a staff member.

**Usage:** `/staffhistory <staff> [type]`
**Permission:** `mythmoderation.staffhistory`

### /modlog

View moderation log for a player.

**Usage:** `/modlog <player> [filter]`
**Permission:** `mythmoderation.modlog`

### /cmdhistory

View command history for a player.

**Usage:** `/cmdhistory <player> [page]`
**Permission:** `mythmoderation.cmdhistory`

---

## List Commands

### /banlist

View a paginated list of active bans.

**Usage:** `/banlist [page]`
**Permission:** `mythmoderation.banlist`

### /mutelist

View a paginated list of active mutes.

**Usage:** `/mutelist [page]`
**Permission:** `mythmoderation.mutelist`

### /warnlist

View a paginated list of active warnings.

**Usage:** `/warnlist [page]`
**Permission:** `mythmoderation.warnlist`

### /warnings

View active warnings for yourself or a player.

**Usage:** `/warnings [player]`
**Permission:** `mythmoderation.warnings`

---

## IP & Account Commands

### /dupeip (aliases: /alts, /checkalts)

Display associated accounts of a user or IP.

**Usage:** `/dupeip <player|ip>`
**Permission:** `mythmoderation.dupeip`

### /iphistory

Display IP history for a user.

**Usage:** `/iphistory <player|ip>`
**Permission:** `mythmoderation.iphistory`

### /ipreport

Show duplicate IPs among online players.

**Usage:** `/ipreport`
**Permission:** `mythmoderation.ipreport`

### /geoip

Display a user's country based on IP.

**Usage:** `/geoip <player>`
**Permission:** `mythmoderation.geoip`

### /lastuuid

Display a user's UUID.

**Usage:** `/lastuuid <player>`
**Permission:** `mythmoderation.lastuuid`

### /namehistory

Display previous usernames for a player.

**Usage:** `/namehistory <player>`
**Permission:** `mythmoderation.namehistory`

---

## Admin Commands

### /lockdown

Enable or disable server lockdown mode.

**Usage:** `/lockdown [server:local|global] [end]`
**Permission:** `mythmoderation.lockdown`

**Examples:**

- `/lockdown` - Toggle local lockdown
- `/lockdown global` - Enable global lockdown (all servers)
- `/lockdown end` - End lockdown

### /prunehistory

Remove old inactive punishments from history.

**Usage:** `/prunehistory <player> [duration]`
**Permission:** `mythmoderation.prunehistory`

### /staffrollback

Rollback all punishments executed by a staff member.

**Usage:** `/staffrollback <staff> [duration]`
**Permission:** `mythmoderation.staffrollback`

### /cmdblacklist

Blacklist a command for a player.

**Usage:** `/cmdblacklist <player> <command> [duration]`
**Permission:** `mythmoderation.cmdblacklist`

### /cmdunblacklist

Remove command blacklist from a player.

**Usage:** `/cmdunblacklist <player> <command>`
**Permission:** `mythmoderation.cmdunblacklist`

---

## Utility Commands

### /seen (aliases: /playerinfo, /lastseen)

View when a player was last seen and detailed player info.

**Usage:** `/seen <player>`
**Permission:** `mythmoderation.command.seen`

**Features:**

- Shows online/offline status
- First join and last seen timestamps
- Current punishment status (banned/muted)
- Punishment history summary
- Watchlist status
- Quick action buttons (Check, History, Commands)
- IP address (requires `mythmoderation.command.seen.ip`)

### /rules (alias: /serverrules)

View server rules.

**Usage:** `/rules [page|rule#|category]`
**Permission:** `mythmoderation.rules`

**Examples:**

- `/rules` - View first page of rules
- `/rules 2` - View specific rule number
- `/rules page:2` - View second page
- `/rules chat` - View rules in chat category

### /staffchat (alias: /sc)

Staff chat toggle or send message.

**Usage:** `/staffchat <on|off|message>`
**Permission:** `mythmoderation.staffchat`

**Examples:**

- `/sc on` - Enable staff chat mode
- `/sc off` - Disable staff chat mode
- `/sc Hey staff!` - Send message to staff chat

### /staffhelp

Request help from staff.

**Usage:** `/staffhelp`
**Permission:** `mythmoderation.staffhelp`

### /watchlist (alias: /wl)

Manage watchlist of suspicious players.

**Usage:** `/watchlist [gui|add|remove|list|note|check] [player] [reason/note]`
**Permission:** `mythmoderation.command.watchlist`

**Subcommands:**

- `/wl gui` - Open watchlist GUI
- `/wl add <player> [reason]` - Add player to watchlist
- `/wl remove <player>` - Remove from watchlist
- `/wl list` - List all watched players
- `/wl note <player> <note>` - Add note to watched player
- `/wl check <player>` - Check if player is watched

### /vanish (alias: /v)

Toggle vanish mode and manage vanished players.

**Usage:** `/vanish [toggle|enable|disable|player|list] [player]`
**Permission:** `mythmoderation.vanish`

**Subcommands:**

- `/v` - Toggle your vanish
- `/v enable` - Enable vanish
- `/v disable` - Disable vanish
- `/v <player>` - Toggle another player's vanish
- `/v list` - List vanished players

---

## Staff Commands

### /staffmode

Toggle staff mode (special inventory, tools, etc.).

**Usage:** `/staffmode`
**Permission:** `mythmoderation.command.staffmode`

---

## Replay Commands

The replay system allows recording and playback of player actions for review.

### /myths replay

Open replay browser GUI or manage replays.

**Usage:** `/myths replay [subcommand] [args]`
**Permission:** `mythmoderation.command.admin`

**Subcommands:**

- `/myths replay` - Open replay browser GUI
- `/myths replay start <player>` - Start recording a player
- `/myths replay stop <player>` - Stop recording a player
- `/myths replay play <sessionId>` - Play back a recorded session
- `/myths replay list` - List all saved replays
- `/myths replay search <player>` - Find replays for a specific player
- `/myths replay delete <sessionId>` - Delete a replay
- `/myths replay status` - Show replay system status

**Notes:**

- Replays can be triggered automatically by anticheat alerts or watchlist status
- Uses Citizens NPCs for playback visualization
- Supports playback controls (play, pause, speed, skip)

---

## Disguise Commands

### /disguise (alias: /d)

Disguise as another player.

**Usage:** `/disguise [name] [rank] | gui | remove`
**Permission:** `mythmoderation.disguise`

**Examples:**

- `/d` or `/d gui` - Open disguise GUI
- `/d PlayerName` - Disguise with specified name
- `/d PlayerName vip` - Disguise with VIP rank
- `/d remove` - Remove disguise

### /undisguise

Remove your current disguise.

**Usage:** `/undisguise`
**Permission:** `mythmoderation.command.disguise`

### /disguisename (alias: /dname)

Change disguise name.

**Usage:** `/disguisename <name>`
**Permission:** `mythmoderation.disguise`

### /disguiseskin (alias: /dskin)

Change disguise skin.

**Usage:** `/disguiseskin <playerName>`
**Permission:** `mythmoderation.disguise`

---

## Shorthand Aliases

These are quick shortcuts for common commands:

| Shorthand | Full Command |
|-----------|--------------|
| `/mban`   | `/ban`       |
| `/munban` | `/unban`     |
| `/mmute`  | `/mute`      |
| `/munmute`| `/unmute`    |
| `/mwarn`  | `/warn`      |
| `/munwarn`| `/unwarn`    |
| `/mkick`  | `/kick`      |

---

## Duration Format

Durations can be specified in various formats:

- `s` - Seconds (e.g., `30s`)
- `m` - Minutes (e.g., `10m`)
- `h` - Hours (e.g., `2h`)
- `d` - Days (e.g., `7d`)
- `w` - Weeks (e.g., `2w`)
- `mo` - Months (e.g., `1mo`)
- `y` - Years (e.g., `1y`)

**Combined:** `1mo3d12h` = 1 month, 3 days, 12 hours

**Permanent:** Use `perm`, `permanent`, or no duration

---

## Permissions

### Wildcard Permissions

- `mythmoderation.*` - All permissions
- `mythmoderation.command.*` - All commands
- `mythmoderation.notify.*` - All notifications
- `mythmoderation.bypass.*` - All bypasses

### Bypass Permissions

- `mythmoderation.bypass.mute` - Chat while muted
- `mythmoderation.bypass.slowmode` - Bypass slowmode
- `mythmoderation.bypass.chatdisable` - Chat when disabled
- `mythmoderation.bypass.automod` - Bypass automod filters

### Notification Permissions

- `mythmoderation.notify.punishments` - See punishment broadcasts
- `mythmoderation.notify.automod` - See automod alerts
- `mythmoderation.notify.anticheat` - See anticheat alerts
- `mythmoderation.notify.staffchat` - Access staff chat
- `mythmoderation.notify.broadcast` - Receive network broadcasts

### Vanish Permissions

- `mythmoderation.vanish` - Toggle vanish
- `mythmoderation.vanish.others` - Vanish other players
- `mythmoderation.vanish.list` - View vanished players list
- `mythmoderation.vanish.level.<n>` - Vanish level
- `mythmoderation.vanish.see.level.<n>` - See vanished up to level
- `mythmoderation.vanish.pickup` - Pick up items while vanished
- `mythmoderation.vanish.chat` - Chat while vanished
- `mythmoderation.vanish.place` - Place blocks while vanished
- `mythmoderation.vanish.break` - Break blocks while vanished
- `mythmoderation.vanish.attack` - Attack while vanished
- `mythmoderation.vanish.mobattack` - Be attacked by mobs while vanished
- `mythmoderation.vanish.flight` - Fly when vanished
- `mythmoderation.vanish.keepfly` - Keep flight after unvanishing
- `mythmoderation.vanish.spectator` - Double-sneak spectator toggle

### Admin Permissions

- `mythmoderation.admin` - Access /myths admin commands
- `mythmoderation.webpanel` - Connect to web panel
- `mythmoderation.command.staffmode` - Use staff mode

### Other Permissions

- `mythmoderation.command.viewpunishment` - View punishment details by case ID
- `mythmoderation.command.seen` - Use /seen command
- `mythmoderation.command.seen.ip` - View IP in /seen command
- `mythmoderation.command.watchlist` - Manage watchlist
- `mythmoderation.rules` - View server rules
- `mythmoderation.disguise` - Use disguise commands
- `mythmoderation.disguise.rank.*` - Disguise as any rank

---

## Flags

Most commands support these flags:

- `-s` or `-S` or `--silent` - Execute silently (no broadcast)
- `-h` or `--hide` - Hide from public announcements
- `-g` - Global punishment (all servers)
- `-p` - Override silent defaults (public)
- `-d` - Delete punishment (requires `mythmoderation.delete`)
- `-m` - Modify punishment (requires `mythmoderation.modify`)

---

*Last Updated: 2026-01-23*

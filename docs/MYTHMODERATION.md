# MythModeration

MythModeration is a production-oriented Paper moderation plugin derived from the MythModeration source foundation. It retains existing punishment, automod, replay, vanish, staff, GUI, and database systems while adding the MythModeration namespace and report/freeze integrations.

## Installation

1. Use Java 21 and a compatible Paper server.
2. Stop the server.
3. Copy `releases/MythModeration-latest.jar` into `plugins/`.
4. Start the server once to generate the configuration files.
5. Configure `plugins/MythModeration/`.
6. Restart or run `/mythmoderation reload`.

The current verified build dependency is Paper 1.21.1 API. Minecraft 26.3 support is not claimed until the final plugin is compiled and runtime-tested against an actual 26.3 Paper API.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/ban <player> <reason>` | `mythmoderation.command.ban` | Permanently ban a player |
| `/tempban <player> <duration> <reason>` | `mythmoderation.command.tempban` | Temporarily ban a player |
| `/unban <player>` | `mythmoderation.command.unban` | Revoke a ban |
| `/mute <player> <reason>` | `mythmoderation.command.mute` | Permanently mute a player |
| `/tempmute <player> <duration> <reason>` | `mythmoderation.command.tempmute` | Temporarily mute a player |
| `/unmute <player>` | `mythmoderation.command.unmute` | Revoke a mute |
| `/kick <player> <reason>` | `mythmoderation.command.kick` | Kick a player |
| `/warn <player> <reason>` | `mythmoderation.command.warn` | Add a warning |
| `/warnings <player>` | `mythmoderation.command.warnings` | View warnings |
| `/clearwarnings <player>` | `mythmoderation.command.clearwarnings` | Clear active warnings |
| `/history <player>` | `mythmoderation.command.history` | View punishment history |
| `/punishments <player>` | `mythmoderation.command.history` | Alias for punishment history |
| `/freeze <player> <reason>` | `mythmoderation.command.freeze` | Freeze a player |
| `/unfreeze <player>` | `mythmoderation.command.freeze` | Unfreeze a player |
| `/report <player> <reason>` | `mythmoderation.command.report` | Submit a report |
| `/reports` | `mythmoderation.command.reports` | List open reports |
| `/staffchat` | `mythmoderation.command.staffchat` | Toggle staff chat |
| `/staffmode` | `mythmoderation.command.staffmode` | Toggle staff mode |
| `/vanish` | `mythmoderation.command.vanish` | Toggle vanish |
| `/invsee <player>` | `mythmoderation.command.invsee` | View a player's inventory |
| `/endersee <player>` | `mythmoderation.command.endersee` | View a player's ender chest |
| `/mod <player>` | `mythmoderation.command.punish` | Open player moderation GUI |
| `/mythmoderation reload` | `mythmoderation.command.reload` | Reload configuration |

The plugin is compatible with offline targets for punishment and warning history operations where the player has previously joined.

## Configuration

- `config.yml`: general server, database, staff, chat, replay, and automod settings
- `messages.yml`: localized messages
- `permissions.yml`: permission-node reference
- `gui.yml`: GUI titles and materials
- `punishments.yml`: escalation templates
- `database.yml`: SQLite/MySQL database settings
- `discord.yml`: webhook URL and notification categories
- `reports.yml`: report cooldown and status configuration

Never commit a real Discord webhook URL. Keep it server-local and protect access to `discord.yml`.

## Database

SQLite is the default. MySQL/MariaDB is available through the existing database pool. Punishment, report, freeze, warning, and staff tables use prepared statements. Punishment expiry runs asynchronously and database mutations use the HikariCP pool.

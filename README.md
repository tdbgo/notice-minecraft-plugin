# Notice

**Notice by PLAYCITY BLOCK**

[한국어](README.ko.md)

Notice is a periodic announcement plugin for Bukkit-compatible Minecraft servers.

Its goal is simple: make announcements easy to run, dependable in daily use, and ready to grow into a web-managed workflow when needed.

- **Simple by default:** install one JAR, edit one YAML file, and run `/notice reload`.
- **Solid essentials:** ordered or shuffled rotation, immediate broadcasts, legacy and hex colors, per-notice prefixes, safe validation, and clear operator commands.
- **Web-ready:** keep YAML for a small server, or use MariaDB/MySQL or PostgreSQL with your own authenticated admin interface.

## Requirements

- Paper, Spigot, or Purpur `1.16.5` through `26.2`
- Folia `1.19.4` through `26.2`
- The Java version required by your server
- MariaDB/MySQL or PostgreSQL only when database storage is enabled

Representative Pufferfish and Leaf builds are also tested. See the exact runtime matrix in [Compatibility](docs/compatibility.md).

## Install

1. Download `Notice-<version>.jar` from the official release page or build it from source.
2. Place the JAR in the server's `plugins` directory.
3. Start the server normally.
4. Edit `plugins/Notice/config.yml`.
5. Run `/notice reload` or apply the change at the next normal restart.

Hot reload through `/reload` or plugin-manager tools is not supported.

## Quick start

The default YAML mode needs no external service:

```yaml
enabled: true
language: en
shuffle: false
interval: 30
messages:
  - '&eWelcome to the server.'
  - '&#55FF55Read the rules before building.'

storage:
  method: yaml
```

The complete default configuration is in [`src/main/resources/config.yml`](src/main/resources/config.yml).

Administrator messages support Korean, English, Simplified Chinese, Japanese, and French. Notice text is shown exactly as you write it.

## Database and web management

Set `storage.method` to `mariadb` or `postgresql` when you want notices stored in a database. Notice supports MariaDB/MySQL and PostgreSQL without changing the existing command, permission, or data-folder contract.

This makes a custom web workflow possible: an authenticated backend can update the selected database, and authorized staff can manage notices from a browser without Minecraft console or RCON access. Notice does not include a web dashboard.

Notice broadcasts from a validated in-memory snapshot rather than querying the database for every message:

- `/notice sync` refreshes the snapshot immediately.
- `storage.<database>.sync-interval-minutes` controls automatic refresh.
- The default synchronization interval is `10` minutes.
- `0` disables scheduled synchronization.
- `interval` separately controls the broadcast interval in seconds.

Database work runs asynchronously. A new snapshot is applied only after a complete, valid read; if synchronization fails, the last known-good state remains active.

Keep database credentials in the server or backend, use a least-privilege account, and never expose the database directly to browsers or the public internet.

## Commands

All management commands require `notice.admin` and can be used from the console.

| Command | Purpose |
|---|---|
| `/notice status` | Show broadcast and storage status |
| `/notice reload` | Reload configuration and storage |
| `/notice start`, `/notice stop` | Enable or disable scheduled broadcasts |
| `/notice list [page]` | List notices |
| `/notice add <message>` | Add a notice |
| `/notice set <number> <message>` | Edit a notice |
| `/notice remove <number>` | Remove a notice |
| `/notice clear`, `/notice clear confirm` | Review and clear all notices |
| `/notice send <message>` | Broadcast without saving |
| `/notice prefix <prefix>` | Set the shared prefix |
| `/notice msgprefix <number> <prefix\|clear>` | Set a per-notice prefix in database mode |
| `/notice interval <seconds>` | Set the broadcast interval |
| `/notice shuffle <true\|false>` | Toggle shuffled rotation |
| `/notice console <true\|false>` | Toggle console output |
| `/notice sync` | Refresh database state now |
| `/notice syncinterval <minutes>` | Set automatic database refresh |
| `/notice migrate` | Append YAML notices to the database |
| `/notice migrate replace confirm` | Replace database notices with YAML notices |
| `/notice language <ko\|en\|zh-cn\|ja\|fr>` | Change administrator message language |

Destructive commands require an explicit confirmation step. Database replacement is transactional and rolls back on failure.

## Upgrade from 3.3.0

Notice 3.4.0 adds PostgreSQL as an optional storage backend. Existing YAML and MariaDB/MySQL settings, tables, commands, permissions, and data paths remain unchanged. Replace the JAR and restart normally. Configure `storage.postgresql.*` only if you choose PostgreSQL.

## Build

JDK 25 is required to build. The output targets Java 16 bytecode and the Spigot 1.16.5 API boundary.

```bash
./gradlew clean build
```

On Windows, use `.\gradlew.bat clean build`. The distributable JAR is written to `build/libs/Notice-<version>.jar`.

## More information

- [Compatibility](docs/compatibility.md)
- [Architecture](docs/architecture.md)
- [Changelog](CHANGELOG.md)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)
- [Modrinth listing copy](docs/modrinth-description.md)

## License

Notice is available under the [MIT License](LICENSE). Bundled libraries retain their respective licenses.

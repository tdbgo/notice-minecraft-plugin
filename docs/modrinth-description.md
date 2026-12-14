# Notice — Modrinth listing

[한국어](modrinth-description.ko.md)

Everything below is submission-ready copy for the Modrinth project form. Paste the sections into the matching fields.

## Metadata

| Field | Value |
|---|---|
| Title | `Notice` |
| Byline | `Notice by PLAYCITY BLOCK` |
| Publisher | `PLAYCITY BLOCK` |
| Slug | `block-notice` |
| Project type | Plugin |
| Client side | Unsupported |
| Server side | Required |
| Categories | Management, Utility |
| License | MIT |
| Version number | `3.5.1` |
| Version type | Release |
| Primary file | `Notice-3.5.1.jar` |

**Loaders:** Bukkit, Spigot, Paper, Purpur, Folia

**Game versions:** Spigot `1.16.5` through `26.4`, Paper and Purpur `1.16.5` through `26.3` plus the tested `26.4` previews, and Folia `1.19.4` through `26.3`.

**Summary:**

```
Rotating server announcements with YAML or MariaDB/PostgreSQL storage, colour codes, and room for your own web admin backend.
```

## Dependencies

| Kind | Value |
|---|---|
| Required dependencies | None |
| Optional dependencies | None |
| Incompatible with | None declared |

A database is external infrastructure that the operator provides, not a Modrinth dependency. Do not add a dependency entry for MariaDB, MySQL, or PostgreSQL. The JDBC drivers and connection pool are bundled inside the JAR, so nothing is fetched at install or runtime.

## Description

**Notice by PLAYCITY BLOCK**

Notice broadcasts a rotating list of announcements on a Bukkit-compatible server. It is built to be set up once and then left alone: one JAR, one configuration file, one command tree.

### Getting started

Drop the JAR into `plugins`, start the server, edit `plugins/Notice/config.yml`, and run `/notice reload`. YAML storage is the default and needs no external service. You can also build the whole list from the console:

```
/notice add &eWelcome to the server.
/notice add &#55FF55Read the rules before you build.
/notice interval 60
/notice start
```

### What it does

- Rotates notices in order or at random on a fixed interval, from `1` second to `24` hours.
- Renders legacy colour codes and `&#RRGGBB` hex on every supported version.
- Adds a shared prefix to every notice, with per-notice overrides in database mode.
- Broadcasts only while players are online — an empty server does no work.
- Sends a one-off announcement with `/notice send`, without saving it.
- Optionally echoes broadcasts to the server console.
- Validates every value before saving, so a bad number is refused with a clear message instead of breaking the rotation.
- Requires confirmation before clearing the whole list or replacing all database notices.
- Speaks Korean, English, Simplified Chinese, Japanese, and French in operator messages.

### Storage and web management

Set `storage.method` to `yaml`, `mariadb`, or `postgresql`.

In database mode Notice creates and uses two tables — one row per notice, plus a single settings row. It broadcasts from a validated in-memory snapshot rather than querying on every message:

- `/notice sync` refreshes the snapshot immediately.
- `storage.<backend>.sync-interval-minutes` schedules an automatic refresh. Default `10` minutes; `0` disables it.
- `interval` is separate — it is the broadcast interval in seconds.
- Settings and notices are read together in one `REPEATABLE READ` transaction.

All database work runs on a dedicated worker thread, never the server thread. If a refresh fails, the last known-good snapshot stays active and broadcasting continues.

Notice contains **no web dashboard, HTTP server, or API endpoint**, and requires no companion plugin. It supplies the server-side half so you can build the other half: write to the same tables from your own authenticated backend, and staff manage announcements from a browser without Minecraft console or RCON access.

Bridge integration is optional and not bundled. Notice exposes asynchronous sync and immediate-send methods that a compatible Bridge notice adapter can call; normal rotation and scheduled database synchronization do not require Bridge.

### Compatibility

One JAR covers Spigot through `26.4`, Paper, Purpur and Folia through `26.3`, and two `26.4` previews (Paper 67 alpha and Purpur 2665 experimental). Representative Pufferfish and Leaf builds are tested. Use the Java version your server release requires. No client-side mod is needed.

Hot reload through `/reload` or a plugin manager is not supported — replace the JAR with the server stopped.

### Privacy and network behaviour

- Notice reports standard aggregate usage statistics to bStats under project ID `35852` when server-wide reporting is enabled. [playcity-notice dashboard](https://bstats.org/plugin/bukkit/playcity-notice/35852)
- Notice uses standard aggregate charts and honors the server-wide bStats opt-out.
- Database storage connects to the configured database host and port.
- No player names, UUIDs, IP addresses, chat, or statistics are stored.
- Nothing is downloaded at runtime.

### Commands

`/notice` with `help`, `status`, `reload`, `start`, `stop`, `list`, `add`, `set`, `remove`, `clear`, `send`, `prefix`, `interval`, `shuffle`, `console`, `language`, plus the database-only `sync`, `syncinterval`, `msgprefix`, and `migrate`. All of it is covered by one permission, `notice.admin`, which defaults to operators.

Full documentation, configuration reference, limitations, and troubleshooting are in the project's README.

## Version 3.5.1 — release notes

- Added Minecraft 26.4 support for Spigot build 4677 and tested Paper build 67 (alpha) and Purpur build 2665 (experimental).
- Rechecked Folia 26.3 build 30. Folia 26.4 remains untested.
- Existing configuration and database schemas are unchanged.

## Submission checklist

| Item | Decision |
|---|---|
| Environment — client | Unsupported. No client-side code, mod, or resource pack |
| Environment — server | Required |
| Required dependencies | None |
| Optional dependencies | None. A database is operator-provided infrastructure, not a project dependency |
| License | MIT. `LICENSE` is included in the JAR as `META-INF/LICENSE-Notice.txt` |
| Third-party licenses | bStats (MIT), HikariCP (Apache-2.0), MariaDB Connector/J (LGPL-2.1-or-later), PostgreSQL JDBC (BSD-2-Clause), Checker Qualifiers (MIT), SLF4J API (MIT). Texts ship under `META-INF/licenses/` and are listed in `THIRD_PARTY_NOTICES.md` |
| Network activity | Configured database host and bStats HTTPS when enabled |
| Telemetry / analytics | Standard bStats charts when enabled |
| Update checker | None |
| Data collection | Aggregate usage. No individual player records |
| Runtime downloads | None. JDBC drivers and the connection pool are bundled |
| External services | Optional operator-provided MariaDB/MySQL or PostgreSQL; none in YAML mode |
| Source availability | [GitHub repository](https://github.com/tdbgo/notice-minecraft-plugin) |
| Contains AI-generated content | Enable for the submitted listing text |
| AI-generated or AI-derived images | Do not upload any to the project page |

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
| Version number | `3.4.0` |
| Version type | Release |
| Primary file | `Notice-3.4.0.jar` |

**Loaders:** Bukkit, Spigot, Paper, Purpur, Folia

**Game versions:** `1.16.5` through `26.2`. Folia builds are supported from `1.19.4` upward, because Folia has no 1.16.5 line.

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

One JAR covers Paper, Spigot, and Purpur `1.16.5` through `26.2`, plus Folia `1.19.4` through `26.2`. Representative Pufferfish and Leaf builds are tested. Use the Java version your server release requires; no client-side mod is needed.

Hot reload through `/reload` or a plugin manager is not supported — replace the JAR with the server stopped.

### Privacy and network behaviour

- No telemetry, analytics, update checker, or crash reporting.
- YAML mode opens no network connection at all.
- Database mode connects only to the host and port you configure.
- No player names, UUIDs, IP addresses, chat, or statistics are stored.
- Nothing is downloaded at runtime.

### Commands

`/notice` with `help`, `status`, `reload`, `start`, `stop`, `list`, `add`, `set`, `remove`, `clear`, `send`, `prefix`, `interval`, `shuffle`, `console`, `language`, plus the database-only `sync`, `syncinterval`, `msgprefix`, and `migrate`. All of it is covered by one permission, `notice.admin`, which defaults to operators.

Full documentation, configuration reference, limitations, and troubleshooting are in the project's README.

## Version 3.4.0 — release notes

First public release.

**Added**

- PostgreSQL storage via `storage.method: postgresql`, with `postgres`, `pgsql`, `pg`, and `pgdb` accepted as aliases.
- PostgreSQL schema preparation, transactional writes, and manual or scheduled synchronization.
- PostgreSQL validation coverage, failure-path tests, and disposable-database integration tests.

**Changed**

- Separated the database runtime from the MariaDB-specific implementation.
- Generalized database status and operator messages across MariaDB/MySQL and PostgreSQL.
- Bundled the PostgreSQL JDBC driver 42.7.13.

**Compatibility**

- Existing YAML and MariaDB/MySQL settings, tables, and data are unchanged.
- `Notice`, `/notice`, `notice.admin`, `plugins/Notice`, and the Java package are unchanged.
- PostgreSQL is opt-in through the separate `storage.postgresql.*` block.

Upgrading from 3.3.0: stop the server, replace the JAR, start it again.

## Submission checklist

| Item | Decision |
|---|---|
| Environment — client | Unsupported. No client-side code, mod, or resource pack |
| Environment — server | Required |
| Required dependencies | None |
| Optional dependencies | None. A database is operator-provided infrastructure, not a project dependency |
| License | MIT. `LICENSE` is included in the JAR as `META-INF/LICENSE-Notice.txt` |
| Third-party licenses | HikariCP (Apache-2.0), MariaDB Connector/J (LGPL-2.1-or-later), PostgreSQL JDBC (BSD-2-Clause), Checker Qualifiers (MIT), SLF4J API (MIT). Texts ship under `META-INF/licenses/` and are listed in `THIRD_PARTY_NOTICES.md` |
| Network activity | None in YAML mode. In database mode, outbound connections to the operator-configured database host and port only |
| Telemetry / analytics | None |
| Update checker | None |
| Data collection | None. No player data of any kind is stored |
| Runtime downloads | None. JDBC drivers and the connection pool are bundled |
| External services | Optional operator-provided MariaDB/MySQL or PostgreSQL; none in YAML mode |
| Source availability | [GitHub repository](https://github.com/tdbgo/notice-minecraft-plugin) |
| Contains AI-generated content | Enable for the submitted listing text |
| AI-generated or AI-derived images | Do not upload any to the project page |

# Notice

**Notice by PLAYCITY BLOCK**

[한국어 문서](README.ko.md) · [Notice releases on Modrinth](https://modrinth.com/plugin/block-notice/versions)

Notice broadcasts a rotating list of announcements on a Bukkit-compatible Minecraft server. It aims to be the plugin you set up once and stop thinking about: one JAR, one configuration file, one command tree.

What it does well is a small set of things. Notices rotate in order or at random on a fixed interval, they render legacy and hex colour codes exactly as written, and every operator action is a `/notice` subcommand with tab completion. Clearing the whole list and replacing all database notices require confirmation. Values are range-checked before they are saved, so a bad number is rejected with a message instead of breaking the rotation.

Storage is where it grows. YAML is the default and needs no external service. If you would rather manage announcements from a browser, point Notice at MariaDB/MySQL or PostgreSQL and it will read from there instead — leaving your own authenticated backend free to write to the same tables. Notice itself contains no web dashboard; it supplies the server-side half of that workflow.

Notice reports standard aggregate usage statistics to bStats under project ID `35852` when server-wide reporting is enabled. [playcity-notice dashboard](https://bstats.org/plugin/bukkit/playcity-notice/35852)

---

## 1. Requirements

| | |
|---|---|
| Paper, Purpur | `1.16.5` – `26.3`, plus the tested `26.4` previews below |
| Spigot | `1.16.5` – `26.4` |
| Folia | `1.19.4` – `26.3` |
| Java | Whatever your server release requires (the plugin's own bytecode targets Java 16) |
| Client | None. No client-side mod or resource pack |
| Database | Only if you enable database storage: MariaDB/MySQL or PostgreSQL |

The plugin declares `api-version: '1.16'` and `folia-supported: true`, compiles against the Spigot 1.16.5 API, and ships as Java 16 bytecode, which is verified during the build. Folia never published a 1.16.5 line, which is why Folia support starts at 1.19.4.

Notice 3.5.1 was tested on Paper 26.4 build 67 (alpha) and Purpur 26.4 build 2665 (experimental) with Java 25. Preview coverage applies only to those builds. See [Compatibility](docs/compatibility.md) for the tested Pufferfish and Leaf builds and the full results.

## 2. Installation

1. Download `Notice-<version>.jar`, or build it from source (see [Contributing](CONTRIBUTING.md)).
2. Put the JAR in the server's `plugins` directory.
3. Start the server normally. Notice creates `plugins/Notice/config.yml` on first start.
4. Edit `plugins/Notice/config.yml`.
5. Run `/notice reload`, or let the change apply at the next normal restart.

Replacing the JAR requires a full server restart. Hot reload through `/reload` or a plugin-manager plugin is not supported — see [Limitations](#9-limitations).

The generated `config.yml` ships with Korean comments. The English key reference in [section 7](#7-configuration) covers every key it contains.

## 3. Five-minute quick start

The default YAML mode needs no database. Open `plugins/Notice/config.yml` and set:

```yaml
enabled: true
language: en
shuffle: false
console: false
prefix: '&6&l[Notice]&r'
interval: 60

messages:
  - '&eWelcome to the server. Type /help for commands.'
  - '&#55FF55Read the rules before you build.'

storage:
  method: yaml
```

Then, in game or from the console:

```
/notice reload
/notice status
/notice send &aThis is a test broadcast.
```

`/notice status` reports the broadcast state, the storage line (`YAML · ready`), the notice count, the interval, and the rotation order. Once at least one player is online, the two messages above alternate every 60 seconds.

You can skip the file entirely and build the list from the console instead:

```
/notice add &eWelcome to the server.
/notice add &#55FF55Read the rules before you build.
/notice interval 60
/notice prefix &6&l[Notice]&r
/notice start
```

## 4. How announcements work

**Rotation.** Notice keeps the message list in memory and sends one entry every `interval` seconds. With `shuffle: false` it walks the list in order and wraps around; with `shuffle: true` it picks an entry at random each time, so repeats are possible.

**Only while players are online.** The broadcast task starts when a player joins and stops once the last player leaves. An empty server produces no announcements and no scheduled broadcast work. The task also stays stopped while `enabled` is `false`, while the message list is empty, or while storage is still loading.

**Prefix.** The `prefix` value is prepended to every notice. If the prefix already ends in whitespace — colour codes are ignored when checking — it is joined directly; otherwise a single space is inserted. In database mode, an individual notice can carry its own prefix that overrides the shared one; see `/notice msgprefix`.

**Colours.** Legacy codes (`&0`–`&f`, `&k`–`&o`, `&r`) work everywhere. Hex colours are written `&#RRGGBB` and expanded to the 1.16-compatible form before sending. Notice does not translate the notice body; apart from prefix insertion and colour-code conversion, it remains as entered.

**Console echo.** With `console: true`, each broadcast is also printed to the server console.

**Immediate sends.** `/notice send <message>` broadcasts once without saving anything, and works whether or not automatic broadcasting is enabled.

**Operator language.** Command replies and status text are available in Korean, English, Simplified Chinese, Japanese, and French, selected by `language` or `/notice language`. This affects operator-facing text only, never the notices themselves.

## 5. Commands and permissions

One permission covers everything:

| Permission | Default | Grants |
|---|---|---|
| `notice.admin` | `op` | Every `/notice` subcommand |

The permission is attached to the `/notice` command in `plugin.yml` and re-checked inside the plugin for non-console senders. The console is always allowed.

### Available in every storage mode

| Command | Purpose |
|---|---|
| `/notice help` | Show the command summary |
| `/notice status` | Broadcast state, storage state, counts, interval, order, language |
| `/notice reload` | Re-read `config.yml` and reconnect storage |
| `/notice start`, `/notice stop` | Turn scheduled broadcasting on or off (writes `enabled`) |
| `/notice list [page]` | List notices, rendered with colours, 10 per page |
| `/notice add <message>` | Append a notice |
| `/notice set <number> <message>` | Replace notice *number* |
| `/notice remove <number>` | Delete notice *number* |
| `/notice clear` → `/notice clear confirm` | Delete every notice, after a preview step |
| `/notice send <message>` | Broadcast once without saving |
| `/notice prefix <prefix>` | Set the shared prefix (no argument shows the current value) |
| `/notice interval <seconds>` | Set the broadcast interval, `1`–`86400` |
| `/notice shuffle <true\|false>` | Sequential or random rotation |
| `/notice console <true\|false>` | Echo broadcasts to the console |
| `/notice language <ko\|en\|zh-cn\|ja\|fr>` | Operator message language (writes `config.yml`) |

### Database mode only

| Command | Purpose |
|---|---|
| `/notice sync` | Re-read settings and notices from the database now |
| `/notice syncinterval <minutes>` | Automatic re-read interval, `0`–`10080`; `0` disables it |
| `/notice msgprefix <number> <prefix\|clear>` | Set or clear a per-notice prefix override |
| `/notice migrate` | Append the `messages` from `config.yml` to the database |
| `/notice migrate replace` → `... replace confirm` | Replace all database notices with the `config.yml` list |

In YAML mode these report that a database storage method is required. Numbers are 1-based and follow the order shown by `/notice list`.

Full-list deletion and database replacement take two steps: the first invocation previews what will happen, and only `confirm` executes it. Individual `set` and `remove` commands apply immediately. Database replacement runs in a single transaction and rolls back on failure. If `config.yml` has no `messages`, `migrate replace confirm` leaves the database untouched rather than emptying it.

## 6. Storage

Set `storage.method` to choose a backend. Accepted values, with aliases in brackets: `yaml` [`yml`, `config`], `mariadb` [`mysql`], `postgresql` [`postgres`, `pgsql`, `pg`, `pgdb`].

### What Notice stores

**On disk**, in `plugins/Notice/` — one file, `config.yml`. Nothing else is created.

**In the database**, when a database method is selected — two tables, both created if missing:

| Table (default name) | Contents |
|---|---|
| `notice_messages` | One row per notice: `id`, `message`, `prefix_override` |
| `notice_settings` | Exactly one row, `id = 1`: `prefix`, `interval_seconds`, `shuffle`, `console`, `sync_interval_minutes` |

PostgreSQL uses the same logical columns inside the configured schema, with an identity `id`. Missing columns are added on startup; that check never rewrites existing rows.

No player names, UUIDs, IP addresses, chat, statistics, or any other player data is stored anywhere, in either mode.

### When it reads and writes

| Event | Effect |
|---|---|
| Server start, `/notice reload` | Read `config.yml`; in database mode, prepare the schema and read one settings-and-notices snapshot |
| `/notice start`, `/notice stop`, `/notice language` | Write `config.yml` (both modes) |
| `/notice add`, `set`, `remove`, `clear`, `prefix`, `interval`, `shuffle`, `console` | YAML mode: write `config.yml`. Database mode: write the database |
| `/notice msgprefix`, `/notice migrate` | Write the database |
| `/notice sync`, scheduled synchronization | Read the database |
| Broadcasting | Reads memory only — never the disk or the database |

### Which settings live where

In YAML mode every value lives in `config.yml`. In database mode, `prefix`, `interval`, `shuffle`, `console`, and `sync-interval-minutes` are stored in the `notice_settings` row, with the matching `config.yml` values used as fallbacks when a column is null. `enabled`, `language`, and all connection settings always stay in `config.yml`.

### Synchronization

Notice broadcasts from a validated in-memory snapshot rather than querying the database for each message.

- `/notice sync` refreshes the snapshot immediately.
- `storage.<backend>.sync-interval-minutes` schedules an automatic refresh. The default is `10` minutes; `0` disables it.
- `interval` is unrelated — it is the broadcast interval, in seconds.
- Settings and notices are read together in one `REPEATABLE READ` transaction, so a snapshot never mixes data from two points in time.

All database work — connecting, schema preparation, reads, and writes — runs on a single dedicated worker thread (`Notice-Storage`), never on the server thread. Results are handed back to the server thread, or to Folia's global region, and applied only if the storage configuration has not changed in the meantime.

If a refresh fails, the last known-good snapshot stays active and broadcasting continues. If storage cannot be prepared at startup, `/notice status` reports `error` and points you to fix `config.yml` and run `/notice reload`.

### Web management

Notice does not include a web dashboard, an HTTP server, or an API endpoint, and it does not require any companion plugin or service.

What it does support is you building one. Point Notice at a database, write to `notice_messages` and `notice_settings` from your own authenticated backend, and staff can manage announcements from a browser with no Minecraft console or RCON access. `/notice sync` or the scheduled refresh brings those changes into the server.

Keep credentials on the server or backend, use a least-privilege database account — leave `create-database` at `false` unless you genuinely need it — and never expose the database directly to browsers or the public internet.

### Optional Bridge integration

Notice does not depend on or bundle Bridge. Notice exposes `syncMessagesFromDatabaseAsync(Runnable, Consumer<Throwable>)` and `broadcastNoticeMessage(String)` on its plugin instance, which a compatible Bridge notice adapter can discover through Bukkit's plugin manager and use for typed sync and send actions.

Notice does not register a Bukkit service or open a network endpoint for this integration. Normal rotation and scheduled database synchronization run directly inside Notice without Bridge. Authentication, action enablement, and transport remain Bridge configuration concerns.

## 7. Configuration

Full defaults live in [`src/main/resources/config.yml`](src/main/resources/config.yml).

### General

| Key | Default | Accepted values |
|---|---|---|
| `enabled` | `true` | `true`, `false` |
| `language` | `ko` | `ko`, `en`, `zh-cn`, `ja`, `fr` |
| `shuffle` | `false` | `true`, `false` |
| `console` | `false` | `true`, `false` |
| `prefix` | `'&6&l[공지]&r'` | Up to 256 characters |
| `interval` | `30` | `1`–`86400` seconds |
| `messages` | two examples | List of strings; up to 10,000 entries, 4,096 characters each, none blank |
| `storage.method` | `yaml` | `yaml`, `mariadb`, `postgresql`, plus the aliases above |

### `storage.mariadb`

| Key | Default | Accepted values |
|---|---|---|
| `host` | `localhost` | Letters, digits, `.`, `-`, `_`; IPv6 must be bracketed |
| `port` | `3306` | `1`–`65535` |
| `database` | `notice` | Letters, digits, `_`; up to 64 characters |
| `table` | `notice_messages` | Same rules; must differ from `settings-table` |
| `settings-table` | `notice_settings` | Same rules |
| `username` | `notice` | Non-blank, up to 128 characters |
| `password` | `""` | Any string |
| `create-database` | `false` | `true`, `false` |
| `ssl-mode` | `disable` | `disable`, `trust`, `verify-ca`, `verify-full` |
| `connect-timeout-ms` | `5000` | `250`–`60000` |
| `socket-timeout-ms` | `10000` | `1000`–`300000` |
| `maximum-pool-size` | `4` | `1`–`10` |
| `sync-interval-minutes` | `10` | `0`–`10080` |

### `storage.postgresql`

The same keys as the MariaDB block, with these differences:

| Key | Default | Accepted values |
|---|---|---|
| `port` | `5432` | `1`–`65535` |
| `schema` | `public` | Letters, digits, `_`; up to 63 characters. Created if missing |
| `ssl-mode` | `prefer` | `disable`, `allow`, `prefer`, `require`, `verify-ca`, `verify-full` |

Identifier length is capped at 63 characters, and there is no `create-database` key — create the database before pointing Notice at it.

Invalid values are rejected when the file is read. `/notice reload` fails with the offending key and its valid range, and the previously loaded state stays active.

### Usage statistics

Notice reports participating server count, concurrent players, and plugin and server version distributions on the Notice bStats dashboard. These are aggregate charts across reporting servers. Notice adds no custom charts and sends no announcement text or player identifiers.

Server owners can set `enabled: false` in `plugins/bStats/config.yml` and restart to disable reporting across plugins. Notice uses this shared setting on startup.

The Bukkit project is registered to `tdb`. [Official dashboard](https://bstats.org/plugin/bukkit/playcity-notice/35852) · [Server owner guide](https://bstats.org/docs/server-owners)

### Network behaviour

- YAML storage runs locally. Database storage connects to the configured host and port.
- Notice can also send standard metrics to bStats over HTTPS, subject to the server-wide setting.
- No dependency is downloaded at runtime. The JDBC drivers and the connection pool are bundled inside the JAR.
- Connection strings apply your configured connect and socket timeouts and SSL mode. MariaDB URLs set `allowLocalInfile=false`; PostgreSQL URLs set `tcpKeepAlive=true` and `ApplicationName=Notice`. Every statement carries a 10-second query timeout.

## 8. Upgrading

**From 3.4.0 or 3.5.0 to 3.5.1.** Replace the JAR while the server is stopped. Existing configuration and database schemas remain compatible.

**From 3.3.0 to 3.4.0.** Stop the server, replace the JAR, start it again. Nothing was renamed: the plugin name, JAR base name, Java package, `/notice`, `notice.admin`, `plugins/Notice`, every configuration key, and the MariaDB/MySQL table and column names are unchanged, and existing YAML and MariaDB/MySQL data is read as-is. PostgreSQL is entirely opt-in — configure `storage.postgresql.*` only if you choose it.

**General upgrade guidance.** Always replace the JAR with the server stopped. Back up `plugins/Notice/config.yml`, and your database if you use one, before upgrading. Keys absent from your file fall back to their defaults rather than failing to load.

## 9. Limitations

Worth knowing before you install:

- **No hot reload.** `/reload` and plugin-manager plugins are not supported. `/notice reload` re-reads configuration and storage; replacing the JAR needs a restart. Runtime state does not survive a hot reload.
- **Broadcasting pauses on an empty server.** This is by design, not a fault.
- **One global rotation.** There is no per-world, per-permission, or per-player targeting, and no per-notice schedule — every notice shares one interval and one audience.
- **Per-notice prefixes are database-only.** `/notice msgprefix` is unavailable in YAML mode.
- **Chat text only.** Notices are chat messages. There is no title, action bar, boss bar, or sound support, and no in-game GUI.
- **Legacy and `&#RRGGBB` colours only.** MiniMessage, JSON components, and clickable or hoverable text are not supported. There is no placeholder support.
- **Hard limits.** 10,000 notices, 4,096 characters per notice, 256 characters per prefix, and a connection pool of at most 10.
- **Tab completion is capped.** Notice numbers are suggested only when there are 100 or fewer notices; page numbers only up to 100 pages.
- **Fork coverage is narrow.** Pufferfish and Leaf are verified on the single builds listed in [Compatibility](docs/compatibility.md).
- **Three storage options.** YAML, MariaDB/MySQL, and PostgreSQL. There is no SQLite, MongoDB, or flat-file database backend.

## 10. Troubleshooting

**Nothing is being broadcast.** Run `/notice status`. It names the reason directly: disabled means run `/notice start`; no registered notices means add one; waiting for a player means the server is empty. Also confirm the storage line reads `ready`.

**Storage shows `error`.** The server console holds the underlying cause — a wrong host, a refused login, a missing database, a rejected SSL mode. Fix `config.yml` and run `/notice reload`. The last known-good state keeps running in the meantime.

**A database command says the storage is not ready.** Either startup is still in progress (`loading` — wait and re-check `/notice status`) or preparation failed. The recovery path is the same: `/notice status` → fix the connection settings → `/notice reload`.

**`/notice reload` refuses to run.** It reports how many database operations are still in flight. Wait for them to finish and run it again; this keeps a reload from landing between a write and its result.

**A value was rejected.** The error names the key and its valid range. Common causes: `interval` outside `1`–`86400`, `sync-interval-minutes` above `10080`, a table name containing a hyphen or dot when only letters, digits, and `_` are allowed, or `table` and `settings-table` set to the same name.

**Colours are not rendering.** Use `&` codes, not `§`. Hex must be exactly `&#RRGGBB` — six hex digits, no shorthand.

**Changes made in the database do not appear.** Run `/notice sync`, or lower `sync-interval-minutes`. Notice broadcasts from a snapshot and does not poll on every message.

**`/notice migrate replace confirm` did nothing.** If `config.yml` has no `messages`, the database is deliberately left alone so that an empty file cannot wipe it.

**The plugin failed to load after an upgrade.** Confirm the Java version your server release requires, and confirm the server is one of the supported implementations and versions in [section 1](#1-requirements).

## 11. Support and license

- [Compatibility](docs/compatibility.md) — tested server, Java, and database matrix
- [Architecture](docs/architecture.md) — runtime flow, lifecycle, and schema details
- [Changelog](CHANGELOG.md)
- [Contributing](CONTRIBUTING.md) — build requirements and pull request expectations
- [Security policy](SECURITY.md) — how to report a vulnerability privately
- [Third-party notices](THIRD_PARTY_NOTICES.md) — bundled libraries and their licenses
- [Modrinth listing copy](docs/modrinth-description.md)

Bug reports and feature requests belong in the [GitHub issue tracker](https://github.com/tdbgo/notice-minecraft-plugin/issues). Vulnerabilities should follow [SECURITY.md](SECURITY.md) rather than a public issue. The project website declared in `plugin.yml` is <https://wiki.playcity.kr>.

Notice is published by PLAYCITY BLOCK under the [MIT License](LICENSE), Copyright (c) 2025-2026 PLAYCITY. Bundled libraries keep their own licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

# Changelog

Notice follows [Semantic Versioning](https://semver.org/).

Version 3.4.0 is the first public release. Version 3.3.0 is retained as the immediately preceding version, because it is the compatibility baseline 3.4.0 upgrades from.

## [3.5.1] - 2026-12-15

- Verified Minecraft 26.4 support on Spigot build 4677, Paper build 67 (alpha) and Purpur build 2665 (experimental). A local player received immediate and scheduled notices on all three servers with YAML, MariaDB and PostgreSQL tested.
- Rechecked Folia 26.3 build 30. No Folia 26.4 build was available for testing.
- Extended the runtime smoke test to check configuration reload, English status output and clean plugin shutdown. Test servers opt out of bStats.
- Kept the Spigot 1.16.5 API and Java 16 bytecode baseline. No configuration or database migration is required.

## [3.5.0] - 2026-12-02

- Added the official bStats Bukkit 3.2.1 client for standard server, player and version charts. Reporting uses the registered [playcity-notice project](https://bstats.org/plugin/bukkit/playcity-notice/35852) (ID 35852) and respects the global bStats opt-out.
- Updated the bundled PostgreSQL JDBC driver to 42.7.15 and MariaDB Connector/J to 3.5.11, retaining the Java 16 baseline.
- Checked startup, console commands and shutdown on stable Paper 26.3 build 273.

## [3.4.0] - 2026-08-14

First public release.

### Added

- PostgreSQL storage through `storage.method: postgresql`, with `postgres`, `pgsql`, `pg`, and `pgdb` accepted as aliases
- PostgreSQL schema and column preparation, transactional writes, and manual or scheduled synchronization
- `storage.postgresql.*` configuration block, including `schema` and the PostgreSQL SSL modes `disable`, `allow`, `prefer`, `require`, `verify-ca`, and `verify-full`
- PostgreSQL validation coverage, failure-path tests, and disposable-database integration tests

### Changed

- Separated the database runtime from the MariaDB-specific implementation behind a shared storage interface
- Generalized database status text and operator messages so they apply to both MariaDB/MySQL and PostgreSQL
- Bundled the PostgreSQL JDBC driver 42.7.13

### Compatibility

- Existing YAML and MariaDB/MySQL settings, tables, columns, and stored data are unchanged
- `Notice`, the `Notice` JAR base name, `/notice`, `notice.admin`, `plugins/Notice`, and the `com.playcity.notice` package are unchanged
- PostgreSQL is opt-in through the separate `storage.postgresql.*` block; no existing configuration key changed meaning
- Upgrade path: stop the server, replace the JAR, start it again

## [3.3.0] - 2026-08-13

### Added

- Folia support through the global-region and entity schedulers, declared with `folia-supported: true`
- Simplified Chinese (`zh-cn`), Japanese (`ja`), and French (`fr`) operator messages
- Isolated runtime tests covering Spigot, Purpur, Pufferfish, Leaf, and Folia

### Changed

- Serialized shared state on Folia's global-region scheduler and player output on entity schedulers, loaded reflectively so non-Folia servers are unaffected
- Expanded `/notice language` to `ko`, `en`, `zh-cn`, `ja`, and `fr`
- Set Spigot API 1.16.5 as the minimum compile boundary

### Compatibility

- Existing commands, permissions, configuration keys, YAML data, MariaDB schema, and `plugins/Notice` are unchanged

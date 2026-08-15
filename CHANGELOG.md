# Changelog

Notice follows [Semantic Versioning](https://semver.org/).

Version 3.4.0 is the first public release. Version 3.3.0 is retained as the immediately preceding version, because it is the compatibility baseline 3.4.0 upgrades from.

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

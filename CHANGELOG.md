# Changelog

Notice follows [Semantic Versioning](https://semver.org/).

Version 3.4.0 is the first public release. Version 3.3.0 is retained as the immediate compatibility baseline.

## [3.4.0] - 2026-08-14

### Added

- PostgreSQL storage through `storage.method: postgresql`, with `postgres`, `pgsql`, `pg`, and `pgdb` aliases
- PostgreSQL schema preparation, transactional writes, and manual or scheduled synchronization
- PostgreSQL validation, failure-path tests, and disposable database integration tests

### Changed

- Separated the database runtime from the MariaDB-specific implementation
- Generalized database status and operator messages across MariaDB/MySQL and PostgreSQL
- Bundled PostgreSQL JDBC 42.7.13

### Compatibility

- Existing YAML and MariaDB/MySQL settings, tables, and data remain unchanged
- `Notice`, `/notice`, `notice.admin`, `plugins/Notice`, and the Java package remain unchanged
- PostgreSQL is opt-in through the separate `storage.postgresql.*` configuration

## [3.3.0] - 2026-08-13

### Added

- Folia global-region and entity-scheduler compatibility
- Simplified Chinese (`zh-cn`), Japanese (`ja`), and French (`fr`) operator messages
- Isolated runtime tests for Spigot, Purpur, Pufferfish, Leaf, and Folia

### Changed

- Serialized shared state through Folia's global-region scheduler and player output through entity schedulers
- Expanded `/notice language` to `ko`, `en`, `zh-cn`, `ja`, and `fr`
- Set Spigot API 1.16.5 as the minimum compile boundary

### Compatibility

- Existing commands, permissions, configuration keys, YAML data, MariaDB schema, and `plugins/Notice` remain unchanged

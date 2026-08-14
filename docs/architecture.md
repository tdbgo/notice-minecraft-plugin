# Architecture

## Runtime flow

Notice separates server API access from storage access.

- Bukkit-family servers handle commands, scheduler state, broadcasts, and in-memory state replacement on the server thread.
- Folia serializes shared state on the global-region scheduler and sends player messages on entity schedulers.
- A single `Notice-Storage` worker handles MariaDB/MySQL or PostgreSQL connections, schema checks, reads, and writes.

Spigot API 1.16.5 is the minimum compile boundary. Notice uses stable Bukkit string-message APIs, converts `&#RRGGBB` colors into a 1.16-compatible format, and does not depend on server implementation classes, NMS, or packet APIs.

Database work runs through one ordered queue per plugin instance. After a database operation succeeds, its result returns to the Bukkit server thread or Folia global-region scheduler. Notice applies it only when it still belongs to the active storage configuration.

## Configuration lifecycle

1. Parse `config.yml` separately from active state.
2. Validate types, ranges, locale, storage method, and database identifiers.
3. Apply valid YAML configuration immediately in YAML mode.
4. In database mode, prepare the selected connection pool and schema, then read one settings-and-messages snapshot.
5. Activate the new connection and runtime state only after the complete process succeeds.
6. Keep the last known-good state and report `error` if preparation fails.

A generation number prevents results from an older storage configuration from being applied after reload.

## Persistence

YAML changes become active only after `config.yml` is saved. Database changes become active only after the transaction commits.

The following operations are transactional:

- Editing, prefix changes, and deletion by notice number
- Batch migration of YAML notices
- Deleting and inserting rows during `migrate replace`

Synchronization reads settings and notices in one transaction so data from different points in time is not mixed. Read and write transactions explicitly use `REPEATABLE READ`.

Notice requests at most 10,001 rows and rejects snapshots above the 10,000-notice limit. Schema preparation and repair queries also use JDBC timeouts.

## Schema

The default MariaDB/MySQL message table is:

```sql
CREATE TABLE notice_messages (
    id INT NOT NULL AUTO_INCREMENT,
    message TEXT NOT NULL,
    prefix_override TEXT NULL,
    PRIMARY KEY (id)
);
```

The settings table stores one row with `id = 1` for the shared prefix, broadcast interval, shuffle setting, console output, and database synchronization interval.

PostgreSQL uses the same logical columns in the configured schema, an identity column for `id`, and `ON CONFLICT` for settings upserts. Database-specific SQL remains inside each storage implementation.

## Shutdown

On disable, Notice cancels broadcast and synchronization tasks, stops accepting storage work, and closes its worker and HikariCP connection pool. Runtime state is not preserved across hot reload.

# Notice — Modrinth listing

[한국어](modrinth-description.ko.md)

## Metadata

- Title: `Notice`
- Byline: `Notice by PLAYCITY BLOCK`
- Publisher: `PLAYCITY BLOCK`
- Slug: `block-notice`
- Project type: Plugin
- Client support: Unsupported
- Server support: Required
- Version: `3.4.0`
- Version type: Release
- Loaders: Bukkit, Spigot, Paper, Purpur, Folia
- Game versions: `1.16.5` through `26.2`; Folia from `1.19.4`
- License: MIT
- Summary: `Simple periodic notices with reliable YAML or database storage and room for custom web management.`

Primary file: `Notice-3.4.0.jar`

## Description

**Notice by PLAYCITY BLOCK**

Notice keeps server announcements simple without giving up reliable operation or room to grow.

Install one JAR, start the server, edit `plugins/Notice/config.yml`, and run `/notice reload`. YAML storage works out of the box. Notices can rotate in order or shuffle, broadcast only while players are online, use legacy or hex colors, and be sent immediately with `/notice send`.

For a web-managed workflow, select MariaDB/MySQL or PostgreSQL and connect your own authenticated backend and admin interface. Staff can then manage notices from a browser without Minecraft console or RCON access. Notice does not include a web dashboard.

Notice broadcasts from a validated in-memory snapshot:

- `/notice sync` refreshes database state immediately.
- `storage.<database>.sync-interval-minutes` controls automatic refresh.
- The default is `10` minutes; `0` disables scheduled synchronization.
- `interval` separately controls the broadcast interval in seconds.

Database work runs asynchronously. Failed synchronization leaves the last known-good state active.

One JAR supports Paper, Spigot, and Purpur `1.16.5` through `26.2`, plus Folia `1.19.4` through `26.2`. Representative Pufferfish and Leaf builds are also tested. Administrator messages are available in Korean, English, Simplified Chinese, Japanese, and French.

Hot reload is not supported. Use a normal server restart when replacing the JAR.

## Version 3.4.0

- Added PostgreSQL storage with transactional writes and manual or scheduled synchronization.
- Added PostgreSQL schema validation and disposable database coverage.
- Preserved existing YAML and MariaDB/MySQL settings, tables, commands, permissions, and data paths.

# Compatibility

Notice 3.4.0 uses one JAR for Paper, Spigot, and Purpur `1.16.5` through `26.2`, and Folia `1.19.4` through `26.2`. Pufferfish and Leaf support is limited to the tested builds below. Pre-release server builds and hot reload are not supported.

## Compatibility boundary

- Compile API: Spigot API 1.16.5
- `plugin.yml` API: `1.16`
- Plugin bytecode: Java class major 60 (Java 16)
- Folia declaration: `folia-supported: true`
- Folia scheduling: shared state on the global-region scheduler; player output on entity schedulers
- Server internals: no NMS, CraftBukkit implementation classes, or packet APIs
- Persistence: YAML and MariaDB/MySQL remain compatible; PostgreSQL is opt-in

Folia did not publish a 1.16.5 line, so Folia support starts at 1.19.4. Its compatibility layer is loaded reflectively, allowing older Bukkit-family servers to run without Folia classes.

## Tested runtimes

The compatibility matrix was established through Notice 3.3.0. Notice 3.4.0 preserves the same API and Java boundaries and adds an asynchronous PostgreSQL backend. The 3.4.0 release gate repeated the Paper 26.2 smoke test.

| Server | Minecraft/build | Java | Result |
|---|---|---:|---|
| Paper | 1.16.5 build 794 | 16.0.2 | Pass |
| Paper | 1.17.1 build 411 | 17 | Pass |
| Paper | 1.18.2 build 388 | 17 | Pass |
| Paper | 1.19.4 build 550 | 17 | Pass |
| Paper | 1.20.6 build 151 | 21 | Pass |
| Paper | 1.21.11 build 132 | 21 | Pass |
| Paper | 26.1.2 build 74 | 25 | Pass |
| Paper | 26.2 build 112 | 25.0.1 | Pass |
| Spigot | 1.16.5 BuildTools rev 3096a | 16.0.2 | Pass |
| Spigot | 26.2 build 4646 | 25.0.1 | Pass |
| Purpur | 1.16.5 build 1171 | 16.0.2 | Pass |
| Purpur | 26.2 build 2620 | 25.0.1 | Pass |
| Pufferfish | 1.21.10 CI build 39 | 25.0.1 | Pass |
| Leaf | 26.2 build 37 (experimental) | 25.0.1 | Pass |
| Folia | 1.19.4 build 39 (alpha) | 17.0.17 | Pass |
| Folia | 26.2 build 4 (beta) | 25.0.1 | Pass |

The Paper 1.16.5 baseline also used disposable MariaDB 11.4 to verify schema preparation, reads, and clean connection shutdown. The 3.4.0 release gate used disposable PostgreSQL 18 to verify schema preparation, CRUD, transactional replacement, invalid-row rejection, recovery, and clean pool shutdown. Database integration cases are skipped explicitly when no disposable database is configured.

Intermediate stable Paper, Spigot, and Purpur versions are covered by the Spigot 1.16.5 compile boundary and representative runtime generations. Operators must use the Java version required by their server release.

## Paper 26.3 preview check

On 2026-09-23, [Paper 26.3 build 35](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds) was available only as an alpha build. The unchanged Notice 3.4.0 source compiled against `paper-api:26.3.build.35-alpha` with Java 25 and a Java 16 bytecode target. An isolated Paper 26.3 build 35 server loaded Notice 3.4.0, completed YAML startup, handled `/notice status`, `/notice send`, and language switching, then stopped cleanly. This preview check does not extend the supported matrix above.

Notice does not reference blocks, items, biomes, world serialization, NMS, or packet APIs, so the new 26.3 content has no direct source-level integration point. A stable Paper 26.3 build still needs runtime verification, including player-visible broadcasting and database modes, before 26.3 can be listed as supported. Folia 26.3 must be checked separately when a matching build is available.

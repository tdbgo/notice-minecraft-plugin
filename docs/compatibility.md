# Compatibility

Notice 3.5.0 uses one JAR for Paper and Purpur `1.16.5` through `26.3`, Spigot `1.16.5` through `26.2`, and Folia `1.19.4` through `26.3`. Pufferfish and Leaf support is limited to the tested builds below. Pre-release server builds and hot reload are not supported.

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

The compatibility matrix was established through Notice 3.3.0. Notice 3.4.0 preserves the same API and Java boundaries and adds an asynchronous PostgreSQL backend. The 3.4.0 release gate repeated the Paper 26.2 smoke test. The 26.3 rows below were tested with Notice 3.5.0.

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
| Paper | 26.3 build 273 | 25.0.4.1 | Pass |
| Spigot | 1.16.5 BuildTools rev 3096a | 16.0.2 | Pass |
| Spigot | 26.2 build 4646 | 25.0.1 | Pass |
| Purpur | 1.16.5 build 1171 | 16.0.2 | Pass |
| Purpur | 26.2 build 2620 | 25.0.1 | Pass |
| Purpur | 26.3 build 2661 | 25.0.4.1 | Pass |
| Pufferfish | 1.21.10 CI build 39 | 25.0.1 | Pass |
| Leaf | 26.2 build 37 (experimental) | 25.0.1 | Pass |
| Folia | 1.19.4 build 39 (alpha) | 17.0.17 | Pass |
| Folia | 26.2 build 4 (beta) | 25.0.1 | Pass |
| Folia | 26.3 build 30 | 25.0.4.1 | Pass |

The Paper 1.16.5 baseline also used disposable MariaDB 11.4 to verify schema preparation, reads, and clean connection shutdown. The 3.4.0 release gate used disposable PostgreSQL 18 to verify schema preparation, CRUD, transactional replacement, invalid-row rejection, recovery, and clean pool shutdown. Database integration cases are skipped explicitly when no disposable database is configured.

Intermediate stable Paper, Spigot, and Purpur versions are covered by the Spigot 1.16.5 compile boundary and representative runtime generations. Operators must use the Java version required by their server release.

## Notice 3.5.0 checks

On 2026-12-02, isolated Paper 26.3 build 273, Purpur 26.3 build 2661, and Folia 26.3 build 30 loaded the release JAR, processed the status, immediate-send and language commands, and shut down cleanly. A loopback player on Paper received an immediate notice and scheduled notices from each storage backend. The Gradle suite exercised disposable MariaDB 11.4 and PostgreSQL 17 databases and the bStats registration and opt-out paths. No test sent statistics to bStats.

[Paper builds](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds) · [Purpur build 2661](https://api.purpurmc.org/v2/purpur/26.3/2661) · [Folia builds](https://fill.papermc.io/v3/projects/folia/versions/26.3/builds)

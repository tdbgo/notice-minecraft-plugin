# Compatibility

Notice 3.4.0은 하나의 JAR로 Paper·Spigot·Purpur 1.16.5부터 26.2까지 지원하고, Folia 1.19.4부터 26.2까지 지원합니다. Pufferfish와 Leaf는 아래 표에 명시한 빌드를 추가 검증했습니다. 프리릴리스·RC와 핫 리로드는 지원하지 않습니다.

## Compatibility boundary

- Compile API: Spigot API 1.16.5
- `plugin.yml` API: `1.16`
- Plugin bytecode: Java class major 60 (Java 16)
- Folia declaration: `folia-supported: true`
- Folia scheduling: shared state on the global region scheduler; player output on entity schedulers
- Server internals: NMS, CraftBukkit implementation classes, packet APIs not used
- Persistence: existing YAML and MariaDB settings/schema preserved; PostgreSQL added as an opt-in backend

Folia did not publish a 1.16.5 line, so its support range starts at 1.19.4. The runtime compatibility layer is loaded reflectively so older Bukkit-family servers do not need Folia classes.

## Runtime matrix

The server matrix below was established with `Notice-3.3.0.jar`; 3.4.0 preserves the same Bukkit/Folia API and Java 16 bytecode boundaries while adding only an asynchronous JDBC backend. The 3.4.0 release gate repeats the current Paper 26.2 smoke run. No production server, world, configuration, database, port, or process is used.

| Server | Minecraft/build | Java | Result |
|---|---|---:|---|
| Paper | 1.16.5 build 794 | 16.0.2 | Pass |
| Paper | 1.17.1 build 411 | 17 | Pass (3.2.0 baseline) |
| Paper | 1.18.2 build 388 | 17 | Pass (3.2.0 baseline) |
| Paper | 1.19.4 build 550 | 17 | Pass (3.2.0 baseline) |
| Paper | 1.20.6 build 151 | 21 | Pass (3.2.0 baseline) |
| Paper | 1.21.11 build 132 | 21 | Pass (3.2.0 baseline) |
| Paper | 26.1.2 build 74 | 25 | Pass (3.2.0 baseline) |
| Paper | 26.2 build 112 | 25.0.1 | Pass (3.4.0 release gate) |
| Spigot | 1.16.5 BuildTools rev 3096a | 16.0.2 | Pass |
| Spigot | 26.2 build 4646 | 25.0.1 | Pass |
| Purpur | 1.16.5 build 1171 | 16.0.2 | Pass |
| Purpur | 26.2 build 2620 | 25.0.1 | Pass |
| Pufferfish | 1.21.10 CI build 39 | 25.0.1 | Pass |
| Leaf | 26.2 build 37 (experimental) | 25.0.1 | Pass |
| Folia | 1.19.4 build 39 (alpha) | 17.0.17 | Pass |
| Folia | 26.2 build 4 (beta) | 25.0.1 | Pass |

The 1.16.5 Paper baseline also used a disposable MariaDB 11.4 instance to verify schema preparation, state reads, and clean connection shutdown. The 3.4.0 release gate used disposable PostgreSQL 18 to verify schema preparation, CRUD, transactional replacement, invalid-row rejection, recovery, and clean pool shutdown. MariaDB and PostgreSQL integration cases are environment-gated when no disposable database is configured; skipped paths are reported explicitly.

Intermediate stable Paper·Spigot·Purpur versions are covered by the Spigot 1.16.5 API compile boundary and representative runtime generations. Operators must use the Java version required by the selected server release. Pufferfish and Leaf support claims are intentionally limited to the exact builds above because their published version range and stability differ from Paper.

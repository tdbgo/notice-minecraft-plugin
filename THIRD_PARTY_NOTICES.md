# Third-Party Notices (Notice)

This project depends on third-party libraries. Some of them are bundled into the distributed plugin JAR (`build/libs/Notice-*.jar`) via ShadowJar.

## Runtime dependencies (bundled in the plugin JAR)

- **bStats Bukkit and base** (`org.bstats:bstats-bukkit:3.2.1`, `org.bstats:bstats-base:3.2.1`) — MIT License
  Project: https://github.com/Bastian/bstats-metrics

- **HikariCP** (`com.zaxxer:HikariCP:7.1.0`) — Apache License 2.0
  Project: https://github.com/brettwooldridge/HikariCP

- **MariaDB Connector/J** (`org.mariadb.jdbc:mariadb-java-client:3.5.11`) — LGPL-2.1-or-later
  Project: https://github.com/mariadb-corporation/mariadb-connector-j
  Source code is available from the project repository above and from Maven Central (same coordinates).

- **PostgreSQL JDBC Driver** (`org.postgresql:postgresql:42.7.15`) — BSD-2-Clause
  Project: https://github.com/pgjdbc/pgjdbc
  The driver JAR also carries the license notices for its bundled SCRAM and stringprep components.

- **Checker Framework Qualifiers** (`org.checkerframework:checker-qual:3.55.1`) — MIT
  Project: https://checkerframework.org/

- **SLF4J API** (`org.slf4j:slf4j-api:2.0.17`) — MIT License
  Project: https://www.slf4j.org/

License texts for the bundled runtime dependencies are included inside the plugin JAR under:

- `META-INF/licenses/Apache-2.0.txt`
- `META-INF/licenses/MIT-bStats.txt`
- `META-INF/licenses/LGPL-2.1.txt`
- `META-INF/licenses/BSD-2-Clause-PostgreSQL.txt`
- `META-INF/licenses/MIT-Checker-Qual.txt`
- `META-INF/licenses/MIT-SLF4J.txt`
- `META-INF/NOTICE`

## Compile-time / Provided dependencies (not bundled)

- **Spigot API** (`org.spigotmc:spigot-api:1.16.5-R0.1-SNAPSHOT`) — provided by the server at runtime
  Project: https://www.spigotmc.org/

## Build tooling (not bundled in the plugin JAR)

- **Gradle Wrapper** — used to build the project (https://gradle.org/)
- **Shadow Gradle Plugin** (`com.gradleup.shadow`) — used to build the bundled JAR

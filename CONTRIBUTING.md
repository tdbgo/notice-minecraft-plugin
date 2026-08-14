# Contributing

## Development setup

- JDK 25
- Git

Use the included Gradle Wrapper. No separate Gradle installation is required.

Notice is built with JDK 25 but targets Java 16 bytecode and the Spigot 1.16.5 API. New code must not directly use later Java syntax or Bukkit/Paper APIs unavailable in 1.16.5. Add an explicit compatibility layer and runtime coverage when newer behavior is required.

## Before opening a pull request

1. Work on a separate branch.
2. Preserve public commands, permissions, configuration keys, storage identifiers, and stored data.
3. Keep database and network work away from server scheduling threads.
4. Add focused tests for behavior and failure paths.
5. Run the clean build:

```bash
./gradlew clean build
```

On Windows, use `.\gradlew.bat clean build`.

Pull requests should state the user-visible change, compatibility impact, and tests run. Do not include production credentials, connection strings, logs, worlds, databases, or private server information.

## Public identity

- Project: `Notice`
- Byline: `Notice by PLAYCITY BLOCK`
- Publisher: `PLAYCITY BLOCK`
- Modrinth slug: `block-notice`

Branding changes must not rename the plugin, JAR base name, Java package, commands, permissions, configuration keys, data folder, or database identifiers.

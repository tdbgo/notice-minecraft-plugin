import java.io.DataInputStream

plugins {
    java
    id("com.gradleup.shadow") version "9.6.0"
}

group = "com.playcity"
version = "3.5.0"
description = "Configurable periodic notices for Bukkit-compatible servers with YAML, MariaDB, and PostgreSQL storage."

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    maven {
        name = "spigotmc"
        url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.16.5-R0.1-SNAPSHOT")
    compileOnly("org.jetbrains:annotations:24.1.0")

    implementation("com.zaxxer:HikariCP:7.1.0")
    implementation("org.bstats:bstats-bukkit:3.2.1")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.5.11")
    implementation("org.postgresql:postgresql:42.7.15")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.spigotmc:spigot-api:1.16.5-R0.1-SNAPSHOT")
    testCompileOnly("org.jetbrains:annotations:24.1.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.17")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(16)
    options.compilerArgs.add("-Xlint:all")
}

tasks.processResources {
    filteringCharset = "UTF-8"
    val properties = mapOf("version" to project.version)
    inputs.properties(properties)
    filesMatching("plugin.yml") {
        expand(properties)
    }
}

tasks.jar {
    enabled = false
}

tasks.shadowJar {
    archiveBaseName.set("Notice")
    archiveClassifier.set("")
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    mergeServiceFiles()
    relocate("org.bstats", "com.playcity.notice.lib.bstats")
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    exclude("META-INF/LICENSE", "META-INF/LICENSE.txt")

    from(rootProject.file("LICENSE")) {
        into("META-INF")
        rename { "LICENSE-Notice.txt" }
    }
    from(rootProject.file("THIRD_PARTY_NOTICES.md")) {
        into("META-INF")
    }

    manifest {
        attributes(
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to "PLAYCITY BLOCK"
        )
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.test {
    useJUnitPlatform()
    // Unit tests load the original library before shadowJar relocates it.
    systemProperty("bstats.relocatecheck", "false")
}

val verifyCompatibility = tasks.register("verifyCompatibility") {
    group = "verification"
    description = "Verifies that plugin classes remain loadable on Java 16."
    dependsOn(tasks.classes)

    doLast {
        sourceSets.main.get().output.classesDirs.asFileTree
            .matching { include("**/*.class") }
            .forEach { classFile ->
                DataInputStream(classFile.inputStream().buffered()).use { input ->
                    val magic = input.readInt()
                    check(magic == 0xCAFEBABE.toInt()) { "Invalid class file: $classFile" }
                    input.readUnsignedShort()
                    val major = input.readUnsignedShort()
                    check(major <= 60) {
                        "${classFile.relativeTo(projectDir)} uses class major $major; Java 16 requires 60 or lower."
                    }
                }
            }
    }
}

tasks.check {
    dependsOn(verifyCompatibility)
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

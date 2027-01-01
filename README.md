<div align="center">

<img src="https://media.forgecdn.net/attachments/description/null/description_6765ff4c-46c3-4192-84da-69f120abf6a4.png" alt="Conjuring Resummoned" width="100%">

<br>

<h3>A multi-version NeoForge project</h3>

<p><strong>One project. Multiple Minecraft versions. Independent development environments.</strong></p>

<p>
  <img src="https://img.shields.io/badge/Minecraft-Multi--Version-6d4aff?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft Multi-Version">
  <img src="https://img.shields.io/badge/Modloader-NeoForge-orange?style=for-the-badge" alt="NeoForge">
  <img src="https://img.shields.io/badge/Java-21%20%7C%2025-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="MIT License">
</p>

<p>
  <a href="#about">About</a> ·
  <a href="#versions">Versions</a> ·
  <a href="#requirements">Requirements</a> ·
  <a href="#setup">Setup</a> ·
  <a href="#building">Building</a> ·
  <a href="#structure">Structure</a> ·
  <a href="#license">License</a>
</p>

</div>

---

<a name="about"></a>

## ✦ About

**Conjuring Resummoned** is a multi-version NeoForge project based on the original Conjuring mod.

The project is designed to support multiple Minecraft versions within a single Gradle workspace. Each version maintains its own source code, dependencies, configuration and development environment.

The original Fabric project is preserved in `conjuring/`, while the NeoForge ports are maintained separately under `versions/`.

<a name="versions"></a>

## ✦ Supported Versions

Each Minecraft version has its own independent development environment and build configuration.

| Minecraft | NeoForge | Java | Mod Version | Status |
|:--:|:--:|:--:|:--|:--:|
| 1.21.1 | 21.1.235 | 21 | `1.0.0-1.21.1` | ⏳ Pending port |
| 26.1.2 | 26.1.2.130 | 25 | `2.0.0-26.2.1` | ✅ Complete |
| 26.2 | 26.2.0.93 | 25 | `3.0.0-26.2` | ✅ Complete |
| 26.3 | 26.3.0.103 | 25 | `4.0.0-26.3` | ✅ Complete |
| 26.4 | 26.4.0.34-beta | 25 | `5.0.0-26.4` | ✅ Complete |
| 26.4.1 | 26.4.1.5-beta | 25 | `6.0.0-26.4.1` | ✅ Complete |

> **Note:** Minecraft 1.21.1 currently contains a copy of the source structure awaiting its NeoForge port. The other listed versions have their ports completed.

<a name="requirements"></a>

## ✦ Requirements

| Requirement | Version / Details |
|:--|:--|
| Java Development Kit | JDK 21 for Minecraft 1.21.1 |
| Java Development Kit | JDK 25 for Minecraft 26.x |
| Gradle | Gradle Wrapper included in the repository |
| IDE | IntelliJ IDEA or another Gradle-compatible IDE |

### Java Toolchains

The project uses Gradle Java Toolchains to select the appropriate Java version for each Minecraft version.

Gradle can provision the required toolchain automatically when configured and available. There is no need to manually change `JAVA_HOME` for every version.

<a name="setup"></a>

## ✦ Setup

Clone the repository:

```bash
git clone <repository-url>
cd Conjuring-Resummoned
```

Open the project in IntelliJ IDEA and import it as a Gradle project.

Allow Gradle to synchronise the project and configure the required Java toolchains.

### Dependencies

Dependencies are configured independently for each Minecraft version.

The project uses CurseMaven for dependencies such as:

- JEI — Just Enough Items
- MezzConfig
- Jade
- GuideME

These dependencies are declared in the corresponding version's `build.gradle` file.

The following version directories include CurseMaven dependency declarations:

- `versions/26.1.2/build.gradle`
- `versions/26.2/build.gradle`
- `versions/26.3/build.gradle`
- `versions/26.4/build.gradle`
- `versions/26.4.1/build.gradle`

<a name="building"></a>

## ✦ Building & Running

All commands should be executed from the project root directory.

### Build a Specific Version

Build Minecraft 26.1.2:

```powershell
.\gradlew.bat :versions:26.1.2:build
```

### Run the Minecraft Client

```powershell
.\gradlew.bat :versions:26.1.2:runClient
```

### Version-Specific Root Tasks

The root project also provides convenient version-specific tasks:

| Task | Description |
|:--|:--|
| `jar_26.1.2` | Builds the mod JAR |
| `runClient_26.1.2` | Launches the Minecraft client |
| `runServer_26.1.2` | Launches the Minecraft server |
| `runData_26.1.2` | Runs data generation |

Example:

```powershell
.\gradlew.bat jar_26.1.2
.\gradlew.bat runClient_26.1.2
.\gradlew.bat runServer_26.1.2
.\gradlew.bat runData_26.1.2
```

You can also execute the module tasks directly:

```powershell
.\gradlew.bat :versions:26.1.2:runClient
.\gradlew.bat :versions:26.1.2:build
```

Replace `26.1.2` with the desired version.

<a name="structure"></a>

## ✦ Project Structure

The repository is organized into a shared root configuration and independent Minecraft version modules.

<details>
<summary><strong>View complete project structure</strong></summary>

```text
Conjuring-Resummoned/
│
├── conjuring/                   # Original Fabric mod
│
├── versions/
│   ├── 1.21.1/
│   ├── 26.1.2/
│   ├── 26.2/
│   ├── 26.3/
│   ├── 26.4/
│   └── 26.4.1/
│
├── gradle/
├── gradlew
├── gradlew.bat
├── gradle.properties
├── settings.gradle
├── build.gradle
├── .gitignore
└── TODO.md
```

Each version directory contains:

```text
versions/<minecraft-version>/
│
├── libs/
├── src/
│   └── main/
│       ├── java/
│       ├── resources/
│       └── templates/
│           └── META-INF/
│               └── neoforge.mods.toml
│
├── build.gradle
└── gradle.properties
```

</details>

### Shared Gradle Configuration

| File / Directory | Purpose |
|:--|:--|
| `settings.gradle` | Defines the project structure and included version modules. |
| `build.gradle` | Contains shared build logic and tasks. |
| `gradle.properties` | Contains shared Gradle properties. |
| `gradle/` | Contains Gradle wrapper configuration. |

## ✦ Mod Metadata

Each version maintains its own metadata template:

```text
versions/<minecraft-version>/src/main/templates/META-INF/neoforge.mods.toml
```

The `generateModMetadata` task expands the template using shared and version-specific Gradle properties.

Properties include:

- `minecraft_version_range`
- `neo_version`
- `neo_version_range`
- `mod_version`

This allows each build to generate the appropriate `neoforge.mods.toml` without manually maintaining separate generated metadata files.

## ✦ Git & Generated Files

The repository ignores generated build files and local development data.

The `.gitignore` includes:

```gitignore
.gradle/
build/
run/
build/generated/sources/modMetadata/
```

These directories contain generated Gradle files, build outputs, development run environments and generated metadata. They should not be committed to the repository.

## ✦ Development Notes

- The original Fabric project is preserved in `conjuring/`.
- Each NeoForge version is maintained independently under `versions/`.
- Shared Gradle configuration is kept at the project root.
- Version-specific dependencies and metadata are configured within their respective directories.
- Java Toolchains are used to select the appropriate Java version for each Minecraft release.

For pending work and development tasks, see [`TODO.md`](TODO.md).

<a name="license"></a>

## ✦ License

This project is distributed under the **MIT License**.

See the [`LICENSE`](LICENSE) file for the complete license text.

---

<div align="center">

<strong>Conjuring Resummoned</strong>

<br>

<sub>One project. Multiple Minecraft versions. Independent development environments.</sub>

</div>

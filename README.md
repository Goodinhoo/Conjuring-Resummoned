

\<div align="center">

\<img src="[https://media.forgecdn.net/attachments/description/null/description_6765ff4c-46c3-4192-84da-69f120abf6a4.png](https://media.forgecdn.net/attachments/description/null/description_6765ff4c-46c3-4192-84da-69f120abf6a4.png)" alt="Conjuring Resummoned" width="100%">

\<br>

### A multi-version NeoForge project

\<p>   \<strong>One project. Multiple Minecraft versions. Independent development environments.\</strong> \</p>

\<p>   \<img src="[https://img.shields.io/badge/Minecraft-Multi--Version-6d4aff?style=for-the-badge&logo=minecraft&logoColor=white](https://img.shields.io/badge/Minecraft-Multi--Version-6d4aff?style=for-the-badge\&logo=minecraft\&logoColor=white)" alt="Minecraft Multi-Version">   \<img src="[https://img.shields.io/badge/Modloader-NeoForge-orange?style=for-the-badge](https://img.shields.io/badge/Modloader-NeoForge-orange?style=for-the-badge)" alt="NeoForge">   \<img src="[https://img.shields.io/badge/Java-21%20%7C%2025-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white](https://img.shields.io/badge/Java-21%20%7C%2025-ED8B00?style=for-the-badge\&logo=openjdk\&logoColor=white)" alt="Java">   \<img src="[https://img.shields.io/badge/License-MIT-blue?style=for-the-badge](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)" alt="MIT License"> \</p>

\<p>
&#x20; \<a href="#about">About\</a> •
&#x20; \<a href="#versions">Versions\</a> •
&#x20; \<a href="#requirements">Requirements\</a> •
&#x20; \<a href="#installation">Installation\</a> •
&#x20; \<a href="#building">Building\</a> •
&#x20; \<a href="#structure">Structure\</a> •
&#x20; \<a href="#license">License\</a>
\</p>

\</div>

---

\<h2 id="about">✦ About the Project\</h2>

**Conjuring Resummoned** is a multi-version NeoForge project based on the original Conjuring mod.

The project is designed to support multiple Minecraft versions within a single Gradle workspace, keeping each version's source code, dependencies, configuration and development environment independent.

The original Fabric project is preserved in the \<code>conjuring/\</code> directory, while the NeoForge ports are maintained separately under \<code>versions/\</code>.

\<h2 id="versions">✦ Supported Versions\</h2>

Each Minecraft version has its own independent development environment and build configuration.

\<table>
&#x20; \<thead>
&#x20;   \<tr>
&#x20;     \<th align="center">Minecraft\</th>
&#x20;     \<th align="center">NeoForge\</th>
&#x20;     \<th align="center">Java\</th>
&#x20;     \<th align="center">Mod Version\</th>
&#x20;     \<th align="center">Status\</th>
&#x20;   \</tr>
&#x20; \</thead>
&#x20; \<tbody>
&#x20;   \<tr>
&#x20;     \<td align="center">1.21.1\</td>
&#x20;     \<td align="center">21.1.235\</td>
&#x20;     \<td align="center">21\</td>
&#x20;     \<td>\<code>1.0.0-1.21.1\</code>\</td>
&#x20;     \<td align="center">⏳ Pending port\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td align="center">26.1.2\</td>
&#x20;     \<td align="center">26.1.2.130\</td>
&#x20;     \<td align="center">25\</td>
&#x20;     \<td>\<code>2.0.0-26.2.1\</code>\</td>
&#x20;     \<td align="center">✅ Complete\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td align="center">26.2\</td>
&#x20;     \<td align="center">26.2.0.93\</td>
&#x20;     \<td align="center">25\</td>
&#x20;     \<td>\<code>3.0.0-26.2\</code>\</td>
&#x20;     \<td align="center">✅ Complete\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td align="center">26.3\</td>
&#x20;     \<td align="center">26.3.0.103\</td>
&#x20;     \<td align="center">25\</td>
&#x20;     \<td>\<code>4.0.0-26.3\</code>\</td>
&#x20;     \<td align="center">✅ Complete\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td align="center">26.4\</td>
&#x20;     \<td align="center">26.4.0.34-beta\</td>
&#x20;     \<td align="center">25\</td>
&#x20;     \<td>\<code>5.0.0-26.4\</code>\</td>
&#x20;     \<td align="center">✅ Complete\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td align="center">26.4.1\</td>
&#x20;     \<td align="center">26.4.1.5-beta\</td>
&#x20;     \<td align="center">25\</td>
&#x20;     \<td>\<code>6.0.0-26.4.1\</code>\</td>
&#x20;     \<td align="center">✅ Complete\</td>
&#x20;   \</tr>
&#x20; \</tbody>
\</table>

\<blockquote>
&#x20; \<strong>Note:\</strong> Minecraft 1.21.1 currently contains a copy of the source structure awaiting its NeoForge port. The other listed versions have their ports completed.
\</blockquote>

\<h2 id="requirements">✦ Requirements\</h2>

\<table>
&#x20; \<thead>
&#x20;   \<tr>
&#x20;     \<th>Requirement\</th>
&#x20;     \<th>Version / Details\</th>
&#x20;   \</tr>
&#x20; \</thead>
&#x20; \<tbody>
&#x20;   \<tr>
&#x20;     \<td>Java Development Kit\</td>
&#x20;     \<td>JDK 21 for Minecraft 1.21.1\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>Java Development Kit\</td>
&#x20;     \<td>JDK 25 for Minecraft 26.x\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>Gradle\</td>
&#x20;     \<td>Gradle Wrapper included in the repository\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>IDE\</td>
&#x20;     \<td>IntelliJ IDEA or another Gradle-compatible IDE\</td>
&#x20;   \</tr>
&#x20; \</tbody>
\</table>

\<h3>Java Toolchains\</h3>

The project uses Gradle Java Toolchains to select the appropriate Java version for each Minecraft version.

Gradle can provision the required toolchain automatically when configured and available. There is no need to manually change \<code>JAVA_HOME\</code> for every version.

\<h2 id="installation">✦ Project Setup\</h2>

Clone the repository:

```bash
git clone <repository-url>
cd Conjuring-Resummoned
```

Open the project in IntelliJ IDEA and import it as a Gradle project.

Allow Gradle to synchronise the project and configure the required Java toolchains.

\<h3>Dependencies\</h3>

Dependencies are configured independently for each Minecraft version.

The project uses CurseMaven for dependencies such as:

\<ul>   \<li>JEI — Just Enough Items\</li>   \<li>MezzConfig\</li>   \<li>Jade\</li>   \<li>GuideME\</li> \</ul>

These dependencies are declared in the corresponding version's \<code>build.gradle\</code> file.

The following versions include CurseMaven dependency declarations:

\<ul>
&#x20; \<li>\<code>versions/26.1.2/build.gradle\</code>\</li>
&#x20; \<li>\<code>versions/26.2/build.gradle\</code>\</li>
&#x20; \<li>\<code>versions/26.3/build.gradle\</code>\</li>
&#x20; \<li>\<code>versions/26.4/build.gradle\</code>\</li>
&#x20; \<li>\<code>versions/26.4.1/build.gradle\</code>\</li>
\</ul>

\<h2 id="building">✦ Building & Running\</h2>

All commands should be executed from the project root directory.

\<h3>Build a Specific Version\</h3>

Build Minecraft 26.1.2:

```powershell
.\gradlew.bat :versions:26.1.2:build
```

\<h3>Run the Minecraft Client\</h3>

```powershell
.\gradlew.bat :versions:26.1.2:runClient
```

\<h3>Version-Specific Root Tasks\</h3>

The root project also provides convenient version-specific tasks:

\<table>
&#x20; \<thead>
&#x20;   \<tr>
&#x20;     \<th>Command\</th>
&#x20;     \<th>Description\</th>
&#x20;   \</tr>
&#x20; \</thead>
&#x20; \<tbody>
&#x20;   \<tr>
&#x20;     \<td>\<code>jar_26.1.2\</code>\</td>
&#x20;     \<td>Builds the mod JAR\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>runClient_26.1.2\</code>\</td>
&#x20;     \<td>Launches the Minecraft client\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>runServer_26.1.2\</code>\</td>
&#x20;     \<td>Launches the Minecraft server\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>runData_26.1.2\</code>\</td>
&#x20;     \<td>Runs data generation\</td>
&#x20;   \</tr>
&#x20; \</tbody>
\</table>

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

Replace \<code>26.1.2\</code> with the desired version.

\<h2 id="structure">✦ Project Structure\</h2>

The repository is organized into a shared root configuration and independent Minecraft version modules.

\<details>
&#x20; \<summary>\<strong>View complete project structure\</strong>\</summary>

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

\</details>

\<h3>Shared Gradle Configuration\</h3>

\<table>
&#x20; \<thead>
&#x20;   \<tr>
&#x20;     \<th>File / Directory\</th>
&#x20;     \<th>Purpose\</th>
&#x20;   \</tr>
&#x20; \</thead>
&#x20; \<tbody>
&#x20;   \<tr>
&#x20;     \<td>\<code>settings.gradle\</code>\</td>
&#x20;     \<td>Defines the project structure and included version modules.\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>build.gradle\</code>\</td>
&#x20;     \<td>Contains shared build logic and tasks.\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>gradle.properties\</code>\</td>
&#x20;     \<td>Contains shared Gradle properties.\</td>
&#x20;   \</tr>
&#x20;   \<tr>
&#x20;     \<td>\<code>gradle/\</code>\</td>
&#x20;     \<td>Contains Gradle wrapper configuration.\</td>
&#x20;   \</tr>
&#x20; \</tbody>
\</table>

\<h2>✦ Mod Metadata\</h2>

Each version maintains its own metadata template:

```text
versions/<minecraft-version>/src/main/templates/META-INF/neoforge.mods.toml
```

The \<code>generateModMetadata\</code> task expands the template using shared and version-specific Gradle properties.

Properties include:

\<ul>
&#x20; \<li>\<code>minecraft_version_range\</code>\</li>
&#x20; \<li>\<code>neo_version\</code>\</li>
&#x20; \<li>\<code>neo_version_range\</code>\</li>
&#x20; \<li>\<code>mod_version\</code>\</li>
\</ul>

This allows each build to generate the appropriate \<code>neoforge.mods.toml\</code> without manually maintaining separate generated metadata files.

\<h2>✦ Git & Generated Files\</h2>

The repository ignores generated build files and local development data.

The \<code>.gitignore\</code> includes:

```gitignore
.gradle/
build/
run/
build/generated/sources/modMetadata/
```

These directories contain generated Gradle files, build outputs, development run environments and generated metadata. They should not be committed to the repository.

\<h2>✦ Development Notes\</h2>

\<ul>
&#x20; \<li>The original Fabric project is preserved in \<code>conjuring/\</code>.\</li>
&#x20; \<li>Each NeoForge version is maintained independently under \<code>versions/\</code>.\</li>
&#x20; \<li>Shared Gradle configuration is kept at the project root.\</li>
&#x20; \<li>Version-specific dependencies and metadata are configured within their respective directories.\</li>
&#x20; \<li>Java Toolchains are used to select the appropriate Java version for each Minecraft release.\</li>
\</ul>

For pending work and development tasks, see \<a href="TODO.md">\<code>TODO.md\</code>\</a>.

\<h2 id="license">✦ License\</h2>

This project is distributed under the \<strong>MIT License\</strong>.

See the \<a href="LICENSE">LICENSE\</a> file for the complete license text.

---

\<div align="center">

\<img src="[https://media.forgecdn.net/attachments/description/null/description_6765ff4c-46c3-4192-84da-69f120abf6a4.png](https://media.forgecdn.net/attachments/description/null/description_6765ff4c-46c3-4192-84da-69f120abf6a4.png)" alt="Conjuring" width="65%">

\<br>

\<strong>Conjuring Resummoned\</strong>

\<sub>One project. Multiple Minecraft versions. Independent development environments.\</sub>

\</div>


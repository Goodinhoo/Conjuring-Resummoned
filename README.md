# Conjuring Resummoned - setup multi-versao (NeoForge)

Um unico projeto Gradle com **uma subpasta por versao do Minecraft**, convertido da pasta
original deste projeto **sem alterar a origem do mod** (`conjuring/` e o codigo portado
para 26.1.2 foram preservados). Cada versao possui seu proprio `src/`, `build/`, `run/`,
`libs/`, `META-INF/neoforge.mods.toml`, dependencias e NeoForge - nao ha interferencia
entre elas. `gradlew`, `gradle/`, `gradle.properties`, `settings.gradle` e o `build.gradle`
central existem uma unica vez.

## Versoes

| Pasta | Minecraft | NeoForge | Java | Versao do mod | Conteudo |
|---|---|---|---|---------------|---|
| `versions/1.21.1` | 1.21.1 | 21.1.235 | 21 | 1.0.0-1.21.1  | copia do src (aguardando porte) |
| `versions/26.1.2` | 26.1.2 | 26.1.2.130 | 25 | 2.0.0-26.2.1  | codigo completo portado |
| `versions/26.2` | 26.2 | 26.2.0.93 | 25 | 3.0.0-26.2    | codigo completo portado |
| `versions/26.3` | 26.3 | 26.3.0.103 | 25 | 4.0.0-26.3    | codigo completo portado |
| `versions/26.4` | 26.4 | 26.4.0.34-beta | 25 | 5.0.0-26.4    | codigo completo portado |
| `versions/26.4.1` | 26.4.1 | 26.4.1.5-beta | 25 | 6.0.0-26.4.1  | codigo completo portado |

As dependencias CurseMaven (JEI, mezzconfig, Jade, GuideME) estao declaradas em
`versions/26.1.2/build.gradle`, `versions/26.2/build.gradle`, `versions/26.3/build.gradle`, `versions/26.4/build.gradle` e `versions/26.4.1/build.gradle`;
cada outra versao declara as suas ao ser portada.

## Estrutura

```text
|-- gradlew / gradlew.bat / gradle/wrapper/
|-- settings.gradle              # lista de versoes
|-- build.gradle                 # ModDevGradle, toolchains, repos, runs, generateModMetadata
|-- gradle.properties            # mod_id, mod_name, mod_license
|-- conjuring/                   # mod original (Fabric), preservado
|-- TODO.md                      # notas do porte para 26.1.2
+-- versions/<mc>/
   |-- gradle.properties         # minecraft_version, neoforge_version, java_version, mod_version, ranges
   |-- build.gradle              # dependencias proprias (CurseMaven / libs locais)
   |-- libs/                     # jars locais
   +-- src/main/
      |-- java/                  # codigo especifico desta versao
      |-- resources/             # assets, data, META-INF/services, pack.mcmeta
      +-- templates/META-INF/neoforge.mods.toml   # expandido por generateModMetadata
```

`generateModMetadata` expande `src/main/templates/META-INF/neoforge.mods.toml` com as
propriedades compartilhadas + as de cada versao (`minecraft_version_range`, `neo_version`,
`neo_version_range`, `mod_version`, etc.), preservando o conteudo original do `mods.toml`.

## Comandos

```powershell
.\gradlew.bat :versions:26.1.2:runClient
.\gradlew.bat :versions:26.1.2:build
.\gradlew.bat jar_26.1.2            # gera apenas o JAR da 26.1.2
.\gradlew.bat runClient_26.1.2      # inicia apenas o cliente da 26.1.2
.\gradlew.bat runServer_26.1.2      # inicia apenas o servidor da 26.1.2
.\gradlew.bat runData_26.1.2        # roda apenas o data gen da 26.1.2
```

No painel Gradle do IntelliJ, as tasks por versao aparecem em
**Neoforge-Conjuring > Tasks > jars** (`jar_<versao>`) e
**Neoforge-Conjuring > Tasks > runs** (`runClient_<versao>`, `runServer_<versao>`,
`runData_<versao>`) - clique em uma para agir so naquela versao,
sem disparar as tasks agregadas de todas.

No IntelliJ: **File > Open** na pasta raiz e importe como projeto Gradle.

## Portar uma versao

- Ajuste `src/` da versao, as dependencias em `versions/<mc>/build.gradle` e, se
  necessario, `minecraft_version_range` / `neo_version_range` / `mod_version` no
  `versions/<mc>/gradle.properties`.
- O JDK 21 (1.21.1) e o JDK 25 (26.x) sao provisionados automaticamente; nao e preciso
  trocar `JAVA_HOME`.
- `.gradle/`, `build/`, `run/` e `build/generated/sources/modMetadata/` estao no `.gitignore`.

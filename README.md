# ✨ Conjuring Resummoned

### Multi-Version Setup · NeoForge

Um único projeto Gradle com **uma subpasta independente por versão do Minecraft**, permitindo gerir e desenvolver múltiplas versões do mod dentro da mesma estrutura de projeto.

A estrutura foi convertida a partir da pasta original deste projeto, **sem alterar a origem do mod**. A pasta `conjuring/` e o código portado para `26.1.2` foram preservados.

Cada versão possui o seu próprio ambiente de desenvolvimento, incluindo:

- `src/` — código-fonte e recursos específicos da versão.
- `build/` — ficheiros e resultados de compilação.
- `run/` — ambiente de execução.
- `libs/` — bibliotecas locais.
- `META-INF/neoforge.mods.toml` — metadados do mod.
- Dependências e configuração NeoForge próprias.

Desta forma, cada versão funciona de forma independente, sem interferências entre ambientes.

Os seguintes componentes são partilhados por todo o projeto:

`gradlew`, `gradle/`, `gradle.properties`, `settings.gradle` e o `build.gradle` central.

---

## 📦 Versões suportadas

| Diretório | Minecraft | NeoForge | Java | Versão do mod | Estado / Conteúdo |
|:---|:---:|:---:|:---:|:---:|:---|
| `versions/1.21.1` | 1.21.1 | 21.1.235 | 21 | `1.0.0-1.21.1` | Cópia do src (aguardando porte) |
| `versions/26.1.2` | 26.1.2 | 26.1.2.130 | 25 | `2.0.0-26.2.1` | Código completo portado |
| `versions/26.2` | 26.2 | 26.2.0.93 | 25 | `3.0.0-26.2` | Código completo portado |
| `versions/26.3` | 26.3 | 26.3.0.103 | 25 | `4.0.0-26.3` | Código completo portado |
| `versions/26.4` | 26.4 | 26.4.0.34-beta | 25 | `5.0.0-26.4` | Código completo portado |
| `versions/26.4.1` | 26.4.1 | 26.4.1.5-beta | 25 | `6.0.0-26.4.1` | Código completo portado |

### Dependências

As dependências CurseMaven utilizadas pelo projeto, incluindo **JEI, mezzconfig, Jade e GuideME**, estão declaradas nos seguintes ficheiros:

- `versions/26.1.2/build.gradle`
- `versions/26.2/build.gradle`
- `versions/26.3/build.gradle`
- `versions/26.4/build.gradle`
- `versions/26.4.1/build.gradle`

Cada uma das restantes versões declara as suas próprias dependências à medida que o respetivo porte é realizado.

---

## 🗂️ Estrutura do projeto

A organização do projeto foi concebida para manter os ambientes de desenvolvimento separados, centralizando apenas as configurações e ferramentas comuns.

```text
Neoforge-Conjuring/
│
├── gradlew
├── gradlew.bat
│
├── gradle/
│   └── wrapper/
│
├── settings.gradle
│   └── Lista das versões incluídas no projeto
│
├── build.gradle
│   └── ModDevGradle, toolchains, repositórios,
│       runs e generateModMetadata
│
├── gradle.properties
│   └── mod_id, mod_name, mod_license
│
├── conjuring/
│   └── Mod original (Fabric) — preservado
│
├── TODO.md
│   └── Notas do porte para 26.1.2
│
└── versions/
    │
    ├── 1.21.1/
    │
    ├── 26.1.2/
    │
    ├── 26.2/
    │
    ├── 26.3/
    │
    ├── 26.4/
    │
    └── 26.4.1/
        │
        └── <mc>/
            │
            ├── gradle.properties
            │   └── Configurações específicas da versão:
            │       minecraft_version
            │       neoforge_version
            │       java_version
            │       mod_version
            │       ranges
            │
            ├── build.gradle
            │   └── Dependências próprias
            │       (CurseMaven / libs locais)
            │
            ├── libs/
            │   └── JARs locais
            │
            └── src/
                └── main/
                    │
                    ├── java/
                    │   └── Código específico da versão
                    │
                    ├── resources/
                    │   └── Assets, data, META-INF/services,
                    │       pack.mcmeta
                    │
                    └── templates/
                        └── META-INF/
                            └── neoforge.mods.toml
```

### Geração dos metadados

O processo `generateModMetadata` expande o ficheiro:

`src/main/templates/META-INF/neoforge.mods.toml`

A expansão utiliza as propriedades partilhadas do projeto juntamente com as propriedades específicas de cada versão, incluindo:

- `minecraft_version_range`
- `neo_version`
- `neo_version_range`
- `mod_version`
- Outras propriedades necessárias à configuração.

Este processo preserva o conteúdo original do `mods.toml`, aplicando as propriedades correspondentes a cada ambiente de desenvolvimento.

---

## 🛠️ Comandos Gradle

Os comandos seguintes permitem compilar, executar e testar cada versão individualmente.

### Executar e compilar uma versão

**Minecraft 26.1.2 — NeoForge**

```powershell
# Iniciar o cliente
.\gradlew.bat :versions:26.1.2:runClient

# Compilar o mod
.\gradlew.bat :versions:26.1.2:build
```

### Tasks específicas por versão

Também é possível executar diretamente as tasks disponibilizadas pelo projeto:

```powershell
# Gerar apenas o JAR da versão 26.1.2
.\gradlew.bat jar_26.1.2

# Iniciar apenas o cliente
.\gradlew.bat runClient_26.1.2

# Iniciar apenas o servidor
.\gradlew.bat runServer_26.1.2

# Executar apenas o Data Generator
.\gradlew.bat runData_26.1.2
```

Estas tasks permitem trabalhar exclusivamente com a versão pretendida, sem executar as tasks agregadas de todas as versões.

### Integração com IntelliJ IDEA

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



## 📜 License

This project is distributed under the **MIT License**.

Copyright (c) 2027 Goodinhoo

For the complete license terms, see the [`LICENSE`](LICENSE) file.

---

**Third-party content:** Original concepts, textures, designs, and
mechanics remain credited to their respective authors.

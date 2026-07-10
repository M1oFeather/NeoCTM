# NeoCTM

NeoCTM is a native NeoForge client mod for Minecraft 1.21.1. It lets resource packs that use OptiFine-style connected textures, emissive textures, or custom block layers work without OptiFine.

This project is a modified LGPL-3.0-only derivative of [PepperCode1/Continuity](https://github.com/PepperCode1/Continuity). The NeoForge port is maintained as a fresh release line for native NeoForge users.

## Features

- Native NeoForge 1.21.1 support.
- OptiFine connected textures format support.
- OptiFine emissive textures format support for block and item models.
- OptiFine custom block layers format support.
- Built-in resource packs for default connected textures, glass pane culling, and optional cross-color connected glass.
- No Connector, Forgified Fabric API, or OptiFine dependency.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.217 or newer
- Java 21

NeoCTM is client-side only. Servers do not need to install it.

## Installation

1. Install Minecraft 1.21.1 with NeoForge.
2. Download the NeoCTM jar from the GitHub Releases page.
3. Put the jar in the client's `mods` folder.
4. Start the game and enable any optional NeoCTM built-in resource packs you want to use.

The release jar is named like:

```text
neoctm-1.0.0-1.21.1-Neoforge.jar
```

## Built-In Resource Packs

NeoCTM includes these built-in packs:

- `NeoCTM - Default Connected Textures`
- `NeoCTM - Glass Pane Culling Fix`
- `NeoCTM - Connected Glass: All Colors`

They can be enabled from Minecraft's resource pack screen.

## Resource Pack Compatibility

NeoCTM targets the Continuity connected textures specification, emissive textures specification, and custom block layers specification. These extend the corresponding OptiFine formats.

Reference:

- [Continuity specification wiki](https://github.com/PepperCode1/Continuity/wiki)

## Building

Build the mod with the Gradle wrapper:

```shell
./gradlew build
```

On Windows:

```powershell
.\gradlew.bat build
```

Artifacts are written to `build/libs/`.

## Versioning

NeoCTM uses a fresh version line for the native NeoForge port. The first public NeoForge release is:

```text
1.0.0 for Minecraft 1.21.1 on NeoForge
```

Release tags should use this format:

```text
v1.0.0-1.21.1-Neoforge
```

The Gradle build version matches the tag without the leading `v`:

```text
1.0.0-1.21.1-Neoforge
```

## GitHub Workflows

- `build.yml` runs on pushes and pull requests, validates the Gradle wrapper, builds the project with Java 21, and uploads build jars as workflow artifacts.
- `release.yml` runs when a `v*` tag is pushed, builds the project, and creates or updates a GitHub Release with the jars from `build/libs/`.

For the first release:

```shell
git tag v1.0.0-1.21.1-Neoforge
git push origin v1.0.0-1.21.1-Neoforge
```

## Credits

Original project by PepperCode1. Native NeoForge port and NeoCTM changes by MioFeather.

## License

NeoCTM is licensed under LGPL-3.0-only. See [LICENSE](LICENSE).

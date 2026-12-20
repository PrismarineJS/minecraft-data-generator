# minecraft-data-generator

This Fabric mod runs a Minecraft server with the client classpath and exports JSON for [minecraft-data](https://github.com/PrismarineJS/minecraft-data).

## Usage

Use JDK 21 to run Gradle. Gradle selects a Java 25 toolchain for Minecraft 26.x.
Find the target in [versions.json](versions.json). Its group determines the Gradle task and source directory.

| Group | Mappings | Example |
| --- | --- | --- |
| `legacy` | Legacy Yarn | `./gradlew :legacy:1.7:runServer` |
| `yarn` | Yarn, including snapshot `22w19a` | `./gradlew :yarn:1.21.3:runServer` |
| `mojmap` | Mojang names, including unobfuscated releases | `./gradlew :mojmap:26.3:runServer` |

On Windows, replace `./gradlew` with `gradlew.bat`.
Find the output under `<group>/versions/<target>/run/server/minecraft-data/`.
The `1.13` target runs Minecraft 1.13.2 and writes the `1.13.2` dataset.

## Adding a new version

Check for an automated pull request on the `bump` branch first.
To register a new Mojmap release manually, run `npm run bump -- <version>`.
This adds the target to `versions.json`. It shares the existing Mojmap source and build script.

Run the new target and the previous release. Compare their JSON files.
If a Minecraft API changed, edit the shared files under `mojmap/src/main/`.
Use Stonecutter conditions for differences between releases. For example, the redstone block class changed its name in 26.3.

```java
//? if >=26.3 {
import net.minecraft.world.level.block.RedstoneWireBlock;
//?} else {
/*import net.minecraft.world.level.block.RedStoneWireBlock;
*///?}
```

Each group's `stonecutter.gradle` selects the version visible in the editor.
Gradle can generate any target without switching the editor version.
To edit another target, switch with Stonecutter and reset before committing.

```bash
./gradlew ':yarn:Set active project to 1.20'
./gradlew ':yarn:Reset active project'
```

When you change the default, update both the active version and the group's `vcsVersion` in `settings.gradle`.

For legacy and Yarn targets, also check the mapping build in the group's `build.gradle` and the target's mixin list under `versions/<target>/src/main/resources/`.

## Technical info

By configuring Unimined (the mod build tool used by this project) to run the server, the server will be started with the client classpath.
The Minecraft client always contains a copy of the whole server code.
This is so because the integrated server is always bundled with clients and Mojang has always additionally bundled the dedicated server code within the client code.
This way we can access client information and classes while running a modded server environment.

The `common` module shares common mod logic to allow us to deduplicate similar code across versions.

## Contributing and support

Read [the contribution guide](CONTRIBUTING.md) for development and review.
Use [the support guide](SUPPORT.md) for questions and issue routing.

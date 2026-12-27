# minecraft-data-generator

Generate Minecraft Java Edition data from a local server. A Fabric mod reads the game registries, writes JSON files and stops the server. Unimined uses the client classpath so the mod can also read client data such as translations and colors.

## Generate and check one version

Use JDK 21 for Gradle and Node.js for the checks. Some targets also require a newer Java toolchain. For example, 26.3 uses JDK 25.

Run these commands from the repository root. Replace `26.3` with a target from [versions.json](versions.json), including snapshots such as `22w19a`. On Windows, use `gradlew.bat` in place of `./gradlew`.

```bash
./gradlew :mc:26.3:runServer
npm run validate -- 26.3
```

Open [mc/26.3](mc/26.3) and look under `run/server/minecraft-data/26.3/`. The path normally repeats the target name. Target `1.13` runs 1.13.2, so its output is in `mc/1.13/run/server/minecraft-data/1.13.2/`.

Validation checks references between files and known examples such as diamond pickaxe durability and the 2×2 crafting table recipe. CI generates the data twice and compares the files before it uploads them. See [Contributing](CONTRIBUTING.md) to repeat the comparison locally.

## Generated files

The 26.3 target produces these files.

| Files | Data |
| --- | --- |
| `blocks.json`, `blockCollisionShapes.json`, `materials.json` | Block properties, collision boxes and mining speeds by material and tool |
| `items.json`, `foods.json`, `recipes.json`, `enchantments.json` | Stack sizes, durability, food values, crafting inputs and outputs, and enchantments |
| `attributes.json`, `biomes.json`, `effects.json`, `entities.json` | Attribute limits, biome properties, effects, and entity types and dimensions |
| `instruments.json`, `language.json`, `sounds.json` | Note block instruments, U.S. English translations and sound events |
| `particles.json`, `tints.json` | Particle types and colors for blocks and biomes |

File coverage varies by version. For example, 1.16 and earlier have no `materials.json`. See the [validation rules](tools/validate.js) for the required files per target.

Use IDs from the same output directory. In a shaped recipe, `null` marks an empty slot. An ingredient can have several possible items. The generator selects a representative item. For blocks with loot tables, it collects the distinct drops from 256 repeatable rolls with the default block state and a selected tool. Rare drops or drops that require other states or tools can be absent.

## Add a version

Check the [open pull requests](https://github.com/PrismarineJS/minecraft-data-generator/pulls) first. If automation already opened a version update, use that work as your starting point.

For a new target, run `npm install` and then `npm run bump -- <version>`. The command copies the latest module's `src/` and `build.gradle`, changes the Minecraft version and updates `versions.json`. It leaves local worlds and build outputs behind.

Update the copied generators for changes to game classes and data. Put shared logic in `common/`. Run the new target, check the output and compare the affected entries with the previous version before you submit a pull request.

## Contributing and support

Read the [contribution guide](CONTRIBUTING.md) for development and review.
Use the [support guide](SUPPORT.md) for questions and issue routing.

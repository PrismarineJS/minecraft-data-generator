package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if >=1.19-alpha.19 <1.20 {
/*import net.minecraft.tag.BiomeTags;
*///?} elif >=1.20 {
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BiomeTags;
//?}
import net.minecraft.util.Identifier;
//? if <1.17 {
/*import net.minecraft.util.registry.Registry;
*///?} elif >=1.17 <1.19-alpha.19 {
/*import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
*///?} elif 1.19-alpha.19 {
/*import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
*///?} elif 1.19 {
/*import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
*///?} elif 1.19.2 {
/*import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
*///?}
import net.minecraft.world.biome.Biome;

//? if <1.16 {
/*import java.util.Objects;

*///?}
public class BiomesDataGenerator implements IDataGenerator {
    //? if <1.19-alpha.19 {
    /*private static String guessBiomeDimensionFromCategory(Biome biome) {
        return switch (biome.getCategory()) {
            case NETHER -> "nether";
            case THEEND -> "end";
            default -> "overworld";
        };
    }

    public static JsonObject generateBiomeInfo(Registry<Biome> registry, Biome biome) {
    *///?}
    //? if >=1.19-alpha.19 <1.20 {
    /*private static String guessBiomeDimensionFromCategory(RegistryKey<Biome> biome) {
        var biomeRegistry = BuiltinRegistries.BIOME;
        if (biomeRegistry.getEntry(biome).orElseThrow().isIn(BiomeTags.IS_NETHER)) {
    *///?} elif >=1.20 <1.21.3 {
    /*private static String guessBiomeDimensionFromCategory(Biome biome) {
        var biomeRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.BIOME);
        if (biomeRegistry.getEntry(biome).isIn(BiomeTags.IS_NETHER)) {
    *///?} elif >=1.21.3 {
    private static String guessBiomeDimensionFromCategory(Biome biome) {
        var biomeRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.BIOME);
        if (biomeRegistry.getEntry(biome).isIn(BiomeTags.IS_NETHER)) {
    //?}
            //? if >=1.19-alpha.19 {
            return "nether";
            //?}
        //? if >=1.19-alpha.19 <1.20 {
        /*} else if (biomeRegistry.getEntry(biome).orElseThrow().isIn(BiomeTags.IS_END)) {
        *///?} elif >=1.20 {
        } else if (biomeRegistry.getEntry(biome).isIn(BiomeTags.IS_END)) {
        //?}
    //? if >=1.19-alpha.19 {
            return "end";
        } else {
            return "overworld";
        }
    }

    //?}
    //? if 1.19-alpha.19 {
    /*public static JsonObject generateBiomeInfo(Registry<Biome> registry, Biome biome) {
    *///?}
    //? if >=1.19 {
    private static String guessCategoryBasedOnName(String name, String dimension) {
        if (dimension.equals("nether")) {
            return "nether";
        } else if (dimension.equals("end")) {
            return "the_end";
        }

        if (name.contains("end")) {
            System.out.println();
        }

        if (name.contains("hills")) {
            return "extreme_hills";
        } else if (name.contains("ocean")) {
            return "ocean";
        } else if (name.contains("plains")) {
            return "plains";
        } else if (name.contains("ice") || name.contains("frozen")) {
            return "ice";
        } else if (name.contains("jungle")) {
            return "jungle";
        } else if (name.contains("desert")) {
            return "desert";
        } else if (name.contains("forest") || name.contains("grove")) {
            return "forest";
        } else if (name.contains("taiga")) {
            return "taiga";
        } else if (name.contains("swamp")) {
            return "swamp";
        } else if (name.contains("river")) {
            return "river";
        } else if (name.equals("the_end")) {
            return "the_end";
        } else if (name.contains("mushroom")) {
            return "mushroom";
        } else if (name.contains("beach") || name.equals("stony_shore")) {
            return "beach";
        } else if (name.contains("savanna")) {
            return "savanna";
        } else if (name.contains("badlands")) {
            return "mesa";
        } else if (name.contains("peaks") || name.equals("snowy_slopes") || name.equals("meadow")) {
            return "mountain";
        } else if (name.equals("the_void")) {
            return "none";
        } else if (name.contains("cave") || name.equals("deep_dark")) {
            return "underground";
        } else {
            System.out.println("Unable to find biome category for biome with name: '" + name + "'");
            return "none";
        }
    }

    //?}
    //? if 1.19 {
    /*public static JsonObject generateBiomeInfo(Biome biome) {
    *///?} elif >=1.19.2 {
    public static JsonObject generateBiomeInfo(Registry<Biome> registry, Biome biome) {
    //?}
        JsonObject biomeDesc = new JsonObject();
        //? if <1.15 {
        /*Identifier registryKey = registry.getId(biome);
        String localizationKey = String.format("biome.%s.%s", Objects.requireNonNull(registryKey).getNamespace(), registryKey.getPath());

        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", registryKey.getPath());

        biomeDesc.addProperty("category", biome.getCategory().getName());
        *///?} elif 1.15 {
        /*Identifier registryKey = registry.getId(biome);
        String localizationKey = String.format("biome.%s.%s", Objects.requireNonNull(registryKey).getNamespace(), registryKey.getPath());
        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", registryKey.getPath());

        biomeDesc.addProperty("category", biome.getCategory().getName());
        *///?} elif >=1.16 <1.19-alpha.19 {
        /*Identifier registryKey = registry.getKey(biome).orElseThrow().getValue();
        String localizationKey = String.format("biome.%s.%s", registryKey.getNamespace(), registryKey.getPath());

        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", registryKey.getPath());

        biomeDesc.addProperty("category", biome.getCategory().getName());
        *///?} elif 1.19-alpha.19 {
        /*RegistryKey<Biome> registryKey = registry.getKey(biome).orElseThrow();
        Identifier identifier = registryKey.getValue();
        String localizationKey = String.format("biome.%s.%s", identifier.getNamespace(), identifier.getPath());

        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", identifier.getPath());

        //FIXME: this...
        biomeDesc.addProperty("category", "");
        *///?} elif 1.19 {
        /*RegistryKey<Biome> registryKey = BuiltinRegistries.BIOME.getKey(biome).orElseThrow();
        Identifier identifier = registryKey.getValue();
        String localizationKey = String.format("biome.%s.%s", identifier.getNamespace(), identifier.getPath());
        String name = identifier.getPath();
        biomeDesc.addProperty("id", BuiltinRegistries.BIOME.getRawId(biome));
        biomeDesc.addProperty("name", name);
        String dimension = guessBiomeDimensionFromCategory(registryKey);
        biomeDesc.addProperty("category", guessCategoryBasedOnName(name, dimension));
        *///?} elif 1.19.2 {
        /*RegistryKey<Biome> registryKey = registry.getKey(biome).orElseThrow();
        Identifier identifier = registryKey.getValue();
        String localizationKey = String.format("biome.%s.%s", identifier.getNamespace(), identifier.getPath());
        String name = identifier.getPath();
        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", name);
        String dimension = guessBiomeDimensionFromCategory(registryKey);
        biomeDesc.addProperty("category", guessCategoryBasedOnName(name, dimension));
        *///?} else {
        Identifier registryKey = registry.getKey(biome).orElseThrow().getValue();
        String localizationKey = String.format("biome.%s.%s", registryKey.getNamespace(), registryKey.getPath());
        String name = registryKey.getPath();
        biomeDesc.addProperty("id", registry.getRawId(biome));
        biomeDesc.addProperty("name", name);
        String dimension = guessBiomeDimensionFromCategory(biome);
        biomeDesc.addProperty("category", guessCategoryBasedOnName(name, dimension));
        //?}
        biomeDesc.addProperty("temperature", biome.getTemperature());
        //? if <1.18 {
        /*biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());
        biomeDesc.addProperty("depth", biome.getDepth());
        biomeDesc.addProperty("dimension", guessBiomeDimensionFromCategory(biome));
        *///?} elif 1.18 {
        /*biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());
        //biomeDesc.addProperty("depth", biome.getDepth()); - Doesn't exist anymore in minecraft source
        biomeDesc.addProperty("dimension", guessBiomeDimensionFromCategory(biome));
        *///?} elif 1.19-alpha.19 {
        /*biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());
        //biomeDesc.addProperty("depth", biome.getDepth()); - Doesn't exist anymore in minecraft source
        biomeDesc.addProperty("dimension", guessBiomeDimensionFromCategory(registryKey));
        *///?} elif >=1.19 <1.20 {
        /*biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());
        //biomeDesc.addProperty("depth", biome.getDepth()); - Doesn't exist anymore in minecraft source
        biomeDesc.addProperty("dimension", dimension);
        *///?} else {
        //biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());// - removed in 1.19.4
        biomeDesc.addProperty("has_precipitation", biome.hasPrecipitation());
        //biomeDesc.addProperty("depth", biome.getDepth()); - Doesn't exist anymore in minecraft source
        biomeDesc.addProperty("dimension", dimension);
        //?}
        biomeDesc.addProperty("displayName", DGU.translateText(localizationKey));
        //? if <1.15 {
        /*biomeDesc.addProperty("color", biome.getSkyColor(biome.getTemperature()));
        biomeDesc.addProperty("rainfall", biome.getRainfall());
        *///?} elif >=1.15 <1.17 {
        /*biomeDesc.addProperty("color", biome.getSkyColor());
        biomeDesc.addProperty("rainfall", biome.getRainfall());
        *///?} elif >=1.17 <1.20 {
        /*biomeDesc.addProperty("color", biome.getSkyColor());
        biomeDesc.addProperty("rainfall", biome.getDownfall());
        *///?} else {
        biomeDesc.addProperty("color", biome.getSkyColor());
        //biomeDesc.addProperty("rainfall", biome.getDownfall());// - removed in 1.19.4
        //?}

        return biomeDesc;
    }

    @Override
    public String getDataName() {
        return "biomes";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray biomesArray = new JsonArray();
        //? if <1.17 {
        /*Registry<Biome> biomeRegistry = Registry.BIOME;

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        *///?} elif >=1.17 <1.19-alpha.19 {
        /*DynamicRegistryManager registryManager = DynamicRegistryManager.create();
        Registry<Biome> biomeRegistry = registryManager.get(Registry.BIOME_KEY);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        *///?} elif 1.19-alpha.19 {
        /*Registry<Biome> biomeRegistry = DynamicRegistryManager.BUILTIN.get().get(Registry.BIOME_KEY);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        *///?} elif 1.19 {
        /*BuiltinRegistries.BIOME.stream()
                .map(BiomesDataGenerator::generateBiomeInfo)
        *///?} elif 1.19.2 {
        /*DynamicRegistryManager registryManager = DynamicRegistryManager.BUILTIN.get();
        Registry<Biome> biomeRegistry = registryManager.get(Registry.BIOME_KEY);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        *///?} elif >=1.20 <1.21.3 {
        /*DynamicRegistryManager registryManager = DGU.getWorld().getRegistryManager();
        Registry<Biome> biomeRegistry = registryManager.get(RegistryKeys.BIOME);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        *///?} else {
        DynamicRegistryManager registryManager = DGU.getWorld().getRegistryManager();
        Registry<Biome> biomeRegistry = registryManager.getOrThrow(RegistryKeys.BIOME);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
        //?}
                .forEach(biomesArray::add);
        return biomesArray;
    }
}

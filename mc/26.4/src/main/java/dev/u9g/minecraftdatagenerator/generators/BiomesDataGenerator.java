package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Map;

public class BiomesDataGenerator implements IDataGenerator {
    private record CategoryRule(TagKey<Biome> tag, String category) {}

    // First matching tag wins if a biome belongs to multiple groups.
    private static final List<CategoryRule> CATEGORY_RULES = List.of(
            new CategoryRule(BiomeTags.IS_NETHER, "nether"),
            new CategoryRule(BiomeTags.IS_END, "the_end"),
            new CategoryRule(BiomeTags.IS_CAVE, "underground"),
            new CategoryRule(BiomeTags.IS_OCEAN, "ocean"),
            new CategoryRule(BiomeTags.IS_BEACH, "beach"),
            new CategoryRule(BiomeTags.IS_RIVER, "river"),
            new CategoryRule(BiomeTags.IS_MOUNTAIN, "mountain"),
            new CategoryRule(BiomeTags.IS_BADLANDS, "mesa"),
            new CategoryRule(BiomeTags.IS_HILL, "extreme_hills"),
            new CategoryRule(BiomeTags.IS_TAIGA, "taiga"),
            new CategoryRule(BiomeTags.IS_JUNGLE, "jungle"),
            new CategoryRule(BiomeTags.IS_FOREST, "forest"),
            new CategoryRule(BiomeTags.IS_SAVANNA, "savanna")
    );

    // Preserve minecraft-data categories that differ from vanilla tags or lack a tag.
    private static final Map<ResourceKey<Biome>, String> CATEGORY_OVERRIDES = Map.ofEntries(
            Map.entry(Biomes.PLAINS, "plains"),
            Map.entry(Biomes.SNOWY_PLAINS, "plains"),
            Map.entry(Biomes.SUNFLOWER_PLAINS, "plains"),
            Map.entry(Biomes.SWAMP, "swamp"),
            Map.entry(Biomes.MANGROVE_SWAMP, "swamp"),
            Map.entry(Biomes.DESERT, "desert"),
            Map.entry(Biomes.MUSHROOM_FIELDS, "mushroom"),
            Map.entry(Biomes.ICE_SPIKES, "ice"),
            Map.entry(Biomes.STONY_SHORE, "beach"),
            Map.entry(Biomes.FROZEN_RIVER, "ice"),
            Map.entry(Biomes.FROZEN_PEAKS, "ice"),
            Map.entry(Biomes.CHERRY_GROVE, "forest"),
            Map.entry(Biomes.WINDSWEPT_FOREST, "forest")
    );

    private static String getCategory(Holder<Biome> biome) {
        String override = CATEGORY_OVERRIDES.get(biome.unwrapKey().orElseThrow());
        if (override != null) return override;

        for (var rule : CATEGORY_RULES) {
            if (biome.is(rule.tag())) return rule.category();
        }
        return "none";
    }

    private static String getDimension(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_NETHER)) return "nether";
        if (biome.is(BiomeTags.IS_END)) return "end";
        return "overworld";
    }

    public static JsonObject generateBiomeInfo(Registry<Biome> registry, Biome biome) {
        JsonObject biomeDesc = new JsonObject();
        Identifier registryKey = registry.getKey(biome);
        String localizationKey = registryKey.toLanguageKey("biome");
        String name = registryKey.getPath();
        biomeDesc.addProperty("id", registry.getId(biome));
        biomeDesc.addProperty("name", name);
        var holder = registry.wrapAsHolder(biome);
        biomeDesc.addProperty("category", getCategory(holder));
        biomeDesc.addProperty("temperature", biome.getBaseTemperature());
        //biomeDesc.addProperty("precipitation", biome.getPrecipitation().getName());// - removed in 1.19.4
        biomeDesc.addProperty("has_precipitation", biome.hasPrecipitation());
        //biomeDesc.addProperty("depth", biome.getDepth()); - Doesn't exist anymore in minecraft source
        biomeDesc.addProperty("dimension", getDimension(holder));
        biomeDesc.addProperty("displayName", DGU.translateText(localizationKey));
        // In 1.21.11, sky color moved to EnvironmentAttributes
        // In 26.3, RGB color attributes are stored as Vector3fc instead of packed ints
        EnvironmentAttributeMap.Entry<Vector3fc, ?> skyColorEntry = biome.getAttributes().get(EnvironmentAttributes.SKY_COLOR);
        int skyColor = 0;
        if (skyColorEntry != null && skyColorEntry.argument() instanceof Vector3fc skyColorVec) {
            // convert to RGB
            skyColor = ARGB.colorFromVector3f(skyColorVec) & 0xFFFFFF;
        }
        biomeDesc.addProperty("color", skyColor);
        //biomeDesc.addProperty("rainfall", biome.getDownfall());// - removed in 1.19.4

        return biomeDesc;
    }

    @Override
    public String getDataName() {
        return "biomes";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray biomesArray = new JsonArray();
        RegistryAccess registryManager = DGU.getWorld().registryAccess();
        Registry<Biome> biomeRegistry = registryManager.lookupOrThrow(Registries.BIOME);

        biomeRegistry.stream()
                .map(biome -> generateBiomeInfo(biomeRegistry, biome))
                .forEach(biomesArray::add);
        return biomesArray;
    }
}

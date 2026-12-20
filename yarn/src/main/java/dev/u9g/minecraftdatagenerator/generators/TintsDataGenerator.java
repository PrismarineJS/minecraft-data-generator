package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.15 {
/*import dev.u9g.minecraftdatagenerator.util.DGU;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
*///?} elif 1.15 {
/*import dev.u9g.minecraftdatagenerator.util.EmptyRenderBlockView;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
*///?} elif 1.16 {
/*import dev.u9g.minecraftdatagenerator.mixin.BiomeEffectsAccessor;
import dev.u9g.minecraftdatagenerator.util.EmptyRenderBlockView;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
*///?} elif >=1.17 <1.19 {
/*import dev.u9g.minecraftdatagenerator.util.EmptyRenderBlockView;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
*///?} elif >=1.19 <1.20 {
/*import dev.u9g.minecraftdatagenerator.util.EmptyRenderBlockView;
*///?} else {
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.EmptyRenderBlockView;
//?}
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.client.color.block.BlockColors;
//? if <1.17 {
/*import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
*///?} elif >=1.17 <1.20 {
/*import net.minecraft.client.color.world.FoliageColors;
*///?} elif >=1.20 <1.21 {
/*import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
*///?} else {
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
//? if <1.17 {
/*import net.minecraft.util.math.MathHelper;
*///?} elif >=1.17 <1.20 {
/*import net.minecraft.util.registry.DynamicRegistryManager;
*///?}
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}
//? if >=1.21.3 {
import net.minecraft.util.math.ColorHelper;
//?}
import net.minecraft.world.biome.Biome;
//? if >=1.21 {
import net.minecraft.world.biome.FoliageColors;
//?}

import java.util.*;

public class TintsDataGenerator implements IDataGenerator {
    public static BiomeTintColors generateBiomeTintColors(Registry<Biome> biomeRegistry) {
        BiomeTintColors colors = new BiomeTintColors();

        biomeRegistry.forEach(biome -> {
            //? if <1.16 {
            /*double d = MathHelper.clamp(biome.getTemperature(), 0.0f, 1.0f);
            double e = MathHelper.clamp(biome.getRainfall(), 0.0f, 1.0f);

            int biomeGrassColor = GrassColors.getColor(d, e);
            int biomeFoliageColor = FoliageColors.getColor(d, e);
            int biomeWaterColor = biome.getWaterColor();
            *///?} elif 1.16 {
            /*double d = MathHelper.clamp(biome.getTemperature(), 0.0f, 1.0f);
            double e = MathHelper.clamp(biome.getRainfall(), 0.0f, 1.0f);

            int biomeGrassColor = GrassColors.getColor(d, e);
            int biomeFoliageColor = FoliageColors.getColor(d, e);
            int biomeWaterColor = ((BiomeEffectsAccessor) biome.getEffects()).waterColor();
            *///?} else {
            int biomeGrassColor = biome.getGrassColorAt(0.0, 0.0);
            int biomeFoliageColor = biome.getFoliageColor();
            int biomeWaterColor = biome.getWaterColor();
            //?}

            colors.grassColoursMap.computeIfAbsent(biomeGrassColor, k -> new ArrayList<>()).add(biome);
            colors.foliageColoursMap.computeIfAbsent(biomeFoliageColor, k -> new ArrayList<>()).add(biome);
            colors.waterColourMap.computeIfAbsent(biomeWaterColor, k -> new ArrayList<>()).add(biome);
        });
        return colors;
    }

    public static Map<Integer, Integer> generateRedstoneTintColors() {
        Map<Integer, Integer> resultColors = new LinkedHashMap<>();

        for (int redstoneLevel : RedstoneWireBlock.POWER.getValues()) {
            //? if <1.21.3 {
            /*int color = RedstoneWireBlock.getWireColor(redstoneLevel);
            *///?} else {
            // Remove the unintended alpha channel from the redstone tint color
            int color = removeAlphaChannel(RedstoneWireBlock.getWireColor(redstoneLevel));
            //?}
            resultColors.put(redstoneLevel, color);
        }
        return resultColors;
    }

    //? if >=1.21.3 {
    private static int removeAlphaChannel(int color) {
        float r = (float) (color >> 16 & 0xFF) / 255;
        float g = (float) (color >> 8 & 0xFF) / 255;
        float b = (float) (color & 0xFF) / 255;
        return ColorHelper.fromFloats(0, r, g, b);
    }

    //?}
    private static int getBlockColor(Block block) {
        //? if <1.15 {
        /*return BlockColors.create().getColor(block.getDefaultState(), DGU.getWorld(), BlockPos.ORIGIN);
        *///?} else {
        return BlockColors.create().getColor(block.getDefaultState(), EmptyRenderBlockView.INSTANCE, BlockPos.ORIGIN, 0xFFFFFF);
        //?}
    }

    public static Map<Block, Integer> generateConstantTintColors() {
        Map<Block, Integer> resultColors = new LinkedHashMap<>();

        resultColors.put(Blocks.BIRCH_LEAVES, FoliageColors.getBirchColor());
        resultColors.put(Blocks.SPRUCE_LEAVES, FoliageColors.getSpruceColor());

        resultColors.put(Blocks.LILY_PAD, getBlockColor(Blocks.LILY_PAD));
        resultColors.put(Blocks.ATTACHED_MELON_STEM, getBlockColor(Blocks.ATTACHED_MELON_STEM));
        resultColors.put(Blocks.ATTACHED_PUMPKIN_STEM, getBlockColor(Blocks.ATTACHED_PUMPKIN_STEM));

        //not really constant, depend on the block age, but kinda have to be handled since textures are literally white without them
        resultColors.put(Blocks.MELON_STEM, getBlockColor(Blocks.MELON_STEM));
        resultColors.put(Blocks.PUMPKIN_STEM, getBlockColor(Blocks.PUMPKIN_STEM));

        return resultColors;
    }

    private static JsonObject encodeBiomeColorMap(Registry<Biome> biomeRegistry, Map<Integer, List<Biome>> colorsMap) {
        JsonArray resultColorsArray = new JsonArray();
        for (var entry : colorsMap.entrySet()) {
            JsonObject entryObject = new JsonObject();

            JsonArray keysArray = new JsonArray();
            for (Biome biome : entry.getValue()) {
                //? if <1.16 {
                /*Identifier registryKey = biomeRegistry.getId(biome);
                keysArray.add(Objects.requireNonNull(registryKey).getPath());
                *///?} else {
                Identifier registryKey = biomeRegistry.getKey(biome).orElseThrow().getValue();
                keysArray.add(registryKey.getPath());
                //?}
            }

            entryObject.add("keys", keysArray);
            entryObject.addProperty("color", entry.getKey());
            resultColorsArray.add(entryObject);
        }

        JsonObject resultObject = new JsonObject();
        resultObject.add("data", resultColorsArray);
        return resultObject;
    }

    private static JsonObject encodeRedstoneColorMap(Map<Integer, Integer> colorsMap) {
        JsonArray resultColorsArray = new JsonArray();
        for (var entry : colorsMap.entrySet()) {
            JsonObject entryObject = new JsonObject();

            JsonArray keysArray = new JsonArray();
            keysArray.add(entry.getKey());

            entryObject.add("keys", keysArray);
            entryObject.addProperty("color", entry.getValue());
            resultColorsArray.add(entryObject);
        }

        JsonObject resultObject = new JsonObject();
        resultObject.add("data", resultColorsArray);
        return resultObject;
    }

    private static JsonObject encodeBlocksColorMap(Registry<Block> blockRegistry, Map<Block, Integer> colorsMap) {
        JsonArray resultColorsArray = new JsonArray();
        for (var entry : colorsMap.entrySet()) {
            JsonObject entryObject = new JsonObject();

            JsonArray keysArray = new JsonArray();
            //? if <1.16 {
            /*Identifier registryKey = blockRegistry.getId(entry.getKey());
            keysArray.add(Objects.requireNonNull(registryKey).getPath());
            *///?} else {
            Identifier registryKey = blockRegistry.getKey(entry.getKey()).orElseThrow().getValue();
            keysArray.add(registryKey.getPath());
            //?}

            entryObject.add("keys", keysArray);
            entryObject.addProperty("color", entry.getValue());
            resultColorsArray.add(entryObject);
        }

        JsonObject resultObject = new JsonObject();
        resultObject.add("data", resultColorsArray);
        return resultObject;
    }

    @Override
    public String getDataName() {
        return "tints";
    }

    @Override
    public JsonObject generateDataJson() {
//? if <1.17 {
/*//        DynamicRegistryManager registryManager = DynamicRegistryManager.create();
        Registry<Biome> biomeRegistry = Registry.BIOME;
        Registry<Block> blockRegistry = Registry.BLOCK;
*///?} elif >=1.17 <1.19-alpha.19 {
/*DynamicRegistryManager registryManager = DynamicRegistryManager.create();
        Registry<Biome> biomeRegistry = registryManager.get(Registry.BIOME_KEY);
        Registry<Block> blockRegistry = registryManager.get(Registry.BLOCK_KEY);
*///?} elif >=1.19-alpha.19 <1.20 {
/*DynamicRegistryManager registryManager = DynamicRegistryManager.BUILTIN.get();
        Registry<Biome> biomeRegistry = registryManager.get(Registry.BIOME_KEY);
        Registry<Block> blockRegistry = registryManager.get(Registry.BLOCK_KEY);
*///?} elif >=1.20 <1.21.3 {
/*DynamicRegistryManager registryManager = DGU.getWorld().getRegistryManager();
        Registry<Biome> biomeRegistry = registryManager.get(RegistryKeys.BIOME);
        Registry<Block> blockRegistry = registryManager.get(RegistryKeys.BLOCK);
*///?} else {
        DynamicRegistryManager registryManager = DGU.getWorld().getRegistryManager();
        Registry<Biome> biomeRegistry = registryManager.getOrThrow(RegistryKeys.BIOME);
        Registry<Block> blockRegistry = registryManager.getOrThrow(RegistryKeys.BLOCK);
//?}

        BiomeTintColors biomeTintColors = generateBiomeTintColors(biomeRegistry);
        Map<Integer, Integer> redstoneColors = generateRedstoneTintColors();
        //? if <1.19 {
        /*Map<Block, Integer> constantTintColors = Collections.emptyMap();

        EnvType currentEnvironment = FabricLoader.getInstance().getEnvironmentType();
        if (currentEnvironment == EnvType.CLIENT) {
            constantTintColors = generateConstantTintColors();
        }
        *///?} else {
        Map<Block, Integer> constantTintColors = generateConstantTintColors();
        //?}

        JsonObject resultObject = new JsonObject();

        resultObject.add("grass", encodeBiomeColorMap(biomeRegistry, biomeTintColors.grassColoursMap));
        resultObject.add("foliage", encodeBiomeColorMap(biomeRegistry, biomeTintColors.foliageColoursMap));
        resultObject.add("water", encodeBiomeColorMap(biomeRegistry, biomeTintColors.waterColourMap));

        resultObject.add("redstone", encodeRedstoneColorMap(redstoneColors));
        resultObject.add("constant", encodeBlocksColorMap(blockRegistry, constantTintColors));

        return resultObject;
    }

    public static class BiomeTintColors {
        final Map<Integer, List<Biome>> grassColoursMap = new LinkedHashMap<>();
        final Map<Integer, List<Biome>> foliageColoursMap = new LinkedHashMap<>();
        final Map<Integer, List<Biome>> waterColourMap = new LinkedHashMap<>();
    }
}

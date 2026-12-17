package dev.u9g.minecraftdatagenerator.generators;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class MaterialsDataGenerator implements IDataGenerator {

    private static final List<ImmutableList<String>> COMPOSITE_MATERIALS = ImmutableList.<ImmutableList<String>>builder()
            .add(ImmutableList.of("plant", makeMaterialNameForTag(BlockTags.MINEABLE_WITH_AXE)))
            .add(ImmutableList.of("gourd", makeMaterialNameForTag(BlockTags.MINEABLE_WITH_AXE)))
            .add(ImmutableList.of("plant", makeMaterialNameForTag(BlockTags.MINEABLE_WITH_HOE)))
            .add(ImmutableList.of(makeMaterialNameForTag(BlockTags.SWORD_INSTANTLY_MINES), makeMaterialNameForTag(BlockTags.MINEABLE_WITH_AXE)))
            .add(ImmutableList.of(makeMaterialNameForTag(BlockTags.LEAVES), makeMaterialNameForTag(BlockTags.MINEABLE_WITH_HOE)))
            .add(ImmutableList.of(makeMaterialNameForTag(BlockTags.LEAVES), makeMaterialNameForTag(BlockTags.MINEABLE_WITH_AXE), makeMaterialNameForTag(BlockTags.MINEABLE_WITH_HOE)))
            .add(ImmutableList.of("vine_or_glow_lichen", "plant", makeMaterialNameForTag(BlockTags.MINEABLE_WITH_AXE)
            )).build();

    private static void forEachTool(BiConsumer<Item, Tool> consumer) {
        BuiltInRegistries.ITEM.forEach(item -> {
            var tool = item.components().get(DataComponents.TOOL);
            if (tool != null) consumer.accept(item, tool);
        });
    }

    static Map<Item, Tool> getTools() {
        // Preserve registry order when choosing the first suitable tool for loot generation.
        Map<Item, Tool> tools = new LinkedHashMap<>();
        forEachTool(tools::put);
        return tools;
    }

    private static String makeMaterialNameForTag(TagKey<Block> tag) {
        return tag.location().getPath();
    }

    private static void createCompositeMaterialInfo(List<MaterialInfo> allMaterials, List<String> combinedMaterials) {
        String compositeMaterialName = String.join(";", combinedMaterials);

        List<MaterialInfo> mappedMaterials = combinedMaterials.stream()
                .map(otherName -> allMaterials.stream()
                        .filter(other -> other.name().equals(otherName))
                        .findFirst().orElseThrow(() -> new RuntimeException("Material not found with name " + otherName)))
                .collect(Collectors.toList());

        Predicate<BlockState> compositePredicate = blockState ->
                mappedMaterials.stream().allMatch(it -> it.predicate().test(blockState));

        allMaterials.addFirst(new MaterialInfo(compositeMaterialName, compositePredicate));
    }

    public static List<MaterialInfo> getGlobalMaterialInfo() {
        ArrayList<MaterialInfo> resultList = new ArrayList<>();

        resultList.add(new MaterialInfo("vine_or_glow_lichen", blockState -> blockState.is(Blocks.VINE) || blockState.is(Blocks.GLOW_LICHEN)));
        resultList.add(new MaterialInfo("coweb", blockState -> blockState.is(Blocks.COBWEB)));

        resultList.add(new MaterialInfo("leaves", blockState -> blockState.is(BlockTags.LEAVES)));
        resultList.add(new MaterialInfo("wool", blockState -> blockState.is(BlockTags.WOOL)));

        // Block Materials were removed in 1.20 in favor of block tags
        resultList.add(new MaterialInfo("gourd", blockState -> blockState.is(Blocks.MELON) || blockState.is(Blocks.PUMPKIN) || blockState.is(Blocks.JACK_O_LANTERN)));
        // 'sword_efficient' tag is for all plants, and includes everything from the old PLANT and REPLACEABLE_PLANT materials (see https://minecraft.fandom.com/wiki/Tag#Blocks)
        resultList.add(new MaterialInfo("plant", blockState -> blockState.is(BlockTags.SWORD_EFFICIENT)));

        HashSet<String> uniqueMaterialNames = new HashSet<>();

        forEachTool((item, tool) -> {
            for (var rule : tool.rules()) {
                // Drop restrictions alone do not define a mining speed.
                if (rule.speed().isEmpty()) continue;
                var blocks = rule.blocks();
                blocks.unwrapKey().ifPresent(tag -> {
                    String materialName = makeMaterialNameForTag(tag);
                    if (uniqueMaterialNames.add(materialName)) {
                        resultList.add(new MaterialInfo(materialName, blockState -> blockState.is(blocks)));
                    }
                });
            }
        });

        COMPOSITE_MATERIALS.forEach(values -> createCompositeMaterialInfo(resultList, values));
        return resultList;
    }

    @Override
    public String getDataName() {
        return "materials";
    }

    private static Map<String, Map<Item, Float>> getMiningSpeeds() {
        var materials = getGlobalMaterialInfo();
        Map<String, Map<Item, Float>> speeds = new LinkedHashMap<>();
        var tools = getTools();

        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            String material = materialFor(state, materials);
            Map<Item, Float> blockSpeeds = new LinkedHashMap<>();
            tools.forEach((item, tool) -> {
                float speed = tool.getMiningSpeed(state);
                if (speed != 1.0f) blockSpeeds.put(item, speed);
            });

            var previous = speeds.putIfAbsent(material, blockSpeeds);
            if (previous != null && !previous.equals(blockSpeeds)) {
                throw new IllegalStateException("Inconsistent mining speeds for " + block + " in material " + material);
            }
        }
        return speeds;
    }

    // Keep legacy names that no block uses directly, including parts of composite materials.
    private static void addUnusedMaterials(Map<String, Map<Item, Float>> speeds) {
        Map<String, Map<Item, Float>> tags = new LinkedHashMap<>();
        forEachTool((item, tool) -> {
            for (var rule : tool.rules()) {
                rule.blocks().unwrapKey().ifPresent(tag -> {
                    var values = tags.computeIfAbsent(makeMaterialNameForTag(tag), k -> new LinkedHashMap<>());
                    rule.speed().ifPresent(speed -> values.put(item, speed));
                });
            }
        });
        tags.forEach(speeds::putIfAbsent);

        var plants = tags.get(makeMaterialNameForTag(BlockTags.SWORD_EFFICIENT));
        speeds.putIfAbsent("plant", plants);
        speeds.putIfAbsent("gourd", plants);
        speeds.putIfAbsent("vine_or_glow_lichen", tags.get(makeMaterialNameForTag(BlockTags.SHEARS_MINOR_BREAKING_SPEED)));
        var leaves = new LinkedHashMap<>(tags.get(makeMaterialNameForTag(BlockTags.SHEARS_EXTREME_BREAKING_SPEED)));
        leaves.putAll(plants);
        speeds.putIfAbsent("leaves", leaves);

        for (var parts : COMPOSITE_MATERIALS) {
            speeds.computeIfAbsent(String.join(";", parts), key -> {
                Map<Item, Float> combined = new LinkedHashMap<>();
                for (String part : parts) combined.putAll(speeds.get(part));
                return combined;
            });
        }
    }

    @Override
    public JsonElement generateDataJson() {
        var materialMiningSpeeds = getMiningSpeeds();
        addUnusedMaterials(materialMiningSpeeds);

        JsonObject resultObject = new JsonObject();

        for (var entry : materialMiningSpeeds.entrySet()) {
            JsonObject toolSpeedsObject = new JsonObject();

            for (var toolEntry : entry.getValue().entrySet()) {
                int rawItemId = Item.getId(toolEntry.getKey());
                toolSpeedsObject.addProperty(Integer.toString(rawItemId), toolEntry.getValue());
            }
            resultObject.add(entry.getKey(), toolSpeedsObject);
        }

        return resultObject;
    }

    // Composite predicates come first so a block is assigned its most specific material.
    static String materialFor(BlockState state, List<MaterialInfo> materials) {
        for (var material : materials) {
            if (material.predicate().test(state)) return material.name();
        }
        return "default";
    }

    public record MaterialInfo(String name, Predicate<BlockState> predicate) {}
}

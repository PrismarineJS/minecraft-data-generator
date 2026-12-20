//? if >=1.17 {
package dev.u9g.minecraftdatagenerator.generators;

import com.google.common.collect.ImmutableList;
//?}
//? if >=1.17 <1.20 {
/*import com.google.common.collect.ImmutableMap;
*///?}
//? if >=1.17 {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
//?}
//? if >=1.17 <1.20 {
/*import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
*///?} elif 1.20 {
/*import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.BambooSaplingBlock;
*///?} elif 1.20.4 {
/*import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.BambooShootBlock;
*///?} elif >=1.20.5 {
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.BambooShootBlock;
//?}
//? if >=1.17 {
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
//?}
//? if >=1.17 <1.20 {
/*import net.minecraft.block.Material;
*///?}
//? if >=1.20.5 {
import net.minecraft.component.DataComponentTypes;
//?}
//? if >=1.20.5 <1.21.3 {
/*import net.minecraft.component.type.ToolComponent;
*///?}
//? if >=1.17 {
import net.minecraft.item.Item;
//?}
//? if >=1.17 <1.20 {
/*import net.minecraft.item.Items;
*///?}
//? if >=1.17 {
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.SwordItem;
//?}
//? if >=1.17 <1.19-alpha.19 {
/*import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.registry.Registry;
*///?} elif >=1.19-alpha.19 <1.20 {
/*import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagKey;
import net.minecraft.util.registry.Registry;
*///?} elif >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
//?}
//? if >=1.17 {

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

//TODO entire idea of linking materials to tool speeds is obsolete and just wrong now,
//TODO but we kinda have to support it to let old code work for computing digging times,
//TODO so for now we will handle materials as "virtual" ones based on which tools can break blocks
public class MaterialsDataGenerator implements IDataGenerator {

    private static final List<ImmutableList<String>> COMPOSITE_MATERIALS = ImmutableList.<ImmutableList<String>>builder()
            .add(ImmutableList.of("plant", makeMaterialNameForTag(BlockTags.AXE_MINEABLE)))
            .add(ImmutableList.of("gourd", makeMaterialNameForTag(BlockTags.AXE_MINEABLE)))
//?}
            //? if >=1.20 {
            .add(ImmutableList.of("sword_instantly_mines", makeMaterialNameForTag(BlockTags.AXE_MINEABLE)))
            //?}
            //? if >=1.20.5 {
            .add(ImmutableList.of("plant", makeMaterialNameForTag(BlockTags.HOE_MINEABLE)))
            //?}
            //? if >=1.17 {
            .add(ImmutableList.of(makeMaterialNameForTag(BlockTags.LEAVES), makeMaterialNameForTag(BlockTags.HOE_MINEABLE)))
            .add(ImmutableList.of(makeMaterialNameForTag(BlockTags.LEAVES), makeMaterialNameForTag(BlockTags.AXE_MINEABLE), makeMaterialNameForTag(BlockTags.HOE_MINEABLE)))
            .add(ImmutableList.of("vine_or_glow_lichen", "plant", makeMaterialNameForTag(BlockTags.AXE_MINEABLE)
            )).build();

            //?}
    //? if >=1.17 <1.19-alpha.19 {
    /*private static String makeMaterialNameForTag(Tag<Block> tag) {
        Tag.Identified<Block> identifiedTag = (Tag.Identified<Block>) tag;
        return identifiedTag.getId().getPath();
    *///?} elif >=1.19-alpha.19 {
    private static String makeMaterialNameForTag(TagKey<Block> tag) {
        return tag.id().getPath();
    //?}
    //? if >=1.17 {
    }

    private static void createCompositeMaterialInfo(List<MaterialInfo> allMaterials, List<String> combinedMaterials) {
        String compositeMaterialName = String.join(";", combinedMaterials);

        List<MaterialInfo> mappedMaterials = combinedMaterials.stream()
                .map(otherName -> allMaterials.stream()
                        .filter(other -> other.getMaterialName().equals(otherName))
                        .findFirst().orElseThrow(() -> new RuntimeException("Material not found with name " + otherName)))
                .collect(Collectors.toList());

        Predicate<BlockState> compositePredicate = blockState ->
                mappedMaterials.stream().allMatch(it -> it.getPredicate().test(blockState));

        MaterialInfo materialInfo = new MaterialInfo(compositeMaterialName, compositePredicate).includes(mappedMaterials);
        allMaterials.addFirst(materialInfo);
    }

    //?}
    //? if >=1.17 <1.20 {
    /*private static void createCompositeMaterial(Map<String, Map<Item, Float>> allMaterials, List<String> combinedMaterials) {
        String compositeMaterialName = String.join(";", combinedMaterials);

        Map<Item, Float> resultingToolSpeeds = new LinkedHashMap<>();
        combinedMaterials.stream()
                .map(allMaterials::get)
    *///?}
                //? if 1.17 {
                /*.forEach(resultingToolSpeeds::putAll);
                *///?} elif 1.18 {
                /*.forEach(v -> {
                    System.out.println(v);
                    resultingToolSpeeds.putAll(v);
                });
                *///?} elif >=1.19-alpha.19 <1.20 {
                /*.forEach(resultingToolSpeeds::putAll);
                *///?}
    //? if >=1.17 <1.20 {
    /*allMaterials.put(compositeMaterialName, resultingToolSpeeds);
    }

    *///?}
    //? if >=1.17 {
    public static List<MaterialInfo> getGlobalMaterialInfo() {
        ArrayList<MaterialInfo> resultList = new ArrayList<>();

        resultList.add(new MaterialInfo("vine_or_glow_lichen", blockState -> blockState.isOf(Blocks.VINE) || blockState.isOf(Blocks.GLOW_LICHEN)));
        resultList.add(new MaterialInfo("coweb", blockState -> blockState.isOf(Blocks.COBWEB)));

        resultList.add(new MaterialInfo("leaves", blockState -> blockState.isIn(BlockTags.LEAVES)));
        resultList.add(new MaterialInfo("wool", blockState -> blockState.isIn(BlockTags.WOOL)));

    //?}
        //? if >=1.17 <1.20 {
        /*resultList.add(new MaterialInfo("gourd", blockState -> blockState.getMaterial() == Material.GOURD));
        resultList.add(new MaterialInfo("plant", blockState -> blockState.getMaterial() == Material.PLANT || blockState.getMaterial() == Material.REPLACEABLE_PLANT));
        *///?} elif >=1.20 {
        // Block Materials were removed in 1.20 in favor of block tags
        resultList.add(new MaterialInfo("gourd", blockState -> blockState.isOf(Blocks.MELON) || blockState.isOf(Blocks.PUMPKIN) || blockState.isOf(Blocks.JACK_O_LANTERN)));
        // 'sword_efficient' tag is for all plants, and includes everything from the old PLANT and REPLACEABLE_PLANT materials (see https://minecraft.fandom.com/wiki/Tag#Blocks)
        resultList.add(new MaterialInfo("plant", blockState -> blockState.isIn(BlockTags.SWORD_EFFICIENT)));
        // Bamboo, which a sword breaks at once; named after the block tag that does this from 1.21.5
        resultList.add(new MaterialInfo("sword_instantly_mines", blockState -> blockState.isOf(Blocks.BAMBOO) || blockState.isOf(Blocks.BAMBOO_SAPLING)));
        //?}
        //? if >=1.17 {

        HashSet<String> uniqueMaterialNames = new HashSet<>();

        //?}
        //? if >=1.17 <1.20 {
        /*Registry<Item> itemRegistry = Registry.ITEM;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        *///?} elif >=1.21.3 {
        Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM);
        //?}
        //? if >=1.17 {
        itemRegistry.forEach(item -> {
            if (item instanceof MiningToolItem toolItem) {
        //?}
                //? if >=1.17 <1.19-alpha.19 {
                /*Tag<Block> effectiveBlocks = ((MiningToolItemAccessor) toolItem).getEffectiveBlocks();
                *///?} elif >=1.19-alpha.19 <1.20.5 {
                /*TagKey<Block> effectiveBlocks = ((MiningToolItemAccessor) toolItem).getEffectiveBlocks();
                *///?}
                //? if >=1.17 <1.20.5 {
                /*String materialName = makeMaterialNameForTag(effectiveBlocks);

                if (!uniqueMaterialNames.contains(materialName)) {
                    uniqueMaterialNames.add(materialName);
                    resultList.add(new MaterialInfo(materialName, blockState -> blockState.isIn(effectiveBlocks)));
                }
                *///?}
                //? if >=1.20.5 {
                item.getComponents().get(DataComponentTypes.TOOL).rules()
                //?}
                        //? if >=1.20.5 <1.21.3 {
                        /*.stream().map(ToolComponent.Rule::blocks)
                        *///?} elif >=1.21.3 {
                        .stream().map(rule -> rule.blocks())
                        //?}
                        //? if >=1.20.5 {
                        .forEach(blocks -> {
                            Optional<TagKey<Block>> tagKey = blocks.getTagKey();
                            if (tagKey.isPresent()) {
                                String materialName = makeMaterialNameForTag((tagKey.get()));

                                if (!uniqueMaterialNames.contains(materialName)) {
                                    uniqueMaterialNames.add(materialName);
                                    resultList.add(new MaterialInfo(materialName, blockState -> blockState.isIn(blocks)));
                                }
                            }
                        });
                        //?}
    //? if >=1.17 {
            }
        });

        COMPOSITE_MATERIALS.forEach(values -> createCompositeMaterialInfo(resultList, values));
        return resultList;
    }

    @Override
    public String getDataName() {
        return "materials";
    }

    //?}
    //? if >=1.20 {
    private static Map<Block, String> blockMaterials;
    private static Map<String, Map<Item, Float>> materialSpeeds;

    // The speed of every item on a block, as the game gives it, leaving out speeds of 1.
    private static Map<Item, Float> measureToolSpeeds(Registry<Item> itemRegistry, BlockState state) {
        Map<Item, Float> speeds = new LinkedHashMap<>();
        for (Item item : itemRegistry) {
            float speed = item.getDefaultStack().getMiningSpeedMultiplier(state);
            // Swords break bamboo and its sapling instantly through 1.21.4.
    //?}
            //? if 1.20 {
            /*if (item instanceof SwordItem && (state.getBlock() instanceof BambooBlock || state.getBlock() instanceof BambooSaplingBlock)) {
            *///?} elif >=1.20.4 {
            if (item instanceof SwordItem && (state.getBlock() instanceof BambooBlock || state.getBlock() instanceof BambooShootBlock)) {
            //?}
    //? if >=1.20 {
                speed = Float.MAX_VALUE;
            }
            if (speed != 1.0f) {
                speeds.put(item, speed);
            }
        }
        return speeds;
    }

    // The material blocks.json names for a block.
    public static String getBlockMaterial(Block block) {
        assignMaterials();
        return blockMaterials.get(block);
    }

    // Tool speeds are read from the game on every block. A block keeps the material its tags give it while
    // all blocks of that material have the same speeds. Where they differ, the blocks that match more than
    // the material covers (a block in two tool tags with no composite for them) get a material named after
    // everything they match.
    private static void assignMaterials() {
        if (blockMaterials != null) {
            return;
        }
    //?}
        //? if >=1.20 <1.21.3 {
        /*Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        Registry<Block> blockRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.BLOCK);
        *///?} elif >=1.21.3 {
        Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM);
        Registry<Block> blockRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.BLOCK);
        //?}
    //? if >=1.20 {
        List<MaterialInfo> materials = getGlobalMaterialInfo();

        Map<String, List<Block>> blocksByMaterial = new LinkedHashMap<>();
        Map<Block, Map<Item, Float>> speedsByBlock = new HashMap<>();
        Map<Block, String> fullNames = new HashMap<>();
        for (Block block : blockRegistry) {
            BlockState state = block.getDefaultState();
            blocksByMaterial.computeIfAbsent(BlocksDataGenerator.findMatchingBlockMaterial(state, materials), k -> new ArrayList<>()).add(block);
            speedsByBlock.put(block, measureToolSpeeds(itemRegistry, state));
            List<String> matching = materials.stream()
                    .filter(m -> !m.getMaterialName().contains(";") && !m.getMaterialName().startsWith("incorrect_for_"))
                    .filter(m -> m.getPredicate().test(state))
                    .map(MaterialInfo::getMaterialName)
                    .collect(Collectors.toList());
            fullNames.put(block, matching.isEmpty() ? "default" : String.join(";", matching));
        }

        Map<Block, String> assigned = new LinkedHashMap<>();
        Map<String, Map<Item, Float>> speeds = new LinkedHashMap<>();
        speeds.put("default", new LinkedHashMap<>());
        for (var entry : blocksByMaterial.entrySet()) {
            String material = entry.getKey();
            Set<String> covered = new HashSet<>(Arrays.asList(material.split(";")));
            Map<Map<Item, Float>, List<Block>> groups = new LinkedHashMap<>();
            for (Block block : entry.getValue()) {
                groups.computeIfAbsent(speedsByBlock.get(block), k -> new ArrayList<>()).add(block);
            }
            for (var group : groups.entrySet()) {
                String name = material;
                Block first = group.getValue().get(0);
                boolean keepsName = group.getValue().stream()
                        .anyMatch(block -> covered.equals(new HashSet<>(Arrays.asList(fullNames.get(block).split(";")))));
                if (groups.size() > 1 && !keepsName) {
                    name = fullNames.get(first);
                }
                Map<Item, Float> known = speeds.putIfAbsent(name, group.getKey());
                if (known != null && !known.equals(group.getKey())) {
                    throw new IllegalStateException("Material " + name + " has other tool speeds on " + first + " than on other blocks of it");
                }
                for (Block block : group.getValue()) {
                    assigned.put(block, name);
                }
            }
        }
        materialSpeeds = speeds;
        blockMaterials = assigned;
    }

    //?}
    //? if >=1.17 {
    @Override
    public JsonElement generateDataJson() {
    //?}
        //? if >=1.17 <1.20 {
        /*Registry<Item> itemRegistry = Registry.ITEM;

        Map<String, Map<Item, Float>> materialMiningSpeeds = new LinkedHashMap<>();
        materialMiningSpeeds.put("default", ImmutableMap.of());

        //Special materials used for shears and swords special mining speed logic
        Map<Item, Float> leavesMaterialSpeeds = new LinkedHashMap<>();
        Map<Item, Float> cowebMaterialSpeeds = new LinkedHashMap<>();
        Map<Item, Float> plantMaterialSpeeds = new LinkedHashMap<>();
        Map<Item, Float> gourdMaterialSpeeds = new LinkedHashMap<>();

        materialMiningSpeeds.put(makeMaterialNameForTag(BlockTags.LEAVES), leavesMaterialSpeeds);
        materialMiningSpeeds.put("coweb", cowebMaterialSpeeds);
        materialMiningSpeeds.put("plant", plantMaterialSpeeds);
        materialMiningSpeeds.put("gourd", gourdMaterialSpeeds);

        //Shears need special handling because they do not follow normal rules like tools
        leavesMaterialSpeeds.put(Items.SHEARS, 15.0f);
        cowebMaterialSpeeds.put(Items.SHEARS, 15.0f);
        materialMiningSpeeds.put("vine_or_glow_lichen", ImmutableMap.of(Items.SHEARS, 2.0f));
        materialMiningSpeeds.put("wool", ImmutableMap.of(Items.SHEARS, 5.0f));

        itemRegistry.forEach(item -> {
            //Tools are handled rather easily and do not require anything else
            if (item instanceof MiningToolItem toolItem) {
        *///?}
                //? if >=1.17 <1.19-alpha.19 {
                /*Tag<Block> effectiveBlocks = ((MiningToolItemAccessor) toolItem).getEffectiveBlocks();
                *///?} elif >=1.19-alpha.19 <1.20 {
                /*TagKey<Block> effectiveBlocks = ((MiningToolItemAccessor) toolItem).getEffectiveBlocks();
                *///?}
        //? if >=1.17 <1.20 {
        /*String materialName = makeMaterialNameForTag(effectiveBlocks);

                Map<Item, Float> materialSpeeds = materialMiningSpeeds.computeIfAbsent(materialName, k -> new LinkedHashMap<>());
                float miningSpeed = ((MiningToolItemAccessor) toolItem).getMiningSpeed();
                materialSpeeds.put(item, miningSpeed);
            }

            //Swords require special treatment
            if (item instanceof SwordItem) {
                cowebMaterialSpeeds.put(item, 15.0f);
                plantMaterialSpeeds.put(item, 1.5f);
                leavesMaterialSpeeds.put(item, 1.5f);
                gourdMaterialSpeeds.put(item, 1.5f);
            }
        });

        COMPOSITE_MATERIALS.forEach(values -> createCompositeMaterial(materialMiningSpeeds, values));
        *///?}
        //? if >=1.20 {
        assignMaterials();
        //?}
        //? if >=1.20 <1.21.3 {
        /*Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        *///?} elif >=1.21.3 {
        Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM);
        //?}
        //? if >=1.17 {

        JsonObject resultObject = new JsonObject();

        //?}
        //? if >=1.17 <1.20 {
        /*for (var entry : materialMiningSpeeds.entrySet()) {
        *///?} elif >=1.20 {
        for (var entry : materialSpeeds.entrySet()) {
        //?}
//? if >=1.17 {
            JsonObject toolSpeedsObject = new JsonObject();

            for (var toolEntry : entry.getValue().entrySet()) {
                int rawItemId = itemRegistry.getRawId(toolEntry.getKey());
                toolSpeedsObject.addProperty(Integer.toString(rawItemId), toolEntry.getValue());
            }
            resultObject.add(entry.getKey(), toolSpeedsObject);
        }

        return resultObject;
    }

    public static class MaterialInfo {
        private final String materialName;
        private final Predicate<BlockState> predicate;
        private final List<MaterialInfo> includedMaterials = new ArrayList<>();

        public MaterialInfo(String materialName, Predicate<BlockState> predicate) {
            this.materialName = materialName;
            this.predicate = predicate;
        }

        protected MaterialInfo includes(List<MaterialInfo> otherMaterials) {
            this.includedMaterials.addAll(otherMaterials);
            return this;
        }

        public String getMaterialName() {
            return materialName;
        }

        public Predicate<BlockState> getPredicate() {
            return predicate;
        }

        public boolean includesMaterial(MaterialInfo materialInfo) {
            return includedMaterials.contains(materialInfo);
        }

        @Override
        public String toString() {
            return materialName;
        }
    }
}
//?}

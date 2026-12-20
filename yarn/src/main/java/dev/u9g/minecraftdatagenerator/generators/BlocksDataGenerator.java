package dev.u9g.minecraftdatagenerator.generators;

import com.google.common.base.CaseFormat;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.17 {
/*import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
*///?}
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
//? if <1.15 {
/*import net.minecraft.item.Items;
import net.minecraft.item.MiningToolItem;
*///?} elif 1.15 {
/*import net.minecraft.item.MiningToolItem;
import net.minecraft.loot.context.LootContext;
*///?} elif 1.16 {
/*import net.minecraft.item.Items;
import net.minecraft.item.MiningToolItem;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.MinecraftServer;
*///?} elif >=1.17 <1.20 {
/*import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.MinecraftServer;
*///?} elif >=1.20 <1.21.3 {
/*import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
*///?} else {
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
//?}
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
//? if <1.15 {
/*import net.minecraft.state.property.IntegerProperty;
*///?} else {
import net.minecraft.state.property.IntProperty;
//?}
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
//? if <1.17 {
/*import net.minecraft.util.registry.Registry;
*///?} elif >=1.17 <1.20 {
/*import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
*///?} else {
import net.minecraft.util.math.Vec3d;
//?}
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;
//? if <1.15 {
/*import net.minecraft.world.loot.context.LootContext;
import net.minecraft.world.loot.context.LootContextParameters;

*///?}
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?}

//? if 1.17 {
/*import java.util.ArrayList;
*///?} elif >=1.19-alpha.19 {
import java.util.ArrayList;
//?}
import java.util.Collection;
import java.util.List;
//? if <1.15 {
/*import java.util.Objects;
*///?}
import java.util.stream.Collectors;

public class BlocksDataGenerator implements IDataGenerator {
    //? if <1.17 {
    /*private static List<Item> getItemsEffectiveForBlock(Block block) {
        return Registry.ITEM.stream()
                .filter(item -> item instanceof MiningToolItem)
                .filter(item -> ((MiningToolItemAccessor) item).getEffectiveBlocks().contains(block))
    *///?}
    //? if >=1.17 {

    private static final Logger logger = LoggerFactory.getLogger(BlocksDataGenerator.class);

    private static List<Item> getItemsEffectiveForBlock(BlockState blockState) {
    //?}
        //? if >=1.17 <1.20 {
        /*return Registry.ITEM.stream()
        *///?} elif >=1.20 <1.21.3 {
        /*return DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM).stream()
        *///?} elif >=1.21.3 {
        return DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM).stream()
        //?}
                //? if >=1.17 {
                .filter(item -> item.getDefaultStack().isSuitableFor(blockState))
                //?}
                .collect(Collectors.toList());
    }

    //? if <1.17 {
    /*private static List<ItemStack> populateDropsIfPossible(BlockState blockState, Item firstToolItem) {
    *///?}
        //? if 1.16 {
        /*MinecraftServer minecraftServer = DGU.getCurrentlyRunningServer();
        *///?}
        //? if <1.15 {
        /*ServerWorld serverWorld = (ServerWorld) DGU.getWorld();
        var lootContext = new LootContext.Builder(serverWorld)
                .put(LootContextParameters.POSITION, BlockPos.ORIGIN)
                .put(LootContextParameters.TOOL, DGU.stackFor(firstToolItem));
        blockState.getDroppedStacks(lootContext);
        *///?} elif 1.15 {
        /*ServerWorld serverWorld = (ServerWorld) DGU.getWorld();
        LootContext.Builder lootContext = new LootContext.Builder(serverWorld)
                .setRandom(0L);
        *///?} elif 1.16 {
        /*ServerWorld serverWorld = minecraftServer.getOverworld();
        LootContext.Builder lootContext = new LootContext.Builder(serverWorld)
                .parameter(LootContextParameters.BLOCK_STATE, blockState)
                .parameter(LootContextParameters.POSITION, new BlockPos(0, 0, 0))
                .parameter(LootContextParameters.TOOL, firstToolItem.getStackForRender())
                .random(0L);
        *///?}
        //? if <1.17 {
        /*return blockState.getDroppedStacks(lootContext);
        *///?}
    //? if >=1.17 {
    private static void populateDropsIfPossible(BlockState blockState, Item firstToolItem, List<ItemStack> outDrops) {
        MinecraftServer minecraftServer = DGU.getCurrentlyRunningServer();
        if (minecraftServer != null) {
            //If we have local world context, we can actually evaluate loot tables and determine actual data
            ServerWorld serverWorld = minecraftServer.getOverworld();
    //?}
            //? if >=1.17 <1.20 {
            /*LootContext.Builder lootContext = new LootContext.Builder(serverWorld)
                    .parameter(LootContextParameters.BLOCK_STATE, blockState)
                    .parameter(LootContextParameters.ORIGIN, Vec3d.ZERO)
                    .parameter(LootContextParameters.TOOL, firstToolItem.getDefaultStack())
                    .random(0L);
            outDrops.addAll(blockState.getDroppedStacks(lootContext));
            *///?} elif >=1.20 <1.21.3 {
            /*LootContextParameterSet.Builder lootContextParameterSet = new LootContextParameterSet.Builder(serverWorld)
                    .add(LootContextParameters.BLOCK_STATE, blockState)
                    .add(LootContextParameters.ORIGIN, Vec3d.ZERO)
                    .add(LootContextParameters.TOOL, firstToolItem.getDefaultStack());
            outDrops.addAll(blockState.getDroppedStacks(lootContextParameterSet));
            *///?} elif >=1.21.3 {
            LootWorldContext.Builder lootContextParameterSet = new LootWorldContext.Builder(serverWorld)
                    .add(LootContextParameters.BLOCK_STATE, blockState)
                    .add(LootContextParameters.ORIGIN, Vec3d.ZERO)
                    .add(LootContextParameters.TOOL, firstToolItem.getDefaultStack());
            outDrops.addAll(blockState.getDroppedStacks(lootContextParameterSet));
            //?}
        //? if >=1.17 {
        } else {
            //If we're lacking world context to correctly determine drops, assume that default drop is ItemBlock stack in quantity of 1
            Item itemBlock = blockState.getBlock().asItem();
            if (itemBlock != Items.AIR) {
                outDrops.add(itemBlock.getDefaultStack());
            }
        }
        //?}
    }

    private static String getPropertyTypeName(Property<?> property) {
        //Explicitly handle default minecraft properties
        if (property instanceof BooleanProperty) {
            return "bool";
        }
        //? if <1.15 {
        /*if (property instanceof IntegerProperty) {
        *///?} else {
        if (property instanceof IntProperty) {
        //?}
            return "int";
        }
        if (property instanceof EnumProperty) {
            return "enum";
        }

        //Use simple class name as fallback, this code will give something like
        //example_type for ExampleTypeProperty class name
        String rawPropertyName = property.getClass().getSimpleName().replace("Property", "");
        return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, rawPropertyName);
    }

    private static <T extends Comparable<T>> JsonObject generateStateProperty(Property<T> property) {
        JsonObject propertyObject = new JsonObject();
        Collection<T> propertyValues = property.getValues();

        propertyObject.addProperty("name", property.getName());
        propertyObject.addProperty("type", getPropertyTypeName(property));
        propertyObject.addProperty("num_values", propertyValues.size());

        //Do not add values for vanilla boolean properties, they are known by default
        //? if <1.18 {
        /*if (!(property instanceof BooleanProperty)) {
        *///?} elif 1.18 {
        /*if (!(property instanceof BooleanProperty) && !(property instanceof IntProperty && property.name(propertyValues.iterator().next()).equals("0"))) {
        *///?} else {
        if (!(property instanceof BooleanProperty)) {
        //?}
            JsonArray propertyValuesArray = new JsonArray();
            for (T propertyValue : propertyValues) {
                //? if <1.15 {
                /*propertyValuesArray.add(property.getValueAsString(propertyValue));
                *///?} else {
                propertyValuesArray.add(property.name(propertyValue));
                //?}
            }
            propertyObject.add("values", propertyValuesArray);
        }
        return propertyObject;
    }

    //? if <1.17 {
    /*public static JsonObject generateBlock(Block block) {
    *///?}
    //? if >=1.17 <1.20 {
    /*private static String findMatchingBlockMaterial(BlockState blockState, List<MaterialsDataGenerator.MaterialInfo> materials) {
    *///?} elif >=1.20 {
    static String findMatchingBlockMaterial(BlockState blockState, List<MaterialsDataGenerator.MaterialInfo> materials) {
    //?}
        //? if >=1.17 {
        List<MaterialsDataGenerator.MaterialInfo> matchingMaterials = materials.stream()
                .filter(material -> material.getPredicate().test(blockState))
                .collect(Collectors.toList());

        if (matchingMaterials.size() > 1) {
            var firstMaterial = matchingMaterials.getFirst();
            var otherMaterials = matchingMaterials.subList(1, matchingMaterials.size());

            if (!otherMaterials.stream().allMatch(firstMaterial::includesMaterial)) {
                logger.error("Block {} matches multiple materials: {}", blockState.getBlock(), matchingMaterials);
            }
        }
        if (matchingMaterials.isEmpty()) {
            return "default";
        }
        //?}
        //? if >=1.17 <1.20.5 {
        /*return matchingMaterials.getFirst().getMaterialName();
        *///?} elif >=1.20.5 {
        return matchingMaterials.stream()
            .filter(m -> !m.getMaterialName().startsWith("incorrect_for_"))
            .findFirst()
            .map(MaterialsDataGenerator.MaterialInfo::getMaterialName)
            .orElseGet(() -> matchingMaterials.getFirst().getMaterialName());
        //?}
    //? if >=1.17 {
    }

    public static JsonObject generateBlock(List<MaterialsDataGenerator.MaterialInfo> materials, Block block) {
    //?}
        JsonObject blockDesc = new JsonObject();

        //? if <1.15 {
        /*List<BlockState> blockStates = block.getStateFactory().getStates();
        *///?} else {
        List<BlockState> blockStates = block.getStateManager().getStates();
        //?}
        BlockState defaultState = block.getDefaultState();
        //? if <1.16 {
        /*Identifier registryKey = Registry.BLOCK.getId(block);
        *///?} elif >=1.16 <1.20 {
        /*Identifier registryKey = Registry.BLOCK.getKey(block).orElseThrow().getValue();
        *///?} else {
        Identifier registryKey = Registries.BLOCK.getKey(block).orElseThrow().getValue();
        //?}
        String localizationKey = block.getTranslationKey();
        //? if <1.15 {
        /*List<Item> effectiveTools = getItemsEffectiveForBlock(block);

        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        *///?} elif >=1.15 <1.17 {
        /*List<Item> effectiveTools = getItemsEffectiveForBlock(block);

        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        blockDesc.addProperty("name", registryKey.getPath());
        *///?} elif 1.17 {
        /*List<Item> effectiveTools = getItemsEffectiveForBlock(defaultState);

        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        blockDesc.addProperty("name", registryKey.getPath());
        *///?} elif 1.18 {
        /*List<Item> effectiveTools = getItemsEffectiveForBlock(defaultState);

        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        *///?} elif >=1.19-alpha.19 <1.20 {
        /*List<Item> effectiveTools = getItemsEffectiveForBlock(defaultState);

        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        blockDesc.addProperty("name", registryKey.getPath());
        *///?} else {
        List<Item> effectiveTools = getItemsEffectiveForBlock(defaultState);

        blockDesc.addProperty("id", Registries.BLOCK.getRawId(block));
        blockDesc.addProperty("name", registryKey.getPath());
        //?}
        blockDesc.addProperty("displayName", DGU.translateText(localizationKey));
        //? if <1.17 {
        /*float hardness = block.getDefaultState().getHardness(null, null);

        blockDesc.addProperty("hardness", hardness);
        *///?} elif 1.17 {
        /*blockDesc.addProperty("hardness", block.getHardness());
        *///?} elif 1.18 {
        /*blockDesc.addProperty("name", registryKey.getPath());
        blockDesc.addProperty("hardness", block.getHardness());
        *///?} else {

        blockDesc.addProperty("hardness", block.getHardness());
        //?}
        blockDesc.addProperty("resistance", block.getBlastResistance());
        //? if <1.15 {
        /*blockDesc.addProperty("stackSize", block.asItem().getMaxAmount());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        JsonObject effTools = new JsonObject();
        effectiveTools.forEach(item -> effTools.addProperty(
                String.valueOf(Registry.ITEM.getRawId(item)), // key
                item.getBlockBreakingSpeed(DGU.stackFor(item), defaultState) // value
        ));
        blockDesc.add("effectiveTools", effTools);

        blockDesc.addProperty("transparent", !defaultState.isFullOpaque(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        *///?} elif 1.15 {
        /*blockDesc.addProperty("stackSize", block.asItem().getMaxCount());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        JsonObject effTools = new JsonObject();
        effectiveTools.forEach(item -> effTools.addProperty(
                String.valueOf(Registry.ITEM.getRawId(item)), // key
                item.getMiningSpeed(DGU.asStack(item), defaultState) // value
        ));
        blockDesc.add("effectiveTools", effTools);

        blockDesc.addProperty("transparent", !defaultState.isOpaque());
        *///?} elif 1.16 {
        /*blockDesc.addProperty("stackSize", block.asItem().getMaxCount());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        JsonObject effTools = new JsonObject();
        effectiveTools.forEach(item -> effTools.addProperty(
                String.valueOf(Registry.ITEM.getRawId(item)), // key
                item.getMiningSpeedMultiplier(item.getStackForRender(), defaultState) // value
        ));
        blockDesc.add("effectiveTools", effTools);

        blockDesc.addProperty("transparent", !defaultState.isOpaque());
        *///?} elif 1.17 {
        /*blockDesc.addProperty("stackSize", block.asItem().getMaxCount());
        blockDesc.addProperty("diggable", block.getHardness() != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        blockDesc.addProperty("material", findMatchingBlockMaterial(defaultState, materials));

        blockDesc.addProperty("transparent", !defaultState.isOpaque());
        *///?}
        //? if <1.18 {
        /*blockDesc.addProperty("emitLight", defaultState.getLuminance());
        *///?}
        //? if <1.15 {
        /*blockDesc.addProperty("filterLight", block.getLightSubtracted(block.getDefaultState(), EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        *///?} elif >=1.15 <1.18 {
        /*blockDesc.addProperty("filterLight", defaultState.getOpacity(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        *///?}
        //? if <1.18 {
        /*blockDesc.addProperty("defaultState", Block.getRawIdFromState(defaultState));
        *///?}
        //? if >=1.19-alpha.19 {
        blockDesc.addProperty("stackSize", block.asItem().getMaxCount());
        blockDesc.addProperty("diggable", block.getHardness() != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        //?}
        //? if >=1.19-alpha.19 <1.20 {
        /*blockDesc.addProperty("material", findMatchingBlockMaterial(defaultState, materials));
        *///?} elif >=1.20 {
        blockDesc.addProperty("material", MaterialsDataGenerator.getBlockMaterial(block));
        //?}
        //? if >=1.19-alpha.19 {

        blockDesc.addProperty("transparent", !defaultState.isOpaque());
        blockDesc.addProperty("emitLight", defaultState.getLuminance());
        //?}
        //? if >=1.19-alpha.19 <1.21.3 {
        /*blockDesc.addProperty("filterLight", defaultState.getOpacity(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        *///?} elif >=1.21.3 {
        blockDesc.addProperty("filterLight", defaultState.getOpacity());
        //?}
        //? if >=1.19-alpha.19 {

        blockDesc.addProperty("defaultState", Block.getRawIdFromState(defaultState));
        //?}
        blockDesc.addProperty("minStateId", Block.getRawIdFromState(blockStates.getFirst()));
        blockDesc.addProperty("maxStateId", Block.getRawIdFromState(blockStates.getLast()));
//? if >=1.19-alpha.19 {

//?}
        JsonArray stateProperties = new JsonArray();
        //? if <1.15 {
        /*for (Property<?> property : block.getStateFactory().getProperties()) {
        *///?} else {
        for (Property<?> property : block.getStateManager().getProperties()) {
        //?}
            stateProperties.add(generateStateProperty(property));
        }
        blockDesc.add("states", stateProperties);
//? if <1.15 {
        /*List<ItemStack> drops = populateDropsIfPossible(defaultState, effectiveTools.stream().findFirst().orElse(Items.AIR));

*///?} elif 1.16 {
        /*List<ItemStack> drops = populateDropsIfPossible(defaultState, effectiveTools.stream().findFirst().orElse(Items.AIR));

*///?} elif 1.17 {
        /*//Only add harvest tools if tool is required for harvesting this block
        if (defaultState.isToolRequired()) {
            JsonObject effectiveToolsObject = new JsonObject();
            for (Item effectiveItem : effectiveTools) {
                effectiveToolsObject.addProperty(Integer.toString(Item.getRawId(effectiveItem)), true);
            }
            blockDesc.add("harvestTools", effectiveToolsObject);
        }

        List<ItemStack> actualBlockDrops = new ArrayList<>();
        populateDropsIfPossible(defaultState, effectiveTools.isEmpty() ? Items.AIR : effectiveTools.getFirst(), actualBlockDrops);

*///?} elif >=1.19-alpha.19 {

        //Only add harvest tools if tool is required for harvesting this block
        if (defaultState.isToolRequired()) {
            JsonObject effectiveToolsObject = new JsonObject();
            for (Item effectiveItem : effectiveTools) {
                effectiveToolsObject.addProperty(Integer.toString(Item.getRawId(effectiveItem)), true);
            }
            blockDesc.add("harvestTools", effectiveToolsObject);
        }

        List<ItemStack> actualBlockDrops = new ArrayList<>();
        populateDropsIfPossible(defaultState, effectiveTools.isEmpty() ? Items.AIR : effectiveTools.getFirst(), actualBlockDrops);

//?}
        JsonArray dropsArray = new JsonArray();
//? if <1.15 {
/*drops.forEach(dropped -> dropsArray.add(Item.getRawIdByItem(dropped.getItem())));
*///?} elif 1.16 {
/*drops.forEach(dropped -> dropsArray.add(Item.getRawId(dropped.getItem())));
*///?} elif 1.17 {
/*for (ItemStack dropStack : actualBlockDrops) {
            dropsArray.add(Item.getRawId(dropStack.getItem()));
        }
*///?}
        //? if >=1.19-alpha.19 {
        for (ItemStack dropStack : actualBlockDrops) {
            dropsArray.add(Item.getRawId(dropStack.getItem()));
        }
        //?}
        blockDesc.add("drops", dropsArray);
        //? if 1.18 {
        /*blockDesc.addProperty("diggable", block.getHardness() != -1.0f && !(block instanceof AirBlock) && !(block instanceof FluidBlock));
        blockDesc.addProperty("transparent", !defaultState.isOpaque());
        blockDesc.addProperty("filterLight", defaultState.getOpacity(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        blockDesc.addProperty("emitLight", defaultState.getLuminance());
        *///?}
        VoxelShape blockCollisionShape = defaultState.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
        blockDesc.addProperty("boundingBox", blockCollisionShape.isEmpty() ? "empty" : "block");
        //? if 1.18 {
        /*blockDesc.addProperty("stackSize", block.asItem().getMaxCount());
        blockDesc.addProperty("material", findMatchingBlockMaterial(defaultState, materials));
        //Only add harvest tools if tool is required for harvesting this block
        if (defaultState.isToolRequired()) {
            JsonObject effectiveToolsObject = new JsonObject();
            for (Item effectiveItem : effectiveTools) {
                effectiveToolsObject.addProperty(Integer.toString(Item.getRawId(effectiveItem)), true);
            }
            blockDesc.add("harvestTools", effectiveToolsObject);
        }
        blockDesc.addProperty("defaultState", Block.getRawIdFromState(defaultState));
        *///?}
        return blockDesc;
    }

    @Override
    public String getDataName() {
        return "blocks";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultBlocksArray = new JsonArray();
        //? if <1.17 {
        /*Registry.BLOCK.forEach(block -> resultBlocksArray.add(generateBlock(block)));
        *///?} elif >=1.17 <1.19-alpha.19 {
        /*Registry<Block> blockRegistry = Registry.BLOCK;
        List<MaterialsDataGenerator.MaterialInfo> availableMaterials = MaterialsDataGenerator.getGlobalMaterialInfo();

        blockRegistry.forEach(block -> resultBlocksArray.add(generateBlock(availableMaterials, block)));
        *///?} elif 1.19-alpha.19 {
        /*List<MaterialsDataGenerator.MaterialInfo> availableMaterials = MaterialsDataGenerator.getGlobalMaterialInfo();

        Registry.BLOCK.forEach(block -> resultBlocksArray.add(generateBlock(availableMaterials, block)));
        *///?} elif >=1.19 <1.20 {
        /*Registry<Block> blockRegistry = Registry.BLOCK;
        List<MaterialsDataGenerator.MaterialInfo> availableMaterials = MaterialsDataGenerator.getGlobalMaterialInfo();

        blockRegistry.forEach(block -> resultBlocksArray.add(generateBlock(availableMaterials, block)));
        *///?} else {
        List<MaterialsDataGenerator.MaterialInfo> availableMaterials = MaterialsDataGenerator.getGlobalMaterialInfo();

        Registries.BLOCK.forEach(block -> resultBlocksArray.add(generateBlock(availableMaterials, block)));
        //?}
        return resultBlocksArray;
    }
}

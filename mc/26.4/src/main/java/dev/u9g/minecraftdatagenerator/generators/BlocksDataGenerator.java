package dev.u9g.minecraftdatagenerator.generators;

import com.google.common.base.CaseFormat;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class BlocksDataGenerator implements IDataGenerator {

    private static List<Item> getItemsEffectiveForBlock(BlockState state, Map<Item, Tool> tools) {
        return tools.entrySet().stream()
                .filter(entry -> entry.getValue().isCorrectForDrops(state))
                .map(Map.Entry::getKey)
                .toList();
    }

    private static void populateDropsIfPossible(BlockState blockState, Item firstToolItem, List<ItemStack> outDrops) {
        MinecraftServer minecraftServer = DGU.getCurrentlyRunningServer();
        if (minecraftServer != null) {
            //If we have local world context, we can actually evaluate loot tables and determine actual data
            ServerLevel serverWorld = minecraftServer.overworld();
            LootParams.Builder lootContextParameterSet = new LootParams.Builder(serverWorld)
                    .withParameter(LootContextParams.BLOCK_STATE, blockState)
                    .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                    .withParameter(LootContextParams.TOOL, firstToolItem.getDefaultInstance());
            outDrops.addAll(blockState.getDrops(lootContextParameterSet));
        } else {
            //If we're lacking world context to correctly determine drops, assume that default drop is ItemBlock stack in quantity of 1
            Item itemBlock = blockState.getBlock().asItem();
            if (itemBlock != Items.AIR) {
                outDrops.add(itemBlock.getDefaultInstance());
            }
        }
    }

    private static String getPropertyTypeName(Property<?> property) {
        //Explicitly handle default minecraft properties
        if (property instanceof BooleanProperty) {
            return "bool";
        }
        if (property instanceof IntegerProperty) {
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
        Collection<T> propertyValues = property.getPossibleValues();

        propertyObject.addProperty("name", property.getName());
        propertyObject.addProperty("type", getPropertyTypeName(property));
        propertyObject.addProperty("num_values", propertyValues.size());

        //Do not add values for vanilla boolean properties, they are known by default
        if (!(property instanceof BooleanProperty)) {
            JsonArray propertyValuesArray = new JsonArray();
            for (T propertyValue : propertyValues) {
                propertyValuesArray.add(property.getName(propertyValue));
            }
            propertyObject.add("values", propertyValuesArray);
        }
        return propertyObject;
    }

    private static JsonObject generateBlock(List<MaterialsDataGenerator.MaterialInfo> materials,
                                            Map<Item, Tool> tools, Block block) {
        JsonObject blockDesc = new JsonObject();
        Registry<Block> blockRegistry = BuiltInRegistries.BLOCK;

        List<BlockState> blockStates = block.getStateDefinition().getPossibleStates();
        BlockState defaultState = block.defaultBlockState();
        Identifier registryKey = blockRegistry.getKey(block);
        String localizationKey = block.getDescriptionId();
        List<Item> effectiveTools = getItemsEffectiveForBlock(defaultState, tools);

        blockDesc.addProperty("id", blockRegistry.getId(block));
        blockDesc.addProperty("name", registryKey.getPath());
        blockDesc.addProperty("displayName", DGU.translateText(localizationKey));

        blockDesc.addProperty("hardness", block.defaultDestroyTime());
        blockDesc.addProperty("resistance", block.getExplosionResistance());
        blockDesc.addProperty("stackSize", block.asItem().getDefaultMaxStackSize());
        blockDesc.addProperty("diggable", block.defaultDestroyTime() != -1.0f && !(block instanceof AirBlock) && !(block instanceof LiquidBlock));
        blockDesc.addProperty("material", MaterialsDataGenerator.materialFor(defaultState, materials));

        blockDesc.addProperty("transparent", !defaultState.canOcclude());
        blockDesc.addProperty("emitLight", defaultState.getLightEmission());
        blockDesc.addProperty("filterLight", defaultState.getLightDampening());

        blockDesc.addProperty("defaultState", Block.getId(defaultState));
        blockDesc.addProperty("minStateId", Block.getId(blockStates.getFirst()));
        blockDesc.addProperty("maxStateId", Block.getId(blockStates.getLast()));

        JsonArray stateProperties = new JsonArray();
        for (Property<?> property : block.getStateDefinition().getProperties()) {
            stateProperties.add(generateStateProperty(property));
        }
        blockDesc.add("states", stateProperties);

        //Only add harvest tools if tool is required for harvesting this block
        if (defaultState.requiresCorrectToolForDrops()) {
            JsonObject effectiveToolsObject = new JsonObject();
            for (Item effectiveItem : effectiveTools) {
                effectiveToolsObject.addProperty(Integer.toString(Item.getId(effectiveItem)), true);
            }
            blockDesc.add("harvestTools", effectiveToolsObject);
        }

        List<ItemStack> actualBlockDrops = new ArrayList<>();
        populateDropsIfPossible(defaultState, effectiveTools.isEmpty() ? Items.AIR : effectiveTools.getFirst(), actualBlockDrops);

        JsonArray dropsArray = new JsonArray();
        for (ItemStack dropStack : actualBlockDrops) {
            dropsArray.add(Item.getId(dropStack.getItem()));
        }
        blockDesc.add("drops", dropsArray);

        VoxelShape blockCollisionShape = defaultState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        blockDesc.addProperty("boundingBox", blockCollisionShape.isEmpty() ? "empty" : "block");

        return blockDesc;
    }

    @Override
    public String getDataName() {
        return "blocks";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultBlocksArray = new JsonArray();
        List<MaterialsDataGenerator.MaterialInfo> availableMaterials = MaterialsDataGenerator.getGlobalMaterialInfo();
        Registry<Block> blockRegistry = BuiltInRegistries.BLOCK;

        var tools = MaterialsDataGenerator.getTools();
        blockRegistry.forEach(block -> resultBlocksArray.add(generateBlock(availableMaterials, tools, block)));
        return resultBlocksArray;
    }
}

package dev.u9g.minecraftdatagenerator.generators;

//? if >=1.8.9 {
import com.google.common.base.CaseFormat;
//?}
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.8.9 {
/*import dev.u9g.minecraftdatagenerator.mixin.accessor.BlockAccessor;
import dev.u9g.minecraftdatagenerator.mixin.accessor.MiningToolItemAccessor;
*///?} elif >=1.8.9 <1.12.2 {
/*import com.google.gson.JsonPrimitive;
import dev.u9g.minecraftdatagenerator.mixin.BlockAccessor;
import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
*///?} elif 1.12.2 {
/*import dev.u9g.minecraftdatagenerator.mixin.BlockAccessor;
import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
*///?} else {
import dev.u9g.minecraftdatagenerator.mixin.MiningToolItemAccessor;
//?}
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if <1.9.4 {
/*import dev.u9g.minecraftdatagenerator.util.Registries;
*///?} elif >=1.9.4 <1.13 {
/*import dev.u9g.minecraftdatagenerator.util.EmptyBlockView;
import dev.u9g.minecraftdatagenerator.util.Registries;
*///?} else {
import dev.u9g.minecraftdatagenerator.util.EmptyBlockView;
//?}
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
//? if <1.8.9 {
/*import net.minecraft.block.TransparentBlock;
*///?} elif >=1.8.9 <1.13 {
/*import net.minecraft.block.BlockState;
import net.minecraft.block.TransparentBlock;
*///?} else {
import net.minecraft.block.BlockState;
//?}
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
//? if >=1.8.9 {
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
//?}
//? if >=1.13 {
import net.minecraft.util.registry.Registry;
import net.minecraft.util.shapes.VoxelShape;
//?}

import java.util.ArrayList;
//? if >=1.8.9 {
import java.util.Collection;
//?}
import java.util.List;
import java.util.Objects;
//? if >=1.13 {
import java.util.stream.Collectors;
//?}

public class BlocksDataGenerator implements IDataGenerator {
    private static List<Item> getItemsEffectiveForBlock(Block block) {
    //? if <1.13 {
    /*List<Item> items = new ArrayList<>();
        for (Item item : Registries.ITEMS) {
            if (item instanceof ToolItem && ((MiningToolItemAccessor) item).getEffectiveBlocks().contains(block)) {
                items.add(item);
            }
        }
        return items;
    }

    *///?}
    //? if <1.8.9 {
    /*private static List<ItemStack> populateDropsIfPossible(Item firstToolItem) {
    *///?} elif >=1.8.9 <1.13 {
    /*private static List<ItemStack> populateDropsIfPossible(BlockState blockState, Item firstToolItem) {
    *///?}
    //? if >=1.13 {
        return Registry.ITEM.stream()
                .filter(item -> item instanceof ToolItem)
                .filter(item -> ((MiningToolItemAccessor) item).getEffectiveBlocks().contains(block))
                .collect(Collectors.toList());
    }

    private static List<ItemStack> populateDropsIfPossible(BlockState blockState, Item firstToolItem) {
    //?}
        return new ArrayList<>();
    //? if >=1.8.9 {
    }

    private static String getPropertyTypeName(Property<?> property) {
        //Explicitly handle default minecraft properties
        if (property instanceof BooleanProperty) {
            return "bool";
        }
        if (property instanceof IntProperty) {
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
        if (!(property instanceof BooleanProperty)) {
            JsonArray propertyValuesArray = new JsonArray();
            for (T propertyValue : propertyValues) {
    //?}
                //? if >=1.8.9 <1.12.2 {
                /*propertyValuesArray.add(new JsonPrimitive(property.name(propertyValue)));
                *///?} elif >=1.12.2 {
                propertyValuesArray.add(property.name(propertyValue));
                //?}
        //? if >=1.8.9 {
            }
            propertyObject.add("values", propertyValuesArray);
        }
        return propertyObject;
        //?}
    }

    public static JsonObject generateBlock(Block block) {
        JsonObject blockDesc = new JsonObject();

        //? if <1.8.9 {
        /*String registryKey = Registries.BLOCKS.getId(block);
        *///?} elif >=1.8.9 <1.13 {
        /*List<BlockState> blockStates = block.getStateManager().getBlockStates();
        BlockState defaultState = block.getDefaultState();
        Identifier registryKey = Registries.BLOCKS.getIdentifier(block);
        *///?} else {
        List<BlockState> blockStates = block.getStateManager().getBlockStates();
        BlockState defaultState = block.getDefaultState();
        Identifier registryKey = Registry.BLOCK.getId(block);
        String localizationKey = block.getTranslationKey();
        //?}
        List<Item> effectiveTools = getItemsEffectiveForBlock(block);

        //? if <1.8.9 {
        /*blockDesc.addProperty("id", Registries.BLOCKS.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey));
        if (!block.getTranslatedName().startsWith("tile.")) {
            blockDesc.addProperty("displayName", block.getTranslatedName());
        }

        float hardness = block.method_471(null, 0, 0, 0);
        *///?} elif 1.8.9 {
        /*blockDesc.addProperty("id", Registries.BLOCKS.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        if (!block.getTranslatedName().startsWith("tile.")) {
            blockDesc.addProperty("displayName", block.getTranslatedName());
        }

        float hardness = block.getStrength(null, null);
        *///?} elif >=1.9.4 <1.11.2 {
        /*blockDesc.addProperty("id", Registries.BLOCKS.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        if (!block.getTranslatedName().startsWith("tile.")) {
            blockDesc.addProperty("displayName", block.getTranslatedName());
        }

        float hardness = block.getDefaultState().getHardness(null, null);
        *///?} elif >=1.11.2 <1.13 {
        /*blockDesc.addProperty("id", Registries.BLOCKS.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        blockDesc.addProperty("displayName", block.getTranslatedName());

        float hardness = block.getDefaultState().getHardness(null, null);
        *///?} else {
        blockDesc.addProperty("id", Registry.BLOCK.getRawId(block));
        blockDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        blockDesc.addProperty("displayName", DGU.translateText(localizationKey));

        float hardness = block.getDefaultState().getHardness(null, null);
        //?}

        blockDesc.addProperty("hardness", hardness);
        //? if <1.9.4 {
        /*blockDesc.addProperty("resistance", ((BlockAccessor) block).getBlastResistance());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !block.getMaterial().isFluid());
        *///?} elif >=1.9.4 <1.11.2 {
        /*blockDesc.addProperty("resistance", ((BlockAccessor) block).getBlastResistance());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !defaultState.getMaterial().isFluid());
        *///?} elif >=1.11.2 <1.13 {
        /*blockDesc.addProperty("resistance", ((BlockAccessor) block).getBlastResistance());
        blockDesc.addProperty("stackSize", Item.fromBlock(block).getMaxCount());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !defaultState.getMaterial().isFluid());
        *///?} else {
        blockDesc.addProperty("resistance", block.getBlastResistance());
        blockDesc.addProperty("stackSize", block.getItem().getMaxCount());
        blockDesc.addProperty("diggable", hardness != -1.0f && !(block instanceof AirBlock) && !(block instanceof net.minecraft.class_3710));
        //?}
        JsonObject effTools = new JsonObject();
        effectiveTools.forEach(item -> effTools.addProperty(
                //? if <1.9.4 {
                /*String.valueOf(Registries.ITEMS.getRawId(item)), // key
                item.getMiningSpeedMultiplier(DGU.stackFor(item), block) // value
                *///?} elif >=1.9.4 <1.13 {
                /*String.valueOf(Registries.ITEMS.getRawId(item)), // key
                item.getBlockBreakingSpeed(DGU.stackFor(item), defaultState) // value
                *///?} else {
                String.valueOf(Registry.ITEM.getRawId(item)), // key
                item.getBlockBreakingSpeed(DGU.stackFor(item), defaultState) // value
                //?}
        ));
        blockDesc.add("effectiveTools", effTools);
        //? if <1.8.9 {
        /*blockDesc.addProperty("transparent", block instanceof TransparentBlock);
        blockDesc.addProperty("emitLight", block.getLightLevel());
        blockDesc.addProperty("filterLight", block.getOpacity());

        blockDesc.addProperty("boundingBox", boundingBox(block));
        *///?}
        //? if 1.8.9 {
        /*blockDesc.addProperty("transparent", block instanceof TransparentBlock);
        blockDesc.addProperty("emitLight", block.getLightLevel());
        blockDesc.addProperty("filterLight", block.getOpacity());

        *///?} elif >=1.9.4 <1.13 {
        /*blockDesc.addProperty("transparent", block instanceof TransparentBlock);
        blockDesc.addProperty("emitLight", defaultState.getLuminance());
        blockDesc.addProperty("filterLight", block.getDefaultState().getOpacity());

        *///?} elif >=1.13 {

        blockDesc.addProperty("transparent", !defaultState.isFullOpaque(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
        blockDesc.addProperty("emitLight", defaultState.getLuminance());
        blockDesc.addProperty("filterLight", block.getLightSubtracted(block.getDefaultState(), EmptyBlockView.INSTANCE, BlockPos.ORIGIN));

        blockDesc.addProperty("defaultState", Block.getRawIdFromState(defaultState));
        blockDesc.addProperty("minStateId", Block.getRawIdFromState(blockStates.getFirst()));
        blockDesc.addProperty("maxStateId", Block.getRawIdFromState(blockStates.getLast()));
        //?}
        //? if >=1.8.9 {
        JsonArray stateProperties = new JsonArray();
        for (Property<?> property : block.getStateManager().getProperties()) {
            stateProperties.add(generateStateProperty(property));
        }
        blockDesc.add("states", stateProperties);
        blockDesc.add("drops", new JsonArray());
        //?}
        //? if >=1.8.9 <1.13 {
        /*blockDesc.addProperty("boundingBox", boundingBox(block, defaultState));
        *///?} elif >=1.13 {
        VoxelShape blockCollisionShape = defaultState.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
        blockDesc.addProperty("boundingBox", blockCollisionShape.isEmpty() ? "empty" : "block");
        //?}

        return blockDesc;
    //? if <1.13 {
    /*}

    *///?}
    //? if <1.8.9 {
    /*private static String boundingBox(Block block) {
        if (block.getBoundingBox(DGU.getWorld(), 0, 0, 0) == null) {
    *///?} elif 1.8.9 {
    /*private static String boundingBox(Block block, BlockState state) {
        // Fix needed for StairsBlock because it requires the state of the block to be set
        DGU.getWorld().setBlockState(BlockPos.ORIGIN, state);
        if (block.getCollisionBox(DGU.getWorld(), BlockPos.ORIGIN, state) == null) {
    *///?} elif 1.9.4 {
    /*private static String boundingBox(Block block, BlockState state) {
        if (block.getDefaultState().getCollisionBox(EmptyBlockView.INSTANCE, BlockPos.ORIGIN) == Block.EMPTY_BOX) {
    *///?} elif 1.10.2 {
    /*private static String boundingBox(Block block, BlockState state) {
        if (block.getDefaultState().getCollisionBox(EmptyBlockView.INSTANCE, BlockPos.ORIGIN) == null) {
    *///?} elif >=1.11.2 <1.13 {
    /*private static String boundingBox(Block block, BlockState state) {
        if (block.getCollisionBox(state, EmptyBlockView.INSTANCE, BlockPos.ORIGIN) == null) {
    *///?}
        //? if <1.13 {
        /*return "empty";
        }
        return "block";
        *///?}
    //? if <1.11.2 {
    /*}

    private static Item getItemFromBlock(Block block) {
    *///?}
        //? if <1.8.9 {
        /*return Registries.ITEMS.get(Registries.BLOCKS.getId(block));
        *///?} elif >=1.8.9 <1.11.2 {
        /*return Registries.ITEMS.get(Registries.BLOCKS.getIdentifier(block));
        *///?}
    }

    @Override
    public String getDataName() {
        return "blocks";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultBlocksArray = new JsonArray();
        //? if <1.13 {
        /*for (Block block : Registries.BLOCKS) {
        *///?} else {
        Registry<Block> blockRegistry = Registry.BLOCK;
        for (Block block : (Iterable<Block>) blockRegistry) {
        //?}
            resultBlocksArray.add(generateBlock(block));
        }
        return resultBlocksArray;
    }
}

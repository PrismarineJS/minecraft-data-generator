package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.Registries;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlockCollisionShapesDataGenerator implements IDataGenerator {
    // High in the air, away from the ground and other blocks
    private static final int X = 0;
    private static final int Y = 200;
    private static final int Z = 0;

    private static String nameOf(Block block) {
        return Objects.requireNonNull(Registries.BLOCKS.getId(block));
    }

    @Override
    public String getDataName() {
        return "blockCollisionShapes";
    }

    @Override
    public JsonObject generateDataJson() {
        ShapeCache shapeCache = new ShapeCache();
        JsonObject blocksObject = new JsonObject();

        for (Block block : Registries.BLOCKS) {
            Object val = shapeCache.addShapesFrom(block);
            if (val instanceof JsonArray) {
                blocksObject.add(nameOf(block), (JsonElement) val);
            } else {
                blocksObject.addProperty(nameOf(block), (Integer) val);
            }
        }
        JsonObject resultObject = new JsonObject();
        resultObject.add("blocks", blocksObject);
        resultObject.add("shapes", shapeCache.toJSON());
        return resultObject;
    }

    public static class ShapeCache {
        private final ArrayList<JsonArray> shapesCache = new ArrayList<>();

        public Object addShapesFrom(Block block) {
            List<Integer> indexesOfBoxesInTheShapesCache = new ArrayList<>();
            // Blocks are looked up by metadata, so emit one shape per metadata value
            for (int metadata = 0; metadata < 16; metadata++) {
                JsonArray thisBlockStateShapes = shapeOf(block, metadata);
                int indexOfThisBlockStatesShapes = shapesCache.indexOf(thisBlockStateShapes);
                if (indexOfThisBlockStatesShapes != -1) {
                    indexesOfBoxesInTheShapesCache.add(indexOfThisBlockStatesShapes);
                } else {
                    shapesCache.add(thisBlockStateShapes);
                    indexesOfBoxesInTheShapesCache.add(shapesCache.size() - 1);
                }
            }
            if (indexesOfBoxesInTheShapesCache.stream().distinct().count() < 2) {
                return indexesOfBoxesInTheShapesCache.getFirst();
            } else {
                JsonArray shapeIndexes = new JsonArray();
                indexesOfBoxesInTheShapesCache.forEach(shapeIndex -> shapeIndexes.add(new JsonPrimitive(shapeIndex)));
                return shapeIndexes;
            }
        }

        private static JsonArray shapeOf(Block block, int metadata) {
            List<Box> boxes = new ArrayList<>();
            World world = DGU.getWorld();
            try {
                // Air all around, so the shape is the one of a block on its own, and stone below to stand on
                for (int x = -1; x <= 1; x++) {
                    for (int y = -1; y <= 2; y++) {
                        for (int z = -1; z <= 1; z++) {
                            world.setBlock(X + x, Y + y, Z + z, Blocks.AIR, 0, 2);
                        }
                    }
                }
                world.setBlock(X, Y - 1, Z, Blocks.STONE, 0, 2);
                if (block instanceof DoorBlock) {
                    // A door's shape is read from both halves; give it the other half with metadata 0 or 8
                    if ((metadata & 8) != 0) {
                        world.setBlock(X, Y - 1, Z, block, 0, 2);
                    } else {
                        world.setBlock(X, Y + 1, Z, block, 8, 2);
                    }
                }
                // Placing runs onBlockAdded, which can turn the block (dispensers, furnaces);
                // setting the metadata on its own afterwards does not
                world.setBlock(X, Y, Z, block, metadata, 2);
                world.method_4718(X, Y, Z, metadata, 2);
                if (world.getBlock(X, Y, Z) != block || world.getBlockData(X, Y, Z) != metadata) {
                    System.err.println("Collision shapes: " + nameOf(block) + " metadata " + metadata + " placed as "
                            + Registries.BLOCKS.getId(world.getBlock(X, Y, Z)) + " metadata " + world.getBlockData(X, Y, Z));
                }
                // Bounds live on the block; set them for this one, as the game does when it draws
                // or looks at the block (anvils, end portal frames)
                block.onRender(world, X, Y, Z);
                Box mask = Box.of(X - 1, Y - 1, Z - 1, X + 2, Y + 3, Z + 2);
                block.method_413(world, X, Y, Z, mask, boxes, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
            // Boxes come from a shared pool, so copy the numbers out now
            JsonArray shape = new JsonArray();
            for (Box box : boxes) {
                // Metadata a block never uses can give a box that is inside out (cake with 12 bites); skip it
                if (box.minX > box.maxX || box.minY > box.maxY || box.minZ > box.maxZ) continue;
                JsonArray arr = new JsonArray();
                arr.add(new JsonPrimitive(box.minX - X));
                arr.add(new JsonPrimitive(box.minY - Y));
                arr.add(new JsonPrimitive(box.minZ - Z));
                arr.add(new JsonPrimitive(box.maxX - X));
                arr.add(new JsonPrimitive(box.maxY - Y));
                arr.add(new JsonPrimitive(box.maxZ - Z));
                shape.add(arr);
            }
            return shape;
        }

        public JsonObject toJSON() {
            JsonObject shapes = new JsonObject();
            int i = 0;
            for (JsonArray s : shapesCache) {
                shapes.add(String.valueOf(i++), s);
            }
            return shapes;
        }
    }
}

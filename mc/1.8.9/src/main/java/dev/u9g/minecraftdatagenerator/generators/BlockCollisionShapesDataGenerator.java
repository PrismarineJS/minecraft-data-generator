package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.Registries;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlockCollisionShapesDataGenerator implements IDataGenerator {
    // High in the air, away from the ground and other blocks
    private static final BlockPos POS = new BlockPos(0, 200, 0);
    private static final Box MASK = new Box(POS.getX() - 1, POS.getY() - 1, POS.getZ() - 1, POS.getX() + 2, POS.getY() + 3, POS.getZ() + 2);

    private static String nameOf(Block block) {
        return Objects.requireNonNull(Registries.BLOCKS.getIdentifier(block)).getPath();
    }

    private static JsonArray jsonOf(Box box) {
        JsonArray arr = new JsonArray();
        if (box == null) return arr;
        arr.add(new JsonPrimitive(box.minX));
        arr.add(new JsonPrimitive(box.minY));
        arr.add(new JsonPrimitive(box.minZ));
        arr.add(new JsonPrimitive(box.maxX));
        arr.add(new JsonPrimitive(box.maxY));
        arr.add(new JsonPrimitive(box.maxZ));
        return arr;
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
        private final ArrayList<Shapes> shapesCache = new ArrayList<>();

        public Object addShapesFrom(Block block) {
            List<Integer> indexesOfBoxesInTheShapesCache = new ArrayList<>();
            // Pre-1.13 blocks are looked up by metadata, so emit one shape per metadata value
            for (int metadata = 0; metadata < 16; metadata++) {
                Shapes thisBlockStateShapes = new Shapes(shapeOf(block, metadata));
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

        // Some blocks throw for metadata they never use; the game has no state for it, so take the default
        private static BlockState stateFromData(Block block, int metadata) {
            try {
                return block.stateFromData(metadata);
            } catch (IllegalArgumentException e) {
                return block.getDefaultState();
            }
        }

        private static List<Box> shapeOf(Block block, int metadata) {
            List<Box> boxes = new ArrayList<>();
            World world = DGU.getWorld();
            try {
                BlockState state = stateFromData(block, metadata);
                // Air all around, so the shape is the one of a block on its own, and stone below to stand on
                for (int x = -1; x <= 1; x++) {
                    for (int y = -1; y <= 2; y++) {
                        for (int z = -1; z <= 1; z++) {
                            world.setBlockState(POS.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
                world.setBlockState(POS.down(), Blocks.STONE.getDefaultState(), 2);
                if (block instanceof DoorBlock) {
                    // A door's shape is read from both halves; give it the other half with metadata 0 or 8
                    if ((metadata & 8) != 0) {
                        world.setBlockState(POS.down(), block.stateFromData(0), 2);
                    } else {
                        world.setBlockState(POS.up(), block.stateFromData(8), 2);
                    }
                }
                // The first placement runs onBlockAdded, which can turn the block (dispensers, furnaces);
                // a second one of the same block sets the state as it is
                world.setBlockState(POS, state, 2);
                world.setBlockState(POS, state, 2);
                BlockState placed = world.getBlockState(POS);
                // The world keeps blocks by metadata, so compare that, not the state object
                if (placed.getBlock() != block || block.getData(placed) != block.getData(state)) {
                    System.err.println("Collision shapes: " + nameOf(block) + " metadata " + metadata + " placed as " + placed);
                }
                // Bounds live on the block, not the state; set them for this one, as the game does
                // when it draws or looks at the block (anvils, end portal frames)
                block.setBoundingBox(world, POS);
                block.appendCollisionBoxes(world, POS, placed, MASK, boxes, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
            List<Box> relative = new ArrayList<>();
            for (Box box : boxes) {
                relative.add(new Box(box.minX - POS.getX(), box.minY - POS.getY(), box.minZ - POS.getZ(),
                        box.maxX - POS.getX(), box.maxY - POS.getY(), box.maxZ - POS.getZ()));
            }
            return relative;
        }

        public JsonObject toJSON() {
            JsonObject shapes = new JsonObject();
            int i = 0;
            for (Shapes s : shapesCache) {
                shapes.add(String.valueOf(i++), s.toJSON());
            }
            return shapes;
        }

        private record Shapes(List<Box> boxes) {

            public JsonArray toJSON() {
                JsonArray arr = new JsonArray();
                boxes.forEach(box -> arr.add(jsonOf(box)));
                return arr;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                Shapes shapes = (Shapes) o;
                return toJSON().equals(shapes.toJSON());
            }

            @Override
            public int hashCode() {
                return toJSON().hashCode();
            }

        }
    }
}

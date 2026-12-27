package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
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

    @Override
    public String getDataName() {
        return "blockCollisionShapes";
    }

    @Override
    public JsonObject generateDataJson() {
        LegacyCollisionShapes shapes = new LegacyCollisionShapes();
        for (Block block : Registries.BLOCKS) {
            shapes.add(nameOf(block), metadata -> shapeOf(block, metadata));
        }
        return shapes.toJson();
    }

    // A block can reject metadata it never uses. Fall back only when decoding that value.
    private static BlockState stateFromData(Block block, int metadata) {
        try {
            return block.stateFromData(metadata);
        } catch (IllegalArgumentException e) {
            return block.getDefaultState();
        }
    }

    private static JsonArray shapeOf(Block block, int metadata) {
        List<Box> boxes = new ArrayList<>();
        World world = DGU.getWorld();
        BlockState state = stateFromData(block, metadata);
        // Isolate this block and give it a solid support.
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
        // Furnaces and dispensers turn on placement. Reapply the requested state afterwards.
        world.setBlockState(POS, state, 2);
        world.setBlockState(POS, state, 2);
        BlockState placed = world.getBlockState(POS);
        if (placed.getBlock() != block || block.getData(placed) != block.getData(state)) {
            System.err.println("Collision shapes: " + nameOf(block) + " metadata " + metadata + " placed as " + placed);
        }
        // Update the shared block bounds for the current variant.
        block.setBoundingBox(world, POS);
        block.appendCollisionBoxes(world, POS, placed, MASK, boxes, null);
        JsonArray relative = new JsonArray();
        for (Box box : boxes) {
            relative.add(LegacyCollisionShapes.box(box.minX - POS.getX(), box.minY - POS.getY(), box.minZ - POS.getZ(),
                    box.maxX - POS.getX(), box.maxY - POS.getY(), box.maxZ - POS.getZ()));
        }
        return relative;
    }
}

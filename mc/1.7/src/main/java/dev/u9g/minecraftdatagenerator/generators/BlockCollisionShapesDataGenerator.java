package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.Registries;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.PistonHeadBlock;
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
        LegacyCollisionShapes shapes = new LegacyCollisionShapes();
        for (Block block : Registries.BLOCKS) {
            shapes.add(nameOf(block), metadata -> shapeOf(block, metadata));
        }
        return shapes.toJson();
    }

    private static JsonArray shapeOf(Block block, int metadata) {
        // The low three bits select a facing. Placing 6 or 7 breaks removal of the head on the next iteration.
        if (block instanceof PistonHeadBlock && (metadata & 7) >= 6) {
            return new JsonArray();
        }

        List<Box> boxes = new ArrayList<>();
        World world = DGU.getWorld();
        // Isolate this block and give it a solid support.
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
        // Restore the requested facing after placement turns a dispenser or furnace.
        world.setBlock(X, Y, Z, block, metadata, 2);
        world.method_4718(X, Y, Z, metadata, 2);
        if (world.getBlock(X, Y, Z) != block || world.getBlockData(X, Y, Z) != metadata) {
            System.err.println("Collision shapes: " + nameOf(block) + " metadata " + metadata + " placed as "
                    + Registries.BLOCKS.getId(world.getBlock(X, Y, Z)) + " metadata " + world.getBlockData(X, Y, Z));
        }
        // Update the shared block bounds for the current variant.
        block.onRender(world, X, Y, Z);
        Box mask = Box.of(X - 1, Y - 1, Z - 1, X + 2, Y + 3, Z + 2);
        block.method_413(world, X, Y, Z, mask, boxes, null);
        // Copy coordinates before the shared pool reuses these boxes.
        JsonArray shape = new JsonArray();
        for (Box box : boxes) {
            // Invalid metadata, such as a cake with 12 bites, can invert the box.
            if (box.minX > box.maxX || box.minY > box.maxY || box.minZ > box.maxZ) continue;
            shape.add(LegacyCollisionShapes.box(box.minX - X, box.minY - Y, box.minZ - Z,
                    box.maxX - X, box.maxY - Y, box.maxZ - Z));
        }
        return shape;
    }
}

package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.LootSummary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;

public class BlockLootDataGenerator implements IDataGenerator {

    @Override
    public String getDataName() {
        return "blockLoot";
    }

    @Override
    public JsonArray generateDataJson() {
        MinecraftServer server = DGU.getCurrentlyRunningServer();
        LootSummary loot = new LootSummary(server.getResourceManager());
        JsonArray result = new JsonArray();
        for (Block block : BuiltInRegistries.BLOCK) {
            block.getLootTable().ifPresent(key -> {
                JsonObject entry = new JsonObject();
                entry.addProperty("block", BuiltInRegistries.BLOCK.getKey(block).getPath());
                entry.add("drops", loot.blockDrops(loot.readTable(key), block));
                result.add(entry);
            });
        }
        return result;
    }
}

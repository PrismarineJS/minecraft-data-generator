package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import dev.u9g.minecraftdatagenerator.util.LootSummary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;

public class EntityLootDataGenerator implements IDataGenerator {

    @Override
    public String getDataName() {
        return "entityLoot";
    }

    @Override
    public JsonArray generateDataJson() {
        MinecraftServer server = DGU.getCurrentlyRunningServer();
        LootSummary loot = new LootSummary(server.getResourceManager());
        JsonArray result = new JsonArray();
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            entityType.getDefaultLootTable().ifPresent(key -> {
                JsonObject entry = new JsonObject();
                entry.addProperty("entity", BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath());
                entry.add("drops", loot.entityDrops(loot.readTable(key)));
                result.add(entry);
            });
        }
        return result;
    }
}

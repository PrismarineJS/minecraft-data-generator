package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

// Before 1.13, the consumer indexes a block's shapes by the four metadata bits.
final class LegacyCollisionShapes {
    private final Map<JsonArray, Integer> ids = new LinkedHashMap<>();
    private final JsonObject blocks = new JsonObject();

    void add(String block, IntFunction<JsonArray> shapeAt) {
        JsonArray variants = new JsonArray();
        boolean uniform = true;
        for (int metadata = 0; metadata < 16; metadata++) {
            JsonArray shape;
            try {
                shape = shapeAt.apply(metadata);
            } catch (RuntimeException e) {
                throw new IllegalStateException("Could not read " + block + " at metadata " + metadata, e);
            }
            int id = ids.computeIfAbsent(shape, ignored -> ids.size());
            variants.add(new JsonPrimitive(id));
            if (id != variants.get(0).getAsInt()) uniform = false;
        }
        blocks.add(block, uniform ? variants.get(0) : variants);
    }

    JsonObject toJson() {
        JsonObject shapes = new JsonObject();
        ids.forEach((shape, id) -> shapes.add(id.toString(), shape));
        JsonObject result = new JsonObject();
        result.add("blocks", blocks);
        result.add("shapes", shapes);
        return result;
    }

    static JsonArray box(double x1, double y1, double z1, double x2, double y2, double z2) {
        JsonArray box = new JsonArray();
        box.add(new JsonPrimitive(x1));
        box.add(new JsonPrimitive(y1));
        box.add(new JsonPrimitive(z1));
        box.add(new JsonPrimitive(x2));
        box.add(new JsonPrimitive(y2));
        box.add(new JsonPrimitive(z2));
        return box;
    }
}

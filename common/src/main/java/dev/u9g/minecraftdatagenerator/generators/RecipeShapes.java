package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;

import java.util.function.IntFunction;

final class RecipeShapes {
    private RecipeShapes() {
    }

    // Minecraft stores the recipe rectangle in row-major order, without padding to the crafting grid.
    static JsonArray rows(int width, int height, IntFunction<Integer> itemAt) {
        JsonArray rows = new JsonArray();
        for (int y = 0; y < height; y++) {
            JsonArray row = new JsonArray();
            for (int x = 0; x < width; x++) {
                row.add(itemAt.apply(y * width + x));
            }
            rows.add(row);
        }
        return rows;
    }
}

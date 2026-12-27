package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.function.LongFunction;
import java.util.function.ToIntFunction;

final class BlockDrops {
    private static final int SAMPLES = 256;

    private BlockDrops() {
    }

    // Sample the same sequence for each block. A single roll misses alternatives such as flint from gravel.
    static <T> JsonArray sample(LongFunction<List<T>> roll, ToIntFunction<T> itemId) {
        Random seeds = new Random(1L);
        var ids = new LinkedHashSet<Integer>();
        for (int i = 0; i < SAMPLES; i++) {
            for (T stack : roll.apply(seeds.nextLong())) {
                int id = itemId.applyAsInt(stack);
                if (id != 0) ids.add(id);
            }
        }
        JsonArray result = new JsonArray();
        ids.forEach(result::add);
        return result;
    }
}

package dev.u9g.minecraftdatagenerator.generators;

//? if >=1.10.2 <1.13 {
/*import com.google.gson.JsonArray;
*///?}
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
//? if >=1.10.2 <1.13 {
/*import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
*///?}
//? if >=1.10.2 <1.12.2 {
/*import dev.u9g.minecraftdatagenerator.mixin.ShapedRecipeTypeAccessor;
import dev.u9g.minecraftdatagenerator.mixin.ShapelessRecipeTypeAccessor;
*///?}
//? if >=1.10.2 <1.13 {
/*import dev.u9g.minecraftdatagenerator.util.Registries;
*///?}
//? if >=1.10.2 {
import net.minecraft.item.Item;
//?}
//? if >=1.10.2 <1.13 {
/*import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
*///?}
//? if 1.12.2 {
/*import net.minecraft.recipe.Ingredient;
*///?}
//? if >=1.10.2 <1.13 {
/*import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ShapedRecipeType;
import net.minecraft.recipe.ShapelessRecipeType;
*///?}
//? if >=1.11.2 <1.13 {
/*import net.minecraft.util.collection.DefaultedList;
*///?}
//? if >=1.10.2 <1.13 {
/*import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
*///?}
//? if >=1.13 {
import net.minecraft.util.registry.Registry;
//?}

public class RecipeDataGenerator implements IDataGenerator {
    //? if >=1.10.2 <1.13 {
    /*private static final int WILDCARD_DAMAGE = 32767;
    *///?} elif >=1.13 {

    private static int getRawIdFor(Item item) {
        return Registry.ITEM.getRawId(item);
    }
    //?}

    @Override
    public String getDataName() {
        return "recipes";
    }

    @Override
    public JsonElement generateDataJson() {
    //? if <1.10.2 {
        /*return JsonNull.INSTANCE;
    }

    @Override
    public boolean isEnabled() {
        return false; // TODO: Implement this
    }
    *///?}
//? if <1.8.9 {
/*}
*///?} elif >=1.8.9 <1.10.2 {
/*}
*///?}
        //? if >=1.10.2 <1.13 {
        /*Map<Integer, JsonArray> recipesByResult = new TreeMap<>();
        *///?}
        //? if >=1.10.2 <1.12.2 {
        /*for (RecipeType recipe : RecipeDispatcher.getInstance().getAllRecipes()) {
        *///?} elif 1.12.2 {
        /*for (RecipeType recipe : RecipeDispatcher.REGISTRY) {
        *///?}
            //? if >=1.10.2 <1.13 {
            /*ItemStack output = recipe.getOutput();
            *///?}
            //? if >=1.10.2 <1.12.2 {
            /*if (isEmpty(output)) continue;
            JsonObject json;
            *///?} elif 1.12.2 {
            /*if (output.isEmpty()) continue;
            List<JsonObject> generated;
            *///?}
            //? if >=1.10.2 <1.13 {
            /*// Subclasses (map extending) compute their real output at craft time.
            if (recipe.getClass() == ShapedRecipeType.class) {
            *///?}
                //? if >=1.10.2 <1.12.2 {
                /*json = generateShaped((ShapedRecipeType) recipe);
                *///?} elif 1.12.2 {
                /*generated = generateShaped((ShapedRecipeType) recipe);
                *///?}
            //? if >=1.10.2 <1.13 {
            /*} else if (recipe.getClass() == ShapelessRecipeType.class) {
            *///?}
                //? if >=1.10.2 <1.12.2 {
                /*json = generateShapeless((ShapelessRecipeType) recipe);
                *///?} elif 1.12.2 {
                /*generated = generateShapeless((ShapelessRecipeType) recipe);
                *///?}
            //? if >=1.10.2 <1.13 {
            /*} else {
                continue;
            }
            int resultId = Registries.ITEMS.getRawId(output.getItem());
            *///?}
            //? if >=1.10.2 <1.12.2 {
            /*recipesByResult.computeIfAbsent(resultId, k -> new JsonArray()).add(json);
            *///?} elif 1.12.2 {
            /*recipesByResult.computeIfAbsent(resultId, k -> new JsonArray());
            for (JsonObject json : generated) recipesByResult.get(resultId).add(json);
            *///?}
    //? if >=1.10.2 <1.13 {
    /*}
        JsonObject result = new JsonObject();
        recipesByResult.forEach((id, recipes) -> result.add(id.toString(), recipes));
        return result;
    }

    *///?}
    //? if >=1.10.2 <1.12.2 {
    /*private static JsonObject generateShaped(ShapedRecipeType recipe) {
        ShapedRecipeTypeAccessor accessor = (ShapedRecipeTypeAccessor) recipe;
        int width = accessor.getWidth();
        int height = accessor.getHeight();
        ItemStack[] ingredients = accessor.getIngredients();
        // Crafting leaves each ingredient's recipe remainder in its slot (milk bucket leaves a bucket).
        JsonArray inShape = new JsonArray();
        JsonArray outShape = new JsonArray();
        boolean hasRemainder = false;
        for (int y = 0; y < height; y++) {
            JsonArray row = new JsonArray();
            JsonArray outRow = new JsonArray();
            for (int x = 0; x < width; x++) {
                ItemStack stack = ingredients[y * width + x];
                row.add(cellFor(stack));
                Item remainder = isEmpty(stack) ? null : stack.getItem().getRecipeRemainder();
                hasRemainder |= remainder != null;
                outRow.add(remainder == null ? JsonNull.INSTANCE : new JsonPrimitive(Registries.ITEMS.getRawId(remainder)));
            }
            inShape.add(row);
            outShape.add(outRow);
        }
        JsonObject json = new JsonObject();
        json.add("inShape", inShape);
        if (hasRemainder) json.add("outShape", outShape);
        json.add("result", resultFor(recipe.getOutput()));
        return json;
    }

    private static JsonObject generateShapeless(ShapelessRecipeType recipe) {
        JsonArray ingredients = new JsonArray();
        for (ItemStack stack : ((ShapelessRecipeTypeAccessor) recipe).getStacks()) {
            if (!isEmpty(stack)) ingredients.add(cellFor(stack));
        }
        JsonObject json = new JsonObject();
        json.add("ingredients", ingredients);
        json.add("result", resultFor(recipe.getOutput()));
        return json;
    *///?} elif 1.12.2 {
    /*private static List<JsonObject> generateShaped(ShapedRecipeType recipe) {
        int width = recipe.method_14272();
        int height = recipe.method_14273();
        List<List<Alternative>> slots = new ArrayList<>();
        for (Ingredient ingredient : recipe.method_14252()) slots.add(alternativesFor(ingredient));
        List<JsonObject> recipes = new ArrayList<>();
        for (List<Alternative> cells : cartesianProduct(slots)) {
            // Crafting leaves each ingredient's recipe remainder in its slot (milk bucket leaves a bucket).
            JsonArray inShape = new JsonArray();
            JsonArray outShape = new JsonArray();
            boolean hasRemainder = false;
            for (int y = 0; y < height; y++) {
                JsonArray row = new JsonArray();
                JsonArray outRow = new JsonArray();
                for (int x = 0; x < width; x++) {
                    Alternative cell = cells.get(y * width + x);
                    row.add(cell.json);
                    Item remainder = cell.item == null ? null : cell.item.getRecipeRemainder();
                    hasRemainder |= remainder != null;
                    outRow.add(remainder == null ? JsonNull.INSTANCE : new JsonPrimitive(Registries.ITEMS.getRawId(remainder)));
                }
                inShape.add(row);
                outShape.add(outRow);
            }
            JsonObject json = new JsonObject();
            json.add("inShape", inShape);
            if (hasRemainder) json.add("outShape", outShape);
            json.add("result", resultFor(recipe.getOutput()));
            recipes.add(json);
        }
        return recipes;
    }

    private static List<JsonObject> generateShapeless(ShapelessRecipeType recipe) {
        List<List<Alternative>> slots = new ArrayList<>();
        for (Ingredient ingredient : recipe.method_14252()) {
            List<Alternative> alternatives = alternativesFor(ingredient);
            if (alternatives.get(0).item != null) slots.add(alternatives);
        }
        List<JsonObject> recipes = new ArrayList<>();
        for (List<Alternative> cells : cartesianProduct(slots)) {
            JsonArray ingredients = new JsonArray();
            for (Alternative cell : cells) ingredients.add(cell.json);
            JsonObject json = new JsonObject();
            json.add("ingredients", ingredients);
            json.add("result", resultFor(recipe.getOutput()));
            recipes.add(json);
        }
        return recipes;
    *///?}
    //? if >=1.10.2 <1.13 {
    /*}

    private static JsonObject resultFor(ItemStack output) {
        JsonObject result = new JsonObject();
        result.addProperty("id", Registries.ITEMS.getRawId(output.getItem()));
        result.addProperty("metadata", output.getDamage());
    *///?}
        //? if 1.10.2 {
        /*result.addProperty("count", output.count);
        *///?} elif >=1.11.2 <1.13 {
        /*result.addProperty("count", output.getCount());
        *///?}
    //? if >=1.10.2 <1.13 {
    /*return result;
    }

    *///?}
    //? if 1.12.2 {
    /*// An ingredient is a list of accepted stacks. A bare id means any metadata of that item;
    // it is used when the stacks cover every variant of one item, matching how vanilla
    // accepts each slot independently (mixed plank types craft a crafting table).
    private static List<Alternative> alternativesFor(Ingredient ingredient) {
        ItemStack[] stacks = ingredient.method_14244();
        List<Alternative> alternatives = new ArrayList<>();
        if (stacks.length == 0) {
            alternatives.add(new Alternative(JsonNull.INSTANCE, null));
            return alternatives;
        }
        Item item = stacks[0].getItem();
        boolean sameItem = true;
        Set<Integer> damages = new HashSet<>();
        for (ItemStack stack : stacks) {
            sameItem &= stack.getItem() == item;
            damages.add(stack.getDamage());
        }
        if (sameItem && (damages.contains(WILDCARD_DAMAGE) || damages.containsAll(variantsOf(item)))) {
            alternatives.add(new Alternative(new JsonPrimitive(Registries.ITEMS.getRawId(item)), item));
            return alternatives;
        }
        for (ItemStack stack : stacks) alternatives.add(new Alternative(cellFor(stack), stack.getItem()));
        return alternatives;
    }

    // One accepted stack of an ingredient; item is null for an empty slot.
    private static final class Alternative {
        final JsonElement json;
        final Item item;

        Alternative(JsonElement json, Item item) {
            this.json = json;
            this.item = item;
        }
    }

    *///?}
    //? if >=1.10.2 <1.13 {
    /*private static JsonElement cellFor(ItemStack stack) {
    *///?}
        //? if >=1.10.2 <1.12.2 {
        /*if (isEmpty(stack)) return JsonNull.INSTANCE;
        *///?}
    //? if >=1.10.2 <1.13 {
    /*int id = Registries.ITEMS.getRawId(stack.getItem());
        if (stack.getDamage() == WILDCARD_DAMAGE || variantsOf(stack.getItem()).size() <= 1 && stack.getDamage() == 0) {
            return new JsonPrimitive(id);
        }
        JsonObject cell = new JsonObject();
        cell.addProperty("id", id);
        cell.addProperty("metadata", stack.getDamage());
        return cell;
    }

    *///?}
    //? if >=1.10.2 <1.13 {
    /*// A bare item ID matches all metadata values.
    private static Set<Integer> variantsOf(Item item) {
    *///?}
        //? if 1.10.2 {
        /*List<ItemStack> stacks = new ArrayList<>();
        item.appendItemStacks(item, ItemGroup.SEARCH, stacks);
        *///?} elif 1.11.2 {
        /*DefaultedList<ItemStack> stacks = DefaultedList.of();
        item.method_13648(item, ItemGroup.SEARCH, stacks);
        *///?} elif 1.12.2 {
        /*DefaultedList<ItemStack> stacks = DefaultedList.of();
        item.appendToItemGroup(ItemGroup.SEARCH, stacks);
        *///?}
    //? if >=1.10.2 <1.13 {
    /*Set<Integer> variants = new HashSet<>();
        for (ItemStack stack : stacks) variants.add(stack.getDamage());
        return variants;
    }

    *///?}
//? if 1.10.2 {
/*private static boolean isEmpty(ItemStack stack) {
        return stack == null;
    }
}
*///?} elif 1.11.2 {
/*private static boolean isEmpty(ItemStack stack) {
        return stack == null || stack.isEmpty();
    }
}
*///?} elif 1.12.2 {
/*private static <T> List<List<T>> cartesianProduct(List<List<T>> slots) {
        List<List<T>> combinations = new ArrayList<>();
        combinations.add(new ArrayList<>());
        for (List<T> alternatives : slots) {
            List<List<T>> next = new ArrayList<>();
            for (List<T> prefix : combinations) {
                for (T alternative : alternatives) {
                    List<T> extended = new ArrayList<>(prefix);
                    extended.add(alternative);
                    next.add(extended);
                }
            }
            combinations = next;
        }
        return combinations;
    }
}
*///?}
//? if >=1.13 {

        return JsonNull.INSTANCE;
    }

    @Override
    public boolean isEnabled() {
        return false; // TODO: Implement this
    }
}
//?}

package dev.u9g.minecraftdatagenerator.generators;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RecipeDataGenerator implements IDataGenerator {

    @Override
    public String getDataName() {
        return "recipes";
    }

    @Override
    public JsonElement generateDataJson() {
        var slotContext = SlotDisplayContext.fromLevel(DGU.getWorld());
        JsonObject finalObj = new JsonObject();
        Multimap<Integer, JsonObject> recipes = ArrayListMultimap.create();
        for (RecipeHolder<?> recipeE : Objects.requireNonNull(DGU.getWorld()).getServer().getRecipeManager().getRecipes()) {
            Recipe<?> recipe = recipeE.value();
            if (recipe instanceof ShapedRecipe sr) {
                generateShapedRecipe(finalObj, sr, 0);
            } else if (recipe instanceof ShapelessRecipe sl) {
                var ingredients = new JsonArray();
                var displays = sl.display();
                if (!displays.isEmpty() && displays.get(0) instanceof ShapelessCraftingRecipeDisplay shapelessDisplay) {
                    for (SlotDisplay slotDisplay : shapelessDisplay.ingredients()) {
                        var itemStack = slotDisplay.resolveForFirstStack(slotContext);
                        if (!itemStack.isEmpty()) {
                            ingredients.add(Item.getId(itemStack.getItem()));
                        }
                    }
                }
                var rootRecipeObject = new JsonObject();
                rootRecipeObject.add("ingredients", ingredients);
                var result = sl.assemble(CraftingInput.EMPTY);
                int resultId = Item.getId(result.getItem());
                var resultObject = new JsonObject();
                resultObject.addProperty("id", resultId);
                resultObject.addProperty("count", result.getCount());
                rootRecipeObject.add("result", resultObject);
                recipes.put(resultId, rootRecipeObject);
            }
        }
        recipes.forEach((a, b) -> {
            if (!finalObj.has(a.toString())) {
                finalObj.add(a.toString(), new JsonArray());
            }
            finalObj.get(a.toString()).getAsJsonArray().add(b);
        });
        return finalObj;
    }

    private void generateShapedRecipe(JsonObject finalObj, ShapedRecipe sr, int n) {
        boolean hasIncremented = false;
        var ingredients = sr.getIngredients();
        List<Integer> ingr = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (i >= ingredients.size()) {
                ingr.add(null);
                continue;
            }
            var stacks = ingredients.get(i);
            if (stacks.isEmpty()) {
                ingr.add(null);
                continue;
            }
            var matchingList = stacks.get().items().toList();
            if (matchingList.isEmpty()) {
                ingr.add(null);
                continue;
            } else {
                // we already have matchingList from above
                if (matchingList.size() > n) {
                    ingr.add(Item.getId(matchingList.get(n).value()));
                } else {
                    ingr.add(Item.getId(matchingList.get(0).value()));
                }
                if (matchingList.size() - 1 > n && !hasIncremented) {
                    generateShapedRecipe(finalObj, sr, n+1);
                    hasIncremented = true;
                }
            }
        }

        JsonArray inShape = new JsonArray();

        var iter = ingr.iterator();
        for (int y = 0; y < sr.getHeight(); y++) {
            var jsonRow = new JsonArray();
            for (int z = 0; z < sr.getWidth(); z++) {
                jsonRow.add(iter.next());
            }
            inShape.add(jsonRow);
        }

        JsonObject finalRecipe = new JsonObject();
        finalRecipe.add("inShape", inShape);

        var result = sr.assemble(CraftingInput.EMPTY);
        int resultId = Item.getId(result.getItem());
        var resultObject = new JsonObject();
        resultObject.addProperty("id", resultId);
        resultObject.addProperty("count", result.getCount());
        finalRecipe.add("result", resultObject);

        String id = Integer.toString(resultId);

        if (!finalObj.has(id)) {
            finalObj.add(id, new JsonArray());
        }
        finalObj.get(id).getAsJsonArray().add(finalRecipe);
    }
}

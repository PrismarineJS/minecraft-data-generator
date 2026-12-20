package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if <1.13 {
/*import dev.u9g.minecraftdatagenerator.util.Registries;
*///?}
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
//? if >=1.13 {
import net.minecraft.item.ItemStack;
//?}
//? if >=1.8.9 {
import net.minecraft.util.Identifier;
//?}
//? if >=1.13 {
import net.minecraft.util.registry.Registry;
//?}

import java.util.Objects;

public class FoodsDataGenerator implements IDataGenerator {
    //? if <1.13 {
    /*public static JsonObject generateFoodDescriptor(FoodItem foodItem) {
    *///?} else {
    public static JsonObject generateFoodDescriptor(Registry<Item> registry, FoodItem foodItem) {
    //?}
        JsonObject foodDesc = new JsonObject();
        //? if <1.8.9 {
        /*String registryKey = Registries.ITEMS.getId(foodItem);

        foodDesc.addProperty("id", Registries.ITEMS.getRawId(foodItem));
        foodDesc.addProperty("name", Objects.requireNonNull(registryKey).replace("minecraft:", ""));
        *///?} elif >=1.8.9 <1.13 {
        /*Identifier registryKey = Registries.ITEMS.getIdentifier(foodItem);

        foodDesc.addProperty("id", Registries.ITEMS.getRawId(foodItem));
        foodDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        *///?} else {
        Identifier registryKey = registry.getId(foodItem);

        foodDesc.addProperty("id", registry.getRawId(foodItem));
        foodDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        //?}

        foodDesc.addProperty("stackSize", foodItem.getMaxCount());
        //? if <1.11.2 {
        /*foodDesc.addProperty("displayName", foodItem.getDisplayName(DGU.stackFor(foodItem)));
        float foodPoints = foodItem.getHungerPoints(DGU.stackFor(foodItem));
        float saturationRatio = foodItem.getSaturation(DGU.stackFor(foodItem)) * 2.0F;
        *///?} elif >=1.11.2 <1.13 {
        /*foodDesc.addProperty("displayName", DGU.translateText(foodItem.getTranslationKey()));
        float foodPoints = foodItem.getHungerPoints(DGU.stackFor(foodItem));
        float saturationRatio = foodItem.getSaturation(DGU.stackFor(foodItem)) * 2.0F;
        *///?} else {
        foodDesc.addProperty("displayName", DGU.translateText(foodItem.getTranslationKey()));
        float foodPoints = foodItem.getHungerPoints(getDefaultStack(foodItem));
        float saturationRatio = foodItem.getSaturation(getDefaultStack(foodItem)) * 2.0F;
        //?}
        float saturation = foodPoints * saturationRatio;

        foodDesc.addProperty("foodPoints", foodPoints);
        foodDesc.addProperty("saturation", saturation);

        foodDesc.addProperty("effectiveQuality", foodPoints + saturation);
        foodDesc.addProperty("saturationRatio", saturationRatio);
        return foodDesc;
    }

    //? if >=1.13 {
    private static ItemStack getDefaultStack(FoodItem foodItem) {
        return new ItemStack(foodItem);
    }

    //?}
    @Override
    public String getDataName() {
        return "foods";
    }

    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.13 {
        /*for (Item item : Registries.ITEMS) {
        *///?} else {
        Registry<Item> itemRegistry = Registry.ITEM;
        for (Item item : (Iterable<Item>) itemRegistry) {
        //?}
            if (item instanceof FoodItem) {
                //? if <1.13 {
                /*resultsArray.add(generateFoodDescriptor((FoodItem) item));
                *///?} else {
                resultsArray.add(generateFoodDescriptor(itemRegistry, (FoodItem) item));
                //?}
            }
        }
        return resultsArray;
    }
}

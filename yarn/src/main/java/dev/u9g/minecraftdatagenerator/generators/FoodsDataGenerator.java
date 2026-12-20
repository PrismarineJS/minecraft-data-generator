package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if >=1.15 <1.20.5 {
/*import net.minecraft.item.FoodComponent;
*///?} elif >=1.20.5 {
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
//?}
import net.minecraft.item.Item;
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
import net.minecraft.util.Identifier;
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}

import java.util.Objects;

public class FoodsDataGenerator implements IDataGenerator {
    public static JsonObject generateFoodDescriptor(Registry<Item> registry, Item foodItem) {
        JsonObject foodDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = registry.getId(foodItem);
        *///?} else {
        Identifier registryKey = registry.getKey(foodItem).orElseThrow().getValue();
        //?}

        foodDesc.addProperty("id", registry.getRawId(foodItem));
        //? if <1.15 {
        /*foodDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());

        foodDesc.addProperty("stackSize", foodItem.getMaxAmount());
        *///?} elif 1.15 {
        /*foodDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());

        foodDesc.addProperty("stackSize", foodItem.getMaxCount());
        *///?} else {
        foodDesc.addProperty("name", registryKey.getPath());

        foodDesc.addProperty("stackSize", foodItem.getMaxCount());
        //?}
        foodDesc.addProperty("displayName", DGU.translateText(foodItem.getTranslationKey()));

        //? if <1.15 {
        /*var foodSettings = Objects.requireNonNull(foodItem.getFoodSetting());
        float foodPoints = foodSettings.getHunger();
        float saturationRatio = foodSettings.getSaturationModifier() * 2.0F;
        float saturation = foodPoints * saturationRatio;
        *///?} elif >=1.15 <1.20.5 {
        /*FoodComponent foodComponent = Objects.requireNonNull(foodItem.getFoodComponent());
        float foodPoints = foodComponent.getHunger();
        float saturationRatio = foodComponent.getSaturationModifier() * 2.0F;
        float saturation = foodPoints * saturationRatio;
        *///?} else {
        FoodComponent foodComponent = Objects.requireNonNull(foodItem.getComponents().get(DataComponentTypes.FOOD));
        float foodPoints = foodComponent.nutrition();
        float saturation = foodComponent.saturation();
        float saturationRatio = saturation / foodPoints;
        //?}

        foodDesc.addProperty("foodPoints", foodPoints);
        foodDesc.addProperty("saturation", saturation);

        foodDesc.addProperty("effectiveQuality", foodPoints + saturation);
        foodDesc.addProperty("saturationRatio", saturationRatio);
        return foodDesc;
    }

    @Override
    public String getDataName() {
        return "foods";
    }

    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.20 {
        /*Registry<Item> itemRegistry = Registry.ITEM;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        *///?} else {
        Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM);
        //?}
        itemRegistry.stream()
                //? if <1.20.5 {
                /*.filter(Item::isFood)
                *///?} else {
                .filter(i -> i.getComponents().contains(DataComponentTypes.FOOD))
                //?}
                .forEach(food -> resultsArray.add(generateFoodDescriptor(itemRegistry, food)));
        return resultsArray;
    }
}

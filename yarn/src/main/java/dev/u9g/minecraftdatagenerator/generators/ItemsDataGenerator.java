package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if >=1.21 {
import com.google.gson.JsonPrimitive;
//?}
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if <1.20.5 {
/*import net.minecraft.enchantment.EnchantmentTarget;
*///?} elif 1.20.5 {
/*import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
*///?} else {
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
//?}
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
//? if 1.20.5 {
/*import net.minecraft.registry.BuiltinRegistries;
*///?}
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
//? if >=1.20.5 {
import net.minecraft.registry.entry.RegistryEntry;
//?}
//? if 1.20.5 {
/*import net.minecraft.registry.tag.TagKey;
*///?}
import net.minecraft.util.Identifier;
//? if <1.16 {
/*import net.minecraft.util.registry.Registry;

import java.util.*;
*///?} elif >=1.16 <1.20 {
/*import net.minecraft.util.registry.Registry;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
*///?} elif >=1.20 <1.20.5 {
/*import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
*///?} elif 1.20.5 {
/*import java.util.*;
*///?} else {

import java.util.List;
import java.util.Objects;
//?}
import java.util.stream.Collectors;

public class ItemsDataGenerator implements IDataGenerator {

    private static List<Item> calculateItemsToRepairWith(Registry<Item> itemRegistry, Item sourceItem) {
        //? if <1.15 {
        /*ItemStack sourceItemStack = DGU.stackFor(sourceItem);
        *///?} elif 1.15 {
        /*ItemStack sourceItemStack = DGU.asStack(sourceItem);
        *///?} elif 1.16 {
        /*ItemStack sourceItemStack = sourceItem.getStackForRender();
        *///?} else {
        ItemStack sourceItemStack = sourceItem.getDefaultStack();
        //?}
        return itemRegistry.stream()
                //? if <1.15 {
                /*.filter(otherItem -> sourceItem.canRepair(sourceItemStack, DGU.stackFor(otherItem)))
                *///?} elif 1.15 {
                /*.filter(otherItem -> sourceItem.canRepair(sourceItemStack, DGU.asStack(otherItem)))
                *///?} elif 1.16 {
                /*.filter(otherItem -> sourceItem.canRepair(sourceItemStack, otherItem.getStackForRender()))
                *///?} elif >=1.17 <1.21.3 {
                /*.filter(otherItem -> sourceItem.canRepair(sourceItemStack, otherItem.getDefaultStack()))
                *///?} else {
                .filter(otherItem -> sourceItemStack.canRepairWith(otherItem.getDefaultStack()))
                //?}
                .collect(Collectors.toList());
    }
    //? if <1.20.5 {
    /*private static Set<String> getApplicableEnchantmentTargets(Item sourceItem) {
        return Arrays.stream(EnchantmentTarget.values())
                .filter(target -> target.isAcceptableItem(sourceItem))
                .map(EnchantmentsDataGenerator::getEnchantmentTargetName)
                .sorted()
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    *///?} elif 1.20.5 {
    /*private static Set<String> getApplicableEnchantmentTargets(RegistryEntry<Item> sourceItem) {
        return DGU.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).stream()
                .map(Enchantment::getApplicableItems)
                .filter(sourceItem::isIn)
                .map(EnchantmentsDataGenerator::getEnchantmentTargetName)
                .sorted()
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    *///?}

    public static JsonObject generateItem(Registry<Item> itemRegistry, Item item) {
        JsonObject itemDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = itemRegistry.getId(item);
        *///?} else {
        Identifier registryKey = itemRegistry.getKey(item).orElseThrow().getValue();
        //?}

        itemDesc.addProperty("id", itemRegistry.getRawId(item));
        //? if <1.16 {
        /*itemDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());

        *///?} elif >=1.16 <1.18 {
        /*itemDesc.addProperty("name", registryKey.getPath());

        *///?}
        //? if >=1.19-alpha.19 {
        itemDesc.addProperty("name", registryKey.getPath());

        //?}
        itemDesc.addProperty("displayName", DGU.translateText(item.getTranslationKey()));
        //? if <1.15 {
        /*itemDesc.addProperty("stackSize", item.getMaxAmount());
        *///?} elif >=1.15 <1.18 {
        /*itemDesc.addProperty("stackSize", item.getMaxCount());
        *///?} elif 1.18 {
        /*itemDesc.addProperty("name", registryKey.getPath());

        itemDesc.addProperty("stackSize", item.getMaxCount());
        *///?} else {
        itemDesc.addProperty("stackSize", item.getMaxCount());
        //?}

        JsonArray enchantCategoriesArray = new JsonArray();
        //? if <1.18 {
        /*getApplicableEnchantmentTargets(item).forEach(enchantCategoriesArray::add);
        if (!enchantCategoriesArray.isEmpty()) {
        *///?} elif 1.18 {
        /*getApplicableEnchantmentTargets(item).forEach(enchantCategoriesArray::add);

        if (item.isDamageable()) itemDesc.addProperty("maxDurability", item.getMaxDamage());
        if (!enchantCategoriesArray.isEmpty()) {
        *///?} elif >=1.19-alpha.19 <1.20.5 {
        /*getApplicableEnchantmentTargets(item).forEach(enchantCategoriesArray::add);
        if (!enchantCategoriesArray.isEmpty()) {
        *///?} elif 1.20.5 {
        /*getApplicableEnchantmentTargets(itemRegistry.getEntry(item)).forEach(enchantCategoriesArray::add);
        if (!enchantCategoriesArray.isEmpty()) {
        *///?} elif 1.21 {
        /*Registry<Enchantment> enchants = DGU.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);
        for (Enchantment enchant : enchants) {
            if (enchant.getApplicableItems().contains(item.getRegistryEntry())) {
                String enchantTarget = enchant.getApplicableItems().getTagKey().get().id().getPath().split("/")[1];
                if (!enchantCategoriesArray.contains(new JsonPrimitive(enchantTarget))) {
                    enchantCategoriesArray.add(enchantTarget);
                }
            }
        }
        if (enchantCategoriesArray.size() > 0) {
        *///?} else {
        DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).stream()
                .map(Enchantment::getApplicableItems)
                .filter(applicableItems -> applicableItems.contains(itemRegistry.getEntry(item)))
                .map(EnchantmentsDataGenerator::getEnchantmentTargetName)
                .distinct()
                .forEach(enchantCategoriesArray::add);

        if (enchantCategoriesArray.size() > 0) {
        //?}
            itemDesc.add("enchantCategories", enchantCategoriesArray);
        }

        //? if <1.15 {
        /*if (item.canDamage()) {
        *///?} elif >=1.15 <1.20.5 {
        /*if (item.isDamageable()) {
        *///?} else {
        if (item.getComponents().contains(DataComponentTypes.DAMAGE)) {
        //?}
            List<Item> repairWithItems = calculateItemsToRepairWith(itemRegistry, item);

            JsonArray fixedWithArray = new JsonArray();
            for (Item repairWithItem : repairWithItems) {
            //? if <1.16 {
            /*Identifier repairWithName = itemRegistry.getId(repairWithItem);
                fixedWithArray.add(Objects.requireNonNull(repairWithName).getPath());
            }
            if (!fixedWithArray.isEmpty()) {
            *///?} elif >=1.16 <1.21 {
            /*Identifier repairWithName = itemRegistry.getKey(repairWithItem).orElseThrow().getValue();
                fixedWithArray.add(repairWithName.getPath());
            }
            if (!fixedWithArray.isEmpty()) {
            *///?} else {
                Identifier repairWithName = itemRegistry.getKey(repairWithItem).orElseThrow().getValue();
                fixedWithArray.add(repairWithName.getPath());
            }
            if (fixedWithArray.size() > 0) {
            //?}
                itemDesc.add("repairWith", fixedWithArray);
            }
            //? if <1.15 {
            /*int maxDurability = item.getMaxAmount();
            *///?} elif >=1.15 <1.18 {
            /*int maxDurability = item.getMaxDamage();
            *///?}
            //? if <1.18 {
            /*itemDesc.addProperty("maxDurability", maxDurability);
            *///?}
//? if >=1.19-alpha.19 {

//?}
            //? if >=1.19-alpha.19 <1.20.5 {
            /*int maxDurability = item.getMaxDamage();
            *///?} elif >=1.20.5 {
            int maxDurability = Objects.requireNonNull(item.getComponents().get(DataComponentTypes.MAX_DAMAGE));
            //?}
            //? if >=1.19-alpha.19 {
            itemDesc.addProperty("maxDurability", maxDurability);
            //?}
        }
        return itemDesc;
    }

    @Override
    public String getDataName() {
        return "items";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultArray = new JsonArray();
        //? if <1.20 {
        /*Registry<Item> itemRegistry = Registry.ITEM;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        *///?} else {
        Registry<Item> itemRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ITEM);
        //?}
        itemRegistry.stream().forEach(item -> resultArray.add(generateItem(itemRegistry, item)));
        return resultArray;
    }
}

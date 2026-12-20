package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
//? if <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public class EnchantmentsDataGenerator implements IDataGenerator {
    //? if >=26.2 {
    private static String getRarityName(int weight) {
        return switch (weight) {
            case 10 -> "common";
            case 5 -> "uncommon";
            case 2 -> "rare";
            case 1 -> "very_rare";
            default -> null;
        };
    }

    //?}
    public static String getEnchantmentTargetName(HolderSet<Item> target) {
        TagKey<Item> tagKey = target.unwrapKey().orElseThrow();
        return tagKey.location().getPath().split("/")[1];
    }

    private static boolean isEnchantmentInTag(Enchantment enchantment, String tag) {
        return DGU.getWorld()
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                //? if <1.21.11 {
                /*.getOrThrow(TagKey.create(Registries.ENCHANTMENT, ResourceLocation.parse(tag)))
                *///?} else {
                .getOrThrow(TagKey.create(Registries.ENCHANTMENT, Identifier.parse(tag)))
                //?}
                .stream()
                .anyMatch(enchantmentRegistryEntry -> enchantmentRegistryEntry.value() == enchantment);
    }

    //Equation enchantment costs follow is a * level + b, so we can easily retrieve a and b by passing zero level
    private static JsonObject generateEnchantmentMinPowerCoefficients(Enchantment enchantment) {
        // The definition stores base + perLevelAboveFirst * (level - 1).
        Enchantment.Cost cost = enchantment.definition().minCost();
        int a = cost.perLevelAboveFirst();
        int b = cost.base() - a;

        JsonObject resultObject = new JsonObject();
        resultObject.addProperty("a", a);
        resultObject.addProperty("b", b);
        return resultObject;
    }

    private static JsonObject generateEnchantmentMaxPowerCoefficients(Enchantment enchantment) {
        Enchantment.Cost cost = enchantment.definition().maxCost();
        int a = cost.perLevelAboveFirst();
        int b = cost.base() - a;

        JsonObject resultObject = new JsonObject();
        resultObject.addProperty("a", a);
        resultObject.addProperty("b", b);
        return resultObject;
    }

    public static JsonObject generateEnchantment(Registry<Enchantment> registry, Enchantment enchantment) {
        JsonObject enchantmentDesc = new JsonObject();
        //? if <1.21.11 {
        /*ResourceLocation registryKey = registry.getKey(enchantment);
        *///?} else {
        Identifier registryKey = registry.getKey(enchantment);
        //?}

        enchantmentDesc.addProperty("id", registry.getId(enchantment));
        enchantmentDesc.addProperty("name", registryKey.getPath());
        enchantmentDesc.addProperty("displayName", enchantment.description().getString());

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaxLevel());
        enchantmentDesc.add("minCost", generateEnchantmentMinPowerCoefficients(enchantment));
        enchantmentDesc.add("maxCost", generateEnchantmentMaxPowerCoefficients(enchantment));

        enchantmentDesc.addProperty("treasureOnly", isEnchantmentInTag(enchantment, "treasure"));

        enchantmentDesc.addProperty("curse", isEnchantmentInTag(enchantment, "curse"));

        List<Enchantment> incompatibleEnchantments = registry.stream()
                .filter(other -> {
                    Holder<Enchantment> enchantmentEntry = registry.wrapAsHolder(enchantment);
                    Holder<Enchantment> otherEntry = registry.wrapAsHolder(other);
                    return !Enchantment.areCompatible(enchantmentEntry, otherEntry);
                })
                .filter(other -> other != enchantment)
                .toList();

        JsonArray excludes = new JsonArray();
        for (Enchantment excludedEnchantment : incompatibleEnchantments) {
            //? if <1.21.11 {
            /*ResourceLocation otherKey = registry.getKey(excludedEnchantment);
            *///?} else {
            Identifier otherKey = registry.getKey(excludedEnchantment);
            //?}
            excludes.add(otherKey.getPath());
        }
        enchantmentDesc.add("exclude", excludes);
        enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.definition().supportedItems()));
        //? if <26.2 {
        /*enchantmentDesc.addProperty("weight", enchantment.definition().weight());
        *///?} else {
        JsonArray supportedItems = new JsonArray();
        Registry<Item> itemRegistry = DGU.getWorld().registryAccess().lookupOrThrow(Registries.ITEM);
        itemRegistry.forEach(item -> {
            if (enchantment.canEnchant(item.getDefaultInstance())) {
                supportedItems.add(itemRegistry.getKey(item).getPath());
            }
        });
        enchantmentDesc.add("supportedItems", supportedItems);
        int weight = enchantment.definition().weight();
        enchantmentDesc.addProperty("weight", weight);
        String rarity = getRarityName(weight);
        if (rarity != null) {
            enchantmentDesc.addProperty("rarity", rarity);
        }
        //?}
        enchantmentDesc.addProperty("tradeable", isEnchantmentInTag(enchantment, "tradeable"));
        enchantmentDesc.addProperty("discoverable", isEnchantmentInTag(enchantment, "on_random_loot"));

        return enchantmentDesc;
    }

    @Override
    public String getDataName() {
        return "enchantments";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        Registry<Enchantment> enchantmentRegistry = DGU.getWorld().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        enchantmentRegistry.stream()
                .forEach(enchantment -> resultsArray.add(generateEnchantment(enchantmentRegistry, enchantment)));
        return resultsArray;
    }
}

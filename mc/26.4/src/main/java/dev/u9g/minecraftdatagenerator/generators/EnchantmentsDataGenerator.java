package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public class EnchantmentsDataGenerator implements IDataGenerator {
    private static String getRarityName(int weight) {
        return switch (weight) {
            case 10 -> "common";
            case 5 -> "uncommon";
            case 2 -> "rare";
            case 1 -> "very_rare";
            default -> null;
        };
    }

    public static String getEnchantmentTargetName(HolderSet<Item> target) {
        TagKey<Item> tagKey = target.unwrapKey().orElseThrow();
        return tagKey.location().getPath().split("/")[1];
    }

    private static JsonObject generateCost(Enchantment.Cost cost) {
        // minecraft-data represents cost as a * level + b.
        JsonObject result = new JsonObject();
        result.addProperty("a", cost.perLevelAboveFirst());
        result.addProperty("b", cost.calculate(0));
        return result;
    }

    public static JsonObject generateEnchantment(Registry<Enchantment> registry, Enchantment enchantment) {
        JsonObject enchantmentDesc = new JsonObject();
        Identifier registryKey = registry.getKey(enchantment);
        Holder<Enchantment> enchantmentEntry = registry.wrapAsHolder(enchantment);

        enchantmentDesc.addProperty("id", registry.getId(enchantment));
        enchantmentDesc.addProperty("name", registryKey.getPath());
        enchantmentDesc.addProperty("displayName", enchantment.description().getString());

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaxLevel());
        enchantmentDesc.add("minCost", generateCost(enchantment.definition().minCost()));
        enchantmentDesc.add("maxCost", generateCost(enchantment.definition().maxCost()));

        enchantmentDesc.addProperty("treasureOnly", enchantmentEntry.is(EnchantmentTags.TREASURE));

        enchantmentDesc.addProperty("curse", enchantmentEntry.is(EnchantmentTags.CURSE));

        List<Enchantment> incompatibleEnchantments = registry.stream()
                .filter(other -> {
                    Holder<Enchantment> otherEntry = registry.wrapAsHolder(other);
                    return !Enchantment.areCompatible(enchantmentEntry, otherEntry);
                })
                .filter(other -> other != enchantment)
                .toList();

        JsonArray excludes = new JsonArray();
        for (Enchantment excludedEnchantment : incompatibleEnchantments) {
            Identifier otherKey = registry.getKey(excludedEnchantment);
            excludes.add(otherKey.getPath());
        }
        enchantmentDesc.add("exclude", excludes);
        enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.definition().supportedItems()));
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
        enchantmentDesc.addProperty("tradeable", enchantmentEntry.is(EnchantmentTags.TRADEABLE));
        enchantmentDesc.addProperty("discoverable", enchantmentEntry.is(EnchantmentTags.ON_RANDOM_LOOT));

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

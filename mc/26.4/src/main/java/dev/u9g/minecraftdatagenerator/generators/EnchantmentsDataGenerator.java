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
        enchantmentDesc.addProperty("weight", enchantment.definition().weight());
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

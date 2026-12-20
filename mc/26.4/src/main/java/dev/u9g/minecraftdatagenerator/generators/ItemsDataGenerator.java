package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ItemsDataGenerator implements IDataGenerator {

    private static List<Item> calculateItemsToRepairWith(Registry<Item> itemRegistry, Item sourceItem) {
        var repairable = sourceItem.components().get(DataComponents.REPAIRABLE);
        if (repairable == null) return List.of();

        // Keep registry order even when the repair ingredient tag is ordered differently.
        return repairable.items().stream()
                .map(Holder::value)
                .sorted(Comparator.comparingInt(itemRegistry::getId))
                .toList();
    }

    public static JsonObject generateItem(Registry<Item> itemRegistry, Item item) {
        JsonObject itemDesc = new JsonObject();
        Identifier registryKey = itemRegistry.getKey(item);

        itemDesc.addProperty("id", itemRegistry.getId(item));
        itemDesc.addProperty("name", registryKey.getPath());

        itemDesc.addProperty("displayName", DGU.translateText(item.getDescriptionId()));
        itemDesc.addProperty("stackSize", item.getDefaultMaxStackSize());

        JsonArray enchantCategoriesArray = new JsonArray();
        DGU.getWorld().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).stream()
                .map(Enchantment::getSupportedItems)
                .filter(applicableItems -> applicableItems.contains(itemRegistry.wrapAsHolder(item)))
                .map(EnchantmentsDataGenerator::getEnchantmentTargetName)
                .distinct()
                .forEach(enchantCategoriesArray::add);

        if (enchantCategoriesArray.size() > 0) {
            itemDesc.add("enchantCategories", enchantCategoriesArray);
        }

        if (item.components().has(DataComponents.MAX_DAMAGE)) {
            List<Item> repairWithItems = calculateItemsToRepairWith(itemRegistry, item);

            JsonArray fixedWithArray = new JsonArray();
            for (Item repairWithItem : repairWithItems) {
                Identifier repairWithName = itemRegistry.getKey(repairWithItem);
                fixedWithArray.add(repairWithName.getPath());
            }
            if (fixedWithArray.size() > 0) {
                itemDesc.add("repairWith", fixedWithArray);
            }

            int maxDurability = Objects.requireNonNull(item.components().get(DataComponents.MAX_DAMAGE));
            itemDesc.addProperty("maxDurability", maxDurability);
        }

        // The item's default components, in the same JSON form as an item stack's "components" in commands and data packs
        var ops = DGU.getWorld().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        JsonObject encoded = DataComponentMap.CODEC.encodeStart(ops, item.components()).getOrThrow().getAsJsonObject();
        JsonObject components = new JsonObject();
        encoded.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> components.add(entry.getKey(), entry.getValue()));
        itemDesc.add("components", components);
        return itemDesc;
    }

    @Override
    public String getDataName() {
        return "items";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultArray = new JsonArray();
        Registry<Item> itemRegistry = DGU.getWorld().registryAccess().lookupOrThrow(Registries.ITEM);
        itemRegistry.stream().forEach(item -> resultArray.add(generateItem(itemRegistry, item)));
        return resultArray;
    }
}

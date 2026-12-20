package dev.u9g.minecraftdatagenerator.generators;

//? if <1.16 {
/*import com.google.common.collect.ImmutableMap;
*///?}
//? if 1.19-alpha.19 {
/*import com.google.common.collect.ImmutableMap;
*///?}
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.enchantment.Enchantment;
//? if <1.20 {
/*import net.minecraft.enchantment.EnchantmentTarget;
*///?}
//? if >=1.20 <1.20.5 {
/*import net.minecraft.enchantment.EnchantmentTarget;
*///?} elif >=1.20.5 {
import net.minecraft.item.Item;
//?}
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
//? if >=1.21 {
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
//?}
//? if 1.21 {
/*import net.minecraft.registry.tag.EnchantmentTags;
*///?}
//? if >=1.20.5 {
import net.minecraft.registry.tag.TagKey;
//?}
import net.minecraft.util.Identifier;
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}

import java.util.List;
//? if <1.20.5 {
/*import java.util.Locale;
*///?}
//? if <1.16 {
/*import java.util.Objects;
*///?}

public class EnchantmentsDataGenerator implements IDataGenerator {
    //? if <1.16 {
    /*private static final ImmutableMap<EnchantmentTarget, String> ENCHANTMENT_TARGET_NAMES = ImmutableMap.<EnchantmentTarget, String>builder()
            .put(EnchantmentTarget.ALL, "vanishable") // according to VanishingCurseEnchantment
            .build();

    public static String getEnchantmentTargetName(EnchantmentTarget target) {
        return ENCHANTMENT_TARGET_NAMES.getOrDefault(target, target.name().toLowerCase(Locale.ROOT));
    }

    // Equation enchantment costs follow is a * level + b, so we can easily retrieve a and b by passing zero level
    *///?}
    //? if >=1.16 <1.19-alpha.19 {
    /*public static String getEnchantmentTargetName(EnchantmentTarget target) {
        return target.name().toLowerCase(Locale.ROOT);
    *///?} elif 1.19-alpha.19 {
    /*private static final ImmutableMap<EnchantmentTarget, String> ENCHANTMENT_TARGET_NAMES = ImmutableMap.<EnchantmentTarget, String>builder()
            .put(EnchantmentTarget.VANISHABLE, "vanishable")
            .build();

    public static String getEnchantmentTargetName(EnchantmentTarget target) {
        return ENCHANTMENT_TARGET_NAMES.getOrDefault(target, target.name().toLowerCase(Locale.ROOT));
    *///?} elif >=1.19 <1.20.4 {
    /*public static String getEnchantmentTargetName(EnchantmentTarget target) {
        return target.name().toLowerCase(Locale.ROOT);
    *///?} elif 1.20.4 {
    /*public static String getEnchantmentTargetName(EnchantmentTarget target) {
        return target.name().toLowerCase(Locale.ROOT);
    *///?} elif 1.20.5 {
    /*public static String getEnchantmentTargetName(TagKey<Item> target) {
        return target.id().getPath().split("/")[1];
    *///?} elif 1.21 {
    /*public static String getEnchantmentTargetName(RegistryEntryList<Item> target) {
        TagKey<Item> tagKey = target.getTagKey().orElseThrow();
        return tagKey.id().getPath().split("/")[1];
    *///?} elif >=1.21.3 {
    public static String getEnchantmentTargetName(RegistryEntryList<Item> target) {
        TagKey<Item> tagKey = target.getTagKey().orElseThrow();
        return tagKey.id().getPath().split("/")[1];
    }

    private static boolean isEnchantmentInTag(Enchantment enchantment, String tag) {
        return DGU.getWorld()
                .getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getOrThrow(TagKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(tag)))
                .stream()
                .anyMatch(enchantmentRegistryEntry -> enchantmentRegistryEntry.value() == enchantment);
    //?}
    //? if >=1.16 {
    }

    //Equation enchantment costs follow is a * level + b, so we can easily retrieve a and b by passing zero level
    //?}
    private static JsonObject generateEnchantmentMinPowerCoefficients(Enchantment enchantment) {
        //? if <1.16 {
        /*int b = enchantment.getMinimumPower(0);
        int a = enchantment.getMinimumPower(1) - b;
        *///?} else {
        int b = enchantment.getMinPower(0);
        int a = enchantment.getMinPower(1) - b;
        //?}

        JsonObject resultObject = new JsonObject();
        resultObject.addProperty("a", a);
        resultObject.addProperty("b", b);
        return resultObject;
    }

    private static JsonObject generateEnchantmentMaxPowerCoefficients(Enchantment enchantment) {
        //? if <1.15 {
        /*int b = getMaximumPower(enchantment, 0);
        int a = getMaximumPower(enchantment, 1) - b;
        *///?} elif 1.15 {
        /*int b = enchantment.getMaximumPower(0);
        int a = enchantment.getMaximumPower(1) - b;
        *///?} else {
        int b = enchantment.getMaxPower(0);
        int a = enchantment.getMaxPower(1) - b;
        //?}

        JsonObject resultObject = new JsonObject();
        resultObject.addProperty("a", a);
        resultObject.addProperty("b", b);
        return resultObject;
    }

    public static JsonObject generateEnchantment(Registry<Enchantment> registry, Enchantment enchantment) {
        JsonObject enchantmentDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = registry.getId(enchantment);
        *///?} elif >=1.16 <1.21 {
        /*Identifier registryKey = registry.getKey(enchantment).orElseThrow().getValue();
        *///?} elif 1.21 {
        /*RegistryEntry<Enchantment> enchantmentEntry = registry.getEntry(enchantment);
        Identifier registryKey = registry.getKey(enchantment).orElseThrow().getValue();
        *///?} else {
        Identifier registryKey = registry.getKey(enchantment).orElseThrow().getValue();
        //?}

        enchantmentDesc.addProperty("id", registry.getRawId(enchantment));
        //? if <1.16 {
        /*enchantmentDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        enchantmentDesc.addProperty("displayName", DGU.translateText(enchantment.getTranslationKey()));

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaximumLevel());
        *///?} elif >=1.16 <1.21 {
        /*enchantmentDesc.addProperty("name", registryKey.getPath());
        enchantmentDesc.addProperty("displayName", DGU.translateText(enchantment.getTranslationKey()));

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaxLevel());
        *///?} elif 1.21 {
        /*enchantmentDesc.addProperty("name", registryKey.getPath());
        String displayName = Enchantment.getName(registry.getEntry(enchantment), 1).getString();
        displayName = displayName.replaceAll(" I$", "");
        enchantmentDesc.addProperty("displayName", displayName);

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaxLevel());
        *///?} else {
        enchantmentDesc.addProperty("name", registryKey.getPath());
        enchantmentDesc.addProperty("displayName", enchantment.description().getString());

        enchantmentDesc.addProperty("maxLevel", enchantment.getMaxLevel());
        //?}
        enchantmentDesc.add("minCost", generateEnchantmentMinPowerCoefficients(enchantment));
        enchantmentDesc.add("maxCost", generateEnchantmentMaxPowerCoefficients(enchantment));

        //? if <1.21 {
        /*enchantmentDesc.addProperty("treasureOnly", enchantment.isTreasure());
        enchantmentDesc.addProperty("curse", enchantment.isCursed());
        *///?} elif 1.21 {
        /*enchantmentDesc.addProperty("treasureOnly", enchantmentEntry.isIn(EnchantmentTags.TREASURE));

        enchantmentDesc.addProperty("curse", enchantmentEntry.isIn(EnchantmentTags.CURSE));
        *///?} else {
        enchantmentDesc.addProperty("treasureOnly", isEnchantmentInTag(enchantment, "treasure"));

        enchantmentDesc.addProperty("curse", isEnchantmentInTag(enchantment, "curse"));
        //?}

        List<Enchantment> incompatibleEnchantments = registry.stream()
                //? if <1.16 {
                /*.filter(other -> !enchantment.isDifferent(other))
                .filter(other -> other != enchantment).toList();
                *///?} elif >=1.16 <1.21 {
                /*.filter(other -> !enchantment.canCombine(other))
                .filter(other -> other != enchantment)
                .toList();
                *///?} elif 1.21 {
                /*.filter(other -> !Enchantment.canBeCombined(enchantmentEntry, registry.getEntry(other)))
                .filter(other -> other != enchantment)
                .toList();
                *///?} else {
                .filter(other -> {
                    RegistryEntry<Enchantment> enchantmentEntry = registry.getEntry(enchantment);
                    RegistryEntry<Enchantment> otherEntry = registry.getEntry(other);
                    return !Enchantment.canBeCombined(enchantmentEntry, otherEntry);
                })
                .filter(other -> other != enchantment)
                .toList();
                //?}

        JsonArray excludes = new JsonArray();
        for (Enchantment excludedEnchantment : incompatibleEnchantments) {
            //? if <1.16 {
            /*Identifier otherKey = registry.getId(excludedEnchantment);
            excludes.add(Objects.requireNonNull(otherKey).getPath());
            *///?} else {
            Identifier otherKey = registry.getKey(excludedEnchantment).orElseThrow().getValue();
            excludes.add(otherKey.getPath());
            //?}
        }
        enchantmentDesc.add("exclude", excludes);
        //? if <1.16 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.type));
        JsonArray supportedItems = new JsonArray();
        var itemRegistry = Registry.ITEM;
        for (var item : itemRegistry) {
            if (enchantment.isAcceptableItem(new net.minecraft.item.ItemStack(item))) {
                supportedItems.add(itemRegistry.getId(item).getPath());
            }
        }
        enchantmentDesc.add("supportedItems", supportedItems);
        enchantmentDesc.addProperty("weight", enchantment.getWeight().getWeight());
        enchantmentDesc.addProperty("rarity", enchantment.getWeight().name().toLowerCase(Locale.ROOT));
        enchantmentDesc.addProperty("tradeable", true); // the first non-tradeable enchant came in 1.16, soul speed
        enchantmentDesc.addProperty("discoverable", true); // the first non-enchantable enchant came in 1.16, soul speed
        *///?} elif >=1.16 <1.19-alpha.19 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.type));
        JsonArray supportedItems = new JsonArray();
        var itemRegistry = Registry.ITEM;
        for (var item : itemRegistry) {
            if (enchantment.isAcceptableItem(new net.minecraft.item.ItemStack(item))) {
                supportedItems.add(itemRegistry.getId(item).getPath());
            }
        }
        enchantmentDesc.add("supportedItems", supportedItems);
        enchantmentDesc.addProperty("weight", enchantment.getRarity().getWeight());
        enchantmentDesc.addProperty("rarity", enchantment.getRarity().name().toLowerCase(Locale.ROOT));
        enchantmentDesc.addProperty("tradeable", enchantment.isAvailableForEnchantedBookOffer());
        enchantmentDesc.addProperty("discoverable", enchantment.isAvailableForRandomSelection());
        *///?} elif 1.19-alpha.19 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.type));
        enchantmentDesc.addProperty("weight", enchantment.getRarity().getWeight());
        enchantmentDesc.addProperty("tradeable", enchantment.isAvailableForEnchantedBookOffer());
        enchantmentDesc.addProperty("discoverable", enchantment.isAvailableForRandomSelection());
        *///?} elif >=1.19 <1.20 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.type));
        JsonArray supportedItems = new JsonArray();
        var itemRegistry = Registry.ITEM;
        for (var item : itemRegistry) {
            if (enchantment.isAcceptableItem(new net.minecraft.item.ItemStack(item))) {
                supportedItems.add(itemRegistry.getId(item).getPath());
            }
        }
        enchantmentDesc.add("supportedItems", supportedItems);
        enchantmentDesc.addProperty("weight", enchantment.getRarity().getWeight());
        enchantmentDesc.addProperty("rarity", enchantment.getRarity().name().toLowerCase(Locale.ROOT));
        enchantmentDesc.addProperty("tradeable", enchantment.isAvailableForEnchantedBookOffer());
        enchantmentDesc.addProperty("discoverable", enchantment.isAvailableForRandomSelection());
        *///?} elif >=1.20 <1.20.5 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.target));
        JsonArray supportedItems = new JsonArray();
        var itemRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ITEM);
        for (var item : itemRegistry) {
            if (enchantment.isAcceptableItem(new net.minecraft.item.ItemStack(item))) {
                supportedItems.add(itemRegistry.getId(item).getPath());
            }
        }
        enchantmentDesc.add("supportedItems", supportedItems);
        enchantmentDesc.addProperty("weight", enchantment.getRarity().getWeight());
        enchantmentDesc.addProperty("rarity", enchantment.getRarity().name().toLowerCase(Locale.ROOT));
        enchantmentDesc.addProperty("tradeable", enchantment.isAvailableForEnchantedBookOffer());
        enchantmentDesc.addProperty("discoverable", enchantment.isAvailableForRandomSelection());
        *///?} elif 1.20.5 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.getApplicableItems()));
        enchantmentDesc.addProperty("weight", enchantment.getWeight());
        enchantmentDesc.addProperty("tradeable", enchantment.isAvailableForEnchantedBookOffer());
        enchantmentDesc.addProperty("discoverable", enchantment.isAvailableForRandomSelection());
        *///?} elif 1.21 {
        /*enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.getApplicableItems()));
        enchantmentDesc.addProperty("weight", enchantment.getWeight());
        enchantmentDesc.addProperty("tradeable", enchantmentEntry.isIn(EnchantmentTags.TRADEABLE));
        enchantmentDesc.addProperty("discoverable", enchantmentEntry.isIn(EnchantmentTags.ON_RANDOM_LOOT));
        *///?} else {
        enchantmentDesc.addProperty("category", getEnchantmentTargetName(enchantment.getApplicableItems()));
        enchantmentDesc.addProperty("weight", enchantment.getWeight());
        enchantmentDesc.addProperty("tradeable", isEnchantmentInTag(enchantment, "tradeable"));
        enchantmentDesc.addProperty("discoverable", isEnchantmentInTag(enchantment, "on_random_loot"));
        //?}

        return enchantmentDesc;
    //? if <1.15 {
    /*}

    private static int getMaximumPower(Enchantment ench, int level) {
        return ench.getMinimumPower(level) + 5;
    *///?}
    }

    @Override
    public String getDataName() {
        return "enchantments";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.20 {
        /*Registry<Enchantment> enchantmentRegistry = Registry.ENCHANTMENT;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<Enchantment> enchantmentRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);
        *///?} else {
        Registry<Enchantment> enchantmentRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        //?}
        enchantmentRegistry.stream()
                .forEach(enchantment -> resultsArray.add(generateEnchantment(enchantmentRegistry, enchantment)));
        return resultsArray;
    }
//? if <1.21 {
/*}
*///?} elif 1.21 {
/*}
*///?} else {
}
//?}

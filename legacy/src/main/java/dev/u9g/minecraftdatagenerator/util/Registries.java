//? if <1.13 {
/*package dev.u9g.minecraftdatagenerator.util;

*///?}
//? if <1.8.9 {
/*import dev.u9g.minecraftdatagenerator.mixin.accessor.BiomeAccessor;
import dev.u9g.minecraftdatagenerator.mixin.accessor.EnchantmentAccessor;
import dev.u9g.minecraftdatagenerator.mixin.accessor.EntityTypeAccessor;
import dev.u9g.minecraftdatagenerator.mixin.accessor.StatusEffectAccessor;
import dev.u9g.minecraftdatagenerator.registryview.RegistryBackedRegistryView;
import dev.u9g.minecraftdatagenerator.registryview.RegistryView;
import dev.u9g.minecraftdatagenerator.registryview.TableBackedRegistryView;
*///?} elif 1.8.9 {
/*import dev.u9g.minecraftdatagenerator.mixin.BiomeAccessor;
import dev.u9g.minecraftdatagenerator.mixin.EnchantmentAccessor;
import dev.u9g.minecraftdatagenerator.mixin.EntityTypeAccessor;
import dev.u9g.minecraftdatagenerator.mixin.StatusEffectAccessor;
*///?} elif >=1.9.4 <1.11.2 {
/*import dev.u9g.minecraftdatagenerator.mixin.EntityTypeAccessor;
*///?}
//? if <1.13 {
/*import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
*///?}
//? if >=1.11.2 <1.13 {
/*import net.minecraft.entity.EntityType;
*///?}
//? if <1.13 {
/*import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
*///?}
//? if >=1.8.9 <1.13 {
/*import net.minecraft.util.Identifier;
*///?}
//? if <1.13 {
/*import net.minecraft.util.Language;
*///?}
//? if >=1.8.9 <1.13 {
/*import net.minecraft.util.registry.SimpleRegistry;
*///?}
//? if <1.13 {
/*import net.minecraft.world.biome.Biome;
*///?}
//? if <1.8.9 {
/*import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
*///?}
//? if <1.11.2 {
/*import java.util.Map;
*///?}
//? if <1.13 {
/*public class Registries {
*///?}
//? if <1.8.9 {
/*public static final Language LANGUAGE;
    public static final RegistryView<String, Biome> BIOMES;
    public static final RegistryView<String, Block> BLOCKS;
    public static final RegistryView<String, Item> ITEMS;
    public static final RegistryView<String, StatusEffect> STATUS_EFFECTS;
    public static final RegistryView<String, Enchantment> ENCHANTMENTS;
    public static final RegistryView<String, Class<? extends Entity>> ENTITY_TYPES;

    static {
        LANGUAGE = new Language();
        BIOMES = setupBiomeRegistry();
        BLOCKS = new RegistryBackedRegistryView<>(Block.REGISTRY);
        ITEMS = new RegistryBackedRegistryView<>(Item.REGISTRY);
        STATUS_EFFECTS = setupStatusEffectRegistry();
        ENCHANTMENTS = setupEnchantmentRegistry();
        ENTITY_TYPES = setupEntityTypesRegistry();
    }

    private static RegistryView<String, Class<? extends Entity>> setupEntityTypesRegistry() {
        TableBackedRegistryView.Builder<String, Class<? extends Entity>> registry = new TableBackedRegistryView.Builder<>();
        for (Map.Entry<Integer, Class<? extends Entity>> entry : EntityTypeAccessor.ID_CLASS_MAP().entrySet()) {
            String name = EntityTypeAccessor.CLASS_NAME_MAP().get(entry.getValue());
            if (name.equals("Mob") || name.equals("Monster")) {
                continue;
            }
            registry.add(name, entry.getKey(), entry.getValue());
        }

        return registry.build();
    }

    private static RegistryView<String, Enchantment> setupEnchantmentRegistry() {
        TableBackedRegistryView.Builder<String, Enchantment> registry = new TableBackedRegistryView.Builder<>();
        for (Enchantment enchantment : EnchantmentAccessor.ALL_ENCHANTMENTS()) {
            if (enchantment == null) continue;
            String translatedName = Registries.LANGUAGE.translate(enchantment.getTranslationKey());
            registry.add(String.join("", translatedName.toLowerCase(Locale.ENGLISH).split(" ")), enchantment.id, enchantment);
        }
        return registry.build();
    }

    private static RegistryView<String, Biome> setupBiomeRegistry() {
        TableBackedRegistryView.Builder<String, Biome> builder = new TableBackedRegistryView.Builder<>();
        for (Biome biome : BiomeAccessor.BIOMESET()) {
            builder.add(biome.name, biome.id, biome);
        }
        return builder.build();
    }

    private static RegistryView<String, StatusEffect> setupStatusEffectRegistry() {
        TableBackedRegistryView.Builder<String, StatusEffect> builder = new TableBackedRegistryView.Builder<>();
        for (StatusEffect effect : StatusEffectAccessor.STATUS_EFFECTS()) {
            if (effect == null) continue;
            String[] words = Registries.LANGUAGE.translate(effect.getTranslationKey()).split(" ");
            builder.add(StringUtils.join(words, ""), effect.id, effect);
        }
        return builder.build();
    }
}
*///?} elif 1.8.9 {
/*public static final SimpleRegistry<String, Biome> BIOMES = setupBiomeRegistry();
    public static final SimpleRegistry<Identifier, Block> BLOCKS = Block.REGISTRY;
    public static final SimpleRegistry<Identifier, Item> ITEMS = Item.REGISTRY;
    public static final SimpleRegistry<Identifier, StatusEffect> STATUS_EFFECTS = setupStatusEffectRegistry();
    public static final SimpleRegistry<Identifier, Enchantment> ENCHANTMENTS = setupEnchantmentRegistry();
    public static final SimpleRegistry<Identifier, Class<? extends Entity>> ENTITY_TYPES = setupEntityTypesRegistry();
    public static final Language LANGUAGE = new Language();

    private static SimpleRegistry<Identifier, Class<? extends Entity>> setupEntityTypesRegistry() {
        SimpleRegistry<Identifier, Class<? extends Entity>> registry = new SimpleRegistry<>();
        for (Map.Entry<Integer, Class<? extends Entity>> entry : EntityTypeAccessor.ID_CLASS_MAP().entrySet()) {
            String name = EntityTypeAccessor.CLASS_NAME_MAP().get(entry.getValue());
            if (name.equals("Mob") || name.equals("Monster")) {
                continue;
            }
            registry.add(entry.getKey(), new Identifier(name), entry.getValue());
        }

        return registry;
    }

    private static SimpleRegistry<Identifier, Enchantment> setupEnchantmentRegistry() {
        SimpleRegistry<Identifier, Enchantment> registry = new SimpleRegistry<>();
        for (Map.Entry<Identifier, Enchantment> entry : EnchantmentAccessor.ENCHANTMENT_MAP().entrySet()) {
            registry.add(entry.getValue().id, entry.getKey(), entry.getValue());
        }
        return registry;
    }

    private static SimpleRegistry<String, Biome> setupBiomeRegistry() {
        SimpleRegistry<String, Biome> registry = new SimpleRegistry<>();
        for (Biome biome : BiomeAccessor.BIOMESET()) {
            registry.add(biome.id, biome.name, biome);
        }
        return registry;
    }

    private static SimpleRegistry<Identifier, StatusEffect> setupStatusEffectRegistry() {
        SimpleRegistry<Identifier, StatusEffect> registry = new SimpleRegistry<>();
        for (Map.Entry<Identifier, StatusEffect> entry : StatusEffectAccessor.STATUS_EFFECTS_BY_ID().entrySet()) {
            registry.add(entry.getValue().id, entry.getKey(), entry.getValue());
        }
        return registry;
    }
}
*///?} elif >=1.9.4 <1.11.2 {
/*public static final SimpleRegistry<Identifier, Biome> BIOMES = Biome.REGISTRY;
    public static final SimpleRegistry<Identifier, Block> BLOCKS = Block.REGISTRY;
    public static final SimpleRegistry<Identifier, Item> ITEMS = Item.REGISTRY;
    public static final SimpleRegistry<Identifier, StatusEffect> STATUS_EFFECTS = StatusEffect.REGISTRY;
    public static final SimpleRegistry<Identifier, Enchantment> ENCHANTMENTS = Enchantment.REGISTRY;
    public static final SimpleRegistry<Identifier, Class<? extends Entity>> ENTITY_TYPES = new SimpleRegistry<>();
    public static final Language LANGUAGE = new Language();

    static {
        for (Map.Entry<Integer, Class<? extends Entity>> entry : EntityTypeAccessor.ID_CLASS_MAP().entrySet()) {
            String name = EntityTypeAccessor.CLASS_NAME_MAP().get(entry.getValue());
            if (name.equals("Mob") || name.equals("Monster")) {
                continue;
            }
            ENTITY_TYPES.add(entry.getKey(), new Identifier(name), entry.getValue());
        }
    }
}
*///?} elif >=1.11.2 <1.13 {
/*public static final SimpleRegistry<Identifier, Biome> BIOMES = Biome.REGISTRY;
    public static final SimpleRegistry<Identifier, Block> BLOCKS = Block.REGISTRY;
    public static final SimpleRegistry<Identifier, Item> ITEMS = Item.REGISTRY;
    public static final SimpleRegistry<Identifier, StatusEffect> STATUS_EFFECTS = StatusEffect.REGISTRY;
    public static final SimpleRegistry<Identifier, Enchantment> ENCHANTMENTS = Enchantment.REGISTRY;
    public static final SimpleRegistry<Identifier, Class<? extends Entity>> ENTITY_TYPES = EntityType.REGISTRY;
    public static final Language LANGUAGE = new Language();
}
*///?}

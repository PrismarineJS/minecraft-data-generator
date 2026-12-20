package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.8.9 {
/*import dev.u9g.minecraftdatagenerator.mixin.accessor.StatusEffectAccessor;
*///?} else {
import dev.u9g.minecraftdatagenerator.mixin.StatusEffectAccessor;
//?}
import dev.u9g.minecraftdatagenerator.util.DGU;
//? if <1.13 {
/*import dev.u9g.minecraftdatagenerator.util.Registries;
*///?}
import net.minecraft.entity.effect.StatusEffect;
//? if >=1.9.4 {
import net.minecraft.entity.effect.StatusEffects;
//?}
//? if >=1.8.9 {
import net.minecraft.util.Identifier;
//?}
//? if >=1.13 {
import net.minecraft.util.registry.Registry;
//?}
//? if >=1.8.9 {
import org.apache.commons.lang3.StringUtils;
//?}
import org.jetbrains.annotations.NotNull;

//? if >=1.8.9 {
import java.util.Arrays;
//?}
import java.util.Objects;
//? if >=1.8.9 {
import java.util.stream.Collectors;
//?}

public class EffectsDataGenerator implements IDataGenerator {
    //? if <1.13 {
    /*public static JsonObject generateEffect(StatusEffect statusEffect) {
    *///?} else {
    public static JsonObject generateEffect(Registry<StatusEffect> registry, StatusEffect statusEffect) {
    //?}
        JsonObject effectDesc = new JsonObject();
        //? if <1.8.9 {
        /*@NotNull String name = Objects.requireNonNull(Registries.STATUS_EFFECTS.getId(statusEffect));

        effectDesc.addProperty("id", Registries.STATUS_EFFECTS.getRawId(statusEffect));
        effectDesc.addProperty("name", name);
        effectDesc.addProperty("displayName", DGU.translateText(statusEffect.getTranslationKey()));
        *///?} elif 1.8.9 {
        /*@NotNull Identifier registryKey = Objects.requireNonNull(Registries.STATUS_EFFECTS.getIdentifier(statusEffect));

        effectDesc.addProperty("id", Registries.STATUS_EFFECTS.getRawId(statusEffect));
        effectDesc.addProperty("name", Arrays.stream(registryKey.getPath().split("_")).map(StringUtils::capitalize).collect(Collectors.joining()));
        effectDesc.addProperty("displayName", DGU.translateText(statusEffect.getTranslationKey()));
        *///?} elif >=1.9.4 <1.13 {
        /*@NotNull Identifier registryKey = Objects.requireNonNull(Registries.STATUS_EFFECTS.getIdentifier(statusEffect));

        effectDesc.addProperty("id", Registries.STATUS_EFFECTS.getRawId(statusEffect));
        if (statusEffect == StatusEffects.UNLUCK) {
            effectDesc.addProperty("name", "BadLuck");
            effectDesc.addProperty("displayName", "Bad Luck");
        } else {
            effectDesc.addProperty("name", Arrays.stream(registryKey.getPath().split("_")).map(StringUtils::capitalize).collect(Collectors.joining()));
            effectDesc.addProperty("displayName", DGU.translateText(statusEffect.getTranslationKey()));
        }
        *///?} else {
        @NotNull Identifier registryKey = Objects.requireNonNull(registry.getId(statusEffect));

        effectDesc.addProperty("id", registry.getRawId(statusEffect));
        if (statusEffect == StatusEffects.UNLUCK) {
            effectDesc.addProperty("name", "BadLuck");
            effectDesc.addProperty("displayName", "Bad Luck");
        } else {
            effectDesc.addProperty("name", Arrays.stream(registryKey.getPath().split("_")).map(StringUtils::capitalize).collect(Collectors.joining()));
            effectDesc.addProperty("displayName", DGU.translateText(statusEffect.getTranslationKey()));
        }
        //?}

        effectDesc.addProperty("type", !((StatusEffectAccessor) statusEffect).negative() ? "good" : "bad");
        return effectDesc;
    }

    @Override
    public String getDataName() {
        return "effects";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.13 {
        /*for (StatusEffect effect : Registries.STATUS_EFFECTS) {
            resultsArray.add(generateEffect(effect));
        *///?} else {
        Registry<StatusEffect> statusEffectRegistry = Registry.MOB_EFFECT;
        for (StatusEffect effect : (Iterable<StatusEffect>) statusEffectRegistry) {
            resultsArray.add(generateEffect(statusEffectRegistry, effect));
        //?}
        }
        return resultsArray;
    }
}

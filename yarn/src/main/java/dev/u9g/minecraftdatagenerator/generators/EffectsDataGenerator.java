package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.17 {
/*import dev.u9g.minecraftdatagenerator.mixin.StatusEffectAccessor;
*///?}
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.entity.effect.StatusEffect;
//? if <1.17 {
/*import net.minecraft.entity.effect.StatusEffectType;
*///?}
import net.minecraft.entity.effect.StatusEffects;
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
import net.minecraft.util.Identifier;
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

public class EffectsDataGenerator implements IDataGenerator {
    public static JsonObject generateEffect(Registry<StatusEffect> registry, StatusEffect statusEffect) {
        JsonObject effectDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = registry.getId(statusEffect);
        *///?} else {
        Identifier registryKey = registry.getKey(statusEffect).orElseThrow().getValue();
        //?}

        effectDesc.addProperty("id", registry.getRawId(statusEffect));
        if (statusEffect == StatusEffects.UNLUCK) {
            effectDesc.addProperty("name", "BadLuck");
            effectDesc.addProperty("displayName", "Bad Luck");
        } else {
            effectDesc.addProperty("name", Arrays.stream(registryKey.getPath().split("_")).map(StringUtils::capitalize).collect(Collectors.joining()));
            effectDesc.addProperty("displayName", DGU.translateText(statusEffect.getTranslationKey()));
        }

        //? if <1.17 {
        /*effectDesc.addProperty("type", ((StatusEffectAccessor) statusEffect).type() == StatusEffectType.BENEFICIAL ? "good" : "bad");
        *///?} else {
        effectDesc.addProperty("type", statusEffect.isBeneficial() ? "good" : "bad");
        //?}
        return effectDesc;
    }

    @Override
    public String getDataName() {
        return "effects";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.20 {
        /*Registry<StatusEffect> statusEffectRegistry = Registry.STATUS_EFFECT;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<StatusEffect> statusEffectRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.STATUS_EFFECT);
        *///?} else {
        Registry<StatusEffect> statusEffectRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.STATUS_EFFECT);
        //?}
        statusEffectRegistry.forEach(effect -> resultsArray.add(generateEffect(statusEffectRegistry, effect)));
        return resultsArray;
    }
}

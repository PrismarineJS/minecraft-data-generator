//? if <1.19-alpha.19 {
/*package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
*///?}
//? if <1.16 {
/*import dev.u9g.minecraftdatagenerator.mixin.LanguageAccessor;
import net.minecraft.util.Language;

import java.util.Map;
*///?} elif 1.16 {
/*import dev.u9g.minecraftdatagenerator.mixin.ClampedEntityAttributeAccessor;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.util.registry.Registry;
*///?} elif >=1.17 <1.19-alpha.19 {
/*import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.util.registry.Registry;
*///?}
//? if <1.19-alpha.19 {
/*public class AttributesDataGenerator implements IDataGenerator {
    @Override
    public String getDataName() {
        return "attributes";
    }

    @Override
    public JsonElement generateDataJson() {
*///?}
        //? if <1.16 {
        /*Map<String, String> translations = ((LanguageAccessor) new Language()).translations();
        *///?}
        //? if <1.19-alpha.19 {
        /*JsonArray arr = new JsonArray();
        *///?}
        //? if <1.16 {
        /*for (Map.Entry<String, String> translation : translations.entrySet()) {
            String key = translation.getKey();
            if (!key.startsWith("attribute.name.")) continue;
        *///?} elif >=1.16 <1.19-alpha.19 {
        /*for (EntityAttribute attribute : Registry.ATTRIBUTE) {
        *///?}
            //? if <1.19-alpha.19 {
            /*JsonObject obj = new JsonObject();
            *///?}
            //? if <1.16 {
            /*key = key.replace("attribute.name.", "");
            obj.addProperty("name", key.split("\\.")[1]);
            obj.addProperty("resource", key);
            *///?} elif 1.16 {
            /*obj.addProperty("name", Registry.ATTRIBUTE.getId(attribute).getPath().split("\\.")[1]);
            obj.addProperty("resource", Registry.ATTRIBUTE.getId(attribute).getPath());
            obj.addProperty("min", ((ClampedEntityAttributeAccessor) attribute).getMinValue());
            obj.addProperty("max", ((ClampedEntityAttributeAccessor) attribute).getMaxValue());
            obj.addProperty("default", attribute.getDefaultValue());
            *///?} elif >=1.17 <1.19-alpha.19 {
            /*obj.addProperty("name", Registry.ATTRIBUTE.getId(attribute).getPath().split("\\.")[1]);
            obj.addProperty("resource", Registry.ATTRIBUTE.getId(attribute).getPath());
            obj.addProperty("min", ((ClampedEntityAttribute) attribute).getMinValue());
            obj.addProperty("max", ((ClampedEntityAttribute) attribute).getMaxValue());
            obj.addProperty("default", attribute.getDefaultValue());
            *///?}
//? if <1.19-alpha.19 {
/*arr.add(obj);
        }
        return arr;
    }
}
*///?}
//? if >=1.19 {
package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
//?}
//? if >=1.20 {
import dev.u9g.minecraftdatagenerator.util.DGU;
//?}
//? if >=1.19 {
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
//?}
//? if >=1.19 <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?} elif >=1.20 <1.21 {
/*import net.minecraft.registry.RegistryKeys;
*///?} elif >=1.21 {
import net.minecraft.registry.RegistryKeys;

import java.util.Objects;
//?}
//? if >=1.19 {

public class AttributesDataGenerator implements IDataGenerator {
    @Override
    public String getDataName() {
        return "attributes";
    }

    @Override
    public JsonElement generateDataJson() {
        JsonArray arr = new JsonArray();
//?}
        //? if >=1.19 <1.20 {
        /*for (EntityAttribute attribute : Registry.ATTRIBUTE) {
        *///?} elif >=1.20 <1.21.3 {
        /*var registry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ATTRIBUTE);
        for (EntityAttribute attribute : registry) {
        *///?} elif >=1.21.3 {
        var registry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ATTRIBUTE);
        for (EntityAttribute attribute : registry) {
        //?}
            //? if >=1.19 {
            JsonObject obj = new JsonObject();
            //?}
            //? if >=1.19 <1.20 {
            /*obj.addProperty("name", Registry.ATTRIBUTE.getId(attribute).getPath().split("\\.")[1]);
            obj.addProperty("resource", Registry.ATTRIBUTE.getId(attribute).getPath());
            *///?} elif >=1.20 <1.21 {
            /*obj.addProperty("name", registry.getId(attribute).getPath().split("\\.")[1]);
            obj.addProperty("resource", registry.getId(attribute).getPath());
            *///?} elif 1.21 {
            /*String[] parts = Objects.requireNonNull(registry.getId(attribute)).getPath().split("\\.");
            String name = parts[0].equals("generic") ? parts[1] : parts[0] + "_" + parts[1];
            while(name.contains("_")) {
                name = name.replaceFirst("_[a-z]", String.valueOf(Character.toUpperCase(name.charAt(name.indexOf("_") + 1))));
            }
            obj.addProperty("name", name);
            obj.addProperty("resource", Objects.requireNonNull(registry.getId(attribute)).toString());
            *///?} elif >=1.21.3 {
            String name = Objects.requireNonNull(registry.getId(attribute)).getPath();
            while(name.contains("_")) {
                name = name.replaceFirst("_[a-z]", String.valueOf(Character.toUpperCase(name.charAt(name.indexOf("_") + 1))));
            }
            obj.addProperty("name", name);
            obj.addProperty("resource", Objects.requireNonNull(registry.getId(attribute)).toString());
            //?}
//? if >=1.19 {
            obj.addProperty("min", ((ClampedEntityAttribute) attribute).getMinValue());
            obj.addProperty("max", ((ClampedEntityAttribute) attribute).getMaxValue());
            obj.addProperty("default", attribute.getDefaultValue());
            arr.add(obj);
        }
        return arr;
    }
}
//?}

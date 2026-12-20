//? if <1.20.4 {
/*package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
*///?}
//? if 1.20 {
/*import net.minecraft.registry.Registries;
*///?}
//? if <1.20.4 {
/*import net.minecraft.sound.SoundEvent;
*///?}
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}
//? if <1.20.4 {
/*public class SoundsDataGenerator implements IDataGenerator {
    public static JsonObject generateSound(SoundEvent soundEvent) {
        JsonObject soundDesc = new JsonObject();

*///?}
        //? if <1.19.2 {
        /*soundDesc.addProperty("id", Registry.SOUND_EVENT.getRawId(soundEvent));
        *///?} elif 1.19.2 {
        /*soundDesc.addProperty("id", Registry.SOUND_EVENT.getRawId(soundEvent)); // the registry id: node-minecraft-protocol turns the packet value (id + 1, 0 = inline) back into it
        *///?} elif 1.20 {
        /*soundDesc.addProperty("id", Registries.SOUND_EVENT.getRawId(soundEvent)); // the registry id: node-minecraft-protocol turns the packet value (id + 1, 0 = inline) back into it
        *///?}
    //? if <1.20.4 {
    /*soundDesc.addProperty("name", soundEvent.getId().getPath());

        return soundDesc;
    }

    @Override
    public String getDataName() {
        return "sounds";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
    *///?}
        //? if <1.20 {
        /*Registry.SOUND_EVENT.forEach(sound -> resultsArray.add(generateSound(sound)));
        *///?} elif 1.20 {
        /*Registries.SOUND_EVENT.forEach(sound -> resultsArray.add(generateSound(sound)));
        *///?}
//? if <1.20.4 {
/*return resultsArray;
    }
}
*///?}
//? if >=1.21 {
package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;

public class SoundsDataGenerator implements IDataGenerator {
    public static JsonObject generateSound(SoundEvent soundEvent) {
        JsonObject soundDesc = new JsonObject();

        soundDesc.addProperty("id", Registries.SOUND_EVENT.getRawId(soundEvent)); // the registry id: node-minecraft-protocol turns the packet value (id + 1, 0 = inline) back into it
//?}
        //? if 1.21 {
        /*soundDesc.addProperty("name", soundEvent.getId().getPath());
        *///?} elif >=1.21.3 {
        soundDesc.addProperty("name", soundEvent.id().getPath());
        //?}
//? if >=1.21 {

        return soundDesc;
    }

    @Override
    public String getDataName() {
        return "sounds";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        Registries.SOUND_EVENT.forEach(sound -> resultsArray.add(generateSound(sound)));
        return resultsArray;
    }
}
//?}

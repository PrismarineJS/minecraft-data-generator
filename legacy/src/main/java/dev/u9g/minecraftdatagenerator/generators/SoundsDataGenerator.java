//? if >=1.9.4 {
package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.sound.Sound;
//?}
//? if >=1.13 {
import net.minecraft.util.registry.Registry;
//?}
//? if >=1.9.4 {

public class SoundsDataGenerator implements IDataGenerator {
//?}
    //? if >=1.9.4 <1.13 {
    /*public static JsonObject generateSound(Sound soundEvent) {
    *///?} elif >=1.13 {
    public static JsonObject generateSound(Registry<Sound> registry, Sound soundEvent) {
    //?}
        //? if >=1.9.4 {
        JsonObject soundDesc = new JsonObject();

        //?}
        //? if >=1.9.4 <1.13 {
        /*soundDesc.addProperty("id", Sound.REGISTRY.getRawId(soundEvent));
        *///?} elif >=1.13 {
        soundDesc.addProperty("id", registry.getRawId(soundEvent));
        //?}
    //? if >=1.9.4 {
        soundDesc.addProperty("name", soundEvent.getId().getPath());

        return soundDesc;
    }

    @Override
    public String getDataName() {
        return "sounds";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
    //?}
        //? if >=1.9.4 <1.13 {
        /*Sound.REGISTRY.forEach(sound -> resultsArray.add(generateSound(sound)));
        *///?} elif >=1.13 {
        Registry<Sound> soundEventRegistry = Registry.SOUND_EVENT;
        soundEventRegistry.forEach(sound -> resultsArray.add(generateSound(soundEventRegistry, (Sound) sound)));
        //?}
//? if >=1.9.4 {
        return resultsArray;
    }
}
//?}

package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
//? if <1.8.9 {
/*import com.google.gson.JsonPrimitive;
import net.minecraft.block.material.Material;
*///?} elif 1.8.9 {
/*import dev.u9g.minecraftdatagenerator.mixin.NoteBlockAccessor;

import java.util.Objects;
*///?} elif >=1.9.4 <1.13 {
/*import dev.u9g.minecraftdatagenerator.mixin.NoteBlockAccessor;
import net.minecraft.sound.Sound;

import java.util.Objects;
*///?} else {
import net.minecraft.block.enums.Instrument;
//?}

public class InstrumentsDataGenerator implements IDataGenerator {
    //? if <1.8.9 {
    /*public static Material currentMaterial = null;
    public static int LAST_WORLD_BLOCKDATA = -1;

    *///?}
    @Override
    public String getDataName() {
        return "instruments";
    }

    @Override
    public JsonElement generateDataJson() {
        JsonArray array = new JsonArray();
        //? if <1.8.9 {
        /*// copied from NoteBlock#syncedBlockAction
        array.add(makeInstrumentObj(0, "harp"));
        array.add(makeInstrumentObj(1, "bd"));
        array.add(makeInstrumentObj(2, "snare"));
        array.add(makeInstrumentObj(3, "hat"));
        array.add(makeInstrumentObj(4, "bassattack"));
        *///?} elif 1.8.9 {
        /*int i = 0;
        for (String soundName : Objects.requireNonNull(NoteBlockAccessor.TUNES())) {
            JsonObject object = new JsonObject();
            object.addProperty("id", i++);
            object.addProperty("name", soundName);
            array.add(object);
        }
        *///?} elif >=1.9.4 <1.13 {
        /*int i = 0;
        for (Sound sound : Objects.requireNonNull(NoteBlockAccessor.TUNES())) {
            JsonObject object = new JsonObject();
            object.addProperty("id", i++);
            object.addProperty("name", sound.getId().getPath().split("\\.")[2]);
            array.add(object);
        }
        *///?} else {
        for (Instrument instrument : Instrument.values()) {
            JsonObject object = new JsonObject();
            object.addProperty("id", instrument.ordinal());
            object.addProperty("name", instrument.asString());
            array.add(object);
        }
        //?}
        return array;
    }
//? if <1.8.9 {
    /*private JsonObject makeInstrumentObj(int i, String s) {
        JsonObject obj = new JsonObject();
        obj.add("id", new JsonPrimitive(i));
        obj.add("name", new JsonPrimitive(s));
        return obj;
    }
}
*///?} else {
}
//?}

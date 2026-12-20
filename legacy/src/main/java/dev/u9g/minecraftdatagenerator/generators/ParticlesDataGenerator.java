//? if >=1.8.9 {
package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.particle.ParticleType;
//?}
//? if >=1.13 {
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

import java.util.Objects;
//?}
//? if >=1.8.9 {

public class ParticlesDataGenerator implements IDataGenerator {
//?}
    //? if >=1.8.9 <1.13 {
    /*public static JsonObject generateParticleType(int id, ParticleType particleType) {
    *///?} elif >=1.13 {
    public static JsonObject generateParticleType(ParticleType<?> particleType) {
    //?}
        //? if >=1.8.9 {
        JsonObject effectDesc = new JsonObject();
        //?}
        //? if >=1.8.9 <1.13 {
        /*effectDesc.addProperty("id", id);
        effectDesc.addProperty("name", particleType.getName());
        *///?} elif >=1.13 {
        Identifier registryKey = Registry.PARTICLE_TYPE.getId(particleType);

        effectDesc.addProperty("id", Registry.PARTICLE_TYPE.getRawId(particleType));
        effectDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        //?}
    //? if >=1.8.9 {
        return effectDesc;
    }

    @Override
    public String getDataName() {
        return "particles";
    }

    //?}
    //? if >=1.13 {
    @SuppressWarnings("unchecked")
    //?}
    //? if >=1.8.9 {
    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
    //?}
        //? if >=1.8.9 <1.13 {
        /*int i = 0;
        for (ParticleType particleType : ParticleType.values()) {
            resultsArray.add(generateParticleType(i++, particleType));
        }
        *///?} elif >=1.13 {
        Registry.PARTICLE_TYPE.forEach(particleType ->
                resultsArray.add(generateParticleType((ParticleType<?>) particleType)));
        //?}
//? if >=1.8.9 {
        return resultsArray;
    }
}
//?}

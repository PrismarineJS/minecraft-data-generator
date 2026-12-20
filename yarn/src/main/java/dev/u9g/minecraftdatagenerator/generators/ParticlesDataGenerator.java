package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if >=1.20 {
import dev.u9g.minecraftdatagenerator.util.DGU;
//?}
import net.minecraft.particle.ParticleType;
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
import net.minecraft.util.Identifier;
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}

//? if <1.16 {
/*import java.util.Objects;

*///?}
public class ParticlesDataGenerator implements IDataGenerator {
    public static JsonObject generateParticleType(Registry<ParticleType<?>> registry, ParticleType<?> particleType) {
        JsonObject effectDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = registry.getId(particleType);
        *///?} else {
        Identifier registryKey = registry.getKey(particleType).orElseThrow().getValue();
        //?}

        effectDesc.addProperty("id", registry.getRawId(particleType));
        //? if <1.16 {
        /*effectDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        *///?} else {
        effectDesc.addProperty("name", registryKey.getPath());
        //?}
        return effectDesc;
    }

    @Override
    public String getDataName() {
        return "particles";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultsArray = new JsonArray();
        //? if <1.20 {
        /*Registry<ParticleType<?>> particleTypeRegistry = Registry.PARTICLE_TYPE;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<ParticleType<?>> particleTypeRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.PARTICLE_TYPE);
        *///?} else {
        Registry<ParticleType<?>> particleTypeRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.PARTICLE_TYPE);
        //?}
        particleTypeRegistry.forEach(particleType -> resultsArray.add(generateParticleType(particleTypeRegistry, particleType)));
        return resultsArray;
    }
}

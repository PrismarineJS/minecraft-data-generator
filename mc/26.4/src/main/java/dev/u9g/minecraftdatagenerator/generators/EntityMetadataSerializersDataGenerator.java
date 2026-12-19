package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonObject;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;

import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.TreeMap;

public class EntityMetadataSerializersDataGenerator implements IDataGenerator {
    @Override
    public String getDataName() {
        return "metadata/entityMetadataSerializers";
    }

    @Override
    public JsonObject generateDataJson() {
        // Field names supply the labels. Registration order determines the wire IDs.
        var names = new TreeMap<Integer, String>();
        for (var field : EntityDataSerializers.class.getFields()) {
            if (field.getType() != EntityDataSerializer.class || !Modifier.isStatic(field.getModifiers())) continue;
            try {
                var serializer = (EntityDataSerializer<?>) field.get(null);
                int id = EntityDataSerializers.getSerializedId(serializer);
                if (names.put(id, field.getName().toLowerCase(Locale.ROOT)) != null) {
                    throw new IllegalStateException("Duplicate serializer ID " + id);
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot read " + field, e);
            }
        }

        JsonObject mappings = new JsonObject();
        names.forEach((id, name) -> {
            if (id != mappings.size()) throw new IllegalStateException("Missing serializer ID " + mappings.size());
            mappings.addProperty(id.toString(), name);
        });
        if (mappings.isEmpty() || EntityDataSerializers.getSerializer(mappings.size()) != null) {
            throw new IllegalStateException("Incomplete entity metadata serializer mappings");
        }
        return mappings;
    }
}

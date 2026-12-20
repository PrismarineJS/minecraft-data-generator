package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? if <1.18 {
/*import dev.u9g.minecraftdatagenerator.FieldHelper;
*///?}
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
//? if <1.15 {
/*import net.minecraft.entity.WaterCreatureEntity;
*///?}
//? if >=1.21.3 {
import net.minecraft.entity.SpawnReason;
//?}
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
//? if >=1.15 {
import net.minecraft.entity.mob.WaterCreatureEntity;
//?}
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
//? if >=1.20 {
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
//?}
//? if >=1.16 {
import net.minecraft.server.MinecraftServer;
//?}
import net.minecraft.util.Identifier;
//? if <1.20 {
/*import net.minecraft.util.registry.Registry;
*///?}
//? if <1.17 {
/*import org.jetbrains.annotations.NotNull;
*///?}
//? if <1.18 {
/*import java.lang.reflect.ParameterizedType;
*///?}
//? if <1.16 {
/*import java.util.Objects;
*///?}

public class EntitiesDataGenerator implements IDataGenerator {
    public static JsonObject generateEntity(Registry<EntityType<?>> entityRegistry, EntityType<?> entityType) {
        JsonObject entityDesc = new JsonObject();
        //? if <1.16 {
        /*Identifier registryKey = entityRegistry.getId(entityType);
        *///?} else {
        Identifier registryKey = entityRegistry.getKey(entityType).orElseThrow().getValue();
        //?}
        int entityRawId = entityRegistry.getRawId(entityType);

        entityDesc.addProperty("id", entityRawId);
        entityDesc.addProperty("internalId", entityRawId);
        //? if <1.16 {
        /*entityDesc.addProperty("name", Objects.requireNonNull(registryKey).getPath());
        *///?} else {
        entityDesc.addProperty("name", registryKey.getPath());
        //?}

        entityDesc.addProperty("displayName", DGU.translateText(entityType.getTranslationKey()));
        //? if <1.15 {
        /*entityDesc.addProperty("width", entityType.getWidth());
        entityDesc.addProperty("height", entityType.getHeight());

        Entity entityObject = entityType.create(DGU.getWorld());
        *///?} elif 1.15 {
        /*entityDesc.addProperty("width", entityType.getDimensions().width);
        entityDesc.addProperty("height", entityType.getDimensions().height);

        Entity entityObject = entityType.create(DGU.getWorld());
        *///?} elif 1.16 {
        /*entityDesc.addProperty("width", entityType.getDimensions().width);
        entityDesc.addProperty("height", entityType.getDimensions().height);

        MinecraftServer minecraftServer = DGU.getCurrentlyRunningServer();
        Entity entityObject = entityType.create(minecraftServer.getOverworld());
        *///?}
        //? if <1.17 {
        /*String entityTypeString = entityObject != null ? getEntityTypeForClass(entityObject.getClass()) : "player";
        *///?}
        //? if >=1.17 <1.20.5 {
        /*entityDesc.addProperty("width", entityType.getDimensions().width);
        entityDesc.addProperty("height", entityType.getDimensions().height);
        *///?} elif >=1.20.5 {
        entityDesc.addProperty("width", entityType.getDimensions().width());
        entityDesc.addProperty("height", entityType.getDimensions().height());
        //?}
        //? if >=1.17 {

        String entityTypeString = "UNKNOWN";
        MinecraftServer minecraftServer = DGU.getCurrentlyRunningServer();

        if (minecraftServer != null) {
        //?}
        //? if >=1.17 <1.20.4 {
        /*Entity entityObject = entityType.create(minecraftServer.getOverworld());
            entityTypeString = entityObject != null ? getEntityTypeForClass(entityObject.getClass()) : "player";
        }
        *///?} elif >=1.20.4 <1.21.3 {
        /*Entity entityObject = entityType.create(minecraftServer.getOverworld());
            entityTypeString = entityObject != null ? getEntityTypeForClass(entityObject.getClass()) : "unknown";
        }
        if (entityType == EntityType.PLAYER) {
            entityTypeString = "player";
        }

        *///?} elif >=1.21.3 {
            Entity entityObject = entityType.create(minecraftServer.getOverworld(), SpawnReason.NATURAL);
            entityTypeString = entityObject != null ? getEntityTypeForClass(entityObject.getClass()) : "unknown";
        }
        if (entityType == EntityType.PLAYER) {
            entityTypeString = "player";
        }

        //?}
        entityDesc.addProperty("type", entityTypeString);
        entityDesc.addProperty("category", getCategoryFrom(entityType));

        return entityDesc;
    }

    //? if <1.17 {
    /*private static String getCategoryFrom(@NotNull EntityType<?> entityType) {
    *///?} elif 1.17 {
    /*private static String getCategoryFrom(EntityType<?> entityType) {
    *///?}
        //? if <1.18 {
        /*ParameterizedType entityTypeClass = (ParameterizedType) FieldHelper.findStaticFieldWithValue(EntityType.class, entityType).getGenericType();
        Class<?> entityClass = (Class<?>) entityTypeClass.getActualTypeArguments()[0];
        return switch (entityClass.getPackageName()) {
        *///?}
    //? if >=1.18 {
    private static String getCategoryFrom(EntityType<?> entityType) {
    //?}
        //? if 1.18 {
        /*if (entityType == EntityType.PLAYER) return "UNKNOWN"; // fail early for player entities
        Entity entity = EntityType.createInstanceFromId(Registry.ENTITY_TYPE.getRawId(entityType), DGU.getWorld());
        *///?} elif 1.19-alpha.19 {
        /*if (entityType == EntityType.PLAYER) return "other"; // fail early for player entities
        Entity entity = entityType.create(DGU.getWorld());
        *///?} elif >=1.19 <1.21.3 {
        /*if (entityType == EntityType.PLAYER) return "UNKNOWN";
        Entity entity = entityType.create(DGU.getWorld());
        *///?} elif >=1.21.3 {
        if (entityType == EntityType.PLAYER) return "UNKNOWN";
        Entity entity = entityType.create(DGU.getWorld(), SpawnReason.NATURAL);
        //?}
        //? if >=1.18 {
        if (entity == null)
        //?}
            //? if >=1.18 <1.21 {
            /*throw new IllegalStateException("Entity was null after trying to create a: " + DGU.translateText(entityType.getTranslationKey()));
            *///?} elif >=1.21 {
            throw new Error("Entity was null after trying to create a: " + DGU.translateText(entityType.getTranslationKey()));
            //?}
        //? if >=1.18 {
        entity.discard();
        return switch (entity.getClass().getPackageName()) {
        //?}
            case "net.minecraft.entity.decoration", "net.minecraft.entity.decoration.painting" -> "Immobile";
            case "net.minecraft.entity.boss", "net.minecraft.entity.mob", "net.minecraft.entity.boss.dragon" ->
                    "Hostile mobs";
            //? if <1.16 {
            /*case "net.minecraft.entity.projectile", "net.minecraft.entity.thrown" -> "Projectiles";
            *///?} else {
            case "net.minecraft.entity.projectile", "net.minecraft.entity.projectile.thrown" -> "Projectiles";
            //?}
            case "net.minecraft.entity.passive" -> "Passive mobs";
            case "net.minecraft.entity.vehicle" -> "Vehicles";
            //? if <1.18 {
            /*case "net.minecraft.entity.player", "net.minecraft.entity" -> "other";
            default -> throw new IllegalStateException("Unexpected entity type: " + entityClass.getPackageName());
            *///?} elif >=1.18 <1.21 {
            /*case "net.minecraft.entity" -> "UNKNOWN";
            default -> throw new IllegalStateException("Unexpected entity type: " + entity.getClass().getPackageName());
            *///?} else {
            case "net.minecraft.entity" -> "UNKNOWN";
            default -> throw new Error("Unexpected entity type: " + entity.getClass().getPackageName());
            //?}
        };
    }

    //Honestly, both "type" and "category" fields in the schema and examples do not contain any useful information
    //Since category is optional, I will just leave it out, and for type I will assume general entity classification
    //by the Entity class hierarchy (which has some weirdness too by the way)
    private static String getEntityTypeForClass(Class<? extends Entity> entityClass) {
        //Top-level classifications
        if (WaterCreatureEntity.class.isAssignableFrom(entityClass)) {
            return "water_creature";
        }
        if (AnimalEntity.class.isAssignableFrom(entityClass)) {
            return "animal";
        }
        if (HostileEntity.class.isAssignableFrom(entityClass)) {
            return "hostile";
        }
        if (AmbientEntity.class.isAssignableFrom(entityClass)) {
            return "ambient";
        }

        //Second level classifications. PathAwareEntity is not included because it
        //doesn't really make much sense to categorize by it
        if (PassiveEntity.class.isAssignableFrom(entityClass)) {
            return "passive";
        }
        if (MobEntity.class.isAssignableFrom(entityClass)) {
            return "mob";
        }

        //Other classifications only include living entities and projectiles. everything else is categorized as other
        if (LivingEntity.class.isAssignableFrom(entityClass)) {
            return "living";
        }
        if (ProjectileEntity.class.isAssignableFrom(entityClass)) {
            return "projectile";
        }
        return "other";
    }

    @Override
    public String getDataName() {
        return "entities";
    }

    @Override
    public JsonArray generateDataJson() {
        JsonArray resultArray = new JsonArray();
        //? if <1.20 {
        /*Registry<EntityType<?>> entityTypeRegistry = Registry.ENTITY_TYPE;
        *///?} elif >=1.20 <1.21.3 {
        /*Registry<EntityType<?>> entityTypeRegistry = DGU.getWorld().getRegistryManager().get(RegistryKeys.ENTITY_TYPE);
        *///?} else {
        Registry<EntityType<?>> entityTypeRegistry = DGU.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ENTITY_TYPE);
        //?}
        entityTypeRegistry.forEach(entity -> resultArray.add(generateEntity(entityTypeRegistry, entity)));
        return resultArray;
    }
}

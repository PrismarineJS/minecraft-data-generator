package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.world.level.Level;

import java.util.Set;

/**
 * A sample play login packet. dimensionCodec holds the registry data a vanilla server sends in the configuration
 * phase to a client that knows no packs, in wire order, as prismarine-nbt JSON. The other fields are sample values.
 */
public class LoginPacketDataGenerator implements IDataGenerator {

    @Override
    public String getDataName() {
        return "loginPacket";
    }

    @Override
    public JsonElement generateDataJson() {
        MinecraftServer server = DGU.getCurrentlyRunningServer();
        var registries = server.registries();
        var dimensionTypes = server.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE);

        JsonObject packet = new JsonObject();
        packet.addProperty("entityId", 1);
        packet.addProperty("isHardcore", false);
        JsonArray worldNames = new JsonArray();
        server.levelKeys().forEach(key -> worldNames.add(key.identifier().toString()));
        packet.add("worldNames", worldNames);
        packet.addProperty("maxPlayers", 20);
        packet.addProperty("viewDistance", 10);
        packet.addProperty("simulationDistance", 10);
        packet.addProperty("reducedDebugInfo", false);
        packet.addProperty("enableRespawnScreen", true);
        packet.addProperty("doLimitedCrafting", false);

        Level overworld = server.overworld();
        JsonObject worldState = new JsonObject();
        worldState.addProperty("dimension", dimensionTypes.getId(overworld.dimensionTypeRegistration().value()));
        worldState.addProperty("name", Level.OVERWORLD.identifier().toString());
        worldState.addProperty("gamemode", "survival");
        worldState.add("previousGamemode", JsonNull.INSTANCE);
        worldState.addProperty("isFlat", false);
        worldState.addProperty("portalCooldown", 0);
        worldState.addProperty("seaLevel", overworld.getSeaLevel());
        packet.add("worldState", worldState);
        packet.addProperty("onlineMode", false);
        packet.addProperty("enforcesSecureChat", false);

        JsonObject dimensionCodec = new JsonObject();
        var ops = registries.compositeAccess().createSerializationContext(NbtOps.INSTANCE);
        RegistrySynchronization.packRegistries(ops, registries.getAccessFrom(RegistryLayer.WORLD), Set.of(), (key, entries) -> {
            JsonArray entryArray = new JsonArray();
            for (var entry : entries) {
                JsonObject entryObject = new JsonObject();
                entryObject.addProperty("key", entry.id().toString());
                entry.data().ifPresent(data -> entryObject.add("value", toPrismarine(data)));
                entryArray.add(entryObject);
            }
            JsonObject registry = new JsonObject();
            registry.addProperty("id", key.identifier().toString());
            registry.add("entries", entryArray);
            dimensionCodec.add(key.identifier().toString(), registry);
        });
        packet.add("dimensionCodec", dimensionCodec);
        return packet;
    }

    private static final String[] TYPE_NAMES = {"end", "byte", "short", "int", "long", "float", "double", "byteArray", "string", "list", "compound", "intArray", "longArray"};

    /** A tag as prismarine-nbt's {type, value} JSON. */
    private static JsonObject toPrismarine(Tag tag) {
        JsonObject result = new JsonObject();
        result.addProperty("type", TYPE_NAMES[tag.getId()]);
        result.add("value", value(tag));
        return result;
    }

    private static JsonElement value(Tag tag) {
        return switch (tag) {
            case ByteTag t -> new JsonPrimitive(t.byteValue());
            case ShortTag t -> new JsonPrimitive(t.shortValue());
            case IntTag t -> new JsonPrimitive(t.intValue());
            case LongTag t -> longValue(t.longValue());
            // prismarine-nbt reads a float as a double: 0.8F is 0.800000011920929
            case FloatTag t -> new JsonPrimitive((double) t.floatValue());
            case DoubleTag t -> new JsonPrimitive(t.doubleValue());
            case StringTag t -> new JsonPrimitive(t.value());
            case ByteArrayTag t -> {
                JsonArray array = new JsonArray();
                for (byte b : t.getAsByteArray()) array.add(b);
                yield array;
            }
            case IntArrayTag t -> {
                JsonArray array = new JsonArray();
                for (int i : t.getAsIntArray()) array.add(i);
                yield array;
            }
            case LongArrayTag t -> {
                JsonArray array = new JsonArray();
                for (long l : t.getAsLongArray()) array.add(longValue(l));
                yield array;
            }
            case CompoundTag t -> {
                JsonObject object = new JsonObject();
                for (String key : t.keySet()) object.add(key, toPrismarine(t.get(key)));
                yield object;
            }
            case ListTag t -> {
                // Write the element type the way ListTag.write does: a list mixing types is written as compounds,
                // each element that is not a compound (or looks like a wrapper) wrapped under an empty key.
                byte elementType = t.isEmpty() ? Tag.TAG_END : t.get(0).getId();
                for (Tag element : t) if (element.getId() != elementType) elementType = Tag.TAG_COMPOUND;
                JsonArray elements = new JsonArray();
                for (Tag element : t) {
                    if (elementType == Tag.TAG_COMPOUND && (!(element instanceof CompoundTag compound) || isWrapper(compound))) {
                        CompoundTag wrapper = new CompoundTag();
                        wrapper.put("", element);
                        element = wrapper;
                    }
                    elements.add(value(element));
                }
                JsonObject list = new JsonObject();
                list.addProperty("type", TYPE_NAMES[elementType]);
                list.add("value", elements);
                yield list;
            }
            default -> throw new IllegalArgumentException("Unexpected tag " + tag);
        };
    }

    private static boolean isWrapper(CompoundTag compound) {
        return compound.size() == 1 && compound.contains("");
    }

    /** prismarine-nbt's [high, low] pair of signed 32 bit halves. */
    private static JsonArray longValue(long value) {
        JsonArray pair = new JsonArray();
        pair.add((int) (value >> 32));
        pair.add((int) value);
        return pair;
    }
}

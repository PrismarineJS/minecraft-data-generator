package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class CommandsDataGenerator implements IDataGenerator {
    private static final Codec<SerializableArgument<?>> ARGUMENT_CODEC = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byNameCodec()
            .dispatch(SerializableArgument::type, SerializableArgument.Type::codec);

    @Override
    public String getDataName() {
        return "commands";
    }

    // Converts vanilla's commands report into minecraft-data's node format.
    @Override
    public JsonObject generateDataJson() {
        JsonObject report = Commands.createVanilla(Commands.CommandSelection.ALL, Commands.createValidationContext())
                .suggestionBox().dumpReport().getAsJsonObject();
        Map<String, JsonObject> parsers = new LinkedHashMap<>();
        JsonObject result = new JsonObject();
        result.add("root", convert("root", report, parsers));
        JsonArray parserArray = new JsonArray();
        parsers.values().forEach(parserArray::add);
        result.add("parsers", parserArray);
        return result;
    }

    private static JsonObject convert(String name, JsonObject node, Map<String, JsonObject> parsers) {
        JsonObject result = new JsonObject();
        result.addProperty("type", node.get("type").getAsString());
        result.addProperty("name", name);
        result.addProperty("executable", node.has("executable"));
        result.add("redirects", node.has("redirect") ? node.get("redirect") : new JsonArray());
        if (node.has("argument")) {
            JsonObject argument = node.getAsJsonObject("argument");
            JsonObject modifier = new JsonObject();
            new TreeMap<>(argument.asMap()).forEach((key, value) -> {
                if (!key.equals("type")) modifier.add(key, value);
            });
            JsonObject parser = new JsonObject();
            parser.add("parser", argument.get("type"));
            parser.add("modifier", modifier.isEmpty() ? JsonNull.INSTANCE : modifier);
            result.add("parser", parser);
            parsers.computeIfAbsent(parser.toString(), key -> {
                JsonObject info = parser.deepCopy();
                JsonArray examples = new JsonArray();
                ARGUMENT_CODEC.parse(JsonOps.INSTANCE, argument).getOrThrow().getExamples().forEach(examples::add);
                info.add("examples", examples);
                return info;
            });
        }
        JsonArray children = new JsonArray();
        if (node.has("children")) {
            new TreeMap<>(node.getAsJsonObject("children").asMap())
                    .forEach((childName, child) -> children.add(convert(childName, child.getAsJsonObject(), parsers)));
        }
        result.add("children", children);
        return result;
    }
}

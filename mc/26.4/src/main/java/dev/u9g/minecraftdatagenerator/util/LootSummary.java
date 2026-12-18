package dev.u9g.minecraftdatagenerator.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootTable;

import java.io.IOException;
import java.io.Reader;
import java.util.*;

/**
 * Summarizes a vanilla loot table into minecraft-data's blockLoot / entityLoot drop rows by evaluating the table's JSON.
 * <p>
 * Each row is one item entry. dropChance is the chance it drops, and stackSizeRange its count, for a tool or weapon with
 * no Fortune or Looting that is not shears, and no explosion. Rows split on what the format can express: Silk Touch
 * (silkTouch / noSilkTouch), the block's age (blockAge) and a player kill (playerKill). Any other condition a drop
 * depends on (another block state, the entity's variant, the damage source) is taken as met whenever it allows the drop.
 */
public class LootSummary {
    private final ResourceManager resources;
    private final Map<String, JsonElement> predicates = new HashMap<>();

    public LootSummary(ResourceManager resources) {
        this.resources = resources;
    }

    private record Context(boolean silkTouch, boolean playerKill, Map<String, String> blockState, Set<String> metVariants) {
    }

    /** A candidate a pool can pick: items it drops (an item, or a tag's items), or a loot table it rolls. */
    private record Leaf(String id, List<String> items, int weight, List<JsonObject> modifiers, JsonObject table) {
    }

    private record Drop(double chance, int min, int max) {
        static final Drop NONE = new Drop(0, 0, 0);

        Drop merge(Drop other) {
            if (chance == 0) return other;
            if (other.chance == 0) return this;
            return new Drop(Math.max(chance, other.chance), Math.min(min, other.min), Math.max(max, other.max));
        }
    }

    private record Outcome(List<Leaf> candidates, double probability) {
    }

    public JsonObject readTable(ResourceKey<LootTable> key) {
        return readTable(key.identifier());
    }

    private JsonObject readTable(Identifier id) {
        return read(id.withPath(path -> "loot_table/" + path + ".json")).getAsJsonObject();
    }

    private static List<String> tagItems(String tag) {
        TagKey<Item> key = TagKey.create(Registries.ITEM, Identifier.parse(tag.startsWith("#") ? tag.substring(1) : tag));
        List<String> items = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(key).forEach(holder -> items.add(BuiltInRegistries.ITEM.getKey(holder.value()).toString()));
        return items;
    }

    private JsonElement read(Identifier file) {
        try (Reader reader = resources.getResource(file).orElseThrow(() -> new IllegalStateException("Missing " + file)).openAsReader()) {
            return JsonParser.parseReader(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + file, e);
        }
    }

    private JsonElement predicate(String name) {
        return predicates.computeIfAbsent(name, n -> read(Identifier.parse(n).withPath(path -> "predicate/" + path + ".json")));
    }

    public JsonArray blockDrops(JsonObject table, Block block) {
        Set<String> referencedProperties = new TreeSet<>();
        Set<String> variants = new LinkedHashSet<>();
        collectDependencies(table, referencedProperties, variants);
        List<Property<?>> properties = block.getStateDefinition().getProperties().stream()
                .filter(property -> referencedProperties.contains(property.getName()))
                .toList();
        Property<?> age = properties.stream().filter(property -> property.getName().equals("age")).findFirst().orElse(null);

        Set<Map<String, String>> stateCombinations = new LinkedHashSet<>();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            Map<String, String> combination = new LinkedHashMap<>();
            for (Property<?> property : properties) combination.put(property.getName(), valueName(state, property));
            stateCombinations.add(combination);
        }

        // leaf -> silk touch -> age (or null) -> drop
        Map<Leaf, Map<Boolean, Map<String, Drop>>> drops = new LinkedHashMap<>();
        for (boolean silkTouch : new boolean[]{false, true}) {
            for (Map<String, String> blockState : stateCombinations) {
                for (Set<String> metVariants : subsets(variants)) {
                    Context context = new Context(silkTouch, false, blockState, metVariants);
                    String ageValue = age == null ? null : blockState.get("age");
                    evaluateTable(table, context).forEach((leaf, drop) -> drops
                            .computeIfAbsent(leaf, l -> new HashMap<>())
                            .computeIfAbsent(silkTouch, s -> new TreeMap<>(Comparator.nullsFirst(Comparator.comparingInt(Integer::parseInt))))
                            .merge(ageValue, drop, Drop::merge));
                }
            }
        }

        JsonArray rows = new JsonArray();
        drops.forEach((leaf, bySilkTouch) -> {
            List<Map.Entry<String, Drop>> withSilkTouch = ageRows(bySilkTouch.get(true));
            List<Map.Entry<String, Drop>> withoutSilkTouch = ageRows(bySilkTouch.get(false));
            for (String item : leaf.items) {
                if (withSilkTouch.equals(withoutSilkTouch)) {
                    for (var row : withSilkTouch) addRow(rows, item, row.getValue(), row.getKey(), null, null);
                } else {
                    for (var row : withSilkTouch) addRow(rows, item, row.getValue(), row.getKey(), "silkTouch", null);
                    for (var row : withoutSilkTouch) addRow(rows, item, row.getValue(), row.getKey(), "noSilkTouch", null);
                }
            }
        });
        return rows;
    }

    public JsonArray entityDrops(JsonObject table) {
        Set<String> variants = new LinkedHashSet<>();
        collectDependencies(table, new TreeSet<>(), variants);
        Map<Leaf, Map<Boolean, Drop>> drops = new LinkedHashMap<>();
        for (boolean playerKill : new boolean[]{false, true}) {
            for (Set<String> metVariants : subsets(variants)) {
                Context context = new Context(false, playerKill, Map.of(), metVariants);
                evaluateTable(table, context).forEach((leaf, drop) -> drops
                        .computeIfAbsent(leaf, l -> new HashMap<>())
                        .merge(playerKill, drop, Drop::merge));
            }
        }

        JsonArray rows = new JsonArray();
        drops.forEach((leaf, byPlayerKill) -> {
            Drop withPlayerKill = byPlayerKill.getOrDefault(true, Drop.NONE);
            Drop withoutPlayerKill = byPlayerKill.getOrDefault(false, Drop.NONE);
            for (String item : leaf.items) {
                if (withPlayerKill.equals(withoutPlayerKill)) {
                    addRow(rows, item, withPlayerKill, null, null, null);
                } else {
                    addRow(rows, item, withoutPlayerKill, null, null, null);
                    addRow(rows, item, withPlayerKill, null, null, "playerKill");
                }
            }
        });
        return rows;
    }

    /** The rows for one silk touch value: one without blockAge when the age does not matter, else one per age that drops. */
    private static List<Map.Entry<String, Drop>> ageRows(Map<String, Drop> byAge) {
        if (byAge == null) return List.of();
        List<Map.Entry<String, Drop>> dropping = byAge.entrySet().stream().filter(entry -> entry.getValue().chance > 0).toList();
        Set<Drop> distinct = new HashSet<>();
        dropping.forEach(entry -> distinct.add(entry.getValue()));
        if (distinct.isEmpty()) return List.of();
        boolean ageMatters = byAge.size() > 1 && (dropping.size() < byAge.size() || distinct.size() > 1);
        if (!ageMatters || (distinct.size() == 1 && dropping.size() > 1)) {
            // The format cannot list several ages for one row, so a drop shared by several ages names none
            return List.of(new AbstractMap.SimpleEntry<>(null, dropping.getFirst().getValue()));
        }
        return dropping;
    }

    private static void addRow(JsonArray rows, String item, Drop drop, String age, String silkTouchFlag, String playerKillFlag) {
        if (drop.chance == 0) return;
        JsonObject row = new JsonObject();
        row.addProperty("item", Identifier.parse(item).getPath());
        // Write a whole chance as 1, the way the existing loot data does
        row.addProperty("dropChance", drop.chance == Math.rint(drop.chance) ? (Number) (long) drop.chance : drop.chance);
        JsonArray range = new JsonArray();
        range.add(drop.min);
        range.add(drop.max);
        row.add("stackSizeRange", range);
        if (age != null) row.addProperty("blockAge", Integer.parseInt(age));
        if (silkTouchFlag != null) row.addProperty(silkTouchFlag, true);
        if (playerKillFlag != null) row.addProperty(playerKillFlag, true);
        if (!rows.contains(row)) rows.add(row);
    }

    // ---- Evaluation ----

    private Map<Leaf, Drop> evaluateTable(JsonObject table, Context context) {
        return evaluateTable(table, "", context);
    }

    private Map<Leaf, Drop> evaluateTable(JsonObject table, String idPrefix, Context context) {
        Map<Leaf, Drop> result = new LinkedHashMap<>();
        List<JsonObject> tableModifiers = modifiers(table);
        JsonArray pools = table.has("pools") ? table.getAsJsonArray("pools") : new JsonArray();
        for (int poolIndex = 0; poolIndex < pools.size(); poolIndex++) {
            JsonObject pool = pools.get(poolIndex).getAsJsonObject();
            double poolChance = condition(pool.get("condition"), context);
            int maxRolls = (int) Math.round(range(pool.get("rolls"))[1]);

            List<JsonObject> outerModifiers = new ArrayList<>(modifiers(pool));
            outerModifiers.addAll(tableModifiers);

            // Each top-level entry expands to a random candidate list; the pool then picks one candidate by weight
            List<Outcome> outcomes = List.of(new Outcome(List.of(), 1));
            JsonArray entries = pool.getAsJsonArray("entries");
            for (int entryIndex = 0; entryIndex < entries.size(); entryIndex++) {
                List<Outcome> entryOutcomes = expand(entries.get(entryIndex).getAsJsonObject(), idPrefix + poolIndex + "/" + entryIndex, outerModifiers, context);
                List<Outcome> combined = new ArrayList<>();
                for (Outcome a : outcomes) {
                    for (Outcome b : entryOutcomes) {
                        List<Leaf> candidates = new ArrayList<>(a.candidates);
                        candidates.addAll(b.candidates);
                        combined.add(new Outcome(candidates, a.probability * b.probability));
                    }
                }
                outcomes = combined;
            }

            Map<Leaf, Double> perRoll = new LinkedHashMap<>();
            for (Outcome outcome : outcomes) {
                int totalWeight = outcome.candidates.stream().mapToInt(Leaf::weight).sum();
                for (Leaf leaf : outcome.candidates) {
                    perRoll.merge(leaf, outcome.probability * leaf.weight / totalWeight, Double::sum);
                }
            }
            perRoll.forEach((leaf, chance) -> {
                double once = poolChance * chance;
                double rolled = maxRolls == 1 ? once : 1 - Math.pow(1 - once, maxRolls);
                if (leaf.table != null) {
                    // A loot table entry drops what its table rolls
                    evaluateTable(leaf.table, leaf.id + ">", context).forEach((inner, drop) ->
                            result.put(inner, new Drop(rolled * drop.chance, drop.min, drop.max * maxRolls)));
                    return;
                }
                int[] count = count(leaf.modifiers, context);
                result.put(leaf, new Drop(rolled, count[0], count[1] * maxRolls));
            });
        }
        return result;
    }

    private List<Outcome> expand(JsonObject entry, String id, List<JsonObject> outerModifiers, Context context) {
        double chance = condition(entry.get("condition"), context);
        String type = entry.get("type").getAsString();
        List<Outcome> outcomes = new ArrayList<>();
        switch (type) {
            case "minecraft:item", "minecraft:tag", "minecraft:loot_table", "minecraft:dynamic", "minecraft:empty" -> {
                List<JsonObject> leafModifiers = new ArrayList<>(modifiers(entry));
                leafModifiers.addAll(outerModifiers);
                int weight = entry.has("weight") ? entry.get("weight").getAsInt() : 1;
                List<Leaf> leaves = new ArrayList<>();
                switch (type) {
                    case "minecraft:item" -> leaves.add(new Leaf(id, List.of(entry.get("name").getAsString()), weight, leafModifiers, null));
                    case "minecraft:tag" -> {
                        List<String> items = tagItems(entry.get("items").getAsString());
                        if (entry.get("expand").getAsBoolean()) {
                            // Each item in the tag is its own candidate
                            for (String item : items) leaves.add(new Leaf(id + "/" + item, List.of(item), weight, leafModifiers, null));
                        } else {
                            leaves.add(new Leaf(id, items, weight, leafModifiers, null));
                        }
                    }
                    case "minecraft:loot_table" -> {
                        JsonElement value = entry.get("value");
                        JsonObject table = value.isJsonPrimitive() ? readTable(Identifier.parse(value.getAsString())) : value.getAsJsonObject();
                        leaves.add(new Leaf(id, List.of(), weight, leafModifiers, table));
                    }
                    default -> leaves.add(new Leaf(id, List.of(), weight, leafModifiers, null));
                }
                // An expanded tag offers all its items as candidates at once
                outcomes.add(new Outcome(leaves, chance));
            }
            case "minecraft:alternatives" -> {
                // The first child that expands wins
                double remaining = chance;
                JsonArray children = entry.getAsJsonArray("children");
                for (int i = 0; i < children.size(); i++) {
                    double failed = 0;
                    for (Outcome child : expand(children.get(i).getAsJsonObject(), id + "/" + i, outerModifiers, context)) {
                        if (child.candidates.isEmpty()) failed += child.probability;
                        else outcomes.add(new Outcome(child.candidates, remaining * child.probability));
                    }
                    remaining *= failed;
                }
                outcomes.add(new Outcome(List.of(), remaining));
                chance = 1;
            }
            default -> throw new IllegalArgumentException("Unsupported loot entry type " + type);
        }
        outcomes.add(new Outcome(List.of(), 1 - chance));
        return outcomes;
    }

    /** The chance a condition holds in the context. Silk touch, player kill and block state are known; random conditions give their base chance. */
    private double condition(JsonElement condition, Context context) {
        if (condition == null) return 1;
        if (condition.isJsonPrimitive()) return condition(predicate(condition.getAsString()), context);
        if (condition.isJsonArray()) {
            double all = 1;
            for (JsonElement term : condition.getAsJsonArray()) all *= condition(term, context);
            return all;
        }
        JsonObject object = condition.getAsJsonObject();
        String type = object.get("type").getAsString();
        return switch (type) {
            case "minecraft:survives_explosion" -> 1;
            case "minecraft:inverted" -> 1 - condition(object.get("term"), context);
            case "minecraft:all_of" -> condition(object.get("terms"), context);
            case "minecraft:any_of" -> {
                double none = 1;
                for (JsonElement term : object.getAsJsonArray("terms")) none *= 1 - condition(term, context);
                yield 1 - none;
            }
            case "minecraft:table_bonus" -> object.getAsJsonArray("chances").get(0).getAsDouble();
            case "minecraft:random_chance" -> mean(object.get("chance"));
            case "minecraft:random_chance_with_enchanted_bonus" -> object.get("unenchanted_chance").getAsDouble();
            case "minecraft:killed_by_player" -> context.playerKill ? 1 : 0;
            case "minecraft:match_block" -> matchesState(object, context) ? 1 : 0;
            case "minecraft:match_tool" -> isSilkTouch(object) ? (context.silkTouch ? 1 : 0)
                    : isShears(object) ? 0
                    : context.metVariants.contains(object.toString()) ? 1 : 0;
            default -> context.metVariants.contains(object.toString()) ? 1 : 0;
        };
    }

    private static boolean isSilkTouch(JsonObject matchTool) {
        return matchTool.toString().contains("\"minecraft:silk_touch\"");
    }

    private static boolean isShears(JsonObject matchTool) {
        return matchTool.toString().contains("\"minecraft:shears\"");
    }

    private static boolean matchesState(JsonObject matchBlock, Context context) {
        if (!matchBlock.has("state")) return true;
        for (var entry : matchBlock.getAsJsonObject("state").entrySet()) {
            String value = context.blockState.get(entry.getKey());
            if (value == null) return false;
            JsonElement expected = entry.getValue();
            if (expected.isJsonPrimitive()) {
                if (!expected.getAsString().equals(value)) return false;
            } else {
                JsonObject bounds = expected.getAsJsonObject();
                int number = Integer.parseInt(value);
                if (bounds.has("min") && number < bounds.get("min").getAsInt()) return false;
                if (bounds.has("max") && number > bounds.get("max").getAsInt()) return false;
            }
        }
        return true;
    }

    /** The count range after the item's modifiers, entry first, then pool, then table. */
    private int[] count(List<JsonObject> modifiers, Context context) {
        double min = 1, max = 1;
        for (JsonObject modifier : modifiers) {
            String type = modifier.get("type").getAsString();
            double applies = condition(modifier.get("condition"), context);
            if (applies == 0) continue;
            double newMin = min, newMax = max;
            switch (type) {
                case "minecraft:set_count" -> {
                    double[] set = range(modifier.get("count"));
                    boolean add = modifier.has("add") && modifier.get("add").getAsBoolean();
                    newMin = add ? min + set[0] : set[0];
                    newMax = add ? max + set[1] : set[1];
                }
                case "minecraft:apply_bonus" -> {
                    // Without Fortune only binomial_with_bonus_count still adds: Binomial(extra, probability)
                    if (modifier.get("formula").getAsString().equals("minecraft:binomial_with_bonus_count")) {
                        newMax = max + modifier.getAsJsonObject("parameters").get("extra").getAsInt();
                    }
                }
                case "minecraft:limit_count" -> {
                    JsonObject limit = modifier.getAsJsonObject("limit");
                    if (limit.has("min")) {
                        double low = range(limit.get("min"))[0];
                        newMin = Math.max(min, low);
                        newMax = Math.max(max, low);
                    }
                    if (limit.has("max")) {
                        double high = range(limit.get("max"))[1];
                        newMin = Math.min(newMin, high);
                        newMax = Math.min(newMax, high);
                    }
                }
                default -> {
                    // Does not change the count without Looting
                }
            }
            if (applies == 1) {
                min = newMin;
                max = newMax;
            } else {
                min = Math.min(min, newMin);
                max = Math.max(max, newMax);
            }
        }
        // A count below one drops nothing
        return new int[]{(int) Math.max(0, Math.round(min)), (int) Math.max(0, Math.round(max))};
    }

    /** The [min, max] of a number provider. */
    private static double[] range(JsonElement number) {
        if (number == null) return new double[]{1, 1};
        if (number.isJsonPrimitive()) {
            double value = number.getAsDouble();
            return new double[]{value, value};
        }
        JsonObject object = number.getAsJsonObject();
        return switch (object.get("type").getAsString()) {
            case "minecraft:constant" -> range(object.get("value"));
            case "minecraft:uniform" -> new double[]{range(object.get("min"))[0], range(object.get("max"))[1]};
            case "minecraft:binomial" -> new double[]{0, range(object.get("n"))[1]};
            default -> throw new IllegalArgumentException("Unsupported number provider " + object);
        };
    }

    private static double mean(JsonElement number) {
        double[] range = range(number);
        return (range[0] + range[1]) / 2;
    }

    private static List<JsonObject> modifiers(JsonObject owner) {
        JsonElement modifier = owner.get("modifier");
        if (modifier == null) return List.of();
        if (modifier.isJsonObject()) return List.of(modifier.getAsJsonObject());
        List<JsonObject> list = new ArrayList<>();
        modifier.getAsJsonArray().forEach(element -> list.add(element.getAsJsonObject()));
        return list;
    }

    // ---- What a table depends on ----

    /** Collects the block state properties the table matches and the conditions it treats as variants. */
    private void collectDependencies(JsonElement element, Set<String> properties, Set<String> variants) {
        if (element == null || element.isJsonNull()) return;
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child -> collectDependencies(child, properties, variants));
            return;
        }
        if (!element.isJsonObject()) return;
        JsonObject object = element.getAsJsonObject();
        for (var entry : object.entrySet()) {
            if (entry.getKey().equals("condition") || entry.getKey().equals("term") || entry.getKey().equals("terms")) {
                collectConditions(entry.getValue(), properties, variants);
            } else {
                collectDependencies(entry.getValue(), properties, variants);
            }
        }
    }

    private void collectConditions(JsonElement condition, Set<String> properties, Set<String> variants) {
        if (condition.isJsonPrimitive()) {
            collectConditions(predicate(condition.getAsString()), properties, variants);
            return;
        }
        if (condition.isJsonArray()) {
            condition.getAsJsonArray().forEach(term -> collectConditions(term, properties, variants));
            return;
        }
        JsonObject object = condition.getAsJsonObject();
        switch (object.get("type").getAsString()) {
            case "minecraft:inverted" -> collectConditions(object.get("term"), properties, variants);
            case "minecraft:all_of", "minecraft:any_of" -> collectConditions(object.get("terms"), properties, variants);
            case "minecraft:match_block" -> {
                if (object.has("state")) properties.addAll(object.getAsJsonObject("state").keySet());
            }
            case "minecraft:match_tool" -> {
                if (!isSilkTouch(object) && !isShears(object)) variants.add(object.toString());
            }
            case "minecraft:survives_explosion", "minecraft:table_bonus", "minecraft:random_chance",
                 "minecraft:random_chance_with_enchanted_bonus", "minecraft:killed_by_player" -> {
            }
            default -> variants.add(object.toString());
        }
    }

    /** The variant combinations to try: none, each alone and each pair, enough for any drop in the vanilla tables. */
    private static List<Set<String>> subsets(Set<String> variants) {
        List<String> list = new ArrayList<>(variants);
        List<Set<String>> subsets = new ArrayList<>();
        subsets.add(Set.of());
        for (int i = 0; i < list.size(); i++) {
            subsets.add(Set.of(list.get(i)));
            for (int j = i + 1; j < list.size(); j++) subsets.add(Set.of(list.get(i), list.get(j)));
        }
        return subsets;
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }
}

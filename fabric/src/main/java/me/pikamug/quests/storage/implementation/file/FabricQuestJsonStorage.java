package me.pikamug.quests.storage.implementation.file;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.actions.Action;
import me.pikamug.quests.conditions.Condition;
import me.pikamug.quests.exceptions.QuestFormatException;
import me.pikamug.quests.quests.FabricQuest;
import me.pikamug.quests.quests.Quest;
import me.pikamug.quests.quests.components.FabricStage;
import me.pikamug.quests.quests.components.Stage;
import me.pikamug.quests.storage.implementation.QuestStorageImpl;
import me.pikamug.quests.util.FabricConfigUtil;
import me.pikamug.quests.util.FabricItemUtil;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.util.FabricMiscUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FabricQuestJsonStorage implements QuestStorageImpl {

    private static final Set<String> INDEX_FILES = new java.util.HashSet<String>() {{
        add("quests.json");
        add("actions.json");
        add("conditions.json");
    }};

    private final FabricQuestsPlugin plugin;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Path storageDir;

    public FabricQuestJsonStorage(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override public FabricQuestsPlugin getPlugin() { return plugin; }
    @Override public String getImplementationName() { return "JSON"; }

    @Override
    public void init() throws Exception {
        storageDir = plugin.getPluginDataFolder().toPath().resolve("storage");
        if (!Files.exists(storageDir)) {
            Files.createDirectories(storageDir);
        }
        removeLegacyIndividualFiles();
        loadQuests();
    }

    @Override
    public void close() {}

    /**
     * Deletes quest/action/condition files written as individual {@code storage/<name>.json}
     * entries by older builds of this port. Those files were pure duplicates of the entries
     * in the {@code quests.json}, {@code actions.json} and {@code conditions.json} index files
     * and should never have been generated (see the Bukkit module for parity).
     */
    private void removeLegacyIndividualFiles() {
        try (java.util.stream.Stream<java.nio.file.Path> stream = Files.list(storageDir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                    .filter(p -> !INDEX_FILES.contains(p.getFileName().toString()))
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                            plugin.getPluginLogger().info("Removed legacy individual storage file {}", p.getFileName());
                        } catch (final Exception e) {
                            plugin.getPluginLogger().error("Failed to remove legacy storage file {}", p, e);
                        }
                    });
        } catch (final Exception e) {
            plugin.getPluginLogger().error("Failed to list storage directory", e);
        }
    }

    @Override
    public Quest loadQuest(final String name) throws QuestFormatException {
        final JsonObject json = indexEntry("quests.json", name);
        if (json == null) return null;
        return parseQuest(name, json);
    }

    private JsonObject indexEntry(final String indexName, final String name) {
        final Path indexFile = storageDir.resolve(indexName);
        if (!Files.exists(indexFile)) return null;
        try (Reader reader = Files.newBufferedReader(indexFile)) {
            final JsonObject root = gson.fromJson(reader, JsonObject.class);
            if (root != null && root.has(name) && root.get(name).isJsonObject()) {
                return root.getAsJsonObject(name);
            }
        } catch (final Exception e) {
            plugin.getPluginLogger().error("Failed to read '{}' from {}", name, indexName, e);
        }
        return null;
    }

    /**
     * Returns the raw quest definition stored in the {@code quests.json} index for the given
     * quest id, or {@code null} if no such entry exists.
     *
     * @param name the quest id to look up
     * @return the quest JSON, or {@code null}
     */
    public JsonObject getQuestData(final String name) {
        return indexEntry("quests.json", name);
    }

    private ServerLevel getLevel(final String name) {
        if (plugin.getServer() == null) {
            return null;
        }
        for (final ServerLevel level : plugin.getServer().getAllLevels()) {
            final String id = level.dimension().identifier().toString();
            if (id.equalsIgnoreCase(name) || level.dimension().identifier().getPath().equalsIgnoreCase(name)) {
                return level;
            }
        }
        return null;
    }

    private Quest parseQuest(final String name, final JsonObject json) throws QuestFormatException {
        final FabricQuest quest = new FabricQuest(plugin);
        quest.setId(name);
        if (!json.has("name")) {
            throw new QuestFormatException("'name' is missing", name);
        }
        quest.setName(json.get("name").getAsString());
        if (!json.has("ask-message")) {
            throw new QuestFormatException("'ask-message' is missing", name);
        }
        quest.setDescription(json.get("ask-message").getAsString());
        if (!json.has("finish-message")) {
            throw new QuestFormatException("'finish-message' is missing", name);
        }
        quest.setFinished(json.get("finish-message").getAsString());
        if (json.has("region")) quest.setRegionStart(json.get("region").getAsString());
        if (json.has("block-start-x") || json.has("block-start-y") || json.has("block-start-z")) {
            if (!json.has("block-start-x") || !json.has("block-start-y") || !json.has("block-start-z")) {
                throw new QuestFormatException("'block-start' has invalid location format", name);
            }
            try {
                final BlockPos pos = new BlockPos(
                        json.get("block-start-x").getAsInt(),
                        json.get("block-start-y").getAsInt(),
                        json.get("block-start-z").getAsInt());
                ServerLevel level = null;
                if (json.has("block-start-world")) {
                    level = getLevel(json.get("block-start-world").getAsString());
                }
                if (level == null && plugin.getServer() != null) {
                    level = plugin.getServer().overworld();
                }
                if (level != null) {
                    quest.setBlockStart(new FabricLocation(level, pos));
                }
            } catch (final Exception e) {
                throw new QuestFormatException("'block-start' has invalid location", name);
            }
        }
        if (json.has("npc-giver-uuid")) {
            try {
                quest.setNpcStart(UUID.fromString(json.get("npc-giver-uuid").getAsString()));
            } catch (final Exception e) {
                throw new QuestFormatException("'npc-giver-uuid' has invalid UUID", name);
            }
        }
        if (json.has("gui-display")) {
            final JsonElement displayElement = json.get("gui-display");
            final ItemStack display = displayElement.isJsonObject()
                    ? FabricItemUtil.deserializeFromJson(displayElement)
                    : FabricItemUtil.readItemStack(displayElement.getAsString());
            if (display.isEmpty()) {
                throw new QuestFormatException("'gui-display' has invalid item format", name);
            }
            quest.setGUIDisplay(display);
        }
        // Parse requirements
        if (json.has("requirements")) {
            if (!json.get("requirements").isJsonObject()) {
                throw new QuestFormatException("'requirements' is not an object", name);
            }
            final JsonObject reqJson = json.getAsJsonObject("requirements");
            parseRequirements(quest, reqJson);
        }
        // Parse planner
        if (json.has("planner")) {
            if (!json.get("planner").isJsonObject()) {
                throw new QuestFormatException("'planner' is not an object", name);
            }
            final JsonObject plnJson = json.getAsJsonObject("planner");
            parsePlanner(quest, plnJson);
        }
        // Parse rewards
        if (json.has("rewards")) {
            if (!json.get("rewards").isJsonObject()) {
                throw new QuestFormatException("'rewards' is not an object", name);
            }
            final JsonObject rewJson = json.getAsJsonObject("rewards");
            parseRewards(quest, rewJson);
        }
        // Parse options
        if (json.has("options")) {
            if (!json.get("options").isJsonObject()) {
                throw new QuestFormatException("'options' is not an object", name);
            }
            final JsonObject optJson = json.getAsJsonObject("options");
            parseOptions(quest, optJson);
        }
        // Parse stages
        if (json.has("stages")) {
            if (!json.get("stages").isJsonArray()) {
                throw new QuestFormatException("'stages' is not a list", name);
            }
            final JsonArray stagesArray = json.getAsJsonArray("stages");
            final LinkedList<Stage> stages = new LinkedList<>();
            for (int i = 0; i < stagesArray.size(); i++) {
                if (!stagesArray.get(i).isJsonObject()) {
                    throw new QuestFormatException("'stages' has invalid entry at index " + i, name);
                }
                final JsonObject stageJson = stagesArray.get(i).getAsJsonObject();
                try {
                    final FabricStage stage = parseStage(stageJson);
                    stages.add(stage);
                } catch (final Exception e) {
                    throw new QuestFormatException("Stage " + (i + 1) + " is invalid", name);
                }
            }
            quest.getStages().addAll(stages);
        }
        return quest;
    }

    private FabricStage parseStage(final JsonObject json) {
        final FabricStage stage = new FabricStage();
        if (json.has("start-message")) stage.setStartMessage(json.get("start-message").getAsString());
        if (json.has("complete-message")) stage.setCompleteMessage(json.get("complete-message").getAsString());
        if (json.has("delay")) stage.setDelay(json.get("delay").getAsLong() * 1000L);
        if (json.has("delay-message")) stage.setDelayMessage(json.get("delay-message").getAsString());
        if (json.has("password-displays")) {
            final JsonArray arr = json.getAsJsonArray("password-displays");
            final LinkedList<String> list = new LinkedList<>();
            arr.forEach(e -> list.add(e.getAsString()));
            stage.setPasswordDisplays(list);
        }
        if (json.has("password-phrases")) {
            final JsonArray arr = json.getAsJsonArray("password-phrases");
            final LinkedList<String> list = new LinkedList<>();
            arr.forEach(e -> list.add(e.getAsString()));
            stage.setPasswordPhrases(list);
        }
        parseBlockList(json, "break-block-names", "break-block-amounts", "break-block-durability",
                stage, "break");
        parseBlockList(json, "damage-block-names", "damage-block-amounts", "damage-block-durability",
                stage, "damage");
        parseBlockList(json, "place-block-names", "place-block-amounts", "place-block-durability",
                stage, "place");
        parseBlockList(json, "use-block-names", "use-block-amounts", "use-block-durability",
                stage, "use");
        parseItemList(json, "items-to-craft", stage, "craft");
        parseItemList(json, "items-to-smelt", stage, "smelt");
        parseItemList(json, "items-to-enchant", stage, "enchant");
        parseItemList(json, "items-to-brew", stage, "brew");
        parseItemList(json, "items-to-consume", stage, "consume");
        parseItemList(json, "items-to-deliver", stage, "deliver");
        if (json.has("npc-delivery-uuids")) {
            final JsonArray arr = json.getAsJsonArray("npc-delivery-uuids");
            final LinkedList<UUID> targets = new LinkedList<>();
            arr.forEach(e -> {
                try { targets.add(UUID.fromString(e.getAsString())); } catch (final Exception ignored) {}
            });
            stage.setItemDeliveryTargets(targets);
        }
        if (json.has("delivery-messages")) {
            final JsonArray arr = json.getAsJsonArray("delivery-messages");
            final LinkedList<String> msgs = new LinkedList<>();
            arr.forEach(e -> msgs.add(e.getAsString()));
            stage.setDeliverMessages(msgs);
        }
        if (json.has("mobs-to-kill")) {
            final JsonArray arr = json.getAsJsonArray("mobs-to-kill");
            final LinkedList<EntityType<?>> mobs = new LinkedList<>();
            arr.forEach(e -> {
                final EntityType<?> type = FabricMiscUtil.getProperMobType(e.getAsString());
                if (type != null) {
                    mobs.add(type);
                } else {
                    plugin.getPluginLogger().warn("Invalid mobs-to-kill entry: {}", e.getAsString());
                }
            });
            stage.setMobsToKill(mobs);
        }
        if (json.has("mob-amounts")) {
            final JsonArray arr = json.getAsJsonArray("mob-amounts");
            final LinkedList<Integer> nums = new LinkedList<>();
            arr.forEach(e -> nums.add(e.getAsInt()));
            stage.setMobNumToKill(nums);
        }
        if (json.has("npc-uuids-to-talk-to")) {
            final JsonArray arr = json.getAsJsonArray("npc-uuids-to-talk-to");
            final LinkedList<UUID> npcs = new LinkedList<>();
            arr.forEach(e -> {
                try { npcs.add(UUID.fromString(e.getAsString())); } catch (final Exception ignored) {}
            });
            stage.setNpcsToInteract(npcs);
        }
        if (json.has("npc-uuids-to-kill")) {
            final JsonArray arr = json.getAsJsonArray("npc-uuids-to-kill");
            final LinkedList<UUID> npcs = new LinkedList<>();
            arr.forEach(e -> {
                try { npcs.add(UUID.fromString(e.getAsString())); } catch (final Exception ignored) {}
            });
            stage.setNpcsToKill(npcs);
        }
        if (json.has("npc-kill-amounts")) {
            final JsonArray arr = json.getAsJsonArray("npc-kill-amounts");
            final LinkedList<Integer> nums = new LinkedList<>();
            arr.forEach(e -> nums.add(e.getAsInt()));
            stage.setNpcNumToKill(nums);
        }
        if (json.has("players-to-kill")) {
            stage.setPlayersToKill(json.get("players-to-kill").getAsInt());
        }
        if (json.has("locations-to-kill")) {
            final JsonArray arr = json.getAsJsonArray("locations-to-kill");
            final LinkedList<FabricLocation> locs = new LinkedList<>();
            arr.forEach(e -> {
                final FabricLocation loc = FabricConfigUtil.getLocation(e.getAsString());
                if (loc != null) {
                    locs.add(loc);
                } else {
                    plugin.getPluginLogger().warn("Invalid locations-to-kill entry: {}", e.getAsString());
                }
            });
            stage.setLocationsToKillWithin(locs);
        }
        if (json.has("kill-location-radii")) {
            final JsonArray arr = json.getAsJsonArray("kill-location-radii");
            final LinkedList<Integer> radii = new LinkedList<>();
            arr.forEach(e -> radii.add(e.getAsInt()));
            stage.setRadiiToKillWithin(radii);
        }
        if (json.has("kill-location-names")) {
            final JsonArray arr = json.getAsJsonArray("kill-location-names");
            final LinkedList<String> names = new LinkedList<>();
            arr.forEach(e -> names.add(e.getAsString()));
            stage.setKillNames(names);
        }
        if (json.has("locations-to-reach")) {
            final JsonArray arr = json.getAsJsonArray("locations-to-reach");
            final LinkedList<FabricLocation> locs = new LinkedList<>();
            arr.forEach(e -> {
                final FabricLocation loc = FabricConfigUtil.getLocation(e.getAsString());
                if (loc != null) {
                    locs.add(loc);
                } else {
                    plugin.getPluginLogger().warn("Invalid locations-to-reach entry: {}", e.getAsString());
                }
            });
            stage.setLocationsToReach(locs);
        }
        if (json.has("reach-location-radii")) {
            final JsonArray arr = json.getAsJsonArray("reach-location-radii");
            final LinkedList<Integer> radii = new LinkedList<>();
            arr.forEach(e -> radii.add(e.getAsInt()));
            stage.setRadiiToReachWithin(radii);
        }
        if (json.has("reach-location-names")) {
            final JsonArray arr = json.getAsJsonArray("reach-location-names");
            final LinkedList<String> names = new LinkedList<>();
            arr.forEach(e -> names.add(e.getAsString()));
            stage.setLocationNames(names);
        }
        if (json.has("mobs-to-tame")) {
            final JsonArray arr = json.getAsJsonArray("mobs-to-tame");
            final LinkedList<EntityType<?>> mobs = new LinkedList<>();
            arr.forEach(e -> {
                final EntityType<?> type = FabricMiscUtil.getProperMobType(e.getAsString());
                if (type != null) {
                    mobs.add(type);
                } else {
                    plugin.getPluginLogger().warn("Invalid mobs-to-tame entry: {}", e.getAsString());
                }
            });
            stage.setMobsToTame(mobs);
        }
        if (json.has("mob-tame-amounts")) {
            final JsonArray arr = json.getAsJsonArray("mob-tame-amounts");
            final LinkedList<Integer> nums = new LinkedList<>();
            arr.forEach(e -> nums.add(e.getAsInt()));
            stage.setMobNumToTame(nums);
        }
        if (json.has("sheep-to-shear")) {
            final JsonArray arr = json.getAsJsonArray("sheep-to-shear");
            final LinkedList<DyeColor> sheep = new LinkedList<>();
            arr.forEach(e -> {
                final DyeColor color = FabricMiscUtil.getProperDyeColor(e.getAsString());
                if (color != null) {
                    sheep.add(color);
                } else {
                    plugin.getPluginLogger().warn("Invalid sheep-to-shear entry: {}", e.getAsString());
                }
            });
            stage.setSheepToShear(sheep);
        }
        if (json.has("sheep-amounts")) {
            final JsonArray arr = json.getAsJsonArray("sheep-amounts");
            final LinkedList<Integer> nums = new LinkedList<>();
            arr.forEach(e -> nums.add(e.getAsInt()));
            stage.setSheepNumToShear(nums);
        }
        if (json.has("fish-to-catch")) stage.setFishToCatch(json.get("fish-to-catch").getAsInt());
        if (json.has("cows-to-milk")) stage.setCowsToMilk(json.get("cows-to-milk").getAsInt());
        if (json.has("objective-override")) {
            final JsonElement element = json.get("objective-override");
            final LinkedList<String> overrides = new LinkedList<>();
            if (element.isJsonArray()) {
                element.getAsJsonArray().forEach(e -> overrides.add(e.getAsString()));
            } else {
                // Legacy
                overrides.add(element.getAsString());
            }
            stage.setObjectiveOverrides(overrides);
        }
        parseStageAction(json, "start-event", stage, "start");
        parseStageAction(json, "finish-event", stage, "finish");
        parseStageAction(json, "fail-event", stage, "fail");
        parseStageAction(json, "death-event", stage, "death");
        parseStageAction(json, "disconnect-event", stage, "disconnect");
        parseTriggeredActions(json, "chat-events", "chat-event-triggers", stage, true);
        parseTriggeredActions(json, "command-events", "command-event-triggers", stage, false);
        if (json.has("condition")) {
            final Condition condition = resolveCondition(json.get("condition").getAsString());
            if (condition != null) {
                stage.setCondition(condition);
            } else {
                plugin.getPluginLogger().error("Failed to load condition '{}' for stage", json.get("condition").getAsString());
            }
        }
        return stage;
    }

    private void parseStageAction(final JsonObject json, final String key, final FabricStage stage,
                                  final String type) {
        if (!json.has(key)) return;
        final Action action = resolveAction(json.get(key).getAsString());
        if (action == null) {
            plugin.getPluginLogger().error("Failed to load action '{}' for stage '{}'",
                    json.get(key).getAsString(), type);
            return;
        }
        if (type.equals("start")) {
            stage.setStartAction(action);
        } else if (type.equals("finish")) {
            stage.setFinishAction(action);
        } else if (type.equals("fail")) {
            stage.setFailAction(action);
        } else if (type.equals("death")) {
            stage.setDeathAction(action);
        } else if (type.equals("disconnect")) {
            stage.setDisconnectAction(action);
        }
    }

    private void parseTriggeredActions(final JsonObject json, final String eventsKey,
                                       final String triggersKey, final FabricStage stage, final boolean chat) {
        if (!json.has(eventsKey) || !json.get(eventsKey).isJsonArray()) return;
        final JsonArray events = json.getAsJsonArray(eventsKey);
        final JsonArray triggers = json.has(triggersKey) ? json.getAsJsonArray(triggersKey) : null;
        final Map<String, Action> actions = new LinkedHashMap<>();
        for (int i = 0; i < events.size(); i++) {
            if (triggers == null || triggers.size() <= i) {
                return;
            }
            final Action action = resolveAction(events.get(i).getAsString());
            if (action != null) {
                actions.put(triggers.get(i).getAsString(), action);
            } else {
                plugin.getPluginLogger().error("Failed to load action '{}' for stage", events.get(i).getAsString());
            }
        }
        if (chat) {
            stage.setChatActions(actions);
        } else {
            stage.setCommandActions(actions);
        }
    }

    private Action resolveAction(final String name) {
        for (final Action action : plugin.getLoadedActions()) {
            if (action.getName().equals(name)) {
                return action;
            }
        }
        return null;
    }

    private Condition resolveCondition(final String name) {
        for (final Condition condition : plugin.getLoadedConditions()) {
            if (condition.getName().equals(name)) {
                return condition;
            }
        }
        return null;
    }

    private void parseBlockList(final JsonObject json, final String key, final String amountKey,
                                final String durabilityKey, final FabricStage stage, final String type) {
        if (json.has(key)) {
            final JsonArray arr = json.getAsJsonArray(key);
            final LinkedList<ItemStack> list = new LinkedList<>();
            arr.forEach(e -> {
                if (e.isJsonObject()) {
                    list.add(FabricItemUtil.deserializeFromJson(e.getAsJsonObject()));
                } else {
                    list.add(FabricItemUtil.readItemStack(normalizeBlockName(e.getAsString())));
                }
            });
            final LinkedList<Integer> amounts = new LinkedList<>();
            if (json.has(amountKey)) {
                json.getAsJsonArray(amountKey).forEach(a -> amounts.add(a.getAsInt()));
            }
            while (amounts.size() < list.size()) {
                amounts.add(1);
            }
            for (int i = 0; i < list.size(); i++) {
                final ItemStack goal = list.get(i);
                if (goal != null && !goal.isEmpty()) {
                    goal.setCount(Math.max(1, amounts.get(i)));
                }
            }
            final LinkedList<Short> durability = new LinkedList<>();
            if (json.has(durabilityKey)) {
                for (final JsonElement e : json.getAsJsonArray(durabilityKey)) {
                    final short value = e.getAsShort();
                    durability.add(value < 0 ? (short) 0 : value);
                }
            }
            while (durability.size() < list.size()) {
                durability.add((short) 0);
            }
            switch (type) {
                case "break": {
                    stage.setBlocksToBreak(list);
                    stage.setBlocksToBreakAmounts(amounts);
                    stage.setBlocksToBreakDurability(durability);
                }
                case "damage": {
                    stage.setBlocksToDamage(list);
                    stage.setBlocksToDamageAmounts(amounts);
                    stage.setBlocksToDamageDurability(durability);
                }
                case "place": {
                    stage.setBlocksToPlace(list);
                    stage.setBlocksToPlaceAmounts(amounts);
                    stage.setBlocksToPlaceDurability(durability);
                }
                case "use": {
                    stage.setBlocksToUse(list);
                    stage.setBlocksToUseAmounts(amounts);
                    stage.setBlocksToUseDurability(durability);
                }
            }
        }
    }

    /**
     * Normalizes a block name read from config. Plain names such as {@code DIRT}
     * are given the default {@code minecraft:} namespace so they can be resolved
     * against the item registry (e.g. {@code minecraft:dirt}). Values that already
     * carry a namespace are left untouched, just lowercased.
     */
    private String normalizeBlockName(final String name) {
        if (name == null) {
            return null;
        }
        final String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        if (trimmed.contains(":")) {
            return trimmed.toLowerCase();
        }
        return "minecraft:" + trimmed.toLowerCase();
    }

    private void parseItemList(final JsonObject json, final String key, final FabricStage stage,
                               final String type) {
        if (json.has(key)) {
            final JsonArray arr = json.getAsJsonArray(key);
            final LinkedList<ItemStack> list = new LinkedList<>();
            arr.forEach(e -> {
                if (e.isJsonObject()) {
                    list.add(FabricItemUtil.deserializeFromJson(e.getAsJsonObject()));
                } else {
                    list.add(FabricItemUtil.readItemStack(e.getAsString()));
                }
            });
            switch (type) {
                case "craft": stage.setItemsToCraft(list);
                case "smelt": stage.setItemsToSmelt(list);
                case "enchant": stage.setItemsToEnchant(list);
                case "brew": stage.setItemsToBrew(list);
                case "consume": stage.setItemsToConsume(list);
                case "deliver": stage.setItemsToDeliver(list);
            }
        }
    }

    private void parseRequirements(final FabricQuest quest, final JsonObject json) {
        final me.pikamug.quests.quests.components.Requirements req = quest.getRequirements();
        if (json.has("money")) req.setMoney(json.get("money").getAsInt());
        if (json.has("quest-points")) req.setQuestPoints(json.get("quest-points").getAsInt());
        if (json.has("exp")) req.setExp(json.get("exp").getAsInt());
        if (json.has("quests")) {
            final JsonArray arr = json.getAsJsonArray("quests");
            final LinkedList<String> ids = new LinkedList<>();
            arr.forEach(e -> ids.add(e.getAsString()));
            req.setNeededQuestIds(ids);
        }
        if (json.has("quest-blocks")) {
            final JsonArray arr = json.getAsJsonArray("quest-blocks");
            final LinkedList<String> ids = new LinkedList<>();
            arr.forEach(e -> ids.add(e.getAsString()));
            req.setBlockQuestIds(ids);
        }
        if (json.has("permissions")) {
            final JsonArray arr = json.getAsJsonArray("permissions");
            final LinkedList<String> perms = new LinkedList<>();
            arr.forEach(e -> perms.add(e.getAsString()));
            req.setPermissions(perms);
        }
        if (json.has("items")) {
            ((me.pikamug.quests.quests.components.FabricRequirements) req)
                    .setItems(parseItemObjectList(json.getAsJsonArray("items")));
        }
        if (json.has("remove-items")) {
            final JsonArray arr = json.getAsJsonArray("remove-items");
            final LinkedList<Boolean> remove = new LinkedList<>();
            arr.forEach(e -> remove.add(e.getAsBoolean()));
            req.setRemoveItems(remove);
        }
        if (json.has("fail-requirement-message")) {
            final JsonElement element = json.get("fail-requirement-message");
            final LinkedList<String> override = new LinkedList<>();
            if (element.isJsonArray()) {
                element.getAsJsonArray().forEach(e -> override.add(e.getAsString()));
            } else {
                // Legacy
                override.add(element.getAsString());
            }
            req.setDetailsOverride(override);
        } else if (json.has("details-override")) {
            final JsonArray arr = json.getAsJsonArray("details-override");
            final LinkedList<String> override = new LinkedList<>();
            arr.forEach(e -> override.add(e.getAsString()));
            req.setDetailsOverride(override);
        }
    }

    private void parsePlanner(final FabricQuest quest, final JsonObject json) {
        final me.pikamug.quests.quests.components.Planner pln = quest.getPlanner();
        if (json.has("start") && json.get("start").isJsonPrimitive()) {
            final com.google.gson.JsonElement startEl = json.get("start");
            if (startEl.getAsJsonPrimitive().isNumber()) {
                pln.setStart(new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss")
                        .format(new java.util.Date(startEl.getAsLong())));
            } else {
                pln.setStart(startEl.getAsString());
            }
        }
        if (json.has("end") && json.get("end").isJsonPrimitive()) {
            final com.google.gson.JsonElement endEl = json.get("end");
            if (endEl.getAsJsonPrimitive().isNumber()) {
                pln.setEnd(new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss")
                        .format(new java.util.Date(endEl.getAsLong())));
            } else {
                pln.setEnd(endEl.getAsString());
            }
        }
        if (json.has("repeat")) pln.setRepeat(json.get("repeat").getAsLong() * 1000L);
        if (json.has("cooldown")) pln.setCooldown(json.get("cooldown").getAsLong() * 1000L);
        if (json.has("override")) pln.setOverride(json.get("override").getAsBoolean());
    }

    private void parseRewards(final FabricQuest quest, final JsonObject json) {
        final me.pikamug.quests.quests.components.Rewards rew = quest.getRewards();
        if (json.has("money")) rew.setMoney(json.get("money").getAsInt());
        if (json.has("quest-points")) rew.setQuestPoints(json.get("quest-points").getAsInt());
        if (json.has("exp")) rew.setExp(json.get("exp").getAsInt());
        if (json.has("commands")) {
            final JsonArray arr = json.getAsJsonArray("commands");
            final LinkedList<String> cmds = new LinkedList<>();
            arr.forEach(e -> cmds.add(e.getAsString()));
            rew.setCommands(cmds);
        }
        if (json.has("commands-override-display")) {
            final JsonArray arr = json.getAsJsonArray("commands-override-display");
            final LinkedList<String> overrides = new LinkedList<>();
            arr.forEach(e -> overrides.add(e.getAsString()));
            rew.setCommandsOverrideDisplay(overrides);
        }
        if (json.has("permissions")) {
            final JsonArray arr = json.getAsJsonArray("permissions");
            final LinkedList<String> perms = new LinkedList<>();
            arr.forEach(e -> perms.add(e.getAsString()));
            rew.setPermissions(perms);
        }
        if (json.has("permission-worlds")) {
            final JsonArray arr = json.getAsJsonArray("permission-worlds");
            final LinkedList<String> worlds = new LinkedList<>();
            arr.forEach(e -> worlds.add(e.getAsString()));
            rew.setPermissionWorlds(worlds);
        }
        if (json.has("details-override")) {
            final JsonArray arr = json.getAsJsonArray("details-override");
            if (arr != null) {
                final LinkedList<String> overrides = new LinkedList<>();
                arr.forEach(e -> overrides.add(e.getAsString()));
                rew.setDetailsOverride(overrides);
            }
        }
        if (json.has("items")) {
            ((me.pikamug.quests.quests.components.FabricRewards) rew)
                    .setItems(parseItemObjectList(json.getAsJsonArray("items")));
        }
    }

    private LinkedList<ItemStack> parseItemObjectList(final JsonArray arr) {
        final LinkedList<ItemStack> list = new LinkedList<>();
        arr.forEach(e -> {
            if (e.isJsonObject()) {
                list.add(FabricItemUtil.deserializeFromJson(e));
            } else {
                list.add(FabricItemUtil.readItemStack(e.getAsString()));
            }
        });
        return list;
    }

    private void parseOptions(final FabricQuest quest, final JsonObject json) {
        final me.pikamug.quests.quests.components.Options opt = quest.getOptions();
        if (json.has("allow-commands")) opt.setAllowCommands(json.get("allow-commands").getAsBoolean());
        if (json.has("allow-quitting")) opt.setAllowQuitting(json.get("allow-quitting").getAsBoolean());
        if (json.has("ignore-silk-touch")) opt.setIgnoreSilkTouch(json.get("ignore-silk-touch").getAsBoolean());
        if (json.has("use-parties-plugin")) opt.setUsePartiesPlugin(json.get("use-parties-plugin").getAsBoolean());
        if (json.has("share-progress-level")) opt.setShareProgressLevel(json.get("share-progress-level").getAsInt());
        if (json.has("same-quest-only")) opt.setShareSameQuestOnly(json.get("same-quest-only").getAsBoolean());
        if (json.has("share-distance")) opt.setShareDistance(json.get("share-distance").getAsDouble());
        if (json.has("handle-offline-players")) opt.setHandleOfflinePlayers(json.get("handle-offline-players").getAsBoolean());
        if (json.has("ignore-block-replace")) opt.setIgnoreBlockReplace(json.get("ignore-block-replace").getAsBoolean());
        if (json.has("give-at-login")) opt.setGiveGloballyAtLogin(json.get("give-at-login").getAsBoolean());
        if (json.has("allow-stacking-global")) opt.setAllowStackingGlobal(json.get("allow-stacking-global").getAsBoolean());
        if (json.has("inform-on-start")) opt.setInformOnStart(json.get("inform-on-start").getAsBoolean());
        if (json.has("override-max-quests")) opt.setOverrideMaxQuests(json.get("override-max-quests").getAsBoolean());
    }

    public void loadQuests() {
        if (!Files.exists(storageDir)) return;
        final Path indexFile = storageDir.resolve("quests.json");
        if (!Files.exists(indexFile)) return;
        try (Reader reader = Files.newBufferedReader(indexFile)) {
            final JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null) return;
            for (final String name : json.keySet()) {
                if (json.get(name).isJsonObject() && plugin.getLoadedQuests().stream()
                        .noneMatch(q -> name.equals(q.getId()))) {
                    try {
                        final Quest quest = parseQuest(name, json.getAsJsonObject(name));
                        plugin.getLoadedQuests().add(quest);
                    } catch (final Exception e) {
                        plugin.getPluginLogger().error("Failed to load quest '{}'", name, e);
                    }
                }
            }
        } catch (final Exception e) {
            plugin.getPluginLogger().error("Failed to load quests index", e);
        }
    }

    public void importQuests() {
        final Path rootFile = plugin.getPluginDataFolder().toPath().resolve("quests.json");
        if (!Files.exists(rootFile)) return;
        try (Reader reader = Files.newBufferedReader(rootFile)) {
            final JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null) return;
            for (final String key : json.keySet()) {
                final Quest existing = plugin.getLoadedQuests().stream()
                        .filter(q -> key.equals(q.getId())).findFirst().orElse(null);
                if (existing == null && json.get(key).isJsonObject()) {
                    final Quest quest = parseQuest(key, json.getAsJsonObject(key));
                    plugin.getLoadedQuests().add(quest);
                    plugin.getPluginLogger().info("Imported quest '{}' from quests.json", key);
                }
            }
        } catch (final Exception e) {
            plugin.getPluginLogger().error("Failed to import quests from quests.json", e);
        }
    }
}

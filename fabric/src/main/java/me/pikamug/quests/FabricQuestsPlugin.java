/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests;

import com.google.gson.JsonObject;
import me.pikamug.quests.actions.Action;
import me.pikamug.quests.actions.FabricActionFactory;
import me.pikamug.quests.conditions.Condition;
import me.pikamug.quests.conditions.FabricConditionFactory;
import me.pikamug.quests.config.ConfigSettings;
import me.pikamug.quests.config.FabricConfigSettings;
import me.pikamug.quests.dependencies.FabricDependencies;
import me.pikamug.quests.events.plugin.FabricQuestsPluginPostReloadEvent;
import me.pikamug.quests.interfaces.ReloadCallback;
import me.pikamug.quests.listeners.FabricBlockListener;
import me.pikamug.quests.listeners.FabricChatListener;
import me.pikamug.quests.listeners.FabricCommandManager;
import me.pikamug.quests.listeners.FabricEntityListener;
import me.pikamug.quests.listeners.FabricItemListener;
import me.pikamug.quests.listeners.FabricPlayerListener;
import me.pikamug.quests.module.CustomObjective;
import me.pikamug.quests.module.CustomRequirement;
import me.pikamug.quests.module.CustomReward;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.player.Quester;
import me.pikamug.quests.quests.FabricQuestFactory;
import me.pikamug.quests.quests.Quest;
import me.pikamug.quests.statistics.FabricMetrics;
import me.pikamug.quests.storage.FabricStorageFactory;
import me.pikamug.quests.storage.QuesterStorage;
import me.pikamug.quests.storage.implementation.ModuleStorageImpl;
import me.pikamug.quests.storage.implementation.file.FabricActionJsonStorage;
import me.pikamug.quests.storage.implementation.file.FabricConditionJsonStorage;
import me.pikamug.quests.storage.implementation.file.FabricQuestJsonStorage;
import me.pikamug.quests.storage.implementation.jar.FabricModuleJarStorage;
import me.pikamug.quests.tasks.FabricNpcEffectThread;
import me.pikamug.quests.tasks.FabricScheduler;
import me.pikamug.quests.util.ConsoleVt;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.util.FabricMiscUtil;
import me.pikamug.quests.util.FabricPermissions;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FabricQuestsPlugin implements DedicatedServerModInitializer, Quests {

    public static final String MOD_ID = "quests";
    public static final String VERSION = "${version}";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private boolean loading = true;
    private static FabricQuestsPlugin instance;
    private MinecraftServer server;
    private FabricDependencies depends;
    private FabricActionJsonStorage actionLoader;
    private FabricConditionJsonStorage conditionLoader;
    private ConfigSettings configSettings;
    private ModuleStorageImpl customLoader;
    private FabricQuestJsonStorage questLoader;
    private List<CustomObjective> customObjectives = new LinkedList<>();
    private List<CustomRequirement> customRequirements = new LinkedList<>();
    private List<CustomReward> customRewards = new LinkedList<>();
    private volatile Map<UUID, Quester> questers = new ConcurrentHashMap<>();
    private Collection<Quest> quests = ConcurrentHashMap.newKeySet();
    private Collection<Action> actions = ConcurrentHashMap.newKeySet();
    private Collection<Condition> conditions = ConcurrentHashMap.newKeySet();
    private Collection<UUID> questNpcUuids = ConcurrentHashMap.newKeySet();
    private final Map<UUID, net.minecraft.core.BlockPos> tempBlocks = new ConcurrentHashMap<>();
    private final Map<UUID, FabricLocation> selectedBlockStarts = new ConcurrentHashMap<>();
    private FabricQuestFactory questFactory;
    private FabricActionFactory actionFactory;
    private FabricConditionFactory conditionFactory;
    private FabricNpcEffectThread effectThread;
    private FabricPlayerListener playerListener;
    private QuesterStorage storage;

    @Override
    public void onInitializeServer() {
        instance = this;

        ConsoleVt.enable();

        // Register commands before the server constructs its CommandDispatcher,
        // otherwise the Commands-construction event fires before any listener exists.
        new FabricCommandManager(this);

        FabricMixinEvents.registerServerStarted(server -> {
            this.server = server;
            onEnable();
        });

        FabricMixinEvents.registerServerStopping(server -> onDisable());
    }

    private void onEnable() {
        /*----> WARNING: ORDER OF STEPS MATTERS <----*/

        // 0 - Conversations are initialized by the embedded conversation-fabric mod itself
        // (SERVER_STARTED -> FabricConversations.init), so Quests only consumes the API.

        // 1 - Initialize variables
        actionLoader = new FabricActionJsonStorage(this);
        conditionLoader = new FabricConditionJsonStorage(this);
        configSettings = new FabricConfigSettings(this);
        customLoader = new FabricModuleJarStorage(this);
        questLoader = new FabricQuestJsonStorage(this);
        effectThread = new FabricNpcEffectThread(this);
        questFactory = new FabricQuestFactory(this);
        actionFactory = new FabricActionFactory(this);
        conditionFactory = new FabricConditionFactory(this);
        depends = new FabricDependencies(this);

        // 2 - Load main config
        configSettings.init();
        if (configSettings.getLanguage().contains("-")) {
            final FabricMetrics metrics = new FabricMetrics(this);
            metrics.addCustomChart(new FabricMetrics.SimplePie("language", () -> configSettings.getLanguage()));
        }

        // 3 - Setup language files
        try {
            FabricLang.init(this);
        } catch (final IOException e) {
            LOGGER.error("Failed to initialize language files", e);
        }

        // 4 - Load soft-depends
        depends.init();

        // 5 - Transfer resources from jar
        moveStorageResource("quests.json");
        moveStorageResource("actions.json");
        moveStorageResource("conditions.json");
        saveResourceAs("quests.json", "storage/quests.json", false);
        saveResourceAs("actions.json", "storage/actions.json", false);
        saveResourceAs("conditions.json", "storage/conditions.json", false);

        // 6 - Load storage
        final FabricStorageFactory storageFactory = new FabricStorageFactory(this);
        storage = storageFactory.getInstance();

        // 7 - Register listeners
        new FabricBlockListener(this);
        new FabricItemListener(this);
        playerListener = new FabricPlayerListener(this);
        new FabricEntityListener(this);
        new FabricChatListener(this);

        // 8 - Register tick events
        FabricMixinEvents.registerServerTick(this::onTick);

        // 9 - Delay loading of quests, actions and modules
        delayLoadQuestInfo();

        LOGGER.info("Quests plugin enabled.");
    }

    private void onDisable() {
        LOGGER.info("Saving Quester data...");
        if (server != null) {
            for (final net.minecraft.server.level.ServerPlayer p : server.getPlayerList().getPlayers()) {
                getQuester(p.getUUID()).saveData();
            }
        }
        FabricScheduler.cancelAllTasks();
        LOGGER.info("Closing storage...");
        if (storage != null) {
            storage.close();
        }
    }

    private void onTick(final MinecraftServer server) {
        // Tick scheduled tasks
        FabricScheduler.tick();
    }

    @SuppressWarnings("unused")
    public boolean isProVersion() {
        return false;
    }

    public boolean isLoading() {
        return loading;
    }

    public static FabricQuestsPlugin getInstance() {
        return instance;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public Logger getPluginLogger() {
        return LOGGER;
    }

    @Override
    public File getPluginDataFolder() {
        final Path path = FabricLoader.getInstance().getConfigDir().resolve("Quests");
        final File dir = path.toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    @Override
    public InputStream getPluginResource(final String filename) {
        return getClass().getClassLoader().getResourceAsStream(filename);
    }

    @Override
    public String getDetectedServerSoftwareVersion() {
        return "Fabric " + net.minecraft.SharedConstants.getCurrentVersion().name();
    }

    @Override
    public FabricDependencies getDependencies() {
        return depends;
    }

    @Override
    public ConfigSettings getConfigSettings() {
        return configSettings;
    }

    public JsonObject getConfig() {
        return configSettings instanceof FabricConfigSettings
                ? ((FabricConfigSettings) configSettings).getConfig()
                : new JsonObject();
    }

    @Override
    public List<CustomObjective> getCustomObjectives() {
        return customObjectives;
    }

    public Optional<CustomObjective> getCustomObjective(final String className) {
        for (final CustomObjective co : customObjectives) {
            if (co.getClass().getName().equals(className)) {
                return Optional.of(co);
            }
        }
        return Optional.empty();
    }

    public void setCustomObjectives(final List<CustomObjective> customObjectives) {
        this.customObjectives = customObjectives;
    }

    @Override
    public List<CustomRequirement> getCustomRequirements() {
        return customRequirements;
    }

    public Optional<CustomRequirement> getCustomRequirement(final String className) {
        for (final CustomRequirement cr : customRequirements) {
            if (cr.getClass().getName().equals(className)) {
                return Optional.of(cr);
            }
        }
        return Optional.empty();
    }

    public void setCustomRequirements(final List<CustomRequirement> customRequirements) {
        this.customRequirements = customRequirements;
    }

    @Override
    public List<CustomReward> getCustomRewards() {
        return customRewards;
    }

    public Optional<CustomReward> getCustomReward(final String className) {
        for (final CustomReward cr : customRewards) {
            if (cr.getClass().getName().equals(className)) {
                return Optional.of(cr);
            }
        }
        return Optional.empty();
    }

    public void setCustomRewards(final List<CustomReward> customRewards) {
        this.customRewards = customRewards;
    }

    /**
     * Get every Quest loaded in memory
     *
     * @return a set of all Quests
     */
    @Override
    public Collection<Quest> getLoadedQuests() {
        return quests;
    }

    /**
     * Set every Quest loaded in memory
     *
     * @param quests a set of Quests
     */
    public void setLoadedQuests(final Collection<Quest> quests) {
        final Set<Quest> newQuests = ConcurrentHashMap.newKeySet();
        newQuests.addAll(quests);
        this.quests = newQuests;
    }

    /**
     * Get every Action loaded in memory
     *
     * @return a set of all Actions
     */
    @Override
    public Collection<Action> getLoadedActions() {
        return actions;
    }

    /**
     * Set every Action loaded in memory
     *
     * @param actions a set of Actions
     */
    public void setLoadedActions(final Collection<Action> actions) {
        final Set<Action> newActions = ConcurrentHashMap.newKeySet();
        newActions.addAll(actions);
        this.actions = newActions;
    }

    /**
     * Get every Condition loaded in memory
     *
     * @return a set of all Conditions
     */
    @Override
    public Collection<Condition> getLoadedConditions() {
        return conditions;
    }

    /**
     * Set every Condition loaded in memory
     *
     * @param conditions a set of Conditions
     */
    public void setLoadedConditions(final Collection<Condition> conditions) {
        final Set<Condition> newConditions = ConcurrentHashMap.newKeySet();
        newConditions.addAll(conditions);
        this.conditions = newConditions;
    }

    /**
     * Get Quester from player UUID
     *
     * @param id Player UUID
     * @return new or existing Quester
     */
    @Override
    public FabricQuester getQuester(final @NotNull UUID id) {
        if (depends.isNpc(id)) {
            return new FabricQuester(this, id);
        }
        return (FabricQuester) questers.computeIfAbsent(id, uuid -> new FabricQuester(this, uuid));
    }

    /**
     * Get every online Quester playing on this server
     *
     * @return a set of all online Questers
     */
    @Override
    public Collection<Quester> getOnlineQuesters() {
        final Set<Quester> online = ConcurrentHashMap.newKeySet();
        if (server == null) {
            return online;
        }
        for (final Quester q : getOfflineQuesters()) {
            if (server.getPlayerList().getPlayer(q.getUUID()) != null) {
                online.add(q);
            }
        }
        return online;
    }

    /**
     * Get every Quester that has played on this server, from memory
     *
     * @return an unmodifiable collection of all Questers
     */
    @Override
    public Collection<Quester> getOfflineQuesters() {
        return Collections.unmodifiableCollection(questers.values());
    }

    /**
     * Inserts or updates the provided Quester object into the questers map,
     * using the Quester's UUID as the key.
     *
     * @param q the Quester object to be inserted or updated in the questers map
     */
    @Override
    public void addQuester(final Quester q) {
        questers.put(q.getUUID(), q);
    }

    /**
     * Removes the specified Quester from the internal storage of questers.
     *
     * @param q the Quester object to be removed
     */
    @Override
    public void removeQuester(final Quester q) {
        questers.remove(q.getUUID());
    }

    /**
     * Get every NPC UUID which sees use as a quest giver, talk target, or kill target
     *
     * @return a set of all UUIDs
     */
    public Collection<UUID> getQuestNpcUuids() {
        return questNpcUuids;
    }

    /**
     * Set every NPC UUID which sees use as a quest giver, talk target, or kill target
     *
     * @param questNpcUuids a set of UUIDs
     */
    @SuppressWarnings("unused")
    public void setQuestNpcUuids(final Collection<UUID> questNpcUuids) {
        final Set<UUID> newQuestNpcUuids = ConcurrentHashMap.newKeySet();
        newQuestNpcUuids.addAll(questNpcUuids);
        this.questNpcUuids = newQuestNpcUuids;
    }

    @Override
    public FabricQuestFactory getQuestFactory() {
        return questFactory;
    }

    public Map<UUID, net.minecraft.core.BlockPos> getTempBlocks() {
        return tempBlocks;
    }

    public Map<UUID, FabricLocation> getSelectedBlockStarts() {
        return selectedBlockStarts;
    }

    public boolean isSelectingBlockStart(final UUID uuid) {
        return selectedBlockStarts.containsKey(uuid);
    }

    @Override
    public FabricActionFactory getActionFactory() {
        return actionFactory;
    }

    @Override
    public FabricConditionFactory getConditionFactory() {
        return conditionFactory;
    }

    public FabricNpcEffectThread getNpcEffectThread() {
        return effectThread;
    }

    public FabricPlayerListener getPlayerListener() {
        return playerListener;
    }

    public QuesterStorage getStorage() {
        return storage;
    }

    public boolean isEnabled() {
        return server != null && !loading;
    }

    /**
     * Move a storage file from legacy location, if present
     *
     * @param fileName Name of file to attempt move
     */
    private void moveStorageResource(String fileName) {
        final File storageDir = new File(getPluginDataFolder(), "storage");
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        final File storageFile = new File(getPluginDataFolder(), fileName);
        if (!storageFile.isFile()) {
            return;
        }
        final File outFile = new File(storageDir, fileName);
        final boolean moved = storageFile.renameTo(outFile);
        if (!moved) {
            LOGGER.error("Unable to move {} file. Check folder permissions and restart server.", fileName);
        }
    }

    /**
     * Save a Quests plugin resource to a specific path in the filesystem
     *
     * @param resourcePath jar file location starting from resource folder, i.e. "lang/el-GR/strings.json"
     * @param outputPath file destination starting from Quests folder, i.e. "lang/el-GR/strings.json"
     * @param replace whether to replace the destination file
     */
    public void saveResourceAs(String resourcePath, final String outputPath, final boolean replace) {
        if (resourcePath == null || resourcePath.isEmpty()) {
            throw new IllegalArgumentException("ResourcePath cannot be null or empty");
        }

        resourcePath = resourcePath.replace('\\', '/');
        final InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (in == null) {
            throw new IllegalArgumentException("The embedded resource '" + resourcePath
                    + "' cannot be found in Quests jar");
        }

        final String outPath = outputPath.replace('/', File.separatorChar).replace('\\', File.separatorChar);
        final File outFile = new File(getPluginDataFolder(), outPath);
        final File outDir = new File(outFile.getPath().replace(outFile.getName(), ""));

        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        try {
            if (!outFile.exists() || replace) {
                final OutputStream out = new FileOutputStream(outFile);
                final byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
                out.close();
                in.close();
            }
        } catch (final IOException ex) {
            LOGGER.error("Could not save {} to {}", outFile.getName(), outFile, ex);
        }
    }

    /**
     * Load quests, actions, conditions, and modules<br>
     * At startup, this lets soft-depends fully load first
     */
    private void delayLoadQuestInfo() {
        FabricScheduler.runLater(() -> {
            try {
                conditionLoader.init();
                actionLoader.init();
                questLoader.init();
                LOGGER.info("Loaded {} Quest(s), {} Action(s), {} Condition(s) and {} Phrase(s)",
                        quests.size(), actions.size(), conditions.size(), FabricLang.size());
                customLoader.init();
                questLoader.importQuests();
            } catch (final Exception e) {
                LOGGER.error("Failed to load quests, actions or conditions", e);
            }
            FabricScheduler.runAsync(() -> {
                try {
                    questers = storage.loadOfflineQuesters().get();
                } catch (final Exception e) {
                    e.printStackTrace();
                }
            });
        }, 5L);

        FabricScheduler.runLater(() -> {
            // Workaround for issues with the Compass on fast join
            /*for (final ServerPlayer p : server.getPlayerList().getPlayers()) {
                final Quester quester = new FabricQuester(FabricQuestsPlugin.this, p.getUUID());
                if (!quester.hasData()) {
                    quester.saveData();
                }
                quester.findCompassTarget();
                questers.put(p.getUUID(), quester);
            }*/
            loading = false;
        }, 60L);
    }

    /**
     * Reload quests, actions, conditions, config settings, lang, modules, and player data
     *
     * @param callback Callback, or null
     */
    public void reload(final ReloadCallback<Boolean> callback) {
        if (loading) {
            LOGGER.warn("Still loading, cannot reload yet");
            return;
        }
        loading = true;
        FabricScheduler.runAsync(() -> {
            try {
                final long startTime = System.currentTimeMillis();
                if (configSettings.getConsoleLogging() > 3) {
                    LOGGER.info("Starting save of all questers (may take a while)");
                }
                getStorage().saveOfflineQuesters().get(); // TODO improve SQL performance
                if (getConfigSettings().getConsoleLogging() > 3) {
                    final long finishTime = System.currentTimeMillis() - startTime;
                    LOGGER.info("Finished saving all questers (took " + finishTime + " ms)");
                }
                FabricLang.clear();
                configSettings.init();
                FabricLang.load(FabricQuestsPlugin.this, configSettings.getLanguage());
                quests.clear();
                actions.clear();
                conditions.clear();
                conditionLoader.init();
                actionLoader.init();
                questLoader.init();
                for (final Quester quester : questers.values()) {
                    final Quester loaded = getStorage().loadQuester(quester.getUUID()).get();
                    if (loaded == null) {
                        LOGGER.error("Unable to load quester of UUID " + quester.getUUID());
                        continue;
                    }
                    for (final Quest quest : quester.getCurrentQuests().keySet()) {
                        quester.checkQuest(quest);
                    }
                }
                customLoader.init();
                questLoader.importQuests();
                finishLoading(callback, true, null);
            } catch (final Exception e) {
                finishLoading(callback, false, e);
            }
            loading = false;

        });
    }

    /**
     * Execute finishing task and print provided exception
     *
     * @param callback Callback to execute, or null
     * @param result Result to pass through callback
     * @param exception Exception to print, or null
     */
    private void finishLoading(final ReloadCallback<Boolean> callback, boolean result, final Exception exception) {
        if (exception != null) {
            exception.printStackTrace();
        }
        if (callback != null) {
            FabricScheduler.runLater(() -> {
                loading = false;
                callback.execute(result);

                final FabricQuestsPluginPostReloadEvent event = new FabricQuestsPluginPostReloadEvent(result, exception);
                FabricQuestsPluginPostReloadEvent.EVENT.invoker().onEvent(event);
            }, 1L);
        }
    }

    /**
     * Checks if player can use the Quests plugin
     *
     * @param uuid the entity UUID to be checked
     * @return {@code true} if entity is a Player that has permission
     */
    public boolean canUseQuests(final UUID uuid) {
        if (FabricMiscUtil.getPlayer(uuid, this) == null) {
            return false;
        }
        for (final String permission : FabricPermissions.getDeclaredPermissions()) {
            if (getDependencies().hasPermission(uuid, permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if user is a player with the trial mode permission.
     *
     * @param uuid the editor user to be checked
     * @return {@code true} if user is limited by trial mode, {@code false} otherwise
     */
    public boolean hasLimitedAccess(final UUID uuid) {
        final net.minecraft.server.level.ServerPlayer player = FabricMiscUtil.getPlayer(uuid, this);
        if (player == null) {
            return false;
        }
        if (FabricMiscUtil.hasPermission(player, net.minecraft.server.permissions.PermissionLevel.GAMEMASTERS)) {
            return false;
        }
        if (getDependencies().hasPermission(uuid, "*")) {
            return false;
        }
        return getDependencies().hasPermission(uuid, "quests.mode.trial");
    }

    /**
     * Get a Quest by ID
     *
     * @param id ID of the quest
     * @return Exact match or null if not found
     */
    public Quest getQuestById(final String id) {
        if (id == null) {
            return null;
        }
        for (final Quest q : quests) {
            if (q.getId().equals(id)) {
                return q;
            }
        }
        return null;
    }

    /**
     * Get a Quest by Name
     *
     * @param name Name of the quest
     * @return Closest match or null if not found
     */
    public Quest getQuest(final String name) {
        if (name == null) {
            return null;
        }
        for (final Quest q : quests) {
            if (q.getName().equalsIgnoreCase(name)) {
                return q;
            }
        }
        for (final Quest q : quests) {
            if (q.getName().toLowerCase().startsWith(name.toLowerCase())) {
                return q;
            }
        }
        for (final Quest q : quests) {
            if (q.getName().toLowerCase().contains(name.toLowerCase())) {
                return q;
            }
        }
        return null;
    }

    public Action getAction(final String name) {
        if (name == null) {
            return null;
        }
        for (final Action a : actions) {
            if (a.getName().equalsIgnoreCase(name)) {
                return a;
            }
        }
        for (final Action a : actions) {
            if (a.getName().toLowerCase().startsWith(name.toLowerCase())) {
                return a;
            }
        }
        for (final Action a : actions) {
            if (a.getName().toLowerCase().contains(name.toLowerCase())) {
                return a;
            }
        }
        return null;
    }

    public Condition getCondition(final String name) {
        if (name == null) {
            return null;
        }
        for (final Condition c : conditions) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        for (final Condition c : conditions) {
            if (c.getName().toLowerCase().startsWith(name.toLowerCase())) {
                return c;
            }
        }
        for (final Condition c : conditions) {
            if (c.getName().toLowerCase().contains(name.toLowerCase())) {
                return c;
            }
        }
        return null;
    }
}

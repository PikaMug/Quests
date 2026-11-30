/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.enums.StorageType;
import me.pikamug.quests.storage.implementation.QuesterStorageImpl;
import me.pikamug.quests.storage.implementation.custom.CustomStorageProviders;
import me.pikamug.quests.storage.implementation.file.FabricQuesterJsonStorage;
import me.pikamug.quests.storage.implementation.sql.FabricQuesterSqlStorage;
import me.pikamug.quests.storage.implementation.sql.connection.hikari.MySqlConnectionFactory;
import me.pikamug.quests.storage.misc.StorageCredentials;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class FabricStorageFactory {

    private final FabricQuestsPlugin plugin;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private JsonObject config = new JsonObject();

    public FabricStorageFactory(FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public QuesterStorage getInstance() {
        config = new JsonObject();
        final File configFile = new File(plugin.getPluginDataFolder(), "config.json");
        if (configFile.exists()) {
            try (Reader reader = Files.newBufferedReader(configFile.toPath())) {
                final JsonObject loaded = gson.fromJson(reader, JsonObject.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (final IOException e) {
                plugin.getPluginLogger().error("Failed to load config.json", e);
            }
        }
        final JsonElement storageMethod = config.get("storage-method");
        final JsonElement playerData = storageMethod != null && storageMethod.isJsonObject()
                ? storageMethod.getAsJsonObject().get("player-data") : null;
        final StorageType type = StorageType.parse(playerData != null && playerData.isJsonPrimitive()
                ? playerData.getAsString() : "json", StorageType.JSON);
        plugin.getPluginLogger().info("Loading storage implementation: " + type.name());
        final QuesterStorage storage = new QuesterStorage(plugin, createNewImplementation(type));
        storage.init();
        return storage;
    }

    public QuesterStorageImpl createNewImplementation(final StorageType method) {
        switch (method) {
            case CUSTOM:
                return CustomStorageProviders.getProvider().provide(plugin);
            case MYSQL:
                final JsonElement storageData = config.get("storage-data");
                final JsonElement tablePrefix = storageData != null && storageData.isJsonObject()
                        ? storageData.getAsJsonObject().get("table_prefix") : null;
                return new FabricQuesterSqlStorage(
                        plugin,
                        new MySqlConnectionFactory(getDatabaseValues(config)),
                        tablePrefix != null && tablePrefix.isJsonPrimitive()
                                ? tablePrefix.getAsString() : "quests_"
                );
            case YAML:
            case JSON:
                return new FabricQuesterJsonStorage(plugin);
            default:
                throw new RuntimeException("Unknown method: " + method);
        }
    }

    private StorageCredentials getDatabaseValues(final JsonObject fc) {
        final java.util.function.BiFunction<String, Integer, Integer> getInt = (path, def) -> {
            JsonElement current = fc;
            for (final String key : path.split("\\.")) {
                if (current == null || !current.isJsonObject()) {
                    return def;
                }
                current = current.getAsJsonObject().get(key);
            }
            return current != null && current.isJsonPrimitive() ? current.getAsInt() : def;
        };
        final java.util.function.BiFunction<String, String, String> getString = (path, def) -> {
            JsonElement current = fc;
            for (final String key : path.split("\\.")) {
                if (current == null || !current.isJsonObject()) {
                    return def;
                }
                current = current.getAsJsonObject().get(key);
            }
            return current != null && current.isJsonPrimitive() ? current.getAsString() : def;
        };
        final java.util.function.BiFunction<String, Boolean, Boolean> getBoolean = (path, def) -> {
            JsonElement current = fc;
            for (final String key : path.split("\\.")) {
                if (current == null || !current.isJsonObject()) {
                    return def;
                }
                current = current.getAsJsonObject().get(key);
            }
            return current != null && current.isJsonPrimitive() ? current.getAsBoolean() : def;
        };
        final int maxPoolSize = getInt.apply("storage-data.pool-settings.max-pool-size",
                getInt.apply("storage-data.pool-size", 10));
        final int minIdle = getInt.apply("storage-data.pool-settings.min-idle", maxPoolSize);
        final int maxLifetime = getInt.apply("storage-data.pool-settings.max-lifetime", 1800000);
        final int keepAliveTime = getInt.apply("storage-data.pool-settings.keepalive-time", 0);
        final int connectionTimeout = getInt.apply("storage-data.pool-settings.connection-timeout", 5000);
        final boolean useUnicode = getBoolean.apply("storage-data.pool-settings.properties.useUnicode", true);
        final String characterEncoding = getString.apply(
                "storage-data.pool-settings.properties.characterEncoding", "utf8");
        final Map<String, String> props = new HashMap<>();
        props.put("useUnicode", String.valueOf(useUnicode));
        props.put("characterEncoding", characterEncoding);

        return new StorageCredentials(
                getString.apply("storage-data.address", null),
                getString.apply("storage-data.database", null),
                getString.apply("storage-data.username", null),
                getString.apply("storage-data.password", null),
                maxPoolSize, minIdle, maxLifetime, keepAliveTime, connectionTimeout, props
        );
    }
}

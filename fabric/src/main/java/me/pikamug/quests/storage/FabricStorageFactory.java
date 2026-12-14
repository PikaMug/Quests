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

import com.google.gson.JsonElement;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.enums.StorageType;
import me.pikamug.quests.storage.implementation.QuesterStorageImpl;
import me.pikamug.quests.storage.implementation.custom.CustomStorageProviders;
import me.pikamug.quests.storage.implementation.file.FabricQuesterJsonStorage;
import me.pikamug.quests.storage.implementation.sql.FabricQuesterSqlStorage;
import me.pikamug.quests.storage.implementation.sql.connection.hikari.MySqlConnectionFactory;
import me.pikamug.quests.storage.misc.StorageCredentials;

import java.util.HashMap;
import java.util.Map;

public class FabricStorageFactory {

    private final FabricQuestsPlugin plugin;

    public FabricStorageFactory(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public QuesterStorage getInstance() {
        final StorageType type = StorageType.parse(getString("storage-method.player-data", "json"),
                StorageType.JSON);
        plugin.getPluginLogger().info("Loading storage implementation: {}", type.name());
        final QuesterStorage storage = new QuesterStorage(plugin, createNewImplementation(type));
        storage.init();
        return storage;
    }

    public QuesterStorageImpl createNewImplementation(final StorageType method) {
        switch (method) {
            case CUSTOM:
                return CustomStorageProviders.getProvider().provide(plugin);
            case MYSQL:
                return new FabricQuesterSqlStorage(plugin, new MySqlConnectionFactory(getDatabaseValues()),
                        getString("storage-data.table_prefix", "quests_")
                );
            case YAML:
            case JSON:
                return new FabricQuesterJsonStorage(plugin);
            default:
                throw new RuntimeException("Unknown method: " + method);
        }
    }

    private StorageCredentials getDatabaseValues() {
        final int maxPoolSize = getInt("storage-data.pool-settings.max-pool-size",
                getInt("storage-data.pool-size", 10));
        final int minIdle = getInt("storage-data.pool-settings.min-idle", maxPoolSize);
        final int maxLifetime = getInt("storage-data.pool-settings.max-lifetime", 1800000);
        final int keepAliveTime = getInt("storage-data.pool-settings.keepalive-time", 0);
        final int connectionTimeout = getInt("storage-data.pool-settings.connection-timeout", 5000);
        final boolean useUnicode = getBoolean("storage-data.pool-settings.properties.useUnicode", true);
        final String characterEncoding = getString("storage-data.pool-settings.properties.characterEncoding",
                "utf8");
        final Map<String, String> props = new HashMap<>();
        props.put("useUnicode", String.valueOf(useUnicode));
        props.put("characterEncoding", characterEncoding);

        return new StorageCredentials(
                getString("storage-data.address", null),
                getString("storage-data.database", null),
                getString("storage-data.username", null),
                getString("storage-data.password", null),
                maxPoolSize, minIdle, maxLifetime, keepAliveTime, connectionTimeout, props
        );
    }

    private JsonElement get(final String path) {
        JsonElement current = plugin.getConfig();
        for (final String key : path.split("\\.")) {
            if (current == null || !current.isJsonObject()) {
                return null;
            }
            current = current.getAsJsonObject().get(key);
        }
        return current;
    }

    private String getString(final String path, final String def) {
        final JsonElement element = get(path);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : def;
    }

    private int getInt(final String path, final int def) {
        final JsonElement element = get(path);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : def;
    }

    private boolean getBoolean(final String path, final boolean def) {
        final JsonElement element = get(path);
        return element != null && element.isJsonPrimitive() ? element.getAsBoolean() : def;
    }
}

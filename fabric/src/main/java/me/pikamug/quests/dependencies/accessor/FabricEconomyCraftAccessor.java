/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.dependencies.accessor;

import com.reazip.economycraft.api.v1.BalanceMutationResult;
import com.reazip.economycraft.api.v1.EconomyCraftApi;
import com.reazip.economycraft.api.v1.MutationSource;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.player.FabricOfflinePlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;

import java.util.UUID;

/**
 * Adapter around the EconomyCraft API. Only instantiated when the
 * EconomyCraft mod is present, so its API classes are never linked otherwise.
 */
public final class FabricEconomyCraftAccessor {

    private static final MutationSource REQUIREMENT_SOURCE = MutationSource.of("quests:quest/requirement");
    private static final MutationSource REWARD_SOURCE = MutationSource.of("quests:quest/reward");

    private final FabricQuestsPlugin plugin;

    public FabricEconomyCraftAccessor(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public double getBalance(final FabricOfflinePlayer player) {
        return player != null ? getBalance(player.getUniqueId()) : 0.0D;
    }

    public double getBalance(final UUID playerId) {
        final EconomyCraftApi api = getApi();
        if (api == null || playerId == null) {
            return 0.0D;
        }
        return api.balances().getBalance(playerId);
    }

    public boolean withdrawPlayer(final FabricOfflinePlayer player, final double amount) {
        return player != null && withdrawPlayer(player.getUniqueId(), amount);
    }

    public boolean withdrawPlayer(final UUID playerId, final double amount) {
        final EconomyCraftApi api = getApi();
        if (api == null || playerId == null) {
            return false;
        }
        final BalanceMutationResult result = api.balances()
                .removeMoney(playerId, Math.round(amount), REQUIREMENT_SOURCE);
        return result.successful();
    }

    public boolean depositPlayer(final FabricOfflinePlayer player, final double amount) {
        return player != null && depositPlayer(player.getUniqueId(), amount);
    }

    public boolean depositPlayer(final UUID playerId, final double amount) {
        final EconomyCraftApi api = getApi();
        if (api == null || playerId == null) {
            return false;
        }
        final BalanceMutationResult result = api.balances()
                .addMoney(playerId, Math.round(amount), REWARD_SOURCE);
        return result.successful();
    }

    public String format(final double amount) {
        final EconomyCraftApi api = getApi();
        return api != null ? api.formatMoney(Math.round(amount)) : "";
    }

    public String formatChat(final double amount) {
        final EconomyCraftApi api = getApi();
        return api != null ? api.formatMoneyChat(Math.round(amount)) : "";
    }

    public String currencyNamePlural() {
        return currencyName();
    }

    public String currencyNameSingular() {
        return currencyName();
    }

    private String currencyName() {
        final String formatted = ChatFormatting.stripFormatting(formatChat(1));
        if (formatted.isEmpty()) {
            return "money";
        }
        if (formatted.startsWith("1 ")) {
            return formatted.substring(2);
        }
        if (formatted.endsWith(" 1")) {
            return formatted.substring(0, formatted.length() - 2);
        }
        final String stripped = formatted.replace("1", "").trim();
        return stripped.isEmpty() ? "money" : stripped;
    }

    private EconomyCraftApi getApi() {
        final MinecraftServer server = plugin.getServer();
        return server != null ? EconomyCraftApi.get(server) : null;
    }
}

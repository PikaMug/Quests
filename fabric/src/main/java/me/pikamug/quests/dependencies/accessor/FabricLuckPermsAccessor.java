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

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.util.Tristate;

import java.util.UUID;

/**
 * Delegates permission checks to LuckPerms. Only instantiated when the
 * LuckPerms mod is present, so its API classes are never linked otherwise.
 */
public class FabricLuckPermsAccessor {

    public boolean hasPermission(final UUID uuid, final String permission) {
        final Boolean result = checkPermission(uuid, permission);
        return result != null && result;
    }

    /**
     * Returns the explicit LuckPerms result for a permission, or {@code null}
     * when LuckPerms has no defined value. Callers use the null case to apply
     * the plugin.yml default (and operator status) instead.
     */
    public Boolean checkPermission(final UUID uuid, final String permission) {
        final User user = LuckPermsProvider.get().getUserManager().getUser(uuid);
        if (user == null) {
            return null;
        }
        final Tristate result = user.getCachedData().getPermissionData().checkPermission(permission);
        return result == Tristate.UNDEFINED ? null : result.asBoolean();
    }

    public void grantPermission(final UUID uuid, final String permission) {
        LuckPermsProvider.get().getUserManager().modifyUser(uuid, user ->
                user.data().add(Node.builder(permission).build()));
    }
}

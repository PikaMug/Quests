/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.util;

import java.util.List;
import java.util.Set;

/**
 * Resolves the Bukkit plugin.yml permission defaults on Fabric, where no
 * permission plugin is required. LuckPerms remains authoritative when it is
 * installed; this class only supplies the fallback used otherwise.
 */
public final class FabricPermissions {

    private static final Set<String> DEFAULT_TRUE = Set.of(
            "quests.quest",
            "quests.questinfo",
            "quests.quests",
            "quests.list",
            "quests.take",
            "quests.quit",
            "quests.stats",
            "quests.top",
            "quests.info",
            "quests.journal",
            "quests.choice",
            "quests.compass");

    private static final Set<String> DEFAULT_FALSE = Set.of(
            "quests.mode.trial");

    private static final List<String> DECLARED_PERMISSIONS = List.of(
            "quests.*",
            "quests.quest",
            "quests.questinfo",
            "quests.quests",
            "quests.list",
            "quests.take",
            "quests.quit",
            "quests.stats",
            "quests.top",
            "quests.info",
            "quests.journal",
            "quests.choice",
            "quests.compass",
            "quests.admin.*",
            "quests.admin",
            "quests.admin.stats",
            "quests.admin.give",
            "quests.admin.quit",
            "quests.admin.points",
            "quests.admin.takepoints",
            "quests.admin.givepoints",
            "quests.admin.finish",
            "quests.admin.nextstage",
            "quests.admin.setstage",
            "quests.admin.reset",
            "quests.admin.remove",
            "quests.admin.reload",
            "quests.admin.drop",
            "quests.admin.update",
            "quests.mode.trial",
            "quests.editor.*",
            "quests.editor.editor",
            "quests.editor.create",
            "quests.editor.edit",
            "quests.editor.delete",
            "quests.actions.*",
            "quests.actions.editor",
            "quests.actions.create",
            "quests.actions.edit",
            "quests.actions.delete",
            "quests.conditions.*",
            "quests.conditions.editor",
            "quests.conditions.create",
            "quests.conditions.edit",
            "quests.conditions.delete");

    private FabricPermissions() {
    }

    public static List<String> getDeclaredPermissions() {
        return DECLARED_PERMISSIONS;
    }

    /**
     * Returns the plugin.yml default for a permission node when no permission
     * provider is present. Nodes that default to op, and unknown nodes (which
     * Bukkit resolves to op by default), return {@code false} here because
     * operator status is handled separately.
     *
     * @param permission the permission node to check
     * @return {@code true} if the node defaults to true for regular players
     */
    public static boolean isDefaultPermission(final String permission) {
        if (permission == null || DEFAULT_FALSE.contains(permission)) {
            return false;
        }
        return DEFAULT_TRUE.contains(permission);
    }
}

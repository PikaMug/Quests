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

    private FabricPermissions() {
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

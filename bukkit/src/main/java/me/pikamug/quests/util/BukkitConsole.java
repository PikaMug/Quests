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

import org.browsit.conversations.api.Conversations;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.UUID;

public final class BukkitConsole {

    public static final UUID CONSOLE_UUID = Conversations.CONSOLE_UUID;
    public static final String NAME = Conversations.CONSOLE_NAME;

    private BukkitConsole() {
    }

    public static boolean isConsole(final UUID uuid) {
        return Conversations.isConsole(uuid);
    }

    public static CommandSender getSender() {
        return Bukkit.getConsoleSender();
    }

    public static void sendMessage(final String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        getSender().sendMessage(message);
    }
}

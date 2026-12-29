/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.commands.quests.subcommands;

import com.mojang.brigadier.Command;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.commands.FabricQuestsSubCommand;
import me.pikamug.quests.convo.quests.menu.FabricQuestMenuPrompt;
import me.pikamug.quests.events.command.FabricQuestsCommandPreEditorEvent;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.util.FabricConsole;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.SessionData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.browsit.conversations.api.Conversations;

import java.util.UUID;

public class FabricQuestsEditorCommand extends FabricQuestsSubCommand {

    private final FabricQuestsPlugin plugin;

    public FabricQuestsEditorCommand(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "editor";
    }

    @Override
    public String getNameI18N() {
        return FabricLang.get("COMMAND_EDITOR");
    }

    @Override
    public String getDescription() {
        return FabricLang.get("COMMAND_EDITOR_HELP");
    }

    @Override
    public String getPermission() {
        return "quests.editor";
    }

    @Override
    public String getSyntax() {
        return "/quests editor";
    }

    @Override
    public int getMaxArguments() {
        return 1;
    }

    @Override
    public int execute(final CommandSourceStack source, final String[] args) {
        final ServerPlayer player = source.getPlayer();
        final UUID uuid = player != null ? player.getUUID() : FabricConsole.CONSOLE_UUID;
        if (Conversations.getConversationOf(uuid).isPresent()) {
            reply(source, () -> Component.literal(ChatFormatting.RED + lang(source, "duplicateEditor")));
            return Command.SINGLE_SUCCESS;
        }
        final FabricQuester quester = plugin.getQuester(uuid);
        final FabricQuestsCommandPreEditorEvent event = new FabricQuestsCommandPreEditorEvent(quester);
        FabricQuestsCommandPreEditorEvent.EVENT.invoker().onEvent(event);
        if (event.isCancelled()) {
            return Command.SINGLE_SUCCESS;
        }
        SessionData.clear(uuid);
        new FabricQuestMenuPrompt(uuid).start();
        return Command.SINGLE_SUCCESS;
    }
}
/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.commands.questadmin;

import com.mojang.brigadier.Command;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.commands.FabricQuestsSubCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminFinishCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminGiveCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminGivepointsCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminNextstageCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminPointsCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminQuitCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminReloadCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminRemoveCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminResetCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminSetstageCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminStatsCommand;
import me.pikamug.quests.commands.questadmin.subcommands.FabricQuestadminTakepointsCommand;
import me.pikamug.quests.util.FabricLang;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static me.pikamug.quests.commands.FabricQuestsSubCommand.*;

public class FabricQuestadminCommandHandler {

    private static final String ADMIN = "quests.admin";

    private final FabricQuestsPlugin plugin;
    private final Map<String, FabricQuestsSubCommand> subCommands;

    public FabricQuestadminCommandHandler(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
        subCommands = Stream.of(new FabricQuestadminStatsCommand(plugin),
                        new FabricQuestadminGiveCommand(plugin),
                        new FabricQuestadminQuitCommand(plugin),
                        new FabricQuestadminPointsCommand(plugin),
                        new FabricQuestadminTakepointsCommand(plugin),
                        new FabricQuestadminGivepointsCommand(plugin),
                        new FabricQuestadminFinishCommand(plugin),
                        new FabricQuestadminNextstageCommand(plugin),
                        new FabricQuestadminSetstageCommand(plugin),
                        new FabricQuestadminResetCommand(plugin),
                        new FabricQuestadminRemoveCommand(plugin),
                        new FabricQuestadminReloadCommand(plugin))
                .collect(Collectors.toMap(FabricQuestsSubCommand::getName, Function.identity()));
    }

    public int check(final CommandSourceStack source, final String[] args) {
        if (args.length < 1) {
            return printAdminHelp(source);
        }
        final FabricQuestsSubCommand sub = subCommands.get(args[0].toLowerCase());
        if (sub == null) {
            return printQuestAdminUnknownCommand(source);
        } else if (!hasAdminNode(source, sub.getName())) {
            reply(source,() -> Component.literal(ChatFormatting.RED + lang(source, "noPermission")));
            return 0;
        } else if (args.length < sub.getMaxArguments()) {
            return getAdminCommandUsage(source, sub.getName());
        } else if (args.length > sub.getMaxArguments() + 1) {
            return getAdminCommandUsage(source, sub.getName());
        } else {
            return sub.execute(source, args);
        }
    }

    public int printAdminHelp(final CommandSourceStack source) {
        if (!hasAdminRoot(source)) {
            reply(source,() -> Component.literal(ChatFormatting.RED + lang(source, "noPermission")));
            return 0;
        }
        reply(source,() -> Component.literal(ChatFormatting.GOLD + lang(source, "questAdminHelpTitle")));
        reply(source,() -> Component.literal(ChatFormatting.YELLOW + "/questadmin" + ChatFormatting.RED + " "
                + lang(source, "COMMAND_QUESTADMIN_HELP")));
        final boolean translate = plugin.getConfigSettings().canTranslateSubCommands();
        printAdminHelpLine(source, translate, "stats", "COMMAND_QUESTADMIN_STATS");
        printAdminHelpLine(source, translate, "give", "COMMAND_QUESTADMIN_GIVE");
        printAdminHelpLine(source, translate, "quit", "COMMAND_QUESTADMIN_QUIT");
        printAdminHelpLine(source, translate, "points", "COMMAND_QUESTADMIN_POINTS");
        printAdminHelpLine(source, translate, "takepoints", "COMMAND_QUESTADMIN_TAKEPOINTS");
        printAdminHelpLine(source, translate, "givepoints", "COMMAND_QUESTADMIN_GIVEPOINTS");
        printAdminHelpLine(source, translate, "finish", "COMMAND_QUESTADMIN_FINISH");
        printAdminHelpLine(source, translate, "nextstage", "COMMAND_QUESTADMIN_NEXTSTAGE");
        printAdminHelpLine(source, translate, "setstage", "COMMAND_QUESTADMIN_SETSTAGE");
        printAdminHelpLine(source, translate, "reset", "COMMAND_QUESTADMIN_RESET");
        printAdminHelpLine(source, translate, "remove", "COMMAND_QUESTADMIN_REMOVE");
        printAdminHelpLine(source, translate, "reload", "COMMAND_QUESTADMIN_RELOAD");
        return Command.SINGLE_SUCCESS;
    }

    private void printAdminHelpLine(final CommandSourceStack source, final boolean translate,
                                    final String sub, final String key) {
        if (!hasAdminNode(source, sub)) return;
        final String name = translate ? lang(source, key) : sub;
        reply(source,() -> Component.literal(ChatFormatting.YELLOW + "/questadmin " + ChatFormatting.RED
                + lang(source, key + "_HELP").replace("<command>", name)));
    }

    private int printQuestAdminUnknownCommand(final CommandSourceStack source) {
        reply(source,() -> Component.literal(ChatFormatting.RED + lang(source, "questsUnknownAdminCommand")));
        return Command.SINGLE_SUCCESS;
    }

    private int getAdminCommandUsage(final CommandSourceStack source, final String cmd) {
        reply(source,() -> Component.literal(ChatFormatting.RED + lang(source, "usage") + ": "
                + ChatFormatting.YELLOW + "/questadmin " + lang(source,
                FabricLang.getKeyFromPrefix("COMMAND_QUESTADMIN_", cmd) + "_HELP")
                .replace("<command>", cmd.toLowerCase())));
        return 0;
    }

    /**
     * Handles command tab completion
     *
     * @param source the source of this command
     * @param args the arguments for this command
     * @return the possible completions, or null to provide online player names
     */
    public List<String> suggest(final CommandSourceStack source, final String[] args) {
        if (args.length < 1) {
            return null;
        }
        final FabricQuestsSubCommand sub = subCommands.get(args[0].toLowerCase());
        if (sub == null) {
            final List<String> names = new ArrayList<>();
            for (final FabricQuestsSubCommand c : subCommands.values()) {
                names.add(plugin.getConfigSettings().canTranslateSubCommands() ? c.getNameI18N() : c.getName());
            }
            return names;
        }
        return sub.tabComplete(source, args);
    }

    public boolean hasAdminRoot(final CommandSourceStack source) {
        if (!source.isPlayer()) return true;
        return hasCommandPermission(source, ADMIN)
                || hasCommandPermission(source, ADMIN + ".*");
    }

    public boolean hasAdminNode(final CommandSourceStack source, final String sub) {
        if (!source.isPlayer()) return true;
        return hasCommandPermission(source, ADMIN + ".*")
                || hasCommandPermission(source, ADMIN + "." + sub);
    }
}
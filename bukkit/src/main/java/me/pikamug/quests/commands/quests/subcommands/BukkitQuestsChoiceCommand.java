package me.pikamug.quests.commands.quests.subcommands;

import me.pikamug.quests.commands.BukkitQuestsSubCommand;
import me.pikamug.quests.util.BukkitConsole;
import org.browsit.conversations.api.Conversations;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.pikamug.quests.util.BukkitLang;

import java.util.UUID;

public class BukkitQuestsChoiceCommand extends BukkitQuestsSubCommand {

    @Override
    public String getName() {
        return "choice";
    }

    @Override
    public String getNameI18N() {
        return BukkitLang.get("COMMAND_CHOICE");
    }

    @Override
    public String getDescription() {
        return BukkitLang.get("COMMAND_CHOICE_HELP");
    }

    @Override
    public String getPermission() {
        return "quests.choice";
    }

    @Override
    public String getSyntax() {
        return "/quests choice";
    }

    @Override
    public int getMaxArguments() {
        return 2;
    }

    @Override
    public void execute(final CommandSender cs, final String[] args) {
        final UUID uuid = cs instanceof Player ? ((Player) cs).getUniqueId() : BukkitConsole.CONSOLE_UUID;
        if (!cs.hasPermission(getPermission())) {
            cs.sendMessage(ChatColor.RED + BukkitLang.get(cs, "noPermission"));
            return;
        }
        if (!Conversations.getConversationOf(uuid).isPresent()) {
            cs.sendMessage(ChatColor.RED + BukkitLang.get(cs, "notConversing"));
            return;
        }
        if (args.length == 1) {
            return;
        }
        final String input = concatArgArray(args, 1, args.length - 1, ' ');
        if (input == null) {
            return;
        }

        Conversations.getConversationOf(uuid).ifPresent(conversation -> conversation.handleInput(input));
    }
}

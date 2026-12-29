package me.pikamug.quests.util;

import me.pikamug.quests.FabricQuestsPlugin;
import org.browsit.conversations.fabric.FabricConversations;

import java.util.UUID;

public final class FabricConsole {

    public static final UUID CONSOLE_UUID = FabricConversations.CONSOLE_UUID;
    public static final String NAME = "Server";

    private FabricConsole() {
    }

    public static boolean isConsole(final UUID uuid) {
        return CONSOLE_UUID.equals(uuid);
    }

    public static void sendMessage(final String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        final FabricQuestsPlugin plugin = FabricQuestsPlugin.getInstance();
        if (plugin == null) {
            return;
        }
        plugin.getPluginLogger().info(AnsiUtil.toAnsi(message));
    }
}

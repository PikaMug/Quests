package me.pikamug.quests.util;

import org.browsit.conversations.api.Conversations;
import org.browsit.libs.kyori.adventure.text.Component;
import org.browsit.libs.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.browsit.conversations.api.audience.ConversationAudience;
import org.browsit.conversations.api.data.Conversation;

import java.util.UUID;

public final class BukkitConversationBridge {

    private BukkitConversationBridge() {
    }

    public static Conversation createConversation(final UUID uuid) {
        if (BukkitConsole.isConsole(uuid)) {
            return Conversations.create(uuid, new ConsoleAudience());
        }
        return Conversations.create(uuid);
    }

    private static final class ConsoleAudience implements ConversationAudience {

        private boolean firstMessage = true;

        @Override
        public void sendMessage(final String message) {
            if (message == null || message.isEmpty()) {
                return;
            }
            BukkitConsole.sendMessage(firstMessage ? "\n" + message : message);
            firstMessage = false;
        }

        @Override
        public void sendMessage(final Component component) {
            if (component == null) {
                return;
            }
            sendMessage(LegacyComponentSerializer.legacySection().serialize(component));
        }
    }
}

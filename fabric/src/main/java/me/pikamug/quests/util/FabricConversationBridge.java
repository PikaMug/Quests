package me.pikamug.quests.util;

import org.browsit.conversations.api.Conversations;
import org.browsit.conversations.api.audience.ConversationAudience;
import org.browsit.conversations.api.data.Conversation;

import java.util.UUID;

public final class FabricConversationBridge {

    private FabricConversationBridge() {
    }

    public static Conversation createConversation(final UUID uuid) {
        if (FabricConsole.isConsole(uuid)) {
            return Conversations.createConsole(new ConsoleAudience());
        }
        return Conversations.create(uuid);
    }

    private static final class ConsoleAudience implements ConversationAudience {

        private boolean firstMessage = true;

        @Override
        public UUID getUniqueId() {
            return FabricConsole.CONSOLE_UUID;
        }

        @Override
        public void sendMessage(final String message) {
            if (message == null || message.isEmpty()) {
                return;
            }
            FabricConsole.sendMessage(firstMessage ? "\n" + message : message);
            firstMessage = false;
        }
    }
}

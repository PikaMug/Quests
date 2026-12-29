package me.pikamug.quests.util;

import org.browsit.conversations.api.Conversations;
import org.browsit.conversations.api.audience.ConversationAudience;
import org.browsit.conversations.api.data.Conversation;
import org.browsit.conversations.fabric.FabricConversations;

import java.util.UUID;

public final class FabricConversationBridge {

    private static final ConversationAudience CONSOLE_AUDIENCE = new ConversationAudience() {
        @Override
        public UUID getUniqueId() {
            return FabricConsole.CONSOLE_UUID;
        }

        @Override
        public void sendMessage(final String message) {
            FabricConsole.sendMessage(message);
        }
    };

    private FabricConversationBridge() {
    }

    public static Conversation createConversation(final UUID uuid) {
        if (FabricConsole.isConsole(uuid)) {
            return FabricConversations.createConsoleConversation(CONSOLE_AUDIENCE);
        }
        return Conversations.create(uuid);
    }
}

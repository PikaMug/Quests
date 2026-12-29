package me.pikamug.quests.player;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.util.FabricConsole;
import me.pikamug.quests.util.FabricMiscUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class FabricQuestSender {

    private final UUID uuid;
    private final @Nullable ServerPlayer player;

    private FabricQuestSender(final UUID uuid, final @Nullable ServerPlayer player) {
        this.uuid = uuid;
        this.player = player;
    }

    public static @Nullable FabricQuestSender get(final UUID uuid, final FabricQuestsPlugin plugin) {
        if (uuid == null || plugin == null) {
            return null;
        }
        final ServerPlayer player = FabricMiscUtil.getPlayer(uuid, plugin);
        if (player != null) {
            return new FabricQuestSender(uuid, player);
        }
        if (FabricConsole.isConsole(uuid)) {
            return new FabricQuestSender(uuid, null);
        }
        return null;
    }

    public static @Nullable FabricQuestSender get(final UUID uuid) {
        return get(uuid, FabricQuestsPlugin.getInstance());
    }

    public static boolean isPlayer(final UUID uuid, final FabricQuestsPlugin plugin) {
        return uuid != null && plugin != null && FabricMiscUtil.getPlayer(uuid, plugin) != null;
    }

    public UUID getUUID() {
        return uuid;
    }

    public @Nullable ServerPlayer getPlayer() {
        return player;
    }

    public boolean isPlayer() {
        return player != null;
    }

    public boolean isConsole() {
        return player == null && FabricConsole.isConsole(uuid);
    }

    public void sendSystemMessage(final Component message) {
        if (message == null) {
            return;
        }
        if (player != null) {
            player.sendSystemMessage(message);
        } else if (isConsole()) {
            FabricConsole.sendMessage(message.getString());
        }
    }

    public ServerLevel level() {
        if (player != null) {
            return player.level();
        }
        final FabricQuestsPlugin plugin = FabricQuestsPlugin.getInstance();
        if (plugin != null && plugin.getServer() != null) {
            return plugin.getServer().overworld();
        }
        return null;
    }

    public BlockPos blockPosition() {
        return player != null ? player.blockPosition() : BlockPos.ZERO;
    }

    public ItemStack getMainHandItem() {
        return player != null ? player.getMainHandItem() : ItemStack.EMPTY;
    }
}

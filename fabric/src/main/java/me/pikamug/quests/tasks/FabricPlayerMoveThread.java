package me.pikamug.quests.tasks;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.dependencies.npc.FabricNpcDependency;
import me.pikamug.quests.util.FabricLocation;
import net.minecraft.server.level.ServerPlayer;

public class FabricPlayerMoveThread implements Runnable {

    private final FabricQuestsPlugin plugin;

    public FabricPlayerMoveThread(FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (plugin.getServer() == null) return;
        for (final ServerPlayer player : plugin.getServer().getPlayerList().getPlayers()) {
            boolean isNpc = false;
            for (final FabricNpcDependency npcDependency : plugin.getDependencies().getNpcDependencies()) {
                if (npcDependency.isNpc(player.getUUID())) {
                    isNpc = true;
                    break;
                }
            }
            if (!isNpc) {
                plugin.getPlayerListener().playerMove(player.getUUID(), new FabricLocation(player.level(),
                        player.getX(), player.getY(), player.getZ()));
            }
        }
    }
}

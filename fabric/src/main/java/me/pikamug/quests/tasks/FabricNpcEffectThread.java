package me.pikamug.quests.tasks;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.dependencies.npc.FabricNpcDependency;
import me.pikamug.quests.events.quester.FabricQuesterPostViewEffectEvent;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.util.FabricLocation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;

public class FabricNpcEffectThread implements Runnable {

    private final FabricQuestsPlugin plugin;

    public FabricNpcEffectThread(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (final ServerPlayer player : plugin.getServer().getPlayerList().getPlayers()) {
            final FabricLocation playerLocation = new FabricLocation(player.level(), player.getX(),
                    player.getY(), player.getZ());
            for (final FabricNpcDependency npcDependency : plugin.getDependencies().getNpcDependencies()) {
                final Map<UUID, FabricLocation> npcLocations =
                        npcDependency.getNpcsByNearbyLocationSquared(playerLocation, 24);
                for (final Map.Entry<UUID, FabricLocation> entry : npcLocations.entrySet()) {
                    showConfigEffect(plugin.getQuester(player.getUUID()), entry.getKey(), entry.getValue());
                }
            }
        }
    }

    /**
     * Display config setting particle effect above an acceptable NPC one time
     *
     * @param quester Target quester to let view the effect
     * @param targetUuid Target NPC UUID to place the effect above
     * @param targetLocation Target NPC location to place the effect above
     */
    public void showConfigEffect(final FabricQuester quester, final UUID targetUuid,
                                 final FabricLocation targetLocation) {
        if (quester != null && targetUuid != null && targetLocation != null) {
            targetLocation.add(0, 2, 0);
            final FabricQuesterPostViewEffectEvent event;
            if (quester.canAcceptQuest(targetUuid)) {
                showEffect(quester.getPlayer(), targetLocation, plugin.getConfigSettings().getEffect());
                event = new FabricQuesterPostViewEffectEvent(quester, targetUuid, targetLocation,
                        plugin.getConfigSettings().getEffect(), false);
                FabricQuesterPostViewEffectEvent.EVENT.invoker().onEvent(event);
            } else if (quester.canAcceptCompletedRedoableQuest(targetUuid)) {
                showEffect(quester.getPlayer(), targetLocation, plugin.getConfigSettings().getRedoEffect());
                event = new FabricQuesterPostViewEffectEvent(quester, targetUuid, targetLocation,
                        plugin.getConfigSettings().getRedoEffect(), true);
                FabricQuesterPostViewEffectEvent.EVENT.invoker().onEvent(event);
            }
        }
    }

    /**
     * Display specified particle effect at a location one time
     *
     * @param player Target player to let view the effect
     * @param location Target location to place the effect at
     * @param effectType Value of {@link net.minecraft.core.particles.ParticleTypes}
     */
    public void showEffect(final ServerPlayer player, final FabricLocation location, final String effectType) {
        if (player == null || location == null) {
            return;
        }
        final ParticleOptions particle = getParticleEffect(effectType);
        if (particle == null) {
            return;
        }
        final ServerLevel level = location.getWorld();
        if (level == null) {
            return;
        }
        level.sendParticles(player, particle, false, false,
                location.getX(), location.getY(), location.getZ(), 5, 0.3, 0.5, 0.3, 0.01);
    }

    private ParticleOptions getParticleEffect(final String effectName) {
        if (effectName == null) return null;
        switch (effectName.toUpperCase()) {
            case "ANGRY_VILLAGER": return ParticleTypes.ANGRY_VILLAGER;
            case "ENCHANTMENT_TABLE": return ParticleTypes.ENCHANT;
            case "FLAME": return ParticleTypes.FLAME;
            case "CRIT": return ParticleTypes.CRIT;
            case "HEART": return ParticleTypes.HEART;
            case "NOTE": return ParticleTypes.NOTE;
            case "PORTAL": return ParticleTypes.PORTAL;
            case "VILLAGER_HAPPY": return ParticleTypes.HAPPY_VILLAGER;
            case "MAGIC_CRIT": return ParticleTypes.ENCHANTED_HIT;
            case "SNOWBALL": return ParticleTypes.ITEM_SNOWBALL;
            case "SPLASH": return ParticleTypes.SPLASH;
            case "WITCH": return ParticleTypes.WITCH;
            case "SMOKE": return ParticleTypes.SMOKE;
            case "SPELL": return SpellParticleOption.create(ParticleTypes.INSTANT_EFFECT, 0xFFFFFF, 1.0f);
            default: return null;
        }
    }
}

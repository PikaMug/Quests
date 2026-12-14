/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.listeners;

import me.pikamug.quests.FabricMixinEvents;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.enums.ObjectiveType;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.quests.Quest;
import me.pikamug.quests.quests.components.Stage;
import me.pikamug.quests.tasks.FabricScheduler;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.util.FabricMiscUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FabricEntityListener {

    private final FabricQuestsPlugin plugin;

    public FabricEntityListener(FabricQuestsPlugin plugin) {
        this.plugin = plugin;
        register();
    }

    private void register() {
        FabricMixinEvents.registerEntityKilled(this::onEntityKilled);

        FabricMixinEvents.registerFishingCatch(this::onFishingCatch);

        FabricMixinEvents.registerUseEntity((serverPlayer, entity) -> {
            if (entity != null) {
                final ItemStack stack = serverPlayer.getMainHandItem();
                if ((entity.getType() == FabricMiscUtil.COW || entity.getType() == FabricMiscUtil.MOOSHROOM)
                        && stack.getItem() == Items.BUCKET) {
                    deferredMilkCheck(serverPlayer, serverPlayer.level(), entity);
                } else if (entity.getType() == FabricMiscUtil.SHEEP && stack.getItem() == Items.SHEARS) {
                    final Sheep sheep = (Sheep) entity;
                    if (!sheep.isSheared()) {
                        deferredShearCheck(serverPlayer, serverPlayer.level(), entity);
                    }
                } else if (entity instanceof TamableAnimal) {
                    TamableAnimal tamed = (TamableAnimal) entity;
                    if (!tamed.isTame()) {
                        deferredTameCheck(serverPlayer, serverPlayer.level(), entity);
                    }
                }
            }
            return false;
        });
    }

    private void onEntityKilled(ServerLevel level, Entity killer, LivingEntity victim, DamageSource damageSource) {
        if (plugin.isLoading() || killer == null || victim == null) return;
        final ServerPlayer player = resolveKillerPlayer(level, killer);
        if (player == null || victim.getUUID().equals(player.getUUID())) return;
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final FabricLocation killedLocation = new FabricLocation(level, victim.getX(), victim.getY(), victim.getZ());
        final Set<String> dispatchedNpcQuestIDs = new HashSet<>();
        final Set<String> dispatchedPlayerQuestIDs = new HashSet<>();
        final Set<String> dispatchedMobQuestIDs = new HashSet<>();

        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (!quester.getCurrentQuests().containsKey(quest)) continue;
            final Stage stage = quester.getCurrentStage(quest);
            if (stage == null) continue;

            if (stage.getNpcsToKill().contains(victim.getUUID())
                    || plugin.getDependencies().isNpc(victim.getUUID())) {
                if (stage.getNpcsToKill().contains(victim.getUUID())) {
                    quester.killNPC(quest, victim.getUUID());
                }
                dispatchNpcKill(quester, quest, victim, dispatchedNpcQuestIDs);
                continue;
            }

            if (victim instanceof ServerPlayer && stage.getPlayersToKill() != null
                    && stage.getPlayersToKill() > 0) {
                quester.killPlayer(quest);
                dispatchPlayerKill(quester, quest, dispatchedPlayerQuestIDs);
                continue;
            }

            if (!stage.getMobsToKill().isEmpty()) {
                quester.killMob(quest, killedLocation, victim.getType());
                dispatchMobKill(quester, quest, victim, killedLocation, dispatchedMobQuestIDs);
            }
        }
    }

    private void dispatchMobKill(FabricQuester quester, Quest quest, LivingEntity victim,
            FabricLocation killedLocation, Set<String> dispatchedQuestIDs) {
        dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, ObjectiveType.KILL_MOB,
                (q, cq) -> {
            if (dispatchedQuestIDs.contains(cq.getId())) return null;
            ((FabricQuester) q).killMob(cq, killedLocation, victim.getType());
            return null;
        }));
    }

    private void dispatchNpcKill(FabricQuester quester, Quest quest, LivingEntity victim,
            Set<String> dispatchedQuestIDs) {
        dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, ObjectiveType.KILL_NPC,
                (q, cq) -> {
            if (dispatchedQuestIDs.contains(cq.getId())) return null;
            ((FabricQuester) q).killNPC(cq, victim.getUUID());
            return null;
        }));
    }

    private void dispatchPlayerKill(FabricQuester quester, Quest quest, Set<String> dispatchedQuestIDs) {
        dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, ObjectiveType.KILL_PLAYER,
                (q, cq) -> {
            if (dispatchedQuestIDs.contains(cq.getId())) return null;
            ((FabricQuester) q).killPlayer(cq);
            return null;
        }));
    }

    private ServerPlayer resolveKillerPlayer(ServerLevel level, Entity killer) {
        if (killer instanceof ServerPlayer) return (ServerPlayer) killer;
        if (killer instanceof TamableAnimal) {
            TamableAnimal animal = (TamableAnimal) killer;
            if (animal.isTame()
                    && animal.getOwnerReference() != null
                    && animal.getOwnerReference().getUUID() != null) {
                return level.getServer().getPlayerList().getPlayer(animal.getOwnerReference().getUUID());
            }
        }
        if (killer instanceof Projectile) {
            Projectile projectile = (Projectile) killer;
            if (projectile.getOwner() instanceof ServerPlayer) {
                return (ServerPlayer) projectile.getOwner();
            }
        }
        if (killer instanceof net.minecraft.world.entity.item.PrimedTnt) {
            net.minecraft.world.entity.item.PrimedTnt tnt = (net.minecraft.world.entity.item.PrimedTnt) killer;
            if (tnt.getOwner() != null) {
                return resolveKillerPlayer(level, tnt.getOwner());
            }
        }
        return null;
    }

    private void deferredMilkCheck(ServerPlayer player, Level level, Entity entity) {
        final UUID playerId = player.getUUID();
        FabricScheduler.runLater(() -> {
            if (!(level instanceof ServerLevel)) return;
            ServerLevel serverLevel = (ServerLevel) level;
            final ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (p == null) return;
            if (p.getMainHandItem().getItem() == Items.MILK_BUCKET) {
                applyMilkMilked(p);
            }
        }, 1);
    }

    private void applyMilkMilked(ServerPlayer player) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.MILK_COW;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest) != null
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.milkCow(quest);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type, (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).milkCow(cq);
                }
                return null;
            }));
        }
    }

    private void onFishingCatch(ServerPlayer player) {
        if (plugin.isLoading() || player == null) return;
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.CATCH_FISH;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest) != null
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.catchFish(quest);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type, (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).catchFish(cq);
                }
                return null;
            }));
        }
    }

    private void deferredShearCheck(ServerPlayer player, Level level, Entity entity) {
        final UUID playerId = player.getUUID();
        final UUID entityId = entity.getUUID();
        FabricScheduler.runLater(() -> {
            if (!(level instanceof ServerLevel)) return;
            ServerLevel serverLevel = (ServerLevel) level;
            final ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (p == null) return;
            final Entity e = serverLevel.getEntity(entityId);
            if (e instanceof Sheep) {
                Sheep sheep = (Sheep) e;
                if (sheep.isSheared()) {
                    applySheepSheared(p, sheep.getColor());
                }
            }
        }, 1);
    }

    private void applySheepSheared(ServerPlayer player, DyeColor color) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.SHEAR_SHEEP;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest) != null
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.shearSheep(quest, color);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type, (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).shearSheep(cq, color);
                }
                return null;
            }));
        }
    }

    private void deferredTameCheck(ServerPlayer player, Level level, Entity entity) {
        final UUID playerId = player.getUUID();
        final UUID entityId = entity.getUUID();
        FabricScheduler.runLater(() -> {
            if (!(level instanceof ServerLevel)) return;
            ServerLevel serverLevel = (ServerLevel) level;
            final ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (p == null) return;
            final Entity e = serverLevel.getEntity(entityId);
            if (e instanceof TamableAnimal) {
                TamableAnimal animal = (TamableAnimal) e;
                if (animal.isTame()
                    && animal.getOwnerReference() != null
                    && playerId.equals(animal.getOwnerReference().getUUID())) {
                    applyMobTamed(p, animal.getType());
                }
            }
        }, 1);
    }

    private void applyMobTamed(ServerPlayer player, EntityType<?> type) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType objectiveType = ObjectiveType.TAME_MOB;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest) != null
                    && quester.getCurrentStage(quest).containsObjective(objectiveType)) {
                quester.tameMob(quest, type);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, objectiveType, (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).tameMob(cq, type);
                }
                return null;
            }));
        }
    }
}

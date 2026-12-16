/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.listeners.npc;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.convo.misc.FabricNpcOfferQuestPrompt;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.quests.FabricQuest;
import me.pikamug.quests.quests.Quest;
import me.pikamug.quests.quests.components.Stage;
import me.pikamug.quests.util.FabricItemUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedList;
import java.util.UUID;

/**
 * Abstract base class for NPC interaction handling on Fabric.
 * Concrete implementations exist for BOs-Easy-NPC and Taterzens.
 */
public abstract class FabricNpcListener {

    protected final FabricQuestsPlugin plugin;

    protected FabricNpcListener(FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public abstract void register();

    public abstract boolean isNpc(Entity entity);

    protected void handleNpcInteract(ServerPlayer player, Entity npcEntity) {
        if (plugin.isLoading() || player == null || npcEntity == null) return;
        final UUID npcUuid = npcEntity.getUUID();
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ItemStack hand = player.getMainHandItem();
        boolean hasObjective = false;
        boolean hasDelivery = false;

        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.getCurrentQuests().containsKey(quest)) continue;
            if (!quester.meetsCondition(quest, true)) continue;
            final Stage stage = quester.getCurrentStage(quest);
            if (stage == null) continue;

            if (stage.getNpcsToInteract().contains(npcUuid)) {
                final int index = stage.getNpcsToInteract().indexOf(npcUuid);
                final me.pikamug.quests.player.QuestProgress progress = quester.getQuestProgressOrDefault(quest);
                if (progress != null && progress.getNpcsInteracted().size() > index
                        && !progress.getNpcsInteracted().get(index)) {
                    hasObjective = true;
                }
            }

            for (int i = 0; i < stage.getItemsToDeliver().size()
                    && i < stage.getItemDeliveryTargets().size(); i++) {
                if (!npcUuid.equals(stage.getItemDeliveryTargets().get(i))) continue;
                final Object goal = stage.getItemsToDeliver().get(i);
                if (goal instanceof ItemStack && FabricItemUtil.compareItems((ItemStack) goal, hand, true) == 0) {
                    hasDelivery = true;
                    break;
                }
            }
        }

        // Check if this NPC is a quest giver
        if (hasObjective || hasDelivery || !plugin.getQuestNpcUuids().contains(npcUuid)) {
            return;
        }
        handleNpcQuestOffer(player, npcUuid);
    }

    protected void handleNpcKill(ServerPlayer killer, UUID npcUuid) {
        if (plugin.isLoading() || killer == null) return;
        final FabricQuester quester = plugin.getQuester(killer.getUUID());

        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.getCurrentQuests().containsKey(quest)) continue;
            final Stage stage = quester.getCurrentStage(quest);
            if (stage == null) continue;

            if (stage.getNpcsToKill().contains(npcUuid)) {
                quester.killNPC(quest, npcUuid);
            }
        }
    }

    private void handleNpcQuestOffer(ServerPlayer player, UUID npcUuid) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final LinkedList<Quest> available = new LinkedList<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (quest.getNpcStart() != null && quest.getNpcStart().equals(npcUuid)) {
                if (quester.canAcceptOffer(quest, false)) {
                    available.add(quest);
                }
            }
        }
        if (available.isEmpty()) {
            return;
        }
        if (available.size() == 1) {
            quester.offerQuest(available.getFirst(), true);
        } else {
            boolean hasAtLeastOneGUI = false;
            for (final Quest quest : available) {
                if (((FabricQuest) quest).getGUIDisplay() != null) {
                    hasAtLeastOneGUI = true;
                    break;
                }
            }
            if (hasAtLeastOneGUI) {
                quester.showGUIDisplay(npcUuid, available);
            } else {
                new FabricNpcOfferQuestPrompt(player.getUUID(), plugin, available,
                        plugin.getDependencies().getNpcName(npcUuid)).start();
            }
        }
    }
}

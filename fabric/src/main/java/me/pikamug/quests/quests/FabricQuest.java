/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.quests;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.actions.Action;
import me.pikamug.quests.actions.FabricAction;
import me.pikamug.quests.dependencies.FabricDependencies;
import me.pikamug.quests.dependencies.accessor.FabricPlaceholderAccessor;
import me.pikamug.quests.events.quest.FabricQuestUpdateCompassEvent;
import me.pikamug.quests.events.quester.FabricQuesterPostChangeStageEvent;
import me.pikamug.quests.events.quester.FabricQuesterPostCompleteQuestEvent;
import me.pikamug.quests.events.quester.FabricQuesterPostFailQuestEvent;
import me.pikamug.quests.events.quester.FabricQuesterPreChangeStageEvent;
import me.pikamug.quests.events.quester.FabricQuesterPreCompleteQuestEvent;
import me.pikamug.quests.events.quester.FabricQuesterPreFailQuestEvent;
import me.pikamug.quests.module.CustomRequirement;
import me.pikamug.quests.module.CustomReward;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.player.Quester;
import me.pikamug.quests.quests.components.FabricOptions;
import me.pikamug.quests.quests.components.FabricPlanner;
import me.pikamug.quests.quests.components.FabricRequirements;
import me.pikamug.quests.quests.components.FabricRewards;
import me.pikamug.quests.quests.components.Options;
import me.pikamug.quests.quests.components.Planner;
import me.pikamug.quests.quests.components.Requirements;
import me.pikamug.quests.quests.components.Rewards;
import me.pikamug.quests.quests.components.Stage;
import me.pikamug.quests.tasks.FabricScheduler;
import me.pikamug.quests.util.FabricConfigUtil;
import me.pikamug.quests.util.FabricInventoryUtil;
import me.pikamug.quests.util.FabricItemUtil;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.util.FabricMiscUtil;
import me.pikamug.quests.util.FabricOfflinePlayer;
import me.pikamug.quests.util.RomanNumeral;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class FabricQuest implements Quest {

    protected FabricQuestsPlugin plugin;
    protected String id;
    private String name;
    protected String description;
    protected String finished;
    protected ItemStack guiDisplay = null;
    private final LinkedList<Stage> orderedStages = new LinkedList<>();
    protected UUID npcStart;
    protected FabricLocation blockStart;
    protected String regionStart = null;
    protected Action initialAction;
    private FabricRequirements requirements = new FabricRequirements();
    private FabricPlanner planner = new FabricPlanner();
    private FabricRewards rewards = new FabricRewards();
    private FabricOptions options = new FabricOptions();

    public FabricQuest(final FabricQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public int compareTo(final Quest quest) {
        return id.compareTo(quest.getId());
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        if (plugin != null) {
            this.id = id;
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(final String name) {
        this.name = name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(final String description) {
        this.description = description;
    }

    @Override
    public String getFinished() {
        return finished;
    }

    @Override
    public void setFinished(final String finished) {
        this.finished = finished;
    }

    @Override
    public String getRegionStart() {
        return regionStart;
    }

    @Override
    public void setRegionStart(final String regionStart) {
        this.regionStart = regionStart;
    }

    public ItemStack getGUIDisplay() {
        return guiDisplay;
    }

    public void setGUIDisplay(final ItemStack guiDisplay) {
        this.guiDisplay = guiDisplay;
    }

    @Override
    public Stage getStage(final int index) {
        try {
            return orderedStages.get(index);
        } catch (final Exception e) {
            return null;
        }
    }

    @Override
    public LinkedList<Stage> getStages() {
        return orderedStages;
    }

    @Override
    public UUID getNpcStart() {
        return npcStart;
    }

    @Override
    public void setNpcStart(final UUID npcStart) {
        this.npcStart = npcStart;
    }

    @Override
    public String getNpcStartName() {
        return plugin.getDependencies().getNpcName(getNpcStart());
    }

    public FabricLocation getBlockStart() {
        return blockStart;
    }

    public void setBlockStart(final FabricLocation blockStart) {
        this.blockStart = blockStart;
    }

    @Override
    public Action getInitialAction() {
        return initialAction;
    }

    @Override
    public void setInitialAction(final Action initialAction) {
        this.initialAction = (FabricAction) initialAction;
    }

    @Override
    public Requirements getRequirements() {
        return requirements;
    }

    @Override
    public void setRequirements(final Requirements requirements) {
        this.requirements = (FabricRequirements) requirements;
    }

    @Override
    public Planner getPlanner() {
        return planner;
    }

    @Override
    public void setPlanner(final Planner planner) {
        this.planner = (FabricPlanner) planner;
    }

    @Override
    public Rewards getRewards() {
        return rewards;
    }

    @Override
    public void setRewards(final Rewards rewards) {
        this.rewards = (FabricRewards) rewards;
    }

    @Override
    public Options getOptions() {
        return options;
    }

    @Override
    public void setOptions(final Options options) {
        this.options = (FabricOptions) options;
    }

    /**
     * Force player to proceed to the next ordered stage
     *
     * @param quester Quester to force progression
     * @param allowSharedProgress Whether to distribute progress to fellow questers
     */
    public void nextStage(final Quester quester, final boolean allowSharedProgress) {
        final FabricQuester q = (FabricQuester) quester;
        if (q.getPlayer() == null) {
            return;
        }
        final Stage currentStage = q.getCurrentStage(this);
        if (currentStage == null) {
            FabricQuestsPlugin.LOGGER.severe("Current stage was null for quester " + q.getPlayer().getStringUUID());
            return;
        }
        final String stageCompleteMessage = currentStage.getCompleteMessage();
        if (stageCompleteMessage != null) {
            if (q.getOfflinePlayer().isOnline()) {
                for (final String s : FabricConfigUtil.parseStringWithPossibleLineBreaks(stageCompleteMessage,
                        this, q.getPlayer())) {
                    q.sendMessage(s);
                }
            }
        }
        if (currentStage.getDelay() < 0) {
            doNextStage(q, allowSharedProgress);
        } else {
            // Here we avoid FabricStageTimer as the stage objectives are incomplete
            FabricScheduler.runLater(() -> {
                doNextStage(q, allowSharedProgress);
            }, (long) (currentStage.getDelay() * 0.02));
        }
        q.updateJournal();
    }

    private void doNextStage(final Quester quester, final boolean allowSharedProgress) {
        final Stage currentStage = quester.getCurrentStage(this);
        if (currentStage == null) {
            return;
        }
        if (currentStage.getFinishAction() != null) {
            currentStage.getFinishAction().fire(quester, this);
        }
        if (quester.getCurrentQuests().get(this) == (orderedStages.size() - 1)) {
            completeQuest(quester);
        } else {
            setStage(quester, quester.getCurrentQuests().get(this) + 1);
        }
        if (quester.getQuestProgressOrDefault(this) != null) {
            quester.getQuestProgressOrDefault(this).setDelayStartTime(0);
            quester.getQuestProgressOrDefault(this).setDelayTimeLeft(-1);
        }

        // Multiplayer
        if (allowSharedProgress && options.getShareProgressLevel() == 3) {
            final Collection<Quester> mq = quester.getMultiplayerQuesters(this);
            for (final Quester qq : mq) {
                if (currentStage.equals(qq.getCurrentStage(this))) {
                    nextStage(qq, true);
                }
            }
        }
    }

    /**
     * Force player to proceed to the specified stage
     *
     * @param quester Player to force progression
     * @param stage Stage number to specify
     * @throws IndexOutOfBoundsException if stage does not exist
     */
    public void setStage(final Quester quester, final int stage) throws IndexOutOfBoundsException {
        final FabricQuester q = (FabricQuester) quester;
        final FabricOfflinePlayer player = q.getOfflinePlayer();
        if (orderedStages.size() - 1 < stage) {
            final String msg = "Tried to set invalid stage number of " + stage + " for quest " + getName() + " on "
                    + player.getName();
            throw new IndexOutOfBoundsException(msg);
        }
        final Stage currentStage = quester.getCurrentStage(this);
        final Stage nextStage = getStage(stage);
        if (currentStage == null || nextStage == null) {
            return;
        }
        if (player.isOnline()) {
            final FabricQuesterPreChangeStageEvent preEvent
                    = new FabricQuesterPreChangeStageEvent(q, this, currentStage, nextStage);
            FabricQuesterPreChangeStageEvent.EVENT.invoker().onEvent(preEvent);
            if (preEvent.isCancelled()) {
                return;
            }
        }
        quester.hardQuit(this);
        quester.hardStagePut(this, stage);
        quester.addEmptiesFor(this, stage);
        if (nextStage.getStartAction() != null) {
            nextStage.getStartAction().fire(quester, this);
        }
        updateCompass(quester, nextStage);
        if (player.isOnline()) {
            final ServerPlayer p = q.getPlayer();
            if (p == null) {
                return;
            }
            final String title = FabricLang.get(p, "objectives").replace("<quest>", name);
            FabricLang.send(p, ChatFormatting.GOLD + title);
            quester.showCurrentObjectives(this, quester, false);
            if (quester.getCurrentStage(this) == null) {
                quester.sendMessage(ChatFormatting.RED + "itemCreateCriticalError");
                plugin.getPluginLogger().severe("Could not set stage for quest ID " + getId()
                        + " because the current stage for player " + quester.getLastKnownName() + " was null");
                return;
            }
            final String stageStartMessage = quester.getCurrentStage(this).getStartMessage();
            if (stageStartMessage != null) {
                for (final String s : FabricConfigUtil.parseStringWithPossibleLineBreaks(stageStartMessage, this, p)) {
                    q.sendMessage(s);
                }
            }
            quester.showCurrentConditions(this, quester);
        }
        quester.updateJournal();
        quester.saveData();
        if (player.isOnline()) {
            final FabricQuesterPostChangeStageEvent postEvent
                    = new FabricQuesterPostChangeStageEvent(q, this, currentStage, nextStage);
            FabricQuesterPostChangeStageEvent.EVENT.invoker().onEvent(postEvent);
        }
    }

    /**
     * Attempt to set location-objective target for compass.<p>
     *
     * Method may be called as often as needed.
     *
     * @param quester The online quester to have their compass updated
     * @param stage The stage to process for targets
     * @return true if quester is online and has permission
     */
    public boolean updateCompass(final Quester quester, final Stage stage) {
        if (quester == null) {
            return false;
        }
        if (stage == null) {
            return false;
        }
        if (!(quester instanceof FabricQuester)) {
            return false;
        }
        final FabricQuester q = (FabricQuester) quester;
        if (!q.getOfflinePlayer().isOnline()) {
            return false;
        }
        if (!plugin.getDependencies().hasPermission(q.getUUID(), "quests.compass")) {
            return false;
        }
        final Quest quest = this;
        FabricScheduler.runLater(() -> {
            FabricLocation targetLocation = null;
            if (stage.getNpcsToInteract() != null && !stage.getNpcsToInteract().isEmpty()) {
                targetLocation = plugin.getDependencies().getNpcLocation(stage.getNpcsToInteract().getFirst());
            } else if (stage.getNpcsToKill() != null && !stage.getNpcsToKill().isEmpty()) {
                targetLocation = plugin.getDependencies().getNpcLocation(stage.getNpcsToKill().getFirst());
            } else if (stage.getLocationsToReach() != null && !stage.getLocationsToReach().isEmpty()) {
                targetLocation = (FabricLocation) stage.getLocationsToReach().getFirst();
            } else if (stage.getItemDeliveryTargets() != null && !stage.getItemDeliveryTargets().isEmpty()) {
                targetLocation = plugin.getDependencies().getNpcLocation(stage.getItemDeliveryTargets().getFirst());
            } else if (stage.getPlayersToKill() != null && stage.getPlayersToKill() > 0) {
                final ServerPlayer player = q.getPlayer();
                if (player == null) {
                    return;
                }
                final ServerLevel level = player.level();
                FabricLocation nearest = null;
                double oldDistance = 30000000;
                for (final ServerPlayer p : level.players()) {
                    if (p.getUUID().equals(q.getUUID())) {
                        continue;
                    }
                    final double newDistance = player.distanceToSqr(p);
                    if (newDistance < oldDistance) {
                        nearest = new FabricLocation(level, p.getX(), p.getY(), p.getZ());
                        oldDistance = newDistance;
                    }
                }
                if (nearest != null) {
                    targetLocation = nearest;
                }
            } else if (stage.getMobsToKill() != null && !stage.getMobsToKill().isEmpty()) {
                final ServerPlayer player = q.getPlayer();
                if (player == null) {
                    return;
                }
                final ServerLevel level = player.level();
                FabricLocation nearest = null;
                double oldDistance = 30000000;
                final EntityType<?> et = (EntityType<?>) stage.getMobsToKill().getFirst();
                for (final Entity e : level.getAllEntities()) {
                    if (!e.getType().equals(et)) {
                        continue;
                    }
                    final double newDistance = player.distanceToSqr(e);
                    if (newDistance < oldDistance) {
                        nearest = new FabricLocation(level, e.getX(), e.getY(), e.getZ());
                        oldDistance = newDistance;
                    }
                }
                if (nearest != null) {
                    targetLocation = nearest;
                }
            } else if (stage.getMobsToTame() != null && !stage.getMobsToTame().isEmpty()) {
                final ServerPlayer player = q.getPlayer();
                if (player == null) {
                    return;
                }
                final ServerLevel level = player.level();
                FabricLocation nearest = null;
                double oldDistance = 30000000;
                final EntityType<?> et = (EntityType<?>) stage.getMobsToTame().getFirst();
                for (final Entity e : level.getAllEntities()) {
                    if (!e.getType().equals(et)) {
                        continue;
                    }
                    final double newDistance = player.distanceToSqr(e);
                    if (newDistance < oldDistance) {
                        nearest = new FabricLocation(level, e.getX(), e.getY(), e.getZ());
                        oldDistance = newDistance;
                    }
                }
                if (nearest != null) {
                    targetLocation = nearest;
                }
            } else if (stage.getSheepToShear() != null && !stage.getSheepToShear().isEmpty()) {
                final ServerPlayer player = q.getPlayer();
                if (player == null) {
                    return;
                }
                final ServerLevel level = player.level();
                FabricLocation nearest = null;
                double oldDistance = 30000000;
                final DyeColor dc = (DyeColor) stage.getSheepToShear().getFirst();
                for (final Entity e : level.getAllEntities()) {
                    if (!(e instanceof Sheep)) {
                        continue;
                    }
                    final Sheep s = (Sheep) e;
                    if (s.getColor().equals(dc)) {
                        continue;
                    }
                    final double newDistance = player.distanceToSqr(e);
                    if (newDistance < oldDistance) {
                        nearest = new FabricLocation(level, e.getX(), e.getY(), e.getZ());
                        oldDistance = newDistance;
                    }
                }
                if (nearest != null) {
                    targetLocation = nearest;
                }
            }
            if (targetLocation != null && targetLocation.getWorld() != null) {
                final ServerPlayer player = q.getPlayer();
                if (player == null) {
                    return;
                }
                if (targetLocation.getWorld().dimension().identifier()
                        .equals(player.level().dimension().identifier())) {
                    final FabricLocation lockedTarget = new FabricLocation(targetLocation.getWorld(),
                            targetLocation.getX(), targetLocation.getY(), targetLocation.getZ());
                    final FabricQuestUpdateCompassEvent event
                            = new FabricQuestUpdateCompassEvent(quest, q, lockedTarget);
                    FabricQuestUpdateCompassEvent.EVENT.invoker().onEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    q.setCompassTarget(this);
                    q.setPlayerCompass(lockedTarget);
                }
            }
        }, 1L);
        return true;
    }

    /**
     * Format GUI display item with applicable display name, lore, and item flags
     *
     * @param quester The quester to prepare for
     * @return formatted item
     */
    public ItemStack prepareDisplay(final FabricQuester quester) {
        final ItemStack display = getGUIDisplay().copy();
        final ServerPlayer player = quester.getPlayer();
        final String displayName;
        if (quester.getCompletedQuests().contains(this)) {
            displayName = ChatFormatting.DARK_PURPLE + FabricConfigUtil.parseString(getName()
                    + " " + ChatFormatting.GREEN + FabricLang.get(player, "redoCompleted"), this);
        } else {
            displayName = ChatFormatting.DARK_PURPLE + FabricConfigUtil.parseString(getName(), this);
        }
        display.set(DataComponents.CUSTOM_NAME, Component.literal(displayName));
        if (display.get(DataComponents.LORE) == null) {
            String description = getDescription();
            if (description != null && !description.isEmpty()) {
                if (plugin.getDependencies().getPlaceholderApi() != null) {
                    description = FabricPlaceholderAccessor.setPlaceholders(player, description);
                }
                final LinkedList<String> lines;
                if (description.equals(ChatFormatting.stripFormatting(description))) {
                    lines = FabricMiscUtil.makeLines(description, " ", 40, ChatFormatting.DARK_GREEN);
                } else {
                    lines = FabricMiscUtil.makeLines(description, " ", 40, null);
                }
                final LinkedList<Component> lore = new LinkedList<>();
                for (final String line : lines) {
                    lore.add(Component.literal(line));
                }
                display.set(DataComponents.LORE, new ItemLore(lore));
            }
        }
        return display;
    }

    /**
     * Check that a quester has met all Requirements to accept this quest<p>
     *
     * Item, experience, permission and custom Requirements are only checked for online players
     *
     * @param quester The quester to check
     * @return true if all Requirements have been met
     */
    public boolean testRequirements(final Quester quester) {
        return testRequirements(((FabricQuester) quester).getOfflinePlayer());
    }

    /**
     * Check that a player has met all Requirements to accept this quest<p>
     *
     * Item, experience, permission and custom Requirements are only checked for online players
     *
     * @param player The player to check
     * @return true if all Requirements have been met
     */
    public boolean testRequirements(final FabricOfflinePlayer player) {
        if (player == null || requirements == null) {
            return false;
        }
        final Quester quester = plugin.getQuester(player.getUniqueId());
        if (requirements.getMoney() != 0 && plugin.getDependencies().getEconomyCraftEconomy() != null) {
            if (plugin.getDependencies().getEconomyCraftEconomy().getBalance(quester.getUUID())
                    < requirements.getMoney()) {
                return false;
            }
        }
        if (quester.getQuestPoints() < requirements.getQuestPoints()) {
            return false;
        }
        final Set<String> completed = quester.getCompletedQuests().stream().map(Quest::getId)
                .collect(Collectors.toSet());
        if (!requirements.getNeededQuestIds().isEmpty()
                && !completed.containsAll(requirements.getNeededQuestIds())) {
            return false;
        }
        if (!requirements.getBlockQuestIds().isEmpty()) {
            for (final String questId : requirements.getBlockQuestIds()) {
                if (completed.contains(questId)) {
                    return false;
                }
            }
            for (final Quest q : quester.getCurrentQuests().keySet()) {
                if (!requirements.getBlockQuestIds().contains(q.getId())) {
                    return false;
                }
            }
        }
        if (player.isOnline()) {
            final ServerPlayer p = plugin.getServer().getPlayerList().getPlayer(quester.getUUID());
            if (p == null) {
                plugin.getPluginLogger().severe("Online player was false. UUID: " + quester.getUUID());
                return false;
            }
            if (p.totalExperience < requirements.getExp()) {
                return false;
            }
            if (requirements.getItems() != null && !requirements.getItems().isEmpty()) {
                final SimpleContainer fakeInv = FabricInventoryUtil.cloneInventory(p);
                for (final ItemStack is : requirements.getItems()) {
                    if (FabricInventoryUtil.canRemoveItem(fakeInv, is)) {
                        FabricInventoryUtil.removeItem(fakeInv, is);
                    } else {
                        return false;
                    }
                }
            }
            for (final String s : requirements.getPermissions()) {
                if (!FabricQuestsPlugin.getInstance().getDependencies().hasPermission(quester.getUUID(), s)) {
                    return false;
                }
            }
            for (final String s : requirements.getCustomRequirements().keySet()) {
                CustomRequirement found = null;
                for (final CustomRequirement cr : plugin.getCustomRequirements()) {
                    if (cr.getName().equalsIgnoreCase(s)) {
                        found = cr;
                        break;
                    }
                }
                if (found != null) {
                    if (!found.testRequirement(p.getUUID(), requirements.getCustomRequirements().get(s))) {
                        return false;
                    }
                } else {
                    plugin.getPluginLogger().warning("Quester \"" + p.getName() + "\" attempted to take Quest \"" + name
                            + "\", but the Custom Requirement \"" + s + "\" could not be found. Does it still exist?");
                }
            }
        }
        return true;
    }

    /**
     * Proceed to finish this quest, issuing applicable rewards
     *
     * @param quester The quester finishing this quest
     */
    public void completeQuest(final Quester quester) {
        completeQuest(quester, true);
    }

    /**
     * Proceed to finish this quest, issuing applicable rewards
     *
     * @param quester The quester finishing this quest
     * @param allowMultiplayer Allow multiplayer sharing
     */
    public void completeQuest(final Quester quester, final boolean allowMultiplayer) {
        if (quester == null) return;
        final FabricQuester fQuester = (FabricQuester) quester;
        final FabricOfflinePlayer offlinePlayer = fQuester.getOfflinePlayer();
        final ServerPlayer player = plugin.getServer().getPlayerList().getPlayer(quester.getUUID());
        if (offlinePlayer.isOnline()) {
            final FabricQuesterPreCompleteQuestEvent preEvent
                    = new FabricQuesterPreCompleteQuestEvent(fQuester, this);
            FabricQuesterPreCompleteQuestEvent.EVENT.invoker().onEvent(preEvent);
            if (preEvent.isCancelled()) {
                return;
            }
        }
        quester.hardQuit(this);
        final Collection<Quest> completedQuests = quester.getCompletedQuests();
        completedQuests.add(this);
        quester.setCompletedQuests(completedQuests);
        for (final Map.Entry<Runnable, Quest> entry : fQuester.getTimers().entrySet()) {
            if (entry.getValue().getName().equals(getName())) {
                fQuester.getTimers().remove(entry.getKey());
            }
        }
        if (offlinePlayer.isOnline()) {
            final String[] lines = FabricConfigUtil.parseStringWithPossibleLineBreaks(
                    ChatFormatting.AQUA + finished, this, player);
            FabricScheduler.runLater(() -> {
                for (final String line : lines) {
                    quester.sendMessage(line);
                }
            }, 40);
        }
        if (planner.getCooldown() > -1) {
            quester.getCompletedTimes().put(this, System.currentTimeMillis());
            quester.getAmountsCompleted().put(this,
                    quester.getAmountsCompleted().getOrDefault(this, 0) + 1);
        }

        // Issue rewards
        final FabricDependencies depends = plugin.getDependencies();
        boolean issuedReward = false;
        if (rewards.getMoney() > 0 && depends.getEconomyCraftEconomy() != null) {
            depends.getEconomyCraftEconomy().depositPlayer(quester.getUUID(), rewards.getMoney());
            issuedReward = true;
            if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                plugin.getPluginLogger().info("{} was rewarded {}", quester.getUUID(),
                        depends.getEconomyCraftEconomy().format(rewards.getMoney()));
            }
        }
        if (offlinePlayer.isOnline()) {
            for (final ItemStack item : rewards.getItems()) {
                if (item == null) continue;
                if (!FabricInventoryUtil.addItem(player, item)) {
                    plugin.getPluginLogger().warn("Unable to add reward item {} to inventory of {}",
                            item.getItem(), offlinePlayer.getName());
                }
                issuedReward = true;
                if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                    plugin.getPluginLogger().info("{} was rewarded {} x {}", quester.getUUID(),
                            item.getItem(), item.getCount());
                }
            }
        }
        for (final String s : rewards.getCommands()) {
            if (s == null) {
                continue;
            }
            final String playerName = offlinePlayer.getName();
            if (playerName == null) {
                continue;
            }
            String command = s.replace("<player>", playerName);
            if (depends.getPlaceholderApi() != null && player != null) {
                command = FabricPlaceholderAccessor.setPlaceholders(player, command);
            }
            plugin.getServer().getCommands().performPrefixedCommand(plugin.getServer()
                    .createCommandSourceStack(), command);
            issuedReward = true;
            if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                plugin.getPluginLogger().info("{} was rewarded command {}", quester.getUUID(), command);
            }
        }
        if (depends.hasLuckPerms() && rewards.getPermissions() != null) {
            for (final String permission : rewards.getPermissions()) {
                if (permission == null || permission.isEmpty()) {
                    continue;
                }
                depends.grantPermission(quester.getUUID(), permission);
                issuedReward = true;
                if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                    plugin.getPluginLogger().info("{} was rewarded permission {}", quester.getUUID(), permission);
                }
            }
        }
        if (rewards.getExp() > 0 && offlinePlayer.isOnline() && player != null) {
            player.giveExperiencePoints(rewards.getExp());
            issuedReward = true;
            if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                plugin.getPluginLogger().info("{} was rewarded exp {}", quester.getUUID(), rewards.getExp());
            }
        }
        if (rewards.getQuestPoints() > 0) {
            quester.setQuestPoints(quester.getQuestPoints() + rewards.getQuestPoints());
            issuedReward = true;
            if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                plugin.getPluginLogger().info("{} was rewarded {} {}", quester.getUUID(),
                        rewards.getQuestPoints(), FabricLang.get("questPoints"));
            }
        }
        if (rewards.getCustomRewards() != null) {
            for (final Map.Entry<String, Map<String, Object>> entry : rewards.getCustomRewards().entrySet()) {
                CustomReward found = null;
                for (final CustomReward cr : plugin.getCustomRewards()) {
                    if (cr.getName().equalsIgnoreCase(entry.getKey())) {
                        found = cr;
                        break;
                    }
                }
                if (found != null) {
                    found.giveReward(quester.getUUID(), entry.getValue());
                    issuedReward = true;
                    if (plugin.getConfigSettings().getConsoleLogging() > 2) {
                        plugin.getPluginLogger().info("{} was custom rewarded {}", quester.getUUID(),
                                entry.getKey());
                    }
                } else {
                    plugin.getPluginLogger().warn("Quester \"{}\" completed the Quest \"{}\", but the "
                                    + "Custom Reward \"{}\" could not be found. Does it still exist?",
                            offlinePlayer.getName(), name, entry.getKey());
                }
            }
        }

        // Inform and save
        sendCompletionFeedback(quester, offlinePlayer, issuedReward);

        quester.saveData();
        quester.updateJournal();
        quester.findCompassTarget();
        if (offlinePlayer.isOnline()) {
            final FabricQuesterPostCompleteQuestEvent postEvent
                    = new FabricQuesterPostCompleteQuestEvent(fQuester, this);
            FabricQuesterPostCompleteQuestEvent.EVENT.invoker().onEvent(postEvent);
        }

        // Multiplayer
        if (allowMultiplayer && options.getShareProgressLevel() == 4) {
            final Collection<Quester> mq = fQuester.getMultiplayerQuesters(this);
            for (final Quester qq : mq) {
                if (qq.getQuestProgressOrDefault(this) != null) {
                    completeQuest(qq, false);
                }
            }
        }
    }

    private void sendCompletionFeedback(final Quester quester, final FabricOfflinePlayer offlinePlayer,
                                        final boolean issuedReward) {
        if (offlinePlayer.isOnline()) {
            final FabricQuestsPlugin plugin = FabricQuestsPlugin.getInstance();
            final ServerPlayer player = plugin.getServer().getPlayerList().getPlayer(quester.getUUID());
            if (player == null) {
                return;
            }
            FabricLang.send(player, ChatFormatting.GOLD + FabricLang.get(player, "questCompleteTitle")
                    .replace("<quest>", name));
            if (plugin.getConfigSettings().canShowQuestTitles()) {
                player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(
                        ChatFormatting.YELLOW + name)));
                player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(
                        ChatFormatting.GOLD + FabricLang.get(player, "quest") + " "
                                + FabricLang.get(player, "complete"))));
                player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            }
            FabricLang.send(player, ChatFormatting.GREEN + FabricLang.get(player, "questRewardsTitle"));
            if (!issuedReward) {
                quester.sendMessage(ChatFormatting.GRAY + "- (" + FabricLang.get(player, "none") + ")");
                return;
            }
            if (!rewards.getDetailsOverride().isEmpty()) {
                for (final String s : rewards.getDetailsOverride()) {
                    String message = ChatFormatting.DARK_GREEN + FabricConfigUtil.parseString(s, this, player);
                    if (plugin.getDependencies().getPlaceholderApi() != null) {
                        message = FabricPlaceholderAccessor.setPlaceholders(player, message);
                    }
                    quester.sendMessage("- " + message);
                }
                return;
            } else {
                if (rewards.getExp() > 0) {
                    quester.sendMessage("- " + ChatFormatting.DARK_GREEN + rewards.getExp() + " "
                            + FabricLang.get(player, "experience"));
                }
                if (rewards.getQuestPoints() > 0) {
                    quester.sendMessage("- " + ChatFormatting.DARK_GREEN + rewards.getQuestPoints() + " "
                            + FabricLang.get(player, "questPoints"));
                }
                for (final ItemStack item : rewards.getItems()) {
                    final Component customName = item.get(DataComponents.CUSTOM_NAME);
                    final String itemName = customName != null
                            ? ChatFormatting.DARK_AQUA + "" + ChatFormatting.ITALIC + customName.getString()
                            : FabricItemUtil.getName(item);

                    final ItemEnchantments enchantments = item.getEnchantments();
                    final TooltipDisplay tooltipDisplay = item.get(DataComponents.TOOLTIP_DISPLAY);
                    final boolean showEnchantments = tooltipDisplay == null
                            || tooltipDisplay.shows(DataComponents.ENCHANTMENTS);
                    final StringBuilder text;
                    if (customName != null) {
                        if (enchantments.isEmpty()) {
                            text = new StringBuilder("- " + itemName + ChatFormatting.RESET + ChatFormatting.GRAY
                                    + " x " + item.getCount());
                        } else {
                            text = new StringBuilder("- " + itemName + ChatFormatting.RESET);
                            if (showEnchantments) {
                                text.append(ChatFormatting.GRAY).append(" ")
                                        .append(FabricLang.get(player, "with")).append(ChatFormatting.DARK_PURPLE);
                                for (final Map.Entry<Holder<Enchantment>, Integer> entry
                                        : enchantments.entrySet()) {
                                    text.append(" ").append(FabricItemUtil.getPrettyEnchantmentName(entry.getKey()))
                                            .append(":").append(entry.getValue());
                                }
                            }
                            text.append(ChatFormatting.GRAY).append(" x ").append(item.getCount());
                        }
                        quester.sendMessage(text.toString());
                    } else {
                        final Integer damage = item.get(DataComponents.DAMAGE);
                        if (damage != null && damage != 0) {
                            text = new StringBuilder("- " + ChatFormatting.DARK_GREEN + "<item>:" + damage);
                            if (!enchantments.isEmpty()) {
                                text.append(ChatFormatting.GRAY).append(" ")
                                        .append(FabricLang.get(player, "with"));
                                for (int i = 0; i < enchantments.size(); i++) {
                                    text.append(" <enchantment> <level>");
                                }
                            }
                            text.append(ChatFormatting.GRAY).append(" x ").append(item.getCount());
                        } else {
                            text = new StringBuilder("- " + ChatFormatting.DARK_GREEN + "<item>");
                            if (!enchantments.isEmpty() && showEnchantments) {
                                text.append(ChatFormatting.GRAY).append(" ")
                                        .append(FabricLang.get(player, "with"));
                                for (int i = 0; i < enchantments.size(); i++) {
                                    text.append(" <enchantment> <level>");
                                }
                            }
                            text.append(ChatFormatting.GRAY).append(" x ").append(item.getCount());
                        }
                        String rendered = text.toString();
                        for (final Map.Entry<Holder<Enchantment>, Integer> entry : enchantments.entrySet()) {
                            rendered = rendered.replaceFirst("<enchantment>",
                                    FabricItemUtil.getPrettyEnchantmentName(entry.getKey()));
                            rendered = rendered.replaceFirst("<level>",
                                    RomanNumeral.getNumeral(entry.getValue()));
                        }
                        quester.sendMessage(rendered.replace("<item>", itemName));
                    }
                }
                if (rewards.getMoney() > 0 && plugin.getDependencies().getEconomyCraftEconomy() != null) {
                    quester.sendMessage("- " + ChatFormatting.DARK_GREEN
                            + plugin.getDependencies().getEconomyCraftEconomy().format(rewards.getMoney()));
                }
                if (rewards.getCommands() != null && !rewards.getCommands().isEmpty()) {
                    int index = 0;
                    for (final String s : rewards.getCommands()) {
                        if (rewards.getCommandsOverrideDisplay() != null
                                && !rewards.getCommandsOverrideDisplay().isEmpty()
                                && rewards.getCommandsOverrideDisplay().size() > index) {
                            if (!rewards.getCommandsOverrideDisplay().get(index).trim().isEmpty()) {
                                quester.sendMessage("- " + ChatFormatting.DARK_GREEN
                                        + rewards.getCommandsOverrideDisplay().get(index));
                            }
                        } else {
                            quester.sendMessage("- " + ChatFormatting.DARK_GREEN + s);
                        }
                        index++;
                    }
                }
                if (!rewards.getPermissions().isEmpty()) {
                    int index = 0;
                    for (final String s : rewards.getPermissions()) {
                        if (rewards.getPermissionWorlds() != null && rewards.getPermissionWorlds().size() > index) {
                            quester.sendMessage("- " + ChatFormatting.DARK_GREEN + s + " ("
                                    + rewards.getPermissionWorlds().get(index) + ")");
                        } else {
                            quester.sendMessage("- " + ChatFormatting.DARK_GREEN + s);
                        }
                        index++;
                    }
                }
                for (final String s : rewards.getCustomRewards().keySet()) {
                    CustomReward found = null;
                    for (final CustomReward cr : plugin.getCustomRewards()) {
                        if (cr.getName().equalsIgnoreCase(s)) {
                            found = cr;
                            break;
                        }
                    }
                    if (found != null) {
                        final Map<String, Object> dataMap = rewards.getCustomRewards().get(found.getName());
                        String message = found.getDisplay();
                        if (message != null) {
                            for (final String key : dataMap.keySet()) {
                                message = message.replace("%" + key + "%", dataMap.get(key).toString());
                            }
                            quester.sendMessage("- " + ChatFormatting.GOLD + message);
                        } else {
                            plugin.getPluginLogger().warning("Failed to notify player: "
                                    + "Custom Reward does not have an assigned name");
                        }
                    }
                }
            }
        }
    }

    /**
     * Force player to quit quest and inform them of their failure
     *
     * @param quester The quester to be ejected
     */
    public void failQuest(final Quester quester) {
        failQuest(quester, false);
    }

    /**
     * Force player to quit quest and inform them of their failure
     *
     * @param quester The quester to be ejected
     * @param ignoreFailAction Whether to ignore quest fail Action
     */
    public void failQuest(final Quester quester, final boolean ignoreFailAction) {
        if (quester == null) {
            return;
        }
        final FabricQuester fQuester = (FabricQuester) quester;
        final FabricQuesterPreFailQuestEvent preEvent = new FabricQuesterPreFailQuestEvent(fQuester, this);
        FabricQuesterPreFailQuestEvent.EVENT.invoker().onEvent(preEvent);
        if (preEvent.isCancelled()) {
            return;
        }
        for (final Map.Entry<Runnable, Quest> entry : fQuester.getTimers().entrySet()) {
            if (entry.getValue().getId().equals(getId())) {
                fQuester.getTimers().remove(entry.getKey());
            }
        }
        if (!ignoreFailAction) {
            final int stageNum = quester.getCurrentQuests().getOrDefault(this, 0);
            final Stage stage = orderedStages.isEmpty() ? null : orderedStages.get(Math.min(stageNum, orderedStages.size() - 1));
            if (stage != null && stage.getFailAction() != null) {
                stage.getFailAction().fire(quester, this);
            }
        }
        final FabricQuestsPlugin failPlugin = FabricQuestsPlugin.getInstance();
        final ServerPlayer failPlayer = failPlugin == null || failPlugin.getServer() == null ? null
                : failPlugin.getServer().getPlayerList().getPlayer(quester.getUUID());
        final String[] messages = {
                ChatFormatting.RED + FabricLang.get(failPlayer, "questFailed")
                .replace("<quest>", name != null ? name : id)
        };
        quester.quitQuest(this, messages);
        final FabricQuesterPostFailQuestEvent postEvent = new FabricQuesterPostFailQuestEvent(fQuester, this);
        FabricQuesterPostFailQuestEvent.EVENT.invoker().onEvent(postEvent);
        FabricQuestsPlugin.LOGGER.info("Quest '{}' failed by {}", name, quester.getUUID());
    }

    /**
     * Checks if quester is in WorldGuard region start
     *
     * @param quester The quester to check
     * @return true if quester is in region
     */
    public boolean isInRegionStart(final Quester quester) {
        if (quester == null || regionStart == null) {
            return false;
        }
        final FabricQuestsPlugin plugin = (FabricQuestsPlugin) quester.getPlugin();
        if (plugin.getServer() == null) {
            return false;
        }
        final ServerPlayer player = plugin.getServer().getPlayerList().getPlayer(quester.getUUID());
        if (player == null) {
            return false;
        }
        return plugin.getDependencies().isInRegion(player, regionStart);
    }
}

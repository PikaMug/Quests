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

import me.pikamug.quests.dependencies.fabricapi.FabricMixinEvents;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.enums.ObjectiveType;
import me.pikamug.quests.player.FabricQuester;
import me.pikamug.quests.quests.Quest;
import me.pikamug.quests.quests.components.Stage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.HashSet;
import java.util.Set;

public class FabricItemListener {

    private final FabricQuestsPlugin plugin;

    public FabricItemListener(FabricQuestsPlugin plugin) {
        this.plugin = plugin;
        register();
    }

    private void register() {
        FabricMixinEvents.registerItemCrafted(this::onCraftItem);
        FabricMixinEvents.registerItemSmelted(this::onSmeltItem);
        FabricMixinEvents.registerItemEnchanted(this::onEnchantItem);
        FabricMixinEvents.registerItemBrewed(this::onBrewItem);
        FabricMixinEvents.registerItemConsumed(this::onConsumeItem);
        FabricMixinEvents.registerBrewingAction(this::isAllowedBrewingAction);
    }

    private void onCraftItem(final ServerPlayer player, final ItemStack crafted) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.CRAFT_ITEM;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.craftItem(quest, crafted);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type,
                    (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).craftItem(cq, crafted);
                }
                return null;
            }));
        }
    }

    private void onSmeltItem(final ServerPlayer player, final ItemStack smelted) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.SMELT_ITEM;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.smeltItem(quest, smelted);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type,
                    (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).smeltItem(cq, smelted);
                }
                return null;
            }));
        }
    }

    private void onEnchantItem(final ServerPlayer player, final ItemStack enchanted) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.ENCHANT_ITEM;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.enchantItem(quest, enchanted);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type,
                    (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).enchantItem(cq, enchanted);
                }
                return null;
            }));
        }
    }

    private void onBrewItem(final ServerPlayer player, final ItemStack brewed) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.BREW_ITEM;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.brewItem(quest, brewed);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type,
                    (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).brewItem(cq, brewed);
                }
                return null;
            }));
        }
    }

    private boolean isAllowedBrewingAction(final ServerPlayer player, final BrewingStandMenu menu, final int slot,
                                           final int button, final ContainerInput input) {
        if (!plugin.getConfigSettings().canPreventExploit()) return true;
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        if (!hasBrewObjective(quester)) return true;

        if (input == ContainerInput.QUICK_CRAFT) return false;
        if (input == ContainerInput.QUICK_MOVE) return slot < 5;
        if (slot < 0 || slot > 2) return true;

        if (input == ContainerInput.SWAP) {
            if (button < 0 || button > 8) return true;
            final ItemStack hotbar = player.getInventory().getItem(button);
            return hotbar.isEmpty() || isWaterBottle(hotbar);
        }
        if (input == ContainerInput.PICKUP) {
            final ItemStack carried = menu.getCarried();
            return carried.isEmpty() || isWaterBottle(carried);
        }
        return true;
    }

    private boolean hasBrewObjective(final FabricQuester quester) {
        for (final Quest quest : quester.getCurrentQuests().keySet()) {
            final Stage stage = quester.getCurrentStage(quest);
            if (stage != null && stage.containsObjective(ObjectiveType.BREW_ITEM)) return true;
        }
        return false;
    }

    private boolean isWaterBottle(final ItemStack item) {
        if (item == null || item.isEmpty() || !item.is(Items.POTION)) return false;
        return item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
    }

    private void onConsumeItem(final ServerPlayer player, final ItemStack consumed) {
        final FabricQuester quester = plugin.getQuester(player.getUUID());
        final ObjectiveType type = ObjectiveType.CONSUME_ITEM;
        final Set<String> dispatchedQuestIDs = new HashSet<>();
        for (final Quest quest : plugin.getLoadedQuests()) {
            if (!quester.meetsCondition(quest, true)) continue;
            if (quester.getCurrentQuests().containsKey(quest)
                    && quester.getCurrentStage(quest).containsObjective(type)) {
                quester.consumeItem(quest, consumed);
            }

            dispatchedQuestIDs.addAll(quester.dispatchMultiplayerEverything(quest, type,
                    (q, cq) -> {
                if (!dispatchedQuestIDs.contains(cq.getId())) {
                    ((FabricQuester) q).consumeItem(cq, consumed);
                }
                return null;
            }));
        }
    }
}

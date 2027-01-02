/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.convo.quests.rewards;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.convo.generic.FabricItemStackPrompt;
import me.pikamug.quests.convo.generic.FabricOverridePrompt;
import me.pikamug.quests.convo.quests.FabricQuestsEditorIntegerPrompt;
import me.pikamug.quests.convo.quests.FabricQuestsEditorStringPrompt;
import me.pikamug.quests.dependencies.accessor.FabricEconomyCraftAccessor;
import me.pikamug.quests.events.editor.quests.FabricQuestsEditorPostOpenNumericPromptEvent;
import me.pikamug.quests.events.editor.quests.FabricQuestsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.module.CustomReward;
import me.pikamug.quests.util.FabricItemUtil;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.player.FabricQuestSender;
import me.pikamug.quests.util.FabricMiscUtil;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

public class FabricQuestRewardsPrompt extends FabricQuestsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final FabricQuestsPlugin plugin;
    private final String classPrefix;
    private boolean hasReward = false;
    private final int size = 9;

    public FabricQuestRewardsPrompt(final @NotNull UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = FabricQuestsPlugin.getInstance();
        this.classPrefix = getClass().getSimpleName();
    }
    
    @Override
    public int getSize() {
        return size;
    }
    
    @Override
    public String getTitle() {
        return FabricLang.get("rewardsTitle").replace("<quest>", (String) Objects
                .requireNonNull(SessionData.get(uuid, Key.Q_NAME)));
    }
    
    @Override
    public ChatFormatting getNumberColor(final int number) {
        switch (number) {
        case 1:
            if (plugin.getDependencies().getEconomyCraftEconomy() != null) {
                return ChatFormatting.BLUE;
            } else {
                return ChatFormatting.GRAY;
            }
        case 2:
        case 3:
        case 4:
        case 5:
        case 6:
        case 7:
            return ChatFormatting.BLUE;
        case 8:
            if (SessionData.get(uuid, Key.REW_DETAILS_OVERRIDE) == null) {
                if (!hasReward) {
                    return ChatFormatting.GRAY;
                } else {
                    return ChatFormatting.BLUE;
                }
            } else {
                return ChatFormatting.BLUE;
            }
        case 9:
            return ChatFormatting.GREEN;
        default:
            return null;
        }
    }
    
    @Override
    public String getSelectionText(final int number) {
        switch (number) {
        case 1:
            if (plugin.getDependencies().getEconomyCraftEconomy() != null) {
                return ChatFormatting.YELLOW + FabricLang.get("rewSetMoney");
            } else {
                return ChatFormatting.GRAY + FabricLang.get("rewSetMoney");
            }
        case 2:
            return ChatFormatting.YELLOW + FabricLang.get("rewSetQuestPoints").replace("<points>", FabricLang.get("questPoints"));
        case 3:
            return ChatFormatting.YELLOW + FabricLang.get("rewSetItems");
        case 4:
            return ChatFormatting.YELLOW + FabricLang.get("rewSetExperience");
        case 5:
            return ChatFormatting.YELLOW + FabricLang.get("rewSetCommands");
        case 6:
            return ChatFormatting.YELLOW + FabricLang.get("rewSetPermission");
        case 7:
            return ChatFormatting.DARK_PURPLE + FabricLang.get("rewSetCustom");
        case 8:
            if (!hasReward) {
                return ChatFormatting.GRAY + FabricLang.get("overrideCreateSet");
            } else {
                return ChatFormatting.YELLOW + FabricLang.get("overrideCreateSet");
            }
        case 9:
            return ChatFormatting.YELLOW + FabricLang.get("done");
        default:
            return null;
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public String getAdditionalText(final int number) {
        switch (number) {
        case 1:
            final FabricEconomyCraftAccessor economy = plugin.getDependencies().getEconomyCraftEconomy();
            if (economy != null) {
                final Integer moneyRew = (Integer) SessionData.get(uuid, Key.REW_MONEY);
                if (moneyRew == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA
                            + economy.format(moneyRew) + ChatFormatting.GRAY + ")";
                }
            } else {
                return ChatFormatting.GRAY + "(" + FabricLang.get("notInstalled") + ")";
            }
        case 2:
            if (SessionData.get(uuid, Key.REW_QUEST_POINTS) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.REW_QUEST_POINTS) + " "
                        + FabricLang.get("questPoints") + ChatFormatting.GRAY + ")";
            }
        case 3:
            if (SessionData.get(uuid, Key.REW_ITEMS) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<ItemStack> items = (LinkedList<ItemStack>) SessionData.get(uuid, Key.REW_ITEMS);
                if (items != null) {
                    for (final ItemStack item : items) {
                        if (item == null) {
                            text.append(ChatFormatting.RED).append("     - null\n");
                        } else {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.BLUE)
                                    .append(FabricItemUtil.getName(item)).append(ChatFormatting.GRAY).append(" x ")
                                    .append(ChatFormatting.AQUA).append(item.getCount());
                        }
                    }
                }
                return text.toString();
            }
        case 4:
            if (SessionData.get(uuid, Key.REW_EXP) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.REW_EXP) + " "
                        + FabricLang.get("points") + ChatFormatting.GRAY + ")";
            }
        case 5:
            if (SessionData.get(uuid, Key.REW_COMMAND) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final List<String> commands = (List<String>) SessionData.get(uuid, Key.REW_COMMAND);
                final List<String> overrides = (List<String>) SessionData.get(uuid, Key.REW_COMMAND_OVERRIDE_DISPLAY);
                int index = 0;
                if (commands != null) {
                    for (final String cmd : commands) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(cmd);
                        if (overrides != null) {
                            if (index < overrides.size()) {
                                text.append(ChatFormatting.GRAY).append(" (\"").append(ChatFormatting.AQUA)
                                        .append(overrides.get(index)).append(ChatFormatting.GRAY).append("\")");
                            }
                        }
                        index++;
                    }
                }
                return text.toString();
            }
        case 6:
            if (SessionData.get(uuid, Key.REW_PERMISSION) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final List<String> permissions = (List<String>) SessionData.get(uuid, Key.REW_PERMISSION);
                final List<String> worlds = (List<String>) SessionData.get(uuid, Key.REW_PERMISSION_WORLDS);
                int index = 0;
                if (permissions != null) {
                    for (final String perm : permissions) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(perm);
                        if (worlds != null) {
                            if (index < worlds.size()) {
                                text.append(ChatFormatting.GRAY).append("[").append(ChatFormatting.DARK_AQUA)
                                        .append(worlds.get(index)).append(ChatFormatting.GRAY).append("]");
                            }
                        }
                        index++;
                    }
                }
                return text.toString();
            }
        case 7:
            if (SessionData.get(uuid, Key.REW_CUSTOM) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> customRew = (LinkedList<String>) SessionData.get(uuid, Key.REW_CUSTOM);
                if (customRew != null) {
                    for (final String s : customRew) {
                        text.append("\n").append(ChatFormatting.LIGHT_PURPLE).append("     - ").append(s);
                    }
                }
                return text.toString();
            }
        case 8:
            if (SessionData.get(uuid, Key.REW_DETAILS_OVERRIDE) == null) {
                if (!hasReward) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("stageEditorOptional") + ")";
                } else {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                }
            } else {
                final StringBuilder text = new StringBuilder();
                final List<String> overrides = (List<String>) SessionData.get(uuid, Key.REW_DETAILS_OVERRIDE);
                if (overrides != null) {
                    for (final String override : overrides) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                .append(override);
                    }
                }
                return text.toString();
            }
        case 9:
            return "";
        default:
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public @NotNull String getPromptText() {
        final FabricQuestsEditorPostOpenNumericPromptEvent event
                = new FabricQuestsEditorPostOpenNumericPromptEvent(uuid, this);
        FabricQuestsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
        
        final String input = (String) SessionData.get(uuid, classPrefix + "-override");
        if (input != null && !input.equalsIgnoreCase(FabricLang.get("cancel"))) {
            if (input.equalsIgnoreCase(FabricLang.get("clear"))) {
                SessionData.set(uuid, Key.REW_DETAILS_OVERRIDE, null);
            } else {
                final LinkedList<String> overrides = new LinkedList<>();
                if (SessionData.get(uuid, Key.REW_DETAILS_OVERRIDE) != null) {
                    overrides.addAll((List<String>) SessionData.get(uuid, Key.REW_DETAILS_OVERRIDE));
                }
                overrides.add(input);
                SessionData.set(uuid, Key.REW_DETAILS_OVERRIDE, overrides);
                SessionData.set(uuid, classPrefix + "-override", null);
            }
        }
        checkReward();

        final StringBuilder text = new StringBuilder(ChatFormatting.LIGHT_PURPLE + "- " + getTitle()
                .replace((String) Objects.requireNonNull(SessionData.get(uuid, Key.Q_NAME)), ChatFormatting.AQUA
                + (String) SessionData.get(uuid, Key.Q_NAME) + ChatFormatting.LIGHT_PURPLE) + " -");
        for (int i = 1; i <= size; i++) {
            text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                    .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                    .append(getAdditionalText(i));
        }
        return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
    }

    @Override
    public void acceptInput(final Number input) {
        final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
        if (sender == null) {
            return;
        }
        switch (input.intValue()) {
        case 1:
            if (plugin.getDependencies().getEconomyCraftEconomy() != null) {
                new FabricQuestRewardsMoneyPrompt(uuid).start();
            } else {
                new FabricQuestRewardsPrompt(uuid).start();
            }
            break;
        case 2:
            new FabricQuestRewardsQuestPointsPrompt(uuid).start();
            break;
        case 3:
            new FabricQuestRewardsItemListPrompt(uuid).start();
            break;
        case 4:
            new FabricQuestRewardsExperiencePrompt(uuid).start();
            break;
        case 5:
            if (!plugin.hasLimitedAccess(uuid)) {
                new FabricQuestRewardsCommandsPrompt(uuid).start();
            } else {
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("noPermission")));
                new FabricQuestRewardsPrompt(uuid).start();
            }
            break;
        case 6:
            if (!plugin.hasLimitedAccess(uuid)) {
                new FabricQuestRewardsPermissionsListPrompt(uuid).start();
            } else {
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("noPermission")));
                new FabricQuestRewardsPrompt(uuid).start();
            }
            break;
        case 7:
            new FabricQuestCustomRewardModulePrompt(uuid).start();
            break;
        case 8:
            if (hasReward) {
                new FabricOverridePrompt(uuid, this, FabricLang.get("overrideCreateEnter")).start();
            } else {
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("invalidOption")));
                new FabricQuestRewardsPrompt(uuid).start();
            }
            break;
        case 9:
            plugin.getQuestFactory().returnToMenu(uuid);
            break;
        default:
            new FabricQuestRewardsPrompt(uuid).start();
            break;
        }
    }
    
    public boolean checkReward() {
        if (SessionData.get(uuid, Key.REW_MONEY) != null
                || SessionData.get(uuid, Key.REW_QUEST_POINTS) != null
                || SessionData.get(uuid, Key.REW_ITEMS) != null
                || SessionData.get(uuid, Key.REW_EXP) != null
                || SessionData.get(uuid, Key.REW_COMMAND) != null
                || SessionData.get(uuid, Key.REW_PERMISSION) != null
                || SessionData.get(uuid, Key.REW_CUSTOM) != null) {
            hasReward = true;
            return true;
        }
        return false;
    }

    public class FabricQuestRewardsMoneyPrompt extends FabricQuestsEditorStringPrompt {
        
        public FabricQuestRewardsMoneyPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewMoneyPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            String text = getQueryText();
            if (plugin.getDependencies().getEconomyCraftEconomy() != null) {
                text = text.replace("<money>", plugin.getDependencies().getEconomyCraftEconomy()
                        .currencyNamePlural());
            }
            return ChatFormatting.YELLOW + text;
        }
        
        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                try {
                    final int i = Integer.parseInt(input);
                    if (i > 0) {
                        SessionData.set(uuid, Key.REW_MONEY, i);
                    } else {
                        if (sender != null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("inputPosNum")));
                        }
                        new FabricQuestRewardsMoneyPrompt(uuid).start();
                        return;
                    }
                } catch (final NumberFormatException e) {
                    if (sender != null) {
                        sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("reqNotANumber")
                                .replace("<input>", input)));
                    }
                    new FabricQuestRewardsMoneyPrompt(uuid).start();
                    return;
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_MONEY, null);
                new FabricQuestRewardsPrompt(uuid).start();
                return;
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }

    public class FabricQuestRewardsQuestPointsPrompt extends FabricQuestsEditorStringPrompt {
        
        public FabricQuestRewardsQuestPointsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewQuestPointsPrompt").replace("<points>", FabricLang.get("questPoints"));
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }
        
        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                try {
                    final int i = Integer.parseInt(input);
                    if (i > 0) {
                        SessionData.set(uuid, Key.REW_QUEST_POINTS, i);
                    } else {
                        if (sender != null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("inputPosNum")));
                        }
                        new FabricQuestRewardsQuestPointsPrompt(uuid).start();
                        return;
                    }
                } catch (final NumberFormatException e) {
                    if (sender != null) {
                        sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("reqNotANumber")
                                .replace("<input>", input)));
                    }
                    new FabricQuestRewardsQuestPointsPrompt(uuid).start();
                    return;
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_QUEST_POINTS, null);
                new FabricQuestRewardsPrompt(uuid).start();
                return;
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }

    public class FabricQuestRewardsItemListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestRewardsItemListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        private final int size = 3;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return FabricLang.get("itemRewardsTitle");
        }
        
        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
                case 1:
                    return ChatFormatting.BLUE;
                case 2:
                    return ChatFormatting.RED;
                case 3:
                    return ChatFormatting.GREEN;
                default:
                    return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorDeliveryAddItem");
            case 2:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 3:
                return ChatFormatting.GREEN + FabricLang.get("done");
            default:
                return null;
            }
        }
        
        @Override
        @SuppressWarnings("unchecked")
        public String getAdditionalText(final int number) {
            switch(number) {
            case 1:
                if (SessionData.get(uuid, Key.REW_ITEMS) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final StringBuilder text = new StringBuilder();
                    final List<ItemStack> items = (List<ItemStack>) SessionData.get(uuid, Key.REW_ITEMS);
                    if (items != null) {
                        for (final ItemStack is : items) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ")
                                    .append(FabricItemUtil.getDisplayString(is));
                        }
                    }
                    return text.toString();
                }
            case 2:
            case 3:
                return "";
            default:
                return null;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenNumericPromptEvent event
                    = new FabricQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
            
            // Check/add newly made item
            if (SessionData.get(uuid, "tempStack") != null) {
                if (SessionData.get(uuid, Key.REW_ITEMS) != null) {
                    final List<ItemStack> itemRew = (List<ItemStack>) SessionData.get(uuid, Key.REW_ITEMS);
                    if (itemRew != null) {
                        itemRew.add((ItemStack) SessionData.get(uuid, "tempStack"));
                        SessionData.set(uuid, Key.REW_ITEMS, itemRew);
                    }
                } else {
                    final List<ItemStack> itemRew = new LinkedList<>();
                    itemRew.add((ItemStack) SessionData.get(uuid, "tempStack"));
                    SessionData.set(uuid, Key.REW_ITEMS, itemRew);
                }
                FabricItemStackPrompt.clearSessionData(uuid);
            }

            final StringBuilder text = new StringBuilder(ChatFormatting.AQUA + getTitle());
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }
        
        @Override
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch (input.intValue()) {
            case 1:
                new FabricItemStackPrompt(uuid, FabricQuestRewardsItemListPrompt.this).start();
                break;
            case 2:
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("rewItemsCleared")));
                SessionData.set(uuid, Key.REW_ITEMS, null);
                new FabricQuestRewardsItemListPrompt(uuid).start();
                break;
            case 3:
                new FabricQuestRewardsPrompt(uuid).start();
                break;
            default:
                new FabricQuestRewardsItemListPrompt(uuid).start();
                break;
            }
        }
    }

    public class FabricQuestRewardsExperiencePrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestRewardsExperiencePrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewExperiencePrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                try {
                    final int i = Integer.parseInt(input);
                    if (i > 0) {
                        SessionData.set(uuid, Key.REW_EXP, i);
                    } else {
                        if (sender != null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("inputPosNum")));
                        }
                        new FabricQuestRewardsExperiencePrompt(uuid).start();
                        return;
                    }
                } catch (final NumberFormatException e) {
                    if (sender != null) {
                        sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("reqNotANumber")
                                .replace("<input>", input)));
                    }
                    new FabricQuestRewardsExperiencePrompt(uuid).start();
                    return;
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_EXP, null);
                new FabricQuestRewardsPrompt(uuid).start();
                return;
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }
    
    public class FabricQuestRewardsCommandsPrompt extends FabricQuestsEditorStringPrompt {
        
        public FabricQuestRewardsCommandsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewCommandPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                final String[] args = input.split(FabricLang.get("charSemi"));
                final List<String> commands = new LinkedList<>();
                for (String s : args) {
                    if (s.startsWith("/")) {
                        s = s.substring(1);
                    }
                    switch (s.trim().split(" ")[0].toLowerCase()) {
                    case "ban":
                    case "ban-ip":
                    case "deop":
                    case "kick":
                    case "kill":
                    case "timings":
                    case "op": 
                    case "pardon":
                    case "pardon-ip":
                    case "reload":
                    case "stop":
                    case "we":
                    case "whitelist":
                    case "worldedit":
                        if (sender != null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("invalidOption")
                                    + ChatFormatting.DARK_RED + " (" + s.trim() + ")"));
                        }
                        continue;
                    default:
                        commands.add(s.trim());
                    }
                }
                SessionData.set(uuid, Key.REW_COMMAND, commands.isEmpty() ? null : commands);
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_COMMAND, null);
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }
    
    public class FabricQuestRewardsPermissionsListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestRewardsPermissionsListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        private final int size = 4;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return FabricLang.get("permissionRewardsTitle");
        }
        
        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
            case 1:
                return ChatFormatting.BLUE;
            case 2:
                if (SessionData.get(uuid, Key.REW_PERMISSION) == null) {
                    return ChatFormatting.GRAY;
                } else {
                    return ChatFormatting.BLUE;
                }
            case 3:
                return ChatFormatting.RED;
            case 4:
                return ChatFormatting.GREEN;
            default:
                return null;
            }
        }

        @Override
        public String getSelectionText(final int number) {
            switch (number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("rewSetPermission");
            case 2:
                if (SessionData.get(uuid, Key.REW_PERMISSION) == null) {
                    return ChatFormatting.GRAY + FabricLang.get("rewSetPermissionWorlds");
                } else {
                    return ChatFormatting.YELLOW + FabricLang.get("rewSetPermissionWorlds");
                }
            case 3:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 4:
                return ChatFormatting.GREEN + FabricLang.get("done");
            default:
                return null;
            }
        }

        @SuppressWarnings("unchecked")
        @Override
        public String getAdditionalText(final int number) {
            switch (number) {
            case 1:
                if (SessionData.get(uuid, Key.REW_PERMISSION) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final StringBuilder text = new StringBuilder();
                    final List<String> permission = (List<String>) SessionData.get(uuid, Key.REW_PERMISSION);
                    if (permission != null) {
                        for (final String s : permission) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                        }
                    }
                    return text.toString();
                }
            case 2:
                if (SessionData.get(uuid, Key.REW_PERMISSION) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    if (SessionData.get(uuid, Key.REW_PERMISSION_WORLDS) == null) {
                        return ChatFormatting.YELLOW + "(" + FabricLang.get("stageEditorOptional") + ")";
                    } else {
                        final StringBuilder text = new StringBuilder();
                        final List<String> permissionWorlds
                                = (List<String>) SessionData.get(uuid, Key.REW_PERMISSION_WORLDS);
                        if (permissionWorlds != null) {
                            for (final String s : permissionWorlds) {
                                text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                        .append(s);
                            }
                        }
                        return text.toString();
                    }
                }
            case 3:
            case 4:
                return "";
            default:
                return null;
            }
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenNumericPromptEvent event
                    = new FabricQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
            
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + getTitle());
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch (input.intValue()) {
            case 1:
                new FabricQuestPermissionsPrompt(uuid).start();
                break;
            case 2:
                new FabricQuestPermissionsWorldsPrompt(uuid).start();
                break;
            case 3:
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("rewPermissionsCleared")));
                SessionData.set(uuid, Key.REW_PERMISSION, null);
                SessionData.set(uuid, Key.REW_PERMISSION_WORLDS, null);
                new FabricQuestRewardsPermissionsListPrompt(uuid).start();
                break;
            case 4:
                new FabricQuestRewardsPrompt(uuid).start();
                break;
            default:
                new FabricQuestRewardsPrompt(uuid).start();
                break;
            }
        }
        
    }

    public class FabricQuestPermissionsPrompt extends FabricQuestsEditorStringPrompt {
        
        public FabricQuestPermissionsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewPermissionsPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                final String[] args = input.split(" ");
                final List<String> permissions = new LinkedList<>();
                for (String s : args) {
                    if (s.startsWith("/")) {
                        s = s.substring(1);
                    }
                    final String[] arr = {
                            "*",
                            "minecraft.*",
                            "minecraft.command",
                            "quests",
                            "economycraft",
                            "yawp"
                    };
                    boolean found = false;
                    for (final String value : arr) {
                        if (s.startsWith(value)) {
                            found = true;
                            break;
                        }
                    } 
                    if (found) {
                        if (sender != null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("invalidOption")
                            + ChatFormatting.DARK_RED + " (" + s.trim() + ")"));
                        }
                    } else {
                        permissions.add(s.trim());
                    }
                }
                SessionData.set(uuid, Key.REW_PERMISSION, permissions);
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_PERMISSION, null);
            }
            new FabricQuestRewardsPermissionsListPrompt(uuid).start();
        }
    }
    
    public class FabricQuestPermissionsWorldsPrompt extends FabricQuestsEditorStringPrompt {
        
        public FabricQuestPermissionsWorldsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewPermissionsWorldPrompt");
        }
        
        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel")) && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                final String[] args = input.split(FabricLang.get("charSemi"));
                final List<String> worlds = new LinkedList<>(Arrays.asList(args));
                SessionData.set(uuid, Key.REW_PERMISSION_WORLDS, worlds);
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_PERMISSION_WORLDS, null);
            }
            new FabricQuestRewardsPermissionsListPrompt(uuid).start();
        }
    }

    public class FabricQuestCustomRewardModulePrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestCustomRewardModulePrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return FabricLang.get("stageEditorModules");
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorModulePrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            if (FabricMiscUtil.getPlayer(uuid, plugin) == null || !plugin.getConfigSettings().canClickablePrompts()) {
                final StringBuilder text = new StringBuilder(ChatFormatting.LIGHT_PURPLE + getTitle() + "\n");
                if (plugin.getCustomRewards().isEmpty()) {
                    text.append(ChatFormatting.DARK_AQUA).append(ChatFormatting.UNDERLINE)
                            .append("https://pikamug.gitbook.io/quests/casual/modules").append(ChatFormatting.RESET)
                            .append("\n");
                    text.append(ChatFormatting.RED).append("(").append(FabricLang.get("stageEditorNoModules")).append(")")
                            .append("\n");
                } else {
                    for (final String name : plugin.getCustomRewards().stream().map(CustomReward::getModuleName)
                            .collect(Collectors.toCollection(TreeSet::new))) {
                        text.append(ChatFormatting.DARK_PURPLE).append("  - ").append(name).append("\n");
                    }
                }
                return text.toString() + ChatFormatting.YELLOW + getQueryText();
            }
            final MutableComponent component = Component.literal(getTitle() + "\n")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE));
            final MutableComponent line = Component.literal("");
            if (plugin.getCustomRewards().isEmpty()) {
                final MutableComponent link = Component.literal("https://pikamug.gitbook.io/quests/casual/modules\n")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_AQUA).withUnderlined(true));
                line.append(link);
                line.append(Component.literal(ChatFormatting.RED + "(" + FabricLang.get("stageEditorNoModules") + ")\n"));
            } else {
                for (final String name : plugin.getCustomRewards().stream().map(CustomReward::getModuleName)
                        .collect(Collectors.toCollection(TreeSet::new))) {
                    final MutableComponent click = Component.literal(ChatFormatting.DARK_PURPLE + "  - " + name + "\n")
                            .withStyle(Style.EMPTY.withClickEvent(new ClickEvent.RunCommand("/quests choice " + name)));
                    line.append(click);
                }
            }
            component.append(line);
            component.append(Component.literal(ChatFormatting.YELLOW + getQueryText()));
            FabricMiscUtil.getPlayer(uuid, plugin).sendSystemMessage(component);
            return "";
        }

        @Override
        public void acceptInput(@Nullable final String input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            if (input != null && !input.equalsIgnoreCase(FabricLang.get("cmdCancel"))
                    && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                String found = null;
                for (final CustomReward cr : plugin.getCustomRewards()) {
                    if (cr.getModuleName().equalsIgnoreCase(input)) {
                        found = cr.getModuleName();
                        break;
                    }
                }
                if (found == null) {
                    for (final CustomReward cr : plugin.getCustomRewards()) {
                        if (cr.getModuleName().toLowerCase().contains(input.toLowerCase())) {
                            found = cr.getModuleName();
                            break;
                        }
                    }
                }
                if (found != null) {
                    new FabricQuestCustomRewardsPrompt(found, uuid).start();
                    return;
                }
            } else if (input != null && input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                new FabricQuestRewardsPrompt(uuid).start();
                return;
            } else if (input != null && input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_CUSTOM, null);
                SessionData.set(uuid, Key.REW_CUSTOM_DATA, null);
                SessionData.set(uuid, Key.REW_CUSTOM_DATA_TEMP, null);
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("rewCustomCleared")));
                new FabricQuestRewardsPrompt(uuid).start();
                return;
            }
            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("rewCustomNotFound")));
            new FabricQuestCustomRewardModulePrompt(uuid).start();
        }
    }

    public class FabricQuestCustomRewardsPrompt extends FabricQuestsEditorStringPrompt {

        private final String moduleName;
        
        public FabricQuestCustomRewardsPrompt(final String moduleName, final UUID uuid) {
            super(uuid);
            this.moduleName = moduleName;
        }

        public String getModuleName() {
            return moduleName;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("customRewardsTitle");
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("rewCustomRewardPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            if (FabricMiscUtil.getPlayer(uuid, plugin) == null || !plugin.getConfigSettings().canClickablePrompts()) {
                final StringBuilder text = new StringBuilder(ChatFormatting.LIGHT_PURPLE + getTitle() + "\n");
                if (plugin.getCustomRewards().isEmpty()) {
                    text.append(ChatFormatting.DARK_AQUA).append(ChatFormatting.UNDERLINE)
                            .append("https://pikamug.gitbook.io/quests/casual/modules\n");
                    text.append(ChatFormatting.RED).append("(").append(FabricLang.get("stageEditorNoModules")).append(")\n");
                } else {
                    for (final CustomReward cr : plugin.getCustomRewards()) {
                        if (cr.getModuleName().equals(moduleName)) {
                            text.append(ChatFormatting.DARK_PURPLE).append("  - ").append(cr.getName()).append("\n");
                        }
                    }
                }
                return text.toString() + ChatFormatting.YELLOW + getQueryText();
            }
            final MutableComponent component = Component.literal(getTitle() + "\n")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE));
            final MutableComponent line = Component.literal("");
            if (plugin.getCustomRewards().isEmpty()) {
                final MutableComponent link = Component.literal("https://pikamug.gitbook.io/quests/casual/modules\n")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_AQUA).withUnderlined(true));
                line.append(link);
                line.append(Component.literal(ChatFormatting.RED + "(" + FabricLang.get("stageEditorNoModules") + ")\n"));
            } else {
                for (final CustomReward co : plugin.getCustomRewards()) {
                    if (co.getModuleName().equals(moduleName)) {
                        final MutableComponent click = Component.literal(ChatFormatting.DARK_PURPLE + "  - " + co.getName()
                                + "\n").withStyle(Style.EMPTY.withClickEvent(new ClickEvent.RunCommand("/quests choice " + co.getName())));
                        line.append(click);
                    }
                }
            }
            component.append(line);
            component.append(Component.literal(ChatFormatting.YELLOW + getQueryText()));
            FabricMiscUtil.getPlayer(uuid, plugin).sendSystemMessage(component);
            return "";
        }

        @SuppressWarnings("unchecked")
        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))
                    && !input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                CustomReward found = null;
                for (final CustomReward cr : plugin.getCustomRewards()) {
                    if (cr.getModuleName().equals(moduleName)) {
                        if (cr.getName().toLowerCase().contains(input.toLowerCase())) {
                            found = cr;
                            break;
                        }
                    }
                }
                if (found != null) {
                    if (SessionData.get(uuid, Key.REW_CUSTOM) != null) {
                        final LinkedList<String> list = (LinkedList<String>) SessionData.get(uuid, Key.REW_CUSTOM);
                        final LinkedList<Map<String, Object>> dataMapList
                                = (LinkedList<Map<String, Object>>) SessionData.get(uuid, Key.REW_CUSTOM_DATA);
                        if (list != null && dataMapList != null && !list.contains(found.getName())) {
                            list.add(found.getName());
                            dataMapList.add(found.getData());
                            SessionData.set(uuid, Key.REW_CUSTOM, list);
                            SessionData.set(uuid, Key.REW_CUSTOM_DATA, dataMapList);
                        } else {
                            if (sender != null) {
                                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("rewCustomAlreadyAdded")));
                            }
                            new FabricQuestCustomRewardsPrompt(moduleName, uuid).start();
                            return;
                        }
                    } else {
                        final LinkedList<Map<String, Object>> dataMapList = new LinkedList<>();
                        dataMapList.add(found.getData());
                        final LinkedList<String> list = new LinkedList<>();
                        list.add(found.getName());
                        SessionData.set(uuid, Key.REW_CUSTOM, list);
                        SessionData.set(uuid, Key.REW_CUSTOM_DATA, dataMapList);
                    }
                    if (!found.getData().isEmpty()) {
                        SessionData.set(uuid, Key.REW_CUSTOM_DATA_DESCRIPTIONS, found.getDescriptions());
                        new FabricQuestRewardCustomDataListPrompt(uuid).start();
                        return;
                    }
                } else {
                    if (sender != null) {
                        sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("rewCustomNotFound")));
                    }
                    new FabricQuestCustomRewardsPrompt(moduleName, uuid).start();
                    return;
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.REW_CUSTOM, null);
                SessionData.set(uuid, Key.REW_CUSTOM_DATA, null);
                SessionData.set(uuid, Key.REW_CUSTOM_DATA_TEMP, null);
                if (sender != null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("rewCustomCleared")));
                }
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }

    private class FabricQuestRewardCustomDataListPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestRewardCustomDataListPrompt(final UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public @NotNull String getPromptText() {
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- ");
            final LinkedList<String> list = (LinkedList<String>) SessionData.get(uuid, Key.REW_CUSTOM);
            final LinkedList<Map<String, Object>> dataMapList
                    = (LinkedList<Map<String, Object>>) SessionData.get(uuid, Key.REW_CUSTOM_DATA);
            if (list != null && dataMapList != null) {
                final String rewName = list.getLast();
                final Map<String, Object> dataMap = dataMapList.getLast();
                text.append(rewName).append(" -\n");
                int index = 1;
                final LinkedList<String> dataMapKeys = new LinkedList<>(dataMap.keySet());
                Collections.sort(dataMapKeys);
                for (final String dataKey : dataMapKeys) {
                    text.append(ChatFormatting.BLUE).append(ChatFormatting.BOLD).append(index).append(ChatFormatting.RESET)
                            .append(ChatFormatting.YELLOW).append(" - ").append(dataKey);
                    if (dataMap.get(dataKey) != null && !dataMap.get(dataKey).toString().trim().isEmpty()) {
                        text.append(ChatFormatting.GRAY).append(" (").append(ChatFormatting.AQUA)
                                .append(dataMap.get(dataKey).toString())
                                .append(ChatFormatting.GRAY).append(")\n");
                    } else {
                        text.append(ChatFormatting.GRAY).append(" (").append(FabricLang.get("noneSet")).append(ChatFormatting.GRAY)
                                .append(")\n");
                    }
                    index++;
                }
                text.append(ChatFormatting.GREEN).append(ChatFormatting.BOLD).append(index).append(ChatFormatting.YELLOW).append(" - ")
                        .append(FabricLang.get("done"));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        public void acceptInput(final String input) {
            @SuppressWarnings("unchecked")
            final LinkedList<Map<String, Object>> dataMapList
                    = (LinkedList<Map<String, Object>>) SessionData.get(uuid, Key.REW_CUSTOM_DATA);
            if (dataMapList != null) {
                final Map<String, Object> dataMap = dataMapList.getLast();
                int numInput = 0;
                try {
                    numInput = Integer.parseInt(input);
                } catch (final NumberFormatException nfe) {
                    new FabricQuestRewardCustomDataListPrompt(uuid).start();
                    return;
                }
                if (numInput < 1 || numInput > dataMap.size() + 1) {
                    new FabricQuestRewardCustomDataListPrompt(uuid).start();
                    return;
                }
                if (numInput < dataMap.size() + 1) {
                    final LinkedList<String> dataMapKeys = new LinkedList<>(dataMap.keySet());
                    Collections.sort(dataMapKeys);
                    final String selectedKey = dataMapKeys.get(numInput - 1);
                    SessionData.set(uuid, Key.REW_CUSTOM_DATA_TEMP, selectedKey);
                    new FabricQuestRewardCustomDataPrompt(uuid).start();
                    return;
                } else {
                    if (dataMap.containsValue(null)) {
                        new FabricQuestRewardCustomDataListPrompt(uuid).start();
                        return;
                    } else {
                        SessionData.set(uuid, Key.REW_CUSTOM_DATA_DESCRIPTIONS, null);
                    }
                }
            }
            new FabricQuestRewardsPrompt(uuid).start();
        }
    }

    private class FabricQuestRewardCustomDataPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestRewardCustomDataPrompt(final UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return null;
        }

        @Override
        public @NotNull String getPromptText() {
            String text = "";
            final String temp = (String) SessionData.get(uuid, Key.REW_CUSTOM_DATA_TEMP);
            @SuppressWarnings("unchecked")
            final Map<String, String> descriptions
                    = (Map<String, String>) SessionData.get(uuid, Key.REW_CUSTOM_DATA_DESCRIPTIONS);
            if (temp != null && descriptions != null) {
                if (descriptions.get(temp) != null) {
                    text += descriptions.get(temp) + "\n";
                }
                String lang = FabricLang.get("stageEditorCustomDataPrompt");
                lang = lang.replace("<data>", temp);
                text += ChatFormatting.YELLOW + lang;
            }
            return text;
        }

        @Override
        public void acceptInput(final String input) {
            @SuppressWarnings("unchecked")
            final LinkedList<Map<String, Object>> dataMapList
                    = (LinkedList<Map<String, Object>>) SessionData.get(uuid, Key.REW_CUSTOM_DATA);
            if (dataMapList != null) {
                final Map<String, Object> dataMap = dataMapList.getLast();
                dataMap.put((String) SessionData.get(uuid, Key.REW_CUSTOM_DATA_TEMP), input);
                SessionData.set(uuid, Key.REW_CUSTOM_DATA_TEMP, null);
            }
            new FabricQuestRewardCustomDataListPrompt(uuid).start();
        }
    }
}

/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.convo.quests.objectives;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.convo.quests.FabricQuestsEditorIntegerPrompt;
import me.pikamug.quests.convo.quests.FabricQuestsEditorStringPrompt;
import me.pikamug.quests.convo.quests.stages.FabricQuestStageMainPrompt;
import me.pikamug.quests.events.editor.quests.FabricQuestsEditorPostOpenNumericPromptEvent;
import me.pikamug.quests.events.editor.quests.FabricQuestsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.player.FabricQuestSender;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class FabricQuestBlocksPrompt extends FabricQuestsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final FabricQuestsPlugin plugin;
    private final int stageNum;
    private final String pref;

    public FabricQuestBlocksPrompt(final int stageNum, final @NonNull UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = FabricQuestsPlugin.getInstance();
        this.stageNum = stageNum;
        this.pref = "stage" + stageNum;
    }

    private final int size = 5;

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public String getTitle() {
        return FabricLang.get("stageEditorBlocks");
    }

    @Override
    public ChatFormatting getNumberColor(final int number) {
        switch (number) {
            case 1:
            case 2:
            case 3:
            case 4:
                return ChatFormatting.BLUE;
            case 5:
                return ChatFormatting.GREEN;
            default:
                return null;
        }
    }

    @Override
    public String getSelectionText(final int number) {
        switch(number) {
        case 1:
            return ChatFormatting.YELLOW + FabricLang.get("stageEditorBreakBlocks");
        case 2:
            return ChatFormatting.YELLOW + FabricLang.get("stageEditorDamageBlocks");
        case 3:
            return ChatFormatting.YELLOW + FabricLang.get("stageEditorPlaceBlocks");
        case 4:
            return ChatFormatting.YELLOW + FabricLang.get("stageEditorUseBlocks");
        case 5:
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
            if (SessionData.get(uuid, pref + Key.S_BREAK_NAMES) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_BREAK_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.BLUE)
                                .append(getPrettyItemName(names.get(i))).append(ChatFormatting.GRAY).append(" x ")
                                .append(ChatFormatting.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 2:
            if (SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.BLUE)
                                .append(getPrettyItemName(names.get(i))).append(ChatFormatting.GRAY).append(" x ")
                                .append(ChatFormatting.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 3:
            if (SessionData.get(uuid, pref + Key.S_PLACE_NAMES) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_PLACE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.BLUE)
                                .append(getPrettyItemName(names.get(i))).append(ChatFormatting.GRAY).append(" x ")
                                .append(ChatFormatting.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 4:
            if (SessionData.get(uuid, pref + Key.S_USE_NAMES) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_USE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_USE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.BLUE)
                                .append(getPrettyItemName(names.get(i))).append(ChatFormatting.GRAY).append(" x ")
                                .append(ChatFormatting.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 5:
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
        
        SessionData.set(uuid, pref, Boolean.TRUE);

        final StringBuilder text = new StringBuilder(ChatFormatting.AQUA + "- " + getTitle() + " -");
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
        switch(input.intValue()) {
        case 1:
            new FabricQuestBlocksBreakListPrompt(uuid).start();
            break;
        case 2:
            new FabricQuestBlocksDamageListPrompt(uuid).start();
            break;
        case 3:
            new FabricQuestBlocksPlaceListPrompt(uuid).start();
            break;
        case 4:
            new FabricQuestBlocksUseListPrompt(uuid).start();
            break;
        case 5:
            try {
                new FabricQuestStageMainPrompt(stageNum, uuid).start();
            } catch (final Exception e) {
                sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        ChatFormatting.RED + FabricLang.get("itemCreateCriticalError")));
                return;
            }
            break;
        default:
            new FabricQuestBlocksPrompt(stageNum, uuid).start();
            break;
        }
    }

    private static String getPrettyItemName(final String registryName) {
        if (registryName == null || registryName.isEmpty()) return "Unknown";
        final Identifier resLoc = Identifier.tryParse(registryName.toLowerCase());
        final net.minecraft.world.item.Item item = resLoc == null ? null : BuiltInRegistries.ITEM.getValue(resLoc);
        if (item == null || item == net.minecraft.world.item.Items.AIR) return registryName;
        final net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item);
        return stack.getHoverName().getString();
    }

    public class FabricQuestBlocksBreakListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestBlocksBreakListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("stageEditorBreakBlocks");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
                case 1:
                case 2:
                case 3:
                    return ChatFormatting.BLUE;
                case 4:
                    return ChatFormatting.RED;
                case 5:
                    return ChatFormatting.GREEN;
                default:
                    return null;
            }
        }

        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 5:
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
                if (SessionData.get(uuid, pref + Key.S_BREAK_NAMES) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<String> breakNames = (List<String>) SessionData.get(uuid, pref + Key.S_BREAK_NAMES);
                    if (breakNames != null) {
                        for (final String s : breakNames) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                    .append(getPrettyItemName(s));
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 2:
                if (SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Integer> breakAmounts
                            = (List<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS);
                    if (breakAmounts != null) {
                        for (final Integer i : breakAmounts) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(i);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 3:
                if (SessionData.get(uuid, pref + Key.S_BREAK_DURABILITY) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Short> breakDurability
                            = (List<Short>) SessionData.get(uuid, pref + Key.S_BREAK_DURABILITY);
                    if (breakDurability != null) {
                        for (final Short s : breakDurability) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 4:
            case 5:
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
            
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new FabricQuestBlockBreakNamesPrompt(uuid).start();
                break;
            case 2:
                new FabricQuestBlockBreakAmountsPrompt(uuid).start();
                break;
            case 3:
                new FabricQuestBlockBreakDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        ChatFormatting.YELLOW + FabricLang.get("stageEditorObjectiveCleared")));
                SessionData.set(uuid, pref + Key.S_BREAK_NAMES, null);
                SessionData.set(uuid, pref + Key.S_BREAK_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_BREAK_DURABILITY, null);
                new FabricQuestBlocksBreakListPrompt(uuid).start();
                break;
            case 5:
                final int one;
                final int two;
                final List<Integer> names = (List<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_NAMES);
                final List<Integer> amounts = (List<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS);
                if (names != null) {
                    one = names.size();
                } else {
                    one = 0;
                }
                if (amounts != null) {
                    two = amounts.size();
                } else {
                    two = 0;
                }
                if (one == two) {
                    final int missing;
                    LinkedList<Short> durability
                            = (LinkedList<Short>) SessionData.get(uuid, pref + Key.S_BREAK_DURABILITY);
                    if (durability != null) {
                        missing = one - durability.size();
                    } else {
                        missing = one;
                        durability = new LinkedList<>();
                    }
                    for (int i = 0; i < missing; i++) {
                        durability.add((short) 0);
                    }
                    SessionData.set(uuid, pref + Key.S_BREAK_DURABILITY, durability);
                    new FabricQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            ChatFormatting.RED + FabricLang.get("listsNotSameSize")));
                    new FabricQuestBlocksBreakListPrompt(uuid).start();
                }
                break;
            default:
                new FabricQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class FabricQuestBlockBreakNamesPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockBreakNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Identifier resLoc = Identifier.tryParse(s.toLowerCase());
                        final net.minecraft.world.level.block.Block block = resLoc == null ? null : BuiltInRegistries.BLOCK.getValue(resLoc);
                        if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
                            names.add(resLoc.toString());
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("stageEditorInvalidBlockName")
                                            .replace("<input>", s)));
                            new FabricQuestBlockBreakNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final Exception e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockBreakNamesPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_NAMES, names);

                LinkedList<Integer> amounts = new LinkedList<>();
                if (SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS) != null) {
                    amounts = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS);
                }
                for (int i = 0; i < names.size(); i++) {
                    if (amounts != null) {
                        if (i >= amounts.size()) {
                            amounts.add(1);
                        }
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_AMOUNTS, amounts);
            }
            new FabricQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockBreakAmountsPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockBreakAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockAmounts");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                            new FabricQuestBlockBreakAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockBreakAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_AMOUNTS, amounts);
            }
            new FabricQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockBreakDurabilityPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockBreakDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockDurability");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "0")));
                            new FabricQuestBlockBreakDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockBreakDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_DURABILITY, durability);
            }
            new FabricQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlocksDamageListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestBlocksDamageListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("stageEditorDamageBlocks");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
                case 1:
                case 2:
                case 3:
                    return ChatFormatting.BLUE;
                case 4:
                    return ChatFormatting.RED;
                case 5:
                    return ChatFormatting.GREEN;
                default:
                    return null;
            }
        }

        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 5:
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
                if (SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<String> damageNames = (List<String>) SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES);
                    if (damageNames != null) {
                        for (final String s : damageNames) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                    .append(getPrettyItemName(s));
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 2:
                if (SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Integer> damageAmounts
                            = (List<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS);
                    if (damageAmounts != null) {
                        for (final Integer i : damageAmounts) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(i);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 3:
                if (SessionData.get(uuid, pref + Key.S_DAMAGE_DURABILITY) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Short> damageDurability
                            = (List<Short>) SessionData.get(uuid, pref + Key.S_DAMAGE_DURABILITY);
                    if (damageDurability != null) {
                        for (final Short s : damageDurability) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 4:
            case 5:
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
            
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new FabricQuestBlockDamageNamesPrompt(uuid).start();
                break;
            case 2:
                new FabricQuestBlockDamageAmountsPrompt(uuid).start();
                break;
            case 3:
                new FabricQuestBlockDamageDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        ChatFormatting.YELLOW + FabricLang.get("stageEditorObjectiveCleared")));
                SessionData.set(uuid, pref + Key.S_DAMAGE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_DAMAGE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_DAMAGE_DURABILITY, null);
                new FabricQuestBlocksDamageListPrompt(uuid).start();
                break;
            case 5:
                final int one;
                final int two;
                final List<Integer> names = (List<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES);
                final List<Integer> amounts = (List<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS);
                if (names != null) {
                    one = names.size();
                } else {
                    one = 0;
                }
                if (amounts != null) {
                    two = amounts.size();
                } else {
                    two = 0;
                }
                if (one == two) {
                    final int missing;
                    LinkedList<Short> durability
                            = (LinkedList<Short>) SessionData.get(uuid, pref + Key.S_DAMAGE_DURABILITY);
                    if (durability != null) {
                        missing = one - durability.size();
                    } else {
                        missing = one;
                        durability = new LinkedList<>();
                    }
                    for (int i = 0; i < missing; i++) {
                        durability.add((short) 0);
                    }
                    SessionData.set(uuid, pref + Key.S_DAMAGE_DURABILITY, durability);
                    new FabricQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            ChatFormatting.RED + FabricLang.get("listsNotSameSize")));
                    new FabricQuestBlocksDamageListPrompt(uuid).start();
                }
                break;
            default:
                new FabricQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class FabricQuestBlockDamageNamesPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockDamageNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Identifier resLoc = Identifier.tryParse(s.toLowerCase());
                        final net.minecraft.world.level.block.Block block = resLoc == null ? null : BuiltInRegistries.BLOCK.getValue(resLoc);
                        if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
                            names.add(resLoc.toString());
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("stageEditorInvalidBlockName")
                                            .replace("<input>", s)));
                            new FabricQuestBlockDamageNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final Exception e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockDamageNamesPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_NAMES, names);

                LinkedList<Integer> amounts = new LinkedList<>();
                if (SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS) != null) {
                    amounts = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS);
                }
                for (int i = 0; i < names.size(); i++) {
                    if (amounts != null) {
                        if (i >= amounts.size()) {
                            amounts.add(1);
                        }
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockDamageAmountsPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockDamageAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockAmounts");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                            new FabricQuestBlockDamageAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockDamageAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockDamageDurabilityPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockDamageDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockDurability");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "0")));
                            new FabricQuestBlockDamageDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockDamageDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_DURABILITY, durability);
            }
            new FabricQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlocksPlaceListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestBlocksPlaceListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("stageEditorPlaceBlocks");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
                case 1:
                case 2:
                case 3:
                    return ChatFormatting.BLUE;
                case 4:
                    return ChatFormatting.RED;
                case 5:
                    return ChatFormatting.GREEN;
                default:
                    return null;
            }
        }

        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 5:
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
                if (SessionData.get(uuid, pref + Key.S_PLACE_NAMES) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<String> placeNames = (List<String>) SessionData.get(uuid, pref + Key.S_PLACE_NAMES);
                    if (placeNames != null) {
                        for (final String s : placeNames) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                    .append(getPrettyItemName(s));
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 2:
                if (SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Integer> placeAmounts
                            = (List<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS);
                    if (placeAmounts != null) {
                        for (final Integer i : placeAmounts) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(i);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 3:
                if (SessionData.get(uuid, pref + Key.S_PLACE_DURABILITY) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Short> placeDurability
                            = (List<Short>) SessionData.get(uuid, pref + Key.S_PLACE_DURABILITY);
                    if (placeDurability != null) {
                        for (final Short s : placeDurability) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 4:
            case 5:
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
            
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new FabricQuestBlockPlaceNamesPrompt(uuid).start();
                break;
            case 2:
                new FabricQuestBlockPlaceAmountsPrompt(uuid).start();
                break;
            case 3:
                new FabricQuestBlockPlaceDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        ChatFormatting.YELLOW + FabricLang.get("stageEditorObjectiveCleared")));
                SessionData.set(uuid, pref + Key.S_PLACE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_PLACE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_PLACE_DURABILITY, null);
                new FabricQuestBlocksPlaceListPrompt(uuid).start();
                break;
            case 5:
                final int one;
                final int two;
                final List<Integer> names = (List<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_NAMES);
                final List<Integer> amounts = (List<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS);
                if (names != null) {
                    one = names.size();
                } else {
                    one = 0;
                }
                if (amounts != null) {
                    two = amounts.size();
                } else {
                    two = 0;
                }
                if (one == two) {
                    final int missing;
                    LinkedList<Short> durability
                            = (LinkedList<Short>) SessionData.get(uuid, pref + Key.S_PLACE_DURABILITY);
                    if (durability != null) {
                        missing = one - durability.size();
                    } else {
                        missing = one;
                        durability = new LinkedList<>();
                    }
                    for (int i = 0; i < missing; i++) {
                        durability.add((short) 0);
                    }
                    SessionData.set(uuid, pref + Key.S_PLACE_DURABILITY, durability);
                    new FabricQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            ChatFormatting.RED + FabricLang.get("listsNotSameSize")));
                    new FabricQuestBlocksPlaceListPrompt(uuid).start();
                }
                break;
            default:
                new FabricQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class FabricQuestBlockPlaceNamesPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockPlaceNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Identifier resLoc = Identifier.tryParse(s.toLowerCase());
                        final net.minecraft.world.level.block.Block block = resLoc == null ? null : BuiltInRegistries.BLOCK.getValue(resLoc);
                        if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
                            names.add(resLoc.toString());
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("stageEditorInvalidBlockName")
                                            .replace("<input>", s)));
                            new FabricQuestBlockPlaceNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final Exception e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockPlaceNamesPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_NAMES, names);

                LinkedList<Integer> amounts = new LinkedList<>();
                if (SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS) != null) {
                    amounts = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS);
                }
                for (int i = 0; i < names.size(); i++) {
                    if (amounts != null) {
                        if (i >= amounts.size()) {
                            amounts.add(1);
                        }
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockPlaceAmountsPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockPlaceAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockAmounts");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                            new FabricQuestBlockPlaceAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockPlaceAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockPlaceDurabilityPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockPlaceDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockDurability");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "0")));
                            new FabricQuestBlockPlaceDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockPlaceDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_DURABILITY, durability);
            }
            new FabricQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlocksUseListPrompt extends FabricQuestsEditorIntegerPrompt {

        public FabricQuestBlocksUseListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("stageEditorUseBlocks");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
                case 1:
                case 2:
                case 3:
                    return ChatFormatting.BLUE;
                case 4:
                    return ChatFormatting.RED;
                case 5:
                    return ChatFormatting.GREEN;
                default:
                    return null;
            }
        }

        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatFormatting.RED + FabricLang.get("clear");
            case 5:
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
                if (SessionData.get(uuid, pref + Key.S_USE_NAMES) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<String> useNames = (List<String>) SessionData.get(uuid, pref + Key.S_USE_NAMES);
                    if (useNames != null) {
                        for (final String s : useNames) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA)
                                    .append(getPrettyItemName(s));
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 2:
                if (SessionData.get(uuid, pref + Key.S_USE_AMOUNTS) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Integer> useAmounts = (List<Integer>) SessionData.get(uuid, pref + Key.S_USE_AMOUNTS);
                    if (useAmounts != null) {
                        for (final Integer i : useAmounts) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(i);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 3:
                if (SessionData.get(uuid, pref + Key.S_USE_DURABILITY) != null) {
                    final StringBuilder text = new StringBuilder();
                    final List<Short> useDurability = (List<Short>) SessionData.get(uuid, pref + Key.S_USE_DURABILITY);
                    if (useDurability != null) {
                        for (final Short s : useDurability) {
                            text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                        }
                    }
                    return text.toString();
                } else {
                    return "";
                }
            case 4:
            case 5:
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
            
            final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatFormatting.BOLD).append(i)
                        .append(ChatFormatting.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new FabricQuestBlockUseNamesPrompt(uuid).start();
                break;
            case 2:
                new FabricQuestBlockUseAmountsPrompt(uuid).start();
                break;
            case 3:
                new FabricQuestBlockUseDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        ChatFormatting.YELLOW + FabricLang.get("stageEditorObjectiveCleared")));
                SessionData.set(uuid, pref + Key.S_USE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_USE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_USE_DURABILITY, null);
                new FabricQuestBlocksUseListPrompt(uuid).start();
                break;
            case 5:
                final int one;
                final int two;
                final List<Integer> names = (List<Integer>) SessionData.get(uuid, pref + Key.S_USE_NAMES);
                final List<Integer> amounts = (List<Integer>) SessionData.get(uuid, pref + Key.S_USE_AMOUNTS);
                if (names != null) {
                    one = names.size();
                } else {
                    one = 0;
                }
                if (amounts != null) {
                    two = amounts.size();
                } else {
                    two = 0;
                }
                if (one == two) {
                    final int missing;
                    LinkedList<Short> durability
                            = (LinkedList<Short>) SessionData.get(uuid, pref + Key.S_USE_DURABILITY);
                    if (durability != null) {
                        missing = one - durability.size();
                    } else {
                        missing = one;
                        durability = new LinkedList<>();
                    }
                    for (int i = 0; i < missing; i++) {
                        durability.add((short) 0);
                    }
                    SessionData.set(uuid, pref + Key.S_USE_DURABILITY, durability);
                    new FabricQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            ChatFormatting.RED + FabricLang.get("listsNotSameSize")));
                    new FabricQuestBlocksUseListPrompt(uuid).start();
                }
                break;
            default:
                new FabricQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class FabricQuestBlockUseNamesPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockUseNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricQuestsEditorPostOpenStringPromptEvent event
                    = new FabricQuestsEditorPostOpenStringPromptEvent(uuid, this);
            FabricQuestsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Identifier resLoc = Identifier.tryParse(s.toLowerCase());
                        final net.minecraft.world.level.block.Block block = resLoc == null ? null : BuiltInRegistries.BLOCK.getValue(resLoc);
                        if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
                            names.add(resLoc.toString());
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("stageEditorInvalidBlockName")
                                            .replace("<input>", s)));
                            new FabricQuestBlockUseNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final Exception e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockUseNamesPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_NAMES, names);

                LinkedList<Integer> amounts = new LinkedList<>();
                if (SessionData.get(uuid, pref + Key.S_USE_AMOUNTS) != null) {
                    amounts = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_USE_AMOUNTS);
                }
                for (int i = 0; i < names.size(); i++) {
                    if (amounts != null) {
                        if (i >= amounts.size()) {
                            amounts.add(1);
                        }
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksUseListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockUseAmountsPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockUseAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockAmounts");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                            new FabricQuestBlockUseAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockUseAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_AMOUNTS, amounts);
            }
            new FabricQuestBlocksUseListPrompt(uuid).start();
        }
    }

    public class FabricQuestBlockUseDurabilityPrompt extends FabricQuestsEditorStringPrompt {

        public FabricQuestBlockUseDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("stageEditorEnterBlockDurability");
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "0")));
                            new FabricQuestBlockUseDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                ChatFormatting.RED + FabricLang.get("stageEditorNotListOfNumbers")
                                        .replace("<data>", s)));
                        new FabricQuestBlockUseDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_DURABILITY, durability);
            }
            new FabricQuestBlocksUseListPrompt(uuid).start();
        }
    }
}

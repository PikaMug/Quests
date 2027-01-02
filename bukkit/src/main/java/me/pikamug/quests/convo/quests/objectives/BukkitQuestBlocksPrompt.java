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

import me.pikamug.quests.BukkitQuestsPlugin;
import me.pikamug.quests.convo.quests.BukkitQuestsEditorIntegerPrompt;
import me.pikamug.quests.convo.quests.BukkitQuestsEditorStringPrompt;
import me.pikamug.quests.convo.quests.stages.BukkitQuestStageMainPrompt;
import me.pikamug.quests.events.editor.quests.BukkitQuestsEditorPostOpenNumericPromptEvent;
import me.pikamug.quests.events.editor.quests.BukkitQuestsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.util.BukkitItemUtil;
import me.pikamug.quests.util.BukkitLang;
import me.pikamug.quests.util.BukkitMiscUtil;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class BukkitQuestBlocksPrompt extends BukkitQuestsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final BukkitQuestsPlugin plugin;
    private final int stageNum;
    private final String pref;

    public BukkitQuestBlocksPrompt(final int stageNum, final UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = BukkitQuestsPlugin.getInstance();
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
        return BukkitLang.get("stageEditorBlocks");
    }
    
    @Override
    public ChatColor getNumberColor(final int number) {
        switch (number) {
            case 1:
            case 2:
            case 3:
            case 4:
                return ChatColor.BLUE;
            case 5:
                return ChatColor.GREEN;
            default:
                return null;
        }
    }
    
    @Override
    public String getSelectionText(final int number) {
        switch(number) {
        case 1:
            return ChatColor.YELLOW + BukkitLang.get("stageEditorBreakBlocks");
        case 2:
            return ChatColor.YELLOW + BukkitLang.get("stageEditorDamageBlocks");
        case 3:
            return ChatColor.YELLOW + BukkitLang.get("stageEditorPlaceBlocks");
        case 4:
            return ChatColor.YELLOW + BukkitLang.get("stageEditorUseBlocks");
        case 5:
            return ChatColor.GREEN + BukkitLang.get("done");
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
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_BREAK_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_BREAK_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.BLUE)
                                .append(BukkitItemUtil.getPrettyItemName(names.get(i))).append(ChatColor.GRAY).append(" x ")
                                .append(ChatColor.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 2:
            if (SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_DAMAGE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_DAMAGE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.BLUE)
                                .append(BukkitItemUtil.getPrettyItemName(names.get(i))).append(ChatColor.GRAY).append(" x ")
                                .append(ChatColor.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 3:
            if (SessionData.get(uuid, pref + Key.S_PLACE_NAMES) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_PLACE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_PLACE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.BLUE)
                                .append(BukkitItemUtil.getPrettyItemName(names.get(i))).append(ChatColor.GRAY).append(" x ")
                                .append(ChatColor.DARK_AQUA).append(amounts.get(i));
                    }
                }
                return text.toString();
            }
        case 4:
            if (SessionData.get(uuid, pref + Key.S_USE_NAMES) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> names = (LinkedList<String>) SessionData.get(uuid, pref + Key.S_USE_NAMES);
                final LinkedList<Integer> amounts
                        = (LinkedList<Integer>) SessionData.get(uuid, pref + Key.S_USE_AMOUNTS);
                if (names != null && amounts != null) {
                    for (int i = 0; i < names.size(); i++) {
                        text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.BLUE)
                                .append(BukkitItemUtil.getPrettyItemName(names.get(i))).append(ChatColor.GRAY).append(" x ")
                                .append(ChatColor.DARK_AQUA).append(amounts.get(i));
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
        SessionData.set(uuid, pref, Boolean.TRUE);

        final BukkitQuestsEditorPostOpenNumericPromptEvent event
                = new BukkitQuestsEditorPostOpenNumericPromptEvent(uuid, this);
        plugin.getServer().getPluginManager().callEvent(event);

        final StringBuilder text = new StringBuilder(ChatColor.AQUA + "- " + getTitle() + " -");
        for (int i = 1; i <= size; i++) {
            text.append("\n").append(getNumberColor(i)).append(ChatColor.BOLD).append(i)
                    .append(ChatColor.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                    .append(getAdditionalText(i));
        }
        return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
    }

    @Override
    public void acceptInput(final Number input) {
        final CommandSender sender = BukkitMiscUtil.getSender(uuid);
        if (sender == null) {
            return;
        }
        switch(input.intValue()) {
        case 1:
            new BukkitQuestBlocksBreakListPrompt(uuid).start();
            break;
        case 2:
            new BukkitQuestBlocksDamageListPrompt(uuid).start();
            break;
        case 3:
            new BukkitQuestBlocksPlaceListPrompt(uuid).start();
            break;
        case 4:
            new BukkitQuestBlocksUseListPrompt(uuid).start();
            break;
        case 5:
            try {
                new BukkitQuestStageMainPrompt(stageNum, uuid).start();
            } catch (final Exception e) {
                sender.sendMessage(ChatColor.RED + BukkitLang.get("itemCreateCriticalError"));
                return;
            }
            break;
        default:
            new BukkitQuestBlocksPrompt(stageNum, uuid).start();
            break;
        }
    }
    
    public class BukkitQuestBlocksBreakListPrompt extends BukkitQuestsEditorIntegerPrompt {

        public BukkitQuestBlocksBreakListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("stageEditorBreakBlocks");
        }

        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
                case 1: 
                case 2:
                case 3:
                    return ChatColor.BLUE;
                case 4:
                    return ChatColor.RED;
                case 5:
                    return ChatColor.GREEN;
                default:
                    return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatColor.RED + BukkitLang.get("clear");
            case 5:
                return ChatColor.GREEN + BukkitLang.get("done");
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA)
                                    .append(BukkitItemUtil.getPrettyItemName(s));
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(i);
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(s);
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
            final BukkitQuestsEditorPostOpenNumericPromptEvent event
                    = new BukkitQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);

            final StringBuilder text = new StringBuilder(ChatColor.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatColor.BOLD).append(i)
                        .append(ChatColor.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new BukkitQuestBlockBreakNamesPrompt(uuid).start();
                break;
            case 2:
                new BukkitQuestBlockBreakAmountsPrompt(uuid).start();
                break;
            case 3:
                new BukkitQuestBlockBreakDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("stageEditorObjectiveCleared"));
                SessionData.set(uuid, pref + Key.S_BREAK_NAMES, null);
                SessionData.set(uuid, pref + Key.S_BREAK_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_BREAK_DURABILITY, null);
                new BukkitQuestBlocksBreakListPrompt(uuid).start();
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
                    new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("listsNotSameSize"));
                    new BukkitQuestBlocksBreakListPrompt(uuid).start();
                }
                break;
            default:
                new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class BukkitQuestBlockBreakNamesPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockBreakNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Material m = Material.matchMaterial(s);
                        if (m != null) {
                            if (m.isBlock()) {
                                names.add(m.name());
                            } else {
                                sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotSolid")
                                        .replace("<input>", s));
                                new BukkitQuestBlockBreakNamesPrompt(uuid).start();
                                return;
                            }
                        } else {
                            sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorInvalidBlockName")
                                    .replace("<input>", s));
                            new BukkitQuestBlockBreakNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockBreakNamesPrompt(uuid).start();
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
            new BukkitQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockBreakAmountsPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockBreakAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockAmounts");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                            new BukkitQuestBlockBreakAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockBreakAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_AMOUNTS, amounts);
            }
            new BukkitQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockBreakDurabilityPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockBreakDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockDurability");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "0"));
                            new BukkitQuestBlockBreakDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockBreakDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_BREAK_DURABILITY, durability);
            }
            new BukkitQuestBlocksBreakListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlocksDamageListPrompt extends BukkitQuestsEditorIntegerPrompt {
        
        public BukkitQuestBlocksDamageListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("stageEditorDamageBlocks");
        }

        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
                case 1: 
                case 2:
                case 3:
                    return ChatColor.BLUE;
                case 4:
                    return ChatColor.RED;
                case 5:
                    return ChatColor.GREEN;
                default:
                    return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatColor.RED + BukkitLang.get("clear");
            case 5:
                return ChatColor.GREEN + BukkitLang.get("done");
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA)
                                    .append(BukkitItemUtil.getPrettyItemName(s));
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(i);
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(s);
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
            final BukkitQuestsEditorPostOpenNumericPromptEvent event
                    = new BukkitQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);

            final StringBuilder text = new StringBuilder(ChatColor.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatColor.BOLD).append(i)
                        .append(ChatColor.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new BukkitQuestBlockDamageNamesPrompt(uuid).start();
                break;
            case 2:
                new BukkitQuestBlockDamageAmountsPrompt(uuid).start();
                break;
            case 3:
                new BukkitQuestBlockDamageDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("stageEditorObjectiveCleared"));
                SessionData.set(uuid, pref + Key.S_DAMAGE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_DAMAGE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_DAMAGE_DURABILITY, null);
                new BukkitQuestBlocksDamageListPrompt(uuid).start();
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
                    new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("listsNotSameSize"));
                    new BukkitQuestBlocksDamageListPrompt(uuid).start();
                }
                break;
            default:
                new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class BukkitQuestBlockDamageNamesPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockDamageNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Material m = Material.matchMaterial(s);
                        if (m != null) {
                            if (m.isBlock()) {
                                names.add(m.name());
                            } else {
                                sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotSolid")
                                        .replace("<input>", s));
                                new BukkitQuestBlockDamageNamesPrompt(uuid).start();
                                return;
                            }
                        } else {
                            sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorInvalidBlockName")
                                    .replace("<input>", s));
                            new BukkitQuestBlockDamageNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockDamageNamesPrompt(uuid).start();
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
            new BukkitQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockDamageAmountsPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockDamageAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockAmounts");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                            new BukkitQuestBlockDamageAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockDamageAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_AMOUNTS, amounts);
            }
            new BukkitQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockDamageDurabilityPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockDamageDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockDurability");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "0"));
                            new BukkitQuestBlockDamageDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockDamageDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_DAMAGE_DURABILITY, durability);
            }
            new BukkitQuestBlocksDamageListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlocksPlaceListPrompt extends BukkitQuestsEditorIntegerPrompt {

        public BukkitQuestBlocksPlaceListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("stageEditorPlaceBlocks");
        }

        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
                case 1: 
                case 2:
                case 3:
                    return ChatColor.BLUE;
                case 4:
                    return ChatColor.RED;
                case 5:
                    return ChatColor.GREEN;
                default:
                    return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatColor.RED + BukkitLang.get("clear");
            case 5:
                return ChatColor.GREEN + BukkitLang.get("done");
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
                    final List<String> placeNames  = (List<String>) SessionData.get(uuid, pref + Key.S_PLACE_NAMES);
                    if (placeNames != null) {
                        for (final String s : placeNames) {
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA)
                                    .append(BukkitItemUtil.getPrettyItemName(s));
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(i);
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(s);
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
            final BukkitQuestsEditorPostOpenNumericPromptEvent event
                    = new BukkitQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);

            final StringBuilder text = new StringBuilder(ChatColor.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatColor.BOLD).append(i)
                        .append(ChatColor.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new BukkitQuestBlockPlaceNamesPrompt(uuid).start();
                break;
            case 2:
                new BukkitQuestBlockPlaceAmountsPrompt(uuid).start();
                break;
            case 3:
                new BukkitQuestBlockPlaceDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("stageEditorObjectiveCleared"));
                SessionData.set(uuid, pref + Key.S_PLACE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_PLACE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_PLACE_DURABILITY, null);
                new BukkitQuestBlocksPlaceListPrompt(uuid).start();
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
                    new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("listsNotSameSize"));
                    new BukkitQuestBlocksPlaceListPrompt(uuid).start();
                }
                break;
            default:
                new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class BukkitQuestBlockPlaceNamesPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockPlaceNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Material m = Material.matchMaterial(s);
                        if (m != null) {
                            if (m.isBlock()) {
                                names.add(m.name());
                            } else {
                                sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotSolid")
                                        .replace("<input>", s));
                                new BukkitQuestBlockPlaceNamesPrompt(uuid).start();
                                return;
                            }
                        } else {
                            sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorInvalidBlockName")
                                    .replace("<input>", s));
                            new BukkitQuestBlockPlaceNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockPlaceNamesPrompt(uuid).start();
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
            new BukkitQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockPlaceAmountsPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockPlaceAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockAmounts");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                            new BukkitQuestBlockPlaceAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockPlaceAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_AMOUNTS, amounts);
            }
            new BukkitQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockPlaceDurabilityPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockPlaceDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockDurability");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "0"));
                            new BukkitQuestBlockPlaceDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockPlaceDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_PLACE_DURABILITY, durability);
            }
            new BukkitQuestBlocksPlaceListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlocksUseListPrompt extends BukkitQuestsEditorIntegerPrompt {

        public BukkitQuestBlocksUseListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 5;
        
        @Override
        public int getSize() {
            return size;
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("stageEditorUseBlocks");
        }

        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
                case 1: 
                case 2:
                case 3:
                    return ChatColor.BLUE;
                case 4:
                    return ChatColor.RED;
                case 5:
                    return ChatColor.GREEN;
                default:
                    return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch(number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockNames");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockAmounts");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("stageEditorSetBlockDurability");
            case 4:
                return ChatColor.RED + BukkitLang.get("clear");
            case 5:
                return ChatColor.GREEN + BukkitLang.get("done");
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA)
                                    .append(BukkitItemUtil.getPrettyItemName(s));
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(i);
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
                            text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(s);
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
            final BukkitQuestsEditorPostOpenNumericPromptEvent event
                    = new BukkitQuestsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);

            final StringBuilder text = new StringBuilder(ChatColor.GOLD + "- " + getTitle() + " -");
            for (int i = 1; i <= size; i++) {
                text.append("\n").append(getNumberColor(i)).append(ChatColor.BOLD).append(i)
                        .append(ChatColor.RESET).append(" - ").append(getSelectionText(i)).append(" ")
                        .append(getAdditionalText(i));
            }
            return sendClickableSelection(text.toString(), plugin.getQuester(uuid));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            switch(input.intValue()) {
            case 1:
                new BukkitQuestBlockUseNamesPrompt(uuid).start();
                break;
            case 2:
                new BukkitQuestBlockUseAmountsPrompt(uuid).start();
                break;
            case 3:
                new BukkitQuestBlockUseDurabilityPrompt(uuid).start();
                break;
            case 4:
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("stageEditorObjectiveCleared"));
                SessionData.set(uuid, pref + Key.S_USE_NAMES, null);
                SessionData.set(uuid, pref + Key.S_USE_AMOUNTS, null);
                SessionData.set(uuid, pref + Key.S_USE_DURABILITY, null);
                new BukkitQuestBlocksUseListPrompt(uuid).start();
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
                    new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("listsNotSameSize"));
                    new BukkitQuestBlocksUseListPrompt(uuid).start();
                }
                break;
            default:
                new BukkitQuestBlocksPrompt(stageNum, uuid).start();
                break;
            }
        }
    }

    public class BukkitQuestBlockUseNamesPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockUseNamesPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockNames");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<String> names = new LinkedList<>();
                for (final String s : args) {
                    try {
                        final Material m = Material.matchMaterial(s);
                        if (m != null) {
                            if (m.isBlock()) {
                                names.add(m.name());
                            } else {
                                sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotSolid")
                                        .replace("<input>", s));
                                new BukkitQuestBlockUseNamesPrompt(uuid).start();
                                return;
                            }
                        } else {
                            sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorInvalidBlockName")
                                    .replace("<input>", s));
                            new BukkitQuestBlockUseNamesPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockUseNamesPrompt(uuid).start();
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
            new BukkitQuestBlocksUseListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockUseAmountsPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockUseAmountsPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockAmounts");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Integer> amounts = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Integer.parseInt(s) > 0) {
                            amounts.add(Integer.parseInt(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                            new BukkitQuestBlockUseAmountsPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockUseAmountsPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_AMOUNTS, amounts);
            }
            new BukkitQuestBlocksUseListPrompt(uuid).start();
        }
    }

    public class BukkitQuestBlockUseDurabilityPrompt extends BukkitQuestsEditorStringPrompt {

        public BukkitQuestBlockUseDurabilityPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("stageEditorEnterBlockDurability");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitQuestsEditorPostOpenStringPromptEvent event
                    = new BukkitQuestsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final String[] args = input.split(" ");
                final LinkedList<Short> durability = new LinkedList<>();
                for (final String s : args) {
                    try {
                        if (Short.parseShort(s) >= 0) {
                            durability.add(Short.parseShort(s));
                        } else {
                            sender.sendMessage(ChatColor.RED 
                                    + BukkitLang.get("invalidMinimum").replace("<number>", "0"));
                            new BukkitQuestBlockUseDurabilityPrompt(uuid).start();
                            return;
                        }
                    } catch (final NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + BukkitLang.get("stageEditorNotListOfNumbers")
                                .replace("<data>", s));
                        new BukkitQuestBlockUseDurabilityPrompt(uuid).start();
                        return;
                    }
                }
                SessionData.set(uuid, pref + Key.S_USE_DURABILITY, durability);
            }
            new BukkitQuestBlocksUseListPrompt(uuid).start();
        }
    }
}

/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. 
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE 
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.convo.actions.tasks;

import me.pikamug.quests.BukkitQuestsPlugin;
import me.pikamug.quests.convo.actions.BukkitActionsEditorIntegerPrompt;
import me.pikamug.quests.convo.actions.BukkitActionsEditorStringPrompt;
import me.pikamug.quests.convo.actions.main.BukkitActionMainPrompt;
import me.pikamug.quests.events.editor.actions.BukkitActionsEditorPostOpenNumericPromptEvent;
import me.pikamug.quests.events.editor.actions.BukkitActionsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.util.BukkitConfigUtil;
import me.pikamug.quests.util.BukkitLang;
import me.pikamug.quests.util.BukkitMiscUtil;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BukkitActionWeatherPrompt extends BukkitActionsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final BukkitQuestsPlugin plugin;
    
    public BukkitActionWeatherPrompt(final @NotNull UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = BukkitQuestsPlugin.getInstance();
    }
    
    private final int size = 4;
    
    @Override
    public int getSize() {
        return size;
    }
    
    @Override
    public String getTitle() {
        return BukkitLang.get("eventEditorWeather");
    }
    
    @Override
    public ChatColor getNumberColor(final int number) {
        switch (number) {
        case 1:
        case 2:
        case 3:
            return ChatColor.BLUE;
        case 4:
            return ChatColor.GREEN;
        default:
            return null;
        }
    }
    
    @Override
    public String getSelectionText(final int number) {
        switch (number) {
        case 1:
            return ChatColor.YELLOW + BukkitLang.get("eventEditorSetStorm");
        case 2:
            return ChatColor.YELLOW + BukkitLang.get("eventEditorSetThunder");
        case 3:
            return ChatColor.YELLOW + BukkitLang.get("eventEditorSetLightning");
        case 4:
            return ChatColor.GREEN + BukkitLang.get("done");
        default:
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAdditionalText(final int number) {
        switch (number) {
        case 1:
            if (SessionData.get(uuid, Key.A_WORLD_STORM) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_STORM_DURATION);
                if (duration != null) {
                    return ChatColor.GRAY + "(" + ChatColor.AQUA + SessionData.get(uuid, Key.A_WORLD_STORM)
                            + ChatColor.GRAY + " -> " + ChatColor.DARK_AQUA + BukkitMiscUtil.getTime(duration * 1000L)
                            + ChatColor.GRAY + ")";
                }
                break;
            }
        case 2:
            if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION);
                if (duration != null) {
                    return ChatColor.GRAY + "(" + ChatColor.AQUA + SessionData.get(uuid, Key.A_WORLD_THUNDER)
                            + ChatColor.GRAY + " -> " + ChatColor.DARK_AQUA + BukkitMiscUtil.getTime(duration * 1000L)
                            + ChatColor.GRAY + ")";
                }
                break;
            }
        case 3:
            if (SessionData.get(uuid, Key.A_LIGHTNING) == null) {
                return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> locations = (LinkedList<String>) SessionData.get(uuid, Key.A_LIGHTNING);
                if (locations != null) {
                    for (final String loc : locations) {
                        text.append("\n").append(ChatColor.GRAY).append("     - ").append(ChatColor.AQUA).append(loc);
                    }
                }
                return text.toString();
            }
        case 4:
            return "";
        default:
            return null;
        }
        return "";
    }

    @Override
    public @NotNull String getPromptText() {
        final BukkitActionsEditorPostOpenNumericPromptEvent event
                = new BukkitActionsEditorPostOpenNumericPromptEvent(uuid, this);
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
    public void acceptInput(final Number input) {
        final CommandSender sender = BukkitMiscUtil.getSender(uuid);
        if (sender == null) {
            return;
        }
        switch (input.intValue()) {
        case 1:
            new BukkitActionStormPrompt(uuid).start();
            break;
        case 2:
            new BukkitActionThunderPrompt(uuid).start();
            break;
        case 3:
            if (sender instanceof Player) {
                final ConcurrentHashMap<UUID, Block> selectedLightningLocations
                        = plugin.getActionFactory().getSelectedLightningLocations();
                if (BukkitMiscUtil.getWorlds().isEmpty()) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("unknownError"));
                    new BukkitActionWeatherPrompt(uuid).start();
                    break;
                }
                selectedLightningLocations.put(uuid, Bukkit.getWorlds().get(0).getBlockAt(0,0,0));
                plugin.getActionFactory().setSelectedLightningLocations(selectedLightningLocations);
                new BukkitActionLightningPrompt(uuid).start();
            } else {
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("consoleError"));
                new BukkitActionWeatherPrompt(uuid).start();
            }
            break;
        case 4:
            new BukkitActionMainPrompt(uuid).start();
            break;
        default:
            new BukkitActionWeatherPrompt(uuid).start();
            break;
        }
    }
    
    public class BukkitActionStormPrompt extends BukkitActionsEditorIntegerPrompt {

        public BukkitActionStormPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        private final int size = 4;
        
        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return BukkitLang.get("eventEditorStormTitle");
        }
        
        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
            case 1:
            case 2:
                return ChatColor.BLUE;
            case 3:
                return ChatColor.RED;
            case 4:
                return ChatColor.GREEN;
            default:
                return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch (number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("eventEditorSetWorld");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("eventEditorSetDuration");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("clear");
            case 4:
                return ChatColor.GREEN + BukkitLang.get("done");
            default:
                return null;
            }
        }
        
        @Override
        public String getAdditionalText(final int number) {
            switch (number) {
            case 1:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) == null) {
                    return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
                } else {
                    return ChatColor.GRAY + "(" + ChatColor.AQUA + SessionData.get(uuid, Key.A_WORLD_STORM)
                            + ChatColor.GRAY + ")";
                }
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_STORM_DURATION) == null) {
                    return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
                } else {
                    final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_STORM_DURATION);
                    if (duration != null) {
                        return ChatColor.GRAY + "(" + ChatColor.AQUA + BukkitMiscUtil.getTime(duration * 1000L)
                                + ChatColor.GRAY + ")";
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
            final BukkitActionsEditorPostOpenNumericPromptEvent event
                    = new BukkitActionsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            final StringBuilder text = new StringBuilder(ChatColor.GOLD + getTitle());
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
            switch (input.intValue()) {
            case 1:
                new BukkitActionStormWorldPrompt(uuid).start();
                break;
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) == null) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorSetWorldFirst"));
                    new BukkitActionStormPrompt(uuid).start();
                } else {
                    new BukkitActionStormDurationPrompt(uuid).start();
                }
                break;
            case 3:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) != null
                        && SessionData.get(uuid, Key.A_WORLD_STORM_DURATION) == null) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorMustSetStormDuration"));
                    new BukkitActionStormPrompt(uuid).start();
                } else {
                    new BukkitActionMainPrompt(uuid).start();
                }
                break;
            case 4:
                new BukkitActionMainPrompt(uuid).start();
                break;
            default:
                new BukkitActionStormPrompt(uuid).start();
                break;
            }
        }
    }

    public class BukkitActionStormWorldPrompt extends BukkitActionsEditorStringPrompt {

        public BukkitActionStormWorldPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("eventEditorWorldsTitle");
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("eventEditorEnterStormWorld");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitActionsEditorPostOpenStringPromptEvent event
                    = new BukkitActionsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            final StringBuilder worlds = new StringBuilder(ChatColor.LIGHT_PURPLE + getTitle() + "\n");
            final List<World> worldArr = plugin.getServer().getWorlds();
            for (int i = 0; i < worldArr.size(); i++) {
                worlds.append(ChatColor.AQUA).append(worldArr.get(i).getName());
                if (i < (worldArr.size() - 1)) {
                    worlds.append(ChatColor.GRAY).append(", ");
                }
            }
            worlds.append("\n").append(ChatColor.YELLOW).append(getQueryText());
            return worlds.toString();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                if (plugin.getServer().getWorld(input) != null) {
                    SessionData.set(uuid, Key.A_WORLD_STORM, Objects.requireNonNull(plugin.getServer().getWorld(input))
                            .getName());
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorInvalidWorld")
                            .replace("<input>", input));
                    new BukkitActionStormWorldPrompt(uuid).start();
                    return;
                }
            }
            new BukkitActionStormPrompt(uuid).start();
        }
    }

    public class BukkitActionStormDurationPrompt extends BukkitActionsEditorStringPrompt {

        public BukkitActionStormDurationPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("eventEditorEnterDuration");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitActionsEditorPostOpenStringPromptEvent event
                    = new BukkitActionsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            try {
                final int i = Integer.parseInt(input);
                if (i < 1) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                    new BukkitActionStormDurationPrompt(uuid).start();
                    return;
                } else {
                    SessionData.set(uuid, Key.A_WORLD_STORM_DURATION, i);
                }
            } catch (final NumberFormatException e) {
                sender.sendMessage(ChatColor.RED 
                        + BukkitLang.get("reqNotANumber").replace("<input>", input));
            }
            new BukkitActionStormPrompt(uuid).start();
        }
    }

    public class BukkitActionThunderPrompt extends BukkitActionsEditorIntegerPrompt {

        public BukkitActionThunderPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        private final int size = 4;
        
        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return BukkitLang.get("eventEditorThunderTitle");
        }
        
        @Override
        public ChatColor getNumberColor(final int number) {
            switch (number) {
            case 1:
            case 2:
                return ChatColor.BLUE;
            case 3:
                return ChatColor.RED;
            case 4:
                return ChatColor.GREEN;
            default:
                return null;
            }
        }
        
        @Override
        public String getSelectionText(final int number) {
            switch (number) {
            case 1:
                return ChatColor.YELLOW + BukkitLang.get("eventEditorSetWorld");
            case 2:
                return ChatColor.YELLOW + BukkitLang.get("eventEditorSetDuration");
            case 3:
                return ChatColor.YELLOW + BukkitLang.get("clear");
            case 4:
                return ChatColor.GREEN + BukkitLang.get("done");
            default:
                return null;
            }
        }
        
        @Override
        public String getAdditionalText(final int number) {
            switch (number) {
            case 1:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                    return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
                } else {
                    return ChatColor.GRAY + "(" + ChatColor.AQUA + SessionData.get(uuid, Key.A_WORLD_THUNDER)
                            + ChatColor.GRAY + ")";
                }
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION) == null) {
                    return ChatColor.GRAY + "(" + BukkitLang.get("noneSet") + ")";
                } else {
                    final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION);
                    if (duration != null) {
                        return ChatColor.GRAY + "(" + ChatColor.AQUA + BukkitMiscUtil.getTime(duration * 1000L)
                                + ChatColor.GRAY + ")";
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
            final BukkitActionsEditorPostOpenNumericPromptEvent event
                    = new BukkitActionsEditorPostOpenNumericPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            final StringBuilder text = new StringBuilder(ChatColor.GOLD + getTitle());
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
            switch (input.intValue()) {
            case 1:
                new BukkitActionThunderWorldPrompt(uuid).start();
                break;
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorSetWorldFirst"));
                    new BukkitActionThunderPrompt(uuid).start();
                } else {
                    new BukkitActionThunderDurationPrompt(uuid).start();
                }
                break;
            case 3:
                sender.sendMessage(ChatColor.YELLOW + BukkitLang.get("eventEditorThunderCleared"));
                SessionData.set(uuid, Key.A_WORLD_THUNDER, null);
                SessionData.set(uuid, Key.A_WORLD_THUNDER_DURATION, null);
                new BukkitActionThunderPrompt(uuid).start();
                break;
            case 4:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) != null
                        && SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION) == null) {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorMustSetThunderDuration"));
                    new BukkitActionThunderPrompt(uuid).start();
                } else {
                    new BukkitActionMainPrompt(uuid).start();
                }
                break;
            default:
                new BukkitActionThunderPrompt(uuid).start();
                break;
            }
        }
    }

    public class BukkitActionThunderWorldPrompt extends BukkitActionsEditorStringPrompt {

        public BukkitActionThunderWorldPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return BukkitLang.get("eventEditorWorldsTitle");
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("eventEditorEnterThunderWorld");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitActionsEditorPostOpenStringPromptEvent event
                    = new BukkitActionsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);

            final StringBuilder worlds = new StringBuilder(ChatColor.LIGHT_PURPLE + getTitle() + "\n");
            final List<World> worldArr = plugin.getServer().getWorlds();
            for (int i = 0; i < worldArr.size(); i++) {
                worlds.append(ChatColor.AQUA).append(worldArr.get(i).getName());
                if (i < (worldArr.size() - 1)) {
                    worlds.append(ChatColor.GRAY).append(", ");
                }
            }
            worlds.append("\n").append(ChatColor.YELLOW).append(getQueryText());
            return worlds.toString();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            if (!input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                if (plugin.getServer().getWorld(input) != null) {
                    SessionData.set(uuid, Key.A_WORLD_THUNDER, Objects.requireNonNull(plugin.getServer()
                            .getWorld(input)).getName());
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorInvalidWorld")
                            .replace("<input>", input));
                    new BukkitActionThunderWorldPrompt(uuid).start();
                    return;
                }
            }
            new BukkitActionThunderPrompt(uuid).start();
        }
    }

    public class BukkitActionThunderDurationPrompt extends BukkitActionsEditorStringPrompt {

        public BukkitActionThunderDurationPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("eventEditorEnterDuration");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitActionsEditorPostOpenStringPromptEvent event
                    = new BukkitActionsEditorPostOpenStringPromptEvent(uuid, this);
            plugin.getServer().getPluginManager().callEvent(event);
            
            return ChatColor.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            final CommandSender sender = BukkitMiscUtil.getSender(uuid);
            if (sender == null) {
                return;
            }
            try {
                final int i = Integer.parseInt(input);
                if (i < 1) {
                    sender.sendMessage(ChatColor.RED 
                            + BukkitLang.get("invalidMinimum").replace("<number>", "1"));
                    new BukkitActionThunderDurationPrompt(uuid).start();
                    return;
                } else {
                    SessionData.set(uuid, Key.A_WORLD_THUNDER_DURATION, i);
                }
            } catch (final NumberFormatException e) {
                sender.sendMessage(ChatColor.RED 
                        + BukkitLang.get("reqNotANumber").replace("<input>", input));
            }
            new BukkitActionThunderPrompt(uuid).start();
        }
    }
    
    public class BukkitActionLightningPrompt extends BukkitActionsEditorStringPrompt {

        public BukkitActionLightningPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }
        
        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return BukkitLang.get("eventEditorLightningPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final BukkitActionsEditorPostOpenStringPromptEvent event
                    = new BukkitActionsEditorPostOpenStringPromptEvent(uuid, this);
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
            if (sender == null) {
                return;
            }
            if (input.equalsIgnoreCase(BukkitLang.get("cmdAdd"))) {
                final ConcurrentHashMap<UUID, Block> selectedLightningLocations
                        = plugin.getActionFactory().getSelectedLightningLocations();
                final Block block = selectedLightningLocations.get(uuid);
                if (block != null) {
                    final Location loc = block.getLocation();
                    final LinkedList<String> locations;
                    if (SessionData.get(uuid, Key.A_LIGHTNING) != null) {
                        locations = (LinkedList<String>) SessionData.get(uuid, Key.A_LIGHTNING);
                    } else {
                        locations = new LinkedList<>();
                    }
                    if (locations != null) {
                        locations.add(BukkitConfigUtil.getLocationInfo(loc));
                    }
                    SessionData.set(uuid, Key.A_LIGHTNING, locations);
                    selectedLightningLocations.remove(uuid);
                    plugin.getActionFactory().setSelectedLightningLocations(selectedLightningLocations);
                } else {
                    sender.sendMessage(ChatColor.RED + BukkitLang.get("eventEditorSelectBlockFirst"));
                    new BukkitActionLightningPrompt(uuid).start();
                    return;
                }
                new BukkitActionMainPrompt(uuid).start();
            } else if (input.equalsIgnoreCase(BukkitLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.A_LIGHTNING, null);
                final ConcurrentHashMap<UUID, Block> selectedLightningLocations
                        = plugin.getActionFactory().getSelectedLightningLocations();
                selectedLightningLocations.remove(uuid);
                plugin.getActionFactory().setSelectedLightningLocations(selectedLightningLocations);
                new BukkitActionMainPrompt(uuid).start();
            } else if (input.equalsIgnoreCase(BukkitLang.get("cmdCancel"))) {
                final ConcurrentHashMap<UUID, Block> selectedLightningLocations
                        = plugin.getActionFactory().getSelectedLightningLocations();
                selectedLightningLocations.remove(uuid);
                plugin.getActionFactory().setSelectedLightningLocations(selectedLightningLocations);
                new BukkitActionMainPrompt(uuid).start();
            } else {
                new BukkitActionLightningPrompt(uuid).start();
            }
        }
    }
}

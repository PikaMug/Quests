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

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.convo.actions.FabricActionsEditorIntegerPrompt;
import me.pikamug.quests.convo.actions.FabricActionsEditorStringPrompt;
import me.pikamug.quests.convo.actions.main.FabricActionMainPrompt;
import me.pikamug.quests.util.FabricConfigUtil;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.player.FabricQuestSender;
import me.pikamug.quests.util.FabricMiscUtil;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.UUID;
import me.pikamug.quests.events.editor.actions.FabricActionsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.events.editor.actions.FabricActionsEditorPostOpenNumericPromptEvent;

public class FabricActionWeatherPrompt extends FabricActionsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final FabricQuestsPlugin plugin;

    public FabricActionWeatherPrompt(final @NotNull UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = FabricQuestsPlugin.getInstance();
    }

    private final int size = 4;

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public String getTitle() {
        return FabricLang.get("eventEditorWeather");
    }

    @Override
    public ChatFormatting getNumberColor(final int number) {
        switch (number) {
        case 1:
        case 2:
        case 3:
            return ChatFormatting.BLUE;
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
            return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetStorm");
        case 2:
            return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetThunder");
        case 3:
            return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetLightning");
        case 4:
            return ChatFormatting.GREEN + FabricLang.get("done");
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
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_STORM_DURATION);
                if (duration != null) {
                    return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.A_WORLD_STORM)
                            + ChatFormatting.GRAY + " -> " + ChatFormatting.DARK_AQUA + FabricMiscUtil.formatTime(duration * 1000L)
                            + ChatFormatting.GRAY + ")";
                }
                break;
            }
        case 2:
            if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION);
                if (duration != null) {
                    return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.A_WORLD_THUNDER)
                            + ChatFormatting.GRAY + " -> " + ChatFormatting.DARK_AQUA + FabricMiscUtil.formatTime(duration * 1000L)
                            + ChatFormatting.GRAY + ")";
                }
                break;
            }
        case 3:
            if (SessionData.get(uuid, Key.A_LIGHTNING) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> locations = (LinkedList<String>) SessionData.get(uuid, Key.A_LIGHTNING);
                if (locations != null) {
                    for (final String loc : locations) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(loc);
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
        final FabricActionsEditorPostOpenNumericPromptEvent event
                = new FabricActionsEditorPostOpenNumericPromptEvent(uuid, this);
        FabricActionsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
        
        final StringBuilder text = new StringBuilder(ChatFormatting.GOLD + "- " + getTitle() + " -");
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
            new FabricActionStormPrompt(uuid).start();
            break;
        case 2:
            new FabricActionThunderPrompt(uuid).start();
            break;
        case 3:
            final MinecraftServer server = plugin.getServer();
            if (server != null && sender != null && sender.isPlayer()) {
                final ServerPlayer player = sender.getPlayer();
                final ServerLevel overworld = server.overworld();
                plugin.getActionFactory().getSelectedLightningLocations()
                        .put(uuid, new FabricLocation(player.level(), BlockPos.ZERO));
                new FabricActionLightningPrompt(uuid).start();
            } else {
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("consoleError")));
                new FabricActionWeatherPrompt(uuid).start();
            }
            break;
        case 4:
            new FabricActionMainPrompt(uuid).start();
            break;
        default:
            new FabricActionWeatherPrompt(uuid).start();
            break;
        }
    }

    public class FabricActionStormPrompt extends FabricActionsEditorIntegerPrompt {

        public FabricActionStormPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 4;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorStormTitle");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
            case 1:
            case 2:
                return ChatFormatting.BLUE;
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
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetWorld");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetDuration");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("clear");
            case 4:
                return ChatFormatting.GREEN + FabricLang.get("done");
            default:
                return null;
            }
        }

        @Override
        public String getAdditionalText(final int number) {
            switch (number) {
            case 1:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.A_WORLD_STORM)
                            + ChatFormatting.GRAY + ")";
                }
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_STORM_DURATION) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_STORM_DURATION);
                    if (duration != null) {
                        return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + FabricMiscUtil.formatTime(duration * 1000L)
                                + ChatFormatting.GRAY + ")";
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
            final FabricActionsEditorPostOpenNumericPromptEvent event
                    = new FabricActionsEditorPostOpenNumericPromptEvent(uuid, this);
            FabricActionsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
            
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
                new FabricActionStormWorldPrompt(uuid).start();
                break;
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorSetWorldFirst")));
                    new FabricActionStormPrompt(uuid).start();
                } else {
                    new FabricActionStormDurationPrompt(uuid).start();
                }
                break;
            case 3:
                if (SessionData.get(uuid, Key.A_WORLD_STORM) != null
                        && SessionData.get(uuid, Key.A_WORLD_STORM_DURATION) == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorMustSetStormDuration")));
                    new FabricActionStormPrompt(uuid).start();
                } else {
                    new FabricActionMainPrompt(uuid).start();
                }
                break;
            case 4:
                new FabricActionMainPrompt(uuid).start();
                break;
            default:
                new FabricActionStormPrompt(uuid).start();
                break;
            }
        }
    }

    public class FabricActionStormWorldPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionStormWorldPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorWorldsTitle");
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorEnterStormWorld");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            final StringBuilder worlds = new StringBuilder(ChatFormatting.LIGHT_PURPLE + getTitle() + "\n");
            final MinecraftServer server = plugin.getServer();
            if (server != null) {
                int total = 0;
                for (final ServerLevel level : server.getAllLevels()) {
                    total++;
                }
                int idx = 0;
                for (final ServerLevel level : server.getAllLevels()) {
                    final String name = level.dimension().identifier().toString();
                    worlds.append(ChatFormatting.AQUA).append(name);
                    if (idx < (total - 1)) {
                        worlds.append(ChatFormatting.GRAY).append(", ");
                    }
                    idx++;
                }
            }
            worlds.append("\n").append(ChatFormatting.YELLOW).append(getQueryText());
            return worlds.toString();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final MinecraftServer server = plugin.getServer();
                if (server != null) {
                    for (final ServerLevel level : server.getAllLevels()) {
                        if (level.dimension().identifier().toString().equalsIgnoreCase(input)
                                || level.dimension().identifier().getPath().equalsIgnoreCase(input)) {
                            SessionData.set(uuid, Key.A_WORLD_STORM, level.dimension().identifier().toString());
                            new FabricActionStormPrompt(uuid).start();
                            return;
                        }
                    }
                }
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorInvalidWorld")
                        .replace("<input>", input)));
                new FabricActionStormWorldPrompt(uuid).start();
                return;
            }
            new FabricActionStormPrompt(uuid).start();
        }
    }

    public class FabricActionStormDurationPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionStormDurationPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorEnterDuration");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            try {
                final int i = Integer.parseInt(input);
                if (i < 1) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                    new FabricActionStormDurationPrompt(uuid).start();
                    return;
                } else {
                    SessionData.set(uuid, Key.A_WORLD_STORM_DURATION, i);
                }
            } catch (final NumberFormatException e) {
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED
                        + FabricLang.get("reqNotANumber").replace("<input>", input)));
            }
            new FabricActionStormPrompt(uuid).start();
        }
    }

    public class FabricActionThunderPrompt extends FabricActionsEditorIntegerPrompt {

        public FabricActionThunderPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 4;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorThunderTitle");
        }

        @Override
        public ChatFormatting getNumberColor(final int number) {
            switch (number) {
            case 1:
            case 2:
                return ChatFormatting.BLUE;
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
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetWorld");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetDuration");
            case 3:
                return ChatFormatting.YELLOW + FabricLang.get("clear");
            case 4:
                return ChatFormatting.GREEN + FabricLang.get("done");
            default:
                return null;
            }
        }

        @Override
        public String getAdditionalText(final int number) {
            switch (number) {
            case 1:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + SessionData.get(uuid, Key.A_WORLD_THUNDER)
                            + ChatFormatting.GRAY + ")";
                }
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final Integer duration = (Integer) SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION);
                    if (duration != null) {
                        return ChatFormatting.GRAY + "(" + ChatFormatting.AQUA + FabricMiscUtil.formatTime(duration * 1000L)
                                + ChatFormatting.GRAY + ")";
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
            final FabricActionsEditorPostOpenNumericPromptEvent event
                    = new FabricActionsEditorPostOpenNumericPromptEvent(uuid, this);
            FabricActionsEditorPostOpenNumericPromptEvent.EVENT.invoker().onEvent(event);
            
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
                new FabricActionThunderWorldPrompt(uuid).start();
                break;
            case 2:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorSetWorldFirst")));
                    new FabricActionThunderPrompt(uuid).start();
                } else {
                    new FabricActionThunderDurationPrompt(uuid).start();
                }
                break;
            case 3:
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("eventEditorThunderCleared")));
                SessionData.set(uuid, Key.A_WORLD_THUNDER, null);
                SessionData.set(uuid, Key.A_WORLD_THUNDER_DURATION, null);
                new FabricActionThunderPrompt(uuid).start();
                break;
            case 4:
                if (SessionData.get(uuid, Key.A_WORLD_THUNDER) != null
                        && SessionData.get(uuid, Key.A_WORLD_THUNDER_DURATION) == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorMustSetThunderDuration")));
                    new FabricActionThunderPrompt(uuid).start();
                } else {
                    new FabricActionMainPrompt(uuid).start();
                }
                break;
            default:
                new FabricActionThunderPrompt(uuid).start();
                break;
            }
        }
    }

    public class FabricActionThunderWorldPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionThunderWorldPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorWorldsTitle");
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorEnterThunderWorld");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            final StringBuilder worlds = new StringBuilder(ChatFormatting.LIGHT_PURPLE + getTitle() + "\n");
            final MinecraftServer server = plugin.getServer();
            if (server != null) {
                int total = 0;
                for (final ServerLevel level : server.getAllLevels()) {
                    total++;
                }
                int idx = 0;
                for (final ServerLevel level : server.getAllLevels()) {
                    final String name = level.dimension().identifier().toString();
                    worlds.append(ChatFormatting.AQUA).append(name);
                    if (idx < (total - 1)) {
                        worlds.append(ChatFormatting.GRAY).append(", ");
                    }
                    idx++;
                }
            }
            worlds.append("\n").append(ChatFormatting.YELLOW).append(getQueryText());
            return worlds.toString();
        }

        @Override
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final MinecraftServer server = plugin.getServer();
                if (server != null) {
                    for (final ServerLevel level : server.getAllLevels()) {
                        if (level.dimension().identifier().toString().equalsIgnoreCase(input)
                                || level.dimension().identifier().getPath().equalsIgnoreCase(input)) {
                            SessionData.set(uuid, Key.A_WORLD_THUNDER, level.dimension().identifier().toString());
                            new FabricActionThunderPrompt(uuid).start();
                            return;
                        }
                    }
                }
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorInvalidWorld")
                        .replace("<input>", input)));
                new FabricActionThunderWorldPrompt(uuid).start();
                return;
            }
            new FabricActionThunderPrompt(uuid).start();
        }
    }

    public class FabricActionThunderDurationPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionThunderDurationPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorEnterDuration");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        public void acceptInput(final String input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            try {
                final int i = Integer.parseInt(input);
                if (i < 1) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED
                            + FabricLang.get("invalidMinimum").replace("<number>", "1")));
                    new FabricActionThunderDurationPrompt(uuid).start();
                    return;
                } else {
                    SessionData.set(uuid, Key.A_WORLD_THUNDER_DURATION, i);
                }
            } catch (final NumberFormatException e) {
                sender.sendSystemMessage(Component.literal(ChatFormatting.RED
                        + FabricLang.get("reqNotANumber").replace("<input>", input)));
            }
            new FabricActionThunderPrompt(uuid).start();
        }
    }

    public class FabricActionLightningPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionLightningPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorLightningPrompt");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            return ChatFormatting.YELLOW + getQueryText();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void acceptInput(final String input) {
            if (input == null) {
                return;
            }
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            if (input.equalsIgnoreCase(FabricLang.get("cmdAdd"))) {
                final FabricLocation loc = plugin.getActionFactory().getSelectedLightningLocations().get(uuid);
                if (loc != null && loc.getLevel() != null) {
                    final String locStr = FabricConfigUtil.getLocationInfo(loc);
                    final LinkedList<String> locations;
                    if (SessionData.get(uuid, Key.A_LIGHTNING) != null) {
                        locations = (LinkedList<String>) SessionData.get(uuid, Key.A_LIGHTNING);
                    } else {
                        locations = new LinkedList<>();
                    }
                    if (locations != null) {
                        locations.add(locStr);
                    }
                    SessionData.set(uuid, Key.A_LIGHTNING, locations);
                    plugin.getActionFactory().getSelectedLightningLocations().remove(uuid);
                } else {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorSelectBlockFirst")));
                    new FabricActionLightningPrompt(uuid).start();
                    return;
                }
                new FabricActionMainPrompt(uuid).start();
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.A_LIGHTNING, null);
                plugin.getActionFactory().getSelectedLightningLocations().remove(uuid);
                new FabricActionMainPrompt(uuid).start();
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                plugin.getActionFactory().getSelectedLightningLocations().remove(uuid);
                new FabricActionMainPrompt(uuid).start();
            } else {
                new FabricActionLightningPrompt(uuid).start();
            }
        }
    }
}

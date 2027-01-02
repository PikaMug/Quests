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
import me.pikamug.quests.events.editor.actions.FabricActionsEditorPostOpenNumericPromptEvent;
import me.pikamug.quests.events.editor.actions.FabricActionsEditorPostOpenStringPromptEvent;
import me.pikamug.quests.util.FabricConfigUtil;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.FabricLocation;
import me.pikamug.quests.player.FabricQuestSender;
import me.pikamug.quests.util.Key;
import me.pikamug.quests.util.SessionData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class FabricActionEffectPrompt extends FabricActionsEditorIntegerPrompt {

    private final @NotNull UUID uuid;
    private final FabricQuestsPlugin plugin;

    public FabricActionEffectPrompt(final @NotNull UUID uuid) {
        super(uuid);
        this.uuid = uuid;
        this.plugin = FabricQuestsPlugin.getInstance();
    }

    private final int size = 3;

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public String getTitle() {
        return FabricLang.get("eventEditorEffect");
    }

    @Override
    public ChatFormatting getNumberColor(final int number) {
        switch (number) {
        case 1:
        case 2:
            return ChatFormatting.BLUE;
        case 3:
            return ChatFormatting.GREEN;
        default:
            return null;
        }
    }

    @Override
    public String getSelectionText(final int number) {
        switch (number) {
        case 1:
            return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetEffects");
        case 2:
            return ChatFormatting.YELLOW + FabricLang.get("eventEditorSetExplosions");
        case 3:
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
            if (SessionData.get(uuid, Key.A_EFFECTS) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> effects = (LinkedList<String>) SessionData.get(uuid, Key.A_EFFECTS);
                final LinkedList<String> locations
                        = (LinkedList<String>) SessionData.get(uuid, Key.A_EFFECTS_LOCATIONS);
                if (effects != null && locations != null) {
                    for (final String effect : effects) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(effect)
                                .append(ChatFormatting.GRAY).append(" at ").append(ChatFormatting.DARK_AQUA)
                                .append(locations.get(effects.indexOf(effect)));
                    }
                }
                return text.toString();
            }
        case 2:
            if (SessionData.get(uuid, Key.A_EXPLOSIONS) == null) {
                return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
            } else {
                final StringBuilder text = new StringBuilder();
                final LinkedList<String> locations = (LinkedList<String>) SessionData.get(uuid, Key.A_EXPLOSIONS);
                if (locations != null) {
                    for (final String loc : locations) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(loc);
                    }
                }
                return text.toString();
            }
        case 3:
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
            new FabricActionEffectSoundListPrompt(uuid).start();
            break;
        case 2:
            if (sender != null && sender.isPlayer()) {
                final MinecraftServer server = plugin.getServer();
                if (server == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("unknownError")));
                    new FabricActionEffectPrompt(uuid).start();
                    break;
                }
                plugin.getActionFactory().getSelectedExplosionLocations()
                        .put(uuid, new FabricLocation(sender.level(), BlockPos.ZERO));
                new FabricActionEffectExplosionPrompt(uuid).start();
            } else {
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("consoleError")));
                new FabricActionEffectPrompt(uuid).start();
            }
            break;
        case 3:
            new FabricActionMainPrompt(uuid).start();
            break;
        default:
            new FabricActionEffectPrompt(uuid).start();
            break;
        }
    }

    private static SoundEvent resolveEffect(final String input) {
        final String name = input.trim().toLowerCase();
        if (name.isEmpty()) {
            return null;
        }
        final Identifier id = name.contains(":") ? Identifier.tryParse(name)
                : Identifier.tryBuild("minecraft", name);
        if (id == null) {
            return null;
        }
        return BuiltInRegistries.SOUND_EVENT.getValue(id);
    }

    private static String effectId(final SoundEvent effect, final String fallback) {
        final Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(effect);
        return id != null ? id.toString() : fallback;
    }

    public class FabricActionEffectSoundListPrompt extends FabricActionsEditorIntegerPrompt {

        public FabricActionEffectSoundListPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        private final int size = 4;

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorEffectsTitle");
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
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorAddEffect");
            case 2:
                return ChatFormatting.YELLOW + FabricLang.get("eventEditorAddEffectLocation");
            case 3:
                return ChatFormatting.RED + FabricLang.get("clear");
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
                if (SessionData.get(uuid, Key.A_EFFECTS) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final StringBuilder text = new StringBuilder();
                    for (final String s : (List<String>) Objects.requireNonNull(SessionData.get(uuid, Key.A_EFFECTS))) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                    }
                    return text.toString();
                }
            case 2:
                if (SessionData.get(uuid, Key.A_EFFECTS_LOCATIONS) == null) {
                    return ChatFormatting.GRAY + "(" + FabricLang.get("noneSet") + ")";
                } else {
                    final StringBuilder text = new StringBuilder();
                    for (final String s : (List<String>) Objects.requireNonNull(SessionData
                            .get(uuid, Key.A_EFFECTS_LOCATIONS))) {
                        text.append("\n").append(ChatFormatting.GRAY).append("     - ").append(ChatFormatting.AQUA).append(s);
                    }
                    return text.toString();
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
        @SuppressWarnings("unchecked")
        public void acceptInput(final Number input) {
            final FabricQuestSender sender = FabricQuestSender.get(uuid, plugin);
            if (sender == null) {
                return;
            }
            switch (input.intValue()) {
            case 1:
                new FabricActionEffectSoundPrompt(uuid).start();
                break;
            case 2:
                if (SessionData.get(uuid, Key.A_EFFECTS) == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorMustAddEffects")));
                    new FabricActionEffectSoundListPrompt(uuid).start();
                } else {
                    if (sender != null && sender.isPlayer()) {
                        final MinecraftServer server = plugin.getServer();
                        if (server == null) {
                            sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("unknownError")));
                            new FabricActionEffectSoundListPrompt(uuid).start();
                            break;
                        }
                        plugin.getActionFactory().getSelectedEffectLocations()
                                .put(uuid, new FabricLocation(sender.level(), BlockPos.ZERO));
                        new FabricActionEffectSoundLocationPrompt(uuid).start();
                    } else {
                        sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("consoleError")));
                        new FabricActionEffectSoundListPrompt(uuid).start();
                    }
                }
                break;
            case 3:
                sender.sendSystemMessage(Component.literal(ChatFormatting.YELLOW + FabricLang.get("eventEditorEffectsCleared")));
                SessionData.set(uuid, Key.A_EFFECTS, null);
                SessionData.set(uuid, Key.A_EFFECTS_LOCATIONS, null);
                new FabricActionEffectSoundListPrompt(uuid).start();
                break;
            case 4:
                final int one;
                final int two;
                final List<String> effects = (List<String>) SessionData.get(uuid, Key.A_EFFECTS);
                final List<String> locations = (List<String>) SessionData.get(uuid, Key.A_EFFECTS_LOCATIONS);
                if (effects != null) {
                    one = effects.size();
                } else {
                    one = 0;
                }
                if (locations != null) {
                    two = locations.size();
                } else {
                    two = 0;
                }
                if (one == two) {
                    new FabricActionMainPrompt(uuid).start();
                } else {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("listsNotSameSize")));
                    new FabricActionEffectSoundListPrompt(uuid).start();
                }
                break;
            default:
                new FabricActionEffectSoundListPrompt(uuid).start();
                break;
            }
        }
    }

    public class FabricActionEffectSoundPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionEffectSoundPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return FabricLang.get("eventEditorEffectsTitle");
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("effEnterName");
        }

        @Override
        public @NotNull String getPromptText() {
            final FabricActionsEditorPostOpenStringPromptEvent event
                    = new FabricActionsEditorPostOpenStringPromptEvent(uuid, this);
            FabricActionsEditorPostOpenStringPromptEvent.EVENT.invoker().onEvent(event);
            
            final StringBuilder effects = new StringBuilder(ChatFormatting.LIGHT_PURPLE + getTitle() + "\n");
            final LinkedList<String> soundNames = new LinkedList<>();
            BuiltInRegistries.SOUND_EVENT.keySet().forEach(id -> soundNames.add(id.toString()));
            soundNames.sort(Comparator.naturalOrder());
            for (int i = 0; i < soundNames.size(); i++) {
                effects.append(ChatFormatting.AQUA).append(soundNames.get(i));
                if (i < (soundNames.size() - 1)) {
                    effects.append(ChatFormatting.GRAY).append(", ");
                }
            }
            effects.append("\n").append(ChatFormatting.YELLOW).append(getQueryText());
            return effects.toString();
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
            if (!input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                final SoundEvent effect = resolveEffect(input);
                if (effect == null) {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED
                            + FabricLang.get("eventEditorInvalidEffect").replace("<input>", input)));
                    new FabricActionEffectSoundPrompt(uuid).start();
                    return;
                }
                final LinkedList<String> effects;
                if (SessionData.get(uuid, Key.A_EFFECTS) != null) {
                    effects = (LinkedList<String>) SessionData.get(uuid, Key.A_EFFECTS);
                } else {
                    effects = new LinkedList<>();
                }
                if (effects != null) {
                    effects.add(effectId(effect, input));
                }
                SessionData.set(uuid, Key.A_EFFECTS, effects);
                plugin.getActionFactory().getSelectedEffectLocations().remove(uuid);
                new FabricActionEffectSoundListPrompt(uuid).start();
            } else {
                plugin.getActionFactory().getSelectedEffectLocations().remove(uuid);
                new FabricActionEffectSoundListPrompt(uuid).start();
            }
        }
    }

    public class FabricActionEffectSoundLocationPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionEffectSoundLocationPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorEffectLocationPrompt");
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
                final FabricLocation loc = plugin.getActionFactory().getSelectedEffectLocations().get(uuid);
                if (loc != null && loc.getLevel() != null) {
                    final String locStr = FabricConfigUtil.getLocationInfo(loc);
                    final LinkedList<String> locations;
                    if (SessionData.get(uuid, Key.A_EFFECTS_LOCATIONS) != null) {
                        locations = (LinkedList<String>) SessionData.get(uuid, Key.A_EFFECTS_LOCATIONS);
                    } else {
                        locations = new LinkedList<>();
                    }
                    if (locations != null) {
                        locations.add(locStr);
                    }
                    SessionData.set(uuid, Key.A_EFFECTS_LOCATIONS, locations);
                    plugin.getActionFactory().getSelectedEffectLocations().remove(uuid);
                    new FabricActionEffectSoundListPrompt(uuid).start();
                } else {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorSelectBlockFirst")));
                    new FabricActionEffectSoundLocationPrompt(uuid).start();
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                plugin.getActionFactory().getSelectedEffectLocations().remove(uuid);
                new FabricActionEffectSoundListPrompt(uuid).start();
            } else {
                new FabricActionEffectSoundLocationPrompt(uuid).start();
            }
        }
    }

    public class FabricActionEffectExplosionPrompt extends FabricActionsEditorStringPrompt {

        public FabricActionEffectExplosionPrompt(final @NotNull UUID uuid) {
            super(uuid);
        }

        @Override
        public String getTitle() {
            return null;
        }

        @Override
        public String getQueryText() {
            return FabricLang.get("eventEditorExplosionPrompt");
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
                final FabricLocation loc = plugin.getActionFactory().getSelectedExplosionLocations().get(uuid);
                if (loc != null && loc.getLevel() != null) {
                    final String locStr = FabricConfigUtil.getLocationInfo(loc);
                    final LinkedList<String> locations;
                    if (SessionData.get(uuid, Key.A_EXPLOSIONS) != null) {
                        locations = (LinkedList<String>) SessionData.get(uuid, Key.A_EXPLOSIONS);
                    } else {
                        locations = new LinkedList<>();
                    }
                    if (locations != null) {
                        locations.add(locStr);
                    }
                    SessionData.set(uuid, Key.A_EXPLOSIONS, locations);
                    plugin.getActionFactory().getSelectedExplosionLocations().remove(uuid);
                    new FabricActionMainPrompt(uuid).start();
                } else {
                    sender.sendSystemMessage(Component.literal(ChatFormatting.RED + FabricLang.get("eventEditorSelectBlockFirst")));
                    new FabricActionEffectExplosionPrompt(uuid).start();
                }
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdClear"))) {
                SessionData.set(uuid, Key.A_EXPLOSIONS, null);
                plugin.getActionFactory().getSelectedExplosionLocations().remove(uuid);
                new FabricActionMainPrompt(uuid).start();
            } else if (input.equalsIgnoreCase(FabricLang.get("cmdCancel"))) {
                plugin.getActionFactory().getSelectedExplosionLocations().remove(uuid);
                new FabricActionMainPrompt(uuid).start();
            } else {
                new FabricActionEffectExplosionPrompt(uuid).start();
            }
        }
    }
}

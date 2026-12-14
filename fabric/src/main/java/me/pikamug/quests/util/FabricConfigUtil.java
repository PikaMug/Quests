/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.util;

import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.dependencies.accessor.FabricPlaceholderAccessor;
import me.pikamug.quests.dependencies.npc.FabricNpcDependency;
import me.pikamug.quests.quests.Quest;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FabricConfigUtil {

    private static final Pattern hexPattern = Pattern.compile("(?i)%#([0-9A-F]{6})%");
    private static final FabricQuestsPlugin plugin = FabricQuestsPlugin.getInstance();

    public static FabricLocation getLocation(final String arg) {
        if (arg == null) {
            return null;
        }
        final String[] info = arg.split(" ");
        if (info.length < 4) {
            return null;
        }
        final StringBuilder sb = new StringBuilder();
        final int xIndex = info.length - 3;
        final int yIndex = info.length - 2;
        final int zIndex = info.length - 1;
        for (int index = 0; index < xIndex; index++) {
            if (index == 0) {
                sb.append(info[index]);
            } else {
                sb.append(" ").append(info[index]);
            }
        }
        final String world = sb.toString();
        final double x;
        final double y;
        final double z;
        try {
            x = Double.parseDouble(info[xIndex]);
            y = Double.parseDouble(info[yIndex]);
            z = Double.parseDouble(info[zIndex]);
        } catch (final Exception e) {
            plugin.getPluginLogger().error("Please inform Quests developer location was wrong for {} {} {} {} ",
                    world, info[xIndex], info[yIndex], info[zIndex]);
            return null;
        }
        final MinecraftServer server = plugin.getServer();
        if (server == null) {
            return null;
        }
        for (final ServerLevel level : server.getAllLevels()) {
            final String path = level.dimension().identifier().getPath();
            final String full = level.dimension().identifier().toString();
            if (path.equalsIgnoreCase(world) || full.equalsIgnoreCase(world)) {
                return new FabricLocation(level, x, y, z);
            }
        }
        plugin.getPluginLogger().error("Quests could not locate world {}, is it loaded?", world);
        return null;
    }

    public static String getLocationInfo(final FabricLocation loc) {
        if (loc == null || loc.getWorld() == null) {
            return "";
        }
        return loc.getWorld().dimension().identifier() + " " + loc.getX() + " " + loc.getY() + " " + loc.getZ();
    }

    public static String[] parseStringWithPossibleLineBreaks(final String s, final Quest quest, final ServerPlayer player) {
        String parsed = parseString(s);
        if (parsed.contains("<npc>")) {
            if (quest.getNpcStart() != null) {
                parsed = parsed.replace("<npc>", quest.getNpcStartName());
            } else {
                plugin.getPluginLogger().warn("{} quest uses <npc> tag but doesn't have an NPC start set", quest.getName());
            }
        }
        if (plugin.getDependencies().getPlaceholderApi() != null && player != null) {
            parsed = FabricPlaceholderAccessor.setPlaceholders(player, parsed);
        }
        return parsed.split("\n");
    }

    public static String[] parseStringWithPossibleLineBreaks(final String s, final Quest quest) {
        String parsed = parseString(s);
        if (parsed.contains("<npc>")) {
            if (quest.getNpcStart() != null) {
                parsed = parsed.replace("<npc>", quest.getNpcStartName());
            } else {
                plugin.getPluginLogger().warn("{} quest uses <npc> tag but doesn't have an NPC start set", quest.getName());
            }
        }
        return parsed.split("\n");
    }

    public static String[] parseStringWithPossibleLineBreaks(final String s, final UUID npc, int amount, final FabricQuestsPlugin plugin) {
        String parsed = parseString(s, npc, plugin);
        if (parsed.contains("<amount>")) {
            parsed = parsed.replace("<amount>", String.valueOf(amount));
        }
        return parsed.split("\n");
    }

    public static String parseString(final String s, final Quest quest) {
        String parsed = parseString(s);
        if (quest != null && quest.getName() != null) {
            parsed = parsed.replace("<quest>", quest.getName());
            if (parsed.contains("<npc>")) {
                if (quest.getNpcStart() != null) {
                    parsed = parsed.replace("<npc>", quest.getNpcStartName());
                } else {
                    plugin.getPluginLogger().warn("{} quest uses <npc> tag but doesn't have an NPC start set", quest.getName());
                }
            }
        }
        return parsed;
    }

    public static String parseString(final String s, final Quest quest, final ServerPlayer player) {
        String parsed = parseString(s, quest);
        if (plugin.getDependencies().getPlaceholderApi() != null && player != null) {
            parsed = FabricPlaceholderAccessor.setPlaceholders(player, parsed);
        }
        return parsed;
    }

    public static String parseString(final String s, final UUID npc, final FabricQuestsPlugin plugin) {
        String parsed = parseString(s);
        if (parsed.contains("<npc>")) {
            String name = "null";
            for (final FabricNpcDependency npcDependency : plugin.getDependencies().getNpcDependencies()) {
                final String npcName = npcDependency.getName(npc);
                if (npcName != null) {
                    name = npcName;
                    break;
                }
            }
            parsed = parsed.replace("<npc>", name);
        }
        return parsed;
    }

    public static String parseString(final String input) {
        if (input == null) return "";
        String parsed = input
                .replace("<black>", ChatFormatting.BLACK.toString())
                .replace("<darkblue>", ChatFormatting.DARK_BLUE.toString())
                .replace("<darkgreen>", ChatFormatting.DARK_GREEN.toString())
                .replace("<darkaqua>", ChatFormatting.DARK_AQUA.toString())
                .replace("<darkred>", ChatFormatting.DARK_RED.toString())
                .replace("<purple>", ChatFormatting.DARK_PURPLE.toString())
                .replace("<gold>", ChatFormatting.GOLD.toString())
                .replace("<grey>", ChatFormatting.GRAY.toString())
                .replace("<gray>", ChatFormatting.GRAY.toString())
                .replace("<darkgrey>", ChatFormatting.DARK_GRAY.toString())
                .replace("<darkgray>", ChatFormatting.DARK_GRAY.toString())
                .replace("<blue>", ChatFormatting.BLUE.toString())
                .replace("<green>", ChatFormatting.GREEN.toString())
                .replace("<aqua>", ChatFormatting.AQUA.toString())
                .replace("<red>", ChatFormatting.RED.toString())
                .replace("<pink>", ChatFormatting.LIGHT_PURPLE.toString())
                .replace("<yellow>", ChatFormatting.YELLOW.toString())
                .replace("<white>", ChatFormatting.WHITE.toString())
                .replace("<random>", ChatFormatting.OBFUSCATED.toString())
                .replace("<italic>", ChatFormatting.ITALIC.toString())
                .replace("<i>", ChatFormatting.ITALIC.toString())
                .replace("<em>", ChatFormatting.ITALIC.toString())
                .replace("<bold>", ChatFormatting.BOLD.toString())
                .replace("<b>", ChatFormatting.BOLD.toString())
                .replace("<underline>", ChatFormatting.UNDERLINE.toString())
                .replace("<u>", ChatFormatting.UNDERLINE.toString())
                .replace("<strike>", ChatFormatting.STRIKETHROUGH.toString())
                .replace("<st>", ChatFormatting.STRIKETHROUGH.toString())
                .replace("<obf>", ChatFormatting.OBFUSCATED.toString())
                .replace("<reset>", ChatFormatting.RESET.toString())
                .replace("<br>", "\n");
        parsed = translateAlternateColorCodes(parsed);
        final Matcher matcher = hexPattern.matcher(parsed);
        while (matcher.find()) {
            final StringBuilder hex = new StringBuilder("§x");
            for (final char c : matcher.group(1).toLowerCase(Locale.ROOT).toCharArray()) {
                hex.append('§').append(c);
            }
            parsed = parsed.replace(matcher.group(), hex.toString());
        }
        return parsed;
    }

    private static String translateAlternateColorCodes(final String input) {
        final char[] b = input.toCharArray();
        for (int i = 0; i < b.length - 1; i++) {
            if (b[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(b[i + 1]) > -1) {
                b[i] = '§';
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }
        }
        return new String(b);
    }
}

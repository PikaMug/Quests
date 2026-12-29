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

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.player.FabricQuestSender;
import me.pikamug.quests.dependencies.accessor.FabricPlaceholderAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FabricLang {

    private static FabricQuestsPlugin plugin;
    private static final LinkedHashMap<String, String> defaultLang = new LinkedHashMap<>();
    private static final LinkedHashMap<String, LinkedHashMap<String, String>> otherLang = new LinkedHashMap<>();
    private static final Pattern hexPattern = Pattern.compile("%#([A-Fa-f0-9]{6})%");

    /**
     * Transfer language files from jar to disk, then load default setting
     */
    public static void init(final FabricQuestsPlugin pluginInstance) throws IOException {
        plugin = pluginInstance;
        extractLangFiles();
        load(plugin, plugin.getConfigSettings().getLanguage());
    }

    /**
     * Load specified language from file
     *
     * @param plugin Quests plugin
     * @param iso ISO code such as en-US
     */
    public static void load(final FabricQuestsPlugin plugin, final String iso) {
        if (plugin != null) {
            FabricLang.plugin = plugin;
        }
        final Path langFile = FabricLang.plugin.getPluginDataFolder().toPath().resolve("lang").resolve(iso).resolve("strings.json");
        defaultLang.clear();
        if (Files.exists(langFile)) {
            mergeLangFile(langFile, "lang/" + iso + "/strings.json");
            try (Reader reader = Files.newBufferedReader(langFile)) {
                final com.google.gson.JsonObject json = new com.google.gson.Gson().fromJson(reader, com.google.gson.JsonObject.class);
                if (json != null) {
                    for (final String key : json.keySet()) {
                        defaultLang.put(key, json.get(key).getAsString());
                    }
                    resolvePlaceholders(defaultLang);
                }
            } catch (final IOException e) {
                FabricQuestsPlugin.LOGGER.error("Failed to load language file for {}", iso, e);
            }
        }
    }

    private static void loadOther(final String iso) throws IOException {
        final Path langFile = plugin.getPluginDataFolder().toPath().resolve("lang").resolve(iso).resolve("strings.json");
        final LinkedHashMap<String, String> map = new LinkedHashMap<>();
        if (Files.exists(langFile)) {
            mergeLangFile(langFile, "lang/" + iso + "/strings.json");
            try (Reader reader = Files.newBufferedReader(langFile)) {
                final com.google.gson.JsonObject json = new com.google.gson.Gson()
                        .fromJson(reader, com.google.gson.JsonObject.class);
                if (json != null) {
                    for (final String key : json.keySet()) {
                        map.put(key, json.get(key).getAsString());
                    }
                    resolvePlaceholders(map);
                }
            }
        }
        otherLang.put(iso, map);
    }

    private static void resolvePlaceholders(final LinkedHashMap<String, String> allStrings) {
        final String missing = "( Missing translation: https://crowdin.com/translate/translate-quests )";
        final String cmdAdd = allStrings.get("cmdAdd");
        final String cmdClear = allStrings.get("cmdClear");
        final String cmdCancel = allStrings.get("cmdCancel");
        final String cmdDone = allStrings.get("cmdDone");
        final String strAdd = allStrings.get("strAdd") != null && cmdAdd != null
                ? allStrings.get("strAdd").replace("<command>", cmdAdd) : missing;
        final String strClear = allStrings.get("strClear") != null && cmdClear != null
                ? allStrings.get("strClear").replace("<command>", cmdClear) : missing;
        final String strCancel = allStrings.get("strCancel") != null && cmdCancel != null
                ? allStrings.get("strCancel").replace("<command>", cmdCancel) : missing;
        final String strDone = allStrings.get("strDone") != null && cmdDone != null
                ? allStrings.get("strDone").replace("<command>", cmdDone) : missing;
        final String strSpace = allStrings.get("strSpace");
        final String strSemicolon = allStrings.get("strSemicolon");
        for (final Map.Entry<String, String> entry : allStrings.entrySet()) {
            String value = entry.getValue();
            if (value == null) {
                continue;
            }
            value = value.replace("<add>", strAdd)
                    .replace("<clear>", strClear)
                    .replace("<cancel>", strCancel)
                    .replace("<done>", strDone);
            if (strSpace != null) {
                value = value.replace("<space>", strSpace);
            }
            if (strSemicolon != null) {
                value = value.replace("<semicolon>", strSemicolon);
            }
            entry.setValue(value);
        }
    }

    /**
     * Get lang string AND pass Player for use with Text Placeholder API, if installed
     *
     * @param player the Player whom will receive the string
     * @param key label as it appears in lang file, such as "journalNoQuests"
     * @return formatted string, plus processing through Text Placeholder API by Patbox
     */
    public static String get(final ServerPlayer player, final String key) {
        if (key == null) {
            return null;
        }
        if (player == null) {
            return get(key);
        }
        final String rawLocale = player.clientInformation().language();
        final int separator = rawLocale.indexOf("_");
        if (separator == -1) {
            return defaultLang.containsKey(key) ? convertString(player, defaultLang.get(key)) : key;
        }
        final String lang = rawLocale.substring(0, separator);
        final String country = rawLocale.substring(separator + 1).toUpperCase(Locale.ROOT);
        final String locale = lang + "-" + country;
        if (plugin.getConfigSettings().canLanguageOverrideClient()
                || locale.equals(plugin.getConfigSettings().getLanguage())) {
            return defaultLang.containsKey(key) ? convertString(player, defaultLang.get(key)) : key;
        }
        if (!otherLang.containsKey(locale)) {
            try {
                loadOther(locale);
            } catch (final IOException e) {
                return defaultLang.containsKey(key) ? convertString(player, defaultLang.get(key)) : key;
            }
        }
        if (otherLang.get(locale).get(key) == null) {
            return defaultLang.get(key);
        }
        return convertString(otherLang.get(locale).get(key));
    }

    /**
     * Get lang string
     *
     * @param key label as it appears in lang file, such as "journalNoQuests"
     * @return formatted string
     */
    public static String get(final String key) {
        if (key == null) {
            return null;
        }
        return defaultLang.containsKey(key) ? convertString(defaultLang.get(key)) : "NULL";
    }

    /**
     * Get key for lang string
     *
     * @param value The lang string
     * @return key or "NULL" as String
     */
    public static String getKey(String value) {
        for (final Map.Entry<String, String> entry : defaultLang.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Get prefixed key for lang value
     *
     * @param value The lang string
     * @param keyPrefix String that the key starts with
     * @return full key or "NULL" as String
     */
    public static String getKeyFromPrefix(final String keyPrefix, final String value) {
        for (final Map.Entry<String, String> entry : defaultLang.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(value) && entry.getKey().toUpperCase().startsWith(keyPrefix)) {
                return entry.getKey();
            }
        }
        return "NULL";
    }

    public static void clear() {
        defaultLang.clear();
        otherLang.clear();
    }

    public static int size() {
        return defaultLang.size();
    }

    public static String getModified(final String key, final String[] args) {
        String result = get(key);
        for (int i = 0; i < args.length; i++) {
            result = result.replace("%" + (i + 1), args[i]);
        }
        return result;
    }

    /**
     * Send message if not null or empty
     *
     * @param player The player to send message to
     * @param message The message to be sent
     */
    public static void send(final ServerPlayer player, final String message) {
        if (message != null && !ChatFormatting.stripFormatting(message).isEmpty()) {
            player.sendSystemMessage(Component.literal(message));
        }
    }

    public static void send(final FabricQuestSender sender, final String message) {
        if (sender != null && message != null && !ChatFormatting.stripFormatting(message).isEmpty()) {
            sender.sendSystemMessage(Component.literal(message));
        }
    }

    public static LinkedHashMap<String, String> values() {
        return defaultLang;
    }

    private static void extractLangFiles() throws IOException {
        final Path langDir = plugin.getPluginDataFolder().toPath().resolve("lang");
        if (!Files.exists(langDir)) {
            Files.createDirectories(langDir);
        }

        // Copy embedded lang files from JAR
        final Set<String> locales = extractLocaleList();
        for (final String locale : locales) {
            final Path localeDir = langDir.resolve(locale);
            Files.createDirectories(localeDir);
            final Path stringsFile = localeDir.resolve("strings.json");
            final String resourcePath = "lang/" + locale + "/strings.json";
            if (!Files.exists(stringsFile)) {
                try (final InputStream in = plugin.getPluginResource(resourcePath)) {
                    if (in != null) {
                        Files.copy(in, stringsFile);
                    }
                }
            } else {
                mergeLangFile(stringsFile, resourcePath);
            }
        }
    }

    private static void mergeLangFile(final Path stringsFile, final String resourcePath) {
        final JsonObject existing;
        try {
            final JsonElement parsed = JsonParser.parseString(Files.readString(stringsFile, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) {
                FabricQuestsPlugin.LOGGER.warn("Skipping language update for {}: root is not a JSON object", stringsFile);
                return;
            }
            existing = parsed.getAsJsonObject();
        } catch (final JsonParseException e) {
            FabricQuestsPlugin.LOGGER.warn("Skipping language update for {}: invalid JSON", stringsFile, e);
            return;
        } catch (final IOException e) {
            FabricQuestsPlugin.LOGGER.warn("Could not read language file {} for update", stringsFile, e);
            return;
        }

        final JsonObject bundled;
        try (final InputStream in = plugin.getPluginResource(resourcePath)) {
            if (in == null) {
                return;
            }
            try (final Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                final JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) {
                    return;
                }
                bundled = parsed.getAsJsonObject();
            }
        } catch (final IOException | JsonParseException e) {
            FabricQuestsPlugin.LOGGER.warn("Could not read bundled language file {}", resourcePath, e);
            return;
        }

        int appended = 0;
        for (final Map.Entry<String, JsonElement> entry : bundled.entrySet()) {
            if (!existing.has(entry.getKey())) {
                existing.add(entry.getKey(), entry.getValue().deepCopy());
                appended++;
            }
        }
        if (appended == 0) {
            return;
        }
        try {
            Files.writeString(stringsFile, new GsonBuilder().setPrettyPrinting().create().toJson(existing),
                    StandardCharsets.UTF_8);
        } catch (final IOException e) {
            FabricQuestsPlugin.LOGGER.error("Could not append new strings to {}", stringsFile, e);
            return;
        }
        FabricQuestsPlugin.LOGGER.info("Appended {} new string(s) to {}", appended, stringsFile);
    }

    private static Set<String> extractLocaleList() {
        final Set<String> locales = new LinkedHashSet<>();
        try {
            final File jarFile = new File(plugin.getClass().getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (jarFile.isFile()) {
                final JarFile jar = new JarFile(jarFile);
                final Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    final String name = entries.nextElement().getName();
                    if (name.startsWith("lang/") && name.endsWith("/strings.json")) {
                        final int end = name.lastIndexOf('/');
                        if (end > 5) {
                            locales.add(name.substring(5, end));
                        }
                    }
                }
                jar.close();
            }
        } catch (final URISyntaxException | IOException ignored) {}
        if (locales.isEmpty()) {
            locales.add("en-US");
        }
        return locales;
    }

    public static String convertString(String input) {
        if (input == null) return null;
        String result = input;
        result = result.replace("%br%", "\n");
        result = result.replace("%tab%", "\t");
        result = result.replace("%rtr%", "\r");
        result = result.replace("%bold%", ChatFormatting.BOLD.toString());
        result = result.replace("%italic%", ChatFormatting.ITALIC.toString());
        result = result.replace("%underline%", ChatFormatting.UNDERLINE.toString());
        result = result.replace("%strikethrough%", ChatFormatting.STRIKETHROUGH.toString());
        result = result.replace("%magic%", ChatFormatting.OBFUSCATED.toString());
        result = result.replace("%reset%", ChatFormatting.RESET.toString());
        result = result.replace("%white%", ChatFormatting.WHITE.toString());
        result = result.replace("%black%", ChatFormatting.BLACK.toString());
        result = result.replace("%aqua%", ChatFormatting.AQUA.toString());
        result = result.replace("%dark_aqua%", ChatFormatting.DARK_AQUA.toString());
        result = result.replace("%blue%", ChatFormatting.BLUE.toString());
        result = result.replace("%dark_blue%", ChatFormatting.DARK_BLUE.toString());
        result = result.replace("%gold%", ChatFormatting.GOLD.toString());
        result = result.replace("%gray%", ChatFormatting.GRAY.toString());
        result = result.replace("%dark_gray%", ChatFormatting.DARK_GRAY.toString());
        result = result.replace("%pink%", ChatFormatting.LIGHT_PURPLE.toString());
        result = result.replace("%purple%", ChatFormatting.DARK_PURPLE.toString());
        result = result.replace("%green%", ChatFormatting.GREEN.toString());
        result = result.replace("%dark_green%", ChatFormatting.DARK_GREEN.toString());
        result = result.replace("%red%", ChatFormatting.RED.toString());
        result = result.replace("%dark_red%", ChatFormatting.DARK_RED.toString());
        result = result.replace("%yellow%", ChatFormatting.YELLOW.toString());
        // Hex color support: %#RRGGBB%
        final Matcher matcher = hexPattern.matcher(result);
        final StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            final String hex = matcher.group(1);
            matcher.appendReplacement(sb, "\u00A7x\u00A7" + hex.charAt(0) + "\u00A7" + hex.charAt(1)
                    + "\u00A7" + hex.charAt(2) + "\u00A7" + hex.charAt(3)
                    + "\u00A7" + hex.charAt(4) + "\u00A7" + hex.charAt(5));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static String convertString(final ServerPlayer p, String input) {
        if (input == null) {
            return null;
        }
        input = convertString(input);
        if (p != null && FabricLoader.getInstance().isModLoaded("placeholder-api")) {
            input = FabricPlaceholderAccessor.setPlaceholders(p, input);
        }
        return input;
    }
}

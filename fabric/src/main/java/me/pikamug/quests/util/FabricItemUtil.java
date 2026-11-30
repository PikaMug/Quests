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

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import me.pikamug.quests.FabricQuestsPlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Optional;

public class FabricItemUtil {

    public static boolean isSimilar(ItemStack a, ItemStack b) {
        if (a == null || b == null) return a == b;
        return a.getItem() == b.getItem() && a.getCount() == b.getCount();
    }

    public static boolean matchesGoal(ItemStack item, ItemStack goal) {
        if (item == null || goal == null) return false;
        return item.getItem() == goal.getItem();
    }

    public static String serializeItemStack(ItemStack item) {
        if (item == null || item.isEmpty()) return "AIR";
        return item.getItem().toString() + (item.getCount() > 1 ? " x" + item.getCount() : "");
    }

    public static ItemStack readItemStack(String str) {
        if (str == null || str.isEmpty() || str.equalsIgnoreCase("AIR")) {
            return ItemStack.EMPTY;
        }
        final String[] parts = str.split(" x");
        final String materialName = parts[0];
        int count = 1;
        if (parts.length > 1) {
            try {
                count = Integer.parseInt(parts[1]);
            } catch (final NumberFormatException ignored) {}
        }
        // Try to find the item by registry name
        final net.minecraft.core.Registry<net.minecraft.world.item.Item> registry = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        final Identifier id = Identifier.tryParse(materialName.toLowerCase());
        final java.util.Optional<net.minecraft.world.item.Item> optional = id == null ? Optional.<net.minecraft.world.item.Item>empty() : registry.getOptional(id);
        if (optional.isPresent()) {
            return new ItemStack(optional.get(), count);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Serializes an {@link ItemStack} to its CODEC JSON form, preserving count and all data components
     * (enchantments, custom name, lore, etc.). This is the preferred form for config files.
     *
     * @param stack ItemStack to serialize
     * @return the CODEC {@link JsonElement}, or {@link JsonNull} if the stack is null or empty
     */
    public static JsonElement serializeToJson(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        final DataResult<JsonElement> result = ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, stack);
        if (result.result().isPresent()) {
            return result.result().get();
        }
        FabricQuestsPlugin.LOGGER.warn("Could not serialize item (upgrade format?) {}",
                result.error().map(error -> error.message()).orElse(stack.toString()));
        return JsonNull.INSTANCE;
    }

    /**
     * Deserializes an {@link ItemStack} from its CODEC JSON form (see {@link #serializeToJson}). If the format
     * cannot be read (e.g. a config written by a newer Minecraft version), a warning is logged to the server console
     * and an empty stack is returned so the offending node degrades gracefully rather than stalling startup.
     *
     * @param element the CODEC {@link JsonElement}
     * @return the deserialized {@link ItemStack}, or {@link ItemStack#EMPTY} on failure
     */
    public static ItemStack deserializeFromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return ItemStack.EMPTY;
        }
        if (element.isJsonObject()) {
            try {
                final com.google.gson.JsonObject obj = element.getAsJsonObject();
                if (obj.has("id") && obj.get("id").isJsonPrimitive()) {
                    final ItemStack legacy = readItemStack(obj.get("id").getAsString());
                    if (!legacy.isEmpty()) {
                        if (obj.has("count") && obj.get("count").isJsonPrimitive()) {
                            try { legacy.setCount(Math.max(1, Math.min(obj.get("count").getAsInt(), 64))); } catch (Exception ignored) {}
                        }
                        return legacy;
                    }
                }
            } catch (Exception ex) {}
        }
        final net.minecraft.server.MinecraftServer server = FabricQuestsPlugin.getInstance().getServer();
        final com.mojang.serialization.DynamicOps<JsonElement> ops = server == null ? JsonOps.INSTANCE : net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
        try {
            final DataResult<ItemStack> result = ItemStack.CODEC.parse(ops, element);
            if (result.result().isPresent()) {
                return result.result().get();
            }
        } catch (final Exception e) {}
        return ItemStack.EMPTY;
    }
    /**
     * Compares two stacks by material, count and data components (enchantments, custom name, lore, etc.).
     * Amounts are optional; when {@code ignoreAmount} is true, count is not considered.
     *
     * @param one          first stack
     * @param two          second stack
     * @param ignoreAmount whether to ignore stack counts
     * @return 1 if either stack is null, 2 if amounts differ (when compared), 3 if items differ, 4 if components differ,
     *         0 if equivalent
     */
    public static int compareItems(ItemStack one, ItemStack two, boolean ignoreAmount) {
        if (one == null || two == null) return 1;
        if (!ignoreAmount && one.getCount() != two.getCount()) return 2;
        if (!ItemStack.isSameItem(one, two)) return 3;
        if (!ItemStack.isSameItemSameComponents(one, two)) return 4;
        return 0;
    }

    /**
     * Returns whether the two stacks are equivalent for a quest objective, comparing material, count and components.
     */
    public static boolean matches(ItemStack one, ItemStack two) {
        return compareItems(one, two, false) == 0;
    }

    public static String getMaterialName(ItemStack item) {
        if (item == null || item.isEmpty()) return "AIR";
        return item.getItem().toString();
    }

    public static String getDisplayString(ItemStack item) {
        if (item == null || item.isEmpty()) return "Air";
        final String name = item.getHoverName().getString();
        final int count = item.getCount();
        if (count > 1) {
            return name + " x" + count;
        }
        return name;
    }

    /**
     * Returns a formatted display name. If none exists, returns item name.
     *
     * @param is ItemStack to check
     * @return true display or item name, if stack is not null
     */
    public static String getName(final ItemStack is) {
        if (is == null) {
            return null;
        }
        final String text;
        if (is.has(DataComponents.CUSTOM_NAME)) {
            text = "" + ChatFormatting.DARK_AQUA + ChatFormatting.ITALIC + is.getDisplayName();
        } else if (is.getItem() == Items.WRITTEN_BOOK) {
            WrittenBookContent bookMeta = is.get(DataComponents.WRITTEN_BOOK_CONTENT);
            text = "" + ChatFormatting.DARK_AQUA + ChatFormatting.LIGHT_PURPLE + bookMeta.title();
        } else {
            text = ChatFormatting.AQUA + getPrettyItemName(is.getItemName().toString());
        }
        return text;
    }

    /**
     * Checks whether an ItemStack is a Quest Journal
     *
     * @param is ItemStack to check
     * @return true if item is a written book carrying the Quests journal marker
     */
    public static boolean isJournal(final ItemStack is) {
        if (is == null || is.isEmpty() || is.getItem() != Items.WRITTEN_BOOK) return false;
        final net.minecraft.world.item.component.CustomData data = is.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) return false;
        return data.copyTag().getBooleanOr("quests.journal", false);
    }

    /**
     * Cleans up item names. 'WOODEN_BUTTON' becomes 'Wooden Button'
     *
     * @param itemName any item name, ideally
     * @return cleaned-up string
     */
    public static String getPrettyItemName(final String itemName) {
        final Identifier material = Identifier.tryParse(itemName);
        if (material == null) {
            return "invalid";
        }
        final String baseString = material.toString();
        final String[] substrings = baseString.split("_");
        String prettyString = "";
        int size = 1;
        for (final String s : substrings) {
            prettyString = prettyString.concat(FabricMiscUtil.getCapitalized(s));
            if (size < substrings.length) {
                prettyString = prettyString.concat(" ");
            }
            size++;
        }
        return prettyString;
    }

    /**
     * Returns the display name of an enchantment without its level.
     *
     * @param enchant the enchantment holder
     * @return the pretty enchantment name, or "Unknown" if null
     */
    public static String getPrettyEnchantmentName(final Holder<Enchantment> enchant) {
        if (enchant == null) {
            return "Unknown";
        }
        return enchant.value().description().getString();
    }

    public static String getPrettyPotionLevel(final ItemStack stack) {
        String prettyString = "";
        if (stack == null || stack.isEmpty()) {
            return prettyString;
        }
        final PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return prettyString;
        }
        final Optional<Holder<Potion>> potion = contents.potion();
        if (potion.isEmpty()) {
            return prettyString;
        }
        final String registeredName = potion.get().getRegisteredName();
        if (registeredName == null) {
            return prettyString;
        }
        String name = registeredName;
        if (name.indexOf(':') != -1) {
            name = name.substring(name.indexOf(':') + 1);
        }
        if (name.startsWith("strong_")) {
            final int level = name.contains("slowness") ? 4 : 2;
            prettyString = ChatFormatting.GREEN + RomanNumeral.getNumeral(level) + ChatFormatting.RESET;
        } else if (name.startsWith("long_")) {
            prettyString = ChatFormatting.GREEN + "+" + ChatFormatting.RESET;
        }
        return prettyString;
    }
}

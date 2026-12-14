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

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FabricInventoryUtil {

    private static final EquipmentSlot[] EQUIPMENT_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.OFFHAND
    };

    /**
     * Collects live references to the player's main inventory slots followed by
     * armor and offhand slots, mirroring the contents of a Bukkit player
     * inventory.
     */
    private static ItemStack[] collectSlots(final ServerPlayer player) {
        final int mainSize = player.getInventory().getContainerSize();
        final ItemStack[] slots = new ItemStack[mainSize + EQUIPMENT_SLOTS.length];
        for (int i = 0; i < mainSize; i++) {
            slots[i] = player.getInventory().getItem(i);
        }
        for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
            slots[mainSize + i] = player.getItemBySlot(EQUIPMENT_SLOTS[i]);
        }
        return slots;
    }

    public static boolean hasItems(ServerPlayer player, List<?> items) {
        if (player == null || items == null) return false;
        final ItemStack[] slots = collectSlots(player);
        final int[] available = new int[slots.length];
        for (int i = 0; i < slots.length; i++) {
            available[i] = slots[i].getCount();
        }
        for (final Object itemObj : items) {
            if (!(itemObj instanceof ItemStack)) return false;
            final ItemStack item = (ItemStack) itemObj;
            if (item.isEmpty()) continue;
            int needed = item.getCount();
            for (int slot = 0; slot < slots.length && needed > 0; slot++) {
                if (available[slot] <= 0) continue;
                final ItemStack stack = slots[slot];
                if (!stack.isEmpty() && FabricItemUtil.compareItems(stack, item, true) == 0) {
                    final int taken = Math.min(available[slot], needed);
                    available[slot] -= taken;
                    needed -= taken;
                }
            }
            if (needed > 0) return false;
        }
        return true;
    }

    public static int countItem(ServerPlayer player, ItemStack item) {
        if (player == null || item == null || item.isEmpty()) return 0;
        int count = 0;
        for (final ItemStack slot : collectSlots(player)) {
            if (!slot.isEmpty() && FabricItemUtil.compareItems(slot, item, true) == 0) {
                count += slot.getCount();
            }
        }
        return count;
    }

    public static boolean addItem(ServerPlayer player, ItemStack item) {
        if (player == null || item == null || item.isEmpty()) return false;
        return player.getInventory().add(item);
    }

    /**
     * Whether an item can be removed from player's inventory.
     *
     * @param player Player to check
     * @param item Item with amount for removal
     * @return true if possible
     */
    public static boolean canRemoveItem(final ServerPlayer player, final ItemStack item) {
        if (player == null || item == null || item.isEmpty()) return false;
        final int amount = item.getCount();
        int foundAmount = 0;
        for (final ItemStack stack : collectSlots(player)) {
            if (!stack.isEmpty() && FabricItemUtil.compareItems(item, stack, true) == 0) {
                foundAmount += stack.getCount();
                if (foundAmount >= amount) {
                    return true;
                }
            }
        }
        return foundAmount == amount;
    }

    /**
     * Removes item from player's inventory, including armor and offhand slots.
     *
     * @param player Player to remove from
     * @param item Item with amount to remove
     * @return true if successful
     */
    public static boolean removeItem(final ServerPlayer player, final ItemStack item) {
        if (player == null || item == null || item.isEmpty()) return false;
        final int amount = item.getCount();
        final ItemStack[] slots = collectSlots(player);
        final int[] indices = new int[slots.length];
        final int[] counts = new int[slots.length];
        int found = 0;
        int used = 0;
        for (int i = 0; i < slots.length && found < amount; i++) {
            final ItemStack slot = slots[i];
            if (!slot.isEmpty() && FabricItemUtil.compareItems(slot, item, true) == 0) {
                final int take = Math.min(slot.getCount(), amount - found);
                indices[used] = i;
                counts[used] = take;
                used++;
                found += take;
            }
        }
        if (found < amount) return false;
        for (int i = 0; i < used; i++) {
            slots[indices[i]].shrink(counts[i]);
        }
        return true;
    }

    /**
     * Clones a player's inventory, including armor and offhand slots, into a
     * detached container, so requirement checks can consume items without
     * affecting the real inventory.
     *
     * @param player Player whose inventory is cloned
     * @return A copy of the player's inventory
     */
    public static SimpleContainer cloneInventory(final ServerPlayer player) {
        final ItemStack[] slots = collectSlots(player);
        final SimpleContainer clone = new SimpleContainer(slots.length);
        for (int i = 0; i < slots.length; i++) {
            final ItemStack stack = slots[i];
            clone.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return clone;
    }

    /**
     * Whether an item can be removed from a cloned inventory.
     *
     * @param inventory Inventory to check
     * @param item Item with amount for removal
     * @return true if possible
     */
    public static boolean canRemoveItem(final SimpleContainer inventory, final ItemStack item) {
        if (inventory == null || item == null || item.isEmpty()) return false;
        final int amount = item.getCount();
        int foundAmount = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            final ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && FabricItemUtil.compareItems(item, stack, true) == 0) {
                foundAmount += stack.getCount();
                if (foundAmount >= amount) {
                    return true;
                }
            }
        }
        return foundAmount == amount;
    }

    /**
     * Removes an item from a cloned inventory.
     *
     * @param inventory Inventory to remove from
     * @param item Item with amount to remove
     * @return true if successful
     */
    public static boolean removeItem(final SimpleContainer inventory, final ItemStack item) {
        if (inventory == null || item == null || item.isEmpty()) return false;
        final int amount = item.getCount();
        final int size = inventory.getContainerSize();
        final int[] slots = new int[size];
        final int[] counts = new int[size];
        int found = 0;
        int used = 0;
        for (int i = 0; i < size && found < amount; i++) {
            final ItemStack slot = inventory.getItem(i);
            if (!slot.isEmpty() && FabricItemUtil.compareItems(slot, item, true) == 0) {
                final int take = Math.min(slot.getCount(), amount - found);
                slots[used] = i;
                counts[used] = take;
                used++;
                found += take;
            }
        }
        if (found < amount) return false;
        for (int i = 0; i < used; i++) {
            inventory.getItem(slots[i]).shrink(counts[i]);
        }
        return true;
    }

    /**
     * Removes item from entity's equipment.
     *
     * @param player Player to remove from
     * @param item Item with amount to remove
     * @return true if successful
     */
    public static boolean stripItem(final ServerPlayer player, final ItemStack item) {
        if (player == null || item == null || item.isEmpty()) return false;
        final int amount = item.getCount();
        final int[] slots = new int[EquipmentSlot.values().length];
        final int[] counts = new int[EquipmentSlot.values().length];
        int found = 0;
        int used = 0;
        for (final EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            final ItemStack armor = player.getItemBySlot(slot);
            if (!armor.isEmpty() && FabricItemUtil.compareItems(armor, item, true) == 0) {
                final int take = Math.min(armor.getCount(), amount - found);
                slots[used] = slot.ordinal();
                counts[used] = take;
                used++;
                found += take;
                if (found >= amount) break;
            }
        }
        if (found < amount) return false;
        for (int i = 0; i < used; i++) {
            player.getItemBySlot(EquipmentSlot.values()[slots[i]]).shrink(counts[i]);
        }
        return true;
    }

    /**
     * Removes up to {@code count} items matching the goal by material and data
     * components, regardless of stack amounts. Used by item-exchange objectives.
     */
    public static boolean removeItemIgnoreAmount(ServerPlayer player, ItemStack goal, int count) {
        if (player == null || goal == null || goal.isEmpty() || count <= 0) return false;
        int remaining = count;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            final ItemStack slot = player.getInventory().getItem(i);
            if (!slot.isEmpty() && FabricItemUtil.compareItems(slot, goal, true) == 0) {
                final int toRemove = Math.min(slot.getCount(), remaining);
                slot.shrink(toRemove);
                remaining -= toRemove;
            }
        }
        return remaining == 0;
    }

    public static int getArmorCount(ServerPlayer player, net.minecraft.world.item.Item item) {
        int count = 0;
        for (final EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            final ItemStack armor = player.getItemBySlot(slot);
            if (!armor.isEmpty() && armor.getItem() == item) {
                count += armor.getCount();
            }
        }
        return count;
    }
}

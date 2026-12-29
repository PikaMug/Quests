/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.mixin;

import me.pikamug.quests.dependencies.fabricapi.FabricMixinEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires when a smelted item is taken from a furnace/blast furnace/smoker result slot.
 * Mirrors Bukkit's furnace result-slot handling for the SMELT_ITEM objective.
 */
@Mixin(FurnaceResultSlot.class)
public abstract class MixinFurnaceResultSlot {

    @Inject(method = "onTake", at = @At("TAIL"))
    private void quests$onItemSmelted(final Player player, final ItemStack stack, final CallbackInfo ci) {
        if (player instanceof ServerPlayer) {
            final ServerPlayer serverPlayer = (ServerPlayer) player;
            FabricMixinEvents.invokeItemSmelted(serverPlayer, stack.copy());
        }
    }
}
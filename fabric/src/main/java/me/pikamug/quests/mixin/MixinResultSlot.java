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
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires when a crafting result is taken from the result slot (crafting table or
 * the player's 2x2 inventory grid). Mirrors Bukkit's CraftItemEvent.
 */
@Mixin(ResultSlot.class)
public abstract class MixinResultSlot {

    @Shadow
    @Final
    private Player player;

    @Inject(method = "onTake", at = @At("TAIL"))
    private void quests$onItemCrafted(final Player player, final ItemStack stack, final CallbackInfo ci) {
        if (player instanceof ServerPlayer) {
            final ServerPlayer serverPlayer = (ServerPlayer) player;
            FabricMixinEvents.invokeItemCrafted(serverPlayer, stack.copy());
        }
    }

    @Inject(method = "onQuickCraft(Lnet/minecraft/world/item/ItemStack;I)V", at = @At("TAIL"))
    private void quests$onItemQuickCrafted(final ItemStack stack, final int count, final CallbackInfo ci) {
        if (player instanceof ServerPlayer && count > 0) {
            final ItemStack crafted = stack.copy();
            crafted.setCount(count);
            FabricMixinEvents.invokeItemCrafted((ServerPlayer) player, crafted);
        }
    }
}
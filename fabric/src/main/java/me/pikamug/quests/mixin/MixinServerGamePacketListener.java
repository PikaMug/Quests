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
import me.pikamug.quests.FabricQuestsPlugin;
import me.pikamug.quests.util.FabricItemUtil;
import me.pikamug.quests.util.FabricLang;
import me.pikamug.quests.util.FabricMiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListener {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleChat", at = @At("HEAD"), cancellable = true)
    private void quests$onChat(final ServerboundChatPacket packet, final CallbackInfo ci) {
        final String content = packet.message();
        final boolean allowed = FabricMixinEvents.invokeChatAllow(player, content);
        FabricMixinEvents.invokeChatMessage(player, content);
        if (!allowed) {
            ci.cancel();
        }
    }

    @Inject(method = "handleChatCommand", at = @At("HEAD"))
    private void quests$onChatCommand(final ServerboundChatCommandPacket packet, final CallbackInfo ci) {
        FabricMixinEvents.invokeCommandMessage(player, packet.command());
    }

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void quests$onPlayerAction(final ServerboundPlayerActionPacket packet, final CallbackInfo ci) {
        if (player == null) return;
        if (packet.getAction() == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            final BlockPos pos = packet.getPos();
            FabricMixinEvents.invokeAttackBlock(player, pos);
        } else if (packet.getAction() == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || packet.getAction() == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) {
            final FabricQuestsPlugin plugin = FabricQuestsPlugin.getInstance();
            final boolean isAdmin = FabricMiscUtil.hasPermission(player, PermissionLevel.GAMEMASTERS)
                    || (plugin != null && plugin.getDependencies()
                            .hasPermission(player.getUUID(), "quests.admin.drop"));
            if (FabricItemUtil.isJournal(player.getInventory().getSelectedItem()) && !isAdmin) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "handleAnimate", at = @At("HEAD"))
    private void quests$onSwingAir(final ServerboundSwingPacket packet, final CallbackInfo ci) {
        if (player != null) {
            FabricMixinEvents.invokeSwingAir(player);
        }
    }

    @Inject(method = "handleUseItem", at = @At("HEAD"))
    private void quests$onUseItem(final ServerboundUseItemPacket packet, final CallbackInfo ci) {
        if (player != null) {
            FabricMixinEvents.invokeUseItem(player, packet.getHand());
        }
    }

    @Inject(method = "handleUseItemOn", at = @At("HEAD"), cancellable = true)
    private void quests$onUseBlock(final ServerboundUseItemOnPacket packet, final CallbackInfo ci) {
        if (player != null) {
            final BlockPos pos = packet.getHitResult().getBlockPos();
            if (FabricItemUtil.isJournal(player.getMainHandItem())) {
                final Identifier id = BuiltInRegistries.BLOCK.getKey(
                        player.level().getBlockState(pos).getBlock());
                if (id.getPath().equals("lectern") || id.getPath().endsWith("bookshelf")) {
                    player.sendSystemMessage(Component.literal(ChatFormatting.RED
                            + FabricLang.get(player, "journalDenied")
                            .replace("<journal>", FabricLang.get(player, "journalTitle"))));
                    ci.cancel();
                    return;
                }
            }
            FabricMixinEvents.invokeUseBlock(player, pos, packet.getHand());
        }
    }

    @Inject(method = "handleMovePlayer", at = @At("TAIL"))
    private void quests$onMovePlayer(final ServerboundMovePlayerPacket packet, final CallbackInfo ci) {
        if (player != null) {
            FabricMixinEvents.invokePlayerMove(player);
        }
    }

    @Inject(method = "handleInteract", at = @At("HEAD"), cancellable = true)
    private void quests$onUseEntity(final ServerboundInteractPacket packet, final CallbackInfo ci) {
        if (player != null && packet.hand() == InteractionHand.MAIN_HAND) {
            final Entity entity = player.level().getEntity(packet.entityId());
            if (entity != null) {
                if (entity instanceof ItemFrame && FabricItemUtil.isJournal(player.getMainHandItem())) {
                    final ItemFrame itemFrame = (ItemFrame) entity;
                    player.sendSystemMessage(Component.literal(ChatFormatting.RED
                            + FabricLang.get(player, "journalDenied")
                            .replace("<journal>", FabricLang.get(player, "journalTitle"))));
                    ci.cancel();
                    return;
                }
                if (FabricMixinEvents.invokeUseEntity(player, entity)) {
                    ci.cancel();
                }
            }
        }
    }
}
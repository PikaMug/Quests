/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.dependencies.accessor;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.server.api.OpenPACServerAPI;
import xaero.pac.common.server.claims.api.IServerClaimsManagerAPI;
import xaero.pac.common.server.claims.player.api.IServerPlayerClaimInfoAPI;
import xaero.pac.common.server.parties.party.api.IPartyManagerAPI;
import xaero.pac.common.server.parties.party.api.IServerPartyAPI;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

/**
 * Delegates party and claim lookups to Open Parties and Claims. Only
 * instantiated when the mod is present, so its API classes are never linked
 * otherwise.
 */
public class FabricOpenPartiesAccessor {

    public List<UUID> getPartyMemberUuids(final MinecraftServer server, final UUID memberId) {
        final List<UUID> uuids = new LinkedList<>();
        final IServerPartyAPI party = getParty(server, memberId);
        if (party == null) return uuids;
        party.getMemberInfoStream().forEach(member -> {
            if (member != null && !member.getUUID().equals(memberId)) {
                uuids.add(member.getUUID());
            }
        });
        return uuids;
    }

    public List<ServerPlayer> getOnlinePartyMembers(final MinecraftServer server, final UUID memberId) {
        final List<ServerPlayer> members = new LinkedList<>();
        final IServerPartyAPI party = getParty(server, memberId);
        if (party == null) return members;
        party.getOnlineMemberStream().forEach(member -> {
            if (member != null && !member.getUUID().equals(memberId)) {
                members.add(member);
            }
        });
        return members;
    }

    public List<String> getClaimNamesAt(final MinecraftServer server, final ServerPlayer player) {
        final List<String> names = new LinkedList<>();
        if (server == null || player == null) return names;
        final OpenPACServerAPI api = OpenPACServerAPI.get(server);
        if (api == null) return names;
        final IServerClaimsManagerAPI claimsManager = api.getServerClaimsManager();
        if (claimsManager == null) return names;
        final Identifier dimension = player.level().dimension().identifier();
        final IPlayerChunkClaimAPI claim = claimsManager.get(dimension, player.blockPosition());
        if (claim == null) return names;
        if (claimsManager.hasPlayerInfo(claim.getPlayerId())) {
            final IServerPlayerClaimInfoAPI info = claimsManager.getPlayerInfo(claim.getPlayerId());
            addName(names, info.getClaimsName());
            addName(names, info.getClaimsName(claim.getSubConfigIndex()));
            addName(names, info.getPlayerUsername());
            addName(names, info.getPlayerId().toString());
            if (info.isPartyOwned()) {
                final IServerPartyAPI party = getParty(server, info.getPlayerId());
                if (party != null) {
                    addName(names, party.getDefaultName());
                }
            }
        }
        addName(names, claimsManager.getDefaultName(claim, false).getString());
        addName(names, claimsManager.getFullName(claim, dimension, false).getString());
        addName(names, claimsManager.getDefaultName(claim, true).getString());
        addName(names, claimsManager.getFullName(claim, dimension, true).getString());
        return names;
    }

    public List<String> getKnownClaimNames(final MinecraftServer server) {
        final List<String> names = new LinkedList<>();
        if (server == null) return names;
        final OpenPACServerAPI api = OpenPACServerAPI.get(server);
        if (api == null) return names;
        final IServerClaimsManagerAPI claimsManager = api.getServerClaimsManager();
        if (claimsManager == null) return names;
        claimsManager.getPlayerInfoStream().forEach(info -> {
            if (info == null) return;
            addName(names, info.getPlayerUsername());
            addName(names, info.getPlayerId().toString());
            addName(names, info.getClaimsName());
            info.getStream().forEach(dimensionEntry -> {
                if (dimensionEntry == null || dimensionEntry.getValue() == null) return;
                final Identifier dimension = dimensionEntry.getKey();
                dimensionEntry.getValue().getStream().forEach(positionList -> {
                    if (positionList == null || positionList.getClaimState() == null) return;
                    final IPlayerChunkClaimAPI claim = positionList.getClaimState();
                    addName(names, info.getClaimsName(claim.getSubConfigIndex()));
                    addName(names, claimsManager.getDefaultName(claim, false).getString());
                    addName(names, claimsManager.getFullName(claim, dimension, false).getString());
                    addName(names, claimsManager.getDefaultName(claim, true).getString());
                    addName(names, claimsManager.getFullName(claim, dimension, true).getString());
                });
            });
            if (info.isPartyOwned()) {
                final IServerPartyAPI party = getParty(server, info.getPlayerId());
                if (party != null) {
                    addName(names, party.getDefaultName());
                }
            }
        });
        return names;
    }

    private void addName(final List<String> names, final String name) {
        if (name == null || name.isEmpty()) return;
        if (!names.contains(name)) {
            names.add(name);
        }
        final String stripped = ChatFormatting.stripFormatting(name);
        if (stripped != null && !stripped.isEmpty() && !names.contains(stripped)) {
            names.add(stripped);
        }
    }

    private IServerPartyAPI getParty(final MinecraftServer server, final UUID memberId) {
        final OpenPACServerAPI api = OpenPACServerAPI.get(server);
        if (api == null) return null;
        final IPartyManagerAPI partyManager = api.getPartyManager();
        if (partyManager == null) return null;
        return partyManager.getPartyByMember(memberId);
    }
}

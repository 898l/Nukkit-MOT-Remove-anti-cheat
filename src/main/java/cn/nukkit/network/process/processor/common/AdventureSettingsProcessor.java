package cn.nukkit.network.process.processor.common;

import cn.nukkit.AdventureSettings;
import cn.nukkit.GameVersion;
import cn.nukkit.Player;
import cn.nukkit.PlayerHandle;
import cn.nukkit.event.player.PlayerToggleFlightEvent;
import cn.nukkit.network.process.DataPacketProcessor;
import cn.nukkit.network.protocol.AdventureSettingsPacket;
import cn.nukkit.network.protocol.ProtocolInfo;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * @author LT_Name
 */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdventureSettingsProcessor extends DataPacketProcessor<AdventureSettingsPacket> {

    public static final AdventureSettingsProcessor INSTANCE = new AdventureSettingsProcessor();

    @Override
    public void handle(@NotNull PlayerHandle playerHandle, @NotNull AdventureSettingsPacket pk) {
        Player player = playerHandle.player;
        if (player.protocol >= ProtocolInfo.v1_2_0 && pk.entityUniqueId != player.getId()) {
            return;
        }
        // Cheat whitelist: noclip only with permission; otherwise clear it.
        if (pk.getFlag(AdventureSettingsPacket.NO_CLIP)
                && cn.nukkit.cheat.CheatWhitelist.has(player, cn.nukkit.cheat.CheatWhitelist.NOCLIP)) {
            player.getAdventureSettings().set(AdventureSettings.Type.NO_CLIP, true);
            player.setNoClip(true);
        } else if (!cn.nukkit.cheat.CheatWhitelist.has(player, cn.nukkit.cheat.CheatWhitelist.NOCLIP)) {
            player.getAdventureSettings().set(AdventureSettings.Type.NO_CLIP, false);
            player.setNoClip(false);
        }
        PlayerToggleFlightEvent playerToggleFlightEvent = new PlayerToggleFlightEvent(player, pk.getFlag(AdventureSettingsPacket.FLYING));
        if (player.isSpectator() || (playerToggleFlightEvent.isFlying()
                && !player.getAllowFlight()
                && !cn.nukkit.cheat.CheatWhitelist.has(player, cn.nukkit.cheat.CheatWhitelist.FLY))) {
            playerToggleFlightEvent.setCancelled();
        }
        player.getServer().getPluginManager().callEvent(playerToggleFlightEvent);
        if (playerToggleFlightEvent.isCancelled()) {
            player.getAdventureSettings().update();
        } else {
            player.getAdventureSettings().set(AdventureSettings.Type.FLYING, playerToggleFlightEvent.isFlying());
        }
    }

    @Override
    public int getPacketId() {
        return ProtocolInfo.toNewProtocolID(ProtocolInfo.ADVENTURE_SETTINGS_PACKET);
    }

    @Override
    public Class<AdventureSettingsPacket> getPacketClass() {
        return AdventureSettingsPacket.class;
    }

    @Override
    public boolean isSupported(GameVersion gameVersion) {
        return gameVersion.getProtocol() >= ProtocolInfo.v1_1_0 && gameVersion.getProtocol() < ProtocolInfo.v1_19_30_23;
    }
}

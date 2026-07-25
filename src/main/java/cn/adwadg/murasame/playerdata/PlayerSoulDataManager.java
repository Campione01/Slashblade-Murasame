package cn.adwadg.murasame.playerdata;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber
public class PlayerSoulDataManager {
    private static final Map<UUID, PlayerSoulData> playerDataMap = new HashMap<>();

    public static PlayerSoulData getOrCreatePlayerData(Player player) {
        return playerDataMap.computeIfAbsent(player.getUUID(), uuid -> new PlayerSoulData());
    }

    public static PlayerSoulData getPlayerData(Player player) {
        return playerDataMap.get(player.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        PlayerSoulData originalData = playerDataMap.get(event.getOriginal().getUUID());
        if (originalData != null) {
            getOrCreatePlayerData(event.getEntity()).copyFrom(originalData);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        getOrCreatePlayerData(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        playerDataMap.remove(event.getEntity().getUUID());
    }
}

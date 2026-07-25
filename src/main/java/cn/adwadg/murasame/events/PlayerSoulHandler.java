package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.playerdata.PlayerSoulData;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public class PlayerSoulHandler {
    private static final Map<UUID, EntityMurasameSoul> soulMap = new HashMap<>();

    private static void spawnSoulEntity(Player player) {
        try {
            EntityMurasameSoul existing = soulMap.get(player.getUUID());
            if (existing != null && existing.isAlive()) {
                return;
            }

            PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
            if (!playerData.shouldShowMurasameSoul()) {
                return;
            }

            ServerLevel level = (ServerLevel) player.level();
            EntityMurasameSoul soul = new EntityMurasameSoul(ModEntities.MURASAME_SOUL.get(), level);

            float distance = 3.5f;
            float horizontalOffset = -2.3f;
            Vec3 position = soul.calculateLeftFrontPosition(player, distance, horizontalOffset);

            soul.setPos(position.x, position.y, position.z);
            soul.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
            soul.setOwner(player);

            if (level.addFreshEntity(soul)) {
                soulMap.put(player.getUUID(), soul);
            }
        } catch (Exception e) {
            Murasame.LOGGER.error("Failed to spawn Murasame soul", e);
        }
    }

    public static void removeSoul(Player player) {
        EntityMurasameSoul soul = soulMap.remove(player.getUUID());
        if (soul != null && soul.isAlive()) {
            Murasame.LOGGER.debug("removed player soul: {}", player.getId());
            soul.discard();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        removeSoul(player);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        removeSoul(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
            boolean showMurasameSoul = playerData.shouldShowMurasameSoul();

            if (player.tickCount % 3 == 0) {
                ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
                boolean shouldHave = isAwakenedMurasame(stack);
                EntityMurasameSoul soul = soulMap.get(player.getUUID());

                if (shouldHave && showMurasameSoul) {
                    if (soul == null || !soul.isAlive()) {
                        spawnSoulEntity(player);
                    }
                } else if (soul != null) {
                    removeSoul(player);
                }
            }
        }
    }

    public static void updateSoulState(Player player) {
        PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
        boolean showMurasameSoul = playerData.shouldShowMurasameSoul();
        boolean shouldHave = isAwakenedMurasame(player.getItemInHand(InteractionHand.MAIN_HAND));
        EntityMurasameSoul soul = soulMap.get(player.getUUID());

        if (shouldHave && showMurasameSoul) {
            if (soul == null || !soul.isAlive()) {
                spawnSoulEntity(player);
            }
        } else if (soul != null) {
            removeSoul(player);
        }
    }

    private static boolean isAwakenedMurasame(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade
                && BladeStateAccess.of(stack)
                .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                .orElse(false);
    }
}

package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModAttachments;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public final class PlayerSoulHandler {
    private static final Map<UUID, UUID> SOULS = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 3 == 0) {
            updateSoulState(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSoul(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSoul(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSoul(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSoul(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSoul(player);
        }
    }

    @SubscribeEvent
    public static void onSoulJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof EntityMurasameSoul soul)) {
            return;
        }

        Optional<UUID> ownerId = getOwnerId(soul);
        if (ownerId.isEmpty()) {
            event.setCanceled(true);
            return;
        }

        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId.get());
        if (owner == null || owner.serverLevel() != level || !shouldHaveSoul(owner)) {
            event.setCanceled(true);
            return;
        }

        EntityMurasameSoul managed = getManagedSoul(owner);
        if (managed != null && managed != soul) {
            event.setCanceled(true);
            return;
        }

        SOULS.put(owner.getUUID(), soul.getUUID());
    }

    public static void updateSoulState(ServerPlayer player) {
        if (!player.isAlive() || !shouldHaveSoul(player)) {
            removeSoul(player);
            return;
        }

        EntityMurasameSoul soul = getManagedSoul(player);
        if (soul == null) {
            spawnSoul(player);
        }
    }

    public static void removeSoul(ServerPlayer player) {
        UUID ownerId = player.getUUID();
        UUID managedId = SOULS.remove(ownerId);
        if (managedId == null) {
            return;
        }

        Entity managed = findEntityAcrossLevels(player, managedId);
        if (managed instanceof EntityMurasameSoul) {
            managed.discard();
        }
    }

    private static EntityMurasameSoul getManagedSoul(ServerPlayer player) {
        UUID soulId = SOULS.get(player.getUUID());
        if (soulId == null) {
            return null;
        }

        Entity entity = player.serverLevel().getEntity(soulId);
        if (entity instanceof EntityMurasameSoul soul
                && soul.isAlive()
                && soul.level() == player.serverLevel()
                && getOwnerId(soul).filter(player.getUUID()::equals).isPresent()) {
            return soul;
        }

        if (entity != null) {
            entity.discard();
        }
        SOULS.remove(player.getUUID(), soulId);
        return null;
    }

    private static Entity findEntityAcrossLevels(ServerPlayer player, UUID entityId) {
        for (ServerLevel level : player.getServer().getAllLevels()) {
            Entity entity = level.getEntity(entityId);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private static void spawnSoul(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        EntityMurasameSoul soul = ModEntities.MURASAME_SOUL.get().create(level);
        if (soul == null) {
            Murasame.LOGGER.error("Failed to create Murasame soul for {}", player.getGameProfile().getName());
            return;
        }

        Vec3 position = soul.calculateLeftFrontPosition(player, 3.5F, -2.3F);
        soul.setPos(position.x, position.y, position.z);
        soul.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
        soul.setOwner(player);

        if (level.addFreshEntity(soul)) {
            SOULS.put(player.getUUID(), soul.getUUID());
        }
    }

    private static boolean shouldHaveSoul(ServerPlayer player) {
        return player.getData(ModAttachments.SHOW_MURASAME_SOUL)
                && MurasameBladeHelper.isAwakened(player.getItemInHand(InteractionHand.MAIN_HAND));
    }

    private static Optional<UUID> getOwnerId(EntityMurasameSoul soul) {
        return soul.getOwnerUuid();
    }

    private PlayerSoulHandler() {
    }
}

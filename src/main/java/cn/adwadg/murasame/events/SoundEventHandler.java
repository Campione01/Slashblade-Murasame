package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import cn.adwadg.murasame.logic.MurasameEvolution;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public final class SoundEventHandler {
    private static final Map<UUID, Integer> LOW_HEALTH_COOLDOWN = new HashMap<>();
    private static final Map<UUID, Integer> FRIGHTENED_COOLDOWN = new HashMap<>();
    private static final Map<UUID, Vec3> LAST_POSITIONS = new HashMap<>();
    private static final Map<UUID, Integer> AFK_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> AFK_COOLDOWN = new HashMap<>();
    private static final Map<UUID, Long> SLEEP_START_DAY = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        UUID playerId = player.getUUID();
        decrement(LOW_HEALTH_COOLDOWN, playerId);
        decrement(FRIGHTENED_COOLDOWN, playerId);
        decrement(AFK_COOLDOWN, playerId);

        boolean holdingAwakened = isHoldingAwakened(player);
        if (!holdingAwakened) {
            LAST_POSITIONS.remove(playerId);
            AFK_TICKS.remove(playerId);
            return;
        }

        float healthRatio = player.getHealth() / Math.max(1.0F, player.getMaxHealth());
        if (healthRatio < 0.4F && LOW_HEALTH_COOLDOWN.getOrDefault(playerId, 0) == 0) {
            Murasame.playSound(player, SoundRegistry.MURASAME_LOWHP.get());
            LOW_HEALTH_COOLDOWN.put(playerId, 600);
        }

        boolean recentlyHurt = player.getLastHurtByMob() != null
                && player.tickCount - player.getLastHurtByMobTimestamp() < 100;
        if (healthRatio < 0.2F
                && recentlyHurt
                && FRIGHTENED_COOLDOWN.getOrDefault(playerId, 0) == 0) {
            Murasame.playSound(player, SoundRegistry.MURASAME_FRIGHTENED.get());
            FRIGHTENED_COOLDOWN.put(playerId, 1200);
        }

        tickAfkState(player);
    }

    @SubscribeEvent
    public static void onPlayerSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() != null) {
            return;
        }

        ServerPlayer player = event.getEntity();
        long dayTime = player.level().getDayTime();
        long timeOfDay = dayTime % 24000L;
        if (timeOfDay < 13000L || timeOfDay >= 23000L) {
            return;
        }

        SLEEP_START_DAY.put(player.getUUID(), dayTime / 24000L);
        if (isHoldingAwakened(player)) {
            Murasame.playSound(player, SoundRegistry.MURASAME_NIGHT.get());
        }
    }

    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (isHoldingAwakened(player)) {
            SoundEvent sound = player.getRandom().nextBoolean()
                    ? SoundRegistry.MURASAME_MORNING.get()
                    : SoundRegistry.MURASAME_MORNING2.get();
            Murasame.playSound(player, sound);
        }

        Long startDay = SLEEP_START_DAY.remove(player.getUUID());
        long currentDay = player.level().getDayTime() / 24000L;
        if (startDay != null && currentDay > startDay) {
            for (InteractionHand hand : InteractionHand.values()) {
                MurasameEvolution.checkAndEvolve(player, player.getItemInHand(hand));
            }
        }
    }

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player
                && MurasameBladeHelper.isAwakened(event.getEntity().getItem())) {
            Murasame.playSound(player, SoundRegistry.MURASAME_DROP.get());
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player
                && isHoldingAwakened(player)
                && (event.getEntity().getType() == EntityType.ENDER_DRAGON
                || event.getEntity().getMaxHealth() >= 300.0F)) {
            Murasame.playSound(player, SoundRegistry.MURASAME_AFTER_BOSS.get());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearVoiceState(player.getUUID(), true);
            if (isHoldingAwakened(player)) {
                Murasame.playSound(player, SoundRegistry.MURASAME_COMFORT.get());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearVoiceState(player.getUUID(), true);
        }
    }

    private static void tickAfkState(ServerPlayer player) {
        UUID playerId = player.getUUID();
        Vec3 position = player.position();
        Vec3 previous = LAST_POSITIONS.put(playerId, position);
        if (previous == null || position.distanceToSqr(previous) > 1.0E-6D) {
            AFK_TICKS.remove(playerId);
            return;
        }

        int idleTicks = AFK_TICKS.merge(playerId, 1, Integer::sum);
        if (idleTicks >= 200 && AFK_COOLDOWN.getOrDefault(playerId, 0) == 0) {
            SoundEvent sound = player.getRandom().nextBoolean()
                    ? SoundRegistry.MURASAME_AFK.get()
                    : SoundRegistry.MURASAME_AFK2.get();
            Murasame.playSound(player, sound);
            AFK_TICKS.put(playerId, 0);
            AFK_COOLDOWN.put(playerId, 600);
        }
    }

    private static boolean isHoldingAwakened(ServerPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (MurasameBladeHelper.isAwakened(stack)) {
                return true;
            }
        }
        return false;
    }

    private static void decrement(Map<UUID, Integer> cooldowns, UUID playerId) {
        cooldowns.computeIfPresent(playerId, (id, value) -> value <= 1 ? null : value - 1);
    }

    private static void clearVoiceState(UUID playerId, boolean clearSleepState) {
        LOW_HEALTH_COOLDOWN.remove(playerId);
        FRIGHTENED_COOLDOWN.remove(playerId);
        LAST_POSITIONS.remove(playerId);
        AFK_TICKS.remove(playerId);
        AFK_COOLDOWN.remove(playerId);
        if (clearSleepState) {
            SLEEP_START_DAY.remove(playerId);
        }
    }

    private SoundEventHandler() {
    }
}

package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModAttachments;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public final class PlayerEventHandler {
    private static final int SPAWN_RING_SEGMENTS = 12;
    private static final Map<UUID, Boolean> HELD_AWAKENED = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            checkWeaponSwitch(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HELD_AWAKENED.put(player.getUUID(), false);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HELD_AWAKENED.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HELD_AWAKENED.put(player.getUUID(), false);
        }
    }

    private static void checkWeaponSwitch(ServerPlayer player) {
        UUID playerId = player.getUUID();
        boolean isHolding = isHoldingAwakened(player);
        boolean wasHolding = HELD_AWAKENED.getOrDefault(playerId, false);
        if (wasHolding == isHolding) {
            return;
        }

        boolean showSoul = player.getData(ModAttachments.SHOW_MURASAME_SOUL);
        if (showSoul) {
            Vec3 look = player.getLookAngle().normalize();
            Vec3 side = new Vec3(-look.z, 0.0D, look.x);
            if (side.lengthSqr() > 1.0E-6D) {
                side = side.normalize();
            }

            double x = player.getX() + look.x * 3.5D - side.x * 2.3D;
            double y = player.getY() + player.getEyeHeight() + 0.5D + look.y * 3.5D;
            double z = player.getZ() + look.z * 3.5D - side.z * 2.3D;
            spawnSpawnEffect(player.serverLevel(), x, y, z);
            Murasame.playSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP);
        }

        if (isHolding) {
            SoundEvent[] switchSounds = {
                    SoundRegistry.MURASAME_SWITCH.get(),
                    SoundRegistry.MURASAME_SWITCH2.get(),
                    SoundRegistry.MURASAME_SWITCH3.get(),
                    SoundRegistry.MURASAME_SWITCH4.get(),
                    SoundRegistry.MURASAME_SWITCH5.get(),
                    SoundRegistry.MURASAME_SWITCH6.get(),
                    SoundRegistry.MURASAME_SWITCH7.get(),
                    SoundRegistry.MURASAME_SWITCH8.get(),
                    SoundRegistry.MURASAME_SWITCH9.get()
            };
            Murasame.playSound(player, switchSounds[player.getRandom().nextInt(switchSounds.length)]);
        }

        HELD_AWAKENED.put(playerId, isHolding);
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

    private static void spawnSpawnEffect(ServerLevel level, double x, double y, double z) {
        for (int i = 0; i < SPAWN_RING_SEGMENTS; i++) {
            double angle = i * Math.PI * 2.0D / SPAWN_RING_SEGMENTS;
            double speed = 0.4D;
            level.sendParticles(
                    ParticleTypes.ENCHANT,
                    x,
                    y,
                    z,
                    4,
                    Math.cos(angle) * speed,
                    0.05D,
                    Math.sin(angle) * speed,
                    0.1D
            );
        }
    }

    private PlayerEventHandler() {
    }
}

package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.KeyBindings;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import cn.adwadg.murasame.playerdata.PlayerSoulData;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public class PlayerEventHandler {
    private static final Map<UUID, ItemStack> lastHeldBlades = new HashMap<>();
    private static final Random random = new Random();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            checkWeaponSwitch(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            lastHeldBlades.put(player.getUUID(), ItemStack.EMPTY);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            lastHeldBlades.remove(player.getUUID());
        }
    }



    private static void checkWeaponSwitch(ServerPlayer player) {
        UUID playerId = player.getUUID();
        ItemStack currentBlade = findAwakenedMurasame(player);
        ItemStack lastBlade = lastHeldBlades.getOrDefault(playerId, ItemStack.EMPTY);


        // 妫€鏌ユ槸鍚︿粠闈炶閱掔姸鎬佸垏鎹㈠埌瑙夐啋鐘舵€侊紝鎴栧弽涔?
        boolean wasHolding = isAwakenedMurasame(lastBlade);
        boolean isHolding = isAwakenedMurasame(currentBlade);


        if (wasHolding != isHolding) {
            // 璁＄畻绮掑瓙鐢熸垚浣嶇疆锛堝乏鍓嶆柟3.5鏍硷紝宸?.3鏍硷級
            Vec3 lookVec = player.getLookAngle().normalize();
            Vec3 rightVec = new Vec3(-lookVec.z, 0, lookVec.x).normalize();

            double x = player.getX() + lookVec.x * 3.5 - rightVec.x * 2.3;
            double y = player.getY() + player.getEyeHeight()+ 0.5 + lookVec.y * 3.5;
            double z = player.getZ() + lookVec.z * 3.5 - rightVec.z * 2.3;

            // 浣跨敤鐜╁鐗瑰畾鐨勮缃€屼笉鏄叏灞€璁剧疆
            PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
            if(playerData.shouldShowMurasameSoul()){
                spawnSpawnEffect(player.serverLevel(), x, y, z);
            }

            final SoundEvent[] SWITCH_SOUNDS = {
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

            SoundEvent sound = SWITCH_SOUNDS[random.nextInt(SWITCH_SOUNDS.length)];

            if(isHolding){
                Murasame.playSound(player, sound);
            }
            // 浣跨敤鐜╁鐗瑰畾鐨勮缃€屼笉鏄叏灞€璁剧疆
            if(playerData.shouldShowMurasameSoul()){
                Murasame.playSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP);
            }
        }
        lastHeldBlades.put(playerId, currentBlade);
    }

    private static ItemStack findAwakenedMurasame(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (isAwakenedMurasame(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isAwakenedMurasame(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade &&
                BladeStateAccess.of(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false);
    }

    public static void spawnSpawnEffect(Level world, double x, double y, double z) {
        if (!world.isClientSide) {
            for (int i = 0; i < 36; i++) { // 36涓柟鍚?
                double angle = Math.toRadians(i * 10);
                double speed = 0.4;

                double dx = Math.cos(angle) * speed;
                double dz = Math.sin(angle) * speed;

                ((ServerLevel)world).sendParticles(
                        ParticleTypes.POOF,
                        x, y, z,  // 鐢熸垚浣嶇疆
                        4,  // 姣忎釜鏂瑰悜5涓矑瀛?
                        dx, 0.05, dz,  // 绮掑瓙杩愬姩鏂瑰悜
                        0.1  // 閫熷害鍙樺寲鑼冨洿
                );
            }
        }
    }
}

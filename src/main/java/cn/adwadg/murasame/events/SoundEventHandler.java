package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.client.utils.MurasameEvolutionTracker;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public class SoundEventHandler {
    private static final Random random = new Random();
    private static final Map<UUID, Boolean> wasInCombat = new HashMap<>();
    private static final Map<UUID, Integer> lowHpCooldown = new HashMap<>();
    private static final Map<UUID, Integer> frightenedCooldown = new HashMap<>();
    private static final Map<UUID, Vec3> lastPlayerPositions = new HashMap<>();
    private static final Map<UUID, Integer> afkCooldowns = new HashMap<>();

    // 妫€鏌ョ帺瀹舵槸鍚︽寔鏈夎閱掍笡闆ㄤ父
    private static boolean isHoldingAwakenedMurasame(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ItemSlashBlade) {
                return BladeStateAccess.of(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false);
            }
        }
        return false;
    }

    // 鎾斁闊虫晥鐨勮緟鍔╂柟娉曪紙浠呮湇鍔″櫒绔級


    // 1. 鐜╁璧峰簥鏃舵挱鏀撅紙闅忔満閫夋嫨鏃╂櫒闊虫晥锛?
    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        Player player = event.getEntity();
        if (isHoldingAwakenedMurasame(player)) {
            SoundEvent sound = random.nextBoolean() ?
                    SoundRegistry.MURASAME_MORNING.get() :
                    SoundRegistry.MURASAME_MORNING2.get();
            Murasame.playSound(player, sound);
        }
        if (!event.updateLevel()) {
            //player.sendSystemMessage(Component.translatable("message.murasame.sleepwithblade"));
            checkHands(player);
        }
    }

    private static void checkHands(Player player) {
        checkHand(player, InteractionHand.MAIN_HAND);
        checkHand(player, InteractionHand.OFF_HAND);
    }

    private static void checkHand(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (MurasameEvolutionTracker.isValidBlade(stack)) {
            MurasameEvolutionTracker.checkEvolution(player, stack);
        }
    }

    // 2. 鐜╁鐫¤鏃舵挱鏀?
    @SubscribeEvent
    public static void onPlayerSleep(CanPlayerSleepEvent event) {
        Player player = event.getEntity();
        Level level = player.level();
        long time = level.getDayTime() % 24000;
        if(time >= 13000 && time < 23000){
            if (event.getProblem() == null && isHoldingAwakenedMurasame(player)) {
                Murasame.playSound(player, SoundRegistry.MURASAME_NIGHT.get());
            }
        }
    }

    // 3. 鐜╁琛€閲忓皬浜?0%鏃舵挱鏀撅紙甯﹀喎鍗达級
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        UUID playerId = player.getUUID();


        if (isHoldingAwakenedMurasame(player)) {
            // 浣庤閲忔娴?
            if (player.getHealth() < player.getMaxHealth() * 0.4f) {
                int cooldown = lowHpCooldown.getOrDefault(playerId, 0);
                if (cooldown <= 0) {
                    Murasame.playSound(player, SoundRegistry.MURASAME_LOWHP.get());
                    lowHpCooldown.put(playerId, 600); // 30绉掑喎鍗达紙20 ticks/绉掞級
                } else {
                    lowHpCooldown.put(playerId, cooldown - 1);
                }
            } else {
                lowHpCooldown.remove(playerId);
            }

            // 7. 鍙楁儕鍚撻煶鏁堬紙琛€閲?20%涓旇劚绂绘垬鏂楋級
            boolean inCombat = player.getLastHurtByMob() != null &&
                    player.tickCount - player.getLastHurtByMobTimestamp() < 100;

            if (player.getHealth() < player.getMaxHealth() * 0.2f &&
                    wasInCombat.getOrDefault(playerId, false) &&
                    !inCombat) {

                int cooldown = frightenedCooldown.getOrDefault(playerId, 0);
                if (cooldown <= 0) {
                    Murasame.playSound(player, SoundRegistry.MURASAME_FRIGHTENED.get());
                    frightenedCooldown.put(playerId, 1200); // 60绉掑喎鍗?
                }
            }
            wasInCombat.put(playerId, inCombat);
        }
        checkAfkState(player);
        // 鏂板姝﹀櫒鍒囨崲妫€娴?
    }

    private static void checkAfkState(Player player) {
        // 鍙湪鎸佹湁瑙夐啋涓涢洦涓告椂妫€娴婣FK
        if (!isHoldingAwakenedMurasame(player)) {
            player.getPersistentData().putInt("MurasameAfkTicks", 0); // 閲嶇疆璁℃椂
            return;
        }
        UUID playerId = player.getUUID();
        Vec3 currentPos = player.position();
        Vec3 lastPos = lastPlayerPositions.get(playerId);
        // 鏇存柊浣嶇疆璁板綍
        if (!currentPos.equals(lastPos)) {
            lastPlayerPositions.put(playerId, currentPos);
            player.getPersistentData().putInt("MurasameAfkTicks", 0);
            return;
        }
        // 澧炲姞AFK璁℃椂
        int afkTicks = player.getPersistentData().getInt("MurasameAfkTicks") + 1;
        player.getPersistentData().putInt("MurasameAfkTicks", afkTicks);
        // 10绉?200 ticks)鏈Щ鍔ㄤ笖鍐峰嵈缁撴潫
        if (afkTicks >= 200 && afkCooldowns.getOrDefault(playerId, 0) <= 0) {
            SoundEvent sound = random.nextBoolean() ?
                    SoundRegistry.MURASAME_AFK.get() :
                    SoundRegistry.MURASAME_AFK2.get();

            Murasame.playSound(player, sound);
            afkCooldowns.put(playerId, 600); // 30绉掑喎鍗?
            player.getPersistentData().putInt("MurasameAfkTicks", 0);
        }
        // 鍐峰嵈璁℃椂鏇存柊
        afkCooldowns.computeIfPresent(playerId, (k, v) -> v > 0 ? v - 1 : 0);
    }


    // 4. 涓㈠純姝﹀櫒闊虫晥锛堜娇鐢↖temTossPostEvent锛?
    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        Player player = event.getPlayer();
        ItemStack stack = event.getEntity().getItem();

        if (stack.getItem() instanceof ItemSlashBlade &&
                BladeStateAccess.of(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false)) {
            Murasame.playSound(player, SoundRegistry.MURASAME_DROP.get());
        }
    }

    // 5. 鍑绘潃Boss闊虫晥锛堣閲忊墺300锛?
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        Entity source = event.getSource().getEntity();
        if (source instanceof Player player &&
                isHoldingAwakenedMurasame(player) &&
                event.getEntity().getMaxHealth() >= 300) {
            Murasame.playSound(player, SoundRegistry.MURASAME_AFTER_BOSS.get());
        }
    }

    // 6. 閲嶇敓瀹夋叞闊虫晥
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        if (isHoldingAwakenedMurasame(player)) {
            Murasame.playSound(player, SoundRegistry.MURASAME_COMFORT.get());
        }
    }
}

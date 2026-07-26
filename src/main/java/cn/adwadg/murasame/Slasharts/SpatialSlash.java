package cn.adwadg.murasame.Slasharts;

import cn.adwadg.murasame.Murasame;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public class SpatialSlash {
    private static final int TARGET_LIMIT = 32;
    private static final int HEARTBEAT_GRACE_TICKS = 1;
    private static final double FREEZE_RADIUS = 8.0;
    private static final double FREEZE_HALF_HEIGHT = 4.0;
    private static final double POSITION_EPSILON_SQR = 1.0E-6;

    private static final Map<UUID, FreezeSession> SESSIONS = new HashMap<>();
    private static final Map<LivingEntity, FrozenTarget> FROZEN_TARGETS = new IdentityHashMap<>();

    public static void doSpatialSlash(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        FreezeSession previous = SESSIONS.get(entity.getUUID());
        if (previous != null) {
            releaseSession(previous, false);
        }

        Vec3 center = entity.position();
        FreezeSession session = new FreezeSession(entity, level, center);
        SESSIONS.put(entity.getUUID(), session);

        AABB area = new AABB(
                center.x - FREEZE_RADIUS,
                center.y - FREEZE_HALF_HEIGHT,
                center.z - FREEZE_RADIUS,
                center.x + FREEZE_RADIUS,
                center.y + FREEZE_HALF_HEIGHT,
                center.z + FREEZE_RADIUS
        );

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area).stream()
                .filter(target -> canFreeze(entity, target, level))
                .sorted(Comparator
                        .comparingDouble((LivingEntity target) -> target.distanceToSqr(entity))
                        .thenComparing(LivingEntity::getUUID))
                .limit(TARGET_LIMIT)
                .toList();

        for (LivingEntity target : targets) {
            addTargetHold(session, target, level);
        }

        Vec3 currentMovement = entity.getDeltaMovement();
        entity.setDeltaMovement(new Vec3(
                currentMovement.x * 0.4,
                currentMovement.y,
                currentMovement.z * 0.4
        ));
        entity.hurtMarked = true;

        SpatialParticleEffects.createTimeFreezeEffect(entity);
    }

    public static void tickSpatialSlash(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        FreezeSession session = SESSIONS.get(entity.getUUID());
        if (session == null) {
            return;
        }

        if (session.caster != entity || session.level != level) {
            releaseSession(session, true);
            return;
        }

        session.lastSeenServerTick = level.getServer().getTickCount();
    }

    public static void releaseSpatialHold(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }

        FreezeSession session = SESSIONS.get(entity.getUUID());
        if (session != null) {
            releaseSession(session, true);
        }
    }

    public static void executeSingleSlash(LivingEntity entity, float angle, float power) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        FreezeSession session = SESSIONS.get(entity.getUUID());
        if (session == null || session.caster != entity || session.level != level) {
            return;
        }

        AttackManager.doSlash(entity, angle, Vec3.ZERO, true, false, power);
        SpatialParticleEffects.createSpatialCutEffect(entity, angle, power);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int currentTick = server.getTickCount();

        List<FreezeSession> expiredSessions = SESSIONS.values().stream()
                .filter(session -> !isSessionActive(session, server, currentTick))
                .toList();
        for (FreezeSession session : expiredSessions) {
            releaseSession(session, session.level.getServer() == server);
        }

        for (FrozenTarget frozenTarget : new ArrayList<>(FROZEN_TARGETS.values())) {
            LivingEntity target = frozenTarget.target;
            if (!isTargetStillValid(frozenTarget)) {
                discardTarget(target);
                continue;
            }
            clampTarget(frozenTarget);
        }
    }

    private static boolean canFreeze(LivingEntity caster, LivingEntity target, ServerLevel level) {
        if (target == caster
                || target.isRemoved()
                || !target.isAlive()
                || target.isSpectator()
                || caster.isAlliedTo(target)
                || target.isAlliedTo(caster)
                || !caster.canAttack(target)) {
            return false;
        }

        if (target instanceof Player targetPlayer) {
            if (targetPlayer.getAbilities().invulnerable) {
                return false;
            }
            if (caster instanceof Player casterPlayer
                    && (!level.getServer().isPvpAllowed() || !casterPlayer.canHarmPlayer(targetPlayer))) {
                return false;
            }
        }

        return true;
    }

    private static void addTargetHold(FreezeSession session, LivingEntity target, ServerLevel level) {
        FrozenTarget frozenTarget = FROZEN_TARGETS.get(target);
        if (frozenTarget == null) {
            frozenTarget = new FrozenTarget(target, level, target.position());
            FROZEN_TARGETS.put(target, frozenTarget);
        }

        frozenTarget.holders++;
        session.targets.add(target);
        clampTarget(frozenTarget);
    }

    private static void clampTarget(FrozenTarget frozenTarget) {
        LivingEntity target = frozenTarget.target;
        if (target.getDeltaMovement().lengthSqr() > POSITION_EPSILON_SQR) {
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;
        }

        if (target.position().distanceToSqr(frozenTarget.anchor) <= POSITION_EPSILON_SQR) {
            return;
        }

        if (target instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.teleport(
                    frozenTarget.anchor.x,
                    frozenTarget.anchor.y,
                    frozenTarget.anchor.z,
                    target.getYRot(),
                    target.getXRot()
            );
        } else {
            target.setPos(frozenTarget.anchor);
            target.hurtMarked = true;
        }
    }

    private static boolean isSessionActive(FreezeSession session, MinecraftServer server, int currentTick) {
        LivingEntity caster = session.caster;
        if (session.level.getServer() != server
                || currentTick - session.lastSeenServerTick > HEARTBEAT_GRACE_TICKS
                || caster.isRemoved()
                || !caster.isAlive()
                || caster.level() != session.level) {
            return false;
        }

        return !(caster instanceof ServerPlayer serverPlayer)
                || server.getPlayerList().getPlayer(session.casterId) == serverPlayer;
    }

    private static boolean isTargetStillValid(FrozenTarget frozenTarget) {
        LivingEntity target = frozenTarget.target;
        return !target.isRemoved()
                && target.isAlive()
                && !target.isSpectator()
                && target.level() == frozenTarget.level
                && (!(target instanceof Player player) || !player.getAbilities().invulnerable);
    }

    private static void releaseSession(FreezeSession session, boolean showResumeEffect) {
        if (!SESSIONS.remove(session.casterId, session)) {
            return;
        }

        for (LivingEntity target : session.targets) {
            FrozenTarget frozenTarget = FROZEN_TARGETS.get(target);
            if (frozenTarget == null) {
                continue;
            }

            frozenTarget.holders--;
            if (frozenTarget.holders <= 0) {
                FROZEN_TARGETS.remove(target);
                target.setDeltaMovement(Vec3.ZERO);
                target.hurtMarked = true;
            }
        }

        if (showResumeEffect) {
            SpatialParticleEffects.createTimeResumeEffect(session.level, session.origin);
        }
    }

    private static void discardTarget(LivingEntity target) {
        FROZEN_TARGETS.remove(target);
        for (FreezeSession session : SESSIONS.values()) {
            session.targets.remove(target);
        }
    }

    private static final class FreezeSession {
        private final UUID casterId;
        private final LivingEntity caster;
        private final ServerLevel level;
        private final Vec3 origin;
        private final Set<LivingEntity> targets = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        private int lastSeenServerTick;

        private FreezeSession(LivingEntity caster, ServerLevel level, Vec3 origin) {
            this.casterId = caster.getUUID();
            this.caster = caster;
            this.level = level;
            this.origin = origin;
            this.lastSeenServerTick = level.getServer().getTickCount();
        }
    }

    private static final class FrozenTarget {
        private final LivingEntity target;
        private final ServerLevel level;
        private final Vec3 anchor;
        private int holders;

        private FrozenTarget(LivingEntity target, ServerLevel level, Vec3 anchor) {
            this.target = target;
            this.level = level;
            this.anchor = anchor;
        }
    }
}

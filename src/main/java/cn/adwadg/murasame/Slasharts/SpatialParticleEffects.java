package cn.adwadg.murasame.Slasharts;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SpatialParticleEffects {
    private static final int RING_SEGMENTS = 8;
    private static final double EFFECT_RADIUS = 8.0;

    public static void createTimeFreezeEffect(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        Vec3 center = entity.position();
        level.sendParticles(ParticleTypes.PORTAL,
                center.x, center.y + 1.0, center.z,
                80, 4.0, 2.0, 4.0, 0.05);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                center.x, center.y + 1.0, center.z,
                28, 3.5, 1.5, 3.5, 0.02);
        level.sendParticles(ParticleTypes.ENCHANT,
                center.x, center.y + 1.0, center.z,
                24, 0.8, 1.0, 0.8, 0.08);

        createRing(level, center, EFFECT_RADIUS, ParticleTypes.REVERSE_PORTAL, 4, 0.03);
    }

    public static void createSpatialCutEffect(LivingEntity entity, float angle, float power) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        Vec3 center = entity.position();
        double radians = Math.toRadians(entity.getYRot() + angle - 90.0);
        double directionX = Math.cos(radians);
        double directionZ = Math.sin(radians);
        double reach = 4.5 + power * 1.5;
        double midpointX = center.x + directionX * reach * 0.5;
        double midpointZ = center.z + directionZ * reach * 0.5;
        double spreadX = Math.abs(directionX) * reach * 0.5 + 0.15;
        double spreadZ = Math.abs(directionZ) * reach * 0.5 + 0.15;

        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                midpointX, center.y + 1.0, midpointZ,
                6, spreadX, 0.18, spreadZ, 0.02);
        level.sendParticles(ParticleTypes.CRIT,
                midpointX, center.y + 1.1, midpointZ,
                Math.max(10, Math.round(power * 12.0F)),
                spreadX, 0.25, spreadZ, 0.04);
    }

    public static void createTimeResumeEffect(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            createTimeResumeEffect(level, entity.position());
        }
    }

    static void createTimeResumeEffect(ServerLevel level, Vec3 center) {
        level.sendParticles(ParticleTypes.CLOUD,
                center.x, center.y + 1.0, center.z,
                60, 4.0, 2.0, 4.0, 0.08);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                center.x, center.y + 1.0, center.z,
                32, 2.0, 1.0, 2.0, 0.05);

        createRing(level, center, EFFECT_RADIUS, ParticleTypes.WITCH, 3, 0.04);
    }

    private static void createRing(
            ServerLevel level,
            Vec3 center,
            double radius,
            ParticleOptions particle,
            int count,
            double speed
    ) {
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double angle = i * Math.PI * 2.0 / RING_SEGMENTS;
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            level.sendParticles(particle,
                    x, center.y + 0.15, z,
                    count, 0.25, 0.1, 0.25, speed);
        }
    }
}

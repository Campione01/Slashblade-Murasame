package cn.adwadg.murasame.Specialeffects;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModAttachments;
import cn.adwadg.murasame.Registry.SERegistry;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = Murasame.MOD_ID)
public final class MurasameBlessing extends SpecialEffect {
    private static final float LOW_HEALTH_THRESHOLD = 0.4F;
    private static final long CRITICAL_COOLDOWN_TICKS = 200L;
    private static final int NORMAL_COLOR = 65350;
    private static final int READY_COLOR = 8388736;
    private static final int EFFECT_DURATION = 40;
    private static final int EFFECT_REFRESH_THRESHOLD = 20;

    public MurasameBlessing() {
        super(50, false, false);
    }

    @SubscribeEvent
    public static void onBladeUpdate(SlashBladeEvent.UpdateEvent event) {
        if (!event.isSelected() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ISlashBladeState state = event.getSlashBladeState();
        if (!isActive(event, player)) {
            return;
        }

        refreshEffect(player, MobEffects.DAMAGE_RESISTANCE, 1);
        refreshEffect(player, MobEffects.REGENERATION, 2);
        refreshEffect(player, MobEffects.DAMAGE_BOOST, 1);

        long readyAt = player.getData(ModAttachments.BLESSING_CRIT_READY_TICK);
        setBladeColor(state, isLowHealth(player) && player.level().getGameTime() >= readyAt);
    }

    @SubscribeEvent
    public static void onSlashHit(SlashBladeEvent.HitEvent event) {
        if (!(event.getUser() instanceof ServerPlayer player)
                || !isActive(event, player)
                || !isLowHealth(player)) {
            return;
        }

        float healthRatio = player.getHealth() / Math.max(1.0F, player.getMaxHealth());
        applyKnockback(player, event.getTarget(), 2.0F - healthRatio * 2.0F);
    }

    @SubscribeEvent
    public static void onSlash(SlashBladeEvent.DoSlashEvent event) {
        if (!(event.getUser() instanceof ServerPlayer player) || !isActive(event, player)) {
            return;
        }

        ISlashBladeState state = event.getSlashBladeState();
        if (!isLowHealth(player)) {
            setBladeColor(state, false);
            return;
        }

        long gameTime = player.level().getGameTime();
        long readyAt = player.getData(ModAttachments.BLESSING_CRIT_READY_TICK);
        if (gameTime >= readyAt) {
            setBladeColor(state, true);
            event.setCritical(true);
            event.setDamage(event.getDamage() * 1.5D);
            player.setData(ModAttachments.BLESSING_CRIT_READY_TICK, gameTime + CRITICAL_COOLDOWN_TICKS);
        } else {
            setBladeColor(state, false);
        }
    }

    private static boolean isActive(SlashBladeEvent event, ServerPlayer player) {
        ISlashBladeState state = event.getSlashBladeState();
        return state.hasSpecialEffect(SERegistry.MURASAME_BLESSING.getId())
                && MurasameBladeHelper.isAwakened(event.getBlade())
                && SpecialEffect.isEffective(SERegistry.MURASAME_BLESSING.get(), player.experienceLevel);
    }

    private static boolean isLowHealth(LivingEntity entity) {
        return entity.getHealth() <= entity.getMaxHealth() * LOW_HEALTH_THRESHOLD;
    }

    private static void refreshEffect(ServerPlayer player, Holder<MobEffect> effect, int amplifier) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null
                || current.getAmplifier() < amplifier
                || current.getAmplifier() == amplifier && current.getDuration() <= EFFECT_REFRESH_THRESHOLD) {
            player.addEffect(new MobEffectInstance(effect, EFFECT_DURATION, amplifier, false, false));
        }
    }

    private static void setBladeColor(ISlashBladeState state, boolean ready) {
        int color = ready ? READY_COLOR : NORMAL_COLOR;
        if (state.getColorCode() != color) {
            state.setColorCode(color);
        }
    }

    private static void applyKnockback(LivingEntity attacker, LivingEntity target, float strength) {
        Vec3 direction = target.position().subtract(attacker.position()).multiply(1.0D, 0.0D, 1.0D);
        if (direction.lengthSqr() <= 1.0E-6D) {
            direction = new Vec3(
                    attacker.getRandom().nextDouble() - 0.5D,
                    0.0D,
                    attacker.getRandom().nextDouble() - 0.5D
            );
        }
        direction = direction.normalize();

        target.setDeltaMovement(target.getDeltaMovement().add(
                direction.x * strength,
                0.3D,
                direction.z * strength
        ));
        target.hasImpulse = true;
    }
}

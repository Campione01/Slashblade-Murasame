package cn.adwadg.murasame.logic;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.config.ModConfig;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;

public final class MurasameEvolution {
    public static boolean checkAndEvolve(ServerPlayer player, ItemStack stack) {
        ISlashBladeState current = BladeStateAccess.of(stack).orElse(null);
        if (current == null
                || !MurasameBladeHelper.isMurasamemaru(stack)
                || MurasameBladeHelper.isAwakened(stack)
                || current.getKillCount() < ModConfig.EVKILLNEEDED.get()
                || current.getProudSoulCount() < ModConfig.EVPSNEEDED.get()) {
            return false;
        }

        SlashBladeDefinition definition = SlashBlade.getSlashBladeDefinitionRegistry(player.level())
                .getOptional(MurasameBladeHelper.MURASAMEMARU_AWAKENED.location())
                .orElse(null);
        if (definition == null) {
            Murasame.LOGGER.error(
                    "Missing SlashBlade definition {}",
                    MurasameBladeHelper.MURASAMEMARU_AWAKENED.location()
            );
            return false;
        }

        ItemStack template = definition.getBlade(player.registryAccess());
        ISlashBladeState awakened = BladeStateAccess.of(template).orElse(null);
        if (awakened == null) {
            Murasame.LOGGER.error("Awakened Murasamemaru definition did not create a blade state");
            return false;
        }

        copyDefinitionState(awakened, current);
        ItemEnchantments enchantments = template.getOrDefault(
                DataComponents.ENCHANTMENTS,
                ItemEnchantments.EMPTY
        );
        stack.set(DataComponents.ENCHANTMENTS, enchantments);
        if (template.has(DataComponents.CUSTOM_NAME)) {
            stack.set(DataComponents.CUSTOM_NAME, template.get(DataComponents.CUSTOM_NAME));
        }
        ItemSlashBlade.updateRarity(stack);

        Murasame.playSound(player, SoundRegistry.MURASAME_GREETING.get());
        player.displayClientMessage(Component.translatable("message.murasame.evolved"), true);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.5F,
                1.2F
        );
        return true;
    }

    public static boolean isValidBlade(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade
                && MurasameBladeHelper.isMurasamemaru(stack)
                && !MurasameBladeHelper.isAwakened(stack);
    }

    private static void copyDefinitionState(ISlashBladeState source, ISlashBladeState target) {
        target.setNonEmpty();
        target.setBaseAttackModifier(source.getBaseAttackModifier());
        target.setMaxDamage(source.getMaxDamage());
        target.setComboRoot(source.getComboRoot());
        target.setSlashArtsKey(source.getSlashArtsKey());
        target.setDefaultBewitched(source.isDefaultBewitched());
        target.setBroken(source.isBroken());
        target.setSealed(source.isSealed());
        target.setTranslationKey(source.getTranslationKey());
        target.setCarryType(source.getCarryType());
        target.setEffectColor(source.getEffectColor());
        target.setEffectColorInverse(source.isEffectColorInverse());
        target.setAdjust(source.getAdjust());
        target.setModel(source.getModel().orElse(null));
        target.setTexture(source.getTexture().orElse(null));
        new ArrayList<>(target.getSpecialEffects()).forEach(target::removeSpecialEffect);
        source.getSpecialEffects().forEach(target::addSpecialEffect);
    }

    private MurasameEvolution() {
    }
}

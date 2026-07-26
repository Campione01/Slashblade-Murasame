package cn.adwadg.murasame.logic;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.SERegistry;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class MurasameBladeHelper {
    public static final ResourceKey<SlashBladeDefinition> MURASAMEMARU = key("murasamemaru");
    public static final ResourceKey<SlashBladeDefinition> MURASAMEMARU_AWAKENED = key("murasamemaru_awakened");

    public static Optional<ItemStack> create(Level level, ResourceKey<SlashBladeDefinition> key) {
        return SlashBlade.getSlashBladeDefinitionRegistry(level)
                .getOptional(key.location())
                .map(definition -> definition.getBlade(level.registryAccess()));
    }

    public static Optional<ItemStack> create(
            HolderLookup.Provider provider,
            ResourceKey<SlashBladeDefinition> key
    ) {
        return SlashBlade.getSlashBladeDefinitionRegistry(provider)
                .get(key)
                .map(Holder::value)
                .map(definition -> definition.getBlade(provider));
    }

    public static boolean isMurasamemaru(ItemStack stack) {
        return BladeStateAccess.of(stack)
                .map(state -> "item.murasame.murasamemaru".equals(state.getTranslationKey()))
                .orElse(false);
    }

    public static boolean isAwakened(ItemStack stack) {
        return BladeStateAccess.of(stack)
                .map(state -> state.hasSpecialEffect(SERegistry.MURASAME_SOUL.getId())
                        || "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                .orElse(false);
    }

    private static ResourceKey<SlashBladeDefinition> key(String path) {
        return ResourceKey.create(SlashBladeDefinition.REGISTRY_KEY, Murasame.prefix(path));
    }

    private MurasameBladeHelper() {
    }
}

package cn.adwadg.murasame.client.utils;

import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

public class MurasameBladeHelper {
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("murasame", "models/murasame/murasamemaru.obj");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("murasame", "models/murasame/murasamemaru.png");
    public static final ResourceLocation SLASH_ART = ResourceLocation.fromNamespaceAndPath("slashblade", "wave_edge");

    public static ItemStack createMurasameBlade() {
        ItemStack blade = new ItemStack(SlashBladeItems.SLASHBLADE.get());

        BladeStateAccess.of(blade).ifPresent(s -> {
            // 璁剧疆妯″瀷鍜岀汗鐞?
            s.setModel(MODEL);
            s.setTexture(TEXTURE);

            // 璁剧疆鍩虹灞炴€?
            s.setBaseAttackModifier(18.0f); // 鏀诲嚮鍔?
            s.setMaxDamage(150); // 鑰愪箙搴?
            s.setColorCode(65350); // 鍙敜鍓戦鑹?


            // 璁剧疆鐗规畩灞炴€?
            s.setTranslationKey("item.murasame.murasamemaru");
            s.setBroken(false);
            s.setSealed(false);
            s.setDefaultBewitched(true);

            // 璁剧疆鏂╂妧
            s.setSlashArtsKey(SLASH_ART);
        });

        // 娣诲姞闄勯瓟
        // 璁剧疆鑷畾涔夊悕绉?
        blade.set(DataComponents.CUSTOM_NAME, Component.translatable("item.murasame.murasamemaru"));

        return blade;
    }

    public static void applyBaseEnchantments(ItemStack blade, RegistryAccess registryAccess) {
        var enchantments = registryAccess.lookupOrThrow(Registries.ENCHANTMENT);
        blade.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), 5);
        blade.enchant(enchantments.getOrThrow(Enchantments.FIRE_ASPECT), 2);
    }
}

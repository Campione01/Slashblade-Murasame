package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Specialeffects.BladeSoulEffect;
import cn.adwadg.murasame.Specialeffects.MurasameBlessing;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SERegistry {
    public static final DeferredRegister<SpecialEffect> SPECIAL_EFFECTS =
            DeferredRegister.create(SpecialEffect.REGISTRY_KEY, Murasame.MOD_ID);

    public static final DeferredHolder<SpecialEffect, SpecialEffect> MURASAME_BLESSING =
            SPECIAL_EFFECTS.register("murasame_blessing", MurasameBlessing::new);

    public static final DeferredHolder<SpecialEffect, SpecialEffect> MURASAME_SOUL =
            SPECIAL_EFFECTS.register("murasame_soul", BladeSoulEffect::new);

    private SERegistry() {
    }
}

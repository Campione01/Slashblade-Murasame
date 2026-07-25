package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Specialeffects.MurasameBlessing;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SERegistry {
    public static DeferredRegister<SpecialEffect> REGISTRY_KEY2;
    public static DeferredHolder<SpecialEffect, SpecialEffect> MURASAME_BLESSING;
    public SERegistry(){

    }
    // 寤惰繜鍒濆鍖栨柟娉?
    /*public static void init() {
        // 瀹夊叏妫€鏌?
        if (SpecialEffect.REGISTRY_KEY == null) {
            Murasame.LOGGER.error("SpecialEffect registry key is null! Slashblade mod may not be loaded properly.");
            return;
        }

        REGISTRY_KEY2 = DeferredRegister.create(SpecialEffect.REGISTRY_KEY, Murasame.MOD_ID);
        MURASAME_BLESSING = REGISTRY_KEY2.register("murasame_blessing", MurasameBlessing::new);
    }*/

    // 鍦ㄦā缁勪簨浠朵腑鍒濆鍖?
    /*@SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                init();
                Murasame.LOGGER.info("Special Effects registry initialized successfully");
            } catch (Exception e) {
                Murasame.LOGGER.error("Failed to initialize Special Effects registry", e);
            }
        });
    }*/
    static {
        REGISTRY_KEY2 = DeferredRegister.create(SpecialEffect.REGISTRY_KEY, Murasame.MOD_ID);
        MURASAME_BLESSING = REGISTRY_KEY2.register("murasame_blessing", MurasameBlessing::new);
    }
}
